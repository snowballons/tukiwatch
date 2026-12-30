package com.snowballons.tukiwatch.ui

import com.snowballons.tukiwatch.ui.res.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.snowballons.tukiwatch.EngineResult
import com.snowballons.tukiwatch.ErrorDetails
import com.snowballons.tukiwatch.net.ErrorDetailsFactory
import com.snowballons.tukiwatch.catalog.SiteCatalog
import com.snowballons.tukiwatch.net.NETWORK_ERROR_CLASS
import com.snowballons.tukiwatch.net.isNetworkError
import com.snowballons.tukiwatch.catalog.SupportedSite
import com.snowballons.tukiwatch.ui.theme.LocalTukiPalette
import com.snowballons.tukiwatch.ui.theme.PlatformColors

data class PlatformPreset(
    val key: String,
    val name: String,
    val urlTemplate: String,
    val placeholder: StringResource,
)

val FULL_PRESET_PLATFORMS = listOf(
    PlatformPreset("twitch", "Twitch", "https://www.twitch.tv/{identifier}", Res.string.preset_placeholder_twitch),
    PlatformPreset("youtube", "YouTube", "https://www.youtube.com/{identifier}", Res.string.preset_placeholder_youtube),
    PlatformPreset("youtu-be", "YouTube (youtu.be)", "https://youtu.be/{identifier}", Res.string.preset_placeholder_youtu_be),
    PlatformPreset("tiktok", "TikTok", "https://www.tiktok.com/@{identifier}", Res.string.preset_placeholder_tiktok),
    PlatformPreset("kick", "Kick", "https://kick.com/{identifier}", Res.string.preset_placeholder_kick),
    PlatformPreset("facebook", "Facebook", "https://www.facebook.com/{identifier}", Res.string.preset_placeholder_facebook),
    PlatformPreset("instagram", "Instagram", "https://www.instagram.com/{identifier}", Res.string.preset_placeholder_instagram),
    PlatformPreset("bigo", "Bigo Live", "https://www.bigo.tv/{identifier}", Res.string.preset_placeholder_bigo),
    PlatformPreset("dailymotion", "Dailymotion", "https://www.dailymotion.com/{identifier}", Res.string.preset_placeholder_dailymotion),
    PlatformPreset("vimeo", "Vimeo", "https://vimeo.com/{identifier}", Res.string.preset_placeholder_vimeo),
    PlatformPreset("steam", "Steam Community", "https://steamcommunity.com/{identifier}", Res.string.preset_placeholder_steam),
    PlatformPreset("bilibili", "Bilibili", "https://live.bilibili.com/{identifier}", Res.string.preset_placeholder_bilibili),
    PlatformPreset("huya", "Huya", "https://www.huya.com/{identifier}", Res.string.preset_placeholder_huya),
    PlatformPreset("picarto", "Picarto", "https://picarto.tv/{identifier}", Res.string.preset_placeholder_picarto),
    PlatformPreset("trovo", "Trovo", "https://trovo.live/{identifier}", Res.string.preset_placeholder_trovo),
    PlatformPreset("vk", "VK", "https://vk.com/{identifier}", Res.string.preset_placeholder_vk),
    PlatformPreset("dlive", "DLive", "https://dlive.tv/{identifier}", Res.string.preset_placeholder_dlive),
    PlatformPreset("goodgame", "GoodGame", "https://goodgame.ru/{identifier}", Res.string.preset_placeholder_goodgame),
    PlatformPreset("abematv", "AbemaTV", "https://abema.tv/{identifier}", Res.string.preset_placeholder_abematv),
    PlatformPreset("aloula", "Aloula", "https://www.aloula.sa/{identifier}", Res.string.preset_placeholder_aloula),
    PlatformPreset("custom", "Custom URL", "{identifier}", Res.string.preset_placeholder_custom),
)

/** Number of non-custom presets offered by Add Stream. */
val QUICK_PRESET_COUNT: Int = FULL_PRESET_PLATFORMS.count { it.key != "custom" }

