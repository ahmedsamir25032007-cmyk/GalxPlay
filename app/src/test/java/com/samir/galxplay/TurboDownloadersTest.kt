package com.samir.galxplay

import androidx.media3.common.StreamKey
import com.samir.galxplay.data.GalxMaintenanceManager
import com.samir.galxplay.domain.model.StreamSource
import com.samir.galxplay.download.GalxDownloadEngine
import com.samir.galxplay.download.HlsPlaylistHelper
import com.samir.galxplay.download.RollingSpeedMeter
import com.samir.galxplay.download.TurboProgressiveDownloader
import com.samir.galxplay.download.WorkStealingRangeScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TurboDownloadersTest {

    @Test
    fun parsesMasterPlaylistAndFiltersByStreamKeys() {
        val m3u8 = """
            #EXTM3U
            #EXT-X-MEDIA:TYPE=AUDIO,GROUP-ID="aud",NAME="Japanese",URI="audio/jp.m3u8"
            #EXT-X-STREAM-INF:BANDWIDTH=1200000,RESOLUTION=854x480
            480p/video.m3u8
            #EXT-X-STREAM-INF:BANDWIDTH=3500000,RESOLUTION=1920x1080
            1080p/video.m3u8
        """.trimIndent()

        val base = "https://cdn.example.com/hls/abc/playlist.m3u8"
        assertTrue(HlsPlaylistHelper.isHlsPlaylistText(m3u8))
        assertTrue(HlsPlaylistHelper.isMasterPlaylist(m3u8))

        val master = HlsPlaylistHelper.parseMaster(m3u8, base)
        assertEquals(
            listOf(
                "https://cdn.example.com/hls/abc/480p/video.m3u8",
                "https://cdn.example.com/hls/abc/1080p/video.m3u8"
            ),
            master.variantUris
        )
        assertEquals(listOf("https://cdn.example.com/hls/abc/audio/jp.m3u8"), master.audioUris)

        val selected = HlsPlaylistHelper.selectMasterMediaPlaylists(
            master,
            listOf(StreamKey(0, 0, 1), StreamKey(0, 1, 0))
        )
        assertEquals(
            listOf(
                "https://cdn.example.com/hls/abc/1080p/video.m3u8",
                "https://cdn.example.com/hls/abc/audio/jp.m3u8"
            ),
            selected
        )
    }

    @Test
    fun parsesMediaPlaylistSegmentsKeysMapsAndSkipsByteRange() {
        val mediaM3u8 = """
            #EXTM3U
            #EXT-X-KEY:METHOD=AES-128,URI="enc.key"
            #EXT-X-MAP:URI="init.mp4"
            #EXTINF:6.0,
            seg_001.ts
            #EXTINF:6.0,
            https://edge2.example.com/seg_002.ts
            #EXTINF:4.0,
            #EXT-X-BYTERANGE:1000@0
            range_seg.ts
        """.trimIndent()

        val parsed = HlsPlaylistHelper.parseMedia(mediaM3u8, "https://cdn.example.com/v/720p/index.m3u8")
        assertTrue(parsed.hasByteRangeSegments)
        assertEquals(
            listOf(
                "https://cdn.example.com/v/720p/enc.key",
                "https://cdn.example.com/v/720p/init.mp4",
                "https://cdn.example.com/v/720p/seg_001.ts",
                "https://edge2.example.com/seg_002.ts"
            ),
            parsed.prefetchUris
        )
    }

    @Test
    fun parsesContentRangeHeaderTotalBytes() {
        assertEquals(104857600L, TurboProgressiveDownloader.parseTotalBytesFromContentRange("bytes 0-0/104857600"))
        assertEquals(-1L, TurboProgressiveDownloader.parseTotalBytesFromContentRange("bytes 0-0/*"))
        assertEquals(-1L, TurboProgressiveDownloader.parseTotalBytesFromContentRange(null))
    }

    @Test
    fun workStealingSchedulerSplitsAndAvoidsOverlap() {
        val total = 16L * 1024L * 1024L
        val initial = WorkStealingRangeScheduler.initialSplit(total, partCount = 2)
        assertEquals(2, initial.size)
        assertEquals(0L, initial[0].first)
        assertEquals(total - 1L, initial[1].second)

        val scheduler = WorkStealingRangeScheduler(
            totalBytes = total,
            initialRanges = initial,
            minStealSplitBytes = 2L * 1024L * 1024L
        )
        val p1 = scheduler.acquireNext()
        val p2 = scheduler.acquireNext()
        assertNotNull(p1)
        assertNotNull(p2)

        // Complete p1 completely
        val (off1, len1) = scheduler.claimWriteRegion(p1!!, (8 * 1024 * 1024))
        assertEquals(0L, off1)
        assertEquals(8 * 1024 * 1024, len1)
        assertEquals(0L, scheduler.remainingFor(p1))
        scheduler.markFinished(p1)

        // Now fast worker steals half of slow p2
        val stolen = scheduler.acquireNext()
        assertNotNull(stolen)
        assertEquals(p2!!.end + 1L, stolen!!.start)
        assertEquals(total - 1L, stolen.end)
        assertEquals(8L * 1024L * 1024L, scheduler.remainingFor(p2) + scheduler.remainingFor(stolen))

        // Finish both parts cleanly
        scheduler.claimWriteRegion(p2, 4 * 1024 * 1024)
        scheduler.markFinished(p2)
        scheduler.claimWriteRegion(stolen, 4 * 1024 * 1024)
        scheduler.markFinished(stolen)

        assertEquals(0L, scheduler.totalRemainingBytes())
        assertTrue(scheduler.snapshotRemainingRanges().isEmpty())
        assertNull(scheduler.acquireNext())
    }

    @Test
    fun rollingSpeedMeterReportsInstantSpeedQuickly() {
        val meter = RollingSpeedMeter(windowMs = 2000L)
        assertEquals(0L, meter.record(0L, nowMs = 1000L))
        // After 500ms, 1.5 MB downloaded -> ~3 MB/s immediately
        val bps1 = meter.record(1_500_000L, nowMs = 1500L)
        assertEquals(3_000_000L, bps1)
        // After another 500ms, 3.0 MB total -> ~3 MB/s steady
        val bps2 = meter.record(3_000_000L, nowMs = 2000L)
        assertEquals(3_000_000L, bps2)
    }

    @Test
    fun batchQualityPickerSelectsRequestedOrClosestResolution() {
        val streams = listOf(
            StreamSource(url = "https://a/auto.m3u8", quality = "Auto (HLS)", isHls = true),
            StreamSource(url = "https://a/480.m3u8", quality = "480p (HLS)", isHls = true),
            StreamSource(url = "https://a/720.m3u8", quality = "720p (HLS)", isHls = true),
            StreamSource(url = "https://a/1080.m3u8", quality = "1080p (HLS)", isHls = true)
        )
        assertEquals("https://a/1080.m3u8", GalxDownloadEngine.pickBestStreamForQuality(streams, "Best")?.url)
        assertEquals("https://a/720.m3u8", GalxDownloadEngine.pickBestStreamForQuality(streams, "720p")?.url)
        assertEquals("https://a/480.m3u8", GalxDownloadEngine.pickBestStreamForQuality(streams, "480p")?.url)

        val only720 = listOf(
            StreamSource(url = "https://a/480.mp4", quality = "480p", isHls = false),
            StreamSource(url = "https://a/720.mp4", quality = "720p", isHls = false)
        )
        assertEquals("https://a/720.mp4", GalxDownloadEngine.pickBestStreamForQuality(only720, "1080p")?.url)
    }

    @Test
    fun autoUpdateCheckCooldownIsThirtyMinutes() {
        assertEquals(30L * 60L * 1000L, GalxMaintenanceManager.AUTO_UPDATE_CHECK_INTERVAL_MS)
        val now = 1_700_000_000_000L
        assertFalse(GalxMaintenanceManager.shouldRunAutoUpdateCheck(now - 29L * 60L * 1000L, now))
        assertTrue(GalxMaintenanceManager.shouldRunAutoUpdateCheck(now - 30L * 60L * 1000L, now))
    }

    @Test
    fun markFinishedPreservesUnfinishedRangeForResume() {
        val total = 16L * 1024L * 1024L
        val scheduler = WorkStealingRangeScheduler(
            totalBytes = total,
            initialRanges = WorkStealingRangeScheduler.initialSplit(total, partCount = 2)
        )
        val p1 = scheduler.acquireNext()!!
        val p2 = scheduler.acquireNext()!!

        // Finish p1 completely, partially write p2 then simulate worker failure/pause
        scheduler.claimWriteRegion(p1, 8 * 1024 * 1024)
        scheduler.markFinished(p1)

        scheduler.claimWriteRegion(p2, 6 * 1024 * 1024)
        scheduler.markFinished(p2)

        assertEquals(2L * 1024L * 1024L, scheduler.totalRemainingBytes())
        assertEquals(
            listOf((14L * 1024L * 1024L) to (total - 1L)),
            scheduler.snapshotRemainingRanges()
        )
    }

    @Test
    fun maxWorkersForUrlCapsPixeldrainToPreventRateLimitLoop() {
        assertEquals(4, TurboProgressiveDownloader.maxWorkersForUrl("https://pixeldrain.dev/api/file/abc?download"))
        assertEquals(10, TurboProgressiveDownloader.maxWorkersForUrl("https://cdn.r2.cloudflarestorage.com/video.mkv"))
    }
}
