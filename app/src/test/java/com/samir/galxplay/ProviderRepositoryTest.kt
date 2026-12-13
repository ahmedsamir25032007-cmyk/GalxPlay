package com.samir.galxplay

import com.samir.galxplay.engine.GalxHttpFetcher
import com.samir.galxplay.engine.HttpResponseData
import com.samir.galxplay.engine.ProviderRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ProviderRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun makeScript(id: String, name: String, baseUrl: String): String = """
        const provider = {
          meta: {
            id: "$id",
            name: "$name",
            version: "1.0.0",
            baseUrl: "$baseUrl"
          },
          async getHome(page) {
            return {
              sections: [
                {
                  title: "Latest",
                  items: [
                    {
                      id: "m1",
                      title: "Sample from " + this.meta.baseUrl,
                      url: "/watch/m1",
                      posterUrl: "/img/m1.jpg",
                      type: "MOVIE"
                    }
                  ]
                }
              ]
            };
          }
        };
    """.trimIndent()

    @Test
    fun importsValidJsScriptAndPersistsAcrossInstances() = runBlocking {
        val dir = tempFolder.newFolder("repo1")
        val script = makeScript("alpha", "Alpha Hub", "https://alpha.example.com")

        val repoA = ProviderRepository(storageDir = dir)
        val installed = repoA.importFromScript(script)
        assertEquals("alpha", installed.id)
        assertEquals("Alpha Hub", installed.name)
        assertEquals("alpha", repoA.getActiveProviderId())

        val repoB = ProviderRepository(storageDir = dir)
        val loaded = repoB.listProviders()
        assertEquals(1, loaded.size)
        assertEquals("alpha", loaded[0].id)
        assertEquals("alpha", repoB.getActiveProviderId())
        assertTrue(repoB.readScript("alpha").orEmpty().contains("Alpha Hub"))
    }

    @Test
    fun rejectsEmptyOrOversizedScript() = runBlocking {
        val dir = tempFolder.newFolder("repo2")
        val repo = ProviderRepository(storageDir = dir)

        try {
            repo.importFromScript("   ")
            fail("Expected IllegalArgumentException for blank script")
        } catch (_: IllegalArgumentException) {
            // expected
        }

        val huge = "a".repeat(ProviderRepository.MAX_SCRIPT_BYTES + 16)
        try {
            repo.importFromScript(huge)
            fail("Expected IllegalArgumentException for oversized script")
        } catch (_: IllegalArgumentException) {
            // expected
        }
    }

    @Test
    fun installsMultipleProvidersFromRepoManifestAndNormalizesGithubBlob() = runBlocking {
        val dir = tempFolder.newFolder("repo3")
        val p1 = makeScript("cinema-one", "Cinema One", "https://one.example.com")
        val p2 = makeScript("cinema-two", "Cinema Two", "https://two.example.com")

        val manifestJson = """
            {
              "providers": [
                { "name": "Cinema One", "url": "scripts/one.js" },
                { "name": "Cinema Two", "url": "https://github.com/samir/galx-plugins/blob/main/two.js" }
              ]
            }
        """.trimIndent()

        val fakeFetcher = object : GalxHttpFetcher {
            override suspend fun get(url: String, headers: Map<String, String>): HttpResponseData {
                return when (url) {
                    "https://raw.githubusercontent.com/samir/galx-plugins/main/providers.json" ->
                        HttpResponseData(200, url, manifestJson)
                    "https://raw.githubusercontent.com/samir/galx-plugins/main/scripts/one.js" ->
                        HttpResponseData(200, url, p1)
                    "https://raw.githubusercontent.com/samir/galx-plugins/main/two.js" ->
                        HttpResponseData(200, url, p2)
                    else -> HttpResponseData(404, url, "Not Found")
                }
            }
        }

        val repo = ProviderRepository(storageDir = dir, fetcher = fakeFetcher)
        val res = repo.installFromUrl("https://github.com/samir/galx-plugins/blob/main/providers.json")

        assertEquals(2, res.installed.size)
        assertTrue(res.failed.isEmpty())
        assertEquals(setOf("cinema-one", "cinema-two"), repo.listProviders().map { it.id }.toSet())
    }

    @Test
    fun updatesAndClearsBaseUrlOverrideAndBlocksPrivateHosts() = runBlocking {
        val dir = tempFolder.newFolder("repo4")
        val repo = ProviderRepository(storageDir = dir)
        repo.importFromScript(makeScript("mirror-test", "Mirror Test", "https://old.example.com"))

        val updated = repo.updateBaseUrlOverride("mirror-test", "https://new.example.com")
        assertEquals("https://new.example.com", updated.effectiveBaseUrl)

        val sections = repo.loadHome("mirror-test")
        assertEquals("Sample from https://new.example.com", sections[0].items[0].title)

        val reset = repo.updateBaseUrlOverride("mirror-test", "")
        assertEquals("https://old.example.com", reset.effectiveBaseUrl)
        assertNull(reset.baseUrlOverride)

        try {
            repo.updateBaseUrlOverride("mirror-test", "http://192.168.1.1")
            fail("Expected SecurityException for private IP override")
        } catch (_: SecurityException) {
            // expected
        }
    }

    @Test
    fun removesActiveProviderAndReassignsNextProvider() = runBlocking {
        val dir = tempFolder.newFolder("repo5")
        val repo = ProviderRepository(storageDir = dir)
        repo.importFromScript(makeScript("first", "First", "https://first.example.com"))
        repo.importFromScript(makeScript("second", "Second", "https://second.example.com"))
        assertEquals("first", repo.getActiveProviderId())

        assertTrue(repo.removeProvider("first"))
        assertFalse(repo.removeProvider("non-existent"))
        assertNull(repo.readScript("first"))
        assertEquals("second", repo.getActiveProviderId())
        assertEquals(1, repo.listProviders().size)
    }
}
