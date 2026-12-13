package com.samir.galxplay

import com.samir.galxplay.domain.model.UrlNormalizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GalxModelsTest {

    @Test
    fun resolvesRelativePathAgainstBaseUrl() {
        val result = UrlNormalizer.resolve("https://hdplay4u.tv", "/series/tt12004706")
        assertEquals("https://hdplay4u.tv/series/tt12004706", result)
    }

    @Test
    fun rejectsUnsafeSchemes() {
        assertNull(UrlNormalizer.resolve("https://hdplay4u.tv", "javascript:alert(1)"))
        assertNull(UrlNormalizer.resolve("https://hdplay4u.tv", "file:///etc/passwd"))
    }
}
