package com.samir.galxplay.download

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSource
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
import java.util.concurrent.Executors

data class DownloadUiItem(
    val record: DownloadRecord,
    val state: Int,
    val percentDownloaded: Float,
    val bytesDownloaded: Long,
    val contentLength: Long,
    val failureReason: Int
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

    private val httpDataSourceFactory: DefaultHttpDataSource.Factory by lazy {
        DefaultHttpDataSource.Factory()
            .setUserAgent(OkHttpGalxFetcher.DEFAULT_USER_AGENT)
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(30_000)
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

        val records = metadataStore.listAll()
        val uiList = mutableListOf<DownloadUiItem>()
        for (rec in records) {
            val d = downloads[rec.downloadId] ?: continue
            val pct = when {
                d.state == Download.STATE_COMPLETED -> 100f
                d.percentDownloaded in 0f..100f -> d.percentDownloaded
                else -> 0f
            }
            uiList.add(
                DownloadUiItem(
                    record = rec,
                    state = d.state,
                    percentDownloaded = pct,
                    bytesDownloaded = d.bytesDownloaded,
                    contentLength = d.contentLength,
                    failureReason = d.failureReason
                )
            )
        }
        _items.value = uiList
    }

    fun enqueueDownload(
        mediaItem: MediaItem,
        episode: Episode?,
        stream: StreamSource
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

        val isHlsStream = stream.isHls || stream.url.contains(".m3u8", ignoreCase = true)
        val reqBuilder = DownloadRequest.Builder(id, Uri.parse(stream.url))
        if (!isHlsStream) {
            reqBuilder.setCustomCacheKey(id)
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
