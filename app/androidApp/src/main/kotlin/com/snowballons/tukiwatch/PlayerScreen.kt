package com.snowballons.tukiwatch

import android.app.Activity
import android.content.pm.ActivityInfo
import android.graphics.Rect
import android.os.Build
import android.view.View
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.ui.PlayerView
import com.snowballons.tukiwatch.net.userMessage
import com.snowballons.tukiwatch.ui.StatusPill
import com.snowballons.tukiwatch.ui.StreamErrorCard
import com.snowballons.tukiwatch.ui.StreamUtils
import com.snowballons.tukiwatch.ui.TukiIcons
import com.snowballons.tukiwatch.ui.state.StreamController
import com.snowballons.tukiwatch.ui.theme.LocalTukiPalette
import com.snowballons.tukiwatch.ui.theme.PlatformColors
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** Controller views that only make sense for seekable (VOD) streams. */
private val timeBarViews = intArrayOf(
    androidx.media3.ui.R.id.exo_progress,
    androidx.media3.ui.R.id.exo_progress_placeholder,
    androidx.media3.ui.R.id.exo_position,
    androidx.media3.ui.R.id.exo_duration,
)

/**
 * Dedicated player screen for Phase 3, plus the in-app mini player.
 *
 * Renders 16:9 ExoPlayer surface, live stream details, quality switcher,
 * error handling, and intent launching for official apps.
 *
 * The video surface is a single stable composable slot: fullscreen,
 * picture-in-picture and the collapsed mini card only change the slot's size,
 * position and shape and hide the surrounding chrome, so the PlayerView (and
 * its surface) is never recreated when the layout mode changes. The host stays
 * composed while collapsed (the caller keeps it in the tree with
 * [minimized] = true), which is what lets the surface slide instead of
 * detaching and flashing black.
 */
