package com.samir.galxplay.engine

import com.google.gson.JsonParser
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.domain.model.MediaType
import com.samir.galxplay.domain.model.SkipInterval
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

object SkipTimingsFetcher {
    private const val UA = "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
    private val ANIME_PROVIDER_HINTS = setOf("anikoto", "anidream", "animesalt", "rareanimes")

    private val IMDB_REGEX = Regex("""^tt\d+$""")
    private val TRAILING_YEAR_REGEX = Regex("""\s*\((?:19|20)\d{2}\)\s*$""")
    private val TRAILING_SEASON_REGEX = Regex("""\s*(?:Season|S)\s*\d+.*$""", RegexOption.IGNORE_CASE)
    private val MULTI_SPACE_REGEX = Regex("""\s+""")
    private val NON_ALNUM_REGEX = Regex("""[^a-z0-9]+""")

    private val malIdCache = ConcurrentHashMap<String, String>()
    private val imdbIdCache = ConcurrentHashMap<String, String>()
    private val skipCache = ConcurrentHashMap<String, List<SkipInterval>>()

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .dns(GalxDnsManager.dns)
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(4, TimeUnit.SECONDS)
            .callTimeout(5, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    suspend fun fetchSkipTimings(
        mediaItem: MediaItem?,
        season: Int?,
        episodeNumber: Int?,
        providerTimings: List<SkipInterval>,
        isNsfwProvider: Boolean,
        enabled: Boolean
    ): List<SkipInterval> = withContext(Dispatchers.IO) {
        if (!enabled || isNsfwProvider) return@withContext emptyList()
        if (mediaItem?.providerId == "local_storage") return@withContext emptyList()

        val cleanedProvider = normalizeIntervals(providerTimings)
        if (cleanedProvider.isNotEmpty()) return@withContext cleanedProvider
        if (mediaItem == null) return@withContext emptyList()

        val epNum = episodeNumber ?: if (mediaItem.type == MediaType.SERIES) 1 else null
        val sNum = season ?: 1
        val cleanTitle = cleanLookupTitle(mediaItem.title)
        val initialImdb = mediaItem.imdbId.trim().takeIf { IMDB_REGEX.matches(it) }
        val cacheKey = "${mediaItem.providerId}|${initialImdb.orEmpty()}|${cleanTitle.lowercase(Locale.US)}|${mediaItem.year}|s$sNum|e${epNum ?: 0}"

        skipCache[cacheKey]?.let { return@withContext it }

        val looksLikeAnime = isLikelyAnime(mediaItem)
        var resolved = emptyList<SkipInterval>()

        // 1. Anime providers / Animation genre -> AniSkip with strict Kitsu title match
        if (looksLikeAnime && epNum != null && epNum >= 1 && cleanTitle.length >= 2) {
            val malId = resolveMalIdFromTitle(cleanTitle, sNum)
            if (!malId.isNullOrBlank()) {
                resolved = fetchAniSkip(malId, epNum)
            }
        }

        // 2. Live-action TV series & movies (or anime fallback) -> Cinemeta IMDb lookup + TheIntroDB
        if (resolved.isEmpty() && epNum != null && sNum >= 1 && epNum >= 1) {
            val resolvedImdb = initialImdb
                ?: if (cleanTitle.length >= 2) {
                    resolveImdbIdFromCinemeta(
                        cleanTitle = cleanTitle,
                        year = mediaItem.year,
                        isSeries = mediaItem.type == MediaType.SERIES || episodeNumber != null
                    )
                } else {
                    null
                }
            if (!resolvedImdb.isNullOrBlank()) {
                resolved = fetchTheIntroDb(resolvedImdb, sNum, epNum)
            }
        }

        val finalResult = normalizeIntervals(resolved)
        skipCache[cacheKey] = finalResult
        finalResult
    }

    fun findActiveInterval(
        intervals: List<SkipInterval>,
        positionMs: Long,
        durationMs: Long = 0L
    ): SkipInterval? {
        if (intervals.isEmpty() || positionMs < 0L) return null
        val posSec = positionMs / 1000.0
        val durSec = if (durationMs > 0L) durationMs / 1000.0 else 0.0
        return intervals.firstOrNull { iv ->
            if (iv.toSec <= 0.0) {
                // Open-ended credits (TheIntroDB end_ms = null): active from start until 2s before video end
                durSec > iv.fromSec + 3.0 && posSec >= iv.fromSec && posSec < (durSec - 2.0)
            } else {
                posSec >= iv.fromSec && posSec < (iv.toSec - 0.5)
            }
        }
    }

    internal fun normalizeIntervals(raw: List<SkipInterval>): List<SkipInterval> {
        if (raw.isEmpty()) return emptyList()
        val seen = HashSet<String>()
        return raw
            .filter { iv ->
                val openCredits = iv.title.equals("Credits", ignoreCase = true) && iv.fromSec >= 30.0 && iv.toSec == -1.0
                val bounded = iv.fromSec >= 0.0 && iv.toSec > iv.fromSec + 1.0
                openCredits || bounded
            }
            .sortedBy { it.fromSec }
            .filter { iv ->
                val key = "${iv.title.lowercase(Locale.US)}_${iv.fromSec.toInt()}_${iv.toSec.toInt()}"
                seen.add(key)
            }
    }

    internal fun cleanLookupTitle(rawTitle: String): String {
        return rawTitle
            .substringBefore(" ·")
            .replace(TRAILING_YEAR_REGEX, "")
            .replace(TRAILING_SEASON_REGEX, "")
            .replace(MULTI_SPACE_REGEX, " ")
            .trim()
    }

    internal fun normalizeMatchText(raw: String): String {
        return NON_ALNUM_REGEX.replace(raw.lowercase(Locale.US), " ").trim()
    }

    internal fun isConfidentTitleMatch(queryTitle: String, candidateTitle: String): Boolean {
        val q = normalizeMatchText(queryTitle)
        val c = normalizeMatchText(candidateTitle)
        if (q.isBlank() || c.isBlank()) return false
        if (q == c) return true
        val qWords = q.split(" ").filter { it.isNotEmpty() }
        val cWords = c.split(" ").filter { it.isNotEmpty() }
        if (qWords.size == 1) {
            // Single-word titles (like "Dark") must match exactly or as an exact season variant ("dark season 2")
            return c == q || (cWords.firstOrNull() == q && cWords.size <= 3 && cWords.any { it == "season" || it.all { ch -> ch.isDigit() } })
        }
        // Multi-word titles: candidate must contain all query words and not be wildly unrelated
        val allPresent = qWords.all { it in cWords }
        val extraWords = cWords.size - qWords.size
        return allPresent && extraWords in 0..3
    }

    private fun isLikelyAnime(item: MediaItem): Boolean {
        val pid = item.providerId.trim().lowercase(Locale.US)
        if (pid in ANIME_PROVIDER_HINTS || pid.contains("anime")) return true
        return item.genres.any { g ->
            g.equals("Animation", ignoreCase = true) || g.equals("Anime", ignoreCase = true)
        }
    }

    private fun resolveImdbIdFromCinemeta(cleanTitle: String, year: String, isSeries: Boolean): String? {
        val kind = if (isSeries) "series" else "movie"
        val key = "$kind|${cleanTitle.lowercase(Locale.US)}|${year.trim()}"
        imdbIdCache[key]?.let { return it.ifBlank { null } }

        val encoded = URLEncoder.encode(cleanTitle, "UTF-8")
        val url = "https://v3-cinemeta.strem.io/catalog/$kind/top/search=$encoded.json"
        val body = httpGet(url, "application/json")
        val found = parseCinemetaImdbId(body, cleanTitle, year) ?: ""
        imdbIdCache[key] = found
        return found.ifBlank { null }
    }

    private fun resolveMalIdFromTitle(cleanTitle: String, season: Int): String? {
        val queryTitle = if (season > 1) "$cleanTitle Season $season" else cleanTitle
        val key = queryTitle.lowercase(Locale.US)
        malIdCache[key]?.let { return it.ifBlank { null } }

        val encoded = URLEncoder.encode(queryTitle, "UTF-8")
        val url = "https://kitsu.io/api/edge/anime?filter[text]=$encoded&page[limit]=3&include=mappings"
        val body = httpGet(url, "application/vnd.api+json")
        val malId = parseKitsuMalId(body, queryTitle) ?: ""
        malIdCache[key] = malId
        return malId.ifBlank { null }
    }

    private fun fetchAniSkip(malId: String, episode: Int): List<SkipInterval> {
        val url = "https://api.aniskip.com/v2/skip-times/$malId/$episode?types=op&types=ed&types=recap&types=mixed-op&types=mixed-ed&episodeLength=0"
        return parseAniSkipJson(httpGet(url, "application/json"))
    }

    private fun fetchTheIntroDb(imdbId: String, season: Int, episode: Int): List<SkipInterval> {
        val url = "https://api.theintrodb.org/v2/media?imdb_id=${URLEncoder.encode(imdbId, "UTF-8")}&season=$season&episode=$episode"
        return parseTheIntroDbJson(httpGet(url, "application/json"))
    }

    private fun httpGet(url: String, accept: String): String {
        return runCatching {
            val req = Request.Builder()
                .url(url)
                .header("Accept", accept)
                .header("User-Agent", UA)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) "" else resp.body?.string().orEmpty()
            }
        }.getOrDefault("")
    }

    internal fun parseCinemetaImdbId(json: String, expectedTitle: String, expectedYear: String = ""): String? {
        if (json.isBlank()) return null
        return runCatching {
            val root = JsonParser.parseString(json).asJsonObject
            val metas = root.getAsJsonArray("metas") ?: return@runCatching null
            val cleanYear = expectedYear.trim().take(4)
            var fallbackMatch: String? = null
            for (el in metas) {
                if (!el.isJsonObject) continue
                val obj = el.asJsonObject
                val id = (obj.get("imdb_id") ?: obj.get("id"))?.takeIf { it.isJsonPrimitive }?.asString?.trim().orEmpty()
                if (!IMDB_REGEX.matches(id)) continue
                val name = obj.get("name")?.takeIf { it.isJsonPrimitive }?.asString?.trim().orEmpty()
                if (!isConfidentTitleMatch(expectedTitle, name)) continue
                val releaseInfo = obj.get("releaseInfo")?.takeIf { it.isJsonPrimitive }?.asString?.trim().orEmpty()
                if (cleanYear.length == 4 && releaseInfo.startsWith(cleanYear)) {
                    return@runCatching id
                }
                if (fallbackMatch == null) fallbackMatch = id
            }
            fallbackMatch
        }.getOrNull()
    }

    internal fun parseKitsuMalId(json: String, expectedTitle: String = ""): String? {
        if (json.isBlank()) return null
        return runCatching {
            val root = JsonParser.parseString(json).asJsonObject
            val dataArr = root.getAsJsonArray("data") ?: return@runCatching null
            val included = root.getAsJsonArray("included") ?: return@runCatching null

            // Build mapping id -> MAL externalId
            val mappingToMal = HashMap<String, String>()
            for (el in included) {
                if (!el.isJsonObject) continue
                val obj = el.asJsonObject
                val mid = obj.get("id")?.takeIf { it.isJsonPrimitive }?.asString ?: continue
                val attrs = obj.getAsJsonObject("attributes") ?: continue
                val site = attrs.get("externalSite")?.takeIf { it.isJsonPrimitive }?.asString
                if (site == "myanimelist/anime") {
                    val extId = attrs.get("externalId")?.takeIf { it.isJsonPrimitive }?.asString?.trim()
                    if (!extId.isNullOrBlank() && extId.all { it.isDigit() }) {
                        mappingToMal[mid] = extId
                    }
                }
            }
            if (mappingToMal.isEmpty()) return@runCatching null

            for (el in dataArr) {
                if (!el.isJsonObject) continue
                val animeObj = el.asJsonObject
                if (expectedTitle.isNotBlank()) {
                    val attrs = animeObj.getAsJsonObject("attributes") ?: continue
                    val candidateTitles = mutableListOf<String>()
                    attrs.get("canonicalTitle")?.takeIf { it.isJsonPrimitive }?.asString?.let(candidateTitles::add)
                    val titlesObj = attrs.getAsJsonObject("titles")
                    if (titlesObj != null) {
                        for ((_, tv) in titlesObj.entrySet()) {
                            if (tv.isJsonPrimitive) candidateTitles.add(tv.asString)
                        }
                    }
                    if (candidateTitles.none { isConfidentTitleMatch(expectedTitle, it) }) continue
                }

                val relMappings = animeObj.getAsJsonObject("relationships")
                    ?.getAsJsonObject("mappings")
                    ?.getAsJsonArray("data")
                if (relMappings != null) {
                    for (mRef in relMappings) {
                        val refId = mRef.takeIf { it.isJsonObject }?.asJsonObject?.get("id")
                            ?.takeIf { it.isJsonPrimitive }?.asString ?: continue
                        mappingToMal[refId]?.let { return@runCatching it }
                    }
                }
                if (dataArr.size() == 1) {
                    return@runCatching mappingToMal.values.firstOrNull()
                }
            }
            null
        }.getOrNull()
    }

    internal fun parseAniSkipJson(json: String): List<SkipInterval> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val root = JsonParser.parseString(json).asJsonObject
            if (root.get("found")?.takeIf { it.isJsonPrimitive }?.asBoolean != true) return@runCatching emptyList()
            val results = root.getAsJsonArray("results") ?: return@runCatching emptyList()
            val priority = mapOf("recap" to 1, "op" to 2, "mixed-op" to 3, "ed" to 4, "mixed-ed" to 5)
            val entries = results.mapNotNull { el ->
                if (!el.isJsonObject) return@mapNotNull null
                val obj = el.asJsonObject
                val skipType = obj.get("skipType")?.takeIf { it.isJsonPrimitive }?.asString.orEmpty()
                val iv = obj.getAsJsonObject("interval") ?: return@mapNotNull null
                val start = iv.get("startTime")?.takeIf { it.isJsonPrimitive }?.asDouble ?: return@mapNotNull null
                val end = iv.get("endTime")?.takeIf { it.isJsonPrimitive }?.asDouble ?: return@mapNotNull null
                if (end <= start + 1.0) return@mapNotNull null
                Triple(skipType, start, end)
            }.sortedBy { priority[it.first] ?: 99 }

            val seenCat = HashSet<String>()
            val out = mutableListOf<SkipInterval>()
            for ((skipType, start, end) in entries) {
                val (label, cat) = when (skipType) {
                    "ed", "mixed-ed" -> "Outro" to "ed"
                    "recap" -> "Recap" to "recap"
                    else -> "Intro" to "op"
                }
                if (seenCat.add(cat)) {
                    out.add(SkipInterval(title = label, fromSec = start, toSec = end))
                }
            }
            out.sortedBy { it.fromSec }
        }.getOrDefault(emptyList())
    }

    internal fun parseTheIntroDbJson(json: String): List<SkipInterval> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val root = JsonParser.parseString(json).asJsonObject
            val out = mutableListOf<SkipInterval>()

            fun collect(field: String, label: String, defaultStartZero: Boolean, allowOpenEnd: Boolean = false) {
                val arr = root.get(field)?.takeIf { it.isJsonArray }?.asJsonArray ?: return
                for (el in arr) {
                    if (!el.isJsonObject) continue
                    val o = el.asJsonObject
                    val startMs = o.get("start_ms")?.takeIf { it.isJsonPrimitive }?.asDouble
                        ?: if (defaultStartZero) 0.0 else continue
                    val endMs = o.get("end_ms")?.takeIf { it.isJsonPrimitive }?.asDouble
                    if (endMs != null && endMs > startMs + 1000.0) {
                        out.add(SkipInterval(title = label, fromSec = startMs / 1000.0, toSec = endMs / 1000.0))
                    } else if (endMs == null && allowOpenEnd && startMs >= 30_000.0) {
                        out.add(SkipInterval(title = label, fromSec = startMs / 1000.0, toSec = -1.0))
                    }
                }
            }

            collect("recap", "Recap", true)
            collect("intro", "Intro", true)
            collect("credits", "Credits", false, allowOpenEnd = true)
            collect("preview", "Preview", true)
            out.sortedBy { it.fromSec }
        }.getOrDefault(emptyList())
    }
}
