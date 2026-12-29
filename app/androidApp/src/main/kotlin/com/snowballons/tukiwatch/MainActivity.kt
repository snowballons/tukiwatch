package com.snowballons.tukiwatch

import android.Manifest
import android.animation.ValueAnimator
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.view.WindowManager
import android.os.Bundle
import android.app.PictureInPictureParams
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.snowballons.tukiwatch.catalog.SiteCatalog
import com.snowballons.tukiwatch.liveness.autoRefreshLoop
import com.snowballons.tukiwatch.model.SharedUrl
import com.snowballons.tukiwatch.net.OFFLINE_MESSAGE
import com.snowballons.tukiwatch.net.networkErrorDetails
import com.snowballons.tukiwatch.prefs.Prefs
import com.snowballons.tukiwatch.ui.AddScreen
import com.snowballons.tukiwatch.ui.CustomSplashScreen
import com.snowballons.tukiwatch.ui.DiscoverScreen
import com.snowballons.tukiwatch.ui.HomeScreen
import com.snowballons.tukiwatch.ui.LibraryScreen
import com.snowballons.tukiwatch.ui.OnboardingScreen
import com.snowballons.tukiwatch.ui.PrivacyPolicyScreen
import com.snowballons.tukiwatch.ui.TermsOfServiceScreen
import com.snowballons.tukiwatch.ui.TukiWatchTheme
import com.snowballons.tukiwatch.ui.rememberHaptics
import com.snowballons.tukiwatch.ui.theme.tukiPaletteFor
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    /**
     * Tracks whether the full-screen player overlay is currently visible.
     * Set by [AppContent] via [LaunchedEffect]; changing it also refreshes the
     * PiP params so auto-enter is only armed while a stream is on screen.
     */
    var isPlayerActive = false
        set(value) {
            if (field == value) return
            field = value
            applyPipParams()
        }

    /** Auto PiP preference; mirrored from settings by [AppContent]. */
    var autoPipEnabled = false
        set(value) {
            if (field == value) return
            field = value
            applyPipParams()
        }

    /** True while the activity is hosted in a PiP window. Compose-observable. */
    var isInPip by mutableStateOf(false)
        private set

    /** Video bounds in window pixels; animates the PiP enter transition. */
    private var pipSourceRect: Rect? = null

    /** Actual stream aspect ratio, so the PiP window is not hard-coded 16:9. */
    private var pipAspectRatio: Rational = Rational(16, 9)

    private companion object {
        /** Widest ratio the platform accepts for a PiP window. */
        const val MAX_PIP_ASPECT = 2.39f
    }

    /**
     * URL delivered via share-sheet (ACTION_SEND) or deep link (tukiwatch:// /
     * https stream URL) that [AppContent] should open in the player.
     * Wrapped in state so Compose recomposes when a new intent arrives while
     * the activity is already running (singleTop onNewIntent path).
     */
    private val _pendingUrl = mutableStateOf<String?>(null)
    val pendingUrl: androidx.compose.runtime.State<String?> get() = _pendingUrl

    /** Called by [AppContent] after consuming the pending URL to prevent re-delivery. */
    fun consumePendingUrl() { _pendingUrl.value = null }

    /** Called by the player as its video surface moves or resizes. */
    fun updatePipSourceRect(rect: Rect) {
        if (rect == pipSourceRect) return
        pipSourceRect = rect
        applyPipParams()
    }

    /** Called by the player when Media3 reports a new video size. */
    fun updatePipAspectRatio(width: Int, height: Int) {
        if (width <= 0 || height <= 0) return
        // Android only accepts ratios between 1:2.39 and 2.39:1 for PiP windows.
        val ratio = width.toFloat() / height
        val rational = when {
            ratio > MAX_PIP_ASPECT -> Rational(239, 100)
            ratio < 1f / MAX_PIP_ASPECT -> Rational(100, 239)
            else -> Rational(width, height)
        }
        if (rational == pipAspectRatio) return
        pipAspectRatio = rational
        applyPipParams()
    }

    private fun pipEligible(): Boolean = isPlayerActive && autoPipEnabled && !isInPip

    private fun buildPipParams(): PictureInPictureParams {
        val builder = PictureInPictureParams.Builder().setAspectRatio(pipAspectRatio)
        pipSourceRect?.let { builder.setSourceRectHint(it) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            builder.setAutoEnterEnabled(pipEligible())
        }
        return builder.build()
    }

    /**
     * Pushes the current PiP state to the system. Auto-enter is sticky per
     * activity, so it must be explicitly disarmed when the player closes.
     */
    private fun applyPipParams() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        runCatching { setPictureInPictureParams(buildPipParams()) }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration,
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPip = isInPictureInPictureMode
        applyPipParams()
    }

    /**
     * Legacy PiP entry for Android 8–11. Android 12+ uses auto-enter instead,
     * which follows the system gesture rather than relying on this callback.
     */
    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S && pipEligible()) {
            enterPictureInPictureMode(buildPipParams())
        }
    }

    /**
     * Handle re-delivery of share/deep-link intent when the activity is already
     * running (singleTop — the OS calls onNewIntent instead of recreating).
     */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        _pendingUrl.value = extractStreamUrl(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Parse any intent that cold-started the app via share / deep link
        _pendingUrl.value = extractStreamUrl(intent)

        val app = application as TukiWatchApp
        setContent {
            val scope = rememberCoroutineScope()
            val prefs by app.prefs.prefs.collectAsStateWithLifecycle(
                initialValue = Prefs(themeId = "system", onboardingCompleted = true)
            )

            val palette = tukiPaletteFor(prefs.themeId, isSystemInDarkTheme())

            // The brand animation belongs to a cold process start. A second
            // Activity in the same process (task restore, share re-entry) opens
            // straight onto the app.
            var showSplash by rememberSaveable { mutableStateOf(splashPending.getAndSet(false)) }
            // Honour the system "remove animations" accessibility setting: the
            // splash then renders its settled frame instead of choreographing.
            val reduceMotion = remember { !ValueAnimator.areAnimatorsEnabled() }
            val systemBarsDark = palette.dark

            // Edge-to-edge: bars are transparent; only icon appearance tracks the
            // palette. Painting statusBarColor/navigationBarColor here used to
            // fight enableEdgeToEdge() and, on API < 35, stacked with Scaffold's
            // status-bar inset into a visible gap above every screen.
            val view = LocalView.current
            if (!view.isInEditMode) {
                SideEffect {
                    val window = (view.context as? Activity)?.window ?: return@SideEffect
                    // Content draws behind transparent status/nav bars, so it must
                    // also be allowed under the display cutout. DEFAULT reserves
                    // the cutout strip at the window level and clips content out
                    // of it — a hard constraint consumeWindowInsets cannot undo.
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        window.attributes = window.attributes.apply {
                            layoutInDisplayCutoutMode =
                                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                        }
                    }
                    // The splash is always a dark brand surface, so keep the
                    // system icons light while it is on screen regardless of
                    // the user's palette.
                    val lightSystemIcons = !showSplash && !systemBarsDark
                    WindowCompat.getInsetsController(window, view).apply {
                        isAppearanceLightStatusBars = lightSystemIcons
                        isAppearanceLightNavigationBars = lightSystemIcons
                    }
                }
            }

            TukiWatchTheme(palette = palette, hapticsEnabled = prefs.hapticsEnabled) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    if (!prefs.onboardingCompleted) {
                        OnboardingScreen(
                            onComplete = {
                                scope.launch { app.prefs.setOnboardingCompleted(true) }
                            }
                        )
                    } else {
                        AppContent(app = app, prefs = prefs, activity = this@MainActivity)
                    }

                    if (showSplash) {
                        CustomSplashScreen(
                            onFinish = { showSplash = false },
                            durationMs = 3000L,
                            reduceMotion = reduceMotion,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}

/** Cleared the first time a splash is set up, so later Activities skip it. */
private val splashPending = java.util.concurrent.atomic.AtomicBoolean(true)

private fun getTimeGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good Morning"
        hour < 17 -> "Good Afternoon"
        else -> "Good Evening"
    }
}

