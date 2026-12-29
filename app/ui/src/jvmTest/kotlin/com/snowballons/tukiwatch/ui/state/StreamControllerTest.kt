package com.snowballons.tukiwatch.ui.state

import com.snowballons.tukiwatch.EngineResult
import com.snowballons.tukiwatch.StreamEngine
import com.snowballons.tukiwatch.StreamItem
import com.snowballons.tukiwatch.StreamStatus
import com.snowballons.tukiwatch.net.NETWORK_ERROR_CLASS
import com.snowballons.tukiwatch.net.OFFLINE_MESSAGE
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The controller is the Android player's logic, moved out of the ViewModel so
 * it can be tested without an emulator. An unconfined scope makes the resolve
 * coroutine finish synchronously against the fake engine.
 */
class StreamControllerTest {
    private val h264 = StreamItem(
        quality = "h264_720",
        kind = "HLS",
        playableDirect = true,
        url = "https://cdn/h264.m3u8",
    )
    private val h265 = StreamItem(
        quality = "h265_1080",
        kind = "HLS",
        playableDirect = true,
        url = "https://cdn/h265.m3u8",
    )

    private fun controller(
        engine: StreamEngine,
        player: FakePlayer = FakePlayer(),
        now: () -> Long = { 0L },
        offline: () -> Boolean = { false },
    ) = StreamController(
        engine = engine,
        player = player,
        scope = CoroutineScope(Dispatchers.Unconfined),
        nowMs = now,
        isOffline = offline,
    )

    @Test
    fun resolvePlaysH264First() {
        val engine = FakeEngine(online(h265, h264))
        val player = FakePlayer()
        val c = controller(engine, player)

        c.resolveAndPlay("https://www.twitch.tv/x")

        assertEquals("h264_720", player.played.single().quality)
        assertEquals("Playing h264_720 (HLS)", c.status)
        assertFalse(c.extracting)
        assertNull(c.errorDetails)
    }

    @Test
    fun orderedQualitiesPutH264FirstThenAlphabetical() {
        val engine = FakeEngine(online(h265, h264, h265.copy(quality = "best")))
        val c = controller(engine)

        c.resolveAndPlay("https://www.twitch.tv/x")

        assertEquals(listOf("h264_720", "best", "h265_1080"), c.orderedQualities().map { it.quality })
    }

    @Test
    fun offlineStreamDoesNotTouchThePlayer() {
        val engine = FakeEngine(
            EngineResult(status = "offline", author = "lofigirl"),
        )
        val player = FakePlayer()
        val c = controller(engine, player)

        c.resolveAndPlay("https://www.twitch.tv/lofigirl")

        assertEquals("Stream is offline (lofigirl)", c.status)
        assertTrue(player.played.isEmpty())
    }

    @Test
    fun structuredErrorSurfacesInState() {
        val engine = FakeEngine(
            EngineResult(
                status = "error",
                error = "no_plugin",
                message = "no plugin for host",
                errorDetails = com.snowballons.tukiwatch.ErrorDetails(
                    type = "no_plugin",
                    error = "No plugin",
                    message = "no plugin for host",
                ),
            ),
        )
        val c = controller(engine)

        c.resolveAndPlay("https://example.com/stream")

        assertEquals("Could not load this stream.", c.status)
        assertNotNull(c.errorDetails)
        assertNull(c.selected)
    }

    @Test
    fun offlinePreflightSkipsEngineAndShowsFriendlyError() {
        val engine = FakeEngine(online(h264))
        val player = FakePlayer()
        val c = controller(engine, player, offline = { true })

        c.resolveAndPlay("https://www.twitch.tv/x")

        assertEquals(0, engine.resolveCalls)
        assertTrue(player.played.isEmpty())
        assertFalse(c.extracting)
        assertEquals(OFFLINE_MESSAGE, c.status)
        assertEquals(NETWORK_ERROR_CLASS, c.errorDetails?.errorClass)
        assertEquals(OFFLINE_MESSAGE, c.errorDetails?.message)
    }

