package com.samir.galxplay.download

import kotlinx.coroutines.withContext
import java.util.Locale

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MimeTypes
import androidx.media3.common.StreamKey
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.HttpDataSource
import androidx.media3.datasource.TransferListener
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.NoOpCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.offline.DefaultDownloadIndex
import androidx.media3.exoplayer.offline.DefaultDownloaderFactory
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.DownloadService
import androidx.media3.exoplayer.offline.Downloader
import androidx.media3.exoplayer.offline.DownloaderFactory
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
import okhttp3.ConnectionPool
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import java.io.File
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLHandshakeException

data class DownloadUiItem(
    val record: DownloadRecord,
    val state: Int,
    val percentDownloaded: Float,
    val bytesDownloaded: Long,
    val contentLength: Long,
    val failureReason: Int,
    val bytesPerSecond: Long = 0L,
    val estimatedTotalBytes: Long = -1L,
    val etaSeconds: Long = -1L,
    val failureMessage: String? = null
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
    private val downloadDir = File(appContext.filesDir, "galx_downloads")
        .apply { mkdirs() }
    private val directFilesDir = File(downloadDir, "direct_files")
        .apply { mkdirs() }
    private val legacyExternalDir: File? = appContext.getExternalFilesDir(null)?.let { File(it, "galx_downloads") }
    private val legacyDirectFilesDir: File? = legacyExternalDir?.let { File(it, "direct_files") }
    private val enginePrefs = appContext.getSharedPreferences("galx_download_engine_prefs", Context.MODE_PRIVATE)
    private val _maxParallelDownloads = MutableStateFlow(
        enginePrefs.getInt(KEY_MAX_PARALLEL_DOWNLOADS, 1).coerceIn(1, 3)
    )
    val maxParallelDownloadsFlow: StateFlow<Int> = _maxParallelDownloads.asStateFlow()

    private val downloadCache: SimpleCache by lazy {
        SimpleCache(downloadDir, NoOpCacheEvictor(), databaseProvider)
    }

    private val metadataStore = DownloadMetadataStore(
        File(appContext.filesDir, "galx_downloads_meta.json")
    )

    private val hostHeaders = ConcurrentHashMap<String, Map<String, String>>()
    private val downloadHeadersById = ConcurrentHashMap<String, Map<String, String>>()
    private val failureMessages = ConcurrentHashMap<String, String>()

    private val okHttpClient: OkHttpClient by lazy {
        val dispatcher = Dispatcher().apply {
            maxRequests = 64
            maxRequestsPerHost = 24
        }
        OkHttpClient.Builder()
            .dns(com.samir.galxplay.engine.GalxDnsManager.dns)
            .dispatcher(dispatcher)
            .connectionPool(ConnectionPool(24, 2, TimeUnit.MINUTES))
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(35, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .retryOnConnectionFailure(true)
            .build()
    }

    private val downloadExecutor = Executors.newFixedThreadPool(4)

    private fun registerStreamHeaders(stream: StreamSource) {
        if (stream.headers.isEmpty()) return
        val host = try {
            Uri.parse(stream.url).host?.lowercase()?.takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        } ?: return
        hostHeaders[host] = stream.headers
    }

    private fun buildOkHttpDataSourceFactory(rawHeaders: Map<String, String>): DataSource.Factory {
        val (userAgent, extraHeaders) = buildSanitizedHeaders(rawHeaders)
        return OkHttpDataSource.Factory(okHttpClient)
            .setUserAgent(userAgent)
            .setDefaultRequestProperties(extraHeaders)
    }

    private val baseHttpDataSourceFactory: OkHttpDataSource.Factory by lazy {
        OkHttpDataSource.Factory(okHttpClient)
            .setUserAgent(OkHttpGalxFetcher.DEFAULT_USER_AGENT)
            .setDefaultRequestProperties(mapOf("Accept-Encoding" to "identity"))
    }

    private val httpDataSourceFactory: DataSource.Factory by lazy {
        DataSource.Factory {
            HeaderInjectingDataSource(
                upstream = baseHttpDataSourceFactory.createDataSource(),
                hostHeaders = hostHeaders
            )
        }
    }

    private val perDownloadFactory: DownloaderFactory by lazy {
        DownloaderFactory { request: DownloadRequest ->
            val headers = downloadHeadersById[request.id]
                ?: metadataStore.getById(request.id)?.stream?.headers
                ?: request.uri.host?.lowercase()?.let { hostHeaders[it] }
                ?: emptyMap()
            val upstream = buildOkHttpDataSourceFactory(headers)
            val cacheFactory = CacheDataSource.Factory()
                .setCache(downloadCache)
                .setUpstreamDataSourceFactory(upstream)
            val fallback = DefaultDownloaderFactory(cacheFactory, downloadExecutor)
                .createDownloader(request)
            val isHls = request.mimeType == MimeTypes.APPLICATION_M3U8 ||
                request.uri.toString().contains(".m3u8", ignoreCase = true)

            val liveCallback: (Long, Long, Float, Long) -> Unit = { bytes, total, pct, bps ->
                liveTransferMap[request.id] = LiveTransferSnapshot(
                    bytesDownloaded = bytes,
                    contentLength = total,
                    percent = pct,
                    bytesPerSecond = bps,
                    updatedAtMs = System.currentTimeMillis()
                )
            }

            if (isHls) {
                TurboHlsDownloader(
                    request = request,
                    cacheDataSourceFactory = cacheFactory,
                    fallbackDownloader = fallback,
                    parallelThreads = HLS_TURBO_THREADS,
                    onLiveProgress = liveCallback
                )
            } else {
                TurboProgressiveDownloader(
                    request = request,
                    directFilesDir = directFilesDir,
                    okHttpClient = okHttpClient,
                    rawHeaders = headers,
                    fallbackDownloader = fallback,
                    parallelThreads = DIRECT_TURBO_THREADS,
                    onLiveProgress = liveCallback
                )
            }
        }
    }

    val downloadManager: DownloadManager by lazy {
        DownloadManager(
            appContext,
            DefaultDownloadIndex(databaseProvider),
            perDownloadFactory
        ).apply {
            maxParallelDownloads = _maxParallelDownloads.value
        }
    }

    private val _items = MutableStateFlow<List<DownloadUiItem>>(emptyList())
    val items: StateFlow<List<DownloadUiItem>> = _items.asStateFlow()

    private data class SpeedSample(
        val bytes: Long,
        val timestampMs: Long,
        val smoothedBps: Double
    )

    private data class LiveTransferSnapshot(
        val bytesDownloaded: Long,
        val contentLength: Long,
        val percent: Float,
        val bytesPerSecond: Long,
        val updatedAtMs: Long
    )

    private val speedSamples = ConcurrentHashMap<String, SpeedSample>()
    private val liveTransferMap = ConcurrentHashMap<String, LiveTransferSnapshot>()
    private val downloadedStreamKeys = ConcurrentHashMap<String, List<StreamKey>>()
    private val initialEstimatedBytesMap = ConcurrentHashMap<String, Long>()
    private val autoRefreshedIds = ConcurrentHashMap.newKeySet<String>()
    @Volatile
    var onRefreshDownloadStream: (suspend (DownloadRecord) -> StreamSource?)? = null
    private var pollJob: Job? = null

    init {
        downloadManager.addListener(object : DownloadManager.Listener {
            override fun onDownloadChanged(
                downloadManager: DownloadManager,
                download: Download,
                finalException: Exception?
            ) {
                if (download.state == Download.STATE_FAILED) {
                    val msg = formatFailureMessage(finalException)
                    if (!msg.isNullOrBlank()) {
                        failureMessages[download.request.id] = msg
                    }
                    maybeAutoRefreshExpiredDownload(download, finalException, msg)
                } else {
                    failureMessages.remove(download.request.id)
                autoRefreshedIds.remove(download.request.id)
                    if (download.state == Download.STATE_COMPLETED) {
                        autoRefreshedIds.remove(download.request.id)
                    }
                }
                if (download.state != Download.STATE_DOWNLOADING) {
                    liveTransferMap.remove(download.request.id)
                }
                refreshSnapshot()
            }

            override fun onDownloadRemoved(
                downloadManager: DownloadManager,
                download: Download
            ) {
                liveTransferMap.remove(download.request.id)
                TurboProgressiveDownloader.cleanupFiles(directFilesDir, download.request.id)
                downloadHeadersById.remove(download.request.id)
                failureMessages.remove(download.request.id)
                metadataStore.remove(download.request.id)
                refreshSnapshot()
            }
        })
        metadataStore.listAll().forEach { rec ->
            registerStreamHeaders(rec.stream)
            if (rec.stream.headers.isNotEmpty()) {
                downloadHeadersById[rec.downloadId] = rec.stream.headers
            }
        }
        refreshSnapshot()
        startPolling()
    }

    private fun startPolling() {
        pollJob?.cancel()
        pollJob = scope.launch {
            while (isActive) {
                refreshSnapshot()
                delay(650L)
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
        val hasAnyExoChunks = hasExoCacheChunks(downloadDir) || hasExoCacheChunks(legacyExternalDir)
        val uiList = mutableListOf<DownloadUiItem>()
        for (rec in records) {
            val d = downloads[rec.downloadId] ?: continue
            activeIds.add(rec.downloadId)
            val live = if (d.state == Download.STATE_DOWNLOADING) {
                liveTransferMap[rec.downloadId]?.takeIf { nowMs - it.updatedAtMs < 5_000L }
            } else {
                null
            }

            val rawPct = when {
                d.state == Download.STATE_COMPLETED -> 100f
                d.percentDownloaded in 0f..100f -> d.percentDownloaded
                else -> 0f
            }
            val pct = when {
                d.state == Download.STATE_COMPLETED -> 100f
                live != null && live.percent in 0f..100f -> maxOf(rawPct, live.percent)
                else -> rawPct
            }

            val completedDirectLen = if (d.state == Download.STATE_COMPLETED) {
                val primaryLen = TurboProgressiveDownloader.finalFileFor(directFilesDir, rec.downloadId)
                    .takeIf { it.exists() }?.length() ?: 0L
                if (primaryLen > 0L) primaryLen else {
                    legacyDirectFilesDir?.let { TurboProgressiveDownloader.finalFileFor(it, rec.downloadId) }
                        ?.takeIf { it.exists() }?.length() ?: 0L
                }
            } else {
                0L
            }
            val isGhostMissingFile = d.state == Download.STATE_COMPLETED && completedDirectLen <= 0L && !hasAnyExoChunks
            val bytesNow = maxOf(
                d.bytesDownloaded.coerceAtLeast(0L),
                live?.bytesDownloaded ?: 0L,
                completedDirectLen
            )
            val effectiveContentLength = when {
                d.contentLength > 0L -> d.contentLength
                live != null && live.contentLength > 0L -> live.contentLength
                completedDirectLen > 0L -> completedDirectLen
                else -> C.LENGTH_UNSET.toLong()
            }

            val bps: Long = if (d.state == Download.STATE_DOWNLOADING) {
                if (live != null && live.bytesPerSecond > 0L) {
                    speedSamples[rec.downloadId] = SpeedSample(bytesNow, nowMs, live.bytesPerSecond.toDouble())
                    live.bytesPerSecond
                } else {
                    val prev = speedSamples[rec.downloadId]
                    if (prev == null) {
                        speedSamples[rec.downloadId] = SpeedSample(bytesNow, nowMs, 0.0)
                        0L
                    } else {
                        val elapsedMs = nowMs - prev.timestampMs
                        if (elapsedMs >= 300L) {
                            val deltaBytes = (bytesNow - prev.bytes).coerceAtLeast(0L)
                            val instantBps = (deltaBytes * 1000.0) / elapsedMs.toDouble()
                            val smoothed = if (prev.smoothedBps <= 1.0) {
                                instantBps
                            } else {
                                prev.smoothedBps * 0.55 + instantBps * 0.45
                            }
                            speedSamples[rec.downloadId] = SpeedSample(bytesNow, nowMs, smoothed)
                            smoothed.toLong().coerceAtLeast(0L)
                        } else {
                            prev.smoothedBps.toLong().coerceAtLeast(0L)
                        }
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
                    if (bytesNow > 0L) bytesNow else effectiveContentLength
                effectiveContentLength > 0L ->
                    effectiveContentLength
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
                    state = if (isGhostMissingFile) Download.STATE_FAILED else d.state,
                    percentDownloaded = if (isGhostMissingFile) 0f else pct,
                    bytesDownloaded = if (isGhostMissingFile) 0L else bytesNow,
                    contentLength = if (isGhostMissingFile) C.LENGTH_UNSET.toLong() else effectiveContentLength,
                    failureReason = d.failureReason,
                    bytesPerSecond = if (isGhostMissingFile) 0L else bps,
                    estimatedTotalBytes = if (isGhostMissingFile) -1L else estTotal,
                    etaSeconds = if (isGhostMissingFile) -1L else etaSec,
                    failureMessage = when {
                        isGhostMissingFile -> "Offline file missing (cleared by system). Delete & re-download."
                        d.state == Download.STATE_FAILED -> failureMessages[rec.downloadId]
                        else -> null
                    }
                )
            )
        }
        speedSamples.keys.retainAll(activeIds)
        _items.value = uiList
    }

    fun prepareHeadersAndGetDataSourceFactory(stream: StreamSource): DataSource.Factory {
        registerStreamHeaders(stream)
        return buildOkHttpDataSourceFactory(stream.headers)
    }

    suspend fun inspectHlsForBatch(stream: StreamSource, runtimeHint: String): HlsDownloadInspection? {
        return runCatching {
            HlsDownloadInspector.inspect(
                context = appContext,
                stream = stream,
                runtimeHint = runtimeHint
            )
        }.getOrNull()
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
        initialEstimatedBytes: Long = -1L,
        resetAutoRefresh: Boolean = true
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
        if (stream.headers.isNotEmpty()) {
            downloadHeadersById[id] = stream.headers
        } else {
            downloadHeadersById.remove(id)
        }
        failureMessages.remove(id)
        if (resetAutoRefresh) autoRefreshedIds.remove(id)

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

    private fun maybeAutoRefreshExpiredDownload(
        download: Download,
        finalException: Throwable?,
        failureMsg: String?
    ) {
        val refresher = onRefreshDownloadStream ?: return
        if (!isExpiredDownloadFailure(finalException, failureMsg)) return
        val downloadId = download.request.id
        val rec = metadataStore.getById(downloadId) ?: return
        if (rec.mediaItem.providerId == "local_storage") return
        if (!autoRefreshedIds.add(downloadId)) return

        failureMessages[downloadId] = "Link expired — auto-refreshing..."
        refreshSnapshot()

        scope.launch {
            val fresh = runCatching {
                withContext(Dispatchers.IO) { refresher(rec) }
            }.getOrNull()
            val latestRec = metadataStore.getById(downloadId)
            if (latestRec == null) {
                autoRefreshedIds.remove(downloadId)
                return@launch
            }
            if (fresh != null && fresh.url.isNotBlank()) {
                val sameBasePath = fresh.url.substringBefore("?")
                    .equals(latestRec.stream.url.substringBefore("?"), ignoreCase = true)
                if (!sameBasePath) {
                    TurboProgressiveDownloader.cleanupFiles(directFilesDir, downloadId)
                    legacyDirectFilesDir?.let { TurboProgressiveDownloader.cleanupFiles(it, downloadId) }
                }
                failureMessages.remove(downloadId)
                enqueueDownload(
                    mediaItem = latestRec.mediaItem,
                    episode = latestRec.episode,
                    stream = fresh,
                    streamKeys = downloadedStreamKeys[downloadId].orEmpty(),
                    initialEstimatedBytes = initialEstimatedBytesMap[downloadId] ?: -1L,
                    resetAutoRefresh = false
                )
            } else {
                failureMessages[downloadId] = failureMsg ?: "Link expired — tap Resume to retry"
                refreshSnapshot()
            }
        }
    }

    fun resumeDownload(downloadId: String) {
        val existing = try {
            downloadManager.downloadIndex.getDownload(downloadId)
        } catch (_: Exception) {
            null
        }
        val rec = metadataStore.getById(downloadId)
        if (rec != null) {
            registerStreamHeaders(rec.stream)
            if (rec.stream.headers.isNotEmpty()) {
                downloadHeadersById[downloadId] = rec.stream.headers
            }
        }
        failureMessages.remove(downloadId)
        autoRefreshedIds.remove(downloadId)

        val isGhostCompleted = existing != null &&
            existing.state == Download.STATE_COMPLETED &&
            resolveOfflinePlaybackUri(downloadId) == null &&
            !hasExoCacheChunks(downloadDir) &&
            !hasExoCacheChunks(legacyExternalDir)

        when {
            isGhostCompleted && rec != null -> {
                DownloadService.sendRemoveDownload(
                    appContext,
                    GalxDownloadService::class.java,
                    downloadId,
                    false
                )
                TurboProgressiveDownloader.cleanupFiles(directFilesDir, downloadId)
                legacyDirectFilesDir?.let { TurboProgressiveDownloader.cleanupFiles(it, downloadId) }
                enqueueDownload(
                    mediaItem = rec.mediaItem,
                    episode = rec.episode,
                    stream = rec.stream,
                    streamKeys = downloadedStreamKeys[downloadId].orEmpty(),
                    initialEstimatedBytes = initialEstimatedBytesMap[downloadId] ?: -1L
                )
                return
            }
            existing != null && existing.state == Download.STATE_FAILED -> {
                DownloadService.sendAddDownload(
                    appContext,
                    GalxDownloadService::class.java,
                    existing.request,
                    false
                )
            }
            existing == null && rec != null -> {
                enqueueDownload(
                    mediaItem = rec.mediaItem,
                    episode = rec.episode,
                    stream = rec.stream,
                    streamKeys = downloadedStreamKeys[downloadId].orEmpty(),
                    initialEstimatedBytes = initialEstimatedBytesMap[downloadId] ?: -1L
                )
                return
            }
            else -> {
                DownloadService.sendSetStopReason(
                    appContext,
                    GalxDownloadService::class.java,
                    downloadId,
                    Download.STOP_REASON_NONE,
                    false
                )
            }
        }
        refreshSnapshot()
    }

    fun setMaxParallelDownloads(slots: Int) {
        val clamped = slots.coerceIn(1, 3)
        enginePrefs.edit().putInt(KEY_MAX_PARALLEL_DOWNLOADS, clamped).apply()
        _maxParallelDownloads.value = clamped
        downloadManager.maxParallelDownloads = clamped
        refreshSnapshot()
    }

    private fun hasExoCacheChunks(dir: File?): Boolean {
        if (dir == null || !dir.exists()) return false
        val stack = ArrayDeque<File>()
        stack.add(dir)
        while (stack.isNotEmpty()) {
            val cur = stack.removeLast()
            val children = cur.listFiles() ?: continue
            for (child in children) {
                if (child.isDirectory) {
                    if (child.name != "direct_files") stack.add(child)
                } else if (child.name.endsWith(".exo") && child.length() > 0L) {
                    return true
                }
            }
        }
        return false
    }

    fun resolveOfflinePlaybackUri(downloadId: String): Uri? {
        val primary = TurboProgressiveDownloader.finalFileFor(directFilesDir, downloadId)
        if (primary.exists() && primary.length() > 0L) {
            return Uri.fromFile(primary)
        }
        val legacy = legacyDirectFilesDir?.let { TurboProgressiveDownloader.finalFileFor(it, downloadId) }
        return if (legacy != null && legacy.exists() && legacy.length() > 0L) {
            Uri.fromFile(legacy)
        } else {
            null
        }
    }

    fun removeDownload(downloadId: String) {
        DownloadService.sendRemoveDownload(
            appContext,
            GalxDownloadService::class.java,
            downloadId,
            false
        )
        liveTransferMap.remove(downloadId)
        TurboProgressiveDownloader.cleanupFiles(directFilesDir, downloadId)
        legacyDirectFilesDir?.let { TurboProgressiveDownloader.cleanupFiles(it, downloadId) }
        downloadHeadersById.remove(downloadId)
        failureMessages.remove(downloadId)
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
        private const val KEY_MAX_PARALLEL_DOWNLOADS = "max_parallel_downloads"
        private const val HLS_TURBO_THREADS = 6
        private const val DIRECT_TURBO_THREADS = 8

        @Volatile
        private var instance: GalxDownloadEngine? = null

        fun pickBestStreamForQuality(
            streams: List<StreamSource>,
            preferredQuality: String
        ): StreamSource? {
            if (streams.isEmpty()) return null
            if (streams.size == 1) return streams.first()

            fun extractResolution(q: String): Int {
                val low = q.lowercase()
                return when {
                    "2160" in low || "4k" in low -> 2160
                    "1440" in low || "2k" in low -> 1440
                    "1080" in low -> 1080
                    "720" in low -> 720
                    "480" in low -> 480
                    "360" in low -> 360
                    else -> 0
                }
            }

            if (preferredQuality.equals("Best", ignoreCase = true)) {
                val ranked = streams.maxByOrNull { s ->
                    val res = extractResolution(s.quality)
                    val nonAutoBonus = if (s.quality.contains("auto", ignoreCase = true)) 0 else 10
                    res * 100 + nonAutoBonus
                }
                return ranked ?: streams.first()
            }

            val targetRes = extractResolution(preferredQuality)
            if (targetRes > 0) {
                streams.firstOrNull { extractResolution(it.quality) == targetRes }?.let { return it }
                val withRes = streams.filter { extractResolution(it.quality) > 0 }
                if (withRes.isNotEmpty()) {
                    return withRes.minByOrNull { kotlin.math.abs(extractResolution(it.quality) - targetRes) }
                }
            }
            return streams.first()
        }

        fun getInstance(context: Context): GalxDownloadEngine {
            return instance ?: synchronized(this) {
                instance ?: GalxDownloadEngine(context.applicationContext).also { instance = it }
            }
        }

        internal fun buildSanitizedHeaders(rawHeaders: Map<String, String>): Pair<String, Map<String, String>> {
            val userAgent = rawHeaders.entries
                .firstOrNull { it.key.equals("User-Agent", ignoreCase = true) }
                ?.value
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: OkHttpGalxFetcher.DEFAULT_USER_AGENT

            val extraHeaders = LinkedHashMap<String, String>()
            extraHeaders["Accept-Encoding"] = "identity"
            for ((k, v) in rawHeaders) {
                val key = k.trim()
                if (key.isEmpty() || v.isBlank()) continue
                if (
                    key.equals("User-Agent", ignoreCase = true) ||
                    key.equals("Host", ignoreCase = true) ||
                    key.equals("Accept-Encoding", ignoreCase = true)
                ) {
                    continue
                }
                extraHeaders[key] = v
            }
            return userAgent to extraHeaders
        }

        internal fun formatFailureMessage(exception: Throwable?): String? {
            if (exception == null) return null
            var cur: Throwable? = exception
            var depth = 0
            while (cur != null && depth < 6) {
                when (cur) {
                    is HttpDataSource.InvalidResponseCodeException -> {
                        val code = cur.responseCode
                        return when (code) {
                            403 -> "HTTP 403 (Blocked or link expired)"
                            404, 410 -> "HTTP $code (Stream expired)"
                            429 -> "HTTP 429 (Rate limited)"
                            in 500..599 -> "Server error (HTTP $code)"
                            else -> "HTTP $code error"
                        }
                    }
                    is SocketTimeoutException -> return "Connection timed out"
                    is UnknownHostException -> return "No internet / DNS error"
                    is SSLHandshakeException -> return "SSL connection error"
                }
                cur = cur.cause
                depth++
            }
            val raw = exception.message?.trim().orEmpty()
            return if (raw.isNotEmpty()) raw.take(48) else exception.javaClass.simpleName
        }

        internal fun isExpiredDownloadFailure(exception: Throwable?, message: String?): Boolean {
            var cur: Throwable? = exception
            var depth = 0
            while (cur != null && depth < 6) {
                if (cur is HttpDataSource.InvalidResponseCodeException) {
                    return cur.responseCode in setOf(401, 403, 404, 410)
                }
                cur = cur.cause
                depth++
            }
            val msg = (message ?: exception?.message).orEmpty().lowercase(Locale.US)
            if (msg.isBlank()) return false
            return Regex("""\b(?:http\s*(?:status\s*)?)?(?:401|403|404|410)\b""").containsMatchIn(msg) ||
                msg.contains("expired")
        }

        internal fun pickRefreshedDownloadStream(
            candidates: List<StreamSource>,
            previous: StreamSource
        ): StreamSource? {
            if (candidates.isEmpty()) return null
            val prevIsHls = previous.isHls || previous.url.contains(".m3u8", ignoreCase = true)
            val compatible = candidates.filter { cand ->
                val candIsHls = cand.isHls || cand.url.contains(".m3u8", ignoreCase = true)
                candIsHls == prevIsHls
            }
            val pool = compatible.ifEmpty { candidates }
            val prevTier = Regex("""(2160|4k|1080|720|480|360)""", RegexOption.IGNORE_CASE)
                .find(previous.quality)?.value?.lowercase(Locale.US)
            if (prevTier != null) {
                pool.firstOrNull { it.quality.lowercase(Locale.US).contains(prevTier) }?.let { return it }
            }
            return pool.firstOrNull()
        }
    }
}
