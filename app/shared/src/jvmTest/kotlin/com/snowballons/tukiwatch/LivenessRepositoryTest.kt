package com.snowballons.tukiwatch

import com.snowballons.tukiwatch.db.FavoritesRepository
import com.snowballons.tukiwatch.db.createFavoritesDriver
import com.snowballons.tukiwatch.liveness.DeviceConnectivity
import com.snowballons.tukiwatch.liveness.LiveStream
import com.snowballons.tukiwatch.liveness.LivenessRepository
import com.snowballons.tukiwatch.liveness.LivenessSource
import com.snowballons.tukiwatch.liveness.MemoryLivenessCache
import com.snowballons.tukiwatch.liveness.STATUS_ERROR
import com.snowballons.tukiwatch.liveness.STATUS_OFFLINE
import com.snowballons.tukiwatch.liveness.STATUS_ONLINE
import com.snowballons.tukiwatch.net.NETWORK_ERROR_CLASS
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.net.SocketTimeoutException
import java.util.concurrent.Executors
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Favorites come from real SQLite; only the network source is faked.
 *
 * A single-threaded dispatcher is used deliberately: `JdbcSqliteDriver` owns one
 * connection, and production serializes ticks anyway, so confining the DB to
 * one thread matches the real concurrency profile instead of racing it.
 *
 * The test coroutines deliberately do NOT run on that dispatcher. `runBlocking`
 * on the same single thread the repository dispatches onto deadlocks as soon as
 * a DB call suspends — the thread is busy running the test body, so the queued
 * `withContext` can never resume.
 */
class LivenessRepositoryTest {
    private val executor = Executors.newSingleThreadExecutor()
    private val dbDispatcher = executor.asCoroutineDispatcher()

    @AfterTest
    fun tearDown() {
        dbDispatcher.close()
        executor.shutdown()
    }

    private class FakeConnectivity : DeviceConnectivity {
        private val state = MutableStateFlow(false)
        override val isOffline: StateFlow<Boolean> = state
        fun set(offline: Boolean) {
            state.value = offline
        }
    }

    private suspend fun repoWith(
        source: LivenessSource,
        connectivity: DeviceConnectivity? = null,
        seed: suspend (FavoritesRepository) -> Unit,
    ): Pair<LivenessRepository, FavoritesRepository> {
        val favorites = FavoritesRepository(createFavoritesDriver(), dbDispatcher)
        seed(favorites)
        return LivenessRepository(
            favorites,
            source,
            nowMs = { 1234L },
            connectivity = connectivity,
            dispatcher = dbDispatcher,
        ) to favorites
    }

    private val online = LivenessSource { url ->
        StreamStatus(
            url = url,
            status = STATUS_ONLINE,
            title = "T",
            author = "A",
            thumbnail = "th",
            platform = "twitch",
        )
    }

    @Test
    fun tickEnrichesFavoritesAndStampsOnce() = runBlocking {
        val (liveness, _) = repoWith(online) { f ->
            f.addFavorite("A", "https://twitch.tv/a")
            f.addFavorite("B", "https://twitch.tv/b")
        }
        liveness.refresh()
        val rows = liveness.streams.value
        assertEquals(2, rows.size)
        assertEquals(listOf("A", "B"), rows.map { it.streamerName })
        // One stamp per tick: Home and Library must agree on row age.
        assertTrue(rows.all { it.fetchedAt == 1234L })
        val a = rows.single { it.streamerName == "A" }
        assertEquals(STATUS_ONLINE, a.status)
        assertEquals("T", a.title)
        assertEquals("twitch", a.platform)
        assertFalse(liveness.loading.value)
        assertFalse(liveness.tickDegraded.value)
    }

    @Test
    fun oneFailingUrlDoesNotAbortTheTick() = runBlocking {
        val source = LivenessSource { url ->
            if (url.endsWith("bad")) throw SocketTimeoutException("radio died")
            StreamStatus(url = url, status = STATUS_OFFLINE)
        }
        val (liveness, _) = repoWith(source) { f ->
            f.addFavorite("good", "https://twitch.tv/good")
            f.addFavorite("bad", "https://twitch.tv/bad")
        }
        liveness.refresh()
        val rows = liveness.streams.value
        assertEquals(2, rows.size, "every favorite must still get a row")
        assertEquals(STATUS_OFFLINE, rows.single { it.streamerName == "good" }.status)
        val bad = rows.single { it.streamerName == "bad" }
        assertEquals(STATUS_ERROR, bad.status)
        assertTrue(bad.error.orEmpty().contains("SocketTimeoutException"), bad.error)
        // An IO failure is a connectivity problem, so the offline banner shows.
        assertTrue(liveness.tickDegraded.value)
    }

