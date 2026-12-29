package com.samir.galxplay.engine

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

data class TrailerVideo(
    val videoId: String,
    val label: String,
    val source: String
)

/**
 * Universal zero-API-key trailer resolver for Movies, Web Series & Anime.
 * Tier 1: Pre-enriched Cinemeta trailer IDs (0ms)
 * Tier 2: Direct Cinemeta meta lookup by IMDb ID
 * Tier 3: AniList GraphQL (fast official anime trailers)
 * Tier 4: Cinemeta catalog search + YouTube Desktop search fallback (regional/latest releases)
 */
class TrailerResolver {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(7, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .callTimeout(13, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun resolveTrailers(
        title: String,
        year: String = "",
        isSeries: Boolean = false,
        imdbId: String = "",
        preloadedIds: List<String> = emptyList()
    ): List<TrailerVideo> = withContext(Dispatchers.IO) {
        val cleaned = cleanTitle(title)
        val safeYear = extractYear(year)
        val safeImdb = imdbId.trim().takeIf { IMDB_EXACT_REGEX.matches(it) }.orEmpty()
        val safePreloaded = preloadedIds.map { it.trim() }.filter { YT_ID_REGEX.matches(it) }.distinct()

        if (safePreloaded.isNotEmpty()) {
            return@withContext safePreloaded.take(4).mapIndexed { idx, id ->
                TrailerVideo(
                    videoId = id,
                    label = if (idx == 0) "Official Trailer" else "Trailer ${idx + 1}",
                    source = "Cinemeta"
                )
            }
        }

        val cacheKey = "${if (isSeries) "S" else "M"}:${safeImdb.ifBlank { cleaned.lowercase(Locale.US) }}:$safeYear"
        cache[cacheKey]?.let { return@withContext it }

        val out = mutableListOf<TrailerVideo>()
        val seen = HashSet<String>()

        fun addVideo(id: String, source: String) {
            val v = id.trim()
            if (!YT_ID_REGEX.matches(v) || !seen.add(v)) return
            val idx = out.size + 1
            out.add(
                TrailerVideo(
                    videoId = v,
                    label = if (idx == 1) "Official Trailer" else "Trailer $idx",
                    source = source
                )
            )
        }

        try {
            val primaryKind = if (isSeries) "series" else "movie"
            val altKind = if (isSeries) "movie" else "series"

            // Tier 2: Direct Cinemeta meta lookup if IMDb ID is known
            if (safeImdb.isNotBlank()) {
                val ids = fetchCinemetaTrailers(primaryKind, safeImdb).ifEmpty {
                    fetchCinemetaTrailers(altKind, safeImdb)
                }
                ids.forEach { addVideo(it, "Cinemeta") }
            }

            // Tier 3: AniList GraphQL (ideal for Anime series & anime films)
            if (out.isEmpty() && cleaned.length >= 2) {
                fetchAniListTrailer(cleaned)?.let { addVideo(it, "AniList") }
            }

            // Tier 4A: Cinemeta search -> IMDb -> trailers
            if (out.isEmpty() && cleaned.length >= 2) {
                val foundId = searchCinemetaImdbId(primaryKind, cleaned, safeYear)
                    ?: searchCinemetaImdbId(altKind, cleaned, safeYear)
                if (!foundId.isNullOrBlank()) {
                    val ids = fetchCinemetaTrailers(primaryKind, foundId).ifEmpty {
                        fetchCinemetaTrailers(altKind, foundId)
                    }
                    ids.forEach { addVideo(it, "Cinemeta") }
                }
            }

            // Tier 4B: YouTube Desktop search fallback (covers brand-new Bollywood/South/regional titles)
            if (out.isEmpty() && cleaned.length >= 2) {
                val query = listOf(cleaned, safeYear, "official trailer")
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
                searchYouTubeFallback(query).forEach { addVideo(it, "YouTube") }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Return whatever was collected safely
        }

        val finalList = out.take(4)
        if (finalList.isNotEmpty()) {
            if (cache.size > 120) cache.clear()
            cache[cacheKey] = finalList
        }
        finalList
    }

    private fun fetchCinemetaTrailers(kind: String, imdbId: String): List<String> {
        val body = httpGet("https://v3-cinemeta.strem.io/meta/$kind/$imdbId.json") ?: return emptyList()
        return try {
            val m = JsonParser.parseString(body).asJsonObject.getAsJsonObject("meta") ?: return emptyList()
            val ranked = mutableListOf<Pair<Int, String>>()
            val seen = HashSet<String>()
            m.getAsJsonArray("trailers")?.forEach { el ->
                if (!el.isJsonObject) return@forEach
                val o = el.asJsonObject
                val src = o.str("source")
                if (YT_ID_REGEX.matches(src) && seen.add(src)) {
                    val prio = if (o.str("type").equals("Trailer", ignoreCase = true)) 0 else 1
                    ranked.add(prio to src)
                }
            }
            m.getAsJsonArray("trailerStreams")?.forEach { el ->
                if (!el.isJsonObject) return@forEach
                val ytId = el.asJsonObject.str("ytId")
                if (YT_ID_REGEX.matches(ytId) && seen.add(ytId)) {
                    ranked.add(1 to ytId)
                }
            }
            ranked.sortedBy { it.first }.map { it.second }.take(4)
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun searchCinemetaImdbId(kind: String, cleanedTitle: String, year: String): String? {
        val enc = URLEncoder.encode(cleanedTitle, "UTF-8").replace("+", "%20")
        val body = httpGet("https://v3-cinemeta.strem.io/catalog/$kind/top/search=$enc.json") ?: return null
        return try {
            val metas = JsonParser.parseString(body).asJsonObject.getAsJsonArray("metas") ?: return null
            val targetNorm = normalize(cleanedTitle)
            var bestId: String? = null
            var bestScore = -1

            val limit = minOf(metas.size(), 12)
            for (i in 0 until limit) {
                val el = metas[i]
                if (!el.isJsonObject) continue
                val obj = el.asJsonObject
                val id = obj.str("imdb_id").ifBlank { obj.str("id") }
                if (!IMDB_EXACT_REGEX.matches(id)) continue
                val nameNorm = normalize(obj.str("name"))
                var score = when {
                    nameNorm == targetNorm -> 100
                    nameNorm.startsWith(targetNorm) || targetNorm.startsWith(nameNorm) -> 70
                    nameNorm.contains(targetNorm) || targetNorm.contains(nameNorm) -> 45
                    else -> 0
                }
                if (score == 0) continue
                val candYear = extractYear(obj.str("releaseInfo").ifBlank { obj.str("year") })
                if (year.isNotBlank() && candYear.isNotBlank()) {
                    score += if (year == candYear) 25 else -12
                }
                if (score > bestScore) {
                    bestScore = score
                    bestId = id
                }
            }
            if (bestScore >= 45) bestId else null
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchAniListTrailer(cleanedTitle: String): String? {
        return try {
            val payload = JsonObject().apply {
                addProperty(
                    "query",
                    "query(\$s:String){ Media(search:\$s,type:ANIME){ title{romaji english} trailer{id site} } }"
                )
                add("variables", JsonObject().apply { addProperty("s", cleanedTitle) })
            }
            val req = Request.Builder()
                .url("https://graphql.anilist.co")
                .header("User-Agent", OkHttpGalxFetcher.DEFAULT_USER_AGENT)
                .header("Accept", "application/json")
                .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()
            val body = client.newCall(req).execute().use { res ->
                if (res.isSuccessful) res.body?.string() else null
            } ?: return null

            val media = JsonParser.parseString(body).asJsonObject
                .getAsJsonObject("data")
                ?.getAsJsonObject("Media") ?: return null
            val trailer = media.getAsJsonObject("trailer") ?: return null
            if (!trailer.str("site").equals("youtube", ignoreCase = true)) return null
            val ytId = trailer.str("id")
            if (!YT_ID_REGEX.matches(ytId)) return null

            // Guard against unrelated anime matches when user opens a non-anime movie
            val titleObj = media.getAsJsonObject("title")
            val romaji = titleObj?.str("romaji").orEmpty()
            val english = titleObj?.str("english").orEmpty()
            if (!isStrongTitleMatch(cleanedTitle, romaji) && !isStrongTitleMatch(cleanedTitle, english)) {
                return null
            }
            ytId
        } catch (_: Exception) {
            null
        }
    }

    private fun searchYouTubeFallback(query: String): List<String> {
        val enc = URLEncoder.encode(query, "UTF-8")
        val url = "https://www.youtube.com/results?search_query=$enc"
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", DESKTOP_CHROME_UA)
            .header("Accept-Language", "en-US,en;q=0.9")
            .build()
        val html = try {
            client.newCall(req).execute().use { res ->
                if (res.isSuccessful) res.body?.string() else null
            }
        } catch (_: Exception) {
            null
        } ?: return emptyList()

        return YT_SEARCH_ID_REGEX.findAll(html)
            .map { it.groupValues[1] }
            .distinct()
            .take(3)
            .toList()
    }

    private fun isStrongTitleMatch(query: String, candidate: String): Boolean {
        val q = normalize(query)
        val c = normalize(candidate)
        if (q.length < 2 || c.length < 2) return false
        if (q == c || c.startsWith(q) || q.startsWith(c) || c.contains(q) || q.contains(c)) return true
        val qTokens = q.split(" ").filter { it.length >= 2 }.toSet()
        val cTokens = c.split(" ").filter { it.length >= 2 }.toSet()
        if (qTokens.isEmpty() || cTokens.isEmpty()) return false
        val overlap = qTokens.count { it in cTokens }
        return overlap.toDouble() / qTokens.size >= 0.65
    }

    private fun cleanTitle(raw: String): String {
        return raw
            .replace(Regex("""\[[^\]]*]|\([^)]*\)"""), " ")
            .replace(Regex("""[Ss]\d{1,2}\s*[·.\-_ ]?\s*[Ee]\d{1,3}.*$"""), "")
            .replace(Regex("""\bseason\s*\d+.*$""", RegexOption.IGNORE_CASE), "")
            .replace(
                Regex(
                    """\b(1080p|720p|480p|2160p|4k|web-?dl|webrip|bluray|hdrip|hindi|english|tamil|telugu|dual|multi|audio|dubbed|esub|full\s*movie)\b""",
                    RegexOption.IGNORE_CASE
                ),
                " "
            )
            .replace(Regex("""\b(19|20)\d{2}\b"""), " ")
            .replace(Regex("""[._|•·–—-]+"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    private fun normalize(s: String): String =
        s.lowercase(Locale.US).replace(Regex("""[^a-z0-9]+"""), " ").trim()

    private fun extractYear(raw: String): String =
        Regex("""\b(19\d{2}|20\d{2})\b""").find(raw)?.value.orEmpty()

    private fun JsonObject.str(key: String): String {
        val el = get(key) ?: return ""
        if (el.isJsonNull || !el.isJsonPrimitive) return ""
        return try { el.asString.trim() } catch (_: Exception) { "" }
    }

    private fun httpGet(url: String): String? {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", OkHttpGalxFetcher.DEFAULT_USER_AGENT)
            .header("Accept", "application/json,*/*")
            .build()
        return try {
            client.newCall(req).execute().use { res ->
                if (res.isSuccessful) res.body?.string() else null
            }
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        private val cache = ConcurrentHashMap<String, List<TrailerVideo>>()
        private val IMDB_EXACT_REGEX = Regex("""^tt\d{6,9}$""")
        private val YT_ID_REGEX = Regex("""^[a-zA-Z0-9_-]{11}$""")
        private val YT_SEARCH_ID_REGEX = Regex(""""videoId":"([a-zA-Z0-9_-]{11})"""")
        private const val DESKTOP_CHROME_UA =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
    }
}
