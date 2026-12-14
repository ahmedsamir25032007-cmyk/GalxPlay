package com.samir.galxplay

import com.samir.galxplay.data.WatchHistoryStore
import com.samir.galxplay.domain.model.Episode
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.domain.model.MediaType
import com.samir.galxplay.engine.GalxHttpFetcher
import com.samir.galxplay.engine.HttpResponseData
import com.samir.galxplay.engine.QuickJsProviderRuntime
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class WatchHistoryStoreTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val seriesItem = MediaItem(
        id = "anthology",
        title = "Open Cinema Anthology",
        url = "https://example.com/series/anthology",
        posterUrl = "https://example.com/poster.jpg",
        type = MediaType.SERIES,
        quality = "1080P",
        providerId = "galx-demo"
    )

    @Test
    fun persistsPerEpisodeResumeAndContinueWatching() {
        val file = File(tempFolder.newFolder("history"), "watch_history.json")
        val ep1 = Episode(id = "s1e1", season = 1, number = 1, title = "Pilot", url = "https://example.com/s1e1")
        val ep2 = Episode(id = "s2e1", season = 2, number = 1, title = "Return", url = "https://example.com/s2e1")

        val storeA = WatchHistoryStore(file)
        storeA.saveProgress(seriesItem, ep1, positionMs = 120_000L, durationMs = 600_000L, nowMs = 1000L)
        storeA.saveProgress(seriesItem, ep2, positionMs = 45_000L, durationMs = 600_000L, nowMs = 2000L)

        val storeB = WatchHistoryStore(file)
        assertEquals(120_000L, storeB.getResumePositionMs("galx-demo", "anthology", "s1e1"))
        assertEquals(45_000L, storeB.getResumePositionMs("galx-demo", "anthology", "s2e1"))

        val cw = storeB.listContinueWatching()
        assertEquals(1, cw.size)
        assertEquals("s2e1", cw[0].episodeId)
        assertEquals("S2 · E1", cw[0].badgeLabel)
    }

    @Test
    fun hidesCompletedTitlesFromContinueWatchingAndResetsResume() {
        val file = File(tempFolder.newFolder("history2"), "watch_history.json")
        val store = WatchHistoryStore(file)
        store.saveProgress(seriesItem, null, positionMs = 580_000L, durationMs = 600_000L, nowMs = 1000L)

        assertEquals(0L, store.getResumePositionMs("galx-demo", "anthology", null))
        assertTrue(store.listContinueWatching().isEmpty())
    }

    @Test
    fun parsesExternalSubtitlesAndFiltersUnsafeUrls() = runBlocking {
        val script = """
            const provider = {
              meta: { id: "sub-test", name: "Sub Test", version: "1.0.0", baseUrl: "https://cdn.example.com" },
              async getStreams(url) {
                return [
                  {
                    url: "https://cdn.example.com/video/master.m3u8",
                    quality: "1080P",
                    isHls: true,
                    subtitles: [
                      { url: "/subs/en.vtt", label: "English", language: "en" },
                      { url: "https://cdn.example.com/subs/bn.srt", label: "Bengali", language: "bn" },
                      { url: "file:///etc/passwd", label: "Unsafe", language: "xx" }
                    ]
                  }
                ];
              }
            };
        """.trimIndent()
        val dummyFetcher = object : GalxHttpFetcher {
            override suspend fun get(url: String, headers: Map<String, String>) =
                HttpResponseData(200, url, "")
        }
        val runtime = QuickJsProviderRuntime(fetcher = dummyFetcher)
        val streams = runtime.getStreams(script, "https://cdn.example.com/watch/1")
        assertEquals(1, streams.size)
        assertEquals(2, streams[0].subtitles.size)
        assertEquals("https://cdn.example.com/subs/en.vtt", streams[0].subtitles[0].url)
        assertEquals("English", streams[0].subtitles[0].label)
        assertEquals("Bengali", streams[0].subtitles[1].label)
    }
}
