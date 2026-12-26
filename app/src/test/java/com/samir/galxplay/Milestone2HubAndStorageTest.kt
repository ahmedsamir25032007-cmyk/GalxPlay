package com.samir.galxplay

import com.samir.galxplay.data.GalxMaintenanceManager
import com.samir.galxplay.domain.model.ProviderInfo
import org.junit.Assert.assertEquals
import org.junit.Test

class Milestone2HubAndStorageTest {

    @Test
    fun providerInfoPreservesIconUrl() {
        val info = ProviderInfo(
            id = "test_src",
            name = "Test Source",
            version = "1.0.0",
            baseUrl = "https://example.com",
            iconUrl = "https://example.com/icon.png"
        )
        assertEquals("https://example.com/icon.png", info.iconUrl)
    }

    @Test
    fun storageFormatterHandlesSizesCleanly() {
        assertEquals("0 MB", GalxMaintenanceManager.formatBytesReadable(0L))
        assertEquals("71.0 MB", GalxMaintenanceManager.formatBytesReadable((71.0 * 1024 * 1024).toLong()))
        assertEquals("277.8 MB", GalxMaintenanceManager.formatBytesReadable((277.8 * 1024 * 1024).toLong()))
    }
}
