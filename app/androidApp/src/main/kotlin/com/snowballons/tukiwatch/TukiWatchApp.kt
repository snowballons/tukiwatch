package com.snowballons.tukiwatch

import android.app.Application
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import com.snowballons.tukiwatch.db.FavoritesRepository
import com.snowballons.tukiwatch.db.createFavoritesDriver
import com.snowballons.tukiwatch.liveness.JsonFileLivenessCache
import com.snowballons.tukiwatch.liveness.LivenessRepository
import com.snowballons.tukiwatch.liveness.StreamlinkLivenessSource
import com.snowballons.tukiwatch.prefs.AndroidTokenCipher
import com.snowballons.tukiwatch.prefs.PrefsRepository
import com.snowballons.tukiwatch.prefs.createPrefsDataStore
import java.io.File
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

// Starts Chaquopy once at process start and warms the Streamlink session
// (import + singleton) on a background thread. Extract taps then hit a
// ready session instead of paying cold-start cost.
//
// Owns the Phase 2 singletons: one SQLDelight driver, one DataStore, and one
// StreamEngine shared by the player and the liveness ticker (Chaquopy's Python
// session is process-global, so a second engine would buy nothing).
class TukiWatchApp : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * Completed once Chaquopy is up. `Python.start` blocks for about a second on
     * slow hardware, so it runs on [appScope] instead of the main thread; every
     * engine call waits on this gate rather than the first frame paying for it.
     */
    private val pythonStarted = CompletableDeferred<Unit>()

    val engine: ChaquopyStreamEngine by lazy {
        ChaquopyStreamEngine(this, awaitPython = { pythonStarted.await() })
    }

    val favorites: FavoritesRepository by lazy {
        FavoritesRepository(createFavoritesDriver(this), Dispatchers.IO)
    }

    val prefs: PrefsRepository by lazy {
        PrefsRepository(createPrefsDataStore(this), AndroidTokenCipher())
    }

    val connectivity: AndroidDeviceConnectivity by lazy { AndroidDeviceConnectivity(this) }

    var activePlayer: androidx.media3.exoplayer.ExoPlayer? = null
    var activeStreamTitle: String? = null
    var activeStreamerName: String? = null

    val liveness: LivenessRepository by lazy {
        LivenessRepository(
            favorites = favorites,
            source = StreamlinkLivenessSource(engine),
            nowMs = { System.currentTimeMillis() },
            connectivity = connectivity,
            dispatcher = Dispatchers.IO,
            cache = JsonFileLivenessCache(File(filesDir, "liveness_cache.json")),
        )
    }

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            try {
                if (!Python.isStarted()) Python.start(AndroidPlatform(this@TukiWatchApp))
            } catch (_: Throwable) {
                // A failed start is reported by the first engine call, which
                // returns its own bridge error.
            } finally {
                pythonStarted.complete(Unit)
            }
            liveness.preload()
            try {
                val module = Python.getInstance().getModule("stream_engine")
                module.callAttr("warmup")
            } catch (_: Exception) {
                // Warmup is best-effort; first Extract will cold-start instead.
            }
        }
    }
}
