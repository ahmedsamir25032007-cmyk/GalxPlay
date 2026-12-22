package com.samir.galxplay

import com.samir.galxplay.engine.GalxHttpFetcher
import com.samir.galxplay.engine.HttpResponseData
import com.samir.galxplay.engine.ProviderRepository
import com.samir.galxplay.engine.DeepTestStepStatus
import com.samir.galxplay.engine.StreamProbeResult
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

    @Test
    fun savesRepoAutoInstallsRespectsUninstallOnSyncAndReinstallsFromCatalog() = runBlocking {
        val dir = tempFolder.newFolder("repo_sync_test")
        var phase = 1

        fun versionedScript(id: String, name: String, version: String): String = """
            const provider = {
              meta: { id: "$id", name: "$name", version: "$version", baseUrl: "https://$id.example.com" },
              async getHome(page) { return { sections: [{ title: "Top", items: [{ id: "1", title: "$name $version", url: "/v/1", posterUrl: "/p/1.jpg", type: "MOVIE" }] }] }; },
              async search(q) { return { items: [] }; },
              async getDetails(u) { return { item: { id: "1", title: "$name", url: u, posterUrl: "/p/1.jpg", type: "MOVIE" }, episodes: [] }; },
              async getStreams(u) { return { streams: [] }; }
            };
        """.trimIndent()

        val fakeFetcher = object : GalxHttpFetcher {
            override suspend fun get(url: String, headers: Map<String, String>): HttpResponseData {
                return when {
                    url.endsWith("/repo.json") && phase == 1 -> HttpResponseData(
                        200,
                        url,
                        """{"name":"Galx Official","version":"1.0.0","providers":[{"id":"alpha","name":"Alpha","url":"providers/alpha.js"},{"id":"beta","name":"Beta","url":"providers/beta.js"}]}"""
                    )
                    url.endsWith("/repo.json") && phase == 2 -> HttpResponseData(
                        200,
                        url,
                        """{"name":"Galx Official","version":"1.1.0","providers":[{"id":"alpha","name":"Alpha","url":"providers/alpha.js"},{"id":"beta","name":"Beta","url":"providers/beta.js"},{"id":"gamma","name":"Gamma","url":"providers/gamma.js"}]}"""
                    )
                    url.endsWith("/providers/alpha.js") -> HttpResponseData(
                        200,
                        url,
                        versionedScript("alpha", "Alpha", if (phase == 1) "1.0.0" else "1.1.0")
                    )
                    url.endsWith("/providers/beta.js") -> HttpResponseData(
                        200,
                        url,
                        versionedScript("beta", "Beta", "1.0.0")
                    )
                    url.endsWith("/providers/gamma.js") -> HttpResponseData(
                        200,
                        url,
                        versionedScript("gamma", "Gamma", "1.0.0")
                    )
                    else -> HttpResponseData(404, url, "")
                }
            }
        }

        val repo = ProviderRepository(storageDir = dir, fetcher = fakeFetcher)
        val repoUrl = "https://cdn.example.com/galx/repo.json"

        // 1. First install -> auto-installs both alpha & beta and saves repo
        val installRes = repo.installFromUrl(repoUrl)
        assertEquals(2, installRes.installed.size)
        assertEquals(1, repo.listSavedRepos().size)
        assertEquals("Galx Official", repo.listSavedRepos()[0].name)

        // 2. User uninstalls beta
        assertTrue(repo.removeProvider("beta"))
        assertEquals(listOf("alpha"), repo.listProviders().map { it.id })

        // 3. Remote repo updates alpha -> 1.1.0 and adds gamma
        phase = 2
        val syncSummary = repo.syncSavedRepos()
        assertEquals(1, syncSummary.reposChecked)
        assertEquals(1, syncSummary.updatedCount)
        assertEquals(1, syncSummary.newlyInstalledCount)

        val afterSync = repo.listProviders().associateBy { it.id }
        assertEquals("1.1.0", afterSync["alpha"]?.version)
        assertTrue(afterSync.containsKey("gamma"))
        assertFalse("Uninstalled provider must stay uninstalled during auto-sync", afterSync.containsKey("beta"))

        // 4. User manually reinstalls beta from saved repo catalog
        val betaCatalog = repo.listSavedRepos()[0].providers.first { it.id == "beta" }
        val reinstalled = repo.installFromCatalog(repoUrl, betaCatalog)
        assertEquals("beta", reinstalled.id)
        assertTrue(repo.listProviders().any { it.id == "beta" })
    }

    @Test
    fun runsFiveStepDeepProviderTestAndSavesHealthStatus() = runBlocking {
        val dir = tempFolder.newFolder("deep_test_repo")
        val fullScript = """
            const provider = {
              meta: { id: "full-demo", name: "Full Demo", version: "1.0.0", baseUrl: "https://full.example.com" },
              async getHome(page) {
                return {
                  sections: [
                    { title: "Trending", items: [{ id: "m1", title: "Interstellar (2014)", url: "/movie/m1", posterUrl: "/img/m1.jpg", type: "MOVIE" }] }
                  ]
                };
              },
              async search(query, page) {
                return {
                  items: [{ id: "m1", title: "Interstellar (2014)", url: "/movie/m1", posterUrl: "/img/m1.jpg", type: "MOVIE" }]
                };
              },
              async getDetails(url) {
                return {
                  item: { id: "m1", title: "Interstellar (2014)", url: url, posterUrl: "/img/m1.jpg", type: "MOVIE" },
                  episodes: []
                };
              },
              async getStreams(url) {
                return {
                  streams: [{ url: "https://cdn.example.com/video/interstellar.mkv", quality: "1080p MKV", isHls: false }]
                };
              }
            };
        """.trimIndent()

        val probeFetcher = object : GalxHttpFetcher {
            override suspend fun get(url: String, headers: Map<String, String>): HttpResponseData {
                return HttpResponseData(200, url, "")
            }

            override suspend fun probeStream(
                url: String,
                headers: Map<String, String>,
                isHls: Boolean
            ): StreamProbeResult = StreamProbeResult(
                status = 206,
                contentType = "video/x-matroska",
                sampleText = "",
                isAlive = true
            )
        }

        val repo = ProviderRepository(storageDir = dir, fetcher = probeFetcher)
        repo.importFromScript(fullScript)

        var progressCallbacks = 0
        val report = repo.runDeepProviderTest("full-demo") {
            progressCallbacks++
        }

        assertTrue(progressCallbacks >= 5)
        assertTrue(report.passed)
        assertEquals(5, report.steps.size)
        assertTrue(report.steps.all { it.status == DeepTestStepStatus.PASSED })
        assertEquals(1, report.streamCount)
        assertEquals("Interstellar (2014)", report.testedTitle)

        val stored = repo.listProviders().first { it.id == "full-demo" }
        assertEquals(true, stored.lastTestPassed)
    }
}
