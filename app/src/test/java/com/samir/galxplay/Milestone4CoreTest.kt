package com.samir.galxplay

import com.samir.galxplay.domain.model.StreamSource
import com.samir.galxplay.download.GalxDownloadEngine
import com.samir.galxplay.engine.GalxHttpFetcher
import com.samir.galxplay.engine.HttpResponseData
import com.samir.galxplay.engine.ProviderKvStore
import com.samir.galxplay.engine.ProviderRepository
import com.samir.galxplay.engine.QuickJsProviderRuntime
import com.samir.galxplay.engine.StreamProbeResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class Milestone4CoreTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun providerKvStore_isolatesProvidersAndPersists() {
        val dir = tempFolder.newFolder("kv_test")
        val store1 = ProviderKvStore(dir)
        assertTrue(store1.set("alpha", "token", "\"abc123\""))
        assertTrue(store1.set("beta", "token", "\"xyz999\""))
        assertEquals("\"abc123\"", store1.get("alpha", "token"))
        assertEquals("\"xyz999\"", store1.get("beta", "token"))

        // Reload fresh instance to verify disk persistence
        val store2 = ProviderKvStore(dir)
        assertEquals("\"abc123\"", store2.get("alpha", "token"))
        assertEquals(listOf("token"), store2.keys("alpha"))

        assertTrue(store2.delete("alpha", "token"))
        assertNull(store2.get("alpha", "token"))
        assertEquals("\"xyz999\"", store2.get("beta", "token"))
        assertTrue(store2.clear("beta"))
        assertTrue(store2.keys("beta").isEmpty())
    }

    @Test
    fun quickJsRuntime_exposesPersistentAsyncKvStoreToScripts() = runBlocking {
        val kvDir = tempFolder.newFolder("qjs_kv")
        val kvStore = ProviderKvStore(kvDir)
        val runtime = QuickJsProviderRuntime(kvStore = kvStore)

        val script = """
            const provider = {
              meta: { id: "kvdemo", name: "KV Demo", version: "1.0.0", baseUrl: "https://example.com" },
              async getHome(page) {
                const prev = await kvStore.get("visits");
                const next = (typeof prev === "number" ? prev : 0) + 1;
                await kvStore.set("visits", next);
                await kvStore.set("token", "tok_" + next);
                return {
                  sections: [{
                    title: "Visits " + next,
                    items: [{
                      id: "item_" + next,
                      title: String(await kvStore.get("token")),
                      url: "https://example.com/item/" + next,
                      posterUrl: ""
                    }]
                  }]
                };
              }
            };
        """.trimIndent()

        val first = runtime.getHome(script, page = 1)
        assertEquals("tok_1", first.first().items.first().title)

        val second = runtime.getHome(script, page = 1)
        assertEquals("tok_2", second.first().items.first().title)
    }

    @Test
    fun downloadEngine_detectsExpiredErrorsAndPicksMatchingRefreshStream() {
        assertTrue(GalxDownloadEngine.isExpiredDownloadFailure(null, "HTTP 403 (Blocked or link expired)"))
        assertTrue(GalxDownloadEngine.isExpiredDownloadFailure(null, "HTTP 410 (Stream expired)"))
        assertTrue(GalxDownloadEngine.isExpiredDownloadFailure(null, "Request failed with status 401"))
        assertFalse(GalxDownloadEngine.isExpiredDownloadFailure(null, "Server error (HTTP 500)"))
        assertFalse(GalxDownloadEngine.isExpiredDownloadFailure(null, "Connection timed out"))

        val prevDirect = StreamSource(url = "https://old.example.com/video.mkv", quality = "1080p · FSL", isHls = false)
        val candidates = listOf(
            StreamSource(url = "https://cdn.example.com/master.m3u8", quality = "1080p HLS", isHls = true),
            StreamSource(url = "https://new.example.com/720.mkv", quality = "720p · FSL", isHls = false),
            StreamSource(url = "https://new.example.com/1080.mkv", quality = "1080p · HubCloud", isHls = false)
        )
        val picked = GalxDownloadEngine.pickRefreshedDownloadStream(candidates, prevDirect)
        assertEquals("https://new.example.com/1080.mkv", picked?.url)
    }

    @Test
    fun providerRepository_marksDeprecatedProvidersAndRestoresOverrides() = runBlocking {
        val repoUrl = "https://example.com/repo.json"
        val scriptUrl = "https://example.com/demo.js"
        val deadUrl = "https://example.com/dead.js"
        val demoScript = """
            const provider = {
              meta: { id: "demo", name: "Demo", version: "1.0.0", baseUrl: "https://demo.example.com" },
              async getHome(page) { return { sections: [] }; }
            };
        """.trimIndent()
        var demoDisabled = false

        val fakeFetcher = object : GalxHttpFetcher {
            override suspend fun get(url: String, headers: Map<String, String>): HttpResponseData {
                return when (url) {
                    repoUrl -> HttpResponseData(
                        status = 200,
                        finalUrl = url,
                        body = """
                            {
                              "name": "Test Repo",
                              "version": "1.0.0",
                              "providers": [
                                {"id": "demo", "name": "Demo", "url": "$scriptUrl", "disabled": $demoDisabled},
                                {"id": "dead", "name": "Dead", "url": "$deadUrl", "disabled": true}
                              ]
                            }
                        """.trimIndent()
                    )
                    scriptUrl -> HttpResponseData(status = 200, finalUrl = url, body = demoScript)
                    else -> HttpResponseData(status = 404, finalUrl = url, body = "")
                }
            }

            override suspend fun post(url: String, body: String, headers: Map<String, String>) =
                HttpResponseData(status = 404, finalUrl = url, body = "")

            override suspend fun probeStream(
                url: String,
                headers: Map<String, String>,
                isHls: Boolean
            ) = StreamProbeResult(status = 404, contentType = "", sampleText = "", isAlive = false)
        }

        val repoDir = tempFolder.newFolder("repo_m4")
        val repository = ProviderRepository(storageDir = repoDir, fetcher = fakeFetcher)

        val restoredCount = repository.restoreBackupProviderConfig(
            repoUrls = listOf(repoUrl),
            domainOverrides = mapOf("demo" to "https://mirror.example.com"),
            preferredActiveId = "demo"
        )
        assertEquals(1, restoredCount)

        val installedAfterRestore = repository.listProviders()
        assertTrue(installedAfterRestore.any { it.id == "demo" && it.baseUrlOverride == "https://mirror.example.com" })
        assertFalse(installedAfterRestore.any { it.id == "dead" })
        assertFalse(installedAfterRestore.first { it.id == "demo" }.deprecatedByRepo)

        // Mark demo disabled in repo.json and sync -> deprecated flag turns on
        demoDisabled = true
        repository.syncSavedRepos()
        assertTrue(repository.listProviders().first { it.id == "demo" }.deprecatedByRepo)

        // Re-enable in repo.json and sync -> deprecated flag clears
        demoDisabled = false
        repository.syncSavedRepos()
        assertFalse(repository.listProviders().first { it.id == "demo" }.deprecatedByRepo)
    }
}