    @Test
    fun engineExceptionClearsExtractingAndShowsError() {
        val engine = FakeEngine(online(h264)).apply {
            failure = IllegalStateException("bridge died")
        }
        val c = controller(engine)

        c.resolveAndPlay("https://example.com/stream")

        assertFalse(c.extracting)
        assertEquals("Could not load this stream.", c.status)
        assertTrue(c.errorDetails?.message.orEmpty().contains("bridge died"))
    }

    @Test
    fun networkPlayerFailureShowsOfflineError() {
        val c = controller(FakeEngine(online(h264)))
        c.resolveAndPlay("https://www.twitch.tv/x")

        c.onPlayerFailure(PlayerFailure.NETWORK, "CONNECTION_FAILED")

        assertEquals(OFFLINE_MESSAGE, c.status)
        assertEquals(NETWORK_ERROR_CLASS, c.errorDetails?.errorClass)
        assertNull(c.playerError)
    }

    @Test
    fun freshCachePlaysImmediatelyAndRefreshesSilently() {
        val engine = FakeEngine(online(h264))
        val player = FakePlayer()
        val c = controller(engine, player)

        c.resolveAndPlay("https://www.twitch.tv/x")
        c.resolveAndPlay("https://www.twitch.tv/x")

        // First resolve + the cache-hit silent refresh; the cache hit itself
        // does not wait on the engine.
        assertEquals(2, engine.resolveCalls)
        assertEquals(2, player.played.size)
        assertEquals("Playing from cache (1 qualities)", c.status)
    }

    @Test
    fun staleCacheRefreshesBeforePlaying() {
        var now = 0L
        val engine = FakeEngine(online(h264))
        val player = FakePlayer()
        val c = controller(engine, player, now = { now })

        c.resolveAndPlay("https://www.twitch.tv/x")
        now = StreamController.CACHE_TTL_MS + 1
        c.resolveAndPlay("https://www.twitch.tv/x")

        assertEquals(2, engine.resolveCalls)
        assertEquals("Playing h264_720 (HLS)", c.status)
    }

    @Test
    fun switchingStreamsImmediatelyClearsStaleState() {
        val player = FakePlayer()
        val c = controller(FakeEngine(online(h264)), player)

        c.resolveAndPlay("https://www.twitch.tv/streamerA")
        assertEquals("h264_720", c.selected?.quality)
        assertTrue(player.playWhenReady)

        // Switch to streamerB with placeholder details
        c.resolveAndPlay(
            targetUrl = "https://www.tiktok.com/@streamerB/live",
            placeholderTitle = "Custom Title B",
            placeholderAuthor = "streamerB",
        )

        assertEquals("streamerB", c.metadata?.author)
        assertEquals("https://www.tiktok.com/@streamerB/live", c.url)
    }

    @Test
    fun backgroundPauseOnlyResumesWhenItPaused() {
        val player = FakePlayer()
        val c = controller(FakeEngine(online(h264)), player)
        c.resolveAndPlay("https://www.twitch.tv/x")

        c.onPauseBackground()
        assertEquals("Paused (background)", c.status)
        assertFalse(player.playWhenReady)

        c.onResumeForeground()
        assertEquals("Playing h264_720 (HLS)", c.status)
        assertTrue(player.playWhenReady)
    }

    @Test
    fun manualStopStaysStoppedAfterResume() {
        val player = FakePlayer()
        val c = controller(FakeEngine(online(h264)), player)
        c.resolveAndPlay("https://www.twitch.tv/x")

        c.stop()
        c.onResumeForeground()

        assertEquals("Stopped", c.status)
        assertFalse(player.playWhenReady)
    }

    @Test
    fun codecFailureFallsBackToH264Once() {
        val engine = FakeEngine(online(h264, h265))
        val player = FakePlayer()
        val c = controller(engine, player)
        c.resolveAndPlay("https://www.twitch.tv/x")
        c.play(h265)

        c.onPlayerFailure(PlayerFailure.CODEC_UNSUPPORTED, "DECODER_INIT_FAILED: hevc")

        assertEquals("h264_720", c.selected?.quality)
        assertTrue(c.status.startsWith("Codec unsupported here"))
        assertNull(c.playerError)
    }

