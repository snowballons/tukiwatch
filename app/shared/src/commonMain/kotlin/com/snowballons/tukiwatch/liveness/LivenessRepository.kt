package com.snowballons.tukiwatch.liveness

import com.snowballons.tukiwatch.ErrorDetails
import com.snowballons.tukiwatch.StreamEngine
import com.snowballons.tukiwatch.StreamStatus
import com.snowballons.tukiwatch.model.Favorite
import com.snowballons.tukiwatch.db.FavoritesRepository
import com.snowballons.tukiwatch.net.NETWORK_ERROR_CLASS
import com.snowballons.tukiwatch.net.isNetworkError
import com.snowballons.tukiwatch.net.networkErrorDetails
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import com.snowballons.tukiwatch.model.UrlKey
import kotlinx.serialization.Serializable

/** StreamContext.tsx AUTO_REFRESH_INTERVAL = 300_000. */
const val AUTO_REFRESH_INTERVAL_MS = 300_000L

const val STATUS_ONLINE = "online"
const val STATUS_OFFLINE = "offline"
const val STATUS_ERROR = "error"

/**
 * A favorite enriched with its latest liveness result — the shape
 * StreamContext.tsx built by joining `statusResults` onto `favorites[index]`.
 */
@Serializable
data class LiveStream(
    val id: Long,
    val streamerName: String,
    val url: String,
    val status: String,
    val title: String = "",
    val author: String = "",
    val thumbnail: String = "",
    val category: String? = null,
    val streamId: String? = null,
    val platform: String? = null,
    val viewerCount: Int? = null,
    val error: String? = null,
    val errorDetails: ErrorDetails? = null,
    /** Single stamp per tick, so Home/Library age every row identically. */
    val fetchedAt: Long = 0L,
)

/** Where liveness comes from. Keeps a secretless Twitch source pluggable later. */
fun interface LivenessSource {
    suspend fun status(url: String): StreamStatus
    suspend fun statusBulk(urls: List<String>): List<StreamStatus> = urls.map { url ->
        try {
            status(url)
        } catch (c: CancellationException) {
            throw c
        } catch (t: Throwable) {
            StreamStatus(
                url = url,
                status = STATUS_ERROR,
                error = "${t::class.simpleName}: ${t.message}",
                errorDetails = if (isNetworkError(t)) ErrorDetails(errorClass = NETWORK_ERROR_CLASS) else null,
            )
        }
    }
}

/**
 * Phase 2 source: Streamlink `check_status` / `check_status_bulk` for favorites.
 * With browse-discovery dropped this is the only liveness path, until a
 * secretless Twitch source returns.
 */
class StreamlinkLivenessSource(
    private val engine: StreamEngine,
    // Must stay in step with LivenessRepository.batchSize and the engine's own
    // MAX_BULK_WORKERS ceiling; the smallest of the three wins.
    private val maxWorkers: Int = 5,
) : LivenessSource {
    override suspend fun status(url: String): StreamStatus = engine.checkStatus(url)
    override suspend fun statusBulk(urls: List<String>): List<StreamStatus> =
        engine.checkStatusBulk(urls, maxWorkers = maxWorkers)
}

/** OS-level reachability, the NetInfo replacement. */
interface DeviceConnectivity {
    val isOffline: StateFlow<Boolean>
}

/**
 * Liveness redesign (plan §3): the server did O(N) Streamlink resolves per tick
 * against a shared cache; on a phone each one is radio + battery. Checks run in
 * small concurrent batches with no artificial gap on top of a 1–5s check, and
 * only while foregrounded.
 *
 * `bypass_cache` from StreamContext is gone with the server cache; there is no
 * shared TTL to bypass on-device.
 */
