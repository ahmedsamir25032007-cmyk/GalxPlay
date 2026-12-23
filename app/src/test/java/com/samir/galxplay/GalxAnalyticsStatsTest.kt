package com.samir.galxplay

import com.google.gson.JsonParser
import com.samir.galxplay.data.GalxAnalyticsManager
import com.samir.galxplay.data.GalxMaintenanceManager
import com.samir.galxplay.data.RemoteAnnouncement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GalxAnalyticsStatsTest {

    @Test
    fun heartbeatPayloadMatchesFirebaseSecurityRulesSchema() {
        val json = GalxAnalyticsManager.buildHeartbeatPayloadJson(
            versionName = "2.2.0",
            versionCode = 12,
            todayUtc = "2026-12-23",
            firstSeenUtc = "2026-12-20"
        )
        val obj = JsonParser.parseString(json).asJsonObject
        assertEquals(setOf("v", "vc", "d", "ts", "fs"), obj.keySet())
        assertEquals("2.2.0", obj.get("v").asString)
        assertEquals(12, obj.get("vc").asInt)
        assertEquals("2026-12-23", obj.get("d").asString)
        assertEquals("2026-12-20", obj.get("fs").asString)
        assertEquals("timestamp", obj.getAsJsonObject("ts").get(".sv").asString)
    }

    @Test
    fun parsesGitHubReleaseDownloadsAccurately() {
        val sample = """
            [
              {
                "tag_name": "v2.2.0",
                "name": "GalxPlay v2.2.0",
                "published_at": "2026-12-23T10:00:00Z",
                "assets": [
                  {"name": "GalxPlay-v2.2.0-arm64.apk", "download_count": 15}
                ]
              },
              {
                "tag_name": "v2.1.2",
                "name": "GalxPlay v2.1.2",
                "published_at": "2026-12-22T10:00:00Z",
                "assets": [
                  {"name": "GalxPlay-v2.1.2-arm64.apk", "download_count": 7}
                ]
              }
            ]
        """.trimIndent()

        val stats = GalxAnalyticsManager.parseGitHubReleasesJson(sample, nowMs = 1_000L)
        assertEquals(22, stats.totalDownloads)
        assertEquals(2, stats.releases.size)
        assertEquals("v2.2.0", stats.releases[0].tagName)
        assertEquals(15, stats.releases[0].downloads)
        assertEquals("2026-12-23", stats.releases[0].publishedAt)
    }

    @Test
    fun parsesFirebaseDevicesStatsAndEmptyDbCleanly() {
        val empty = GalxAnalyticsManager.parseFirebaseDevicesJson("null", nowMs = 10_000_000L)
        assertEquals(0, empty.totalUniqueDevices)
        assertEquals(0, empty.onlineLast15Min)

        val nowMs = 1_766_500_000_000L
        val sampleDb = """
            {
              "dev-1-aaaaaaaaaaaa": {"v": "2.2.0", "vc": 12, "d": "2026-12-23", "fs": "2026-12-23", "ts": ${nowMs - 60_000L}},
              "dev-2-bbbbbbbbbbbb": {"v": "2.2.0", "vc": 12, "d": "2026-12-23", "fs": "2026-12-20", "ts": ${nowMs - 3_600_000L}},
              "dev-3-cccccccccccc": {"v": "2.1.2", "vc": 11, "d": "2026-12-19", "fs": "2026-12-10", "ts": ${nowMs - 4 * 86_400_000L}},
              "dev-4-dddddddddddd": {"v": "2.1.0", "vc": 9,  "d": "2026-12-01", "fs": "2026-12-01", "ts": ${nowMs - 22 * 86_400_000L}}
            }
        """.trimIndent()

        val stats = GalxAnalyticsManager.parseFirebaseDevicesJson(
            json = sampleDb,
            nowMs = nowMs,
            todayUtc = "2026-12-23",
            sevenDaysAgoUtc = "2026-12-17"
        )
        assertEquals(4, stats.totalUniqueDevices)
        assertEquals(1, stats.onlineLast15Min)
        assertEquals(2, stats.activeToday)
        assertEquals(3, stats.activeLast7Days)
        assertEquals(1, stats.newToday)
        assertTrue(stats.versionBreakdown.isNotEmpty())
        assertEquals("2.2.0", stats.versionBreakdown[0].version)
        assertEquals(2, stats.versionBreakdown[0].count)
    }

    @Test
    fun resumeHeartbeatThrottleRespectsTenMinuteWindow() {
        val base = 1_766_500_000_000L
        assertTrue(GalxAnalyticsManager.shouldSendResumeHeartbeat(0L, base))
        assertFalse(GalxAnalyticsManager.shouldSendResumeHeartbeat(base, base + 5 * 60_000L))
        assertFalse(GalxAnalyticsManager.shouldSendResumeHeartbeat(base, base + 9 * 60_000L + 59_000L))
        assertTrue(GalxAnalyticsManager.shouldSendResumeHeartbeat(base, base + 10 * 60_000L))
        assertTrue(GalxAnalyticsManager.shouldSendResumeHeartbeat(base, base + 20 * 60_000L))
        assertTrue(GalxAnalyticsManager.shouldSendResumeHeartbeat(base + 5_000L, base))
    }

    @Test
    fun parseAndBuildRemoteAnnouncementWorks() {
        val sample = RemoteAnnouncement(
            id = "notice_101",
            enabled = true,
            title = "New Providers",
            message = "Open Providers Hub and tap Sync.",
            ctaLabel = "Open Providers Hub",
            ctaAction = "providers",
            tone = "alert",
            updatedAtMs = 1_766_500_000_000L
        )
        val json = GalxAnalyticsManager.buildAnnouncementPayloadJson(sample)
        val parsed = GalxAnalyticsManager.parseAnnouncementJson(json)
        assertNotNull(parsed)
        assertEquals("notice_101", parsed?.id)
        assertEquals("providers", parsed?.ctaAction)
        assertEquals("alert", parsed?.tone)

        val disabled = GalxAnalyticsManager.buildAnnouncementPayloadJson(sample.copy(enabled = false))
        assertNull(GalxAnalyticsManager.parseAnnouncementJson(disabled))
        assertNotNull(GalxAnalyticsManager.parseAnnouncementJson(disabled, includeDisabled = true))
    }

    @Test
    fun autoUpdateThrottleAndAnalyticsSanitizerWork() {
        val base = 1_766_500_000_000L
        assertTrue(GalxMaintenanceManager.shouldRunAutoUpdateCheck(0L, base))
        assertFalse(GalxMaintenanceManager.shouldRunAutoUpdateCheck(base, base + 2 * 3_600_000L))
        assertTrue(GalxMaintenanceManager.shouldRunAutoUpdateCheck(base, base + 6 * 3_600_000L))
        assertEquals("moviebox_v2", GalxAnalyticsManager.sanitizeAnalyticsTag("  MovieBox v2!! "))
    }
}
