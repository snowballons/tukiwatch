package com.snowballons.tukiwatch

import com.snowballons.tukiwatch.model.SharedUrl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * URL intake rules for the intents that can start the app. These used to live
 * inline in MainActivity, where no test could reach them.
 */
class SharedUrlTest {
    @Test
    fun sharedTextKeepsTheFirstLink() {
        assertEquals(
            "https://twitch.tv/ninja",
            SharedUrl.fromSharedText("Watching https://twitch.tv/ninja on my phone"),
        )
    }

    @Test
    fun sharedTextWithoutLinkIsRejected() {
        assertNull(SharedUrl.fromSharedText("look at this stream"))
        assertNull(SharedUrl.fromSharedText(""))
        assertNull(SharedUrl.fromSharedText(null))
    }

    @Test
    fun tukiwatchLinkKeepsAFullUrl() {
        assertEquals(
            "https://twitch.tv/ninja?x=1",
            SharedUrl.fromTukiwatchLink("//https://twitch.tv/ninja?x=1"),
        )
    }

    @Test
    fun tukiwatchLinkAssumesHttpsForABareHost() {
        assertEquals("https://twitch.tv/ninja", SharedUrl.fromTukiwatchLink("twitch.tv/ninja"))
    }

    @Test
    fun emptyTukiwatchLinkIsRejected() {
        assertNull(SharedUrl.fromTukiwatchLink(""))
        assertNull(SharedUrl.fromTukiwatchLink("//"))
        assertNull(SharedUrl.fromTukiwatchLink(null))
    }

    @Test
    fun webLinkMustBeHttp() {
        assertEquals("https://example.com/a", SharedUrl.fromWebLink("https://example.com/a"))
        assertEquals("http://example.com/a", SharedUrl.fromWebLink(" http://example.com/a "))
        assertNull(SharedUrl.fromWebLink("ftp://example.com/a"))
        assertNull(SharedUrl.fromWebLink("example.com/a"))
    }
}
