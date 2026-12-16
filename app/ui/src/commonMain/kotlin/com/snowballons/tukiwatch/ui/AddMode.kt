package com.snowballons.tukiwatch.ui

import com.snowballons.tukiwatch.catalog.SiteCatalog
import com.snowballons.tukiwatch.catalog.SupportedSite

enum class AddHelperTone {
    NONE,
    NEUTRAL,
    GOOD,
    WARN,
    ERROR,
}

data class AddUrlState(
    val resolvedUrl: String,
    val helper: String?,
    val helperTone: AddHelperTone,
    val showTargetCard: Boolean,
    val isUrlOnly: Boolean,
)

/**
 * Pure URL derivation for Add Stream. Preset mode keeps the existing template
 * behavior; URL-only catalog mode accepts only an absolute http(s) page URL
 * and never invents a template. Host matching is feedback only, not a block.
 */
fun resolveAddUrlState(
    preset: PlatformPreset,
    urlOnlySite: SupportedSite?,
    input: String,
): AddUrlState {
    val trimmed = input.trim()

    if (urlOnlySite != null) {
        val domains = urlOnlySite.urls.joinToString(", ")
        val isHttp = trimmed.startsWith("http://") || trimmed.startsWith("https://")
        if (trimmed.isEmpty()) {
            return AddUrlState(
                resolvedUrl = "",
                helper = "Paste the full page URL from one of: $domains.",
                helperTone = AddHelperTone.NEUTRAL,
                showTargetCard = false,
                isUrlOnly = true,
            )
        }
        if (!isHttp) {
            return AddUrlState(
                resolvedUrl = "",
                helper = "Enter a full URL starting with https:// (or http://). Supported domains: $domains.",
                helperTone = AddHelperTone.ERROR,
                showTargetCard = false,
                isUrlOnly = true,
            )
        }
        val host = SiteCatalog.hostFromUrl(trimmed)
        val matched = host?.let { SiteCatalog.matchingDomain(urlOnlySite, it) }
        return when {
            matched != null -> AddUrlState(
                resolvedUrl = trimmed,
                helper = "Host matches $matched. Streamlink resolves this page with the ${urlOnlySite.id} plugin.",
                helperTone = AddHelperTone.GOOD,
                showTargetCard = false,
                isUrlOnly = true,
            )
            host != null -> AddUrlState(
                resolvedUrl = trimmed,
                helper = "Host $host is not listed for ${urlOnlySite.name}. You can still preview it, or choose Custom URL.",
                helperTone = AddHelperTone.WARN,
                showTargetCard = false,
                isUrlOnly = true,
            )
            else -> AddUrlState(
                resolvedUrl = trimmed,
                helper = "Supported domains: $domains.",
                helperTone = AddHelperTone.NEUTRAL,
                showTargetCard = false,
                isUrlOnly = true,
            )
        }
    }

    val resolvedUrl = when {
        trimmed.isEmpty() -> ""
        trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
        preset.key == "youtube" &&
            !trimmed.startsWith("@") &&
            !trimmed.contains('/') &&
            !trimmed.contains('?') ->
            preset.urlTemplate.replace("{identifier}", "@$trimmed")
        else -> preset.urlTemplate.replace("{identifier}", trimmed.removePrefix("@"))
    }
    val isCustom = preset.key == "custom"
    return AddUrlState(
        resolvedUrl = resolvedUrl,
        helper = if (isCustom) {
            "Direct stream URL (HLS/DASH) or a page URL. The engine resolves it through Streamlink."
        } else {
            null
        },
        helperTone = if (isCustom) AddHelperTone.NEUTRAL else AddHelperTone.NONE,
        showTargetCard = resolvedUrl.isNotEmpty() && !isCustom,
        isUrlOnly = false,
    )
}