    @Test
    fun pluginFailureIsNotReportedAsDegraded() = runBlocking {
        val source = LivenessSource { throw IllegalStateException("No plugin matches this URL") }
        val (liveness, _) = repoWith(source) { it.addFavorite("A", "https://example.com/a") }
        liveness.refresh()
        assertEquals(STATUS_ERROR, liveness.streams.value.single().status)
        assertFalse(liveness.tickDegraded.value, "a missing plugin is not a connectivity problem")
    }

    @Test
    fun pythonClassifiedNetworkFailureMarksDegraded() = runBlocking {
        // The engine returns transport failures as a normal result; only the
        // typed error_class distinguishes them from a plugin verdict.
        val source = LivenessSource { url ->
            StreamStatus(
                url = url,
                status = STATUS_ERROR,
                error = "plugin_error",
                errorDetails = ErrorDetails(
                    type = "plugin_error",
                    message = "Failed to resolve 'example.invalid'",
                    errorClass = NETWORK_ERROR_CLASS,
                ),
            )
        }
        val (liveness, _) = repoWith(source) { it.addFavorite("A", "https://twitch.tv/a") }
        liveness.refresh()
        assertEquals(STATUS_ERROR, liveness.streams.value.single().status)
        assertTrue(liveness.tickDegraded.value)
    }

    @Test
    fun statusShapedPluginFailureIsNotDegraded() = runBlocking {
        val source = LivenessSource { url ->
            StreamStatus(
                url = url,
                status = STATUS_ERROR,
                error = "plugin_error",
                errorDetails = ErrorDetails(type = "plugin_error", message = "extraction failed"),
            )
        }
        val (liveness, _) = repoWith(source) { it.addFavorite("A", "https://example.com/a") }
        liveness.refresh()
        assertEquals(STATUS_ERROR, liveness.streams.value.single().status)
        assertFalse(liveness.tickDegraded.value)
    }

    @Test
    fun blankStatusFallsBackToError() = runBlocking {
        // Python always fills `status`; a bridge returning "{}" must not yield a
        // row whose status the UI cannot branch on.
        val source = LivenessSource { url -> StreamStatus(url = url) }
        val (liveness, _) = repoWith(source) { it.addFavorite("A", "https://twitch.tv/a") }
        liveness.refresh()
        assertEquals(STATUS_ERROR, liveness.streams.value.single().status)
    }

    @Test
    fun offlineShortCircuitKeepsLastKnownRows() = runBlocking {
        val connectivity = FakeConnectivity()
        var generation = 0
        val source = LivenessSource { url ->
            StreamStatus(url = url, status = STATUS_ONLINE, title = "gen$generation")
        }
        val (liveness, _) = repoWith(source, connectivity) {
            it.addFavorite("A", "https://twitch.tv/a")
        }

        liveness.refresh()
        assertEquals("gen0", liveness.streams.value.single().title)

        generation = 1
        connectivity.set(true)
        liveness.refresh()
        val offlineRow = liveness.streams.value.single()
        assertEquals("gen0", offlineRow.title, "stale rows beat no rows")
        assertEquals(STATUS_OFFLINE, offlineRow.status)
        assertEquals(NETWORK_ERROR_CLASS, offlineRow.errorDetails?.errorClass)
        assertTrue(liveness.tickDegraded.value)
    }

