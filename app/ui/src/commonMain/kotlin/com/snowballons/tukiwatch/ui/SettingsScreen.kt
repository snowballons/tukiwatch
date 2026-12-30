package com.snowballons.tukiwatch.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.snowballons.tukiwatch.liveness.LiveStream
import com.snowballons.tukiwatch.prefs.Prefs

/**
 * User-facing preferences. Every control applies to [prefs] immediately; there
 * is no Save button, so the screen never owns pending state of its own.
 */
@Composable
fun SettingsScreen(
    prefs: Prefs,
    actions: SettingsActions,
    appVersionName: String,
    appVersionCode: Int,
    streams: List<LiveStream> = emptyList(),
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp)
            .padding(top = 10.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        SettingsHeader()

        // Stats Dashboard Card
        TrackingStatsCard(streams = streams)

        // ---- Appearance ----
        SettingsGroup("Appearance") {
            ThemeDropdown(
                currentThemeId = prefs.themeId,
                onThemeChange = actions.onThemeChange,
            )
        }

        // ---- Playback ----
        SettingsGroup("Playback") {
            SettingsSwitchRow(
                title = "Background playback",
                subtitle = "Keep audio playing after you leave the app when picture-in-picture is off",
                checked = prefs.backgroundPlayback,
                onCheckedChange = actions.onBackgroundPlaybackChange,
                divider = false,
            )
            SettingsSwitchRow(
                title = "Auto picture-in-picture",
                subtitle = "Use a floating system window when you switch apps",
                checked = prefs.autoPip,
                onCheckedChange = actions.onAutoPipChange,
            )
            SettingsSwitchRow(
                title = "In-app mini player",
                subtitle = "Show a small card inside TukiWatch when you leave the player",
                checked = prefs.inAppMiniPlayer,
                onCheckedChange = actions.onInAppMiniPlayerChange,
            )
            SettingsNoteRow(
                "Switching apps uses picture-in-picture first. If it is off, background " +
                    "playback keeps audio going. Leaving the player inside TukiWatch uses the mini player.",
            )
            SettingsSegmentedRow(
                title = "Preferred quality",
                subtitle = "What the player picks first when a stream loads",
            ) {
                Segmented(
                    options = listOf(
                        Prefs.QUALITY_AUTO to "Auto",
                        "source" to "Source",
                        "1080" to "1080p",
                        "720" to "720p",
                        "480" to "480p",
                    ),
                    selected = prefs.preferredQuality,
                    onSelect = actions.onPreferredQualityChange,
                )
            }
            SettingsSwitchRow(
                title = "Keep screen awake while watching",
                subtitle = "Stop the display from sleeping during playback",
                checked = prefs.keepScreenAwake,
                onCheckedChange = actions.onKeepScreenAwakeChange,
            )
            SettingsSegmentedRow(
                title = "Join live stream reminder",
                subtitle = "Nudge me to join the stream in the official app while watching",
            ) {
                Segmented(
                    options = listOf(
                        5 to "5 min",
                        10 to "10 min",
                        20 to "20 min",
                        30 to "30 min",
                        0 to "Off",
                    ),
                    selected = prefs.joinReminderMinutes,
                    onSelect = actions.onJoinReminderChange,
                )
            }
        }

        // ---- Live updates ----
        SettingsGroup("Live updates") {
            SettingsSwitchRow(
                title = "Auto-check favorites",
                subtitle = "Refresh live status for My List while the app is open",
                checked = prefs.autoCheckFavorites,
                onCheckedChange = actions.onAutoCheckChange,
                divider = false,
            )
            SettingsSegmentedRow(
                title = "Check interval",
                subtitle = "How often favorites are refreshed",
            ) {
                Segmented(
                    options = listOf(2 to "2 min", 5 to "5 min", 10 to "10 min", 0 to "Manual"),
                    selected = prefs.checkIntervalMinutes,
                    onSelect = actions.onCheckIntervalChange,
                )
            }
        }

        // ---- Home ----
        SettingsGroup("Home") {
            SettingsSegmentedRow(
                title = "Live stream layout",
                subtitle = "How channels are listed on the Home tab",
                divider = false,
            ) {
                Segmented(
                    options = listOf(
                        Prefs.LAYOUT_CARDS to "Cards",
                        Prefs.LAYOUT_GRID to "Grid",
                        Prefs.LAYOUT_COMPACT to "Compact",
                    ),
                    selected = prefs.homeLayout,
                    onSelect = actions.onHomeLayoutChange,
                )
            }
        }

        // ---- My List ----
        SettingsGroup("My List") {
            SettingsSwitchRow(
                title = "Show offline channels",
                subtitle = "List favorite channels even when they are not live",
                checked = prefs.showOfflineChannels,
                onCheckedChange = actions.onShowOfflineChange,
                divider = false,
            )
            SettingsSegmentedRow(title = "Sort order") {
                Segmented(
                    options = listOf(
                        Prefs.SORT_LIVE to "Live first",
                        Prefs.SORT_RECENT to "Recent",
                        Prefs.SORT_NAME to "Name",
                    ),
                    selected = prefs.myListSort,
                    onSelect = actions.onMyListSortChange,
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(onClick = actions.onExportBackup, modifier = Modifier.weight(1f)) {
                    Text("Export JSON")
                }
                OutlinedButton(onClick = actions.onImportBackup, modifier = Modifier.weight(1f)) {
                    Text("Import JSON")
                }
            }
        }

        // ---- Interaction ----
        SettingsGroup("Interaction") {
            SettingsSwitchRow(
                title = "Haptic feedback",
                subtitle = "A light buzz on taps, refreshes and long-presses",
                checked = prefs.hapticsEnabled,
                onCheckedChange = actions.onHapticsChange,
                divider = false,
            )
            SettingsSwitchRow(
                title = "Reduce motion",
                subtitle = "Prefer simple fades over animated transitions",
                checked = prefs.reduceMotion,
                onCheckedChange = actions.onReduceMotionChange,
            )
        }

        // ---- Twitch ----
        var showTwitchDialog by remember { mutableStateOf(false) }
        SettingsGroup("Twitch account · optional") {
            SettingsActionRow(
                title = "Add API credentials",
                subtitle = "Your own Client ID + token sharpens live data for Twitch " +
                    "channels. Stored on this device only.",
                value = if (prefs.hasHelixCredentials) "Connected" else "Add",
                divider = false,
                onClick = { showTwitchDialog = true },
            )
        }
        if (showTwitchDialog) {
            TwitchCredentialsDialog(
                initialClientId = prefs.helixClientId.orEmpty(),
                initialToken = prefs.helixAccessToken.orEmpty(),
                onDismiss = { showTwitchDialog = false },
                onSave = { id, token ->
                    actions.onSaveTwitchCredentials(id, token)
                    showTwitchDialog = false
                },
            )
        }

        // ---- Data ----
        SettingsGroup("Data & storage") {
            SettingsActionRow(
                title = "Clear stream cache",
                subtitle = "Drop remembered resolutions and thumbnails",
                value = "Clear",
                divider = false,
                onClick = actions.onClearCache,
            )
            SettingsActionRow(
                title = "Replay intro",
                subtitle = "Show the welcome tour again on next launch",
                onClick = actions.onReplayIntro,
            )
        }

        // ---- Support ----
        SettingsGroup("Support & about") {
            Box(Modifier.padding(14.dp)) {
                SupportButton(onClick = actions.onSupport)
            }
        }
        SettingsGroup {
            SettingsActionRow(title = "Report a problem", divider = false, onClick = actions.onReportProblem)
            SettingsActionRow(title = "GitHub repository", onClick = actions.onOpenGitHub)
            SettingsActionRow(title = "Privacy Policy", onClick = actions.onOpenPrivacyPolicy)
            SettingsActionRow(title = "Terms of Service", onClick = actions.onOpenTermsOfService)
        }

        SettingsFooter(appVersionName, appVersionCode)
    }
}

@Composable
private fun TwitchCredentialsDialog(
    initialClientId: String,
    initialToken: String,
    onDismiss: () -> Unit,
    onSave: (clientId: String?, accessToken: String?) -> Unit,
) {
    var clientId by remember { mutableStateOf(initialClientId) }
    var token by remember { mutableStateOf(initialToken) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Twitch API credentials") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Optional. Used only to improve live data for Twitch " +
                        "channels, and kept on this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = clientId,
                    onValueChange = { clientId = it },
                    label = { Text("Client ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = token,
                    onValueChange = { token = it },
                    label = { Text("Access token") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(clientId.trim(), token.trim()) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
