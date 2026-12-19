package com.samir.galxplay.download

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.StreamKey
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.TrackSelectionParameters
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.offline.DownloadHelper
import com.samir.galxplay.domain.model.StreamSource
import com.samir.galxplay.engine.OkHttpGalxFetcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.URI
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.math.roundToLong

data class HlsVideoDownloadOption(
    val id: String,
    val tier: Int,
    val label: String,
    val qualityName: String,
    val width: Int,
    val height: Int,
    val bitrateBps: Int,
    val detail: String,
    val streamKeys: List<StreamKey>
)

data class HlsAudioDownloadOption(
    val id: String,
    val label: String,
    val language: String,
    val channelTag: String,
    val bitrateBps: Int,
    val isDefault: Boolean,
    val streamKeys: List<StreamKey>
)

data class HlsDownloadInspection(
    val videoOptions: List<HlsVideoDownloadOption>,
    val audioOptions: List<HlsAudioDownloadOption>,
    val subtitleStreamKeys: List<StreamKey>,
    val durationSeconds: Long
) {
    fun estimateBytes(video: HlsVideoDownloadOption, selectedAudios: List<HlsAudioDownloadOption>): Long {
        if (durationSeconds <= 0L) return -1L
        val videoBps = video.bitrateBps.takeIf { it > 0 } ?: fallbackVideoBitrate(video.tier)
        val audioBps = if (audioOptions.isEmpty()) {
            0L
        } else {
            val chosen = selectedAudios.ifEmpty { listOfNotNull(audioOptions.firstOrNull()) }
            chosen.sumOf { (it.bitrateBps.takeIf { b -> b > 0 } ?: 128_000).toLong() }
        }
        val totalBps = videoBps.toLong() + audioBps
        return ((totalBps / 8.0) * durationSeconds.toDouble()).roundToLong()
    }

    private fun fallbackVideoBitrate(tier: Int): Int = when (tier) {
        2160 -> 8_000_000
        1440 -> 4_500_000
        1080 -> 2_600_000
        720 -> 1_300_000
        480 -> 650_000
        else -> 400_000
    }
}

@OptIn(UnstableApi::class)
object HlsDownloadInspector {

    private val durationClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(6, TimeUnit.SECONDS)
            .callTimeout(7, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    suspend fun inspect(
        context: Context,
        stream: StreamSource,
        runtimeHint: String
    ): HlsDownloadInspection? {
        val appContext = context.applicationContext
        val dataSourceFactory = GalxDownloadEngine.getInstance(appContext)
            .prepareHeadersAndGetDataSourceFactory(stream)

        val probeResult = withTimeoutOrNull(11_000L) {
            prepareAndExtractTracks(appContext, stream, dataSourceFactory)
        } ?: return null

        val exactDurationSec = withContext(Dispatchers.IO) {
            probeHlsDurationSeconds(stream)
        }
        val hintDurationSec = parseRuntimeHintSeconds(runtimeHint)
        val finalDurationSec = when {
            exactDurationSec > 30L -> exactDurationSec
            hintDurationSec > 30L -> hintDurationSec
            else -> 0L
        }

        return probeResult.copy(durationSeconds = finalDurationSec)
    }

    private suspend fun prepareAndExtractTracks(
        appContext: Context,
        stream: StreamSource,
        dataSourceFactory: androidx.media3.datasource.DataSource.Factory
    ): HlsDownloadInspection? = withContext(Dispatchers.Main.immediate) {
        suspendCancellableCoroutine { cont ->
            val mediaItem = MediaItem.Builder()
                .setUri(Uri.parse(stream.url))
                .setMimeType(MimeTypes.APPLICATION_M3U8)
                .build()

            val renderersFactory = DefaultRenderersFactory(appContext)
                .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_ON)
                .setEnableDecoderFallback(true)

            val helper = try {
                DownloadHelper.forMediaItem(
                    appContext,
                    mediaItem,
                    renderersFactory,
                    dataSourceFactory
                )
            } catch (_: Exception) {
                if (cont.isActive) cont.resume(null)
                return@suspendCancellableCoroutine
            }

            cont.invokeOnCancellation {
                runCatching { helper.release() }
            }

            helper.prepare(object : DownloadHelper.Callback {
                override fun onPrepared(preparedHelper: DownloadHelper) {
                    val result = try {
                        extractOptionsFromHelper(appContext, preparedHelper)
                    } catch (_: Exception) {
                        null
                    } finally {
                        runCatching { preparedHelper.release() }
                    }
                    if (cont.isActive) cont.resume(result)
                }

                override fun onPrepareError(preparedHelper: DownloadHelper, e: IOException) {
                    runCatching { preparedHelper.release() }
                    if (cont.isActive) cont.resume(null)
                }
            })
        }
    }

