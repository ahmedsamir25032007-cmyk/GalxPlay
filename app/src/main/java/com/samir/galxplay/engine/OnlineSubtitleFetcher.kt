package com.samir.galxplay.engine

import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class OnlineSubtitleOption(
    val id: String,
    val languageCode: String,
    val languageLabel: String,
    val url: String,
    val sourceLabel: String
)

data class DownloadedSubtitle(
    val file: File,
    val mimeType: String,
    val languageCode: String,
    val label: String
)

/**
 * Free, zero-API-key online subtitle searcher & downloader.
 * Resolves IMDb IDs via Cinemeta and fetches .srt / .vtt tracks from OpenSubtitles public catalog.
 */
class OnlineSubtitleFetcher {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .callTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun searchSubtitles(
        rawQuery: String,
        season: Int? = null,
        episode: Int? = null,
        languageFilter: String = "all" // all, eng, ben, hin
    ): List<OnlineSubtitleOption> = withContext(Dispatchers.IO) {
        val cleaned = cleanTitle(rawQuery)
        if (cleaned.length < 2) return@withContext emptyList()

        val parsedSE = extractSeasonEpisode(rawQuery)
        val effSeason = season ?: parsedSE?.first
        val effEpisode = episode ?: parsedSE?.second
        val isSeries = effSeason != null && effEpisode != null

        val imdbId = if (isSeries) {
            resolveImdbId("series", cleaned) ?: resolveImdbId("movie", cleaned)
        } else {
            resolveImdbId("movie", cleaned) ?: resolveImdbId("series", cleaned)
        } ?: return@withContext emptyList()

        val kind = if (isSeries) "series" else "movie"
        val subTargetId = if (isSeries) "$imdbId:$effSeason:$effEpisode" else imdbId

        val endpoints = listOf(
            "https://opensubtitles-v3.strem.io/subtitles/$kind/$subTargetId.json",
            "https://opensubtitles.stremio.homes/subtitles/$kind/$subTargetId.json"
        )

        val collected = mutableListOf<OnlineSubtitleOption>()
        for (url in endpoints) {
            val body = httpGet(url) ?: continue
            val parsed = parseSubtitlesJson(body)
            if (parsed.isNotEmpty()) {
                collected.addAll(parsed)
                break
            }
        }

        val filtered = if (languageFilter.equals("all", ignoreCase = true)) {
            collected
        } else {
            val wanted = languageFilter.lowercase()
            collected.filter { opt ->
                val code = opt.languageCode.lowercase()
                code == wanted ||
                    (wanted == "eng" && (code == "en" || code.startsWith("eng"))) ||
                    (wanted == "ben" && (code == "bn" || code.startsWith("ben"))) ||
                    (wanted == "hin" && (code == "hi" || code.startsWith("hin")))
            }
        }

        // Prioritize Bengali, English, Hindi at top when viewing All
        filtered
            .distinctBy { it.url }
            .sortedBy { opt ->
                when (opt.languageCode.lowercase()) {
                    "ben", "bn" -> 0
                    "eng", "en" -> 1
                    "hin", "hi" -> 2
                    else -> 3
                }
            }
            .take(35)
    }

    suspend fun downloadSubtitle(
        option: OnlineSubtitleOption,
        cacheDir: File
    ): DownloadedSubtitle? = withContext(Dispatchers.IO) {
        val rawText = httpGet(option.url) ?: return@withContext null
        val trimmed = rawText.trimStart('\uFEFF').trim()
        if (trimmed.length < 16) return@withContext null

        val isVtt = trimmed.startsWith("WEBVTT", ignoreCase = true) ||
            option.url.contains(".vtt", ignoreCase = true)
        val ext = if (isVtt) "vtt" else "srt"
        val mime = if (isVtt) "text/vtt" else "application/x-subrip"

        val outDir = File(cacheDir, "online_subs").apply { mkdirs() }
        // Keep cache tidy (max 25 recent subtitle files)
        outDir.listFiles()
            ?.sortedByDescending { it.lastModified() }
            ?.drop(24)
            ?.forEach { runCatching { it.delete() } }

        val safeName = "sub_${System.currentTimeMillis()}_${option.languageCode}.$ext"
        val outFile = File(outDir, safeName)
        outFile.writeText(trimmed, Charsets.UTF_8)

        DownloadedSubtitle(
            file = outFile,
            mimeType = mime,
            languageCode = option.languageCode,
            label = "${option.languageLabel} (Online)"
        )
    }

