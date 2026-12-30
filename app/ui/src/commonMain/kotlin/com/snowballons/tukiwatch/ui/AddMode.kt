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

/** What the Add screen shows under the input; the screen maps it to resources. */
sealed interface AddHelper {
    data class PastePageUrl(val domains: String) : AddHelper
    data class NeedFullUrl(val domains: String) : AddHelper
    data class LinkMatches(val matched: String) : AddHelper
    data class HostNotListed(val host: String, val siteName: String) : AddHelper
    data class SupportedDomains(val domains: String) : AddHelper
    data object DirectLink : AddHelper
}

data class AddUrlState(
    val resolvedUrl: String,
    val helper: AddHelper?,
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
                helper = AddHelper.PastePageUrl(domains),
                helperTone = AddHelperTone.NEUTRAL,
                showTargetCard = false,
                isUrlOnly = true,
            )
        }
        if (!isHttp) {
            return AddUrlState(
                resolvedUrl = "",
                helper = AddHelper.NeedFullUrl(domains),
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
                helper = AddHelper.LinkMatches(matched),
                helperTone = AddHelperTone.GOOD,
                showTargetCard = false,
                isUrlOnly = true,
            )
            host != null -> AddUrlState(
                resolvedUrl = trimmed,
                helper = AddHelper.HostNotListed(host, urlOnlySite.name),
                helperTone = AddHelperTone.WARN,
                showTargetCard = false,
                isUrlOnly = true,
            )
            else -> AddUrlState(
                resolvedUrl = trimmed,
                helper = AddHelper.SupportedDomains(domains),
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
        helper = if (isCustom) AddHelper.DirectLink else null,
        helperTone = if (isCustom) AddHelperTone.NEUTRAL else AddHelperTone.NONE,
        showTargetCard = resolvedUrl.isNotEmpty() && !isCustom,
        isUrlOnly = false,
    )
}
