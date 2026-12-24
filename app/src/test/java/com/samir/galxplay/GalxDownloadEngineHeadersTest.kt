package com.samir.galxplay

import com.samir.galxplay.download.GalxDownloadEngine
import com.samir.galxplay.engine.OkHttpGalxFetcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class GalxDownloadEngineHeadersTest {

    @Test
    fun buildSanitizedHeadersPreservesRefererOriginAndForcesIdentityEncoding() {
        val raw = mapOf(
            "user-agent" to "CustomBrowser/1.0",
            "Referer" to "https://missav.example/",
            "Origin" to "https://missav.example",
            "Host" to "bad-host.example",
            "Accept-Encoding" to "gzip, deflate"
        )
        val (ua, extra) = GalxDownloadEngine.buildSanitizedHeaders(raw)
        assertEquals("CustomBrowser/1.0", ua)
        assertEquals("https://missav.example/", extra["Referer"])
        assertEquals("https://missav.example", extra["Origin"])
        assertEquals("identity", extra["Accept-Encoding"])
        assertFalse(extra.containsKey("Host"))
        assertFalse(extra.containsKey("user-agent"))
    }

    @Test
    fun buildSanitizedHeadersUsesDefaultUserAgentWhenMissing() {
        val (ua, extra) = GalxDownloadEngine.buildSanitizedHeaders(emptyMap())
        assertEquals(OkHttpGalxFetcher.DEFAULT_USER_AGENT, ua)
        assertEquals("identity", extra["Accept-Encoding"])
    }

    @Test
    fun formatFailureMessageExtractsClearReasonsFromCauseChain() {
        assertNull(GalxDownloadEngine.formatFailureMessage(null))
        val wrappedTimeout = IOException("outer", SocketTimeoutException("read timed out"))
        assertEquals("Connection timed out", GalxDownloadEngine.formatFailureMessage(wrappedTimeout))
        val wrappedDns = RuntimeException(UnknownHostException("cdn.example.com"))
        assertEquals("No internet / DNS error", GalxDownloadEngine.formatFailureMessage(wrappedDns))
    }
}
