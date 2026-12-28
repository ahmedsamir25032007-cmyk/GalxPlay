package com.samir.galxplay.data

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.samir.galxplay.engine.GalxDnsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

data class AniListRecommendation(
    val title: String,
    val coverUrl: String,
    val scoreOutOfTen: String?
)

data class AniListMangaInfo(
    val title: String,
    val scoreOutOfTen: String?,
    val status: String?,
    val chapters: Int?,
    val volumes: Int?,
    val description: String?,
    val recommendations: List<AniListRecommendation>,
    val genres: List<String> = emptyList()
)

object AniListMangaEnricher {
    private const val ENDPOINT = "https://graphql.anilist.co"
    private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
    private val cache = ConcurrentHashMap<String, AniListMangaInfo>()

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .dns(GalxDnsManager.dns)
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    suspend fun fetchByTitle(rawTitle: String): AniListMangaInfo? = withContext(Dispatchers.IO) {
        val cleanTitle = rawTitle.trim()
        if (cleanTitle.length < 2) return@withContext null
        val cacheKey = cleanTitle.lowercase()
        cache[cacheKey]?.let { return@withContext it }

        val query = """
            query (${'$'}search: String) {
              Media(search: ${'$'}search, type: MANGA) {
                title { english romaji }
                averageScore
                status
                chapters
                volumes
                genres
                description(asHtml: false)
                recommendations(perPage: 8, sort: RATING_DESC) {
                  nodes {
                    mediaRecommendation {
                      title { english romaji }
                      coverImage { large medium }
                      averageScore
                    }
                  }
                }
              }
            }
        """.trimIndent()

        val payload = JsonObject().apply {
            addProperty("query", query)
            add("variables", JsonObject().apply { addProperty("search", cleanTitle) })
        }

        val req = Request.Builder()
            .url(ENDPOINT)
            .post(payload.toString().toRequestBody(JSON_MEDIA))
            .header("Accept", "application/json")
            .header("User-Agent", "GalxPlay-Android")
            .build()

        val parsed = runCatching {
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val body = resp.body?.string().orEmpty()
                parseResponse(body)
            }
        }.getOrNull()

        if (parsed != null) {
            cache[cacheKey] = parsed
        }
        parsed
    }

    internal fun parseResponse(jsonText: String): AniListMangaInfo? {
        if (jsonText.isBlank()) return null
        val root = runCatching { JsonParser.parseString(jsonText).asJsonObject }.getOrNull() ?: return null
        val media = root.getAsJsonObject("data")?.getAsJsonObject("Media") ?: return null

        val titleObj = media.getAsJsonObject("title")
        val bestTitle = titleObj?.strOrNull("english") ?: titleObj?.strOrNull("romaji") ?: return null
        val avgScore = media.intOrNull("averageScore")?.takeIf { it > 0 }
        val scoreStr = avgScore?.let { String.format("%.1f", it / 10.0) }
        val status = media.strOrNull("status")?.replace('_', ' ')?.lowercase()?.replaceFirstChar { it.uppercase() }
        val chapters = media.intOrNull("chapters")?.takeIf { it > 0 }
        val volumes = media.intOrNull("volumes")?.takeIf { it > 0 }
        val desc = media.strOrNull("description")
            ?.let { decodeHtmlEntities(it) }
            ?.takeIf { it.isNotEmpty() }
        val genresList = mutableListOf<String>()
        media.getAsJsonArray("genres")?.forEach { gEl ->
            if (gEl != null && !gEl.isJsonNull) {
                runCatching { gEl.asString.trim() }.getOrNull()
                    ?.takeIf { it.isNotEmpty() }
                    ?.let { genresList.add(it) }
            }
        }

        val recs = mutableListOf<AniListRecommendation>()
        val nodes = media.getAsJsonObject("recommendations")?.getAsJsonArray("nodes")
        if (nodes != null) {
            for (el in nodes) {
                val recObj = el.takeIf { it.isJsonObject }?.asJsonObject
                    ?.getAsJsonObject("mediaRecommendation") ?: continue
                val rTitleObj = recObj.getAsJsonObject("title")
                val rTitle = rTitleObj?.strOrNull("english") ?: rTitleObj?.strOrNull("romaji") ?: continue
                val coverObj = recObj.getAsJsonObject("coverImage")
                val coverUrl = coverObj?.strOrNull("large") ?: coverObj?.strOrNull("medium") ?: ""
                val rScore = recObj.intOrNull("averageScore")?.takeIf { it > 0 }
                    ?.let { String.format("%.1f", it / 10.0) }
                recs.add(AniListRecommendation(title = rTitle, coverUrl = coverUrl, scoreOutOfTen = rScore))
            }
        }

        return AniListMangaInfo(
            title = bestTitle,
            scoreOutOfTen = scoreStr,
            status = status,
            chapters = chapters,
            volumes = volumes,
            description = desc,
            recommendations = recs,
            genres = genresList.distinct()
        )
    }

    private fun JsonObject.strOrNull(key: String): String? {
        val el = get(key) ?: return null
        if (el.isJsonNull) return null
        return runCatching { el.asString.trim().takeIf { it.isNotEmpty() } }.getOrNull()
    }

    private fun JsonObject.intOrNull(key: String): Int? {
        val el = get(key) ?: return null
        if (el.isJsonNull) return null
        return runCatching { el.asInt }.getOrNull()
    }

    internal fun decodeHtmlEntities(raw: String): String {
        if (raw.isBlank()) return ""
        var text = raw
            .replace(Regex("""<br\s*/?>""", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("""<[^>]+>"""), " ")
        text = Regex("""&#x([0-9a-fA-F]+);""").replace(text) { m ->
            val cp = m.groupValues[1].toIntOrNull(16)
            if (cp != null && cp in 32..0x10FFFF) String(Character.toChars(cp)) else m.value
        }
        text = Regex("""&#(\d+);""").replace(text) { m ->
            val cp = m.groupValues[1].toIntOrNull()
            if (cp != null && cp in 32..0x10FFFF) String(Character.toChars(cp)) else m.value
        }
        return text
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&nbsp;", " ")
            .replace("&mdash;", "—")
            .replace("&ndash;", "–")
            .replace("&hellip;", "...")
            .replace(Regex("""[ \t]+"""), " ")
            .replace(Regex("""\n{3,}"""), "\n\n")
            .trim()
    }
}
