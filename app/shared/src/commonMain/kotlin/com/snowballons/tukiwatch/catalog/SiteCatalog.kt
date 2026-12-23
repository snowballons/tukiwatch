package com.snowballons.tukiwatch.catalog

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class SiteCatalogPayload(
    val streamlinkVersion: String,
    val generatedFrom: String,
    val sites: List<SupportedSite>,
)

/**
 * Headless access to the 132 built-in Streamlink 8.6.3 plugins.
 *
 * All data is compiled into the app from [SITE_CATALOG_JSON]; there is no
 * network, backend or runtime scraping involved. This object is pure Kotlin
 * so both :shared tests and the Compose UI can use it on every target.
 */
object SiteCatalog {
    const val STREAMLINK_VERSION = "8.6.3"
    const val SOURCE_LABEL =
        "Streamlink 8.6.3 plugins documentation (https://streamlink.github.io/plugins.html)"

    private val json = Json { ignoreUnknownKeys = true }

    private val payload: SiteCatalogPayload by lazy {
        json.decodeFromString(SiteCatalogPayload.serializer(), SITE_CATALOG_JSON)
    }

    val generatedFrom: String get() = payload.generatedFrom

    val sites: List<SupportedSite> by lazy { payload.sites }

    val byId: Map<String, SupportedSite> by lazy { sites.associateBy { it.id } }

    /** Sites that open an existing quick preset template in Add Stream. */
    val quickSites: List<SupportedSite> by lazy {
        sites
            .filter { it.curatedPreset != null }
            .sortedWith(compareBy({ PRESET_ORDER[it.curatedPreset] ?: Int.MAX_VALUE }, { it.id }))
    }

    /** Sites with verified constant live URLs for one-tap add. */
    val constantSites: List<SupportedSite> by lazy {
        sites
            .filter { it.hasConstantStreams }
            .sortedWith(compareBy({ it.name.lowercase() }, { it.id }))
    }

    /** Long-tail sites shown after quick presets in the default A-Z view. */
    val longTailSites: List<SupportedSite> by lazy {
        sites
            .filter { it.curatedPreset == null }
            .sortedWith(compareBy({ it.name.lowercase() }, { it.id }))
    }

    /** Number of catalog sites matching each Discover filter chip. */
    val filterCounts: Map<SiteFilter, Int> by lazy {
        SiteFilter.entries.associateWith { filter -> sites.count(filter::matches) }
    }

    fun find(id: String?): SupportedSite? = id?.let { byId[it] }

    /**
     * Maps a quick-preset key from Add Stream to its built-in plugin.
     * `youtu-be` shares the `youtube` plugin; `instagram`, `trovo` and
     * `custom` are app presets but not built-in Streamlink plugins.
     */
    fun siteForPresetKey(presetKey: String): SupportedSite? = when (presetKey) {
        "youtu-be" -> byId["youtube"]
        "instagram", "trovo", "custom" -> null
        else -> byId[presetKey]?.takeIf { it.curatedPreset == presetKey }
    }

    /**
     * Searches name, plugin id, domains, description, region and live/VOD
     * types. Every whitespace-separated token must match. Default view
     * (blank query + All) groups the 17 quick sites first, then A-Z.
     */
    fun filter(query: String = "", filter: SiteFilter = SiteFilter.ALL): List<SupportedSite> {
        val tokens = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
        val filtered = sites.filter { site ->
            filter.matches(site) && (tokens.isEmpty() || tokens.all { it in searchHaystack(site) })
        }
        return if (tokens.isEmpty() && filter == SiteFilter.ALL) {
            quickSites + longTailSites
        } else {
            filtered.sortedWith(compareBy({ it.name.lowercase() }, { it.id }))
        }
    }

    private fun searchHaystack(site: SupportedSite): String =
        buildString {
            append(site.name).append(' ')
            append(site.id).append(' ')
            site.urls.forEach { append(it).append(' ') }
            append(site.description).append(' ')
            append(site.region.orEmpty()).append(' ')
            append(site.types.joinToString(" "))
        }.lowercase()

    /**
     * Extracts a lowercase host from an http/https URL, or null when the URL
     * is not absolute. Kept in commonMain so it has no java.net dependency.
     */
    fun hostFromUrl(url: String): String? {
        val trimmed = url.trim()
        val schemeEnd = trimmed.indexOf("://")
        if (schemeEnd <= 0) return null
        val scheme = trimmed.substring(0, schemeEnd).lowercase()
        if (scheme != "http" && scheme != "https") return null
        val rest = trimmed.substring(schemeEnd + 3)
        val authority = rest.substringBefore('/').substringBefore('?').substringBefore('#')
        if (authority.isEmpty()) return null
        val host = if (authority.startsWith("[")) {
            authority.substringAfter('[').substringBefore(']')
        } else {
            authority.substringBefore(':')
        }
        return host.trim().trimEnd('.').lowercase().ifEmpty { null }
    }

    /** True when [host] is [domain] or a subdomain of it (www-insensitive). */
    fun hostMatchesDomain(host: String, domain: String): Boolean {
        val normalizedHost = normalizeHost(host)
        val normalizedDomain = normalizeHost(domain.substringBefore('/').substringBefore(':'))
        if (normalizedHost.isEmpty() || normalizedDomain.isEmpty()) return false
        return normalizedHost == normalizedDomain || normalizedHost.endsWith(".$normalizedDomain")
    }

    /** Returns the matched catalog domain for [host], or null. */
    fun matchingDomain(site: SupportedSite, host: String): String? =
        site.urls.firstOrNull { hostMatchesDomain(host, it) }

    private fun normalizeHost(value: String): String =
        value.trim().trimEnd('.').lowercase().removePrefix("www.")

    private val PRESET_ORDER = listOf(
        "twitch", "youtube", "tiktok", "kick", "facebook", "bigo",
        "dailymotion", "vimeo", "steam", "bilibili", "huya", "picarto",
        "vk", "dlive", "goodgame", "abematv", "aloula",
    ).withIndex().associate { (index, key) -> key to index }
}
