package com.snowballons.tukiwatch.ui

import com.snowballons.tukiwatch.ui.res.*
import org.jetbrains.compose.resources.stringResource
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
        SettingsGroup(stringResource(Res.string.settings_appearance)) {
            ThemeDropdown(
                currentThemeId = prefs.themeId,
                onThemeChange = actions.onThemeChange,
            )
        }

        // ---- Playback ----
        SettingsGroup(stringResource(Res.string.settings_playback)) {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_background_playback_title),
                subtitle = stringResource(Res.string.settings_background_playback_subtitle),
                checked = prefs.backgroundPlayback,
                onCheckedChange = actions.onBackgroundPlaybackChange,
                divider = false,
            )
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_auto_pip_title),
                subtitle = stringResource(Res.string.settings_auto_pip_subtitle),
                checked = prefs.autoPip,
                onCheckedChange = actions.onAutoPipChange,
            )
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_mini_player_title),
                subtitle = stringResource(Res.string.settings_mini_player_subtitle),
                checked = prefs.inAppMiniPlayer,
                onCheckedChange = actions.onInAppMiniPlayerChange,
            )
            SettingsNoteRow(stringResource(Res.string.settings_playback_note))
            SettingsSegmentedRow(
                title = stringResource(Res.string.settings_preferred_quality_title),
                subtitle = stringResource(Res.string.settings_preferred_quality_subtitle),
            ) {
                Segmented(
                    options = listOf(
                        Prefs.QUALITY_AUTO to stringResource(Res.string.settings_quality_auto),
                        "source" to stringResource(Res.string.settings_quality_source),
                        "1080" to "1080p",
                        "720" to "720p",
                        "480" to "480p",
                    ),
                    selected = prefs.preferredQuality,
                    onSelect = actions.onPreferredQualityChange,
                )
            }
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_keep_awake_title),
                subtitle = stringResource(Res.string.settings_keep_awake_subtitle),
                checked = prefs.keepScreenAwake,
                onCheckedChange = actions.onKeepScreenAwakeChange,
            )
            SettingsSegmentedRow(
                title = stringResource(Res.string.settings_join_reminder_title),
                subtitle = stringResource(Res.string.settings_join_reminder_subtitle),
            ) {
                Segmented(
                    options = listOf(
                        5 to stringResource(Res.string.settings_minutes_short, 5),
                        10 to stringResource(Res.string.settings_minutes_short, 10),
                        20 to stringResource(Res.string.settings_minutes_short, 20),
                        30 to stringResource(Res.string.settings_minutes_short, 30),
                        0 to stringResource(Res.string.settings_off),
                    ),
                    selected = prefs.joinReminderMinutes,
                    onSelect = actions.onJoinReminderChange,
                )
            }
        }

        // ---- Live updates ----
        SettingsGroup(stringResource(Res.string.settings_live_updates)) {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_auto_check_title),
                subtitle = stringResource(Res.string.settings_auto_check_subtitle),
                checked = prefs.autoCheckFavorites,
                onCheckedChange = actions.onAutoCheckChange,
                divider = false,
            )
            SettingsSegmentedRow(
                title = stringResource(Res.string.settings_check_interval_title),
                subtitle = stringResource(Res.string.settings_check_interval_subtitle),
            ) {
                Segmented(
                    options = listOf(
                        2 to stringResource(Res.string.settings_minutes_short, 2),
                        5 to stringResource(Res.string.settings_minutes_short, 5),
                        10 to stringResource(Res.string.settings_minutes_short, 10),
                        0 to stringResource(Res.string.settings_manual),
                    ),
                    selected = prefs.checkIntervalMinutes,
                    onSelect = actions.onCheckIntervalChange,
                )
            }
        }

        // ---- Home ----
        SettingsGroup(stringResource(Res.string.settings_home)) {
            SettingsSegmentedRow(
                title = stringResource(Res.string.settings_home_layout_title),
                subtitle = stringResource(Res.string.settings_home_layout_subtitle),
                divider = false,
            ) {
                Segmented(
                    options = listOf(
                        Prefs.LAYOUT_CARDS to stringResource(Res.string.settings_layout_cards),
                        Prefs.LAYOUT_GRID to stringResource(Res.string.settings_layout_grid),
                        Prefs.LAYOUT_COMPACT to stringResource(Res.string.settings_layout_compact),
                    ),
                    selected = prefs.homeLayout,
                    onSelect = actions.onHomeLayoutChange,
                )
            }
        }

        // ---- My List ----
        SettingsGroup(stringResource(Res.string.my_list_title)) {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_show_offline_title),
                subtitle = stringResource(Res.string.settings_show_offline_subtitle),
                checked = prefs.showOfflineChannels,
                onCheckedChange = actions.onShowOfflineChange,
                divider = false,
            )
            SettingsSegmentedRow(title = stringResource(Res.string.settings_sort_order)) {
                Segmented(
                    options = listOf(
                        Prefs.SORT_LIVE to stringResource(Res.string.settings_sort_live),
                        Prefs.SORT_RECENT to stringResource(Res.string.settings_sort_recent),
                        Prefs.SORT_NAME to stringResource(Res.string.settings_sort_name),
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
                    Text(stringResource(Res.string.settings_export_json))
                }
                OutlinedButton(onClick = actions.onImportBackup, modifier = Modifier.weight(1f)) {
                    Text(stringResource(Res.string.settings_import_json))
                }
            }
        }

        // ---- Interaction ----
        SettingsGroup(stringResource(Res.string.settings_interaction)) {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_haptics_title),
                subtitle = stringResource(Res.string.settings_haptics_subtitle),
                checked = prefs.hapticsEnabled,
                onCheckedChange = actions.onHapticsChange,
                divider = false,
            )
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_reduce_motion_title),
                subtitle = stringResource(Res.string.settings_reduce_motion_subtitle),
                checked = prefs.reduceMotion,
                onCheckedChange = actions.onReduceMotionChange,
            )
        }

        // ---- Twitch ----
        var showTwitchDialog by remember { mutableStateOf(false) }
        SettingsGroup(stringResource(Res.string.settings_twitch_group)) {
            SettingsActionRow(
                title = stringResource(Res.string.settings_twitch_credentials_title),
                subtitle = stringResource(Res.string.settings_twitch_credentials_subtitle),
                value = if (prefs.hasHelixCredentials) stringResource(Res.string.common_connected)
                else stringResource(Res.string.common_add),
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
        SettingsGroup(stringResource(Res.string.settings_data_storage)) {
            SettingsActionRow(
                title = stringResource(Res.string.settings_clear_cache_title),
                subtitle = stringResource(Res.string.settings_clear_cache_subtitle),
                value = stringResource(Res.string.common_clear),
                divider = false,
                onClick = actions.onClearCache,
            )
            SettingsActionRow(
                title = stringResource(Res.string.settings_replay_intro_title),
                subtitle = stringResource(Res.string.settings_replay_intro_subtitle),
                onClick = actions.onReplayIntro,
            )
        }

        // ---- Support ----
        SettingsGroup(stringResource(Res.string.settings_support_about)) {
            Box(Modifier.padding(14.dp)) {
                SupportButton(onClick = actions.onSupport)
            }
        }
        SettingsGroup {
            SettingsActionRow(
                title = stringResource(Res.string.settings_report_problem),
                divider = false,
                onClick = actions.onReportProblem,
            )
            SettingsActionRow(
                title = stringResource(Res.string.settings_github_repository),
                onClick = actions.onOpenGitHub,
            )
            SettingsActionRow(
                title = stringResource(Res.string.legal_privacy_title),
                onClick = actions.onOpenPrivacyPolicy,
            )
            SettingsActionRow(
                title = stringResource(Res.string.legal_terms_title),
                onClick = actions.onOpenTermsOfService,
            )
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
        title = { Text(stringResource(Res.string.settings_twitch_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(Res.string.settings_twitch_dialog_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = clientId,
                    onValueChange = { clientId = it },
                    label = { Text(stringResource(Res.string.settings_client_id)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = token,
                    onValueChange = { token = it },
                    label = { Text(stringResource(Res.string.settings_access_token)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(clientId.trim(), token.trim()) }) {
                Text(stringResource(Res.string.common_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.common_cancel)) }
        },
    )
}
