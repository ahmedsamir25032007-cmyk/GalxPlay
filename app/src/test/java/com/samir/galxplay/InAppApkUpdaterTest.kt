package com.samir.galxplay

import com.samir.galxplay.data.InAppApkUpdater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InAppApkUpdaterTest {

    @Test
    fun sanitizeApkFileNameRemovesUnsafeChars() {
        assertEquals("GalxPlay-v2.4.0.apk", InAppApkUpdater.sanitizeApkFileName("v2.4.0"))
        assertEquals("GalxPlay-v2.4.0_beta.apk", InAppApkUpdater.sanitizeApkFileName("  v2.4.0 / beta  "))
        assertEquals("GalxPlay-latest.apk", InAppApkUpdater.sanitizeApkFileName("   "))
    }

    @Test
    fun computeDownloadProgressHandlesKnownAndUnknownTotal() {
        assertEquals(-1f, InAppApkUpdater.computeDownloadProgress(500L, -1L), 0.0001f)
        assertEquals(-1f, InAppApkUpdater.computeDownloadProgress(500L, 0L), 0.0001f)
        assertEquals(0.5f, InAppApkUpdater.computeDownloadProgress(500L, 1000L), 0.0001f)
        assertEquals(1.0f, InAppApkUpdater.computeDownloadProgress(1500L, 1000L), 0.0001f)
    }

    @Test
    fun zipMagicHeaderDetectsValidApkAndRejectsHtml() {
        assertTrue(InAppApkUpdater.hasZipMagicHeader(byteArrayOf(0x50, 0x4B, 0x03, 0x04)))
        assertFalse(InAppApkUpdater.hasZipMagicHeader("<!DO".toByteArray()))
        assertFalse(InAppApkUpdater.hasZipMagicHeader(byteArrayOf(0x50)))
    }

    @Test
    fun formatTransferSizeFormatsMbAndKb() {
        assertEquals("0 MB", InAppApkUpdater.formatTransferSize(0L))
        assertEquals("512 KB", InAppApkUpdater.formatTransferSize(512L * 1024L))
        assertEquals("12.9 MB", InAppApkUpdater.formatTransferSize((12.9 * 1024.0 * 1024.0).toLong()))
    }
}