private fun presetForSite(site: SupportedSite?): PlatformPreset? =
    site?.curatedPreset?.let { key ->
        FULL_PRESET_PLATFORMS.firstOrNull { it.key == key }
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddScreen(
    onPreview: (String) -> Unit,
    onSaveFavorite: (streamerName: String, url: String) -> Unit,
    onPlayUrl: (String) -> Unit,
    resolving: Boolean,
    previewResult: EngineResult?,
    statusMessage: String?,
    isFavorite: (String) -> Boolean = { false },
    offline: Boolean = false,
    initialSite: SupportedSite? = null,
    initialUrl: String? = null,
    onInitialSiteConsumed: () -> Unit = {},
    onOpenDiscover: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val startingPreset = presetForSite(initialSite)
    // Saveable so the form and its preview survive a tab switch, and process
    // death. Only keys and strings are saved; the objects are derived again.
    var selectedPresetKey by rememberSaveable {
        mutableStateOf((startingPreset ?: FULL_PRESET_PLATFORMS.first()).key)
    }
    var urlOnlySiteId by rememberSaveable {
        mutableStateOf(initialSite?.takeIf { startingPreset == null }?.id)
    }
    var inputIdentifier by rememberSaveable { mutableStateOf("") }
    var showPlatformPickerModal by rememberSaveable { mutableStateOf(false) }
    val selectedPreset = FULL_PRESET_PLATFORMS.firstOrNull { it.key == selectedPresetKey }
        ?: FULL_PRESET_PLATFORMS.first()

    // Apply a site selected in Discover once. The host clears the pending id
    // through onInitialSiteConsumed so later tab switches do not reapply it.
    LaunchedEffect(initialSite?.id, initialUrl) {
        val site = initialSite ?: return@LaunchedEffect
        val preset = presetForSite(site)
        if (preset != null) {
            selectedPresetKey = preset.key
            urlOnlySiteId = null
        } else {
            urlOnlySiteId = site.id
        }
        inputIdentifier = initialUrl.orEmpty()
        onInitialSiteConsumed()
    }

    val urlSite = urlOnlySiteId?.let { SiteCatalog.find(it) }
    val addUrlState = remember(selectedPreset, urlSite, inputIdentifier) {
        resolveAddUrlState(selectedPreset, urlSite, inputIdentifier)
    }
    val resolvedUrl = addUrlState.resolvedUrl
    val activePreview = previewResult?.takeIf {
        resolvedUrl.isNotBlank() && it.originalUrl == resolvedUrl
    }

    val derivedStreamerName = remember(inputIdentifier, activePreview?.author, resolvedUrl) {
        activePreview?.author?.takeIf { it.isNotBlank() && it.lowercase() != "live" && it.lowercase() != "video" }
            ?: StreamUtils.deriveStreamerName(resolvedUrl)
    }

    val isSaved = remember(resolvedUrl, previewResult, isFavorite) {
        if (resolvedUrl.isBlank()) false else isFavorite(resolvedUrl)
    }

    val contextSite = urlSite ?: SiteCatalog.siteForPresetKey(selectedPreset.key)
    val platformColor = PlatformColors.platformColor(selectedPreset.key)
    val palette = LocalTukiPalette.current
    val helperColor = when (addUrlState.helperTone) {
        AddHelperTone.GOOD -> palette.live
        AddHelperTone.ERROR -> MaterialTheme.colorScheme.error
        AddHelperTone.WARN -> MaterialTheme.colorScheme.secondary
        AddHelperTone.NEUTRAL, AddHelperTone.NONE -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val inputCaption = when {
        urlSite != null -> stringResource(Res.string.add_caption_site_url, urlSite.name)
        selectedPreset.key == "custom" -> stringResource(Res.string.add_caption_stream_url)
        else -> stringResource(Res.string.add_caption_channel, selectedPreset.name)
    }
    val inputPlaceholder = if (urlSite != null) {
        stringResource(
            Res.string.add_placeholder_paste_link,
            urlSite.urls.firstOrNull() ?: urlSite.primaryDomain,
        )
    } else {
        stringResource(selectedPreset.placeholder)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title Header
        Column {
            Text(
                text = stringResource(Res.string.add_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(Res.string.add_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Platform selector + Discover entry.
        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.outlinedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            )
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showPlatformPickerModal = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (urlSite != null) {
                            SiteMonogram(site = urlSite, size = 28.dp)
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(platformColor)
                            )
                        }
                        Column {
                            Text(
                                text = if (urlSite != null) stringResource(Res.string.add_site_url_only)
                                else stringResource(Res.string.add_platform_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = urlSite?.name ?: selectedPreset.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (urlSite != null) stringResource(Res.string.add_change)
                            else stringResource(Res.string.add_change_with_count, QUICK_PRESET_COUNT),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenDiscover)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = TukiIcons.Compass,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(Res.string.add_browse_sites, SiteCatalog.sites.size),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(Res.string.add_browse_sites_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.add_open),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }

        SiteConstraintCallouts(site = contextSite)

        // Compact input field with Clear (X) icon. The caption replaces the
        // floating label: M3's labelled box is 56 dp before it even holds text.
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = inputCaption,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TukiCompactField(
                value = inputIdentifier,
                onValueChange = { inputIdentifier = it },
                placeholder = inputPlaceholder,
                clearContentDescription = stringResource(Res.string.add_clear_input),
            )
            addUrlState.helper?.let { helper ->
                Text(
                    text = addHelperText(helper),
                    style = MaterialTheme.typography.labelSmall,
                    color = helperColor,
                )
            }
        }

        // URL Target preview card
        if (addUrlState.showTargetCard) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = stringResource(Res.string.add_target_url),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = resolvedUrl,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Preview & Save Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { onPreview(resolvedUrl) },
                enabled = resolvedUrl.isNotBlank() && !resolving,
                modifier = Modifier.weight(1.2f),
            ) {
                if (resolving) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .height(18.dp)
                            .width(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(Res.string.add_resolving))
                } else {
                    Text(stringResource(Res.string.add_preview))
                }
            }

            OutlinedButton(
                onClick = { onSaveFavorite(derivedStreamerName, resolvedUrl) },
                enabled = resolvedUrl.isNotBlank() && !resolving,
                modifier = Modifier.weight(0.9f),
            ) {
                val label = if (isSaved) stringResource(Res.string.add_saved_star)
                else stringResource(Res.string.add_add_star)
                Text(label)
            }
        }

        // Status message banner
        statusMessage?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        // Live preview area. Only show a result that matches the current target.
        activePreview?.let { result ->
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.add_preview_result),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )

            if (result.status == "error") {
                val details = result.errorDetails ?: ErrorDetailsFactory.unexpected(
                    message = result.message,
                    type = result.error ?: "unexpected",
                    errorClass = if (
                        result.message != null &&
                        isNetworkError(RuntimeException(result.message))
                    ) {
                        NETWORK_ERROR_CLASS
                    } else {
                        "unexpected"
                    },
                )
                StreamErrorCard(
                    details = details,
                    deviceOffline = offline,
                    onRetry = { onPreview(resolvedUrl) },
                )
            } else {
                StreamMetadataCard(result = result)
            }

            // Action Buttons after Preview
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        onSaveFavorite(derivedStreamerName, resolvedUrl)
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    val label = if (isSaved) stringResource(Res.string.add_saved_in_list)
                    else stringResource(Res.string.add_save_to_list)
                    Text(label)
                }

                if (result.status == "online" && result.directPlayable.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { onPlayUrl(resolvedUrl) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(Res.string.add_play_now))
                    }
                }
            }
        }
    }

    // Platform Picker Modal Dialog (full 20 platforms + Discover entry)
    if (showPlatformPickerModal) {
        PlatformPickerModal(
            currentPreset = if (urlSite == null) selectedPreset else null,
            onSelect = { preset ->
                selectedPresetKey = preset.key
                urlOnlySiteId = null
                showPlatformPickerModal = false
            },
            onOpenDiscover = {
                showPlatformPickerModal = false
                onOpenDiscover()
            },
            onDismiss = { showPlatformPickerModal = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlatformPickerModal(
    currentPreset: PlatformPreset?,
    onSelect: (PlatformPreset) -> Unit,
    onOpenDiscover: () -> Unit,
    onDismiss: () -> Unit,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val filteredPlatforms = remember(searchQuery) {
        if (searchQuery.isBlank()) FULL_PRESET_PLATFORMS
        else FULL_PRESET_PLATFORMS.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.key.contains(searchQuery, ignoreCase = true)
        }
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column {
                Text(
                    text = stringResource(Res.string.add_select_platform),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(Res.string.add_presets_summary, QUICK_PRESET_COUNT),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                    .clickable(onClick = onOpenDiscover)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = TukiIcons.Compass,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.add_browse_sites, SiteCatalog.sites.size),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(Res.string.add_discover_meta),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = stringResource(Res.string.discover_title),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            TukiSearchField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = stringResource(Res.string.add_filter_platforms),
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(filteredPlatforms, key = { it.key }) { preset ->
                    val isSelected = preset.key == currentPreset?.key
                    val brandColor = PlatformColors.platformColor(preset.key)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                else Color.Transparent
                            )
                            .clickable { onSelect(preset) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(brandColor)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preset.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = stringResource(preset.placeholder),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        if (isSelected) {
                            Text(
                                text = "✓",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(Res.string.common_cancel))
                }
            }
        }
    }
}

@Composable
private fun addHelperText(helper: AddHelper): String = when (helper) {
    is AddHelper.PastePageUrl ->
        stringResource(Res.string.add_helper_paste_domains, helper.domains)
    is AddHelper.NeedFullUrl ->
        stringResource(Res.string.add_helper_need_http, helper.domains)
    is AddHelper.LinkMatches ->
        stringResource(Res.string.add_helper_link_matches, helper.matched)
    is AddHelper.HostNotListed ->
        stringResource(Res.string.add_helper_host_not_listed, helper.host, helper.siteName)
    is AddHelper.SupportedDomains ->
        stringResource(Res.string.add_helper_supported_domains, helper.domains)
    AddHelper.DirectLink ->
        stringResource(Res.string.add_helper_direct_link)
}