    @Test
    fun offlineTickShowsNewFavoritesAndMarksExistingRowsOffline() = runBlocking {
        val connectivity = FakeConnectivity()
        var sourceCalls = 0
        val source = LivenessSource { url ->
            sourceCalls++
            StreamStatus(url = url, status = STATUS_ONLINE, title = "online title")
        }
        val (liveness, favorites) = repoWith(source, connectivity) {
            it.addFavorite("A", "https://twitch.tv/a")
        }
        liveness.refresh()
        assertEquals(1, sourceCalls)

        connectivity.set(true)
        favorites.addFavorite("B", "https://twitch.tv/b")
        liveness.refresh()

        val rows = liveness.streams.value
        assertEquals(listOf("A", "B"), rows.map { it.streamerName })
        assertTrue(rows.all { it.status == STATUS_OFFLINE })
        assertTrue(rows.all { it.errorDetails?.errorClass == NETWORK_ERROR_CLASS })
        assertEquals(1, sourceCalls, "offline tick must not call the network source")
        assertTrue(liveness.tickDegraded.value)
    }

    @Test
    fun emptyFavoritesClearsStreams() = runBlocking {
        val (liveness, _) = repoWith(online) { }
        liveness.refresh()
        assertTrue(liveness.streams.value.isEmpty())
        assertFalse(liveness.loading.value)
        assertFalse(liveness.tickDegraded.value)
    }

    @Test
    fun removedFavoriteDropsOnNextTick() = runBlocking {
        val (liveness, favorites) = repoWith(online) { f ->
            f.addFavorite("A", "https://twitch.tv/a")
            f.addFavorite("B", "https://twitch.tv/b")
        }
        liveness.refresh()
        assertEquals(2, liveness.streams.value.size)
        val id = favorites.getFavorites().single { it.streamerName == "B" }.id
        favorites.removeFavorite(id)
        liveness.refresh()
        assertEquals(listOf("A"), liveness.streams.value.map { it.streamerName })
    }

    @Test
    fun overlappingRefreshCoalescesIntoOneRerun() = runBlocking {
        // A tick can outrun the 5-min interval on a large list. A refresh that
        // arrives mid-tick (for example after adding a favorite) must not be
        // dropped: it schedules one rerun so the new favorite shows up at once.
        var calls = 0
        val release = CompletableDeferred<Unit>()
        val entered = CompletableDeferred<Unit>()
        val source = LivenessSource { url ->
            if (calls++ == 0) {
                entered.complete(Unit)
                release.await()
            }
            StreamStatus(url = url, status = STATUS_ONLINE)
        }
        val (liveness, favorites) = repoWith(source) { it.addFavorite("A", "https://twitch.tv/a") }

        val first = launch { liveness.refresh() }
        withTimeout(5_000) { entered.await() }
        favorites.addFavorite("B", "https://twitch.tv/b")
        liveness.refresh()
        release.complete(Unit)
        first.join()

        assertEquals(
            listOf("A", "B"),
            liveness.streams.value.map { it.streamerName }.sorted(),
            "the rerun must include the favorite added during the first tick",
        )
        assertEquals(3, calls, "one rerun only: A then A+B")
    }

    @Test
    fun addedFavoriteChecksOnlyThatUrl() = runBlocking {
        val checked = mutableListOf<String>()
        val source = LivenessSource { url ->
            checked.add(url)
            StreamStatus(url = url, status = STATUS_ONLINE)
        }
        val (liveness, favorites) = repoWith(source) { f ->
            f.addFavorite("A", "https://twitch.tv/a")
        }
        liveness.refresh()
        assertEquals(listOf("https://twitch.tv/a"), checked)

        favorites.addFavorite("B", "https://twitch.tv/b")
        liveness.refreshUrl("https://www.twitch.tv/b/")

        // One check for the new row, not a full tick over both favourites.
        assertEquals(listOf("https://twitch.tv/a", "https://twitch.tv/b"), checked)
        assertEquals(listOf("A", "B"), liveness.streams.value.map { it.streamerName })
    }

    @Test
    fun removeRowDropsTheRowWithoutATick() = runBlocking {
        val (liveness, favorites) = repoWith(online) { f ->
            f.addFavorite("A", "https://twitch.tv/a")
            f.addFavorite("B", "https://twitch.tv/b")
        }
        liveness.refresh()
        val id = favorites.getFavorites().single { it.streamerName == "B" }.id

        favorites.removeFavorite(id)
        liveness.removeRow(id)

        assertEquals(listOf("A"), liveness.streams.value.map { it.streamerName })
    }

