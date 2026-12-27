package com.samir.galxplay.engine

import com.samir.galxplay.domain.model.SkipInterval

import com.dokar.quickjs.binding.asyncFunction
import com.dokar.quickjs.binding.define
import com.dokar.quickjs.binding.function
import com.dokar.quickjs.evaluate
import com.dokar.quickjs.quickJs
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.samir.galxplay.domain.model.Episode
import com.samir.galxplay.domain.model.HomeSection
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.domain.model.MangaPage
import com.samir.galxplay.domain.model.MediaType
import com.samir.galxplay.domain.model.StreamSource
import com.samir.galxplay.domain.model.SubtitleTrack
import com.samir.galxplay.domain.model.UrlNormalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeout

data class ProviderManifest(
    val id: String,
    val name: String,
    val version: String,
    val baseUrl: String,
    val isNsfw: Boolean = false,
    val posterStyle: String = "portrait",
    val contentType: String = "video"
)

data class MediaDetails(
    val item: MediaItem,
    val episodes: List<Episode> = emptyList()
)

data class ProviderHealthReport(
    val manifestOk: Boolean,
    val runtimeOk: Boolean,
    val providerName: String,
    val sectionCount: Int,
    val itemCount: Int,
    val elapsedMs: Long,
    val error: String? = null,
    val logs: List<String> = emptyList()
)

enum class DeepTestStepId(val label: String) {
    CATALOG("Catalog"),
    SEARCH("Search"),
    METADATA("Metadata"),
    STREAMS("Streams"),
    PLAYBACK("Playback")
}

enum class DeepTestStepStatus {
    PENDING,
    RUNNING,
    PASSED,
    FAILED,
    SKIPPED
}

data class DeepTestStepState(
    val id: DeepTestStepId,
    val status: DeepTestStepStatus = DeepTestStepStatus.PENDING,
    val detail: String = "",
    val elapsedMs: Long = 0L
)

data class DeepProviderTestReport(
    val providerId: String,
    val providerName: String,
    val passed: Boolean,
    val steps: List<DeepTestStepState>,
    val sectionCount: Int = 0,
    val itemCount: Int = 0,
    val catalogLabel: String? = null,
    val testedTitle: String? = null,
    val episodeLabel: String? = null,
    val streamCount: Int = 0,
    val playbackSummary: String? = null,
    val totalElapsedMs: Long = 0L,
    val error: String? = null
)

