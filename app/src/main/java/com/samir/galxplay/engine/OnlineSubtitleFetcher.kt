package com.samir.galxplay.engine

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit

data class OnlineSubtitleOption(
    val id: String,
    val languageCode: String,
    val languageLabel: String,
    val url: String,
    val sourceLabel: String,
    val matchBadge: String = "",
    val formatLabel: String = "SRT",
    val isExactMatch: Boolean = true
)

data class OnlineSubtitleSearchResult(
    val options: List<OnlineSubtitleOption>,
    val matchedTitle: String = "",
    val matchedYear: String = "",
    val matchedImdbId: String = "",
    val isSeries: Boolean = false,
    val season: Int? = null,
    val episode: Int? = null,
    val totalAllLanguages: Int = 0,
    val statusMessage: String = ""
)

data class DownloadedSubtitle(
    val file: File,
    val mimeType: String,
    val languageCode: String,
    val label: String
)

private data class ImdbCandidate(
    val imdbId: String,
    val title: String,
    val year: String,
    val kind: String
)

/**
 * Free, zero-API-key online subtitle searcher & downloader (Pro Engine).
 * Uses enriched IMDb ID when available + smart Cinemeta title/year scoring + multi-candidate fallback,
 * and fetches verified .srt / .vtt tracks from OpenSubtitles v3 public catalog.
 */
