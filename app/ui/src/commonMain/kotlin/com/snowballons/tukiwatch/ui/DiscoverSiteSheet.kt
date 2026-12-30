package com.snowballons.tukiwatch.ui

import com.snowballons.tukiwatch.ui.res.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.snowballons.tukiwatch.catalog.ConstantStream
import com.snowballons.tukiwatch.catalog.SupportedSite
import com.snowballons.tukiwatch.ui.theme.LocalTukiPalette

@Composable
internal fun DiscoverEmptyState(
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
            text = stringResource(Res.string.discover_no_sites_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = scheme.onSurface,
        )
        Text(
            text = stringResource(Res.string.discover_no_sites_body),
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Button(onClick = onClear) {
            Text(stringResource(Res.string.discover_clear_filters))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SiteDetailSheet(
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
                    text = site.primaryDomain,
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
                    contentDescription = stringResource(Res.string.discover_close_details),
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
                    text = stringResource(Res.string.discover_pill_quick_preset),
                    container = scheme.primaryContainer.copy(alpha = 0.7f),
                    content = scheme.onPrimaryContainer,
                )
            }
            if (site.supportsLive) {
                DetailPill(
                    text = stringResource(Res.string.common_live),
                    container = palette.live.copy(alpha = 0.16f),
                    content = palette.live,
                )
            }
            if (site.supportsVod) {
                DetailPill(
                    text = stringResource(Res.string.discover_vod),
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
                    text = stringResource(Res.string.discover_browser_required),
                    container = scheme.errorContainer.copy(alpha = 0.55f),
                    content = scheme.onErrorContainer,
                )
            }
            if (site.requiresSignIn) {
                DetailPill(
                    text = stringResource(Res.string.discover_badge_sign_in),
                    container = scheme.errorContainer.copy(alpha = 0.55f),
                    content = scheme.onErrorContainer,
                )
            }
        }

        SiteConstraintCallouts(site)

        if (site.constantStreams.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SheetSectionTitle(
                    stringResource(
                        if (site.constantStreams.size == 1) Res.string.discover_constant_stream
                        else Res.string.discover_constant_streams,
                    ),
                )
                Text(
                    text = stringResource(Res.string.discover_tap_add_hint),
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
                            label = stringResource(Res.string.common_add),
                            onClick = { onAddConstant(stream) },
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SheetSectionTitle(
                stringResource(
                    if (site.urls.size == 1) Res.string.discover_supported_url
                    else Res.string.discover_supported_urls,
                ),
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
                SheetSectionTitle(stringResource(Res.string.discover_notes))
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

        Button(
            onClick = onUseSite,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(Res.string.discover_open_in_add))
        }
        TextButton(
            onClick = onClose,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(Res.string.discover_back_to_results))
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