// PlayerView's button toggles are marked UnstableApi in Media3. They are the
// documented way to hide the transport buttons; AndroidX's own opt-in marker is
// used here because lint reads that one.
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullPlayerScreen(
    onClose: () -> Unit,
    vm: StreamViewModel = viewModel(),
    isFavorite: Boolean? = null,
    onToggleFavorite: () -> Unit = {},
    /** Collapse into the mini card. Only [onClose] stops playback. */
    onMinimize: () -> Unit = onClose,
    /** Expand the collapsed card back to the full player. */
    onExpand: () -> Unit = {},
    /** Render as the floating mini card instead of the full player. */
    minimized: Boolean = false,
    modifier: Modifier = Modifier,
    backgroundPlayback: Boolean = false,
    keepScreenAwake: Boolean = true,
    /** Minutes of watching before the join-the-live-stream nudge; 0 = off. */
    joinReminderMinutes: Int = 10,
    /** "Don't remind me again" — the host persists 0 for [joinReminderMinutes]. */
    onDisableJoinReminder: () -> Unit = {},
) {
    val context = LocalContext.current
    val controller = vm.controller
    var showQualitySheet by remember { mutableStateOf(false) }

    // True while the stream is being handed to the platform's own app. The
    // pause that follows that launch must not be read as the user backgrounding
    // us, or background playback would keep playing over the official stream.
    var handingOff by remember { mutableStateOf(false) }

    // Keep the screen on while the player is active — unless the user opted out
    // or collapsed to the mini card (the phone may sleep behind it).
    val view = LocalView.current
    DisposableEffect(keepScreenAwake, minimized) {
        view.keepScreenOn = keepScreenAwake && !minimized
        onDispose { view.keepScreenOn = false }
    }

    // Fullscreen immersion state
    var isFullscreen by remember { mutableStateOf(false) }
    var showFullscreenInfo by remember { mutableStateOf(false) }
    val activity = context as? Activity
    val mainActivity = context as? MainActivity
    val isInPip = mainActivity?.isInPip == true
    // Full-bleed covers both immersive fullscreen and the PiP window: no
    // system-bar padding, no header, no info column. The mini card is never
    // full-bleed — it is just a small window over the app.
    val fullBleed = (isFullscreen || isInPip) && !minimized

    /** Applies immersive mode to the current window. Safe to call repeatedly. */
    fun applyImmersiveBars() {
        activity?.window?.let { win ->
            WindowInsetsControllerCompat(win, win.decorView).apply {
                hide(WindowInsetsCompat.Type.systemBars())
                systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        }
    }

    /** Hides system bars and locks landscape for a true fullscreen experience. */
    fun enterFullscreen() {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        activity?.window?.let { win ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                win.attributes = win.attributes.apply {
                    layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
        }
        applyImmersiveBars()
    }

    // The first hide request can land before the window has focus, and a
    // focus change (dialog, transient bar swipe) can bring the bars back.
    // Re-apply immersion whenever fullscreen is active or the window resumes
    // focus while fullscreen is still on.
    LaunchedEffect(isFullscreen) {
        if (isFullscreen) {
            applyImmersiveBars()
            delay(120)
            applyImmersiveBars()
        }
    }

    /**
     * Restores portrait/unspecified orientation and shows system bars.
     *
     * Cutout mode is restored to SHORT_EDGES (not DEFAULT): this app is
     * edge-to-edge and draws under the transparent status/nav bars, so it
     * must also be allowed to draw under the cutout in portrait. DEFAULT
     * forces the system to reserve the cutout strip at the window level and
     * clips content out of it — which can't be undone by consumeWindowInsets
     * because it's a hard window constraint, not an inset. That left a
     * persistent right-side gap on cutout devices after exiting fullscreen,
     * visible across every screen until the process restarted.
     */
    fun exitFullscreen() {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.window?.let { win ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                win.attributes = win.attributes.apply {
                    layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
            WindowInsetsControllerCompat(win, win.decorView)
                .show(WindowInsetsCompat.Type.systemBars())
        }
    }

    fun leaveFullscreen() {
        isFullscreen = false
        showFullscreenInfo = false
        exitFullscreen()
    }

    // Restore system bars/orientation when the player screen is dismissed
    DisposableEffect(Unit) {
        onDispose { if (isFullscreen) exitFullscreen() }
    }

    // Back exits fullscreen first; the app shell's handler closes the player.
    BackHandler(enabled = isFullscreen) { leaveFullscreen() }

    // Lifecycle observer to pause ExoPlayer in background and resume on return.
    // With background playback on, only the surface is released on pause so the
    // audio keeps going (best-effort; no foreground service yet).
    //
    // Entering PiP pauses the activity, so PiP must count as "still on screen"
    // or the floating window would freeze on the last frame.
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var playerView by remember { mutableStateOf<PlayerView?>(null) }

    LaunchedEffect(isInPip) {
        // The pause may land before onPictureInPictureModeChanged; resuming here
        // covers that ordering without resuming a stream the user paused.
        if (isInPip) vm.onResumeForeground()
    }

    val streamMetadata = controller.metadata
    val streamerName = streamMetadata?.author
        ?.takeIf { it.isNotBlank() && it.lowercase() != "live" && it.lowercase() != "video" }
        ?: StreamUtils.deriveStreamerName(controller.url)

    DisposableEffect(lifecycle, vm, backgroundPlayback, isInPip, isFullscreen, streamerName, streamMetadata) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    val inPip = isInPip || activity?.isInPictureInPictureMode == true
                    // A handoff already paused the stream and tore down the
                    // foreground service, so this pause needs no background work.
                    if (!handingOff) {
                        if (backgroundPlayback) {
                            if (vm.player.playWhenReady) {
                                PlaybackService.start(context, streamerName, streamMetadata?.title)
                            }
                        } else if (!inPip) {
                            vm.onPauseBackground()
                        }
                    }
                    playerView?.onPause()
                }
                Lifecycle.Event.ON_RESUME -> {
                    playerView?.onResume()
                    vm.onResumeForeground()
                    if (isFullscreen) applyImmersiveBars()
                    handingOff = false
                }
                else -> {}
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    // Keep the PiP window shaped like the actual stream instead of a fixed 16:9.
    var isLiveStream by remember { mutableStateOf(false) }
    DisposableEffect(vm.player) {
        fun syncLive() {
            isLiveStream = runCatching { vm.player.isCurrentMediaItemLive }.getOrDefault(false)
        }
        val listener = object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    mainActivity?.updatePipAspectRatio(videoSize.width, videoSize.height)
                }
            }
            override fun onPlaybackStateChanged(playbackState: Int) = syncLive()
            override fun onIsPlayingChanged(isPlaying: Boolean) = syncLive()
            override fun onMediaItemTransition(mediaItem: androidx.media3.common.MediaItem?, reason: Int) =
                syncLive()
            override fun onTracksChanged(tracks: androidx.media3.common.Tracks) = syncLive()
        }
        vm.player.addListener(listener)
        syncLive()
        onDispose { vm.player.removeListener(listener) }
    }

    val platform = streamMetadata?.platform ?: StreamUtils.detectPlatform(controller.url)
    val platformColor = PlatformColors.platformColor(platform)
    val palette = LocalTukiPalette.current

    /**
     * Hands the stream to the official app: pause without marking a background
     * pause (so returning does not auto-resume under the official app's audio)
     * and drop the foreground service if it is running. If nothing can handle
     * the intent, undo the pause so the handoff fails cleanly.
     */
    fun openOfficialStream() {
        handingOff = true
        val wasPlaying = vm.player.playWhenReady
        vm.player.pause()
        if (backgroundPlayback) PlaybackService.suspendPlayback(context)
        if (!PlatformLauncher.openInOfficialApp(context, platform, controller.url)) {
            // Nothing opened, so undo the handoff instead of leaving the user
            // on a silently paused player.
            handingOff = false
            if (wasPlaying) vm.player.play()
        }
    }

    // ---- Join-the-live-stream reminder ------------------------------------
    // Watching here is a preview; chat, raids and the rest of the live
    // experience live in the platform's own app. Count watch time only while
    // the stream is actually playing on the open player (not in the mini card,
    // not in PiP, not background audio) and nudge at most once per stream.
    val reminderIntervalMinutes = joinReminderMinutes.takeIf { it > 0 }
    var watchedSeconds by rememberSaveable(controller.url) { mutableStateOf(0) }
    var reminderSeen by rememberSaveable(controller.url) { mutableStateOf(false) }
    var showJoinReminder by rememberSaveable(controller.url) { mutableStateOf(false) }

    LaunchedEffect(reminderIntervalMinutes, minimized, isInPip, controller.url) {
        val minutes = reminderIntervalMinutes ?: return@LaunchedEffect
        if (minimized || isInPip || reminderSeen) return@LaunchedEffect
        val targetSeconds = minutes * 60
        while (watchedSeconds < targetSeconds) {
            delay(1_000)
            // RESUMED covers background playback: audio that keeps going while
            // the app is behind another one must not earn the nudge.
            val onScreen = lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
            if (vm.player.isPlaying && onScreen) watchedSeconds += 1
        }
        reminderSeen = true
        showJoinReminder = true
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                when {
                    // The card floats over whichever tab is showing behind it.
                    minimized -> Color.Transparent
                    fullBleed -> Color.Black
                    else -> MaterialTheme.colorScheme.background
                }
            )
    ) {
        // Insets stay as padding inside the chrome instead of padding the whole
        // container: the video rect and the mini-card rect must live in one
        // coordinate space, otherwise the slot cannot animate between them.
        val statusBarTop = WindowInsets.statusBars
            .asPaddingValues()
            .calculateTopPadding()
        val navigationBottom = WindowInsets.navigationBars
            .asPaddingValues()
            .calculateBottomPadding()

        // The header is a fixed 56dp in the normal layout; in fullscreen it is
        // an overlay and takes no space away from the video.
        val headerHeight = if (fullBleed) 0.dp else 56.dp
        val videoTop = if (fullBleed) 0.dp else statusBarTop + headerHeight
        val idealVideoHeight = maxWidth * 9f / 16f
        // Full-bleed (fullscreen and PiP) fits the video to the viewport and
        // centres it vertically, so a portrait screen letterboxes evenly
        // instead of pinning the picture to the top edge.
        val videoHeight = if (fullBleed) {
            minOf(maxHeight, idealVideoHeight)
        } else {
            minOf(idealVideoHeight, (maxHeight - videoTop).coerceAtLeast(0.dp))
        }
        val videoBaseY = if (fullBleed) (maxHeight - videoHeight) / 2 else videoTop
        val infoTop = videoTop + videoHeight
        val infoHeight = (maxHeight - infoTop).coerceAtLeast(0.dp)

        // Collapsed slot: a 160x90 card sitting just above the floating tab bar
        // (66dp tall, 10dp margin, one 8dp gap).
        val miniCardWidth = 160.dp
        val miniCardHeight = 90.dp
        val miniCardX = (maxWidth - miniCardWidth - 20.dp).coerceAtLeast(0.dp)
        val miniCardY = (
            maxHeight - miniCardHeight - navigationBottom - 76.dp - 8.dp
            ).coerceAtLeast(0.dp)

        val slideSpec = tween<Dp>(durationMillis = 260)
        val videoX by animateDpAsState(
            targetValue = if (minimized) miniCardX else 0.dp,
            animationSpec = slideSpec,
            label = "videoX",
        )
        val videoY by animateDpAsState(
            targetValue = if (minimized) miniCardY else videoBaseY,
            animationSpec = slideSpec,
            label = "videoY",
        )
        val videoSlotWidth by animateDpAsState(
            targetValue = if (minimized) miniCardWidth else maxWidth,
            animationSpec = slideSpec,
            label = "videoWidth",
        )
        val videoSlotHeight by animateDpAsState(
            targetValue = if (minimized) miniCardHeight else videoHeight,
            animationSpec = slideSpec,
            label = "videoHeight",
        )
        val videoCorner by animateDpAsState(
            targetValue = if (minimized) 14.dp else 0.dp,
            animationSpec = slideSpec,
            label = "videoCorner",
        )

        // Single video slot — one AndroidView call site for every layout mode.
        Box(
            modifier = Modifier
                .offset(x = videoX, y = videoY)
                .size(width = videoSlotWidth, height = videoSlotHeight)
                .then(
                    if (minimized) {
                        Modifier.shadow(12.dp, RoundedCornerShape(videoCorner))
                    } else {
                        Modifier
                    }
                )
                .clip(RoundedCornerShape(videoCorner))
                .background(Color.Black)
                .onGloballyPositioned { coords ->
                    // Source rect hint drives the PiP enter animation; it must
                    // be the video bounds in window pixels, not the whole screen.
                    // The collapsed card reports nothing so it cannot arm PiP.
                    if (!isInPip && !minimized) {
                        val bounds = coords.boundsInWindow()
                        if (!bounds.isEmpty) {
                            mainActivity?.updatePipSourceRect(
                                Rect(
                                    bounds.left.roundToInt(),
                                    bounds.top.roundToInt(),
                                    bounds.right.roundToInt(),
                                    bounds.bottom.roundToInt(),
                                )
                            )
                        }
                    }
                }
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        this.player = vm.player
                        useController = true
                        setShowFastForwardButton(false)
                        setShowRewindButton(false)
                        setShowPreviousButton(false)
                        setShowNextButton(false)
                    }.also { playerView = it }
                },
                update = { view ->
                    view.useController = !isInPip && !minimized
                    // Live streams have no meaningful length or scrubbing: hide
                    // the time bar and the skip buttons, keep only play/pause.
                    view.setShowFastForwardButton(!isLiveStream)
                    view.setShowRewindButton(!isLiveStream)
                    view.setShowPreviousButton(false)
                    view.setShowNextButton(false)
                    val timeBarVisibility = if (isLiveStream) View.GONE else View.VISIBLE
                    timeBarViews.forEach { id ->
                        view.findViewById<View>(id)?.visibility = timeBarVisibility
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )

            if (isLiveStream && !minimized) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(palette.live.copy(alpha = 0.9f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "LIVE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }

            if (minimized) {
                // Tap anywhere on the card to expand; the stop button sits on
                // top of that tap target so closing never needs a long press.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            onClickLabel = "Expand player",
                            onClick = onExpand,
                        )
                )
                // A full 48dp touch target sits on top of the expand layer so
                // a near-miss on the 26dp button cannot open the player.
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(48.dp)
                        .clickable(onClickLabel = "Stop playback", onClick = onClose),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.6f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = TukiIcons.Close,
                            contentDescription = "Stop playback",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }

            // Spinner overlay while resolving or switching qualities
            if (controller.extracting && !minimized) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Loading stream…",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White
                        )
                    }
                }
            }
        }

        if (!fullBleed && !minimized) {
            // Header with collapse button, streamer title, platform tag,
            // favorite star and stop button.
            PlayerHeader(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = statusBarTop)
                    .fillMaxWidth()
                    .height(headerHeight)
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
                    ),
                streamerName = streamerName,
                platform = platform,
                platformColor = platformColor,
                isFavorite = isFavorite,
                isFullscreen = false,
                showInfo = false,
                onBack = {
                    showQualitySheet = false
                    onMinimize()
                },
                onClose = onClose,
                onToggleFavorite = onToggleFavorite,
                onToggleFullscreen = {
                    isFullscreen = true
                    enterFullscreen()
                },
                onToggleInfo = {},
            )

            // Scrollable stream information & quality selection
            StreamInfoContent(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(y = infoTop)
                    .fillMaxWidth()
                    .height(infoHeight)
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                controller = controller,
                streamMetadata = streamMetadata,
                streamerName = streamerName,
                platform = platform,
                platformColor = platformColor,
                isFavorite = isFavorite,
                onToggleFavorite = onToggleFavorite,
                onOpenQuality = { showQualitySheet = true },
                onOpenOfficialApp = { openOfficialStream() },
            )
        }

        if (isFullscreen && !isInPip && !minimized) {
            // Immersive chrome floats over the video instead of taking layout
            // space. Keep a minimum top inset: hidden system bars report 0 insets
            // until they are shown transiently, and the clock must never draw on
            // top of the header controls.
            val safeTop = WindowInsets.safeDrawing
                .asPaddingValues()
                .calculateTopPadding()
            PlayerHeader(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.72f), Color.Transparent)
                        )
                    )
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
                    )
                    .padding(top = maxOf(safeTop, 24.dp)),
                streamerName = streamerName,
                platform = platform,
                platformColor = platformColor,
                isFavorite = isFavorite,
                isFullscreen = true,
                showInfo = showFullscreenInfo,
                infoHasError = controller.playerError != null || controller.errorDetails != null,
                onBack = { leaveFullscreen() },
                onClose = onClose,
                onToggleFavorite = onToggleFavorite,
                onToggleFullscreen = { leaveFullscreen() },
                onToggleInfo = { showFullscreenInfo = !showFullscreenInfo },
                contentColor = Color.White,
            )
        }

        if (isFullscreen && !isInPip && !minimized && !showFullscreenInfo) {
            val fullscreenError = controller.errorDetails?.userMessage() ?: controller.playerError
            if (fullscreenError != null) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(16.dp)
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(
                                WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal
                            )
                        )
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.errorContainer)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = fullscreenError,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        onClick = { controller.resolveAndPlay(controller.url, forceRefresh = true) },
                    ) {
                        Text("Retry", fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { showFullscreenInfo = true }) {
                        Text("Info")
                    }
                }
            }
        }

        if (isFullscreen && !isInPip && !minimized && showFullscreenInfo) {
            // Scrim: tap anywhere outside the sheet to dismiss.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClickLabel = "Close stream info",
                    ) { showFullscreenInfo = false }
            )
            StreamInfoContent(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(0.72f)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .pointerInput(Unit) { detectTapGestures { /* consume */ } }
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal
                        )
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                controller = controller,
                streamMetadata = streamMetadata,
                streamerName = streamerName,
                platform = platform,
                platformColor = platformColor,
                isFavorite = isFavorite,
                onToggleFavorite = onToggleFavorite,
                onOpenQuality = { showQualitySheet = true },
                onOpenOfficialApp = { openOfficialStream() },
            )
        }
    }

    // Join-the-live-stream nudge: raised after the configured watch time and
    // never repeated for the same stream in this session.
    if (showJoinReminder) {
        AlertDialog(
            onDismissRequest = { showJoinReminder = false },
            title = { Text("Join the live stream?") },
            text = {
                Column {
                    Text(
                        text = "You've been watching $streamerName for a while. " +
                            "Open the official app to join chat and take part while the stream is live."
                    )
                    TextButton(
                        onClick = {
                            showJoinReminder = false
                            onDisableJoinReminder()
                        },
                    ) {
                        Text(
                            text = "Don't remind me again",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showJoinReminder = false
                        openOfficialStream()
                    },
                ) {
                    Text("Join live")
                }
            },
            dismissButton = {
                TextButton(onClick = { showJoinReminder = false }) {
                    Text("Later")
                }
            },
        )
    }

    // Quality Picker Bottom-Sheet Modal
    if (showQualitySheet) {
        val directQualities = controller.orderedQualities()
        ModalBottomSheet(
            onDismissRequest = { showQualitySheet = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Select Stream Quality",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { showQualitySheet = false }) {
                        Text("Done")
                    }
                }
                Text(
                    text = "Direct video stream renditions",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(directQualities, key = { it.quality }) { item ->
                        val isSelected = item.quality == controller.selected?.quality
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                    else Color.Transparent
                                )
                                .clickable {
                                    controller.play(item)
                                    showQualitySheet = false
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = item.quality,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (item.quality.contains("source", ignoreCase = true) || item.quality.contains("best", ignoreCase = true)) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(palette.liveWash)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "HD / SOURCE",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.live
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = if (item.url?.contains(".m3u8") == true) "HLS Live Stream" else "Direct Stream",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (isSelected) {
                                Text(
                                    text = "✓",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

/**
 * Header row shared by the normal and immersive layouts.
 *
 * [onBack] collapses (or leaves immersive fullscreen); only [onClose] stops the
 * stream, so leaving the player never silently kills playback.
 */
@Composable
private fun PlayerHeader(
    streamerName: String,
    platform: String?,
    platformColor: Color,
    isFavorite: Boolean?,
    isFullscreen: Boolean,
    showInfo: Boolean,
    infoHasError: Boolean = false,
    onBack: () -> Unit,
    onClose: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onToggleInfo: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(
        modifier = modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = if (isFullscreen) TukiIcons.ArrowBack else TukiIcons.Minimize,
                contentDescription = if (isFullscreen) "Exit fullscreen" else "Minimize player",
                tint = contentColor,
            )
        }

        Spacer(Modifier.width(8.dp))

        Text(
            text = streamerName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        platform?.let {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(platformColor.copy(alpha = 0.2f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = it.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = platformColor,
                )
            }
            Spacer(Modifier.width(4.dp))
        }

        IconButton(onClick = onToggleFavorite) {
            Icon(
                imageVector = if (isFavorite == true) TukiIcons.Star else TukiIcons.StarOutline,
                contentDescription = if (isFavorite == true) "Favorited" else "Favorite",
                tint = if (isFavorite == true) MaterialTheme.colorScheme.primary else contentColor,
            )
        }

        if (isFullscreen) {
            IconButton(onClick = onToggleInfo) {
                Icon(
                    imageVector = TukiIcons.Info,
                    contentDescription = if (showInfo) "Hide stream info" else "Show stream info",
                    tint = when {
                        infoHasError -> MaterialTheme.colorScheme.error
                        showInfo -> MaterialTheme.colorScheme.primary
                        else -> contentColor
                    },
                )
            }
        }

        IconButton(onClick = onToggleFullscreen) {
            Icon(
                imageVector = if (isFullscreen) TukiIcons.FullscreenExit else TukiIcons.Fullscreen,
                contentDescription = if (isFullscreen) "Exit fullscreen" else "Enter fullscreen",
                tint = contentColor,
            )
        }

        IconButton(onClick = onClose) {
            Icon(
                imageVector = TukiIcons.Close,
                contentDescription = "Stop playback",
                tint = contentColor,
            )
        }
    }
}

/** Title, status, metadata, errors, quality switcher and actions. */
@Composable
private fun StreamInfoContent(
    controller: StreamController,
    streamMetadata: EngineResult?,
    streamerName: String,
    platform: String?,
    platformColor: Color,
    isFavorite: Boolean?,
    onToggleFavorite: () -> Unit,
    onOpenQuality: () -> Unit,
    onOpenOfficialApp: () -> Unit,
    modifier: Modifier = Modifier,
) {

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Stream title
        val displayTitle = streamMetadata?.title
            ?.takeIf { it.isNotBlank() && it.lowercase() != "live" }
            ?: if (controller.extracting) "Loading stream…" else "Live Stream"
        Text(
            text = displayTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            // The player is not wrapped in a Surface, so LocalContentColor is
            // the default black and would vanish against the dark chrome.
            color = MaterialTheme.colorScheme.onSurface,
        )

        // Author & Live status row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusPill(streamMetadata?.status ?: "live")
            Text(
                text = streamerName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        // Category & Viewer count
        val metaDetails = listOfNotNull(
            streamMetadata?.category?.takeIf { it.isNotBlank() },
            streamMetadata?.viewerCount?.let { "$it viewers" }
        )
        if (metaDetails.isNotEmpty()) {
            Text(
                text = metaDetails.joinToString("  •  "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Player error or structured bridge error
        controller.playerError?.let { err ->
            Text(
                text = err,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        controller.errorDetails?.let { details ->
            StreamErrorCard(
                details = details,
                onRetry = { controller.resolveAndPlay(controller.url, forceRefresh = true) },
            )
        }

        // Quality switcher with bottom-sheet trigger
        val directQualities = controller.orderedQualities()
        if (directQualities.isNotEmpty()) {
            val currentQualityName = controller.selected?.quality ?: directQualities.firstOrNull()?.quality ?: "Auto"

            // Clickable Stream Quality card that triggers the modal bottom sheet
            OutlinedCard(
                onClick = onOpenQuality,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "Stream Quality",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = currentQualityName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Change (${directQualities.size}) ▾",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }

        // Action row: Save to My List + Open in Official App
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Only offer the action while it can still do something: once the
            // stream is in My List, a static "★ Saved" button is dead weight on
            // a screen that should be showing the stream. The header star still
            // reflects and toggles the same state, so un-saving stays reachable.
            if (isFavorite != true) {
                OutlinedButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (isFavorite == false) "+ Save" else "Save", maxLines = 1)
                }
            }

            val targetPlatformName = platform?.replaceFirstChar { it.uppercase() } ?: "App"
            OutlinedButton(
                onClick = onOpenOfficialApp,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = platformColor
                ),
                border = BorderStroke(1.dp, platformColor.copy(alpha = 0.7f))
            ) {
                Text(
                    text = "Open in $targetPlatformName ↗",
                    maxLines = 1,
                    fontWeight = FontWeight.SemiBold,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Backward-compatible harness screen kept for JVM desktop testing.
 */
@Composable
fun AndroidStreamScreen(
    vm: StreamViewModel = viewModel(),
) {
    FullPlayerScreen(
        onClose = { vm.controller.stop() },
        vm = vm
    )
}
