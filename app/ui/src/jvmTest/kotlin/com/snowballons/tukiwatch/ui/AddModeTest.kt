package com.snowballons.tukiwatch.ui

import com.snowballons.tukiwatch.catalog.SiteCatalog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AddModeTest {
    private val twitchPreset = FULL_PRESET_PLATFORMS.first { it.key == "twitch" }
    private val youtubePreset = FULL_PRESET_PLATFORMS.first { it.key == "youtube" }
    private val customPreset = FULL_PRESET_PLATFORMS.first { it.key == "custom" }
    private val ardMediathek = assertNotNull(SiteCatalog.find("ard_mediathek"))

    @Test
    fun presetModeKeepsExistingTemplateBehavior() {
        val blank = resolveAddUrlState(twitchPreset, urlOnlySite = null, input = "   ")
        assertEquals("", blank.resolvedUrl)
        assertFalse(blank.showTargetCard)
        assertNull(blank.helper)
        assertEquals(AddHelperTone.NONE, blank.helperTone)
        assertFalse(blank.isUrlOnly)

        val channel = resolveAddUrlState(twitchPreset, urlOnlySite = null, input = "ninja")
        assertEquals("https://www.twitch.tv/ninja", channel.resolvedUrl)
        assertTrue(channel.showTargetCard)
        assertNull(channel.helper)
        assertFalse(channel.isUrlOnly)

        val direct = resolveAddUrlState(
            twitchPreset,
            urlOnlySite = null,
            input = "https://example.com/live/stream.m3u8",
        )
        assertEquals("https://example.com/live/stream.m3u8", direct.resolvedUrl)
        assertTrue(direct.showTargetCard)

        val youtubeHandle = resolveAddUrlState(youtubePreset, urlOnlySite = null, input = "mkbhd")
        assertEquals("https://www.youtube.com/@mkbhd", youtubeHandle.resolvedUrl)
        assertTrue(youtubeHandle.showTargetCard)
    }

    @Test
    fun customPresetAcceptsRawUrlWithoutTargetCard() {
        val url = "https://example.com/live/stream.m3u8"
        val state = resolveAddUrlState(customPreset, urlOnlySite = null, input = url)

        assertEquals(url, state.resolvedUrl)
        assertFalse(state.showTargetCard)
        assertFalse(state.isUrlOnly)
        assertEquals(AddHelperTone.NEUTRAL, state.helperTone)
        assertNotNull(state.helper)
        assertTrue(state.helper.contains("Direct stream URL"))
    }

    @Test
    fun urlOnlyModeExplainsSupportedDomainsWhenBlank() {
        val state = resolveAddUrlState(twitchPreset, ardMediathek, input = "  ")

        assertTrue(state.isUrlOnly)
        assertEquals("", state.resolvedUrl)
        assertFalse(state.showTargetCard)
        assertEquals(AddHelperTone.NEUTRAL, state.helperTone)
        assertEquals(
            "Paste the full page URL from one of: ardmediathek.de, mediathek.daserste.de.",
            state.helper,
        )
    }

    @Test
    fun urlOnlyModeRejectsNonHttpInput() {
        val missingScheme = resolveAddUrlState(
            twitchPreset,
            ardMediathek,
            input = "ardmediathek.de/video/123",
        )
        assertEquals("", missingScheme.resolvedUrl)
        assertEquals(AddHelperTone.ERROR, missingScheme.helperTone)
        assertTrue(missingScheme.helper?.startsWith("Enter a full URL starting with https://") == true)

        val ftp = resolveAddUrlState(
            twitchPreset,
            ardMediathek,
            input = "ftp://ardmediathek.de/video/123",
        )
        assertEquals("", ftp.resolvedUrl)
        assertEquals(AddHelperTone.ERROR, ftp.helperTone)
    }

    @Test
    fun urlOnlyModeMatchesCatalogDomainsAndSubdomains() {
        val url = "https://www.ardmediathek.de/video/123?x=1"
        val state = resolveAddUrlState(twitchPreset, ardMediathek, input = url)

        assertTrue(state.isUrlOnly)
        assertEquals(url, state.resolvedUrl)
        assertFalse(state.showTargetCard)
        assertEquals(AddHelperTone.GOOD, state.helperTone)
        assertEquals(
            "Host matches ardmediathek.de. Streamlink resolves this page with the ard_mediathek plugin.",
            state.helper,
        )

        val secondDomain = resolveAddUrlState(
            twitchPreset,
            ardMediathek,
            input = "https://mediathek.daserste.de/foo/bar",
        )
        assertEquals(AddHelperTone.GOOD, secondDomain.helperTone)
        assertTrue(secondDomain.helper?.contains("mediathek.daserste.de") == true)
    }

    @Test
    fun urlOnlyModeWarnsOnUnlistedHostButStillAllowsPreview() {
        val url = "https://youtube.com/watch?v=1"
        val state = resolveAddUrlState(twitchPreset, ardMediathek, input = url)

        assertEquals(url, state.resolvedUrl)
        assertEquals(AddHelperTone.WARN, state.helperTone)
        assertFalse(state.showTargetCard)
        assertTrue(state.isUrlOnly)
        assertEquals(
            "Host youtube.com is not listed for ARD Mediathek. You can still preview it, or choose Custom URL.",
            state.helper,
        )
    }

    @Test
    fun constantStreamUrlResolvesInUrlOnlyMode() {
        val stream = assertNotNull(ardMediathek.constantStreams.firstOrNull())
        val state = resolveAddUrlState(customPreset, ardMediathek, input = stream.url)

        assertTrue(state.isUrlOnly)
        assertEquals(stream.url, state.resolvedUrl)
        assertEquals(AddHelperTone.GOOD, state.helperTone)
        assertTrue(state.helper?.contains("ard_mediathek") == true)
    }

    @Test
    fun everyCuratedCatalogSiteHasAnAddPreset() {
        val presetKeys = FULL_PRESET_PLATFORMS.map { it.key }.toSet()
        assertEquals(21, FULL_PRESET_PLATFORMS.size)
        assertEquals(20, FULL_PRESET_PLATFORMS.count { it.key != "custom" })

        SiteCatalog.quickSites.forEach { site ->
            val key = assertNotNull(site.curatedPreset, "Missing curatedPreset on ${site.id}")
            assertTrue(key in presetKeys, "No Add preset template for $key")
        }
        assertTrue("youtu-be" in presetKeys)
        assertEquals("youtube", SiteCatalog.siteForPresetKey("youtu-be")?.id)
    }
}