    private fun extractOptionsFromHelper(
        appContext: Context,
        helper: DownloadHelper
    ): HlsDownloadInspection? {
        if (helper.periodCount <= 0) return null
        val tracks = helper.getTracks(0)
        val baseParams = TrackSelectionParameters.Builder(appContext)
            .setMaxVideoSize(Int.MAX_VALUE, Int.MAX_VALUE)
            .build()

        val videoByTier = linkedMapOf<Int, HlsVideoDownloadOption>()
        val audioList = mutableListOf<HlsAudioDownloadOption>()
        val subtitleKeys = linkedSetOf<StreamKey>()
        var audioCounter = 1

        tracks.groups.forEachIndexed { groupIndex, group ->
            when (group.type) {
                C.TRACK_TYPE_VIDEO -> {
                    for (trackIndex in 0 until group.length) {
                        val fmt = group.getTrackFormat(trackIndex)
                        val w = fmt.width.coerceAtLeast(0)
                        val h = fmt.height.coerceAtLeast(0)
                        if (w <= 0 && h <= 0) continue

                        val keys = extractKeysForSingleTrack(
                            helper = helper,
                            baseParams = baseParams,
                            trackType = C.TRACK_TYPE_VIDEO,
                            mediaTrackGroup = group.mediaTrackGroup,
                            trackIndex = trackIndex
                        )
                        if (keys.isEmpty()) continue

                        val tier = resolveQualityTier(w, h)
                        val effBitrate = estimateEffectiveBitrate(fmt)
                        val opt = HlsVideoDownloadOption(
                            id = "v_${groupIndex}_${trackIndex}",
                            tier = tier,
                            label = formatResolutionLabel(tier, h),
                            qualityName = formatQualityTitle(tier),
                            width = w,
                            height = h,
                            bitrateBps = effBitrate,
                            detail = buildVideoDetail(fmt, effBitrate),
                            streamKeys = keys
                        )
                        val existing = videoByTier[tier]
                        if (existing == null || effBitrate > existing.bitrateBps) {
                            videoByTier[tier] = opt
                        }
                    }
                }

                C.TRACK_TYPE_AUDIO -> {
                    for (trackIndex in 0 until group.length) {
                        val fmt = group.getTrackFormat(trackIndex)
                        val keys = extractKeysForSingleTrack(
                            helper = helper,
                            baseParams = baseParams,
                            trackType = C.TRACK_TYPE_AUDIO,
                            mediaTrackGroup = group.mediaTrackGroup,
                            trackIndex = trackIndex
                        )
                        if (keys.isEmpty()) continue

                        val langName = resolveLanguageName(fmt.language)
                        val rawLabel = fmt.label?.trim().orEmpty()
                        val displayLabel = when {
                            rawLabel.isNotBlank() -> rawLabel
                            langName.isNotBlank() -> langName
                            else -> "Audio $audioCounter"
                        }
                        val channelTag = when (fmt.channelCount) {
                            1 -> "Mono"
                            2 -> "2.0"
                            6 -> "5.1"
                            8 -> "7.1"
                            else -> ""
                        }
                        val fullLabel = if (channelTag.isNotBlank() && !displayLabel.contains(channelTag, ignoreCase = true)) {
                            "$displayLabel ($channelTag)"
                        } else {
                            displayLabel
                        }
                        val isDef = (fmt.selectionFlags and C.SELECTION_FLAG_DEFAULT) != 0
                        audioList.add(
                            HlsAudioDownloadOption(
                                id = "a_${groupIndex}_${trackIndex}",
                                label = fullLabel,
                                language = langName.ifBlank { displayLabel },
                                channelTag = channelTag,
                                bitrateBps = estimateEffectiveBitrate(fmt),
                                isDefault = isDef,
                                streamKeys = keys
                            )
                        )
                        audioCounter++
                    }
                }

                C.TRACK_TYPE_TEXT -> {
                    for (trackIndex in 0 until minOf(group.length, 4)) {
                        val keys = extractKeysForSingleTrack(
                            helper = helper,
                            baseParams = baseParams,
                            trackType = C.TRACK_TYPE_TEXT,
                            mediaTrackGroup = group.mediaTrackGroup,
                            trackIndex = trackIndex
                        )
                        subtitleKeys.addAll(keys)
                    }
                }
            }
        }

        val sortedVideos = videoByTier.entries
            .sortedByDescending { it.key }
            .map { it.value }

        val dedupAudios = audioList.distinctBy { "${it.label.lowercase(Locale.US)}:${it.streamKeys}" }

        return HlsDownloadInspection(
            videoOptions = sortedVideos,
            audioOptions = dedupAudios,
            subtitleStreamKeys = subtitleKeys.toList(),
            durationSeconds = 0L
        )
    }

