package com.snowballons.tukiwatch

import androidx.compose.ui.res.stringResource
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.snowballons.tukiwatch.catalog.SiteCatalog
import com.snowballons.tukiwatch.liveness.autoRefreshLoop
import com.snowballons.tukiwatch.net.OFFLINE_MESSAGE
import com.snowballons.tukiwatch.net.networkErrorDetails
import com.snowballons.tukiwatch.prefs.Prefs
import com.snowballons.tukiwatch.ui.AddScreen
import com.snowballons.tukiwatch.ui.DiscoverScreen
import com.snowballons.tukiwatch.ui.HomeScreen
import com.snowballons.tukiwatch.ui.LibraryScreen
import com.snowballons.tukiwatch.ui.PrivacyPolicyScreen
import com.snowballons.tukiwatch.ui.TermsOfServiceScreen
import com.snowballons.tukiwatch.ui.rememberHaptics
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

@Composable
internal fun getTimeGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> stringResource(R.string.greeting_morning)
        hour < 17 -> stringResource(R.string.greeting_afternoon)
        else -> stringResource(R.string.greeting_evening)
    }
}