/**
 * Extracts a stream URL from an incoming intent (share-sheet or deep link).
 *
 * Handles three cases:
 * 1. **Share sheet** (`ACTION_SEND`, `text/plain`) — the shared text may be a
 *    plain URL or a sentence containing a URL; we extract the first http/https
 *    substring.
 * 2. **Custom scheme** (`tukiwatch://<encoded-url>`) — the path+host portion
 *    of the URI is the stream URL, URL-decoded automatically by [Uri.parse].
 * 3. **Web URL interception** (`ACTION_VIEW`, http/https) — the data URI is
 *    the stream page URL (e.g. https://www.twitch.tv/ninja).
 *
 * Returns `null` if no valid URL can be extracted.
 */
private fun extractStreamUrl(intent: Intent?): String? {
    if (intent == null) return null
    return when (intent.action) {
        // The parsing rules live in :shared so they carry unit tests.
        Intent.ACTION_SEND ->
            SharedUrl.fromSharedText(intent.getStringExtra(Intent.EXTRA_TEXT))
        Intent.ACTION_VIEW -> {
            val uri = intent.data ?: return null
            when (uri.scheme?.lowercase()) {
                // Uri.parse decodes percent-encoded characters already, so the
                // scheme-specific part is the raw stream URL.
                "tukiwatch" -> SharedUrl.fromTukiwatchLink(uri.schemeSpecificPart)
                "http", "https" -> SharedUrl.fromWebLink(uri.toString())
                else -> null
            }
        }
        else -> null
    }
}

