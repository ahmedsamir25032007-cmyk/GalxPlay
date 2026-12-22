package com.samir.galxplay

import com.samir.galxplay.domain.model.MediaType
import com.samir.galxplay.engine.GalxHttpFetcher
import com.samir.galxplay.engine.HostUrlGuard
import com.samir.galxplay.engine.HttpResponseData
import com.samir.galxplay.engine.QuickJsProviderRuntime
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class QuickJsProviderRuntimeTest {

    private val sampleJsProvider = """
        const provider = {
          meta: {
            id: "demo-cinema",
            name: "Demo Cinema",
            version: "1.2.0",
            baseUrl: "https://demo.example.com"
          },
          async getHome(page) {
            const raw = await host.httpGet(this.meta.baseUrl + "/home?page=" + page);
            const res = JSON.parse(raw);
            const cards = JSON.parse(host.htmlSelect(res.body, ".card", this.meta.baseUrl));
            const items = cards.map((c, idx) => ({
              id: "id-" + idx,
              title: c.text,
              url: c.attrs["data-href"],
              posterUrl: c.attrs["data-poster"],
              type: c.attrs["data-type"] || "MOVIE",
              quality: "1080P",
              year: "2026"
            }));
            return {
              sections: [
                { title: "Trending", items: items }
              ]
            };
          },
          async search(query, page) {
            return [
              {
                id: "q1",
                title: "Found: " + query,
                url: "/watch/q1",
                posterUrl: "/img/q1.jpg",
                type: "MOVIE"
              }
            ];
          },
          async getStreams(url) {
            const decoded = host.base64Decode("aHR0cHM6Ly9jZG4uZXhhbXBsZS5jb20vdmlkZW8vbWFzdGVyLm0zdTg=");
            return [
              {
                url: decoded,
                quality: "1080P",
                isHls: true,
                headers: { Referer: this.meta.baseUrl },
                audioLanguages: ["HI", "EN"]
              },
              {
                url: "javascript:alert(1)",
                quality: "BAD"
              }
            ];
          }
        };
    """.trimIndent()

    private val fakeFetcher = object : GalxHttpFetcher {
        override suspend fun get(url: String, headers: Map<String, String>): HttpResponseData {
            val html = """
                <html><body>
                  <div class="card" data-href="/watch/space-odyssey" data-poster="/posters/space.jpg" data-type="MOVIE">Space Odyssey</div>
                  <div class="card" data-href="/series/dark-star" data-poster="/posters/dark.jpg" data-type="SERIES">Dark Star</div>
                </body></html>
            """.trimIndent()
            return HttpResponseData(status = 200, finalUrl = url, body = html)
        }
    }

    @Test
    fun readsManifestAndAppliesBaseUrlOverride() = runBlocking {
        val runtime = QuickJsProviderRuntime(fetcher = fakeFetcher)
        val manifest = runtime.readManifest(
            scriptSource = sampleJsProvider,
            baseUrlOverride = "https://mirror.example.com"
        )
        assertEquals("demo-cinema", manifest.id)
        assertEquals("Demo Cinema", manifest.name)
        assertEquals("1.2.0", manifest.version)
        assertEquals("https://mirror.example.com", manifest.baseUrl)
    }

    @Test
    fun runsAsyncGetHomeWithHttpAndJsoupSelect() = runBlocking {
        val runtime = QuickJsProviderRuntime(fetcher = fakeFetcher)
        val sections = runtime.getHome(sampleJsProvider, page = 1)
        assertEquals(1, sections.size)
        assertEquals("Trending", sections[0].title)
        assertEquals(2, sections[0].items.size)

        val first = sections[0].items[0]
        assertEquals("Space Odyssey", first.title)
        assertEquals("https://demo.example.com/watch/space-odyssey", first.url)
        assertEquals("https://demo.example.com/posters/space.jpg", first.posterUrl)
        assertEquals(MediaType.MOVIE, first.type)

        val second = sections[0].items[1]
        assertEquals("Dark Star", second.title)
        assertEquals(MediaType.SERIES, second.type)
    }

    @Test
    fun searchSafelyHandlesQuotesAndSpecialChars() = runBlocking {
        val runtime = QuickJsProviderRuntime(fetcher = fakeFetcher)
        val items = runtime.search(sampleJsProvider, query = "Spider-Man \"Home\" '2026'", page = 1)
        assertEquals(1, items.size)
        assertEquals("Found: Spider-Man \"Home\" '2026'", items[0].title)
        assertEquals("https://demo.example.com/watch/q1", items[0].url)
    }

    @Test
    fun decodesBase64StreamAndFiltersUnsafeUrls() = runBlocking {
        val runtime = QuickJsProviderRuntime(fetcher = fakeFetcher)
        val streams = runtime.getStreams(sampleJsProvider, targetUrl = "https://demo.example.com/watch/1")
        assertEquals(1, streams.size)
        assertEquals("https://cdn.example.com/video/master.m3u8", streams[0].url)
        assertTrue(streams[0].isHls)
        assertEquals("https://demo.example.com", streams[0].headers["Referer"])
        assertEquals(listOf("HI", "EN"), streams[0].audioLanguages)
    }

    @Test
    fun blocksPrivateNetworkAndUnsafeSchemes() {
        val blocked = listOf(
            "http://127.0.0.1:8080/admin",
            "http://192.168.0.1/router",
            "http://10.0.0.5/internal",
            "http://localhost/test",
            "file:///etc/passwd",
            "javascript:alert(1)"
        )
        for (url in blocked) {
            try {
                HostUrlGuard.validateSyntaxAndHost(url)
                fail("Expected SecurityException for $url")
            } catch (_: SecurityException) {
                // expected
            }
        }
    }

    @Test
    fun abortsSlowAsyncProviderOnTimeout() = runBlocking {
        val slowFetcher = object : GalxHttpFetcher {
            override suspend fun get(url: String, headers: Map<String, String>): HttpResponseData {
                delay(5_000L)
                return HttpResponseData(200, url, "")
            }
        }
        val runtime = QuickJsProviderRuntime(fetcher = slowFetcher, defaultTimeoutMs = 350L)
        try {
            runtime.getHome(sampleJsProvider, timeoutMs = 350L)
            fail("Expected TimeoutCancellationException")
        } catch (_: TimeoutCancellationException) {
            // expected
        }
    }

    @Test
    fun supportsHttpPostInQuickJsSandbox() = runBlocking {
        var capturedUrl = ""
        var capturedBody = ""
        var capturedContentType = ""
        val postFetcher = object : GalxHttpFetcher {
            override suspend fun get(url: String, headers: Map<String, String>): HttpResponseData {
                return HttpResponseData(200, url, "")
            }

            override suspend fun post(
                url: String,
                body: String,
                headers: Map<String, String>
            ): HttpResponseData {
                capturedUrl = url
                capturedBody = body
                capturedContentType = headers["Content-Type"].orEmpty()
                val json = "{\"items\":[{\"id\":\"p1\",\"title\":\"Posted Result\",\"url\":\"/m/1\",\"poster\":\"/p/1.jpg\"}]}"
                return HttpResponseData(200, url, json)
            }
        }
        val postScript = """
            const provider = {
              meta: { id: "post-demo", name: "Post Demo", version: "1.0.0", baseUrl: "https://api.example.com" },
              async getHome(page) { return { sections: [] }; },
              async search(query, page) {
                const raw = await host.httpPost(
                  this.meta.baseUrl + "/search",
                  JSON.stringify({ q: query, page: page }),
                  JSON.stringify({ "Content-Type": "application/json" })
                );
                const res = JSON.parse(raw);
                const data = JSON.parse(res.body);
                return {
                  items: data.items.map(x => ({
                    id: x.id,
                    title: x.title,
                    url: x.url,
                    posterUrl: x.poster,
                    type: "MOVIE"
                  }))
                };
              }
            };
        """.trimIndent()

        val runtime = QuickJsProviderRuntime(fetcher = postFetcher)
        val items = runtime.search(postScript, query = "dark", page = 1)

        assertEquals("https://api.example.com/search", capturedUrl)
        assertTrue(capturedBody.contains("dark"))
        assertEquals("application/json", capturedContentType)
        assertEquals(1, items.size)
        assertEquals("Posted Result", items[0].title)
    }

    @Test
    fun exposesResponseHeadersToQuickJsForGuestTokenSearch() = runBlocking {
        var capturedAuth = ""
        val tokenFetcher = object : GalxHttpFetcher {
            override suspend fun get(url: String, headers: Map<String, String>): HttpResponseData {
                return HttpResponseData(
                    status = 200,
                    finalUrl = url,
                    body = "{\"code\":0}",
                    headers = mapOf("x-user" to "{\"token\":\"guest-jwt-123\"}")
                )
            }

            override suspend fun post(
                url: String,
                body: String,
                headers: Map<String, String>
            ): HttpResponseData {
                capturedAuth = headers["Authorization"].orEmpty()
                return HttpResponseData(
                    status = 200,
                    finalUrl = url,
                    body = "{\"items\":[{\"id\":\"t1\",\"title\":\"Token Matched\",\"url\":\"/m/1\",\"poster\":\"/p/1.jpg\"}]}"
                )
            }
        }
        val tokenScript = """
            const provider = {
              meta: { id: "tok-demo", name: "Tok Demo", version: "1.0.0", baseUrl: "https://tok.example.com" },
              async getHome(page) { return { sections: [] }; },
              async search(query, page) {
                const boot = JSON.parse(await host.httpGet(this.meta.baseUrl + "/boot", "{}"));
                const userObj = JSON.parse((boot.headers && boot.headers["x-user"]) || "{}");
                const raw = await host.httpPost(
                  this.meta.baseUrl + "/search",
                  JSON.stringify({ keyword: query }),
                  JSON.stringify({ "Content-Type": "application/json", "Authorization": "Bearer " + userObj.token })
                );
                const data = JSON.parse(JSON.parse(raw).body);
                return {
                  items: data.items.map(x => ({
                    id: x.id, title: x.title, url: x.url, posterUrl: x.poster, type: "MOVIE"
                  }))
                };
              }
            };
        """.trimIndent()

        val runtime = QuickJsProviderRuntime(fetcher = tokenFetcher)
        val items = runtime.search(tokenScript, query = "dark", page = 1)

        assertEquals("Bearer guest-jwt-123", capturedAuth)
        assertEquals(1, items.size)
        assertEquals("Token Matched", items[0].title)
    }
}
