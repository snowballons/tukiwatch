package com.snowballons.tukiwatch.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.snowballons.tukiwatch.catalog.ConstantStream
import com.snowballons.tukiwatch.catalog.SiteCatalog
import com.snowballons.tukiwatch.catalog.SiteFilter
import com.snowballons.tukiwatch.catalog.SupportedSite
import com.snowballons.tukiwatch.ui.theme.LocalTukiPalette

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
    var query by remember { mutableStateOf("") }
    var searchOpen by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf(SiteFilter.ALL) }
    var selectedSiteId by remember { mutableStateOf<String?>(null) }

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
                    text = "Discover",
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
                        contentDescription = if (searchOpen) "Close search" else "Search sites",
                        tint = if (searchOpen) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (searchOpen) {
                TukiSearchRow(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = "Search sites or domains…",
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
                        onClick = { filter = option },
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val heading = when {
                    trimmedQuery.isNotEmpty() -> "Matches for \"$trimmedQuery\""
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
                        "${SiteCatalog.sites.size} sites"
                    } else {
                        "${results.size} of ${SiteCatalog.sites.size} sites"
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
                    text = "Quick setup sites open an Add Stream preset ($QUICK_PRESET_COUNT presets in " +
                        "total; ${SiteCatalog.quickSites.size} match catalog sites). " +
                        "${SiteCatalog.constantSites.size} sites have fixed live URLs for one-tap add. " +
                        "Everything else opens Add Stream in URL-only mode. Tap a site for details.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (results.isEmpty()) {
                    item(key = "empty") {
                        DiscoverEmptyState(
                            onClear = {
                                query = ""
                                filter = SiteFilter.ALL
                            },
                        )
                    }
                } else if (isDefaultView) {
                    item(key = "quick-header") {
                        DiscoverSectionHeader(
                            title = "Quick setup",
                            detail = "${SiteCatalog.quickSites.size} quick setup sites",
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
                            title = "All supported sites",
                            detail = "${SiteCatalog.longTailSites.size} more · A–Z",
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
                                "Matches · ${results.size}"
                            } else {
                                "${filter.label} · ${results.size}"
                            },
                            detail = "${results.size} of ${SiteCatalog.sites.size}",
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

@Composable
private fun DiscoverSectionHeader(
    title: String,
    detail: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 2.dp, start = 2.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = detail,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DiscoverSiteRow(
    site: SupportedSite,
    onClick: () -> Unit,
    onAddConstant: (ConstantStream) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(scheme.surfaceVariant.copy(alpha = 0.22f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SiteMonogram(site = site, size = 38.dp)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = site.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (site.requiresBrowser) MiniBadge("Browser", scheme.error)
                if (site.requiresSignIn) MiniBadge("Sign-in", scheme.error)
            }
            Text(
                text = siteRowMeta(site),
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (site.constantStreams.size == 1) {
            ConstantAddButton(
                label = "Add",
                onClick = { onAddConstant(site.constantStreams.first()) },
            )
        } else if (site.constantStreams.size > 1) {
            MiniBadge("${site.constantStreams.size} live", scheme.primary)
        }
        Icon(
            imageVector = TukiIcons.ChevronRight,
            contentDescription = null,
            tint = scheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(18.dp),
        )
    }
}

private fun siteRowMeta(site: SupportedSite): String = buildString {
    append(site.primaryDomain)
    val extraDomains = site.urls.size - 1
    if (extraDomains > 0) append(" +$extraDomains")
    append(" · ")
    append(
        site.types.joinToString(" + ") { type ->
            when (type) {
                "live" -> "Live"
                "vod" -> "VOD"
                else -> type.replaceFirstChar { it.uppercase() }
            }
        },
    )
    site.region?.let { append(" · ").append(it) }
}

@Composable
private fun ConstantAddButton(
    label: String,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(scheme.primaryContainer)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = scheme.onPrimaryContainer,
            maxLines = 1,
        )
    }
}

@Composable
private fun MiniBadge(
    text: String,
    color: Color,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 5.dp, vertical = 1.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = color,
            maxLines = 1,
        )
    }
}

@Composable
private fun DiscoverEmptyState(
    onClear: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(scheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = TukiIcons.Search,
                contentDescription = null,
                tint = scheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            text = "No matching sites",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = scheme.onSurface,
        )
        Text(
            text = "Nothing in the Streamlink ${SiteCatalog.STREAMLINK_VERSION} catalog matches " +
                "this search and filter. Try a site name, plugin id or domain like twitch.tv.",
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Button(onClick = onClear) {
            Text("Clear search & filters")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SiteDetailSheet(
    site: SupportedSite,
    onUseSite: () -> Unit,
    onAddConstant: (ConstantStream) -> Unit,
    onClose: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalTukiPalette.current
    val quickPreset = site.curatedPreset?.let { key ->
        FULL_PRESET_PLATFORMS.firstOrNull { it.key == key }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SiteMonogram(site = site, size = 48.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = site.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                )
                Text(
                    text = "Streamlink plugin id · ${site.id}",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    imageVector = TukiIcons.Close,
                    contentDescription = "Close site details",
                    tint = scheme.onSurfaceVariant,
                )
            }
        }

        Text(
            text = site.description,
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (site.hasQuickPreset && quickPreset != null) {
                DetailPill(
                    text = "Quick setup preset",
                    container = scheme.primaryContainer.copy(alpha = 0.7f),
                    content = scheme.onPrimaryContainer,
                )
            }
            if (site.supportsLive) {
                DetailPill(
                    text = "Live",
                    container = palette.live.copy(alpha = 0.16f),
                    content = palette.live,
                )
            }
            if (site.supportsVod) {
                DetailPill(
                    text = "VOD",
                    container = scheme.secondary.copy(alpha = 0.16f),
                    content = scheme.secondary,
                )
            }
            site.region?.let { region ->
                DetailPill(
                    text = region,
                    container = scheme.surfaceVariant.copy(alpha = 0.6f),
                    content = scheme.onSurfaceVariant,
                )
            }
            if (site.requiresBrowser) {
                DetailPill(
                    text = "Browser required",
                    container = scheme.errorContainer.copy(alpha = 0.55f),
                    content = scheme.onErrorContainer,
                )
            }
            if (site.requiresSignIn) {
                DetailPill(
                    text = "Sign-in",
                    container = scheme.errorContainer.copy(alpha = 0.55f),
                    content = scheme.onErrorContainer,
                )
            }
        }

        SiteConstraintCallouts(site)

        if (site.constantStreams.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SheetSectionTitle(
                    if (site.constantStreams.size == 1) "Constant stream" else "Constant streams",
                )
                Text(
                    text = "Tap Add to save and resolve the fixed live URL.",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                )
                site.constantStreams.forEach { stream ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(scheme.surfaceVariant.copy(alpha = 0.35f))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = stream.label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = scheme.onSurface,
                            )
                            Text(
                                text = stream.url,
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        ConstantAddButton(
                            label = "Add",
                            onClick = { onAddConstant(stream) },
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SheetSectionTitle(
                if (site.urls.size == 1) "Supported URL" else "Supported URLs",
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                site.urls.forEach { domain -> DomainChip(domain) }
            }
        }

        if (site.notes.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SheetSectionTitle("Streamlink notes")
                site.notes.forEach { note ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                        Text(
                            text = note,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        if (site.arguments.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SheetSectionTitle("Streamlink CLI plugin options")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    site.arguments.forEach { argument ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(scheme.surfaceVariant.copy(alpha = 0.45f))
                                .padding(horizontal = 7.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = argument,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                ),
                                color = scheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Text(
                    text = "Reference only — TukiWatch does not expose plugin options UI in v1.",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        }

        if (site.metadata.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SheetSectionTitle("Streamlink metadata fields")
                Text(
                    text = site.metadata.joinToString(", "),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(scheme.primaryContainer.copy(alpha = 0.35f))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            if (quickPreset != null) {
                Text(
                    text = "In Add Stream · quick preset",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                )
                Text(
                    text = "Opens preset mode with template ${quickPreset.urlTemplate}. " +
                        "The existing identifier field, Target URL card and preview behavior stay unchanged.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            } else {
                Text(
                    text = "In Add Stream · URL-only",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                )
                Text(
                    text = "No template is invented. Add shows \"${site.name} page URL\"; " +
                        "paste a page link from one of the supported domains and Preview resolves it " +
                        "with Streamlink's ${site.id} plugin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        }

        Button(
            onClick = onUseSite,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Use this site in Add Stream →")
        }
        TextButton(
            onClick = onClose,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Back to results")
        }
    }
}

@Composable
private fun SheetSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
private fun DetailPill(
    text: String,
    container: Color,
    content: Color,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(container)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = content,
            maxLines = 1,
        )
    }
}

@Composable
private fun DomainChip(domain: String) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(scheme.surfaceVariant.copy(alpha = 0.45f))
            .border(1.dp, scheme.outline.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(
            text = domain,
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurface,
        )
    }
}
