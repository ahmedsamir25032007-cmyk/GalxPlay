package com.samir.galxplay

import com.samir.galxplay.domain.model.Episode
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.domain.model.MediaType
import com.samir.galxplay.domain.model.StreamSource
import com.samir.galxplay.domain.model.SubtitleTrack
import com.samir.galxplay.download.DownloadMetadataStore
import com.samir.galxplay.download.DownloadRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class DownloadMetadataStoreTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun persistsMovieAndEpisodeDownloadRecordsAcrossInstances() {
        val file = File(tempFolder.newFolder("downloads"), "downloads.json")
        val media = MediaItem(
            id = "anthology",
            title = "Open Cinema Anthology",
            url = "https://example.com/anthology",
            posterUrl = "https://example.com/poster.jpg",
            type = MediaType.SERIES,
            quality = "1080P",
            providerId = "galx-demo"
        )
        val ep = Episode(
            id = "s1e2",
            season = 1,
            number = 2,
            title = "Sintel",
            url = "https://example.com/s1e2"
        )
        val stream = StreamSource(
            url = "https://cdn.example.com/s1e2/master.m3u8",
            quality = "1080P HLS",
            isHls = true,
            headers = mapOf("Referer" to "https://example.com"),
            audioLanguages = listOf("EN", "DE"),
            subtitles = listOf(SubtitleTrack(url = "https://cdn.example.com/en.vtt", label = "English", language = "en"))
        )
        val downloadId = DownloadMetadataStore.buildId(media.providerId, media.id, ep.id)
        val record = DownloadRecord(
            downloadId = downloadId,
            mediaItem = media,
            episode = ep,
            stream = stream,
            addedAtMs = 5000L
        )

        val storeA = DownloadMetadataStore(file)
        storeA.upsert(record)

        val storeB = DownloadMetadataStore(file)
        val loaded = storeB.getById(downloadId)
        assertNotNull(loaded)
        assertEquals("S1 · E2", loaded?.badgeLabel)
        assertEquals("https://example.com", loaded?.stream?.headers?.get("Referer"))
        assertEquals(1, loaded?.stream?.subtitles?.size)
        assertTrue(storeB.remove(downloadId))
        assertNull(storeB.getById(downloadId))
    }
}
