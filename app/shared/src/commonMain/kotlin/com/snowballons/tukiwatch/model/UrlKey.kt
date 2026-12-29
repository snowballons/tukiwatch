package com.snowballons.tukiwatch.model

/**
 * Canonical form of a stream URL, used both for storage and for My List
 * membership checks.
 *
 * Two spellings of the same channel must map to one favourite: the same link
 * pasted with `http://`, `www.`, a trailing slash, tracking parameters or
 * parameters in a different order. The canonical string is what gets stored,
 * so the UNIQUE column holds one row per channel.
 *
 * Rules, in order:
 * - trim outer whitespace; drop the `#fragment`
 * - lowercase the scheme and the host, and upgrade `http` to `https`
 * - drop a leading `www.`
 * - drop the default port (`:80`, `:443`)
 * - drop trailing slashes from the path
 * - drop known tracking parameters and sort the rest by name (the query is
 *   kept because it can carry the stream identity, e.g. YouTube `v=`)
 *
 * The path itself keeps its case: path segments can be case-sensitive.
 */
object UrlKey {
    /** Parameters that never identify a stream, only how it was shared. */
    private val TRACKING_PARAMS = setOf(
        "fbclid", "gclid", "dclid", "msclkid", "igshid", "si", "feature",
        "ref", "ref_src", "spm", "mc_cid", "mc_eid", "yclid", "twclid",
    )

    private val TRACKING_PREFIXES = listOf("utm_", "pk_", "mtm_")

    fun normalize(url: String): String {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return ""
        val noFragment = trimmed.substringBefore('#').trim()
        if (noFragment.isEmpty()) return ""

        val schemeEnd = noFragment.indexOf("://")
        if (schemeEnd < 0) {
            // Not an absolute URL: only whitespace, fragment and trailing slashes
            // are safe to touch.
            return noFragment.trimEnd('/')
        }

        var scheme = noFragment.substring(0, schemeEnd).lowercase()
        val rest = noFragment.substring(schemeEnd + 3)
        if (scheme == "http") scheme = "https"

        val authorityEnd = minOf(
            rest.indexOf('/').let { if (it < 0) rest.length else it },
            rest.indexOf('?').let { if (it < 0) rest.length else it },
            rest.length,
        )
        val authority = rest.substring(0, authorityEnd)
        val remainder = rest.substring(authorityEnd)

        // Keep any userinfo on the authority, but normalise only the host part.
        val at = authority.indexOf('@')
        val userInfo = if (at >= 0) authority.substring(0, at + 1) else ""
        val hostPort = authority.substring(userInfo.length)

        var port = ""
        var hostPart = hostPort
        val bracketed = hostPort.startsWith("[") && hostPort.contains("]")
        if (bracketed) {
            val close = hostPort.indexOf(']')
            hostPart = hostPort.substring(0, close + 1)
            val afterHost = hostPort.substring(close + 1)
            if (afterHost.startsWith(":")) port = afterHost.drop(1)
        } else {
            val portColon = hostPort.lastIndexOf(':')
            if (portColon > 0 && hostPort.substring(portColon + 1).all { it.isDigit() }) {
                port = hostPort.substring(portColon + 1)
                hostPart = hostPort.substring(0, portColon)
            }
        }
        var host = hostPart.lowercase().trimEnd('.')
        if (host.startsWith("www.")) host = host.removePrefix("www.")
        if ((scheme == "https" && port == "443") || (scheme == "http" && port == "80")) port = ""
        if (host.isEmpty()) return noFragment

        val query = remainder.substringAfter('?', "")
        val pathPart = remainder.substringBefore('?')
        val path = pathPart.trimEnd('/')

        val queryPart = canonicalQuery(query)
        val builder = StringBuilder()
        builder.append(scheme).append("://").append(userInfo).append(host)
        if (port.isNotEmpty()) builder.append(':').append(port)
        builder.append(path)
        if (queryPart.isNotEmpty()) builder.append('?').append(queryPart)
        return builder.toString()
    }

    private fun canonicalQuery(query: String): String {
        if (query.isEmpty()) return ""
        val kept = query.split('&')
            .filter { it.isNotEmpty() }
            .filterNot { part ->
                val name = part.substringBefore('=').lowercase()
                name in TRACKING_PARAMS || TRACKING_PREFIXES.any { name.startsWith(it) }
            }
        return kept.sorted().joinToString("&")
    }
}
