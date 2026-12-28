package com.samir.galxplay.engine

import com.samir.galxplay.domain.model.Episode
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.domain.model.MediaType
import com.samir.galxplay.domain.model.StreamSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

data class SmartFallbackResult(
    val sourceProviderName: String,
    val fallbackProviderId: String,
    val fallbackProviderName: String,
    val matchedMedia: MediaItem,
    val playbackTitle: String,
    val streams: List<StreamSource>,
    val episodes: List<Episode> = emptyList(),
    val matchedEpisode: Episode? = null
)

/**
 * Searches other installed JS providers when the active provider fails or returns 0 streams,
 * resolves matching movie/episode streams, and returns a ready-to-play fallback candidate.
 */
object SmartProviderFallback {

    suspend fun findWorkingFallback(
        repository: ProviderRepository,
        failedProviderId: String?,
        rawTitle: String,
        preferredType: MediaType,
        targetSeason: Int? = null,
        targetEpisodeNumber: Int? = null
    ): SmartFallbackResult? = withContext(Dispatchers.IO) {
        val allProviders = repository.listProviders()
        val failedInfo = allProviders
            .firstOrNull { it.toProviderInfo().id == failedProviderId }
            ?.toProviderInfo()
        val failedName = failedInfo?.name ?: "current provider"
        val failedIsNsfw = failedInfo?.isNsfw == true

        val backupProviders = allProviders.filter { meta ->
            val info = meta.toProviderInfo()
            info.id != failedProviderId && !info.isManga && info.isNsfw == failedIsNsfw
        }
        if (backupProviders.isEmpty()) return@withContext null

        val cleanQuery = cleanTitleForFallback(rawTitle)
        if (cleanQuery.length < 2) return@withContext null

        for (meta in backupProviders) {
            val info = meta.toProviderInfo()
            val results = runCatching {
                repository.search(info.id, cleanQuery, page = 1)
            }.getOrDefault(emptyList())
            if (results.isEmpty()) continue

            val bestCandidate = results
                .map { item ->
                    val baseScore = scoreFallbackTitle(item.title, cleanQuery)
                    val typeBonus = if (item.type == preferredType) 14 else 0
                    item to (baseScore + typeBonus)
                }
                .filter { it.second >= 55 }
                .maxByOrNull { it.second }
                ?.first ?: continue

            val details = runCatching {
                repository.loadDetails(info.id, bestCandidate.url)
            }.getOrNull()

            val resolvedMedia = details?.item ?: bestCandidate
            val resolvedEpisodes = details?.episodes.orEmpty()

            val matchedEp = if (targetSeason != null && targetEpisodeNumber != null && resolvedEpisodes.isNotEmpty()) {
                resolvedEpisodes.firstOrNull {
                    it.season == targetSeason && it.number == targetEpisodeNumber
                } ?: resolvedEpisodes.firstOrNull { it.number == targetEpisodeNumber }
            } else {
                null
            }

            val streamTargetUrl = matchedEp?.url ?: resolvedMedia.url
            val streams = runCatching {
                repository.loadStreams(info.id, streamTargetUrl)
            }.getOrDefault(emptyList())

            if (streams.isNotEmpty()) {
                val playLabel = if (matchedEp != null) {
                    "${resolvedMedia.title} · S${matchedEp.season}E${matchedEp.number} ${matchedEp.title}".trim()
                } else {
                    resolvedMedia.title
                }
                return@withContext SmartFallbackResult(
                    sourceProviderName = failedName,
                    fallbackProviderId = info.id,
                    fallbackProviderName = info.name,
                    matchedMedia = resolvedMedia,
                    playbackTitle = playLabel,
                    streams = streams,
                    episodes = resolvedEpisodes,
                    matchedEpisode = matchedEp
                )
            }
        }
        null
    }

    private fun cleanTitleForFallback(raw: String): String {
        return raw
            .substringBefore(" · ")
            .replace(Regex("""\[[^\]]*]|\([^)]*\)"""), " ")
            .replace(Regex("""\b(19|20)\d{2}\b.*$"""), "")
            .replace(Regex("""\b(1080p|720p|480p|2160p|4k|hindi|english|dual|audio|dubbed|web-?dl|bluray|hdrip)\b""", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("""[._|]+"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    private fun scoreFallbackTitle(candidateTitle: String, query: String): Int {
        val cNorm = candidateTitle.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), " ").trim()
        val qNorm = query.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), " ").trim()
        if (cNorm.isEmpty() || qNorm.isEmpty()) return 0
        if (cNorm == qNorm) return 100
        if (cNorm.startsWith(qNorm)) return 90
        if (cNorm.contains(qNorm)) return 80
        val qWords = qNorm.split(" ").filter { it.length >= 2 }
        if (qWords.isEmpty()) return 0
        val hits = qWords.count { w -> cNorm.contains(w) }
        return ((hits * 100) / qWords.size).coerceIn(0, 78)
    }
}