class OnlineSubtitleFetcher {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .callTimeout(16, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun searchSubtitles(
        rawQuery: String,
        season: Int? = null,
        episode: Int? = null,
        languageFilter: String = "all"
    ): List<OnlineSubtitleOption> {
        return searchSubtitlesDetailed(
            rawQuery = rawQuery,
            season = season,
            episode = episode,
            languageFilter = languageFilter
        ).options
    }

    suspend fun searchSubtitlesDetailed(
        rawQuery: String,
        season: Int? = null,
        episode: Int? = null,
        languageFilter: String = "all", // all, ben, eng, hin, tam, tel, jpn, kor
        isSeriesMode: Boolean? = null,  // null = auto, true = force series, false = force movie
        knownImdbId: String? = null,
        knownTitle: String? = null,
        knownYear: String? = null
    ): OnlineSubtitleSearchResult = withContext(Dispatchers.IO) {
        try {
            val parsedSE = extractSeasonEpisode(rawQuery)
            val titleSeasonHint = extractSeasonHint(rawQuery)
            val yearHint = extractYear(rawQuery).ifBlank { extractYear(knownYear.orEmpty()) }
            val cleaned = cleanTitle(rawQuery)

            if (cleaned.length < 2 && !IMDB_EXACT_REGEX.matches(knownImdbId.orEmpty().trim())) {
                return@withContext OnlineSubtitleSearchResult(
                    options = emptyList(),
                    statusMessage = "Enter at least 2 characters to search subtitles."
                )
            }

            val isSeries = when (isSeriesMode) {
                true -> true
                false -> false
                null -> (season != null && episode != null) || parsedSE != null
            }

            val effSeason = if (isSeries) {
                (season ?: parsedSE?.first ?: titleSeasonHint ?: 1).coerceAtLeast(1)
            } else {
                null
            }
            val effEpisode = if (isSeries) {
                (episode ?: parsedSE?.second ?: 1).coerceAtLeast(1)
            } else {
                null
            }

            val primaryKind = if (isSeries) "series" else "movie"
            val altKind = if (isSeries) "movie" else "series"

            val candidates = mutableListOf<ImdbCandidate>()
            val seenIds = HashSet<String>()

            fun addCandidate(cand: ImdbCandidate) {
                val id = cand.imdbId.trim()
                if (!IMDB_EXACT_REGEX.matches(id)) return
                val key = "${cand.kind}:$id"
                if (seenIds.add(key)) candidates.add(cand.copy(imdbId = id))
            }

            // 1) Prefer enriched IMDb ID directly when user hasn't switched to a different title
            val trimmedImdb = knownImdbId.orEmpty().trim()
            if (IMDB_EXACT_REGEX.matches(trimmedImdb) && shouldUseKnownImdb(cleaned, knownTitle)) {
                addCandidate(
                    ImdbCandidate(
                        imdbId = trimmedImdb,
                        title = cleanTitle(knownTitle.orEmpty()).ifBlank { cleaned },
                        year = yearHint,
                        kind = primaryKind
                    )
                )
            }

            // 2) Scored Cinemeta lookup (returns top candidates by exact title & year match)
            if (cleaned.length >= 2) {
                resolveCandidates(primaryKind, cleaned, yearHint).forEach { addCandidate(it) }
                if (isSeriesMode == null && candidates.size < 2) {
                    resolveCandidates(altKind, cleaned, yearHint).forEach { addCandidate(it) }
                }
            }

            if (candidates.isEmpty()) {
                return@withContext OnlineSubtitleSearchResult(
                    options = emptyList(),
                    isSeries = isSeries,
                    season = effSeason,
                    episode = effEpisode,
                    statusMessage = "Could not match \"$cleaned\" in IMDb catalog. Try the exact English title."
                )
            }

            var matchedCandidate: ImdbCandidate = candidates.first()
            var collected: List<OnlineSubtitleOption> = emptyList()
            var usedSeason = effSeason
            var usedEpisode = effEpisode

            // 3) Query OpenSubtitles v3 across prioritized candidates
            for (cand in candidates.take(3)) {
                val candIsSeries = cand.kind == "series" && effSeason != null && effEpisode != null
                val targetId = if (candIsSeries) {
                    "${cand.imdbId}:$effSeason:$effEpisode"
                } else {
                    cand.imdbId
                }
                val badge = if (candIsSeries) {
                    String.format(Locale.US, "S%02d · E%02d", effSeason, effEpisode)
                } else {
                    "Movie Match"
                }

                val parsed = fetchFromOpenSubtitlesV3(cand.kind, targetId, badge)
                if (parsed.isNotEmpty()) {
                    matchedCandidate = cand
                    collected = parsed
                    usedSeason = if (candIsSeries) effSeason else null
                    usedEpisode = if (candIsSeries) effEpisode else null
                    break
                }
            }

            // 4) Anime edge case: if title explicitly mentions Season N (e.g. "Season 2") while user passed S1
            if (collected.isEmpty() && isSeries && titleSeasonHint != null && titleSeasonHint != effSeason && effEpisode != null) {
                val cand = candidates.first()
                val targetId = "${cand.imdbId}:$titleSeasonHint:$effEpisode"
                val badge = String.format(Locale.US, "S%02d · E%02d", titleSeasonHint, effEpisode)
                val parsed = fetchFromOpenSubtitlesV3("series", targetId, badge)
                if (parsed.isNotEmpty()) {
                    matchedCandidate = cand
                    collected = parsed
                    usedSeason = titleSeasonHint
                    usedEpisode = effEpisode
                }
            }

            val totalAll = collected.distinctBy { it.url }.size
            val filtered = applyLanguageFilter(collected, languageFilter)
                .distinctBy { it.url }
                .sortedBy { languagePriority(it.languageCode) }
                .take(40)

            val matchTag = if (usedSeason != null && usedEpisode != null) {
                String.format(Locale.US, "S%02dE%02d", usedSeason, usedEpisode)
            } else {
                matchedCandidate.year.ifBlank { "Movie" }
            }

            val statusMessage = when {
                filtered.isNotEmpty() -> ""
                totalAll > 0 && !languageFilter.equals("all", ignoreCase = true) ->
                    "No ${prettyLanguage(languageFilter)} track for ${matchedCandidate.title} ($matchTag), but $totalAll track(s) exist in other languages. Tap All or Eng."
                else ->
                    "No subtitles found for ${matchedCandidate.title} ($matchTag). Try adjusting Season/Episode or English title."
            }

            OnlineSubtitleSearchResult(
                options = filtered,
                matchedTitle = matchedCandidate.title.ifBlank { cleaned },
                matchedYear = matchedCandidate.year,
                matchedImdbId = matchedCandidate.imdbId,
                isSeries = usedSeason != null && usedEpisode != null,
                season = usedSeason,
                episode = usedEpisode,
                totalAllLanguages = totalAll,
                statusMessage = statusMessage
            )
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            OnlineSubtitleSearchResult(
                options = emptyList(),
                statusMessage = "Subtitle search timed out. Check connection and try again."
            )
        }
    }

    suspend fun downloadSubtitle(
        option: OnlineSubtitleOption,
        cacheDir: File
    ): DownloadedSubtitle? = withContext(Dispatchers.IO) {
        val rawText = httpGet(option.url) ?: return@withContext null
        val trimmed = rawText.trimStart('\uFEFF').trim()
        if (trimmed.length < 16) return@withContext null

        // Guard against HTML error pages saved as broken .srt files
        if (trimmed.startsWith("<html", ignoreCase = true) ||
            trimmed.startsWith("<!doctype", ignoreCase = true) ||
            !trimmed.contains("-->")
        ) {
            return@withContext null
        }

        val isVtt = trimmed.startsWith("WEBVTT", ignoreCase = true) ||
            option.url.contains(".vtt", ignoreCase = true)
        val ext = if (isVtt) "vtt" else "srt"
        val mime = if (isVtt) "text/vtt" else "application/x-subrip"

        val outDir = File(cacheDir, "online_subs").apply { mkdirs() }
        outDir.listFiles()
            ?.sortedByDescending { it.lastModified() }
            ?.drop(24)
            ?.forEach { runCatching { it.delete() } }

        val safeLang = option.languageCode.replace(Regex("[^a-zA-Z0-9_-]"), "").ifBlank { "und" }
        val safeName = "sub_${System.currentTimeMillis()}_$safeLang.$ext"
        val outFile = File(outDir, safeName)
        outFile.writeText(trimmed, Charsets.UTF_8)

        val badgeSuffix = option.matchBadge.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()
        DownloadedSubtitle(
            file = outFile,
            mimeType = mime,
            languageCode = safeLang,
            label = "${option.languageLabel}$badgeSuffix"
        )
    }

    private fun fetchFromOpenSubtitlesV3(
        kind: String,
        targetId: String,
        matchBadge: String
    ): List<OnlineSubtitleOption> {
        val url = "https://opensubtitles-v3.strem.io/subtitles/$kind/$targetId.json"
        val body = httpGet(url) ?: return emptyList()
        return parseSubtitlesJson(body, matchBadge)
    }

    private fun resolveCandidates(
        kind: String,
        cleanedTitle: String,
        yearHint: String
    ): List<ImdbCandidate> {
        val encoded = URLEncoder.encode(cleanedTitle, "UTF-8").replace("+", "%20")
        val url = "https://v3-cinemeta.strem.io/catalog/$kind/top/search=$encoded.json"
        val raw = httpGet(url) ?: return emptyList()

        return try {
            val metas = JsonParser.parseString(raw).asJsonObject.getAsJsonArray("metas") ?: return emptyList()
            val targetNorm = normalizeForMatch(cleanedTitle)
            val targetTokens = targetNorm.split(" ").filter { it.length >= 2 }.toSet()
            val targetYear = extractYear(yearHint)

            val scored = mutableListOf<Pair<Int, ImdbCandidate>>()
            val limit = minOf(metas.size(), 18)

            for (i in 0 until limit) {
                val el = metas[i]
                if (!el.isJsonObject) continue
                val obj = el.asJsonObject
                val id = obj.str("imdb_id").ifBlank { obj.str("id") }
                if (!IMDB_EXACT_REGEX.matches(id)) continue

                val candName = obj.str("name")
                if (candName.isBlank()) continue
                val candNorm = normalizeForMatch(candName)
                val candYear = extractYear(obj.str("releaseInfo").ifBlank { obj.str("year") })

                var score = when {
                    candNorm == targetNorm -> 120
                    candNorm.startsWith(targetNorm) || targetNorm.startsWith(candNorm) -> 82
                    candNorm.contains(targetNorm) || targetNorm.contains(candNorm) -> 56
                    else -> {
                        val candTokens = candNorm.split(" ").filter { it.length >= 2 }.toSet()
                        val overlap = if (targetTokens.isEmpty()) 0 else targetTokens.count { it in candTokens }
                        val ratio = if (targetTokens.isEmpty()) 0.0 else overlap.toDouble() / targetTokens.size
                        when {
                            ratio >= 0.85 -> 68
                            ratio >= 0.60 -> 44
                            ratio >= 0.40 -> 22
                            else -> 0
                        }
                    }
                }
                if (score <= 0) continue

                if (targetYear.isNotBlank() && candYear.isNotBlank()) {
                    score += if (targetYear == candYear) 28 else -12
                }
                // Slight tie-breaker preference for top Cinemeta popularity rank
                score += (18 - i).coerceAtLeast(0) / 3

                scored.add(
                    score to ImdbCandidate(
                        imdbId = id,
                        title = candName,
                        year = candYear,
                        kind = kind
                    )
                )
            }

            scored
                .sortedByDescending { it.first }
                .map { it.second }
                .distinctBy { it.imdbId }
                .take(3)
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseSubtitlesJson(raw: String, matchBadge: String): List<OnlineSubtitleOption> {
        return try {
            val root = JsonParser.parseString(raw).asJsonObject
            val arr = root.getAsJsonArray("subtitles") ?: return emptyList()
            val out = mutableListOf<OnlineSubtitleOption>()
            val langCounters = HashMap<String, Int>()

            for (i in 0 until arr.size()) {
                val el = arr[i]
                if (!el.isJsonObject) continue
                val o = el.asJsonObject
                val url = o.str("url")
                if (!url.startsWith("http")) continue

                val lang = o.str("lang").lowercase(Locale.US).ifBlank { "und" }
                val id = o.str("id").ifBlank { "sub_$i" }
                val enc = o.str("SubEncoding").ifBlank { "UTF-8" }
                val countForLang = (langCounters[lang] ?: 0) + 1
                langCounters[lang] = countForLang

                val formatLabel = if (url.contains(".vtt", ignoreCase = true)) "VTT" else "SRT"
                out.add(
                    OnlineSubtitleOption(
                        id = id,
                        languageCode = lang,
                        languageLabel = prettyLanguage(lang),
                        url = url,
                        sourceLabel = "OpenSubtitles #$countForLang · $enc",
                        matchBadge = matchBadge,
                        formatLabel = formatLabel,
                        isExactMatch = true
                    )
                )
            }
            out
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun shouldUseKnownImdb(cleanedQuery: String, knownTitle: String?): Boolean {
        val knownClean = cleanTitle(knownTitle.orEmpty())
        if (knownClean.length < 2) return true
        val qNorm = normalizeForMatch(cleanedQuery)
        val kNorm = normalizeForMatch(knownClean)
        if (qNorm.isBlank() || kNorm.isBlank()) return true
        return qNorm == kNorm || qNorm.contains(kNorm) || kNorm.contains(qNorm)
    }

    private fun applyLanguageFilter(
        items: List<OnlineSubtitleOption>,
        languageFilter: String
    ): List<OnlineSubtitleOption> {
        if (languageFilter.equals("all", ignoreCase = true)) return items
        val wanted = languageFilter.lowercase(Locale.US)
        return items.filter { opt ->
            val code = opt.languageCode.lowercase(Locale.US)
            code == wanted ||
                (wanted == "eng" && (code == "en" || code.startsWith("eng"))) ||
                (wanted == "ben" && (code == "bn" || code.startsWith("ben"))) ||
                (wanted == "hin" && (code == "hi" || code.startsWith("hin"))) ||
                (wanted == "tam" && (code == "ta" || code.startsWith("tam"))) ||
                (wanted == "tel" && (code == "te" || code.startsWith("tel"))) ||
                (wanted == "jpn" && (code == "ja" || code.startsWith("jpn"))) ||
                (wanted == "kor" && (code == "ko" || code.startsWith("kor")))
        }
    }

    private fun languagePriority(code: String): Int = when (code.lowercase(Locale.US)) {
        "ben", "bn" -> 0
        "eng", "en" -> 1
        "hin", "hi" -> 2
        "tam", "ta" -> 3
        "tel", "te" -> 4
        "jpn", "ja" -> 5
        else -> 6
    }

    private fun cleanTitle(raw: String): String {
        return raw
            .replace(Regex("""[Ss]\d{1,2}\s*[·.\-_ ]?\s*[Ee]\d{1,3}.*$"""), "")
            .replace(Regex("""\bseason\s*\d+.*$""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\bpart\s*\d+\b""", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("""\b(19|20)\d{2}\b.*$"""), "")
            .replace(Regex("""\[[^\]]*]|\([^)]*\)"""), " ")
            .replace(
                Regex(
                    """\b(1080p|720p|480p|2160p|4k|web-?dl|webrip|bluray|hindi|english|tamil|telugu|bengali|dual|multi|audio|dubbed|dub|subbed|sub|hdrip|esub|uncensored|full\s*movie|watch\s*online)\b""",
                    RegexOption.IGNORE_CASE
                ),
                " "
            )
            .replace(Regex("""[._|•·–—-]+"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    private fun extractSeasonEpisode(raw: String): Pair<Int, Int>? {
        val m1 = Regex("""[Ss](\d{1,2})\s*[·.\-_ ]?\s*[Ee](\d{1,3})""").find(raw)
        if (m1 != null) {
            val s = m1.groupValues[1].toIntOrNull()
            val e = m1.groupValues[2].toIntOrNull()
            if (s != null && e != null) return s to e
        }
        val m2 = Regex("""\bseason\s*(\d{1,2})\s*episode\s*(\d{1,3})\b""", RegexOption.IGNORE_CASE).find(raw)
        if (m2 != null) {
            val s = m2.groupValues[1].toIntOrNull()
            val e = m2.groupValues[2].toIntOrNull()
            if (s != null && e != null) return s to e
        }
        return null
    }

    private fun extractSeasonHint(raw: String): Int? {
        val m = Regex("""\b(?:season|s)\s*0*(\d{1,2})\b""", RegexOption.IGNORE_CASE).find(raw) ?: return null
        return m.groupValues[1].toIntOrNull()?.takeIf { it in 1..40 }
    }

    private fun extractYear(raw: String): String {
        return Regex("""\b(19\d{2}|20\d{2})\b""").find(raw)?.value.orEmpty()
    }

    private fun normalizeForMatch(s: String): String {
        return s.lowercase(Locale.US)
            .replace(Regex("""[^a-z0-9]+"""), " ")
            .trim()
    }

    private fun prettyLanguage(code: String): String = when (code.lowercase(Locale.US)) {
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
        "por", "pt", "pob", "pb" -> "Portuguese"
        "rus", "ru" -> "Russian"
        else -> code.uppercase(Locale.US)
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

    companion object {
        private val IMDB_EXACT_REGEX = Regex("""^tt\d{6,9}$""")
    }
}