    @Test
    fun slowBatchTimesOutAndTheTickContinues() = runBlocking {
        val slow = object : LivenessSource {
            override suspend fun status(url: String): StreamStatus {
                delay(500)
                return StreamStatus(url = url, status = STATUS_ONLINE)
            }
        }
        val favorites = FavoritesRepository(createFavoritesDriver(), dbDispatcher)
        (1..4).forEach { favorites.addFavorite("Fav$it", "https://twitch.tv/fav$it") }
        val liveness = LivenessRepository(
            favorites = favorites,
            source = slow,
            nowMs = { 3000L },
            dispatcher = dbDispatcher,
            batchSize = 2,
            batchTimeoutMs = 100L,
            coldBatchTimeoutMs = 100L,
        )

        liveness.refresh()

        val rows = liveness.streams.value
        assertEquals(4, rows.size, "a timed-out batch still yields rows")
        assertTrue(rows.all { it.status == STATUS_ERROR })
        assertTrue(rows.all { it.error.orEmpty().contains("Timed out") }, rows.first().error.orEmpty())
                assertTrue(liveness.tickDegraded.value)
        assertFalse(liveness.loading.value)
    }

    @Test
    fun firstTickGetsTheColdBudgetThenTheWarmOne() = runBlocking {
        // A cold engine also pays Python start and the streamlink import, which on
        // slow hardware is longer than a whole warm batch. Waydroid showed every
        // row timing out on the first refresh after launch, so the first tick gets
        // a longer budget and later ticks get the warm one.
        val source = object : LivenessSource {
            override suspend fun status(url: String): StreamStatus =
                StreamStatus(url = url, status = STATUS_ONLINE)

            override suspend fun statusBulk(urls: List<String>): List<StreamStatus> {
                delay(300)
                return urls.map { StreamStatus(url = it, status = STATUS_ONLINE) }
            }
        }
        val favorites = FavoritesRepository(createFavoritesDriver(), dbDispatcher)
        favorites.addFavorite("A", "https://twitch.tv/a")
        val liveness = LivenessRepository(
            favorites = favorites,
            source = source,
            nowMs = { 4000L },
            dispatcher = dbDispatcher,
            batchTimeoutMs = 100L,
            coldBatchTimeoutMs = 1_000L,
        )

        liveness.refresh()
        assertEquals(STATUS_ONLINE, liveness.streams.value.single().status)
        assertFalse(liveness.tickDegraded.value)

        liveness.refresh()
        assertEquals(STATUS_ERROR, liveness.streams.value.single().status)
        assertTrue(
            liveness.streams.value.single().error.orEmpty().contains("Timed out after 100ms"),
            liveness.streams.value.single().error.orEmpty(),
        )
        assertTrue(liveness.tickDegraded.value)
    }



    @Test
    fun preloadLoadsFromCacheImmediately() = runBlocking {
        val cachedStream = LiveStream(
            id = 1L,
            streamerName = "CachedStreamer",
            url = "https://twitch.tv/cached",
            status = STATUS_ONLINE,
            title = "Cached Stream Title",
            platform = "twitch",
        )
        val cache = MemoryLivenessCache(listOf(cachedStream))
        val favorites = FavoritesRepository(createFavoritesDriver(), dbDispatcher)
        val liveness = LivenessRepository(
            favorites = favorites,
            source = online,
            nowMs = { 5000L },
            dispatcher = dbDispatcher,
            cache = cache,
        )

        assertEquals(emptyList(), liveness.streams.value)
        liveness.preload()
        assertEquals(1, liveness.streams.value.size)
        assertEquals("CachedStreamer", liveness.streams.value.first().streamerName)
        assertEquals("Cached Stream Title", liveness.streams.value.first().title)
    }

    @Test
    fun refreshSavesToCache() = runBlocking {
        val cache = MemoryLivenessCache()
        val favorites = FavoritesRepository(createFavoritesDriver(), dbDispatcher)
        favorites.addFavorite("Streamer1", "https://twitch.tv/streamer1")
        val liveness = LivenessRepository(
            favorites = favorites,
            source = online,
            nowMs = { 9999L },
            dispatcher = dbDispatcher,
            cache = cache,
        )

        liveness.refresh()
        val cached = cache.load()
        assertEquals(1, cached.size)
        assertEquals("Streamer1", cached.first().streamerName)
        assertEquals(STATUS_ONLINE, cached.first().status)
    }