    private fun extractKeysForSingleTrack(
        helper: DownloadHelper,
        baseParams: TrackSelectionParameters,
        trackType: Int,
        mediaTrackGroup: androidx.media3.common.TrackGroup,
        trackIndex: Int
    ): List<StreamKey> {
        helper.clearTrackSelections(0)
        val params = baseParams.buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, trackType != C.TRACK_TYPE_VIDEO)
            .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, trackType != C.TRACK_TYPE_AUDIO)
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, trackType != C.TRACK_TYPE_TEXT)
            .clearOverrides()
            .addOverride(TrackSelectionOverride(mediaTrackGroup, trackIndex))
            .build()
        helper.addTrackSelection(0, params)
        return helper.getDownloadRequest("probe", null).streamKeys
    }

    private fun probeHlsDurationSeconds(stream: StreamSource): Long {
        val masterBody = fetchText(stream.url, stream.headers) ?: return 0L
        val directSum = sumExtInfSeconds(masterBody)
        if (directSum > 30L) return directSum

        val variantUri = extractFirstVariantUri(masterBody, stream.url) ?: return 0L
        val mediaBody = fetchText(variantUri, stream.headers) ?: return 0L
        return sumExtInfSeconds(mediaBody)
    }

    private fun fetchText(url: String, headers: Map<String, String>): String? {
        val reqBuilder = Request.Builder()
            .url(url)
            .header("User-Agent", OkHttpGalxFetcher.DEFAULT_USER_AGENT)
        for ((k, v) in headers) {
            if (k.isNotBlank() && !k.equals("Host", ignoreCase = true)) {
                reqBuilder.header(k, v)
            }
        }
        return try {
            durationClient.newCall(reqBuilder.build()).execute().use { res ->
                if (!res.isSuccessful) return null
                res.body?.string()
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun extractFirstVariantUri(masterText: String, masterUrl: String): String? {
        val lines = masterText.lineSequence().map { it.trim() }.toList()
        var expectUri = false
        for (line in lines) {
            if (line.startsWith("#EXT-X-STREAM-INF", ignoreCase = true)) {
                expectUri = true
                continue
            }
            if (expectUri && line.isNotEmpty() && !line.startsWith("#")) {
                return resolveRelativeUrl(masterUrl, line)
            }
        }
        return null
    }

    private fun resolveRelativeUrl(baseUrl: String, relative: String): String? {
        return try {
            if (relative.startsWith("http://") || relative.startsWith("https://")) {
                relative
            } else {
                URI(baseUrl).resolve(relative).toString()
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun sumExtInfSeconds(playlistText: String): Long {
        var total = 0.0
        val regex = Regex("""#EXTINF:([0-9]+(?:\.[0-9]+)?)""")
        for (match in regex.findAll(playlistText)) {
            total += match.groupValues[1].toDoubleOrNull() ?: 0.0
        }
        return total.roundToLong()
    }

    private fun parseRuntimeHintSeconds(hint: String): Long {
        val trimmed = hint.trim()
        if (trimmed.isEmpty()) return 0L
        val hrMatch = Regex("""(\d+)\s*h""", RegexOption.IGNORE_CASE).find(trimmed)
        val minMatch = Regex("""(\d+)\s*m""", RegexOption.IGNORE_CASE).find(trimmed)
        if (hrMatch != null || minMatch != null) {
            val hrs = hrMatch?.groupValues?.get(1)?.toLongOrNull() ?: 0L
            val mins = minMatch?.groupValues?.get(1)?.toLongOrNull() ?: 0L
            val totalMin = hrs * 60L + mins
            if (totalMin > 0L) return totalMin * 60L
        }
        val plainNum = Regex("""(\d+)""").find(trimmed)?.groupValues?.get(1)?.toLongOrNull() ?: 0L
        return if (plainNum in 5L..400L) plainNum * 60L else 0L
    }

    private fun estimateEffectiveBitrate(format: Format): Int {
        return when {
            format.averageBitrate > 0 -> format.averageBitrate
            format.peakBitrate > 0 -> (format.peakBitrate * 0.74).toInt()
            format.bitrate > 0 -> (format.bitrate * 0.78).toInt()
            else -> 0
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

    private fun formatResolutionLabel(tier: Int, height: Int): String = when (tier) {
        2160 -> "4K"
        1440 -> "1440p"
        1080 -> "1080p"
        720 -> "720p"
        480 -> "480p"
        360 -> "360p"
        else -> if (height > 0) "${height}p" else "SD"
    }

    private fun formatQualityTitle(tier: Int): String = when (tier) {
        2160 -> "Ultra HD"
        1440 -> "Quad HD"
        1080 -> "Full HD"
        720 -> "HD"
        480 -> "Standard"
        else -> "Data Saver"
    }

    private fun buildVideoDetail(format: Format, effBitrate: Int): String {
        val parts = mutableListOf<String>()
        if (format.width > 0 && format.height > 0) {
            parts.add("${format.width}×${format.height}")
        }
        val showBps = if (format.bitrate > 0) format.bitrate else effBitrate
        if (showBps > 0) {
            val mbps = showBps / 1_000_000.0
            parts.add(
                if (mbps >= 1.0) String.format(Locale.US, "%.1f Mbps", mbps)
                else "${showBps / 1000} kbps"
            )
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
}
