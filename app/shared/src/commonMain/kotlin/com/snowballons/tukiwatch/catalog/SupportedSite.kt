package com.snowballons.tukiwatch.catalog

import kotlinx.serialization.Serializable

/** One verified, fixed live URL for a catalog site (no channel search needed). */
@Serializable
data class ConstantStream(
    val label: String,
    val url: String,
)

/**
 * One built-in Streamlink plugin from the pinned 8.6.3 catalog.
 *
 * Fields mirror the official plugin documentation (name, description, URL
 * domains, live/VOD support, region/account/browser requirements, notes,
 * CLI plugin options and metadata fields). They are static facts, not a live
 * directory: there are no channel lists or stream URLs in this model.
 */
@Serializable
data class SupportedSite(
    val id: String,
    val name: String,
    val description: String = "",
    val urls: List<String> = emptyList(),
    val types: List<String> = emptyList(),
    val region: String? = null,
    val account: String? = null,
    val browser: String? = null,
    val notes: List<String> = emptyList(),
    val arguments: List<String> = emptyList(),
    val metadata: List<String> = emptyList(),
    val curatedPreset: String? = null,
    val constantStreams: List<ConstantStream> = emptyList(),
) {
    val supportsLive: Boolean get() = "live" in types
    val supportsVod: Boolean get() = "vod" in types
    val primaryDomain: String get() = urls.firstOrNull().orEmpty()
    val requiresSignIn: Boolean get() = !account.isNullOrBlank()
    val requiresBrowser: Boolean get() = !browser.isNullOrBlank()
    val isRegional: Boolean get() = !region.isNullOrBlank()

    /** True when one of the 20 Add Stream quick presets already has a template. */
    val hasQuickPreset: Boolean get() = curatedPreset != null

    /** True when the site has verified fixed live URL(s) for one-tap add. */
    val hasConstantStreams: Boolean get() = constantStreams.isNotEmpty()
}

/** Filter chips on Discover, evaluated against the committed catalog. */
enum class SiteFilter(val label: String, val heading: String) {
    ALL("All", "All supported sites"),
    LIVE("Live", "Live sites"),
    VOD("VOD", "VOD sites"),
    NO_SIGN_IN("No sign-in", "No sign-in required"),
    REGIONAL("Regional", "Regional sites"),
    BROWSER_REQUIRED("Browser req.", "Browser-required sites");

    fun matches(site: SupportedSite): Boolean = when (this) {
        ALL -> true
        LIVE -> site.supportsLive
        VOD -> site.supportsVod
        NO_SIGN_IN -> !site.requiresSignIn
        REGIONAL -> site.isRegional
        BROWSER_REQUIRED -> site.requiresBrowser
    }
}
