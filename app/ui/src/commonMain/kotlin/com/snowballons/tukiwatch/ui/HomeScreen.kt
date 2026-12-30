package com.snowballons.tukiwatch.ui

import com.snowballons.tukiwatch.ui.res.Res
import com.snowballons.tukiwatch.ui.res.home_change_layout
import com.snowballons.tukiwatch.ui.res.home_check_again
import com.snowballons.tukiwatch.ui.res.home_degraded_banner
import com.snowballons.tukiwatch.ui.res.home_empty_body
import com.snowballons.tukiwatch.ui.res.home_empty_degraded_body
import com.snowballons.tukiwatch.ui.res.home_empty_degraded_title
import com.snowballons.tukiwatch.ui.res.home_empty_no_channels_body
import com.snowballons.tukiwatch.ui.res.home_empty_no_channels_title
import com.snowballons.tukiwatch.ui.res.home_empty_offline_title
import com.snowballons.tukiwatch.ui.res.home_empty_search_body
import com.snowballons.tukiwatch.ui.res.home_empty_search_title
import com.snowballons.tukiwatch.ui.res.common_close_search
import com.snowballons.tukiwatch.ui.res.home_live_now
import com.snowballons.tukiwatch.ui.res.home_offline_banner
import com.snowballons.tukiwatch.ui.res.home_refresh_streams
import com.snowballons.tukiwatch.ui.res.home_search_placeholder
import com.snowballons.tukiwatch.ui.res.home_search_streams
import com.snowballons.tukiwatch.ui.res.live_channels_count
import com.snowballons.tukiwatch.ui.res.platform_all
import com.snowballons.tukiwatch.ui.res.retry
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.snowballons.tukiwatch.liveness.LiveStream
import com.snowballons.tukiwatch.liveness.STATUS_ONLINE
import com.snowballons.tukiwatch.prefs.Prefs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    streams: List<LiveStream>,
    loading: Boolean,
    degraded: Boolean,
    offline: Boolean = false,
    hasFavorites: Boolean = false,
    onRefresh: () -> Unit,
    onStreamClick: (LiveStream) -> Unit,
    modifier: Modifier = Modifier,
    greeting: String = "",
    layout: String = Prefs.LAYOUT_CARDS,
    onLayoutChange: (String) -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
    gridState: LazyGridState = rememberLazyGridState(),
) {
    val haptic = rememberHaptics()
    // Saveable so a search or platform filter survives a tab switch.
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var selectedPlatform by rememberSaveable { mutableStateOf("all") }

    val liveStreams = remember(streams) {
        streams.filter { it.status == STATUS_ONLINE }
    }

    val platforms = remember(liveStreams) {
        val unique = liveStreams.mapNotNull { it.platform }.distinct()
        listOf("all") + unique
    }

    val filtered = remember(liveStreams, searchQuery, selectedPlatform) {
        liveStreams.filter { item ->
            val matchesSearch = searchQuery.isBlank() ||
                item.streamerName.contains(searchQuery, ignoreCase = true) ||
                item.title.contains(searchQuery, ignoreCase = true) ||
                (item.category?.contains(searchQuery, ignoreCase = true) == true)

            val matchesPlatform = selectedPlatform == "all" ||
                item.platform.equals(selectedPlatform, ignoreCase = true)

            matchesSearch && matchesPlatform
        }
    }

    val resolvedLayout = layout.takeIf { it in Prefs.HOME_LAYOUT_OPTIONS } ?: Prefs.LAYOUT_CARDS

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = greeting.ifBlank { stringResource(Res.string.home_live_now) },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(Res.string.home_live_now),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = pluralStringResource(
                        Res.plurals.live_channels_count,
                        liveStreams.size,
                        liveStreams.size,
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
                    contentDescription = stringResource(
                        if (searchOpen) Res.string.common_close_search else Res.string.home_search_streams,
                    ),
                    tint = if (searchOpen) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onLayoutChange(nextHomeLayout(resolvedLayout))
                },
            ) {
                Icon(
                    imageVector = homeLayoutIcon(resolvedLayout),
                    contentDescription = stringResource(Res.string.home_change_layout),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }

            // Icon-only refresh: the word cost more header space than the
            // action is worth, and the icon reads without being read. The
            // slot keeps its size while loading so nothing shifts.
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
                        contentDescription = stringResource(Res.string.home_refresh_streams),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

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
                        text = stringResource(
                            if (offline) Res.string.home_offline_banner
                            else Res.string.home_degraded_banner,
                        ),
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

        if (searchOpen) {
            TukiSearchRow(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = stringResource(Res.string.home_search_placeholder),
                onClose = {
                    searchQuery = ""
                    searchOpen = false
                },
            )
        }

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
                                text = if (liveStreams.isEmpty()) "📡" else "🔍",
                                style = MaterialTheme.typography.displayLarge,
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                // A failed first tick leaves saved channels with no
                                // live row. Telling the user to add channels then is
                                // wrong: My List may already hold a dozen.
                                text = stringResource(
                                    when {
                                        !liveStreams.isEmpty() -> Res.string.home_empty_search_title
                                        !hasFavorites -> Res.string.home_empty_no_channels_title
                                        degraded -> Res.string.home_empty_degraded_title
                                        else -> Res.string.home_empty_offline_title
                                    }
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = stringResource(
                                    when {
                                        liveStreams.isNotEmpty() -> Res.string.home_empty_search_body
                                        !hasFavorites -> Res.string.home_empty_no_channels_body
                                        degraded -> Res.string.home_empty_degraded_body
                                        else -> Res.string.home_empty_body
                                    }
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            if (liveStreams.isEmpty()) {
                                Spacer(Modifier.height(20.dp))
                                Button(onClick = onRefresh, enabled = !loading) {
                                    Text(stringResource(Res.string.home_check_again))
                                }
                            }
                        }
                    }
                }
            } else {
                when (resolvedLayout) {
                    Prefs.LAYOUT_GRID -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            state = gridState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(filtered, key = { it.id }) { stream ->
                                StreamCard(
                                    stream = stream,
                                    thumbnailHeight = 96.dp,
                                    compact = true,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onStreamClick(stream)
                                    },
                                )
                            }
                        }
                    }
                    Prefs.LAYOUT_COMPACT -> {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(filtered, key = { it.id }) { stream ->
                                StreamRowCard(
                                    stream = stream,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onStreamClick(stream)
                                    },
                                )
                            }
                        }
                    }
                    else -> {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(filtered, key = { it.id }) { stream ->
                                StreamCard(
                                    stream = stream,
                                    thumbnailHeight = 130.dp,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onStreamClick(stream)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun nextHomeLayout(current: String): String = when (current) {
    Prefs.LAYOUT_CARDS -> Prefs.LAYOUT_GRID
    Prefs.LAYOUT_GRID -> Prefs.LAYOUT_COMPACT
    else -> Prefs.LAYOUT_CARDS
}

private fun homeLayoutIcon(layout: String): ImageVector = when (layout) {
    Prefs.LAYOUT_GRID -> TukiIcons.LayoutGrid
    Prefs.LAYOUT_COMPACT -> TukiIcons.LayoutList
    else -> TukiIcons.LayoutCards
}
