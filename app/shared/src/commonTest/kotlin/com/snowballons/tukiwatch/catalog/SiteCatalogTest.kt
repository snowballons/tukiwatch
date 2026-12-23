package com.snowballons.tukiwatch.catalog

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SiteCatalogTest {
    @Test
    fun catalogMatchesPinnedStreamlink863Counts() {
        assertEquals("8.6.3", SiteCatalog.STREAMLINK_VERSION)
        assertTrue(SiteCatalog.generatedFrom.contains("8.6.3"))
        assertTrue(SiteCatalog.generatedFrom.contains("streamlink.github.io/plugins.html"))
        assertEquals(132, SiteCatalog.sites.size)
        assertEquals(132, SiteCatalog.byId.size)
        assertEquals(132, SiteCatalog.sites.map { it.id }.toSet().size)
        assertEquals(130, SiteCatalog.sites.count { it.supportsLive })
        assertEquals(72, SiteCatalog.sites.count { it.supportsVod })
        assertEquals(221, SiteCatalog.sites.sumOf { it.urls.size })
        assertEquals(35, SiteCatalog.sites.count { it.urls.size > 1 })
        assertEquals(49, SiteCatalog.sites.count { it.isRegional })
        assertEquals(32, SiteCatalog.sites.mapNotNull { it.region }.map { it.lowercase() }.toSet().size)
        assertEquals(8, SiteCatalog.sites.count { it.requiresSignIn })
        assertEquals(2, SiteCatalog.sites.count { it.requiresBrowser })
        assertEquals(18, SiteCatalog.sites.count { it.arguments.isNotEmpty() })
        assertEquals(12, SiteCatalog.sites.count { it.notes.isNotEmpty() })
        assertEquals(65, SiteCatalog.sites.count { it.metadata.isNotEmpty() })
    }

    @Test
    fun catalogCarriesAccuratePerPluginFacts() {
        val twitch = SiteCatalog.find("twitch")
        assertNotNull(twitch)
        assertEquals("Twitch", twitch.name)
        assertEquals(listOf("twitch.tv"), twitch.urls)
        assertEquals("twitch", twitch.curatedPreset)
        assertTrue(twitch.supportsLive && twitch.supportsVod)
        assertNotNull(twitch.browser)
        assertTrue(twitch.browser.contains("client-integrity token"))
        assertEquals(5, twitch.notes.size)
        assertEquals(6, twitch.arguments.size)
        assertEquals(listOf("id", "author", "category", "title"), twitch.metadata)

        val kick = SiteCatalog.find("kick")
        assertNotNull(kick)
        assertNotNull(kick.browser)
        assertTrue(kick.browser.contains("JS challenge"))

        val steam = SiteCatalog.find("steam")
        assertNotNull(steam)
        assertEquals("Some streams require a login", steam.account)
        assertTrue(steam.urls.containsAll(listOf("steamcommunity.com", "steam.tv")))

        val delfi = SiteCatalog.find("delfi")
        assertNotNull(delfi)
        assertEquals(listOf("vod"), delfi.types)
        assertFalse(delfi.supportsLive)
        assertTrue(delfi.supportsVod)

        val googleDrive = SiteCatalog.find("googledrive")
        assertNotNull(googleDrive)
        assertEquals(listOf("vod"), googleDrive.types)
        assertFalse(googleDrive.supportsLive)
        assertTrue(googleDrive.supportsVod)

        val albavision = SiteCatalog.find("albavision")
        assertNotNull(albavision)
        assertEquals(13, albavision.urls.size)
        assertEquals("various", albavision.region)

        val zattoo = SiteCatalog.find("zattoo")
        assertNotNull(zattoo)
        assertEquals(14, zattoo.urls.size)
        assertEquals(4, zattoo.arguments.size)

        val ard = SiteCatalog.find("ard_mediathek")
        assertNotNull(ard)
        assertEquals("ARD Mediathek", ard.name)
        assertEquals(listOf("ardmediathek.de", "mediathek.daserste.de"), ard.urls)
        assertEquals(listOf("id", "author", "title"), ard.metadata)
        assertEquals("Germany", ard.region)
    }

    @Test
    fun constantStreamsAreCuratedAndMatchCatalogDomains() {
        assertEquals(21, SiteCatalog.constantSites.size)
        assertEquals(21, SiteCatalog.sites.count { it.hasConstantStreams })
        assertEquals(37, SiteCatalog.constantSites.sumOf { it.constantStreams.size })
        assertEquals(12, SiteCatalog.constantSites.count { it.constantStreams.size == 1 })
        assertEquals(9, SiteCatalog.constantSites.count { it.constantStreams.size > 1 })
        assertTrue(SiteCatalog.constantSites.none { it.hasQuickPreset })
        assertTrue(SiteCatalog.quickSites.none { it.hasConstantStreams })

        val allUrls = SiteCatalog.constantSites.flatMap { site -> site.constantStreams.map { it.url } }
        assertEquals(allUrls.size, allUrls.toSet().size)
        SiteCatalog.constantSites.forEach { site ->
            assertTrue(site.constantStreams.isNotEmpty(), "Empty constant list on ${site.id}")
            site.constantStreams.forEach { stream ->
                assertTrue(stream.label.isNotBlank(), "Blank label on ${site.id}")
                assertTrue(stream.url.startsWith("https://"), "Not HTTPS on ${site.id}: ${stream.url}")
                val host = assertNotNull(SiteCatalog.hostFromUrl(stream.url))
                assertNotNull(
                    SiteCatalog.matchingDomain(site, host),
                    "Host $host is not listed for ${site.id}",
                )
            }
        }

        val ard = assertNotNull(SiteCatalog.find("ard_mediathek"))
        assertEquals(
            listOf("https://www.ardmediathek.de/live"),
            ard.constantStreams.map { it.url },
        )
        val turkuvaz = assertNotNull(SiteCatalog.find("turkuvaz"))
        assertEquals(8, turkuvaz.constantStreams.size)
        assertEquals("ATV", turkuvaz.constantStreams.first { it.url.contains("atv.com.tr") }.label)
    }

    @Test
    fun quickPresetMappingIsHonest() {
        assertEquals(17, SiteCatalog.quickSites.size)
        assertEquals(115, SiteCatalog.longTailSites.size)
        assertEquals(SiteCatalog.sites.size, SiteCatalog.quickSites.size + SiteCatalog.longTailSites.size)

        assertEquals("youtube", SiteCatalog.siteForPresetKey("youtu-be")?.id)
        assertEquals("youtube", SiteCatalog.siteForPresetKey("youtube")?.id)
        assertEquals("abematv", SiteCatalog.siteForPresetKey("abematv")?.id)
        assertEquals("Twitch", SiteCatalog.siteForPresetKey("twitch")?.name)
        assertNull(SiteCatalog.siteForPresetKey("instagram"))
        assertNull(SiteCatalog.siteForPresetKey("trovo"))
        assertNull(SiteCatalog.siteForPresetKey("custom"))
        assertNull(SiteCatalog.siteForPresetKey("does-not-exist"))

        SiteCatalog.quickSites.forEach { site ->
            val key = assertNotNull(site.curatedPreset)
            assertEquals(site.id, SiteCatalog.siteForPresetKey(key)?.id)
        }
        val quickIdsByPreset = SiteCatalog.quickSites.map { it.curatedPreset }
        assertEquals(
            listOf(
                "twitch", "youtube", "tiktok", "kick", "facebook", "bigo",
                "dailymotion", "vimeo", "steam", "bilibili", "huya", "picarto",
                "vk", "dlive", "goodgame", "abematv", "aloula",
            ),
            quickIdsByPreset,
        )
    }

    @Test
    fun filtersUseCatalogMetadata() {
        assertEquals(132, SiteCatalog.filterCounts[SiteFilter.ALL])
        assertEquals(130, SiteCatalog.filterCounts[SiteFilter.LIVE])
        assertEquals(72, SiteCatalog.filterCounts[SiteFilter.VOD])
        assertEquals(124, SiteCatalog.filterCounts[SiteFilter.NO_SIGN_IN])
        assertEquals(49, SiteCatalog.filterCounts[SiteFilter.REGIONAL])
        assertEquals(2, SiteCatalog.filterCounts[SiteFilter.BROWSER_REQUIRED])

        val defaultView = SiteCatalog.filter()
        assertEquals(132, defaultView.size)
        assertEquals(SiteCatalog.quickSites.map { it.id }, defaultView.take(17).map { it.id })
        val tail = defaultView.drop(17)
        assertEquals(tail.sortedWith(compareBy({ it.name.lowercase() }, { it.id })), tail)
        assertTrue(tail.none { it.hasQuickPreset })

        assertEquals(
            setOf("kick", "twitch"),
            SiteCatalog.filter(filter = SiteFilter.BROWSER_REQUIRED).map { it.id }.toSet(),
        )
        val vodSites = SiteCatalog.filter(filter = SiteFilter.VOD)
        assertEquals(72, vodSites.size)
        assertTrue(vodSites.any { it.id == "delfi" })
        assertTrue(vodSites.any { it.id == "googledrive" })
        assertEquals(vodSites.sortedWith(compareBy({ it.name.lowercase() }, { it.id })), vodSites)
        assertEquals(
            SiteCatalog.sites.filter { it.supportsLive }.size,
            SiteCatalog.filter(filter = SiteFilter.LIVE).size,
        )
    }

    @Test
    fun searchMatchesNameIdDomainDescriptionRegionAndTypes() {
        assertTrue(SiteCatalog.filter("twitch").any { it.id == "twitch" })
        assertTrue(SiteCatalog.filter("TWITCH").any { it.id == "twitch" })
        assertTrue(SiteCatalog.filter("kick.com").any { it.id == "kick" })
        assertTrue(SiteCatalog.filter("zattoo.com").any { it.id == "zattoo" })
        assertTrue(SiteCatalog.filter("ard_mediathek").any { it.id == "ard_mediathek" })
        assertTrue(SiteCatalog.filter("ARD Mediathek").any { it.id == "ard_mediathek" })
        assertTrue(SiteCatalog.filter("Japan").any { it.id == "abematv" })
        assertTrue(SiteCatalog.filter("german public").any { it.id == "ard_mediathek" })
        assertTrue(SiteCatalog.filter("vod").any { it.id == "delfi" })
        assertTrue(SiteCatalog.filter("zzzz-no-such-site").isEmpty())

        val liveTwitchQuery = SiteCatalog.filter("twitch", SiteFilter.LIVE)
        assertEquals(listOf("twitch"), liveTwitchQuery.map { it.id })
        assertTrue(SiteCatalog.filter("twitch", SiteFilter.VOD).any { it.id == "twitch" })
        assertTrue(SiteCatalog.filter("twitch", SiteFilter.BROWSER_REQUIRED).any { it.id == "twitch" })
        assertTrue(SiteCatalog.filter("twitch", SiteFilter.REGIONAL).isEmpty())
    }

    @Test
    fun urlHostExtractionAndMatchingAreStrict() {
        assertEquals("www.ardmediathek.de", SiteCatalog.hostFromUrl("https://www.ardmediathek.de/video/123?x=1"))
        assertEquals("example.com", SiteCatalog.hostFromUrl("http://Example.COM:8080/live"))
        assertEquals("example.com", SiteCatalog.hostFromUrl("  https://example.com  "))
        assertNull(SiteCatalog.hostFromUrl("example.com/live"))
        assertNull(SiteCatalog.hostFromUrl("ftp://example.com/live"))
        assertNull(SiteCatalog.hostFromUrl("https:///missing-host"))

        assertTrue(SiteCatalog.hostMatchesDomain("www.ardmediathek.de", "ardmediathek.de"))
        assertTrue(SiteCatalog.hostMatchesDomain("ardmediathek.de", "www.ardmediathek.de"))
        assertTrue(SiteCatalog.hostMatchesDomain("foo.mediathek.daserste.de", "mediathek.daserste.de"))
        assertTrue(SiteCatalog.hostMatchesDomain("twitch.tv", "twitch.tv"))
        assertFalse(SiteCatalog.hostMatchesDomain("notardmediathek.de", "ardmediathek.de"))
        assertFalse(SiteCatalog.hostMatchesDomain("evil-ardmediathek.de", "ardmediathek.de"))
        assertFalse(SiteCatalog.hostMatchesDomain("", "twitch.tv"))

        val ard = assertNotNull(SiteCatalog.find("ard_mediathek"))
        assertEquals(
            "ardmediathek.de",
            SiteCatalog.matchingDomain(ard, "www.ardmediathek.de"),
        )
        assertEquals(
            "mediathek.daserste.de",
            SiteCatalog.matchingDomain(ard, "mediathek.daserste.de"),
        )
        assertNull(SiteCatalog.matchingDomain(ard, "youtube.com"))

        val zattoo = assertNotNull(SiteCatalog.find("zattoo"))
        assertEquals("www.saktv.ch", SiteCatalog.matchingDomain(zattoo, "saktv.ch"))
        assertEquals("zattoo.com", SiteCatalog.matchingDomain(zattoo, "www.zattoo.com"))
    }
}
