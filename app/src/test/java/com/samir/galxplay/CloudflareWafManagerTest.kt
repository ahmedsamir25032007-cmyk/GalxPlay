package com.samir.galxplay

import com.samir.galxplay.engine.CloudflareWafManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CloudflareWafManagerTest {

    @Test
    fun detectsCloudflareChallengeByHeaderAndHtml() {
        assertTrue(
            CloudflareWafManager.isChallenge(
                status = 403,
                headers = mapOf("cf-mitigated" to "challenge"),
                body = ""
            )
        )
        assertTrue(
            CloudflareWafManager.isChallenge(
                status = 403,
                headers = emptyMap(),
                body = "<html><head><title>Just a moment...</title></head></html>"
            )
        )
        assertFalse(
            CloudflareWafManager.isChallenge(
                status = 200,
                headers = emptyMap(),
                body = "<html><head><title>MissAV Search</title></head></html>"
            )
        )
    }

    @Test
    fun mergesCookiesAndExtractsNormalizedHost() {
        assertEquals("missav.live", CloudflareWafManager.extractHost("https://www.missav.live/en/search/JUR-552"))
        val merged = CloudflareWafManager.mergeCookieHeader("lang=en; cf_clearance=old", "cf_clearance=fresh123; theme=dark")
        assertTrue(merged.contains("lang=en"))
        assertTrue(merged.contains("cf_clearance=fresh123"))
        assertTrue(merged.contains("theme=dark"))
        assertFalse(merged.contains("cf_clearance=old"))
    }
}