    private fun resolveImdbId(kind: String, cleanedTitle: String): String? {
        val encoded = URLEncoder.encode(cleanedTitle, "UTF-8").replace("+", "%20")
        val url = "https://v3-cinemeta.strem.io/catalog/$kind/top/search=$encoded.json"
        val raw = httpGet(url) ?: return null
        return try {
            val metas = JsonParser.parseString(raw).asJsonObject.getAsJsonArray("metas") ?: return null
            for (el in metas) {
                if (!el.isJsonObject) continue
                val obj = el.asJsonObject
                val id = (obj.get("imdb_id")?.takeIf { !it.isJsonNull }?.asString
                    ?: obj.get("id")?.takeIf { !it.isJsonNull }?.asString)
                    ?.trim()
                    .orEmpty()
                if (id.startsWith("tt")) return id
            }
            null
        } catch (_: Exception) {
            null
        }
    }

    private fun parseSubtitlesJson(raw: String): List<OnlineSubtitleOption> {
        return try {
            val root = JsonParser.parseString(raw).asJsonObject
            val arr = root.getAsJsonArray("subtitles") ?: return emptyList()
            val out = mutableListOf<OnlineSubtitleOption>()
            for (i in 0 until arr.size()) {
                val el = arr[i]
                if (!el.isJsonObject) continue
                val o = el.asJsonObject
                val url = o.get("url")?.takeIf { !it.isJsonNull }?.asString?.trim().orEmpty()
                if (!url.startsWith("http")) continue
                val lang = o.get("lang")?.takeIf { !it.isJsonNull }?.asString?.trim()?.lowercase().orEmpty()
                    .ifBlank { "und" }
                val id = o.get("id")?.takeIf { !it.isJsonNull }?.asString?.trim().orEmpty()
                    .ifBlank { "sub_$i" }
                out.add(
                    OnlineSubtitleOption(
                        id = id,
                        languageCode = lang,
                        languageLabel = prettyLanguage(lang),
                        url = url,
                        sourceLabel = "OpenSubtitles #${i + 1}"
                    )
                )
            }
            out
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun cleanTitle(raw: String): String {
        return raw
            .replace(Regex("""[Ss]\d{1,2}\s*[·.\-_ ]?\s*[Ee]\d{1,3}.*$"""), "")
            .replace(Regex("""\b(19|20)\d{2}\b.*$"""), "")
            .replace(Regex("""\[[^\]]*]|\([^)]*\)"""), " ")
            .replace(Regex("""\b(1080p|720p|480p|2160p|4k|web-?dl|bluray|hindi|english|dual|audio|dubbed|hdrip)\b""", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("""[._|]+"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    private fun extractSeasonEpisode(raw: String): Pair<Int, Int>? {
        val m = Regex("""[Ss](\d{1,2})\s*[·.\-_ ]?\s*[Ee](\d{1,3})""").find(raw) ?: return null
        val s = m.groupValues[1].toIntOrNull() ?: return null
        val e = m.groupValues[2].toIntOrNull() ?: return null
        return s to e
    }

    private fun prettyLanguage(code: String): String = when (code.lowercase()) {
        "eng", "en" -> "English"
        "ben", "bn" -> "Bengali (বাংলা)"
        "hin", "hi" -> "Hindi (हिन्दी)"
        "tam", "ta" -> "Tamil"
        "tel", "te" -> "Telugu"
        "mal", "ml" -> "Malayalam"
        "kor", "ko" -> "Korean"
        "jpn", "ja" -> "Japanese"
        "spa", "es" -> "Spanish"
        "fre", "fra", "fr" -> "French"
        "ger", "deu", "de" -> "German"
        "ara", "ar" -> "Arabic"
        "ind", "id" -> "Indonesian"
        "por", "pt", "pob" -> "Portuguese"
        "rus", "ru" -> "Russian"
        else -> code.uppercase()
    }

    private fun httpGet(url: String): String? {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", OkHttpGalxFetcher.DEFAULT_USER_AGENT)
            .header("Accept", "*/*")
            .build()
        return try {
            client.newCall(req).execute().use { res ->
                if (res.isSuccessful) res.body?.string() else null
            }
        } catch (_: Exception) {
            null
        }
    }
}