@Composable
fun AppContent(
    app: TukiWatchApp,
    prefs: Prefs,
    activity: MainActivity? = null,
    streamVm: StreamViewModel = viewModel(),
    libraryVm: LibraryViewModel = viewModel(),
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = rememberHaptics()

    // Animated Snackbar host — surfaces all libraryVm feedback messages
    val snackbarHostState = remember { SnackbarHostState() }
    val libraryMessage = libraryVm.controller.message
    LaunchedEffect(libraryMessage) {
        libraryMessage?.let { msg ->
            snackbarHostState.showSnackbar(message = msg)
            libraryVm.controller.clearMessage()
        }
    }

    // Foreground liveness cadence, driven by the Live updates settings. Manual
    // (interval 0) or auto-check off means a single check, no loop.
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, prefs.autoCheckFavorites, prefs.checkIntervalMinutes) {
        if (!prefs.autoCheckFavorites || prefs.checkIntervalMinutes <= 0) {
            app.liveness.refresh()
            return@LaunchedEffect
        }
        val intervalMs = prefs.checkIntervalMinutes * 60_000L
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            app.liveness.autoRefreshLoop(intervalMs)
        }
    }

    // Preferred rendition selection mirrored from settings.
    LaunchedEffect(prefs.preferredQuality) {
        streamVm.controller.preferredQuality = prefs.preferredQuality
    }

    // External links (GitHub, legal, support).
    val openUrl: (String) -> Unit = { url ->
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    .apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            )
        } catch (_: Exception) {
        }
    }

    // Keep URL in sync between player and library controller
    LaunchedEffect(streamVm.controller.url) {
        libraryVm.onCurrentUrlChanged(streamVm.controller.url)
    }

    var activeTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    val tabStateHolder = rememberSaveableStateHolder()
    var activeOverlay by rememberSaveable { mutableStateOf<OverlayScreen?>(null) }
    // "Collapsed" is a separate state from "closed": the player keeps running
    // as a mini card while the tabs underneath stay usable.
    var miniPlayer by rememberSaveable { mutableStateOf(false) }
    val homeListState = rememberLazyListState()
    val homeGridState = rememberLazyGridState()
    val libraryListState = rememberLazyListState()

    // Inform MainActivity whether the player overlay is active so it can enter PiP on Home press
    val mainActivity = context as? MainActivity
    LaunchedEffect(activeOverlay) {
        mainActivity?.isPlayerActive = (activeOverlay == OverlayScreen.PLAYER)
    }
    LaunchedEffect(prefs.autoPip) {
        mainActivity?.autoPipEnabled = prefs.autoPip
    }

    // Consume any URL delivered via share-sheet or deep link and open the player.
    // pendingUrl is a Compose State held on MainActivity, so recomposition triggers when
    // a new intent arrives while the app is already running (singleTop onNewIntent path).
    val pendingUrl by (activity?.pendingUrl ?: remember { mutableStateOf(null) })
    LaunchedEffect(pendingUrl) {
        pendingUrl?.let { url ->
            streamVm.controller.resolveAndPlay(
                targetUrl = url,
                placeholderTitle = null,
                placeholderAuthor = null,
                placeholderPlatform = null,
            )
            miniPlayer = false
            activeOverlay = OverlayScreen.PLAYER
            // Clear so the same URL is not re-played on recomposition
            activity?.consumePendingUrl()
        }
    }

    // The playback foreground service shows a control notification. Android 13+
    // needs POST_NOTIFICATIONS granted at runtime for it to be visible.
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }
    LaunchedEffect(prefs.backgroundPlayback) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            prefs.backgroundPlayback &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Streams & liveness state
    val streams by libraryVm.controller.streams.collectAsStateWithLifecycle()
    val loading by libraryVm.controller.loading.collectAsStateWithLifecycle()
    val degraded by libraryVm.controller.degraded.collectAsStateWithLifecycle()
    val offline by app.connectivity.isOffline.collectAsStateWithLifecycle()

    // Refresh once when the phone regains internet, so stale offline rows update
    // without waiting for the 5-minute loop.
    var wasOffline by remember { mutableStateOf(false) }
    LaunchedEffect(offline) {
        if (wasOffline && !offline) libraryVm.refresh()
        wasOffline = offline
    }

    // Add screen preview state
    var resolvingPreview by remember { mutableStateOf(false) }
    var previewResult by remember { mutableStateOf<EngineResult?>(null) }
    // Set by Discover, consumed once by AddScreen when it enters composition.
    var pendingAddSiteId by remember { mutableStateOf<String?>(null) }
    var pendingAddUrl by remember { mutableStateOf<String?>(null) }

    val previewTarget: (String) -> Unit = { targetUrl ->
        if (offline) {
            val details = networkErrorDetails()
            previewResult = EngineResult(
                status = "error",
                error = "plugin_error",
                message = OFFLINE_MESSAGE,
                originalUrl = targetUrl,
                errorDetails = details,
            )
        } else {
            scope.launch {
                resolvingPreview = true
                previewResult = withContext(Dispatchers.IO) {
                    runCatching {
                        app.engine.resolveDetails(targetUrl, "{}", "all")
                    }.getOrNull()
                }
                resolvingPreview = false
            }
        }
    }

    val onPlayStream: (String) -> Unit = { targetUrl ->
        val author = previewResult?.takeIf { it.originalUrl == targetUrl }?.author
        val title = previewResult?.takeIf { it.originalUrl == targetUrl }?.title
        val platform = previewResult?.takeIf { it.originalUrl == targetUrl }?.platform
        streamVm.controller.resolveAndPlay(
            targetUrl = targetUrl,
            placeholderTitle = title,
            placeholderAuthor = author,
            placeholderPlatform = platform,
        )
        miniPlayer = false
        activeOverlay = OverlayScreen.PLAYER
    }

    val onPlayLiveStream: (com.snowballons.tukiwatch.liveness.LiveStream) -> Unit = { stream ->
        streamVm.controller.resolveAndPlay(
            targetUrl = stream.url,
            placeholderTitle = stream.title,
            placeholderAuthor = stream.streamerName.takeIf { it.isNotBlank() } ?: stream.author,
            placeholderPlatform = stream.platform,
        )
        miniPlayer = false
        activeOverlay = OverlayScreen.PLAYER
    }

    // Leaving the player collapses it to the mini card so playback survives tab
    // switches. Only the explicit stop action kills the stream (or the setting
    // turning the mini player off).
    val minimizePlayer: () -> Unit = {
        if (prefs.inAppMiniPlayer) {
            miniPlayer = true
            activeOverlay = null
        } else {
            streamVm.controller.stop()
            miniPlayer = false
            activeOverlay = null
        }
    }

    val closePlayer: () -> Unit = {
        streamVm.controller.stop()
        miniPlayer = false
        activeOverlay = null
    }

    // Back handling: player -> overlay -> HOME tab -> mini card -> exit app
    BackHandler(
        enabled = activeOverlay != null || activeTab != MainTab.HOME || miniPlayer
    ) {
        when {
            activeOverlay == OverlayScreen.PLAYER -> minimizePlayer()
            activeOverlay != null -> activeOverlay = null
            activeTab != MainTab.HOME -> activeTab = MainTab.HOME
            else -> closePlayer()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(snackbarData = data)
                }
            },
            bottomBar = {
                if (activeOverlay == null) {
                    // No reserved strip above the bar: the mini card is a true
                    // overlay that covers only its own 160x90 slot, so screen
                    // content keeps flowing behind it.
                    FloatingBottomBar(
                        selected = activeTab,
                        onSelect = { activeTab = it },
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    // The player manages its own insets (it goes full-bleed), so
                    // adding the scaffold padding here would double the safe area.
                    .then(
                        if (activeOverlay == OverlayScreen.PLAYER) Modifier
                        else Modifier
                            .padding(innerPadding)
                            // Mark the scaffold insets as consumed so nested screens
                            // cannot re-apply the same status-bar inset on top.
                            .consumeWindowInsets(innerPadding)
                    )
            ) {
                when (activeOverlay) {
                    // Composed above this scaffold instead; see the note below.
                    OverlayScreen.PLAYER -> Unit
                    OverlayScreen.PRIVACY -> {
                        PrivacyPolicyScreen(
                            onBack = { activeOverlay = null }
                        )
                    }
                    OverlayScreen.TERMS -> {
                        TermsOfServiceScreen(
                            onBack = { activeOverlay = null }
                        )
                    }
                    null -> {
                        // Each tab keeps its saved screen state (queries, filters,
                        // Add form, Discover scroll) while another tab is shown.
                        tabStateHolder.SaveableStateProvider(activeTab) {
                        when (activeTab) {
                            MainTab.HOME -> {
                                HomeScreen(
                                    streams = streams,
                                    loading = loading,
                                    degraded = degraded,
                                    offline = offline,
                                    hasFavorites = libraryVm.controller.favoriteUrls.isNotEmpty(),
                                    greeting = getTimeGreeting(),
                                    layout = prefs.homeLayout,
                                    onLayoutChange = { layout ->
                                        scope.launch { app.prefs.setHomeLayout(layout) }
                                    },
                                    onRefresh = { libraryVm.refresh() },
                                    onStreamClick = { stream -> onPlayLiveStream(stream) },
                                    listState = homeListState,
                                    gridState = homeGridState,
                                )
                            }
                            MainTab.MY_LIST -> {
                                LibraryScreen(
                                    streams = streams,
                                    loading = loading,
                                    degraded = degraded,
                                    offline = offline,
                                    busy = libraryVm.controller.busy,
                                    showOffline = prefs.showOfflineChannels,
                                    sort = prefs.myListSort,
                                    onRefresh = { libraryVm.refresh() },
                                    onDeleteFavorite = { id -> libraryVm.removeFavorite(id) },
                                    onStreamClick = { stream -> onPlayLiveStream(stream) },
                                    listState = libraryListState,
                                )
                            }
                            MainTab.ADD -> {
                                AddScreen(
                                    onPreview = previewTarget,
                                    onSaveFavorite = { name, url ->
                                        libraryVm.addFavorite(name, url)
                                    },
                                    onPlayUrl = { targetUrl ->
                                        onPlayStream(targetUrl)
                                    },
                                    resolving = resolvingPreview,
                                    previewResult = previewResult,
                                    statusMessage = libraryVm.controller.message,
                                    isFavorite = { url ->
                                        libraryVm.controller.isFavoriteUrl(url)
                                    },
                                    offline = offline,
                                    initialSite = SiteCatalog.find(pendingAddSiteId),
                                    initialUrl = pendingAddUrl,
                                    onInitialSiteConsumed = {
                                        pendingAddSiteId = null
                                        pendingAddUrl = null
                                    },
                                    onOpenDiscover = { activeTab = MainTab.DISCOVER },
                                )
                            }
                            MainTab.DISCOVER -> {
                                DiscoverScreen(
                                    onUseSite = { site ->
                                        pendingAddSiteId = site.id
                                        pendingAddUrl = null
                                        previewResult = null
                                        activeTab = MainTab.ADD
                                    },
                                    onAddConstant = { site, stream ->
                                        pendingAddSiteId = site.id
                                        pendingAddUrl = stream.url
                                        previewResult = null
                                        activeTab = MainTab.ADD
                                    },
                                )
                            }
                            MainTab.SETTINGS -> {
                                SettingsTab(
                                    app = app,
                                    prefs = prefs,
                                    streams = streams,
                                    streamVm = streamVm,
                                    libraryVm = libraryVm,
                                    scope = scope,
                                    onOpenOverlay = { overlay -> activeOverlay = overlay },
                                    onOpenUrl = openUrl,
                                )
                            }
                        }
                        }
                    }
                }
            }
        }

        // The player sits above the scaffold so its PlayerView — and the
        // decoded video surface — outlives every tab and overlay switch.
        // Collapsed, the same instance just renders as the mini card; nothing
        // is stopped or re-prepared until onClose.
        if (activeOverlay == OverlayScreen.PLAYER || miniPlayer) {
            val currentPlayingUrl = streamVm.controller.url
            val isFav = libraryVm.controller.isFavoriteUrl(currentPlayingUrl)
            FullPlayerScreen(
                onClose = closePlayer,
                onMinimize = minimizePlayer,
                onExpand = {
                    miniPlayer = false
                    activeOverlay = OverlayScreen.PLAYER
                },
                minimized = activeOverlay != OverlayScreen.PLAYER,
                isFavorite = isFav,
                onToggleFavorite = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    val author = streamVm.controller.metadata?.author
                    libraryVm.controller.toggleFavorite(author)
                },
                vm = streamVm,
                backgroundPlayback = prefs.backgroundPlayback,
                keepScreenAwake = prefs.keepScreenAwake,
                joinReminderMinutes = prefs.joinReminderMinutes,
                onDisableJoinReminder = {
                    scope.launch { app.prefs.setJoinReminderMinutes(0) }
                },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
