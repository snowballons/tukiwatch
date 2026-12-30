package com.snowballons.tukiwatch.ui

/**
 * All callbacks [SettingsScreen] needs, grouped so the screen takes one
 * parameter instead of twenty-five. The host fills in the handlers it
 * supports; the rest stay no-ops.
 */
data class SettingsActions(
    val onThemeChange: (String) -> Unit = {},
    val onBackgroundPlaybackChange: (Boolean) -> Unit = {},
    val onAutoPipChange: (Boolean) -> Unit = {},
    val onInAppMiniPlayerChange: (Boolean) -> Unit = {},
    val onPreferredQualityChange: (String) -> Unit = {},
    val onKeepScreenAwakeChange: (Boolean) -> Unit = {},
    val onJoinReminderChange: (Int) -> Unit = {},
    val onAutoCheckChange: (Boolean) -> Unit = {},
    val onCheckIntervalChange: (Int) -> Unit = {},
    val onShowOfflineChange: (Boolean) -> Unit = {},
    val onMyListSortChange: (String) -> Unit = {},
    val onHomeLayoutChange: (String) -> Unit = {},
    val onHapticsChange: (Boolean) -> Unit = {},
    val onReduceMotionChange: (Boolean) -> Unit = {},
    val onExportBackup: () -> Unit = {},
    val onImportBackup: () -> Unit = {},
    val onClearCache: () -> Unit = {},
    val onReplayIntro: () -> Unit = {},
    val onSaveTwitchCredentials: (clientId: String?, accessToken: String?) -> Unit = { _, _ -> },
    val onOpenPrivacyPolicy: () -> Unit = {},
    val onOpenTermsOfService: () -> Unit = {},
    val onOpenGitHub: () -> Unit = {},
    val onReportProblem: () -> Unit = {},
    val onSupport: () -> Unit = {},
)
