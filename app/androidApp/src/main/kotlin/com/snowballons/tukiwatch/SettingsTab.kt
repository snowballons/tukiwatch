package com.snowballons.tukiwatch

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.snowballons.tukiwatch.liveness.LiveStream
import com.snowballons.tukiwatch.prefs.Prefs
import com.snowballons.tukiwatch.ui.SettingsActions
import com.snowballons.tukiwatch.ui.SettingsScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * The Settings tab: owns the SAF backup launchers and wires each
 * [SettingsScreen] action to the preference store, the player and the
 * library controller. Kept apart from the app shell so the settings actions
 * can be read and changed on their own.
 */
@Composable
internal fun SettingsTab(
    app: TukiWatchApp,
    prefs: Prefs,
    streams: List<LiveStream>,
    streamVm: StreamViewModel,
    libraryVm: LibraryViewModel,
    scope: CoroutineScope,
    onOpenOverlay: (OverlayScreen) -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    // SAF document launchers for JSON backup export and import.
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri -> uri?.let(libraryVm::exportTo) }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri -> uri?.let(libraryVm::importFrom) }

    val actions = remember(app, streamVm, libraryVm, exportLauncher, importLauncher) {
        SettingsActions(
            onThemeChange = { id -> scope.launch { app.prefs.setThemeId(id) } },
            onBackgroundPlaybackChange = { on ->
                scope.launch { app.prefs.setBackgroundPlayback(on) }
            },
            onAutoPipChange = { on ->
                scope.launch { app.prefs.setAutoPip(on) }
            },
            onInAppMiniPlayerChange = { on ->
                scope.launch { app.prefs.setInAppMiniPlayer(on) }
            },
            onPreferredQualityChange = { quality ->
                scope.launch { app.prefs.setPreferredQuality(quality) }
            },
            onKeepScreenAwakeChange = { on ->
                scope.launch { app.prefs.setKeepScreenAwake(on) }
            },
            onJoinReminderChange = { minutes ->
                scope.launch { app.prefs.setJoinReminderMinutes(minutes) }
            },
            onAutoCheckChange = { on ->
                scope.launch { app.prefs.setAutoCheckFavorites(on) }
            },
            onCheckIntervalChange = { minutes ->
                scope.launch { app.prefs.setCheckIntervalMinutes(minutes) }
            },
            onShowOfflineChange = { on ->
                scope.launch { app.prefs.setShowOfflineChannels(on) }
            },
            onMyListSortChange = { sort ->
                scope.launch { app.prefs.setMyListSort(sort) }
            },
            onHomeLayoutChange = { layout ->
                scope.launch { app.prefs.setHomeLayout(layout) }
            },
            onHapticsChange = { on ->
                scope.launch { app.prefs.setHapticsEnabled(on) }
            },
            onReduceMotionChange = { on ->
                scope.launch { app.prefs.setReduceMotion(on) }
            },
            onExportBackup = {
                exportLauncher.launch(
                    "tukiwatch-favorites-${System.currentTimeMillis()}.json"
                )
            },
            onImportBackup = {
                importLauncher.launch(arrayOf("application/json", "text/plain"))
            },
            onClearCache = { streamVm.controller.clearCache() },
            onReplayIntro = {
                scope.launch { app.prefs.setOnboardingCompleted(false) }
            },
            onSaveTwitchCredentials = { id, token ->
                scope.launch { app.prefs.setHelixCredentials(id, token) }
            },
            onOpenPrivacyPolicy = { onOpenOverlay(OverlayScreen.PRIVACY) },
            onOpenTermsOfService = { onOpenOverlay(OverlayScreen.TERMS) },
            onOpenGitHub = { onOpenUrl("https://github.com/snowballons/tukiwatch") },
            onReportProblem = {
                // Land on the bug report template rather than a
                // blank form — it has the fields the maintainer
                // needs (version, Android, stream details).
                onOpenUrl(
                    "https://github.com/snowballons/tukiwatch/issues/new?template=bug-report.md"
                )
            },
            onSupport = { onOpenUrl("https://buymeacoffee.com/snowballons") },
        )
    }

    SettingsScreen(
        streams = streams,
        prefs = prefs,
        actions = actions,
        appVersionName = BuildConfig.VERSION_NAME,
        appVersionCode = BuildConfig.VERSION_CODE,
    )
}
