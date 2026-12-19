package com.samir.galxplay.ui.player

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.PlaybackException
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.Locale

data class MediaTrackOption(
    val groupIndex: Int,
    val trackIndex: Int,
    val label: String,
    val language: String,
    val detail: String,
    val isSelected: Boolean
)

data class VideoQualityOption(
    val groupIndex: Int,
    val trackIndex: Int,
    val height: Int,
    val width: Int,
    val bitrate: Int,
    val label: String,
    val detail: String,
    val isSelected: Boolean
)

@OptIn(UnstableApi::class)
object PlayerTrackManager {

    fun extractVideoQualities(tracks: Tracks): List<VideoQualityOption> {
        val byTier = linkedMapOf<Int, VideoQualityOption>()
        tracks.groups.forEachIndexed { groupIndex, group ->
            if (group.type != C.TRACK_TYPE_VIDEO) return@forEachIndexed
            for (trackIndex in 0 until group.length) {
                if (!group.isTrackSupported(trackIndex)) continue
                val format = group.getTrackFormat(trackIndex)
                val height = format.height
                val width = format.width.coerceAtLeast(0)
                if (height <= 0 && width <= 0) continue
                val bitrate = format.bitrate.coerceAtLeast(0)
                val selected = group.isTrackSelected(trackIndex)
                val tier = resolveQualityTier(width, height)
                val option = VideoQualityOption(
                    groupIndex = groupIndex,
                    trackIndex = trackIndex,
                    height = height.coerceAtLeast(0),
                    width = width,
                    bitrate = bitrate,
                    label = formatResolutionLabel(width, height),
                    detail = buildVideoDetail(format),
                    isSelected = selected
                )
                val existing = byTier[tier]
                if (existing == null || selected || (!existing.isSelected && bitrate > existing.bitrate)) {
                    byTier[tier] = option
                }
            }
        }
        return byTier.entries
            .sortedByDescending { it.key }
            .map { it.value }
    }

    fun isAutoVideoQuality(player: ExoPlayer): Boolean {
        return player.trackSelectionParameters.overrides.values.none { it.type == C.TRACK_TYPE_VIDEO }
    }

    fun selectVideoQuality(player: ExoPlayer, option: VideoQualityOption?) {
        val builder = player.trackSelectionParameters
            .buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
        if (option != null) {
            val group = player.currentTracks.groups.getOrNull(option.groupIndex) ?: return
            if (group.type != C.TRACK_TYPE_VIDEO) return
            val override = TrackSelectionOverride(group.mediaTrackGroup, option.trackIndex)
            builder.addOverride(override)
        }
        player.trackSelectionParameters = builder.build()
    }

    fun resolveActiveQualityBadge(tracks: Tracks, isAuto: Boolean, fallback: String): String {
        val active = extractVideoQualities(tracks).firstOrNull { it.isSelected }
        if (active != null) {
            return if (isAuto) "Auto · ${active.label}" else active.label
        }
        return fallback
            .replace(Regex("\\s*\\([^)]*\\)"), "")
            .trim()
            .ifBlank { "Auto" }
    }

    fun extractAudioTracks(tracks: Tracks): List<MediaTrackOption> {
        val result = mutableListOf<MediaTrackOption>()
        var counter = 1
        tracks.groups.forEachIndexed { groupIndex, group ->
            if (group.type != C.TRACK_TYPE_AUDIO) return@forEachIndexed
            for (trackIndex in 0 until group.length) {
                if (!group.isTrackSupported(trackIndex)) continue
                val format = group.getTrackFormat(trackIndex)
                val langName = resolveLanguageName(format.language)
                val title = format.label?.takeIf { it.isNotBlank() }
                    ?: langName.ifBlank { "Audio Track $counter" }
                val detail = buildAudioDetail(format)
                result.add(
                    MediaTrackOption(
                        groupIndex = groupIndex,
                        trackIndex = trackIndex,
                        label = title,
                        language = format.language?.uppercase(Locale.ENGLISH).orEmpty(),
                        detail = detail,
                        isSelected = group.isTrackSelected(trackIndex)
                    )
                )
                counter++
            }
        }
        return result
    }

    fun extractSubtitleTracks(tracks: Tracks): List<MediaTrackOption> {
        val result = mutableListOf<MediaTrackOption>()
        var counter = 1
        tracks.groups.forEachIndexed { groupIndex, group ->
            if (group.type != C.TRACK_TYPE_TEXT) return@forEachIndexed
            for (trackIndex in 0 until group.length) {
                if (!group.isTrackSupported(trackIndex)) continue
                val format = group.getTrackFormat(trackIndex)
                val langName = resolveLanguageName(format.language)
                val title = format.label?.takeIf { it.isNotBlank() }
                    ?: langName.ifBlank { "Subtitle $counter" }
                val mimeTag = format.sampleMimeType
                    ?.substringAfterLast('/')
                    ?.uppercase(Locale.ENGLISH)
                    .orEmpty()
                result.add(
                    MediaTrackOption(
                        groupIndex = groupIndex,
                        trackIndex = trackIndex,
                        label = title,
                        language = format.language?.uppercase(Locale.ENGLISH).orEmpty(),
                        detail = mimeTag,
                        isSelected = group.isTrackSelected(trackIndex)
                    )
                )
                counter++
            }
        }
        return result
    }

