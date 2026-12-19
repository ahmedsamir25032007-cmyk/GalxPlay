package com.samir.galxplay.shelf

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.samir.galxplay.engine.OkHttpGalxFetcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class GalxShelfMetadataFetcher {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(7, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .callTimeout(10, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun fetchBookMeta(book: ShelfBook): CachedShelfMeta = withContext(Dispatchers.IO) {
        if (book.posterUrlOverride.startsWith("http")) {
            return@withContext CachedShelfMeta(
                posterUrl = book.posterUrlOverride,
                imdbRating = book.ratingHint,
                overview = book.hook
            )
        }

        // 1. Direct lookup via verified IMDb ID on Cinemeta
        if (book.imdbId.startsWith("tt")) {
            val direct = fetchByImdb(book.kind.cinemetaType, book.imdbId)
            if (direct != null && direct.posterUrl.isNotBlank()) {
                return@withContext direct
            }
        }

        // 2. Fallback: search Cinemeta catalog by title
        val fallback = searchCatalog(book.searchQueryTitle, book.kind).firstOrNull()
        if (fallback != null) {
            return@withContext CachedShelfMeta(
                posterUrl = fallback.posterUrl,
                imdbRating = fallback.ratingHint.ifBlank { book.ratingHint },
                overview = fallback.overview.ifBlank { book.hook }
            )
        }

        // 3. Final fallback: direct Metahub poster URL if IMDb ID exists
        val metahub = if (book.imdbId.startsWith("tt")) {
            "https://images.metahub.space/poster/medium/${book.imdbId}/img"
        } else {
            ""
        }
        CachedShelfMeta(
            posterUrl = metahub,
            imdbRating = book.ratingHint,
            overview = book.hook
        )
    }

    suspend fun searchForCustomShelf(
        query: String,
        kindFilter: ShelfMediaKind? = null
    ): List<ShelfSearchCandidate> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()
        val kinds = if (kindFilter != null) listOf(kindFilter) else listOf(ShelfMediaKind.MOVIE, ShelfMediaKind.SERIES)
        coroutineScope {
            kinds.map { k -> async { searchCatalog(trimmed, k) } }
                .awaitAll()
                .flatten()
                .distinctBy { "${it.kind.name}_${it.imdbId.ifBlank { it.title.lowercase() }}" }
                .take(18)
        }
    }

    private fun fetchByImdb(cinemetaType: String, imdbId: String): CachedShelfMeta? {
        val url = "$BASE_URL/meta/$cinemetaType/$imdbId.json"
        val raw = httpGet(url) ?: return null
        return try {
            val meta = JsonParser.parseString(raw).asJsonObject.getAsJsonObject("meta") ?: return null
            val poster = meta.str("poster").ifBlank {
                "https://images.metahub.space/poster/medium/$imdbId/img"
            }
            val rating = meta.str("imdbRating")
            val desc = meta.str("description")
            CachedShelfMeta(
                posterUrl = poster,
                imdbRating = rating,
                overview = desc
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun searchCatalog(query: String, kind: ShelfMediaKind): List<ShelfSearchCandidate> {
        val encoded = URLEncoder.encode(query, "UTF-8").replace("+", "%20")
        val url = "$BASE_URL/catalog/${kind.cinemetaType}/top/search=$encoded.json"
        val raw = httpGet(url) ?: return emptyList()
        return try {
            val arr = JsonParser.parseString(raw).asJsonObject.getAsJsonArray("metas") ?: return emptyList()
            val out = mutableListOf<ShelfSearchCandidate>()
            for (el in arr) {
                if (!el.isJsonObject) continue
                val o = el.asJsonObject
                val title = o.str("name").trim()
                if (title.isEmpty()) continue
                val id = o.str("imdb_id").ifBlank { o.str("id") }.trim()
                val year = o.str("releaseInfo").ifBlank { o.str("year") }.trim()
                val poster = o.str("poster").ifBlank {
                    if (id.startsWith("tt")) "https://images.metahub.space/poster/medium/$id/img" else ""
                }
                val genres = mutableListOf<String>()
                val gArr = o.getAsJsonArray("genres") ?: o.getAsJsonArray("genre")
                if (gArr != null) {
                    for (g in gArr) {
                        val gs = if (g.isJsonPrimitive) g.asString.trim() else ""
                        if (gs.isNotEmpty()) genres.add(gs)
                    }
                }
                out.add(
                    ShelfSearchCandidate(
                        title = title,
                        year = year,
                        kind = kind,
                        imdbId = id,
                        posterUrl = poster,
                        genres = genres.take(3),
                        ratingHint = o.str("imdbRating"),
                        overview = o.str("description")
                    )
                )
                if (out.size >= 10) break
            }
            out
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun httpGet(url: String): String? {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", OkHttpGalxFetcher.DEFAULT_USER_AGENT)
            .header("Accept", "application/json")
            .build()
        return try {
            client.newCall(req).execute().use { res ->
                if (res.isSuccessful) res.body?.string() else null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun JsonObject.str(key: String): String {
        val el = get(key) ?: return ""
        return if (el.isJsonNull || !el.isJsonPrimitive) "" else el.asString.trim()
    }

    companion object {
        private const val BASE_URL = "https://v3-cinemeta.strem.io"
    }
}
