package com.snowballons.tukiwatch.ui.state

import com.snowballons.tukiwatch.StreamStatus
import com.snowballons.tukiwatch.db.FavoritesRepository
import com.snowballons.tukiwatch.db.createFavoritesDriver
import com.snowballons.tukiwatch.liveness.LivenessRepository
import com.snowballons.tukiwatch.liveness.LivenessSource
import com.snowballons.tukiwatch.liveness.STATUS_ONLINE
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * My List state against a real SQLite database (JDBC) and a fake liveness
 * source. An unconfined scope and dispatcher run each launched coroutine to
 * completion before the call returns.
 */
class LibraryControllerTest {
    private class FakeSource : LivenessSource {
        val single = mutableListOf<String>()
        val bulk = mutableListOf<List<String>>()

        override suspend fun status(url: String): StreamStatus {
            single += url
            return StreamStatus(
                url = url,
                status = STATUS_ONLINE,
                title = "Live now",
                author = "Streamer",
            )
        }

        override suspend fun statusBulk(urls: List<String>): List<StreamStatus> {
            bulk += urls
            return urls.map { StreamStatus(url = it, status = STATUS_ONLINE) }
        }
    }

    private class FakeIo(var text: String = "") : BackupIo {
        override suspend fun write(text: String) {
            this.text = text
        }

        override suspend fun read(): String = text
    }

    private data class Fixture(
        val controller: LibraryController,
        val favorites: FavoritesRepository,
        val source: FakeSource,
    )

    private fun fixture(): Fixture {
        val favorites = FavoritesRepository(createFavoritesDriver(), Dispatchers.Unconfined)
        val source = FakeSource()
        val liveness = LivenessRepository(
            favorites = favorites,
            source = source,
            nowMs = { 1000L },
            dispatcher = Dispatchers.Unconfined,
        )
        val controller = LibraryController(
            favorites = favorites,
            liveness = liveness,
            scope = CoroutineScope(Dispatchers.Unconfined),
            nowIso = { "2026-01-01T00:00:00.000Z" },
        )
        return Fixture(controller, favorites, source)
    }

    @Test
    fun toggleWithoutUrlAsksToResolveFirst() = runBlocking {
        val f = fixture()

        f.controller.toggleFavorite()

        assertEquals("Resolve a URL first.", f.controller.message)
        assertNull(f.controller.isFavorite)
    }

    @Test
    fun addFavoriteShowsSavedStateAndChecksOnlyThatUrl() = runBlocking {
        val f = fixture()

        f.controller.addFavorite("Lofi Girl", "https://www.twitch.tv/lofigirl/")

        assertEquals("Saved 'Lofi Girl' to My List.", f.controller.message)
        assertEquals(setOf("https://twitch.tv/lofigirl"), f.controller.favoriteUrls)
        assertEquals(listOf("https://twitch.tv/lofigirl"), f.source.single)
        assertTrue(f.source.bulk.isEmpty(), "adding one favorite must not recheck the whole list")
        assertEquals(listOf("Lofi Girl"), f.favorites.getFavorites().map { it.streamerName })
        assertEquals(listOf("https://twitch.tv/lofigirl"), f.controller.streams.value.map { it.url })
    }

    @Test
    fun secondSpellingOfSameChannelCountsAsAlreadySaved() = runBlocking {
        val f = fixture()

        f.controller.addFavorite("Lofi Girl", "https://www.twitch.tv/lofigirl/")
        f.controller.addFavorite("Other Name", "http://twitch.tv/lofigirl?utm_source=share")

        assertEquals("'Other Name' is already in My List.", f.controller.message)
        assertEquals(1, f.favorites.getFavorites().size)
        assertEquals(listOf("https://twitch.tv/lofigirl"), f.source.single)
    }

    @Test
    fun toggleFavoriteAddsThenRemoves() = runBlocking {
        val f = fixture()
        val url = "https://www.twitch.tv/lofigirl"
        f.controller.onCurrentUrlChanged(url)
        assertEquals(false, f.controller.isFavorite)

        f.controller.toggleFavorite("Lofi Girl")
        assertEquals(true, f.controller.isFavorite)
        assertEquals("Saved to My List.", f.controller.message)
        assertEquals(listOf("https://twitch.tv/lofigirl"), f.controller.streams.value.map { it.url })

        f.controller.toggleFavorite()
        assertEquals(false, f.controller.isFavorite)
        assertEquals("Removed from My List.", f.controller.message)
        assertTrue(f.controller.streams.value.isEmpty())
        assertTrue(f.favorites.getFavorites().isEmpty())
    }

    @Test
    fun removeFavoriteDropsTheRowAndTheUrlAtOnce() = runBlocking {
        val f = fixture()
        f.controller.addFavorite("Lofi Girl", "https://twitch.tv/lofigirl")
        val id = f.favorites.getFavorites().single().id

        f.controller.removeFavorite(id)

        assertEquals("Removed from My List.", f.controller.message)
        assertTrue(f.controller.favoriteUrls.isEmpty())
        assertTrue(f.controller.streams.value.isEmpty())
        assertTrue(f.favorites.getFavorites().isEmpty())
    }

    @Test
    fun savedCheckIgnoresUrlSpelling() = runBlocking {
        val f = fixture()

        f.controller.addFavorite("Lofi Girl", "https://www.twitch.tv/lofigirl")

        assertTrue(f.controller.isFavoriteUrl("http://www.twitch.tv/lofigirl/"))
    }

    @Test
    fun exportWritesTheV1BackupPayload() = runBlocking {
        val f = fixture()
        f.controller.addFavorite("Lofi Girl", "https://twitch.tv/lofigirl")
        val io = FakeIo()

        f.controller.exportTo(io)

        assertEquals("Exported 1 favorite(s).", f.controller.message)
        assertTrue(io.text.contains("\"streamer_name\": \"Lofi Girl\""))
        assertTrue(io.text.contains("\"original_url\": \"https://twitch.tv/lofigirl\""))
        assertTrue(io.text.contains("\"exportedAt\": \"2026-01-01T00:00:00.000Z\""))
    }

    @Test
    fun importLoadsFavoritesAndUpdatesMembership() = runBlocking {
        val f = fixture()
        val io = FakeIo(
            """{"favorites":[{"streamer_name":"xqc","original_url":"https://kick.com/xqc"}]}""",
        )

        f.controller.importFrom(io)

        assertEquals("Imported 1, skipped 0.", f.controller.message)
        assertTrue(f.controller.isFavoriteUrl("https://www.kick.com/xqc/"))
        assertEquals(listOf("xqc"), f.favorites.getFavorites().map { it.streamerName })
    }

    @Test
    fun invalidBackupReportsImportFailed() = runBlocking {
        val f = fixture()
        val io = FakeIo("not json")

        f.controller.importFrom(io)

        assertTrue(
            f.controller.message?.startsWith("Import failed:") == true,
            "unexpected message: ${f.controller.message}",
        )
        assertFalse(f.controller.busy)
    }
}