class QuickJsProviderRuntime(
    private val fetcher: GalxHttpFetcher = OkHttpGalxFetcher(),
    private val defaultTimeoutMs: Long = 95_000L,
    @Volatile private var kvStore: ProviderKvStore? = null
) {
    internal fun attachKvStore(store: ProviderKvStore) {
        if (kvStore == null) {
            kvStore = store
        }
    }
    private val gson = Gson()
    private val runtimeMutex = Mutex()
    private val validIdRegex = Regex("^[a-zA-Z0-9._-]{2,48}$")

    suspend fun readManifest(
        scriptSource: String,
        baseUrlOverride: String? = null,
        timeoutMs: Long = 5_000L
    ): ProviderManifest {
        val raw = runProviderAction(
            scriptSource = scriptSource,
            baseUrlOverride = baseUrlOverride,
            actionCode = """
                if (!__p.meta || typeof __p.meta !== "object") {
                  throw new Error("Provider must export meta { id, name, version, baseUrl }");
                }
                return __p.meta;
            """.trimIndent(),
            timeoutMs = timeoutMs
        )
        val obj = parseObject(raw.json, "meta")
        val id = obj.str("id").trim()
        val name = obj.str("name").trim()
        val version = obj.str("version").trim().ifBlank { "1.0.0" }
        val effectiveBase = (baseUrlOverride?.takeIf { it.isNotBlank() } ?: obj.str("baseUrl")).trim()

        require(validIdRegex.matches(id)) {
            "Invalid provider id '$id'. Use 2-48 letters, digits, '.', '_' or '-'."
        }
        require(name.isNotBlank()) { "Provider meta.name cannot be empty." }
        val safeBase = HostUrlGuard.validateSyntaxAndHost(effectiveBase)

        val isNsfw = obj.boolOr("nsfw", false) || obj.boolOr("isNsfw", false) || obj.boolOr("adult", false)
        val posterStyle = obj.str("posterStyle").trim().lowercase().ifBlank { "portrait" }
        val contentType = obj.str("contentType").trim().lowercase().ifBlank { "video" }

        return ProviderManifest(
            id = id,
            name = name,
            version = version,
            baseUrl = safeBase,
            isNsfw = isNsfw,
            posterStyle = posterStyle,
            contentType = contentType
        )
    }

    suspend fun getHome(
        scriptSource: String,
        page: Int = 1,
        baseUrlOverride: String? = null,
        timeoutMs: Long = defaultTimeoutMs
    ): List<HomeSection> {
        val raw = runProviderAction(
            scriptSource = scriptSource,
            baseUrlOverride = baseUrlOverride,
            actionCode = """
                if (typeof __p.getHome !== "function") {
                  throw new Error("Provider is missing getHome(page)");
                }
                const __res = await __p.getHome(${page.coerceAtLeast(1)});
                return {
                  meta: __p.meta || {},
                  data: __res
                };
            """.trimIndent(),
            timeoutMs = timeoutMs
        )
        val root = parseObject(raw.json, "getHome")
        val meta = root.obj("meta")
        val providerId = meta?.str("id")?.ifBlank { "custom" } ?: "custom"
        val baseUrl = (baseUrlOverride?.takeIf { it.isNotBlank() } ?: meta?.str("baseUrl").orEmpty()).trim()
        val data = root.get("data")

        val sections = mutableListOf<HomeSection>()
        if (data != null && data.isJsonObject) {
            val secArray = data.asJsonObject.arr("sections")
            if (secArray != null) {
                for (secEl in secArray) {
                    if (!secEl.isJsonObject) continue
                    val secObj = secEl.asJsonObject
                    val title = secObj.str("title").ifBlank { "Featured" }
                    val categoryId = secObj.str("categoryId").ifBlank { secObj.str("id") }
                    val items = parseMediaItems(secObj.arr("items"), baseUrl, providerId)
                    if (items.isNotEmpty()) {
                        sections.add(HomeSection(title = title, items = items, categoryId = categoryId))
                    }
                }
            } else {
                val items = parseMediaItems(data.asJsonObject.arr("items"), baseUrl, providerId)
                if (items.isNotEmpty()) {
                    sections.add(HomeSection(title = "Home", items = items))
                }
            }
        } else if (data != null && data.isJsonArray) {
            val items = parseMediaItems(data.asJsonArray, baseUrl, providerId)
            if (items.isNotEmpty()) {
                sections.add(HomeSection(title = "Home", items = items))
            }
        }
        return sections
    }

    suspend fun search(
        scriptSource: String,
        query: String,
        page: Int = 1,
        baseUrlOverride: String? = null,
        timeoutMs: Long = defaultTimeoutMs
    ): List<MediaItem> {
        val safeQueryLiteral = gson.toJson(query)
        val raw = runProviderAction(
            scriptSource = scriptSource,
            baseUrlOverride = baseUrlOverride,
            actionCode = """
                if (typeof __p.search !== "function") {
                  throw new Error("Provider is missing search(query, page)");
                }
                const __res = await __p.search($safeQueryLiteral, ${page.coerceAtLeast(1)});
                return {
                  meta: __p.meta || {},
                  data: __res
                };
            """.trimIndent(),
            timeoutMs = timeoutMs
        )
        val root = parseObject(raw.json, "search")
        val meta = root.obj("meta")
        val providerId = meta?.str("id")?.ifBlank { "custom" } ?: "custom"
        val baseUrl = (baseUrlOverride?.takeIf { it.isNotBlank() } ?: meta?.str("baseUrl").orEmpty()).trim()
        val data = root.get("data")
        val arr = when {
            data == null || data.isJsonNull -> null
            data.isJsonArray -> data.asJsonArray
            data.isJsonObject -> data.asJsonObject.arr("items")
            else -> null
        }
        return parseMediaItems(arr, baseUrl, providerId)
    }

    suspend fun getCategory(
        scriptSource: String,
        categoryId: String,
        page: Int = 1,
        baseUrlOverride: String? = null,
        timeoutMs: Long = defaultTimeoutMs
    ): List<MediaItem>? {
        val safeCatLiteral = gson.toJson(categoryId.trim())
        val raw = runProviderAction(
            scriptSource = scriptSource,
            baseUrlOverride = baseUrlOverride,
            actionCode = """
                if (typeof __p.getCategory !== "function") {
                  return { supported: false, meta: __p.meta || {}, data: null };
                }
                const __res = await __p.getCategory($safeCatLiteral, ${page.coerceAtLeast(1)});
                return {
                  supported: true,
                  meta: __p.meta || {},
                  data: __res
                };
            """.trimIndent(),
            timeoutMs = timeoutMs
        )
        val root = parseObject(raw.json, "getCategory")
        if (!root.boolOr("supported", true)) return null
        val meta = root.obj("meta")
        val providerId = meta?.str("id")?.ifBlank { "custom" } ?: "custom"
        val baseUrl = (baseUrlOverride?.takeIf { it.isNotBlank() } ?: meta?.str("baseUrl").orEmpty()).trim()
        val data = root.get("data")
        val arr = when {
            data == null || data.isJsonNull -> null
            data.isJsonArray -> data.asJsonArray
            data.isJsonObject -> data.asJsonObject.arr("items")
            else -> null
        }
        return parseMediaItems(arr, baseUrl, providerId)
    }

    suspend fun getDetails(
        scriptSource: String,
        mediaUrl: String,
        baseUrlOverride: String? = null,
        timeoutMs: Long = defaultTimeoutMs
    ): MediaDetails {
        val safeUrlLiteral = gson.toJson(mediaUrl)
        val raw = runProviderAction(
            scriptSource = scriptSource,
            baseUrlOverride = baseUrlOverride,
            actionCode = """
                if (typeof __p.getDetails !== "function") {
                  throw new Error("Provider is missing getDetails(url)");
                }
                const __res = await __p.getDetails($safeUrlLiteral);
                return {
                  meta: __p.meta || {},
                  data: __res
                };
            """.trimIndent(),
            timeoutMs = timeoutMs
        )
        val root = parseObject(raw.json, "getDetails")
        val meta = root.obj("meta")
        val providerId = meta?.str("id")?.ifBlank { "custom" } ?: "custom"
        val baseUrl = (baseUrlOverride?.takeIf { it.isNotBlank() } ?: meta?.str("baseUrl").orEmpty()).trim()
        val dataObj = root.obj("data") ?: throw IllegalStateException("getDetails returned empty data")
        val itemObj = dataObj.obj("item") ?: dataObj
        val item = parseSingleMediaItem(itemObj, baseUrl, providerId, fallbackUrl = mediaUrl)
            ?: throw IllegalStateException("getDetails returned an invalid item")
        val episodes = parseEpisodes(dataObj.arr("episodes"), baseUrl)
        return MediaDetails(item = item, episodes = episodes)
    }

    suspend fun getStreams(
        scriptSource: String,
        targetUrl: String,
        baseUrlOverride: String? = null,
        isDownload: Boolean = false,
        timeoutMs: Long = maxOf(defaultTimeoutMs, 30_000L)
    ): List<StreamSource> {
        val safeUrlLiteral = gson.toJson(targetUrl)
        val isDownloadLiteral = if (isDownload) "true" else "false"
        val raw = runProviderAction(
            scriptSource = scriptSource,
            baseUrlOverride = baseUrlOverride,
            actionCode = """
                if (typeof __p.getStreams !== "function") {
                  throw new Error("Provider is missing getStreams(url)");
                }
                const __res = await __p.getStreams($safeUrlLiteral, { isDownload: $isDownloadLiteral });
                return {
                  meta: __p.meta || {},
                  data: __res
                };
            """.trimIndent(),
            timeoutMs = timeoutMs
        )
        val root = parseObject(raw.json, "getStreams")
        val meta = root.obj("meta")
        val baseUrl = (baseUrlOverride?.takeIf { it.isNotBlank() } ?: meta?.str("baseUrl").orEmpty()).trim()
        val data = root.get("data")
        val arr = when {
            data == null || data.isJsonNull -> null
            data.isJsonArray -> data.asJsonArray
            data.isJsonObject -> data.asJsonObject.arr("streams")
            else -> null
        } ?: return emptyList()

        val result = mutableListOf<StreamSource>()
        for (el in arr) {
            if (!el.isJsonObject) continue
            val obj = el.asJsonObject
            val resolvedUrl = resolveSafeUrl(baseUrl, obj.str("url")) ?: continue
            val quality = obj.str("quality").ifBlank { "Auto" }
            val isHls = obj.boolOr("isHls", resolvedUrl.contains(".m3u8", ignoreCase = true))
            val headers = obj.strMap("headers")
            val audio = obj.strList("audioLanguages")
            val subtitles = parseSubtitles(obj.arr("subtitles"), baseUrl)
            val skipTimings = parseSkipTimings(obj.arr("skipTimings") ?: obj.arr("skip"))
            result.add(
                StreamSource(
                    url = resolvedUrl,
                    quality = quality,
                    isHls = isHls,
                    headers = headers,
                    audioLanguages = audio,
                    subtitles = subtitles,
                    skipTimings = skipTimings
                )
            )
        }
        return result
    }

    suspend fun getPages(
        scriptSource: String,
        chapterUrl: String,
        baseUrlOverride: String? = null,
        timeoutMs: Long = maxOf(defaultTimeoutMs, 30_000L)
    ): List<MangaPage> {
        val safeUrlLiteral = gson.toJson(chapterUrl)
        val raw = runProviderAction(
            scriptSource = scriptSource,
            baseUrlOverride = baseUrlOverride,
            actionCode = """
                if (typeof __p.getPages !== "function") {
                  throw new Error("Manga provider is missing getPages(chapterUrl)");
                }
                const __res = await __p.getPages($safeUrlLiteral);
                return {
                  meta: __p.meta || {},
                  data: __res
                };
            """.trimIndent(),
            timeoutMs = timeoutMs
        )
        val root = parseObject(raw.json, "getPages")
        val meta = root.obj("meta")
        val baseUrl = (baseUrlOverride?.takeIf { it.isNotBlank() } ?: meta?.str("baseUrl").orEmpty()).trim()
        val data = root.get("data")
        val arr = when {
            data == null || data.isJsonNull -> null
            data.isJsonArray -> data.asJsonArray
            data.isJsonObject -> data.asJsonObject.arr("pages")
            else -> null
        } ?: return emptyList()

        val result = mutableListOf<MangaPage>()
        for (el in arr) {
            when {
                el.isJsonPrimitive && el.asJsonPrimitive.isString -> {
                    val resolved = resolveSafeUrl(baseUrl, el.asString) ?: continue
                    result.add(MangaPage(index = result.size, imageUrl = resolved))
                }
                el.isJsonObject -> {
                    val obj = el.asJsonObject
                    val rawImg = obj.str("imageUrl").ifBlank { obj.str("url") }
                    val resolved = resolveSafeUrl(baseUrl, rawImg) ?: continue
                    val headers = obj.strMap("headers")
                    result.add(
                        MangaPage(
                            index = result.size,
                            imageUrl = resolved,
                            headers = headers
                        )
                    )
                }
            }
        }
        return result
    }

    suspend fun runHealthCheck(
        scriptSource: String,
        baseUrlOverride: String? = null,
        timeoutMs: Long = defaultTimeoutMs
    ): ProviderHealthReport {
        val start = System.currentTimeMillis()
        val manifest = try {
            readManifest(scriptSource, baseUrlOverride, timeoutMs = minOf(timeoutMs, 5_000L))
        } catch (e: Exception) {
            return ProviderHealthReport(
                manifestOk = false,
                runtimeOk = false,
                providerName = "Unknown",
                sectionCount = 0,
                itemCount = 0,
                elapsedMs = System.currentTimeMillis() - start,
                error = e.message ?: "Manifest validation failed"
            )
        }

        return try {
            val sections = getHome(scriptSource, page = 1, baseUrlOverride = baseUrlOverride, timeoutMs = timeoutMs)
            val totalItems = sections.sumOf { it.items.size }
            ProviderHealthReport(
                manifestOk = true,
                runtimeOk = true,
                providerName = manifest.name,
                sectionCount = sections.size,
                itemCount = totalItems,
                elapsedMs = System.currentTimeMillis() - start
            )
        } catch (e: Exception) {
            ProviderHealthReport(
                manifestOk = true,
                runtimeOk = false,
                providerName = manifest.name,
                sectionCount = 0,
                itemCount = 0,
                elapsedMs = System.currentTimeMillis() - start,
                error = e.message ?: "Runtime execution failed"
            )
        }
    }

    private data class ActionOutput(
        val json: String,
        val logs: List<String>
    )

    private suspend fun runProviderAction(
        scriptSource: String,
        baseUrlOverride: String?,
        actionCode: String,
        timeoutMs: Long
    ): ActionOutput = withContext(Dispatchers.IO) {
        runtimeMutex.withLock {
            val bridge = GalxHostBridge(fetcher = fetcher, gson = gson, kvStore = kvStore)
            var capturedJson: String? = null
            var capturedError: String? = null
            val overrideLiteral = gson.toJson(baseUrlOverride?.trim().orEmpty())

            val wrappedScript = """
                try {
                  const __galxOut = await (async () => {
                    const module = { exports: {} };
                    const exports = module.exports;
                    const BASE_URL_OVERRIDE = $overrideLiteral;
                    const kvStore = {
                      async get(k) {
                        const r = host.kvGetRaw(String(k || ""));
                        if (!r || r.charAt(0) !== "1") return undefined;
                        const payload = r.slice(2);
                        try { return JSON.parse(payload); } catch (_) { return payload; }
                      },
                      async set(k, v) {
                        if (v === undefined) return host.kvDelete(String(k || "")) === "1";
                        return host.kvSetRaw(String(k || ""), JSON.stringify(v)) === "1";
                      },
                      async delete(k) { return host.kvDelete(String(k || "")) === "1"; },
                      async keys() { try { return JSON.parse(host.kvKeysJson()); } catch (_) { return []; } },
                      async clear() { return host.kvClear() === "1"; }
                    };
                    $scriptSource
                    const __p = (typeof provider !== "undefined"
                      ? provider
                      : (typeof globalThis.provider !== "undefined" ? globalThis.provider : module.exports));
                    if (!__p || typeof __p !== "object") {
                      throw new Error("Provider script must define 'const provider = {...}' or 'module.exports = {...}'");
                    }
                    if (__p.meta && typeof __p.meta === "object" && __p.meta.id) {
                      host.setProviderId(String(__p.meta.id));
                    }
                    if (BASE_URL_OVERRIDE && __p.meta && typeof __p.meta === "object") {
                      __p.meta = Object.assign({}, __p.meta, { baseUrl: BASE_URL_OVERRIDE });
                    }
                    const __actionResult = await (async () => {
                      $actionCode
                    })();
                    return JSON.stringify(__actionResult === undefined ? null : __actionResult);
                  })();
                  __galxResolve(__galxOut);
                  __galxOut;
                } catch (__err) {
                  __galxError(String(__err && __err.message ? __err.message : __err));
                  null;
                }
            """.trimIndent()

            val evalResult = withTimeout(timeoutMs) {
                quickJs {
                    define("console") {
                        function("log") { args ->
                            bridge.log(args.joinToString(" ") { it?.toString() ?: "null" })
                        }
                        function("warn") { args ->
                            bridge.log("[WARN] " + args.joinToString(" ") { it?.toString() ?: "null" })
                        }
                        function("error") { args ->
                            bridge.log("[ERR] " + args.joinToString(" ") { it?.toString() ?: "null" })
                        }
                    }

                    define("host") {
                        asyncFunction("httpGet") { args ->
                            val url = args.getOrNull(0)?.toString().orEmpty()
                            val headersJson = args.getOrNull(1)?.toString()
                            bridge.httpGetJson(url, headersJson)
                        }
                        asyncFunction("httpPost") { args ->
                            val url = args.getOrNull(0)?.toString().orEmpty()
                            val body = args.getOrNull(1)?.toString().orEmpty()
                            val headersJson = args.getOrNull(2)?.toString()
                            bridge.httpPostJson(url, body, headersJson)
                        }
                        function("htmlSelect") { args ->
                            val html = args.getOrNull(0)?.toString().orEmpty()
                            val selector = args.getOrNull(1)?.toString().orEmpty()
                            val base = args.getOrNull(2)?.toString().orEmpty()
                            bridge.htmlSelectJson(html, selector, base)
                        }
                        function("base64Decode") { args ->
                            bridge.base64Decode(args.getOrNull(0)?.toString().orEmpty())
                        }
                        function("base64Encode") { args ->
                            bridge.base64Encode(args.getOrNull(0)?.toString().orEmpty())
                        }
                        function("resolveUrl") { args ->
                            val base = args.getOrNull(0)?.toString().orEmpty()
                            val raw = args.getOrNull(1)?.toString().orEmpty()
                            bridge.resolveUrl(base, raw)
                        }
                        function("unsealHdPlay") { args ->
                            val kJson = args.getOrNull(0)?.toString().orEmpty()
                            val sealKey = args.getOrNull(1)?.toString().orEmpty()
                            bridge.unsealHdPlayJson(kJson, sealKey)
                        }
                        function("log") { args ->
                            bridge.log(args.joinToString(" ") { it?.toString() ?: "null" })
                        }
                        function("setProviderId") { args ->
                            bridge.setActiveProviderId(args.getOrNull(0)?.toString().orEmpty())
                        }
                        function("kvGetRaw") { args ->
                            bridge.kvGetRaw(args.getOrNull(0)?.toString().orEmpty())
                        }
                        function("kvSetRaw") { args ->
                            val k = args.getOrNull(0)?.toString().orEmpty()
                            val v = args.getOrNull(1)?.toString().orEmpty()
                            bridge.kvSetRaw(k, v)
                        }
                        function("kvDelete") { args ->
                            bridge.kvDelete(args.getOrNull(0)?.toString().orEmpty())
                        }
                        function("kvKeysJson") { _ ->
                            bridge.kvKeysJson()
                        }
                        function("kvClear") { _ ->
                            bridge.kvClear()
                        }
                    }

                    function("__galxResolve") { args ->
                        capturedJson = args.getOrNull(0)?.toString()
                    }
                    function("__galxError") { args ->
                        capturedError = args.getOrNull(0)?.toString()
                    }

                    evaluate<Any?>(wrappedScript)
                }
            }

            val logs = bridge.drainLogs()
            val errMsg = capturedError?.takeIf { it.isNotBlank() }
            if (errMsg != null) {
                throw IllegalStateException(errMsg)
            }
            val finalJson = capturedJson ?: (evalResult as? String)
            if (finalJson.isNullOrBlank() || finalJson == "null") {
                val hint = logs.lastOrNull()?.let { " ($it)" }.orEmpty()
                throw IllegalStateException("Provider returned empty response$hint")
            }
            ActionOutput(json = finalJson, logs = logs)
        }
    }

    private fun parseMediaItems(
        arr: JsonArray?,
        baseUrl: String,
        providerId: String
    ): List<MediaItem> {
        if (arr == null) return emptyList()
        val items = mutableListOf<MediaItem>()
        for (el in arr) {
            if (!el.isJsonObject) continue
            parseSingleMediaItem(el.asJsonObject, baseUrl, providerId)?.let(items::add)
        }
        return items
    }

    private fun parseSingleMediaItem(
        obj: JsonObject,
        baseUrl: String,
        providerId: String,
        fallbackUrl: String = ""
    ): MediaItem? {
        val title = obj.str("title").trim()
        if (title.isBlank()) return null
        val rawUrl = obj.str("url").ifBlank { fallbackUrl }
        val resolvedUrl = resolveSafeUrl(baseUrl, rawUrl) ?: return null
        val poster = resolveSafeUrl(baseUrl, obj.str("posterUrl")) ?: ""
        val backdrop = resolveSafeUrl(baseUrl, obj.str("backdropUrl")) ?: ""
        val id = obj.str("id").ifBlank { resolvedUrl.hashCode().toString() }
        val type = when (obj.str("type").uppercase()) {
            "SERIES", "TV", "SHOW", "ANIME_SERIES" -> MediaType.SERIES
            else -> MediaType.MOVIE
        }
        return MediaItem(
            id = id,
            title = title,
            url = resolvedUrl,
            posterUrl = poster,
            backdropUrl = backdrop,
            type = type,
            year = obj.str("year"),
            quality = obj.str("quality").ifBlank { "HD" },
            languages = obj.strList("languages"),
            genres = obj.strList("genres"),
            rating = obj.str("rating"),
            synopsis = obj.str("synopsis"),
            providerId = providerId
        )
    }

    private fun parseEpisodes(arr: JsonArray?, baseUrl: String): List<Episode> {
        if (arr == null) return emptyList()
        val list = mutableListOf<Episode>()
        arr.forEachIndexed { idx, el ->
            if (!el.isJsonObject) return@forEachIndexed
            val obj = el.asJsonObject
            val resolvedUrl = resolveSafeUrl(baseUrl, obj.str("url")) ?: return@forEachIndexed
            val season = obj.intOr("season", obj.intOr("seasonNumber", 1)).coerceAtLeast(1)
            val number = obj.intOr("number", obj.intOr("episodeNumber", idx + 1)).coerceAtLeast(1)
            val title = obj.str("title").ifBlank { "Episode $number" }
            val thumb = resolveSafeUrl(baseUrl, obj.str("thumbnailUrl")) ?: ""
            val id = obj.str("id").ifBlank { "s${season}e${number}_${idx}" }
            list.add(
                Episode(
                    id = id,
                    season = season,
                    number = number,
                    title = title,
                    url = resolvedUrl,
                    thumbnailUrl = thumb
                )
            )
        }
        return list
    }

    private fun parseSubtitles(arr: JsonArray?, baseUrl: String): List<SubtitleTrack> {
        if (arr == null) return emptyList()
        val list = mutableListOf<SubtitleTrack>()
        arr.forEachIndexed { idx, el ->
            if (!el.isJsonObject) return@forEachIndexed
            val obj = el.asJsonObject
            val resolvedUrl = resolveSafeUrl(baseUrl, obj.str("url")) ?: return@forEachIndexed
            val language = obj.str("language").ifBlank { obj.str("lang") }
            val label = obj.str("label").ifBlank { language.ifBlank { "Subtitle ${idx + 1}" } }
            val mimeType = obj.str("mimeType").ifBlank { obj.str("mime") }
            list.add(
                SubtitleTrack(
                    url = resolvedUrl,
                    label = label,
                    language = language,
                    mimeType = mimeType
                )
            )
        }
        return list
    }

    private fun resolveSafeUrl(baseUrl: String, rawUrl: String): String? {
        if (rawUrl.isBlank()) return null
        val resolved = if (baseUrl.isNotBlank()) {
            UrlNormalizer.resolve(baseUrl, rawUrl)
        } else {
            UrlNormalizer.resolve(rawUrl, rawUrl)
        } ?: return null
        return try {
            HostUrlGuard.validateSyntaxAndHost(resolved)
        } catch (_: Exception) {
            null
        }
    }

    private fun parseObject(json: String, label: String): JsonObject {
        val el: JsonElement = try {
            JsonParser.parseString(json)
        } catch (e: Exception) {
            throw IllegalStateException("Invalid JSON returned by $label: ${e.message}")
        }
        if (!el.isJsonObject) {
            throw IllegalStateException("Expected JSON object from $label")
        }
        return el.asJsonObject
    }

    private fun JsonObject.str(key: String): String {
        val el = get(key) ?: return ""
        return if (el.isJsonNull || !el.isJsonPrimitive) "" else el.asString
    }

    private fun JsonObject.intOr(key: String, default: Int): Int {
        val el = get(key) ?: return default
        return try {
            if (el.isJsonNull || !el.isJsonPrimitive) default else el.asInt
        } catch (_: Exception) {
            default
        }
    }

    private fun JsonObject.boolOr(key: String, default: Boolean): Boolean {
        val el = get(key) ?: return default
        return try {
            if (el.isJsonNull || !el.isJsonPrimitive) default else el.asBoolean
        } catch (_: Exception) {
            default
        }
    }

    private fun JsonObject.obj(key: String): JsonObject? {
        val el = get(key) ?: return null
        return if (el.isJsonObject) el.asJsonObject else null
    }

    private fun JsonObject.arr(key: String): JsonArray? {
        val el = get(key) ?: return null
        return if (el.isJsonArray) el.asJsonArray else null
    }

    private fun JsonObject.strList(key: String): List<String> {
        val arr = arr(key) ?: return emptyList()
        return arr.mapNotNull { el ->
            if (!el.isJsonNull && el.isJsonPrimitive) el.asString.trim().takeIf { it.isNotEmpty() }
            else null
        }
    }

    private fun JsonObject.strMap(key: String): Map<String, String> {
        val obj = obj(key) ?: return emptyMap()
        val map = linkedMapOf<String, String>()
        for ((k, v) in obj.entrySet()) {
            if (!v.isJsonNull && v.isJsonPrimitive) {
                map[k] = v.asString
            }
        }
        return map
    }

    private fun parseSkipTimings(arr: com.google.gson.JsonArray?): List<SkipInterval> {
        if (arr == null || arr.size() == 0) return emptyList()
        val out = mutableListOf<SkipInterval>()
        for (el in arr) {
            if (!el.isJsonObject) continue
            val o = el.asJsonObject
            val from = runCatching {
                (o.get("fromSec") ?: o.get("from") ?: o.get("start"))?.takeIf { it.isJsonPrimitive }?.asDouble
            }.getOrNull() ?: continue
            val to = runCatching {
                (o.get("toSec") ?: o.get("to") ?: o.get("end"))?.takeIf { it.isJsonPrimitive }?.asDouble
            }.getOrNull() ?: continue
            if (from < 0.0 || to <= from + 1.0) continue
            val label = runCatching {
                (o.get("title") ?: o.get("label"))?.takeIf { it.isJsonPrimitive }?.asString?.trim()
            }.getOrNull().orEmpty().ifBlank { "Intro" }
            out.add(SkipInterval(title = label, fromSec = from, toSec = to))
        }
        return out.sortedBy { it.fromSec }
    }

}
