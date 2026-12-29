package com.snowballons.tukiwatch

import com.snowballons.tukiwatch.model.UrlKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/** Canonical form shared by storage and membership checks. */
class UrlKeyTest {
    @Test
    fun dropsWwwAndTrailingSlashes() {
        assertEquals(
            "https://twitch.tv/lofigirl",
            UrlKey.normalize("https://www.twitch.tv/lofigirl/"),
        )
    }

    @Test
    fun upgradesHttpToHttps() {
        assertEquals(
            "https://kick.com/xqc",
            UrlKey.normalize("http://kick.com/xqc"),
        )
    }

    @Test
    fun lowercasesHostButNotPath() {
        assertEquals(
            "https://twitch.tv/LofiGirl",
            UrlKey.normalize("HTTPS://WWW.Twitch.TV/LofiGirl"),
        )
    }

    @Test
    fun dropsFragmentAndDefaultPort() {
        assertEquals("https://twitch.tv/a", UrlKey.normalize("https://twitch.tv:443/a#chat"))
        assertEquals("https://twitch.tv/a", UrlKey.normalize("http://twitch.tv:443/a"))
        assertEquals("https://example.com:8443/a", UrlKey.normalize("https://example.com:8443/a"))
    }

    @Test
    fun dropsTrackingParamsAndSortsTheRest() {
        assertEquals(
            "https://youtube.com/watch?v=abc&x=1",
            UrlKey.normalize("https://www.youtube.com/watch?si=xyz&x=1&utm_source=share&v=abc#t=10"),
        )
    }

    @Test
    fun keepsQueryThatCarriesIdentity() {
        val a = UrlKey.normalize("https://www.youtube.com/watch?v=dQw4w9WgXcQ")
        val b = UrlKey.normalize("https://youtube.com/watch?v=dQw4w9WgXcQ&utm_medium=x")
        assertEquals(a, b)
        assertNotEquals(a, UrlKey.normalize("https://youtube.com/watch?v=other"))
    }

    @Test
    fun differentChannelsStayDifferent() {
        assertNotEquals(
            UrlKey.normalize("https://twitch.tv/a"),
            UrlKey.normalize("https://twitch.tv/b"),
        )
    }

    @Test
    fun blankAndRelativeInputStayUsable() {
        assertEquals("", UrlKey.normalize("   "))
        assertEquals("twitch.tv/a", UrlKey.normalize("twitch.tv/a/"))
    }

    @Test
    fun normalizingTwiceChangesNothing() {
        val inputs = listOf(
            "http://www.twitch.tv/ninja/?utm_source=x",
            "https://youtu.be/dQw4w9WgXcQ?si=abc",
            "https://example.com:8443/path/",
        )
        for (input in inputs) {
            val once = UrlKey.normalize(input)
            assertEquals(once, UrlKey.normalize(once), input)
        }
    }
}
