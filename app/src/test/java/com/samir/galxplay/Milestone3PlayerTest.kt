package com.samir.galxplay

import com.samir.galxplay.data.PlayerSettings
import com.samir.galxplay.domain.model.SkipInterval
import com.samir.galxplay.engine.SkipTimingsFetcher
import com.samir.galxplay.ui.player.GalxVideoEnhancer
import com.samir.galxplay.ui.player.VideoEnhancePreset
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Milestone3PlayerTest {

    @Test
    fun playerSettings_autoSkipDefaultsToOff() {
        assertFalse(PlayerSettings().autoSkipIntro)
    }

    @Test
    fun parseKitsuMalId_rejectsWrongAnimeTitleForDark() {
        val kitsuWrong = """
            {
              "data": [
                {
                  "id": "12915",
                  "attributes": {
                    "canonicalTitle": "Overlord: The Dark Warrior",
                    "titles": {"en": "Overlord: The Dark Warrior"}
                  },
                  "relationships": {
                    "mappings": {"data": [{"id": "m1", "type": "mappings"}]}
                  }
                }
              ],
              "included": [
                {
                  "id": "m1",
                  "attributes": {"externalSite": "myanimelist/anime", "externalId": "34428"}
                }
              ]
            }
        """.trimIndent()

        assertNull(SkipTimingsFetcher.parseKitsuMalId(kitsuWrong, "Dark"))
        assertEquals("34428", SkipTimingsFetcher.parseKitsuMalId(kitsuWrong, "Overlord: The Dark Warrior"))
    }

    @Test
    fun parseCinemetaImdbId_matchesExactSeries() {
        val sample = """
            {
              "metas": [
                {"id": "tt9999999", "name": "Dark Matter", "releaseInfo": "2024"},
                {"id": "tt5753856", "name": "Dark", "releaseInfo": "2017-2020"}
              ]
            }
        """.trimIndent()
        assertEquals("tt5753856", SkipTimingsFetcher.parseCinemetaImdbId(sample, "Dark", "2017"))
        assertNull(SkipTimingsFetcher.parseCinemetaImdbId(sample, "NonExistentShow"))
    }

    @Test
    fun parseAniSkipJson_extractsSortedIntroRecapAndOutro() {
        val sample = """
            {
              "found": true,
              "results": [
                {"skipType": "ed", "interval": {"startTime": 1320.5, "endTime": 1410.0}},
                {"skipType": "op", "interval": {"startTime": 85.0, "endTime": 175.0}},
                {"skipType": "recap", "interval": {"startTime": 0.0, "endTime": 45.0}}
              ]
            }
        """.trimIndent()

        val list = SkipTimingsFetcher.parseAniSkipJson(sample)
        assertEquals(3, list.size)
        assertEquals("Recap", list[0].title)
        assertEquals("Intro", list[1].title)
        assertEquals(85.0, list[1].fromSec, 0.01)
        assertEquals("Outro", list[2].title)
        assertEquals(1410.0, list[2].toSec, 0.01)
    }

    @Test
    fun parseTheIntroDbJson_convertsMsAndSupportsOpenEndedCredits() {
        val sample = """
            {
              "intro": [{"start_ms": 191874, "end_ms": 275727}],
              "recap": [{"start_ms": 0, "end_ms": 0}],
              "credits": [{"start_ms": 2907475, "end_ms": null}]
            }
        """.trimIndent()

        val list = SkipTimingsFetcher.parseTheIntroDbJson(sample)
        assertEquals(2, list.size)
        assertEquals("Intro", list[0].title)
        assertEquals(191.874, list[0].fromSec, 0.01)
        assertEquals("Credits", list[1].title)
        assertEquals(-1.0, list[1].toSec, 0.01)

        val activeCredits = SkipTimingsFetcher.findActiveInterval(list, 2_950_000L, 3_100_000L)
        assertNotNull(activeCredits)
        assertEquals("Credits", activeCredits?.title)
    }

    @Test
    fun findActiveInterval_matchesCurrentPositionAndSkipsNsfw() = runBlocking {
        val intervals = listOf(SkipInterval("Intro", 30.0, 90.0))
        assertNull(SkipTimingsFetcher.findActiveInterval(intervals, 10_000L))
        val hit = SkipTimingsFetcher.findActiveInterval(intervals, 45_000L)
        assertNotNull(hit)
        assertEquals("Intro", hit?.title)
        assertNull(SkipTimingsFetcher.findActiveInterval(intervals, 90_000L))

        val nsfwBlocked = SkipTimingsFetcher.fetchSkipTimings(
            mediaItem = null,
            season = 1,
            episodeNumber = 1,
            providerTimings = intervals,
            isNsfwProvider = true,
            enabled = true
        )
        assertTrue(nsfwBlocked.isEmpty())
    }

    @Test
    fun videoEnhancer_buildsValidMatricesForAllPresets() {
        val off = GalxVideoEnhancer.buildColorMatrixValues(VideoEnhancePreset.OFF)
        assertEquals(20, off.size)
        assertEquals(1f, off[0], 0.001f)
        assertEquals(0f, off[4], 0.001f)

        val cinema = GalxVideoEnhancer.buildColorMatrixValues(VideoEnhancePreset.CINEMA)
        val night = GalxVideoEnhancer.buildColorMatrixValues(VideoEnhancePreset.NIGHT)
        val warm = GalxVideoEnhancer.buildColorMatrixValues(VideoEnhancePreset.WARM)
        assertEquals(20, cinema.size)
        assertFalse(cinema.contentEquals(off))
        assertTrue(night[4] > off[4])
        assertTrue(warm[0] > warm[12])
        assertEquals(VideoEnhancePreset.OFF, VideoEnhancePreset.fromName("unknown"))
        assertEquals(VideoEnhancePreset.VIVID, VideoEnhancePreset.fromName("vivid"))
    }
}