    @Test
    fun codecFailureWithoutAlternativeReportsThePlayerError() {
        val c = controller(FakeEngine(online(h264)))
        c.resolveAndPlay("https://www.twitch.tv/x")

        c.onPlayerFailure(PlayerFailure.CODEC_UNSUPPORTED, "DECODER_INIT_FAILED: hevc")

        assertEquals("This stream format is not supported on this device.", c.playerError)
        assertTrue(c.errorDetails?.message.orEmpty().contains("DECODER_INIT_FAILED"))
    }

    @Test
    fun accessDeniedDropsTheCachedUrlAndResolvesOnce() {
        val engine = FakeEngine(online(h264))
        val player = FakePlayer()
        val c = controller(engine, player)
        c.resolveAndPlay("https://www.twitch.tv/x")
        assertEquals(1, engine.resolveCalls)

        c.onPlayerFailure(PlayerFailure.ACCESS_DENIED, "BAD_HTTP_STATUS: 403")

        assertEquals(2, engine.resolveCalls)
        assertNull(c.playerError)
        assertEquals("Playing h264_720 (HLS)", c.status)
    }

    @Test
    fun repeatedAccessDeniedStopsRetryingAndReportsTheError() {
        val engine = FakeEngine(online(h264))
        val c = controller(engine)
        c.resolveAndPlay("https://www.twitch.tv/x")

        c.onPlayerFailure(PlayerFailure.ACCESS_DENIED, "BAD_HTTP_STATUS: 403")
        c.onPlayerFailure(PlayerFailure.ACCESS_DENIED, "BAD_HTTP_STATUS: 403")

        assertEquals(2, engine.resolveCalls)
        assertEquals("This stream cannot be played right now.", c.playerError)
        assertTrue(c.errorDetails?.message.orEmpty().contains("BAD_HTTP_STATUS"))
    }

    @Test
    fun behindLiveWindowSeeksThenReResolvesAfterRetries() {
        val engine = FakeEngine(online(h264))
        val player = FakePlayer()
        val c = controller(engine, player)
        c.resolveAndPlay("https://www.twitch.tv/x")

        repeat(3) {
            c.onPlayerFailure(PlayerFailure.BEHIND_LIVE_WINDOW, "behind")
        }
        assertEquals(3, player.seekToLiveEdgeCalls)
        assertTrue(c.status.startsWith("Reconnected to live edge"))

        c.onPlayerFailure(PlayerFailure.BEHIND_LIVE_WINDOW, "behind")
        assertEquals(2, engine.resolveCalls)
        assertEquals("Playing h264_720 (HLS)", c.status)
    }

    private fun online(vararg items: StreamItem) =
        EngineResult(
            status = "online",
            streams = items.toList(),
            timings = com.snowballons.tukiwatch.EngineTimings(
                totalMs = 12.0,
                streamsMs = 3.0,
            ),
        )

    private class FakeEngine(var result: EngineResult) : StreamEngine {
        var resolveCalls = 0
        var failure: Throwable? = null

        override suspend fun listStreams(
            url: String,
            optionsJson: String,
            wanted: String,
        ): EngineResult = result

        override suspend fun resolveDetails(
            url: String,
            optionsJson: String,
            wanted: String,
        ): EngineResult {
            resolveCalls++
            failure?.let { throw it }
            return result
        }

        override suspend fun checkStatus(url: String, optionsJson: String): StreamStatus =
            StreamStatus(url = url)

        override fun version(): String = "fake"
    }

    private class FakePlayer : StreamPlayer {
        val played = mutableListOf<StreamItem>()
        var playWhenReady = false
        var seekToLiveEdgeCalls = 0
        private var prepared = false

        override fun play(item: StreamItem) {
            played += item
            prepared = true
            playWhenReady = true
        }

        override fun stop() {
            playWhenReady = false
            prepared = false
        }

        override fun pause(): Boolean {
            if (!playWhenReady || !prepared) return false
            playWhenReady = false
            return true
        }

        override fun resume(): Boolean {
            if (!prepared) return false
            playWhenReady = true
            return true
        }

        override fun seekToLiveEdge() {
            seekToLiveEdgeCalls++
        }
    }
}