    @Test
    fun refreshProgressivelyUpdatesStreams() = runBlocking {
        val checkpoint1 = CompletableDeferred<Unit>()
        val release1 = CompletableDeferred<Unit>()

        var count = 0
        val sequentialSource = LivenessSource { url ->
            val current = count++
            if (current == 1) {
                checkpoint1.complete(Unit)
                release1.await()
            }
            StreamStatus(url = url, status = STATUS_ONLINE, author = "S$current")
        }

        val favorites = FavoritesRepository(createFavoritesDriver(), dbDispatcher)
        favorites.addFavorite("Fav1", "https://twitch.tv/fav1")
        favorites.addFavorite("Fav2", "https://twitch.tv/fav2")

        val liveness = LivenessRepository(
            favorites = favorites,
            source = sequentialSource,
            nowMs = { 1000L },
            dispatcher = dbDispatcher,
            batchSize = 1,
        )

        val job = launch { liveness.refresh() }
        checkpoint1.await()
        // Wait until first stream is processed; streams should already have 1 item before second is processed
        assertEquals(1, liveness.streams.value.size)
        assertEquals("Fav1", liveness.streams.value[0].streamerName)

        release1.complete(Unit)
        job.join()
        assertEquals(2, liveness.streams.value.size)
    }

    @Test
    fun refreshResolvesInBulkBatches() = runBlocking {
        val requestedBatches = mutableListOf<List<String>>()
        val bulkSource = object : LivenessSource {
            override suspend fun status(url: String): StreamStatus =
                StreamStatus(url = url, status = STATUS_ONLINE)

            override suspend fun statusBulk(urls: List<String>): List<StreamStatus> {
                requestedBatches.add(urls)
                return urls.map { StreamStatus(url = it, status = STATUS_ONLINE) }
            }
        }

        val favorites = FavoritesRepository(createFavoritesDriver(), dbDispatcher)
        favorites.addFavorite("Fav1", "https://twitch.tv/fav1")
        favorites.addFavorite("Fav2", "https://twitch.tv/fav2")
        favorites.addFavorite("Fav3", "https://twitch.tv/fav3")
        favorites.addFavorite("Fav4", "https://twitch.tv/fav4")

        val liveness = LivenessRepository(
            favorites = favorites,
            source = bulkSource,
            nowMs = { 2000L },
            dispatcher = dbDispatcher,
            batchSize = 2,
        )

        liveness.refresh()
        assertEquals(4, liveness.streams.value.size)
        assertEquals(2, requestedBatches.size, "4 items chunked into batches of 2 should produce 2 bulk calls")
        assertEquals(listOf("https://twitch.tv/fav1", "https://twitch.tv/fav2"), requestedBatches[0])
        assertEquals(listOf("https://twitch.tv/fav3", "https://twitch.tv/fav4"), requestedBatches[1])
    }

    @Test
    fun defaultBatchSizeResolvesFiveAtATime() = runBlocking {
        val requestedBatches = mutableListOf<List<String>>()
        val bulkSource = object : LivenessSource {
            override suspend fun status(url: String): StreamStatus =
                StreamStatus(url = url, status = STATUS_ONLINE)

            override suspend fun statusBulk(urls: List<String>): List<StreamStatus> {
                requestedBatches.add(urls)
                return urls.map { StreamStatus(url = it, status = STATUS_ONLINE) }
            }
        }

        val favorites = FavoritesRepository(createFavoritesDriver(), dbDispatcher)
        (1..5).forEach { favorites.addFavorite("Fav$it", "https://twitch.tv/fav$it") }

        // No explicit batchSize: this pins the default the engine is tuned for.
        val liveness = LivenessRepository(
            favorites = favorites,
            source = bulkSource,
            nowMs = { 2000L },
            dispatcher = dbDispatcher,
        )

        liveness.refresh()
        assertEquals(5, liveness.streams.value.size)
        assertEquals(1, requestedBatches.size, "five favourites should fill one bulk batch")
        assertEquals(5, requestedBatches.single().size)
    }
}