    fun selectAudioTrack(player: ExoPlayer, option: MediaTrackOption) {
        val group = player.currentTracks.groups.getOrNull(option.groupIndex) ?: return
        if (group.type != C.TRACK_TYPE_AUDIO) return
        val override = TrackSelectionOverride(group.mediaTrackGroup, option.trackIndex)
        val params = player.trackSelectionParameters
            .buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_AUDIO)
            .addOverride(override)
            .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, false)
            .build()
        player.trackSelectionParameters = params
    }

    fun selectSubtitleTrack(player: ExoPlayer, option: MediaTrackOption?) {
        val builder = player.trackSelectionParameters
            .buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
        if (option == null) {
            builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
        } else {
            val group = player.currentTracks.groups.getOrNull(option.groupIndex) ?: return
            if (group.type != C.TRACK_TYPE_TEXT) return
            val override = TrackSelectionOverride(group.mediaTrackGroup, option.trackIndex)
            builder.addOverride(override)
            builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
        }
        player.trackSelectionParameters = builder.build()
    }

    fun formatDetailedError(error: PlaybackException): String {
        var cause: Throwable? = error.cause
        var depth = 0
        while (cause != null && depth < 6) {
            when (cause) {
                is HttpDataSource.InvalidResponseCodeException -> {
                    return "HTTP ${cause.responseCode}: Server blocked or expired stream link"
                }
                is UnknownHostException -> {
                    return "Host unreachable (DNS or ISP blocked this stream domain)"
                }
                is SocketTimeoutException -> {
                    return "Connection timed out while loading stream"
                }
            }
            cause = cause.cause
            depth++
        }
        val rootMsg = error.cause?.localizedMessage?.takeIf { it.isNotBlank() }
        return if (rootMsg != null) {
            "${error.errorCodeName}: $rootMsg"
        } else {
            error.localizedMessage ?: "Playback failed (${error.errorCodeName})"
        }
    }

    private fun resolveQualityTier(width: Int, height: Int): Int = when {
        width >= 3400 || height >= 1950 -> 2160
        width >= 2300 || height >= 1320 -> 1440
        width >= 1750 || height >= 960 -> 1080
        width >= 1150 || height >= 640 -> 720
        width >= 760 || height >= 430 -> 480
        width >= 560 || height >= 320 -> 360
        else -> height.coerceAtLeast(1)
    }

    private fun formatResolutionLabel(width: Int, height: Int): String = when (resolveQualityTier(width, height)) {
        2160 -> "4K"
        1440 -> "1440p"
        1080 -> "1080p"
        720 -> "720p"
        480 -> "480p"
        360 -> "360p"
        else -> if (height > 0) "${height}p" else "SD"
    }

    private fun buildVideoDetail(format: Format): String {
        val parts = mutableListOf<String>()
        if (format.width > 0 && format.height > 0) {
            parts.add("${format.width}×${format.height}")
        }
        if (format.bitrate > 0) {
            val mbps = format.bitrate / 1_000_000.0
            parts.add(
                if (mbps >= 1.0) String.format(Locale.US, "%.1f Mbps", mbps)
                else "${format.bitrate / 1000} kbps"
            )
        }
        if (format.frameRate > 0f && format.frameRate <= 120f) {
            parts.add("${format.frameRate.toInt()} fps")
        }
        return parts.joinToString(" · ")
    }

    private fun resolveLanguageName(code: String?): String {
        val clean = code?.trim()?.takeIf { it.isNotEmpty() && !it.equals("und", ignoreCase = true) }
            ?: return ""
        return try {
            val locale = Locale.forLanguageTag(clean)
            locale.getDisplayLanguage(Locale.ENGLISH).replaceFirstChar { it.uppercase() }
        } catch (_: Exception) {
            clean.uppercase(Locale.ENGLISH)
        }
    }

    private fun buildAudioDetail(format: Format): String {
        val parts = mutableListOf<String>()
        if (format.channelCount > 0) {
            parts.add(
                when (format.channelCount) {
                    1 -> "Mono"
                    2 -> "Stereo"
                    6 -> "5.1"
                    8 -> "7.1"
                    else -> "${format.channelCount}ch"
                }
            )
        }
        if (format.bitrate > 0) {
            parts.add("${format.bitrate / 1000} kbps")
        }
        return parts.joinToString(" · ")
    }
}