class LivenessRepository(
    private val favorites: FavoritesRepository,
    private val source: LivenessSource,
    private val nowMs: () -> Long,
    private val connectivity: DeviceConnectivity? = null,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val cache: LivenessCache? = null,
    private val batchSize: Int = 5,
    /** Wall-clock budget for one batch, so one slow URL cannot hold the tick. */
    private val batchTimeoutMs: Long = 20_000L,
    /**
     * Budget for a batch while the engine is still cold. The first call also
     * pays Python start and the streamlink import, which on slow hardware costs
     * more than a whole warm batch. Without this, the first refresh after launch
     * timed out on every row.
     */
    private val coldBatchTimeoutMs: Long = 60_000L,
) {
    /** True once a batch has come back; from then on the warm budget applies. */
    @Volatile
    private var engineWarm = false
    private val _streams = MutableStateFlow<List<LiveStream>>(emptyList())
    val streams: StateFlow<List<LiveStream>> = _streams.asStateFlow()

    /** Starts true, as StreamContext's `useState(true)` does. */
    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    /** Replaces `isBackendReachable`, which died with the /health endpoint. */
    private val _tickDegraded = MutableStateFlow(false)
    val tickDegraded: StateFlow<Boolean> = _tickDegraded.asStateFlow()

    private val inFlight = Mutex()

    /**
     * Set when a refresh arrives while a tick is running; the tick reruns once.
     * A StateFlow gives the read/write an atomic update, so two callers cannot
     * drop each other's request.
     */
    private val rerunRequested = MutableStateFlow(false)

    /** Preloads cached stream list immediately if available. */
    suspend fun preload() {
        if (cache != null && _streams.value.isEmpty()) {
            val cached = withContext(dispatcher) {
                runCatching { cache.load() }.getOrDefault(emptyList())
            }
            if (cached.isNotEmpty() && _streams.value.isEmpty()) {
                _streams.value = cached
            }
        }
    }

    /**
     * One tick. A tick can outrun the 5-min interval on a large list. Calls
     * that arrive while a tick is running are coalesced into a single rerun
     * after the current tick, so a favorite added mid-tick is picked up at
     * once without queueing N resolves.
     */
    suspend fun refresh() {
        if (_streams.value.isEmpty()) {
            preload()
        }
        if (!inFlight.tryLock()) {
            rerunRequested.value = true
            return
        }
        try {
            while (true) {
                rerunRequested.value = false
                _loading.value = true
                withContext(dispatcher) { tick() }
                _loading.value = false
                if (!rerunRequested.value) break
            }
        } finally {
            _loading.value = false
            inFlight.unlock()
        }
        // A request can land between the loop's last check and unlocking.
        if (rerunRequested.compareAndSet(expect = true, update = false)) refresh()
    }

    /**
     * Resolve one favourite after it is added, instead of rechecking the whole
     * list. The new row goes to the end, matching the database order.
     */
    suspend fun refreshUrl(url: String) {
        val key = UrlKey.normalize(url)
        if (key.isEmpty()) return
        val fav = withContext(dispatcher) {
            favorites.getFavorites().firstOrNull { it.originalUrl == key }
        } ?: return
        val status = try {
            source.status(fav.originalUrl)
        } catch (c: CancellationException) {
            throw c
        } catch (t: Throwable) {
            StreamStatus(
                url = fav.originalUrl,
                status = STATUS_ERROR,
                error = "${t::class.simpleName}: ${t.message}",
                errorDetails = if (isNetworkError(t)) ErrorDetails(errorClass = NETWORK_ERROR_CLASS) else null,
            )
        }
        val row = enrich(fav, status, nowMs())
        _streams.update { current ->
            val index = current.indexOfFirst { it.id == row.id }
            if (index < 0) current + row else current.toMutableList().also { it[index] = row }
        }
        cache?.save(_streams.value)
    }

    /** Drop one removed favourite's row without waiting for the next tick. */
    suspend fun removeRow(id: Long) {
        _streams.update { current -> current.filterNot { it.id == id } }
        cache?.save(_streams.value)
    }

    private suspend fun tick() {
        val favs = try {
            favorites.getFavorites()
        } catch (t: CancellationException) {
            throw t
        } catch (t: Throwable) {
            // Leave last-known rows on screen, as StreamContext's catch did.
            _tickDegraded.value = true
            return
        }

        if (favs.isEmpty()) {
            _streams.value = emptyList()
            _tickDegraded.value = false
            cache?.save(emptyList())
            return
        }

        val stamp = nowMs()
        val currentStreams = _streams.value.associateBy { it.id }.toMutableMap()
        if (connectivity?.isOffline?.value == true) {
            // Keep last-known metadata, but every row is clearly offline. New
            // favorites added while offline still get a visible row.
            val details = networkErrorDetails()
            _streams.value = favs.map { fav ->
                val previous = currentStreams[fav.id]
                LiveStream(
                    id = fav.id,
                    streamerName = fav.streamerName,
                    url = fav.originalUrl,
                    status = STATUS_OFFLINE,
                    title = previous?.title.orEmpty(),
                    author = previous?.author.orEmpty(),
                    thumbnail = previous?.thumbnail.orEmpty(),
                    category = previous?.category,
                    streamId = previous?.streamId,
                    platform = previous?.platform,
                    viewerCount = previous?.viewerCount,
                    error = null,
                    errorDetails = details,
                    fetchedAt = stamp,
                )
            }
            _tickDegraded.value = true
            return
        }
        // Index-aligned with `favs`, pre-filled from last-known rows so the list
        // does not shrink while batches resolve. Built once, not rebuilt per batch.
        val rows = MutableList<LiveStream?>(favs.size) { index -> currentStreams[favs[index].id] }
        var sawNetworkFailure = false

        // Bulk batching: resolve in concurrent batches (default 5 streams at a time)
        favs.chunked(batchSize).forEachIndexed { batchIndex, batch ->
            val offset = batchIndex * batchSize
            val urls = batch.map { it.originalUrl }
            val budgetMs = if (engineWarm) batchTimeoutMs else coldBatchTimeoutMs
            val finished = try {
                withTimeoutOrNull(budgetMs) { source.statusBulk(urls) }
            } catch (t: CancellationException) {
                throw t
            } catch (t: Throwable) {
                // One dead batch must not abort the other batches
                if (isNetworkError(t)) sawNetworkFailure = true
                null
            }
            // A batch that came back proves the engine is up; later batches then
            // get the shorter warm budget.
            if (finished != null) engineWarm = true
            val statuses = finished ?: run {
                // Budget spent: report this batch as failed and carry on.
                sawNetworkFailure = true
                urls.map { u ->
                    StreamStatus(
                        url = u,
                        status = STATUS_ERROR,
                        error = "Timed out after ${budgetMs}ms",
                    )
                }
            }

            for (i in batch.indices) {
                val fav = batch[i]
                val status = statuses.getOrElse(i) {
                    StreamStatus(url = fav.originalUrl, status = STATUS_ERROR)
                }
                if (status.errorDetails?.errorClass == NETWORK_ERROR_CLASS) {
                    sawNetworkFailure = true
                }
                rows[offset + i] = enrich(fav, status, stamp)
            }

            // Progressively emit so UI reflects each batch as soon as it resolves
            _streams.value = rows.filterNotNull()
        }
        _streams.value = rows.filterNotNull()
        _tickDegraded.value = sawNetworkFailure
        cache?.save(rows.filterNotNull())
    }

    private fun enrich(fav: Favorite, status: StreamStatus, stamp: Long) = LiveStream(
        id = fav.id,
        streamerName = fav.streamerName,
        url = fav.originalUrl,
        status = status.status.ifEmpty { STATUS_ERROR },
        title = status.title.orEmpty(),
        author = status.author.orEmpty(),
        thumbnail = status.thumbnail.orEmpty(),
        category = status.category,
        streamId = status.streamId,
        platform = status.platform,
        viewerCount = status.viewerCount,
        error = status.error,
        errorDetails = status.errorDetails,
        fetchedAt = stamp,
    )
}

/**
 * The 5-min cadence. Owned by the caller's lifecycle so it stops with the
 * foreground, per §3 ("only while app is foregrounded").
 */
suspend fun LivenessRepository.autoRefreshLoop(intervalMs: Long = AUTO_REFRESH_INTERVAL_MS) {
    while (true) {
        refresh()
        delay(intervalMs)
    }
}
