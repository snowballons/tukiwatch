package com.snowballons.tukiwatch.ui

import com.snowballons.tukiwatch.ui.res.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.snowballons.tukiwatch.catalog.ConstantStream
import com.snowballons.tukiwatch.catalog.SiteCatalog
import com.snowballons.tukiwatch.catalog.SiteFilter
import com.snowballons.tukiwatch.catalog.SupportedSite

/**
 * Discover tab: searchable catalog of the 132 built-in Streamlink 8.6.3 sites.
 *
 * This is a catalog/bridge into Add Stream, not a live-channel directory.
 * Quick-setup sites open an existing preset template; long-tail sites open
 * Add Stream in URL-only mode with no invented template. Sites with verified
 * constant live URLs offer one-tap Add & resolve.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DiscoverScreen(
    onUseSite: (SupportedSite) -> Unit,
    onAddConstant: (SupportedSite, ConstantStream) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Saveable so the query, filter, open sheet and scroll survive a tab switch.
    var query by rememberSaveable { mutableStateOf("") }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var filterName by rememberSaveable { mutableStateOf(SiteFilter.ALL.name) }
    val filter = SiteFilter.entries.firstOrNull { it.name == filterName } ?: SiteFilter.ALL
    var selectedSiteId by rememberSaveable { mutableStateOf<String?>(null) }

    val trimmedQuery = query.trim()
    val isDefaultView = trimmedQuery.isEmpty() && filter == SiteFilter.ALL
    val results = remember(query, filter) { SiteCatalog.filter(query, filter) }
    val selectedSite = selectedSiteId?.let { SiteCatalog.find(it) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.discover_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = {
                        if (searchOpen) query = ""
                        searchOpen = !searchOpen
                    },
                ) {
                    Icon(
                        imageVector = TukiIcons.Search,
                        contentDescription = if (searchOpen) stringResource(Res.string.common_close_search)
                        else stringResource(Res.string.discover_search_sites),
                        tint = if (searchOpen) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (searchOpen) {
                TukiSearchRow(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = stringResource(Res.string.discover_search_placeholder),
                    onClose = {
                        query = ""
                        searchOpen = false
                    },
                )
            }

            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SiteFilter.entries.forEach { option ->
                    val count = SiteCatalog.filterCounts[option] ?: 0
                    TukiFilterChip(
                        label = "${option.label} $count",
                        selected = filter == option,
                        onClick = { filterName = option.name },
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                item(key = "discover-header") {
                    Column(
                        modifier = Modifier.padding(bottom = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val heading = when {
                                trimmedQuery.isNotEmpty() -> stringResource(
                                    Res.string.discover_matches_for,
                                    trimmedQuery,
                                )
                                filter != SiteFilter.ALL -> filter.heading
                                else -> SiteFilter.ALL.heading
                            }
                            Text(
                                text = heading,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isDefaultView) {
                                    stringResource(Res.string.discover_sites_count, SiteCatalog.sites.size)
                                } else {
                                    stringResource(
                                        Res.string.discover_results_of_sites,
                                        results.size,
                                        SiteCatalog.sites.size,
                                    )
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = TukiIcons.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .padding(top = 1.dp)
                                    .size(16.dp),
                            )
                            Text(
                                text = stringResource(Res.string.discover_tip),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                if (results.isEmpty()) {
                    item(key = "empty") {
                        DiscoverEmptyState(
                            onClear = {
                                query = ""
                                filterName = SiteFilter.ALL.name
                            },
                        )
                    }
                } else if (isDefaultView) {
                    item(key = "quick-header") {
                        DiscoverSectionHeader(
                            title = stringResource(Res.string.discover_quick_setup),
                            detail = stringResource(
                                Res.string.discover_quick_setup_count,
                                SiteCatalog.quickSites.size,
                            ),
                        )
                    }
                    items(SiteCatalog.quickSites, key = { "quick-${it.id}" }) { site ->
                        DiscoverSiteRow(
                            site = site,
                            onClick = { selectedSiteId = site.id },
                            onAddConstant = { stream -> onAddConstant(site, stream) },
                        )
                    }
                    item(key = "all-header") {
                        DiscoverSectionHeader(
                            title = stringResource(Res.string.discover_all_sites),
                            detail = stringResource(
                                Res.string.discover_more_az,
                                SiteCatalog.longTailSites.size,
                            ),
                        )
                    }
                    items(SiteCatalog.longTailSites, key = { "tail-${it.id}" }) { site ->
                        DiscoverSiteRow(
                            site = site,
                            onClick = { selectedSiteId = site.id },
                            onAddConstant = { stream -> onAddConstant(site, stream) },
                        )
                    }
                } else {
                    item(key = "results-header") {
                        DiscoverSectionHeader(
                            title = if (trimmedQuery.isNotEmpty()) {
                                stringResource(Res.string.discover_matches_count, results.size)
                            } else {
                                stringResource(Res.string.discover_filter_results, filter.label, results.size)
                            },
                            detail = stringResource(
                                Res.string.discover_results_of_sites,
                                results.size,
                                SiteCatalog.sites.size,
                            ),
                        )
                    }
                    items(results, key = { "result-${it.id}" }) { site ->
                        DiscoverSiteRow(
                            site = site,
                            onClick = { selectedSiteId = site.id },
                            onAddConstant = { stream -> onAddConstant(site, stream) },
                        )
                    }
                }
            }
        }

        selectedSite?.let { site ->
            ModalBottomSheet(
                onDismissRequest = { selectedSiteId = null },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ) {
                SiteDetailSheet(
                    site = site,
                    onUseSite = {
                        selectedSiteId = null
                        onUseSite(site)
                    },
                    onAddConstant = { stream ->
                        selectedSiteId = null
                        onAddConstant(site, stream)
                    },
                    onClose = { selectedSiteId = null },
                )
            }
        }
    }
}
