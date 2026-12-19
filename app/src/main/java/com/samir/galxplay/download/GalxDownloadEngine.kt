package com.samir.galxplay.download

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.MimeTypes
import androidx.media3.common.StreamKey
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.TransferListener
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.NoOpCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.DownloadService
import com.samir.galxplay.domain.model.Episode
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.domain.model.StreamSource
import com.samir.galxplay.engine.OkHttpGalxFetcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

data class DownloadUiItem(
    val record: DownloadRecord,
    val state: Int,
    val percentDownloaded: Float,
    val bytesDownloaded: Long,
    val contentLength: Long,
    val failureReason: Int,
    val bytesPerSecond: Long = 0L,
    val estimatedTotalBytes: Long = -1L,
    val etaSeconds: Long = -1L
) {
    val isCompleted: Boolean get() = state == Download.STATE_COMPLETED
    val isPaused: Boolean get() = state == Download.STATE_STOPPED
    val isFailed: Boolean get() = state == Download.STATE_FAILED
    val isActive: Boolean get() = state == Download.STATE_DOWNLOADING || state == Download.STATE_QUEUED
}

@OptIn(UnstableApi::class)
class GalxDownloadEngine private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val databaseProvider = StandaloneDatabaseProvider(appContext)
    private val downloadDir = File(appContext.getExternalFilesDir(null) ?: appContext.filesDir, "galx_downloads")
        .apply { mkdirs() }

    private val downloadCache: SimpleCache by lazy {
        SimpleCache(downloadDir, NoOpCacheEvictor(), databaseProvider)
    }

    private val metadataStore = DownloadMetadataStore(
        File(appContext.filesDir, "galx_downloads_meta.json")
    )

    private val hostHeaders = ConcurrentHashMap<String, Map<String, String>>()

    private fun registerStreamHeaders(stream: StreamSource) {
        if (stream.headers.isEmpty()) return
        val host = try {
            Uri.parse(stream.url).host?.lowercase()?.takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        } ?: return
        hostHeaders[host] = stream.headers
    }

    private val baseHttpDataSourceFactory: DefaultHttpDataSource.Factory by lazy {
        DefaultHttpDataSource.Factory()
            .setUserAgent(OkHttpGalxFetcher.DEFAULT_USER_AGENT)
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(30_000)
    }

    private val httpDataSourceFactory: DataSource.Factory by lazy {
        DataSource.Factory {
            HeaderInjectingDataSource(
                upstream = baseHttpDataSourceFactory.createDataSource(),
                hostHeaders = hostHeaders
            )
        }
    }

    val downloadManager: DownloadManager by lazy {
        DownloadManager(
            appContext,
            databaseProvider,
            downloadCache,
            httpDataSourceFactory,
            Executors.newFixedThreadPool(2)
        ).apply {
            maxParallelDownloads = 2
        }
    }

    private val _items = MutableStateFlow<List<DownloadUiItem>>(emptyList())
    val items: StateFlow<List<DownloadUiItem>> = _items.asStateFlow()

    private data class SpeedSample(
        val bytes: Long,
        val timestampMs: Long,
        val smoothedBps: Double
    )

    private val speedSamples = ConcurrentHashMap<String, SpeedSample>()
    private val downloadedStreamKeys = ConcurrentHashMap<String, List<StreamKey>>()
    private val initialEstimatedBytesMap = ConcurrentHashMap<String, Long>()
    private var pollJob: Job? = null

    init {
        downloadManager.addListener(object : DownloadManager.Listener {
            override fun onDownloadChanged(
                downloadManager: DownloadManager,
                download: Download,
                finalException: Exception?
            ) {
                refreshSnapshot()
            }

            override fun onDownloadRemoved(
                downloadManager: DownloadManager,
                download: Download
            ) {
                metadataStore.remove(download.request.id)
                refreshSnapshot()
            }
        })
        metadataStore.listAll().forEach { registerStreamHeaders(it.stream) }
        refreshSnapshot()
        startPolling()
    }

    private fun startPolling() {
        pollJob?.cancel()
        pollJob = scope.launch {
            while (isActive) {
                refreshSnapshot()
                delay(900L)
            }
        }
    }

    fun refreshSnapshot() {
        val index = downloadManager.downloadIndex
        val downloads = linkedMapOf<String, Download>()
        try {
            val cursor = index.getDownloads()
            cursor.use {
                while (it.moveToNext()) {
                    val d = it.download
                    downloads[d.request.id] = d
                }
            }
        } catch (_: Exception) {
        }

        val nowMs = System.currentTimeMillis()
        val records = metadataStore.listAll()
        val activeIds = HashSet<String>()
        val uiList = mutableListOf<DownloadUiItem>()
        for (rec in records) {
            val d = downloads[rec.downloadId] ?: continue
            activeIds.add(rec.downloadId)
            val pct = when {
                d.state == Download.STATE_COMPLETED -> 100f
                d.percentDownloaded in 0f..100f -> d.percentDownloaded
                else -> 0f
            }

            val bytesNow = d.bytesDownloaded.coerceAtLeast(0L)
            val bps: Long = if (d.state == Download.STATE_DOWNLOADING) {
                val prev = speedSamples[rec.downloadId]
                if (prev == null) {
                    speedSamples[rec.downloadId] = SpeedSample(bytesNow, nowMs, 0.0)
                    0L
                } else {
                    val elapsedMs = nowMs - prev.timestampMs
                    if (elapsedMs >= 450L) {
                        val deltaBytes = (bytesNow - prev.bytes).coerceAtLeast(0L)
                        val instantBps = (deltaBytes * 1000.0) / elapsedMs.toDouble()
                        val smoothed = if (prev.smoothedBps <= 1.0) {
                            instantBps
                        } else {
                            prev.smoothedBps * 0.65 + instantBps * 0.35
                        }
                        speedSamples[rec.downloadId] = SpeedSample(bytesNow, nowMs, smoothed)
                        smoothed.toLong().coerceAtLeast(0L)
                    } else {
                        prev.smoothedBps.toLong().coerceAtLeast(0L)
                    }
                }
            } else {
                speedSamples.remove(rec.downloadId)
                0L
            }

            if (d.request.streamKeys.isNotEmpty()) {
                downloadedStreamKeys[rec.downloadId] = d.request.streamKeys
            }
            val hintedTotal = initialEstimatedBytesMap[rec.downloadId] ?: -1L
            val estTotal: Long = when {
                d.state == Download.STATE_COMPLETED ->
                    if (bytesNow > 0L) bytesNow else d.contentLength
                d.contentLength > 0L ->
                    d.contentLength
                pct >= 14f && bytesNow > 0L ->
                    (bytesNow.toDouble() * 100.0 / pct.toDouble()).toLong()
                hintedTotal > 0L ->
                    maxOf(hintedTotal, bytesNow)
                pct >= 3f && bytesNow > 0L ->
                    (bytesNow.toDouble() * 100.0 / pct.toDouble()).toLong()
                else -> -1L
            }

            val etaSec: Long = if (
                d.state == Download.STATE_DOWNLOADING &&
                bps > 1024L &&
                estTotal > bytesNow
            ) {
                ((estTotal - bytesNow) / bps).coerceIn(1L, 86_400L)
            } else {
                -1L
            }

            uiList.add(
                DownloadUiItem(
                    record = rec,
                    state = d.state,
                    percentDownloaded = pct,
                    bytesDownloaded = bytesNow,
                    contentLength = d.contentLength,
                    failureReason = d.failureReason,
                    bytesPerSecond = bps,
                    estimatedTotalBytes = estTotal,
                    etaSeconds = etaSec
                )
            )
        }
        speedSamples.keys.retainAll(activeIds)
        _items.value = uiList
    }

    fun prepareHeadersAndGetDataSourceFactory(stream: StreamSource): DataSource.Factory {
        registerStreamHeaders(stream)
        return httpDataSourceFactory
    }

    fun getDownloadedStreamKeys(downloadId: String): List<StreamKey> {
        downloadedStreamKeys[downloadId]?.let { return it }
        return try {
            val keys = downloadManager.downloadIndex.getDownload(downloadId)?.request?.streamKeys.orEmpty()
            if (keys.isNotEmpty()) downloadedStreamKeys[downloadId] = keys
            keys
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun enqueueDownload(
        mediaItem: MediaItem,
        episode: Episode?,
        stream: StreamSource,
        streamKeys: List<StreamKey> = emptyList(),
        initialEstimatedBytes: Long = -1L
    ): String {
        val id = DownloadMetadataStore.buildId(
            providerId = mediaItem.providerId,
            mediaId = mediaItem.id,
            episodeId = episode?.id
        )
        val record = DownloadRecord(
            downloadId = id,
            mediaItem = mediaItem,
            episode = episode,
            stream = stream,
            addedAtMs = System.currentTimeMillis()
        )
        metadataStore.upsert(record)
        registerStreamHeaders(stream)
        if (initialEstimatedBytes > 0L) {
            initialEstimatedBytesMap[id] = initialEstimatedBytes
        } else {
            initialEstimatedBytesMap.remove(id)
        }

        val isHlsStream = stream.isHls || stream.url.contains(".m3u8", ignoreCase = true)
        val reqBuilder = DownloadRequest.Builder(id, Uri.parse(stream.url))
        if (isHlsStream) {
            reqBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
            if (streamKeys.isNotEmpty()) {
                reqBuilder.setStreamKeys(streamKeys)
                downloadedStreamKeys[id] = streamKeys
            } else {
                downloadedStreamKeys.remove(id)
            }
        } else {
            reqBuilder.setCustomCacheKey(id)
            downloadedStreamKeys.remove(id)
        }
        val request = reqBuilder.build()

        DownloadService.sendAddDownload(
            appContext,
            GalxDownloadService::class.java,
            request,
            false
        )
        refreshSnapshot()
        return id
    }

    fun pauseDownload(downloadId: String) {
        DownloadService.sendSetStopReason(
            appContext,
            GalxDownloadService::class.java,
            downloadId,
            Download.STOP_REASON_NONE + 1,
            false
        )
        refreshSnapshot()
    }

    fun resumeDownload(downloadId: String) {
        DownloadService.sendSetStopReason(
            appContext,
            GalxDownloadService::class.java,
            downloadId,
            Download.STOP_REASON_NONE,
            false
        )
        refreshSnapshot()
    }

    fun removeDownload(downloadId: String) {
        DownloadService.sendRemoveDownload(
            appContext,
            GalxDownloadService::class.java,
            downloadId,
            false
        )
        metadataStore.remove(downloadId)
        refreshSnapshot()
    }

    fun buildCacheDataSourceFactory(): DataSource.Factory {
        return buildOfflineFirstDataSourceFactory(httpDataSourceFactory)
    }

    fun buildOfflineFirstDataSourceFactory(upstreamFactory: DataSource.Factory): DataSource.Factory {
        return CacheDataSource.Factory()
            .setCache(downloadCache)
            .setUpstreamDataSourceFactory(upstreamFactory)
            .setCacheWriteDataSinkFactory(null)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
    }

    private class HeaderInjectingDataSource(
        private val upstream: DataSource,
        private val hostHeaders: ConcurrentHashMap<String, Map<String, String>>
    ) : DataSource {
        override fun addTransferListener(transferListener: TransferListener) {
            upstream.addTransferListener(transferListener)
        }

        override fun open(dataSpec: DataSpec): Long {
            val host = dataSpec.uri.host?.lowercase()
            val extra = if (host != null) hostHeaders[host] else null
            val effectiveSpec = if (!extra.isNullOrEmpty()) {
                val merged = LinkedHashMap<String, String>(dataSpec.httpRequestHeaders)
                for ((k, v) in extra) {
                    if (k.isNotBlank() && !k.equals("Host", ignoreCase = true)) {
                        merged[k] = v
                    }
                }
                dataSpec.buildUpon().setHttpRequestHeaders(merged).build()
            } else {
                dataSpec
            }
            return upstream.open(effectiveSpec)
        }

        override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
            return upstream.read(buffer, offset, length)
        }

        override fun getUri(): Uri? = upstream.uri

        override fun getResponseHeaders(): Map<String, List<String>> = upstream.responseHeaders

        override fun close() {
            upstream.close()
        }
    }

    companion object {
        @Volatile
        private var instance: GalxDownloadEngine? = null

        fun getInstance(context: Context): GalxDownloadEngine {
            return instance ?: synchronized(this) {
                instance ?: GalxDownloadEngine(context.applicationContext).also { instance = it }
            }
        }
    }
}
