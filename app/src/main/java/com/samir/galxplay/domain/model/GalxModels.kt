package com.samir.galxplay.domain.model

import java.net.URI

data class CastMember(
    val name: String,
    val role: String = "",
    val photoUrl: String = ""
)

enum class MediaType {
    MOVIE,
    SERIES
}

data class MediaItem(
    val id: String,
    val title: String,
    val url: String,
    val posterUrl: String,
    val backdropUrl: String = "",
    val type: MediaType = MediaType.MOVIE,
    val year: String = "",
    val quality: String = "HD",
    val languages: List<String> = emptyList(),
    val genres: List<String> = emptyList(),
    val rating: String = "",
    val synopsis: String = "",
    val providerId: String = "preview",
    val cast: List<String> = emptyList(),
    val castMembers: List<CastMember> = emptyList(),
    val directors: List<String> = emptyList(),
    val runtime: String = "",
    val logoUrl: String = "",
    val imdbId: String = "",
    val trailerIds: List<String> = emptyList()
)

data class HomeSection(
    val title: String,
    val items: List<MediaItem>,
    val categoryId: String = ""
)

data class Episode(
    val id: String,
    val season: Int,
    val number: Int,
    val title: String,
    val url: String,
    val thumbnailUrl: String = "",
    val overview: String = "",
    val airDate: String = ""
)

data class SubtitleTrack(
    val url: String,
    val label: String = "Subtitle",
    val language: String = "",
    val mimeType: String = ""
)

data class SkipInterval(
    val title: String,
    val fromSec: Double,
    val toSec: Double
)

data class StreamSource(
    val url: String,
    val quality: String = "Auto",
    val isHls: Boolean = false,
    val headers: Map<String, String> = emptyMap(),
    val audioLanguages: List<String> = emptyList(),
    val subtitles: List<SubtitleTrack> = emptyList(),
    val skipTimings: List<SkipInterval> = emptyList()
)

data class MangaPage(
    val index: Int,
    val imageUrl: String,
    val headers: Map<String, String> = emptyMap()
)

enum class ProviderStatus {
    READY,
    PREVIEW,
    ERROR,
    DISABLED
}

data class ProviderInfo(
    val id: String,
    val name: String,
    val version: String,
    val baseUrl: String,
    val status: ProviderStatus = ProviderStatus.READY,
    val isBuiltIn: Boolean = false,
    val isNsfw: Boolean = false,
    val posterStyle: String = "portrait",
    val contentType: String = "video",
    val iconUrl: String? = null
) {
    val isManga: Boolean
        get() = contentType.equals("manga", ignoreCase = true)
}

object UrlNormalizer {
    fun resolveProviderIconUrl(iconUrl: String?, baseUrl: String?): String? {
        val explicit = iconUrl?.trim()?.takeIf { it.startsWith("http://") || it.startsWith("https://") }
        if (explicit != null) return explicit
        val rawBase = baseUrl?.trim().orEmpty()
        if (rawBase.isBlank()) return null
        val host = try {
            URI(rawBase).host?.trim()?.lowercase()?.removePrefix("www.")
        } catch (_: Exception) {
            null
        }?.takeIf { it.contains('.') } ?: return null
        if (host == "raw.githubusercontent.com" || host == "github.com" || host == "gist.githubusercontent.com") {
            return null
        }
        return "https://www.google.com/s2/favicons?domain=$host&sz=128"
    }

    private val allowedSchemes = setOf("http", "https")

    fun resolve(baseUrl: String, rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return null
        return try {
            val base = URI(baseUrl.trim())
            val resolved = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                URI(trimmed)
            } else {
                base.resolve(trimmed)
            }
            val scheme = resolved.scheme?.lowercase() ?: return null
            if (scheme !in allowedSchemes) null else resolved.toString()
        } catch (_: Exception) {
            null
        }
    }
}
