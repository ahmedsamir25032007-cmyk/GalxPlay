package com.samir.galxplay.engine

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.samir.galxplay.domain.model.CastMember
import com.samir.galxplay.domain.model.Episode
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.domain.model.MediaType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

data class EnrichedMediaResult(
    val item: MediaItem,
    val episodes: List<Episode>
)

private data class CinemetaEpisodeMeta(
    val title: String,
    val thumbnailUrl: String,
    val overview: String,
    val airDate: String
)

private data class CinemetaMeta(
    val imdbId: String,
    val title: String,
    val year: String,
    val rating: String,
    val runtime: String,
    val synopsis: String,
    val posterUrl: String,
    val backdropUrl: String,
    val logoUrl: String,
    val genres: List<String>,
    val cast: List<String>,
    val directors: List<String>,
    val episodesByKey: Map<Pair<Int, Int>, CinemetaEpisodeMeta>,
    val trailerIds: List<String> = emptyList()
)

/**
 * Universal, zero-API-key metadata enricher backed by Stremio Cinemeta, TVMaze (series cast
 * portraits + roles), and Wikipedia REST API (movie actor portraits).
 */
class CinemetaMetadataEnricher {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .callTimeout(10, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val metaCache = ConcurrentHashMap<String, CinemetaMeta>()
    private val notFoundCache = ConcurrentHashMap<String, Long>()
    private val searchIdCache = ConcurrentHashMap<String, String>()
    private val posterCache = ConcurrentHashMap<String, String>()
    private val tvMazeCastCache = ConcurrentHashMap<String, List<CastMember>>()
    private val wikiPhotoCache = ConcurrentHashMap<String, String>()

    suspend fun enrich(
        item: MediaItem,
        episodes: List<Episode>
    ): EnrichedMediaResult = withContext(Dispatchers.IO) {
        try {
            val isSeries = episodes.isNotEmpty() || item.type == MediaType.SERIES
            val primaryKind = if (isSeries) "series" else "movie"
            val altKind = if (isSeries) "movie" else "series"

            val directImdb = extractImdbId(item.id) ?: extractImdbId(item.url)
            var meta: CinemetaMeta? = null

            if (directImdb != null) {
                meta = fetchMetaByImdb(primaryKind, directImdb)
                    ?: fetchMetaByImdb(altKind, directImdb)
            } else {
                val cleanedTitle = cleanTitleForLookup(item.title)
                if (cleanedTitle.length >= 2) {
                    val foundPrimary = searchImdbId(primaryKind, cleanedTitle, item.year)
                    if (foundPrimary != null) {
                        meta = fetchMetaByImdb(primaryKind, foundPrimary)
                    }
                    if (meta == null) {
                        val foundAlt = searchImdbId(altKind, cleanedTitle, item.year)
                        if (foundAlt != null) {
                            meta = fetchMetaByImdb(altKind, foundAlt)
                        }
                    }
                }
            }

            if (meta == null) {
                return@withContext EnrichedMediaResult(item = item, episodes = episodes)
            }

            val resolvedCastMembers = resolveCastMembers(
                isSeries = isSeries,
                imdbId = meta.imdbId,
                fallbackNames = if (item.cast.isNotEmpty()) item.cast else meta.cast
            )

            val mergedItem = item.copy(
                posterUrl = item.posterUrl.ifBlank { meta.posterUrl },
                backdropUrl = when {
                    meta.backdropUrl.isNotBlank() &&
                        (item.backdropUrl.isBlank() || item.backdropUrl == item.posterUrl) -> meta.backdropUrl
                    item.backdropUrl.isNotBlank() -> item.backdropUrl
                    else -> meta.posterUrl
                },
                year = item.year.ifBlank { meta.year },
                rating = meta.rating.ifBlank { item.rating },
                synopsis = if (item.synopsis.trim().length >= 35) item.synopsis else meta.synopsis.ifBlank { item.synopsis },
                genres = if (item.genres.isNotEmpty()) item.genres else meta.genres,
                cast = if (resolvedCastMembers.isNotEmpty()) {
                    resolvedCastMembers.map { it.name }
                } else if (item.cast.isNotEmpty()) {
                    item.cast
                } else {
                    meta.cast
                },
                castMembers = resolvedCastMembers,
                directors = if (item.directors.isNotEmpty()) item.directors else meta.directors,
                runtime = item.runtime.ifBlank { meta.runtime },
                logoUrl = item.logoUrl.ifBlank { meta.logoUrl },
                imdbId = item.imdbId.ifBlank { meta.imdbId },
                trailerIds = item.trailerIds.orEmpty().ifEmpty { meta.trailerIds }
            )

            val mergedEpisodes = if (episodes.isNotEmpty() && meta.episodesByKey.isNotEmpty()) {
                episodes.map { ep ->
                    val cmEp = meta.episodesByKey[ep.season to ep.number]
                    if (cmEp == null) {
                        ep
                    } else {
                        val isGenericTitle = ep.title.isBlank() ||
                            ep.title.equals("Episode ${ep.number}", ignoreCase = true) ||
                            ep.title.equals("Ep ${ep.number}", ignoreCase = true)
                        ep.copy(
                            title = if (isGenericTitle && cmEp.title.isNotBlank()) cmEp.title else ep.title,
                            thumbnailUrl = cmEp.thumbnailUrl.ifBlank { ep.thumbnailUrl },
                            overview = ep.overview.ifBlank { cmEp.overview },
                            airDate = ep.airDate.ifBlank { cmEp.airDate }
                        )
                    }
                }
            } else {
                episodes
            }

            EnrichedMediaResult(item = mergedItem, episodes = mergedEpisodes)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            EnrichedMediaResult(item = item, episodes = episodes)
        }
    }

    private suspend fun resolveCastMembers(
        isSeries: Boolean,
        imdbId: String,
        fallbackNames: List<String>
    ): List<CastMember> {
        // 1) For TV/Web Series, TVMaze provides rich cast lists with real HD portraits & character roles
        if (isSeries && imdbId.isNotBlank()) {
            val tvCast = fetchTvMazeCast(imdbId)
            if (tvCast.isNotEmpty()) {
                return tvCast.take(12)
            }
        }

        // 2) For Movies (or when TVMaze has no match), resolve real actor portraits in parallel via Wikipedia REST API
        val names = fallbackNames.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(10)
        if (names.isEmpty()) return emptyList()

        return coroutineScope {
            names.map { actorName ->
                async(Dispatchers.IO) {
                    val photo = fetchWikipediaActorPhoto(actorName)
                    CastMember(name = actorName, role = "", photoUrl = photo)
                }
            }.awaitAll()
        }
    }

    private fun fetchTvMazeCast(imdbId: String): List<CastMember> {
        tvMazeCastCache[imdbId]?.let { return it }
        return try {
            val lookupBody = httpGet("https://api.tvmaze.com/lookup/shows?imdb=$imdbId", GALX_BOT_UA)
                ?: run {
                    tvMazeCastCache[imdbId] = emptyList()
                    return emptyList()
                }
            val showObj = JsonParser.parseString(lookupBody).asJsonObject
            val showId = showObj.intVal("id")
            if (showId <= 0) {
                tvMazeCastCache[imdbId] = emptyList()
                return emptyList()
            }
            val castBody = httpGet("https://api.tvmaze.com/shows/$showId/cast", GALX_BOT_UA)
                ?: return emptyList()
            val arr = JsonParser.parseString(castBody).asJsonArray
            val seen = HashSet<String>()
            val out = mutableListOf<CastMember>()
            for (el in arr) {
                if (!el.isJsonObject) continue
                val entry = el.asJsonObject
                val person = entry.getAsJsonObject("person") ?: continue
                val name = person.str("name")
                if (name.isBlank() || !seen.add(name.lowercase(Locale.US))) continue
                val character = entry.getAsJsonObject("character")?.str("name").orEmpty()
                val imgObj = person.getAsJsonObject("image")
                val photoUrl = imgObj?.str("medium").orEmpty().ifBlank { imgObj?.str("original").orEmpty() }
                out.add(CastMember(name = name, role = character, photoUrl = photoUrl))
                if (out.size >= 12) break
            }
            if (tvMazeCastCache.size > 100) tvMazeCastCache.clear()
            tvMazeCastCache[imdbId] = out
            out
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchWikipediaActorPhoto(actorName: String): String {
        val key = actorName.lowercase(Locale.US)
        wikiPhotoCache[key]?.let { return it }
        return try {
            var photo = ""
            // 1) Fast direct Wikipedia summary lookup (skip disambiguation pages like "Yash")
            val slug = URLEncoder.encode(actorName.replace(" ", "_"), "UTF-8")
                .replace("+", "%20")
            val summaryBody = httpGet("https://en.wikipedia.org/api/rest_v1/page/summary/$slug", GALX_BOT_UA)
            if (summaryBody != null) {
                val obj = JsonParser.parseString(summaryBody).asJsonObject
                val pageType = obj.str("type")
                if (!pageType.equals("disambiguation", ignoreCase = true)) {
                    val src = obj.getAsJsonObject("thumbnail")?.str("source").orEmpty()
                    if (src.startsWith("http") && !src.contains(".svg", ignoreCase = true)) {
                        photo = src
                    }
                }
            }

            // 2) Fallback: Wikipedia Search + PageImages API ("<name> actor") for single/common names
            if (photo.isBlank()) {
                val q = URLEncoder.encode("$actorName actor", "UTF-8")
                val searchUrl = "https://en.wikipedia.org/w/api.php?action=query&generator=search" +
                    "&gsrsearch=$q&gsrlimit=4&prop=pageimages&piprop=thumbnail&pithumbsize=320&format=json"
                val searchBody = httpGet(searchUrl, GALX_BOT_UA)
                if (searchBody != null) {
                    val root = JsonParser.parseString(searchBody).asJsonObject
                    val pagesObj = root.getAsJsonObject("query")?.getAsJsonObject("pages")
                    if (pagesObj != null) {
                        val orderedPages = pagesObj.entrySet()
                            .mapNotNull { it.value.takeIf { v -> v.isJsonObject }?.asJsonObject }
                            .sortedBy { it.intVal("index").let { idx -> if (idx > 0) idx else 999 } }
                        for (page in orderedPages) {
                            val src = page.getAsJsonObject("thumbnail")?.str("source").orEmpty()
                            if (src.startsWith("http") && !src.contains(".svg", ignoreCase = true)) {
                                photo = src
                                break
                            }
                        }
                    }
                }
            }

            if (wikiPhotoCache.size > 300) wikiPhotoCache.clear()
            wikiPhotoCache[key] = photo
            photo
        } catch (_: Exception) {
            ""
        }
    }

    /**
     * Lightweight cached fallback poster resolver for cards whose provider returned no poster.
     */
    suspend fun resolveMissingPoster(item: MediaItem): String? = withContext(Dispatchers.IO) {
        if (item.posterUrl.isNotBlank()) return@withContext item.posterUrl
        val cacheKey = "${item.type.name}:${item.id}:${item.title.lowercase(Locale.US)}"
        posterCache[cacheKey]?.let { return@withContext it.ifBlank { null } }

        try {
            val kind = if (item.type == MediaType.SERIES) "series" else "movie"
            val directImdb = extractImdbId(item.id) ?: extractImdbId(item.url)
            if (directImdb != null) {
                val meta = fetchMetaByImdb(kind, directImdb)
                val url = meta?.posterUrl.orEmpty()
                if (url.isNotBlank()) {
                    posterCache[cacheKey] = url
                    return@withContext url
                }
            }
            val cleanedTitle = cleanTitleForLookup(item.title)
            if (cleanedTitle.length >= 2) {
                val poster = searchPosterDirect(kind, cleanedTitle, item.year)
                    ?: searchPosterDirect(if (kind == "series") "movie" else "series", cleanedTitle, item.year)
                posterCache[cacheKey] = poster.orEmpty()
                return@withContext poster
            }
            posterCache[cacheKey] = ""
            null
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchMetaByImdb(kind: String, imdbId: String): CinemetaMeta? {
        val key = "$kind:$imdbId"
        metaCache[key]?.let { return it }
        val missedAt = notFoundCache[key]
        if (missedAt != null && System.currentTimeMillis() - missedAt < NOT_FOUND_TTL_MS) {
            return null
        }

        val url = "$BASE_URL/meta/$kind/$imdbId.json"
        val body = httpGet(url) ?: return null
        val root = try {
            JsonParser.parseString(body).asJsonObject
        } catch (_: Exception) {
            return null
        }
        val m = root.getAsJsonObject("meta")
        if (m == null || m.entrySet().isEmpty()) {
            notFoundCache[key] = System.currentTimeMillis()
            return null
        }

        val title = m.str("name")
        val ratingRaw = m.str("imdbRating")
        val rating = ratingRaw.toDoubleOrNull()?.takeIf { it > 0.0 }
            ?.let { String.format(Locale.US, "%.1f", it) }
            .orEmpty()

        val year = m.str("year").ifBlank { m.str("releaseInfo") }
            .let { Regex("""(19|20)\d{2}""").find(it)?.value.orEmpty() }

        val genres = (m.strList("genres").ifEmpty { m.strList("genre") }).take(5)
        val cast = m.strList("cast").take(12)
        val directors = m.strList("director").take(4)

        val epMap = LinkedHashMap<Pair<Int, Int>, CinemetaEpisodeMeta>()
        val videos = m.getAsJsonArray("videos")
        if (videos != null) {
            for (el in videos) {
                if (!el.isJsonObject) continue
                val vo = el.asJsonObject
                val season = vo.intVal("season")
                val epNum = vo.intVal("episode").takeIf { it > 0 } ?: vo.intVal("number")
                if (season <= 0 || epNum <= 0) continue
                val epTitle = vo.str("name").ifBlank { vo.str("title") }
                val thumb = vo.str("thumbnail")
                val overview = vo.str("overview").ifBlank { vo.str("description") }
                val airDate = vo.str("firstAired").ifBlank { vo.str("released") }.take(10)
                epMap[season to epNum] = CinemetaEpisodeMeta(
                    title = epTitle,
                    thumbnailUrl = thumb,
                    overview = overview,
                    airDate = airDate
                )
            }
        }

        val parsed = CinemetaMeta(
            imdbId = imdbId,
            title = title,
            year = year,
            rating = rating,
            runtime = m.str("runtime"),
            synopsis = m.str("description"),
            posterUrl = m.str("poster"),
            backdropUrl = m.str("background"),
            logoUrl = m.str("logo"),
            genres = genres,
            cast = cast,
            directors = directors,
            episodesByKey = epMap,
            trailerIds = extractTrailerIds(m)
        )
        if (metaCache.size > 120) {
            metaCache.clear()
        }
        metaCache[key] = parsed
        return parsed
    }

    private fun searchImdbId(kind: String, cleanedTitle: String, year: String): String? {
        val cacheKey = "$kind:${cleanedTitle.lowercase(Locale.US)}:${year.trim()}"
        searchIdCache[cacheKey]?.let { return it.ifBlank { null } }

        val best = queryCatalogBestMatch(kind, cleanedTitle, year)
        val id = best?.str("id")?.takeIf { IMDB_EXACT_REGEX.matches(it) }.orEmpty()
        searchIdCache[cacheKey] = id
        return id.ifBlank { null }
    }

    private fun searchPosterDirect(kind: String, cleanedTitle: String, year: String): String? {
        val best = queryCatalogBestMatch(kind, cleanedTitle, year) ?: return null
        return best.str("poster").takeIf { it.startsWith("http") }
    }

    private fun queryCatalogBestMatch(kind: String, cleanedTitle: String, year: String): JsonObject? {
        val encoded = URLEncoder.encode(cleanedTitle, "UTF-8").replace("+", "%20")
        val url = "$BASE_URL/catalog/$kind/top/search=$encoded.json"
        val body = httpGet(url) ?: return null
        val root = try {
            JsonParser.parseString(body).asJsonObject
        } catch (_: Exception) {
            return null
        }
        val metas = root.getAsJsonArray("metas") ?: return null
        val targetNorm = normalizeForMatch(cleanedTitle)
        val targetYear = Regex("""(19|20)\d{2}""").find(year)?.value

        var bestObj: JsonObject? = null
        var bestScore = -1

        val limit = minOf(metas.size(), 15)
        for (i in 0 until limit) {
            val el = metas[i]
            if (!el.isJsonObject) continue
            val obj = el.asJsonObject
            val candName = obj.str("name")
            if (candName.isBlank()) continue
            val candNorm = normalizeForMatch(candName)
            var score = when {
                candNorm == targetNorm -> 100
                candNorm.startsWith(targetNorm) || targetNorm.startsWith(candNorm) -> 70
                candNorm.contains(targetNorm) || targetNorm.contains(candNorm) -> 45
                else -> 0
            }
            if (score == 0) continue

            val candYear = Regex("""(19|20)\d{2}""").find(
                obj.str("releaseInfo").ifBlank { obj.str("year") }
            )?.value
            if (targetYear != null && candYear != null) {
                score += if (targetYear == candYear) 30 else -15
            }
            if (obj.str("poster").startsWith("http")) score += 5

            if (score > bestScore) {
                bestScore = score
                bestObj = obj
            }
        }
        return if (bestScore >= 45) bestObj else null
    }

    private fun httpGet(url: String, userAgent: String = OkHttpGalxFetcher.DEFAULT_USER_AGENT): String? {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", userAgent)
            .header("Accept", "application/json")
            .build()
        return try {
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return null
                res.body?.string()
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun extractTrailerIds(m: JsonObject): List<String> {
        val ranked = mutableListOf<Pair<Int, String>>()
        val seen = HashSet<String>()

        fun add(rawId: String, priority: Int) {
            val id = rawId.trim()
            if (YT_ID_REGEX.matches(id) && seen.add(id)) {
                ranked.add(priority to id)
            }
        }

        m.getAsJsonArray("trailers")?.forEach { el ->
            if (!el.isJsonObject) return@forEach
            val o = el.asJsonObject
            val src = o.str("source")
            val type = o.str("type")
            val prio = if (type.equals("Trailer", ignoreCase = true)) 0 else 1
            add(src, prio)
        }
        m.getAsJsonArray("trailerStreams")?.forEach { el ->
            if (!el.isJsonObject) return@forEach
            val o = el.asJsonObject
            add(o.str("ytId"), 1)
        }
        return ranked.sortedBy { it.first }.map { it.second }.take(5)
    }

    private fun extractImdbId(raw: String): String? {
        return IMDB_FIND_REGEX.find(raw)?.value
    }

    private fun cleanTitleForLookup(raw: String): String {
        return raw
            .replace(Regex("""\[[^\]]*]"""), " ")
            .replace(Regex("""\((?:19|20)\d{2}[^)]*\)"""), " ")
            .replace(
                Regex(
                    """\b(season\s*\d+|s\d{1,2}|1080p|720p|480p|2160p|4k|web-?dl|webrip|bluray|hdrip|dual\s*audio|hindi|english|dubbed|hevc|x265|x264|10bit|hq|camrip|esub|full\s*movie)\b""",
                    RegexOption.IGNORE_CASE
                ),
                " "
            )
            .replace(Regex("""\b(19|20)\d{2}\b"""), " ")
            .replace(Regex("""[|•·–—-]+"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    private fun normalizeForMatch(s: String): String {
        return s.lowercase(Locale.US)
            .replace(Regex("""[^a-z0-9]+"""), " ")
            .trim()
    }

    private fun JsonObject.str(key: String): String {
        val el = get(key) ?: return ""
        if (el.isJsonNull || !el.isJsonPrimitive) return ""
        return try {
            el.asString.trim()
        } catch (_: Exception) {
            ""
        }
    }

    private fun JsonObject.intVal(key: String): Int {
        val el = get(key) ?: return 0
        if (el.isJsonNull || !el.isJsonPrimitive) return 0
        return try {
            el.asInt
        } catch (_: Exception) {
            el.asString.toIntOrNull() ?: 0
        }
    }

    private fun JsonObject.strList(key: String): List<String> {
        val el: JsonElement = get(key) ?: return emptyList()
        if (!el.isJsonArray) return emptyList()
        val out = mutableListOf<String>()
        for (item in el.asJsonArray) {
            if (item.isJsonPrimitive) {
                val text = item.asString.trim()
                if (text.isNotEmpty() && text !in out) out.add(text)
            }
        }
        return out
    }

    companion object {
        private const val BASE_URL = "https://v3-cinemeta.strem.io"
        private const val GALX_BOT_UA = "GalxPlay/1.0 (Android; https://github.com/galxplay)"
        private const val NOT_FOUND_TTL_MS = 10 * 60 * 1000L
        private val IMDB_FIND_REGEX = Regex("""tt\d{6,9}""")
        private val IMDB_EXACT_REGEX = Regex("""^tt\d{6,9}$""")
        private val YT_ID_REGEX = Regex("""^[a-zA-Z0-9_-]{11}$""")
    }
}
