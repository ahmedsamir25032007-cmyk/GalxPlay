package com.samir.galxplay

import com.samir.galxplay.engine.DohMode
import com.samir.galxplay.engine.GalxDnsManager
import com.samir.galxplay.engine.HostUrlGuard
import com.samir.galxplay.engine.ProviderRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Milestone1NetworkTest {

    @Test
    fun maxRepoProvidersSupportsLargeCatalogs() {
        assertTrue(
            "MAX_REPO_PROVIDERS should support 150+ providers without silent truncation",
            ProviderRepository.MAX_REPO_PROVIDERS >= 150
        )
    }

    @Test
    fun dohModeParsingAndCyclingWorks() {
        assertEquals(DohMode.CLOUDFLARE, DohMode.fromId(null))
        assertEquals(DohMode.CLOUDFLARE, DohMode.fromId("unknown"))
        assertEquals(DohMode.GOOGLE, DohMode.fromId("google"))
        assertEquals(DohMode.ADGUARD, DohMode.fromId("ADGUARD"))
        assertEquals(DohMode.SYSTEM, DohMode.fromId("system"))

        assertEquals(DohMode.GOOGLE, DohMode.CLOUDFLARE.next())
        assertEquals(DohMode.ADGUARD, DohMode.GOOGLE.next())
        assertEquals(DohMode.SYSTEM, DohMode.ADGUARD.next())
        assertEquals(DohMode.CLOUDFLARE, DohMode.SYSTEM.next())
    }

    @Test
    fun dnsManagerDefaultsToSystemInUnitTestsAndResolvesLocalhost() {
        GalxDnsManager.applyMode(DohMode.SYSTEM)
        assertEquals(DohMode.SYSTEM, GalxDnsManager.getMode())
        val addrs = GalxDnsManager.lookup("127.0.0.1")
        assertTrue(addrs.isNotEmpty())
    }

    @Test(expected = SecurityException::class)
    fun hostUrlGuardStillBlocksPrivateIps() {
        HostUrlGuard.validateSyntaxAndHost("http://192.168.1.1/admin")
    }
}
