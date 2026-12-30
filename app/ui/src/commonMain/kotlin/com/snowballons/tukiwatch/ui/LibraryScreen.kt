package com.snowballons.tukiwatch.ui

import com.snowballons.tukiwatch.ui.res.*
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.snowballons.tukiwatch.liveness.LiveStream
import com.snowballons.tukiwatch.liveness.STATUS_ONLINE
import com.snowballons.tukiwatch.prefs.Prefs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    streams: List<LiveStream>,
    loading: Boolean,
    degraded: Boolean,
    offline: Boolean = false,
    busy: Boolean,
    showOffline: Boolean = true,
    sort: String = Prefs.SORT_LIVE,
    onRefresh: () -> Unit,
    onDeleteFavorite: (Long) -> Unit,
    onStreamClick: (LiveStream) -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    val haptic = rememberHaptics()
    // Saveable so a search or platform filter survives a tab switch.
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var selectedPlatform by rememberSaveable { mutableStateOf("all") }
    var streamToDelete by remember { mutableStateOf<LiveStream?>(null) }

    val liveCount = remember(streams) { streams.count { it.status == STATUS_ONLINE } }

    val platforms = remember(streams) {
        val unique = streams.mapNotNull { it.platform }.distinct()
        listOf("all") + unique
    }

    val filtered = remember(streams, searchQuery, selectedPlatform, showOffline, sort) {
        val matching = streams.filter { item ->
            val matchesSearch = searchQuery.isBlank() ||
                item.streamerName.contains(searchQuery, ignoreCase = true) ||
                item.title.contains(searchQuery, ignoreCase = true) ||
                (item.category?.contains(searchQuery, ignoreCase = true) == true)

            val matchesPlatform = selectedPlatform == "all" ||
                item.platform.equals(selectedPlatform, ignoreCase = true)

            val visible = showOffline || item.status == STATUS_ONLINE

            matchesSearch && matchesPlatform && visible
        }
        when (sort) {
            Prefs.SORT_NAME -> matching.sortedBy { it.streamerName.lowercase() }
            Prefs.SORT_RECENT -> matching.sortedByDescending { it.id }
            else -> matching.sortedWith(
                compareBy({ it.status != STATUS_ONLINE }, { it.streamerName.lowercase() })
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.my_list_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = pluralStringResource(
                        Res.plurals.my_list_summary,
                        streams.size,
                        streams.size,
                        liveCount,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            IconButton(
                onClick = {
                    if (searchOpen) searchQuery = ""
                    searchOpen = !searchOpen
                },
            ) {
                Icon(
                    imageVector = TukiIcons.Search,
                    contentDescription = if (searchOpen) stringResource(Res.string.common_close_search)
                    else stringResource(Res.string.my_list_search),
                    tint = if (searchOpen) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Icon-only refresh, matching Home: one glyph instead of a word,
            // with the spinner taking the same slot while a check is running.
            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onRefresh()
                },
                enabled = !loading,
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                } else {
                    Icon(
                        imageVector = TukiIcons.Refresh,
                        contentDescription = stringResource(Res.string.my_list_refresh),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // Degraded connection notice with Retry
        if (degraded) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (offline) stringResource(Res.string.home_offline_banner)
                        else stringResource(Res.string.home_degraded_banner),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onRefresh, enabled = !loading) {
                        Text(
                            text = stringResource(Res.string.retry),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }

        // Search row, opened from the header search icon
        if (searchOpen) {
            TukiSearchRow(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = stringResource(Res.string.my_list_search_placeholder),
                onClose = {
                    searchQuery = ""
                    searchOpen = false
                },
            )
        }

        // Platform filters
        if (platforms.size > 2) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                platforms.forEach { platform ->
                    TukiFilterChip(
                        label = if (platform == "all") stringResource(Res.string.platform_all)
                        else platform.replaceFirstChar { it.uppercase() },
                        selected = selectedPlatform == platform,
                        onClick = { selectedPlatform = platform },
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        // Pull-to-refresh wraps both the list and the empty state
        val pullState = rememberPullToRefreshState()
        PullToRefreshBox(
            isRefreshing = loading,
            onRefresh = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onRefresh()
            },
            state = pullState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            if (filtered.isEmpty()) {
                // Illustrated empty state — scrollable so PTR gesture is reachable
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 80.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 32.dp),
                        ) {
                            Text(
                                text = if (streams.isEmpty()) "⭐" else "🔍",
                                style = MaterialTheme.typography.displayLarge,
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = if (streams.isEmpty()) stringResource(Res.string.my_list_empty_title)
                                else stringResource(Res.string.my_list_no_match_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = if (streams.isEmpty()) stringResource(Res.string.my_list_empty_body)
                                else stringResource(Res.string.my_list_no_match_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(filtered, key = { it.id }) { stream ->
                        StreamCard(
                            stream = stream,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onStreamClick(stream)
                            },
                            trailing = {
                                TextButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        streamToDelete = stream
                                    },
                                ) {
                                    Text(
                                        stringResource(Res.string.common_remove),
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Delete Confirmation Dialog
    streamToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { streamToDelete = null },
            title = { Text(stringResource(Res.string.my_list_remove_title)) },
            text = {
                Text(stringResource(Res.string.my_list_remove_body, target.streamerName))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDeleteFavorite(target.id)
                        streamToDelete = null
                    }
                ) {
                    Text(stringResource(Res.string.common_remove), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { streamToDelete = null }) {
                    Text(stringResource(Res.string.common_cancel))
                }
            }
        )
    }
}
