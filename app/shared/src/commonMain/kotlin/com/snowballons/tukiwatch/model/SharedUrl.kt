package com.snowballons.tukiwatch.model

/**
 * URL intake for the intents that can start the app.
 *
 * Android reads the Intent in MainActivity and passes only its strings here, so
 * the parsing rules stay free of Android types and get unit tests on the JVM.
 */
object SharedUrl {
    private val UrlInText = Regex("""https?://\S+""")

    /**
     * Share-sheet text. The shared body may be a bare URL or a sentence with a
     * link in it; the first `http(s)` token wins.
     */
    fun fromSharedText(text: String?): String? {
        if (text.isNullOrBlank()) return null
        return UrlInText.find(text)?.value
    }

    /**
     * Payload of a `tukiwatch://` link, i.e. the part after the scheme. A bare
     * host or path gets `https://`, so `tukiwatch://twitch.tv/x` works as well as
     * the fully qualified form.
     */
    fun fromTukiwatchLink(schemeSpecificPart: String?): String? {
        val raw = schemeSpecificPart?.trim()?.trimStart('/') ?: return null
        if (raw.isEmpty()) return null
        return if (isWebUrl(raw)) raw else "https://$raw"
    }

    /** A tapped web link (`ACTION_VIEW` with an http/https URI). */
    fun fromWebLink(url: String?): String? {
        val trimmed = url?.trim() ?: return null
        return trimmed.takeIf { it.isNotEmpty() && isWebUrl(it) }
    }

    private fun isWebUrl(value: String): Boolean {
        val lower = value.lowercase()
        return lower.startsWith("http://") || lower.startsWith("https://")
    }
}
