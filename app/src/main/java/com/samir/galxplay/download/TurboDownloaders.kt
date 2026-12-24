package com.samir.galxplay.download

import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.StreamKey
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.BaseDataSource
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.HttpDataSource
import androidx.media3.datasource.cache.Cache
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.CacheWriter
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.Downloader
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.io.EOFException
import java.io.IOException
import java.net.URI
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.Semaphore
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicLongArray
import java.util.concurrent.atomic.AtomicReference

internal data class ParsedHlsMaster(
    val variantUris: List<String>,
    val audioUris: List<String>,
    val subtitleUris: List<String>
)

internal data class ParsedHlsMedia(
    val prefetchUris: List<String>,
    val hasByteRangeSegments: Boolean
)

internal object HlsPlaylistHelper {

    private val uriAttrRegex = Regex("""URI="([^"]+)"""")
    private val typeAttrRegex = Regex("""TYPE=([A-Z0-9_-]+)""")

    fun isHlsPlaylistText(text: String): Boolean {
        return text.trimStart().startsWith("#EXTM3U")
    }

    fun isMasterPlaylist(text: String): Boolean {
        return text.contains("#EXT-X-STREAM-INF")
    }

    fun resolveUri(baseUrl: String, relativeOrAbsolute: String): String? {
        val raw = relativeOrAbsolute.trim()
        if (raw.isEmpty()) return null
        if (raw.startsWith("http://", ignoreCase = true) || raw.startsWith("https://", ignoreCase = true)) {
            return raw
        }
        return try {
            URI(baseUrl).resolve(raw).toString()
        } catch (_: Exception) {
            null
        }
    }

    fun parseMaster(text: String, baseUrl: String): ParsedHlsMaster {
        val variants = mutableListOf<String>()
        val audios = mutableListOf<String>()
        val subtitles = mutableListOf<String>()
        val lines = text.lineSequence().map { it.trim() }.toList()
        var expectVariantUri = false

        for (line in lines) {
            if (line.isEmpty()) continue
            when {
                line.startsWith("#EXT-X-STREAM-INF") -> {
                    expectVariantUri = true
                }
                line.startsWith("#EXT-X-MEDIA:") -> {
                    val type = typeAttrRegex.find(line)?.groupValues?.getOrNull(1)?.uppercase().orEmpty()
                    val uriAttr = uriAttrRegex.find(line)?.groupValues?.getOrNull(1)
                    if (!uriAttr.isNullOrBlank()) {
                        val resolved = resolveUri(baseUrl, uriAttr)
                        if (resolved != null) {
                            when (type) {
                                "AUDIO" -> audios.add(resolved)
                                "SUBTITLES" -> subtitles.add(resolved)
                            }
                        }
                    }
                }
                line.startsWith("#") -> Unit
                expectVariantUri -> {
                    expectVariantUri = false
                    resolveUri(baseUrl, line)?.let { variants.add(it) }
                }
            }
        }
        return ParsedHlsMaster(
            variantUris = variants,
            audioUris = audios,
            subtitleUris = subtitles
        )
    }

    fun selectMasterMediaPlaylists(master: ParsedHlsMaster, streamKeys: List<StreamKey>): List<String> {
        val selected = LinkedHashSet<String>()
        if (streamKeys.isNotEmpty()) {
            for (key in streamKeys) {
                when (key.groupIndex) {
                    0 -> master.variantUris.getOrNull(key.streamIndex)?.let { selected.add(it) }
                    1 -> master.audioUris.getOrNull(key.streamIndex)?.let { selected.add(it) }
                    2 -> master.subtitleUris.getOrNull(key.streamIndex)?.let { selected.add(it) }
                }
            }
        } else if (master.variantUris.size == 1) {
            selected.add(master.variantUris.first())
            selected.addAll(master.audioUris)
            selected.addAll(master.subtitleUris)
        }
        return selected.toList()
    }

    fun parseMedia(text: String, baseUrl: String): ParsedHlsMedia {
        val uris = LinkedHashSet<String>()
        var hasByteRange = false
        var nextIsByteRange = false

        for (rawLine in text.lineSequence()) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue
            when {
                line.startsWith("#EXT-X-KEY:") || line.startsWith("#EXT-X-MAP:") -> {
                    val uriAttr = uriAttrRegex.find(line)?.groupValues?.getOrNull(1)
                    if (!uriAttr.isNullOrBlank()) {
                        resolveUri(baseUrl, uriAttr)?.let { uris.add(it) }
                    }
                }
                line.startsWith("#EXT-X-BYTERANGE:") -> {
                    hasByteRange = true
                    nextIsByteRange = true
                }
                line.startsWith("#") -> Unit
                else -> {
                    if (nextIsByteRange) {
                        nextIsByteRange = false
                    } else {
                        resolveUri(baseUrl, line)?.let { uris.add(it) }
                    }
                }
            }
        }
        return ParsedHlsMedia(
            prefetchUris = uris.toList(),
            hasByteRangeSegments = hasByteRange
        )
    }
}

@OptIn(UnstableApi::class)
internal class TurboHlsDownloader(
    private val request: DownloadRequest,
    private val cacheDataSourceFactory: CacheDataSource.Factory,
    private val fallbackDownloader: Downloader,
    private val parallelThreads: Int = 6
) : Downloader {

    private val cancelled = AtomicBoolean(false)
    private val activeWriters = Collections.newSetFromMap(ConcurrentHashMap<CacheWriter, Boolean>())

    @Volatile
    private var activePool: ExecutorService? = null

    override fun download(progressListener: Downloader.ProgressListener?) {
        cancelled.set(false)
        val rootFetch = fetchAndCachePlaylistText(request.uri)
        if (cancelled.get()) throw InterruptedException("Download cancelled")

        if (rootFetch == null || !HlsPlaylistHelper.isHlsPlaylistText(rootFetch.second)) {
            fallbackDownloader.download(progressListener)
            return
        }

        val (effectiveRootUri, rootText) = rootFetch
        val segmentUris = LinkedHashSet<Uri>()

        if (HlsPlaylistHelper.isMasterPlaylist(rootText)) {
            val master = HlsPlaylistHelper.parseMaster(rootText, effectiveRootUri.toString())
            val mediaPlaylistUrls = HlsPlaylistHelper.selectMasterMediaPlaylists(master, request.streamKeys)
            if (mediaPlaylistUrls.isEmpty()) {
                fallbackDownloader.download(progressListener)
                return
            }
            for (playlistUrl in mediaPlaylistUrls) {
                if (cancelled.get()) throw InterruptedException("Download cancelled")
                val fetched = fetchAndCachePlaylistText(Uri.parse(playlistUrl)) ?: continue
                if (!HlsPlaylistHelper.isHlsPlaylistText(fetched.second)) continue
                val media = HlsPlaylistHelper.parseMedia(fetched.second, fetched.first.toString())
                media.prefetchUris.forEach { segmentUris.add(Uri.parse(it)) }
            }
        } else {
            val media = HlsPlaylistHelper.parseMedia(rootText, effectiveRootUri.toString())
            media.prefetchUris.forEach { segmentUris.add(Uri.parse(it)) }
        }

        if (segmentUris.isEmpty()) {
            fallbackDownloader.download(progressListener)
            return
        }

        val list = segmentUris.toList()
        val totalSegments = list.size
        val workerCount = parallelThreads.coerceIn(2, 8).coerceAtMost(totalSegments)
        val cursor = AtomicInteger(0)
        val completedCount = AtomicInteger(0)
        val perSegmentCached = AtomicLongArray(totalSegments)
        val totalCachedBytes = AtomicLong(0L)
        val lastProgressEmitMs = AtomicLong(0L)
        val firstFailure = AtomicReference<Throwable?>(null)
        val hitRateLimit = AtomicBoolean(false)
        val latch = CountDownLatch(workerCount)

        fun emitProgress(force: Boolean = false) {
            val now = System.currentTimeMillis()
            val prev = lastProgressEmitMs.get()
            if (!force && now - prev < 110L) return
            if (!force && !lastProgressEmitMs.compareAndSet(prev, now)) return
            val done = completedCount.get()
            val pct = ((done.toFloat() / totalSegments.toFloat()) * 98f).coerceIn(0f, 98f)
            progressListener?.onProgress(C.LENGTH_UNSET.toLong(), totalCachedBytes.get(), pct)
        }

        val pool = Executors.newFixedThreadPool(workerCount) { runnable ->
            Thread(runnable, "galx-turbo-hls").apply { isDaemon = true }
        }
        activePool = pool

        try {
            repeat(workerCount) {
                pool.execute {
                    val tempBuf = ByteArray(64 * 1024)
                    try {
                        while (!cancelled.get() && !hitRateLimit.get() && firstFailure.get() == null) {
                            val idx = cursor.getAndIncrement()
                            if (idx >= totalSegments) break
                            cacheSegmentWithRetry(
                                uri = list[idx],
                                tempBuf = tempBuf,
                                onBytesCached = { newTotalForSeg ->
                                    val old = perSegmentCached.getAndSet(idx, newTotalForSeg)
                                    val delta = newTotalForSeg - old
                                    if (delta > 0L) {
                                        totalCachedBytes.addAndGet(delta)
                                    }
                                    emitProgress(force = false)
                                },
                                onRateLimited = { hitRateLimit.set(true) }
                            )
                            completedCount.incrementAndGet()
                            emitProgress(force = false)
                        }
                    } catch (_: InterruptedException) {
                        Thread.currentThread().interrupt()
                    } catch (t: Throwable) {
                        if (!cancelled.get() && !hitRateLimit.get()) {
                            firstFailure.compareAndSet(null, t)
                        }
                    } finally {
                        latch.countDown()
                    }
                }
            }

            latch.await()
        } finally {
            pool.shutdownNow()
            if (activePool === pool) activePool = null
            activeWriters.clear()
        }

        if (cancelled.get()) {
            throw InterruptedException("Download cancelled")
        }

        // If CDN returned HTTP 429 on parallel connections, gracefully fall back to single-thread Media3 downloader
        if (hitRateLimit.get()) {
            fallbackDownloader.download(progressListener)
            return
        }

        firstFailure.get()?.let { err ->
            when (err) {
                is IOException -> throw err
                is InterruptedException -> throw err
                else -> throw IOException(err.message ?: "Turbo HLS download failed", err)
            }
        }

        emitProgress(force = true)

        // Fast integrity pass: already-cached segments finish in ~50-200ms while ensuring 100% Media3 compliance
        val prefetchedBytes = totalCachedBytes.get()
        fallbackDownloader.download { contentLength, bytesDownloaded, percentDownloaded ->
            val safeBytes = maxOf(prefetchedBytes, bytesDownloaded)
            val safePct = if (percentDownloaded >= 99.9f) 100f else maxOf(98f, percentDownloaded.coerceIn(0f, 100f))
            progressListener?.onProgress(contentLength, safeBytes, safePct)
        }
    }

    private fun cacheSegmentWithRetry(
        uri: Uri,
        tempBuf: ByteArray,
        onBytesCached: (Long) -> Unit,
        onRateLimited: () -> Unit
    ) {
        var attempt = 0
        var lastErr: Exception? = null
        while (attempt < 3) {
            if (cancelled.get()) throw InterruptedException("Download cancelled")
            val ds = cacheDataSourceFactory.createDataSource()
            val writer = CacheWriter(
                ds,
                DataSpec(uri),
                tempBuf
            ) { _, bytesCached, _ ->
                if (bytesCached > 0L) onBytesCached(bytesCached)
            }
            activeWriters.add(writer)
            try {
                writer.cache()
                return
            } catch (e: HttpDataSource.InvalidResponseCodeException) {
                if (e.responseCode == 429) {
                    onRateLimited()
                    return
                }
                lastErr = e
                if (e.responseCode in 400..499 && e.responseCode != 408) {
                    throw e
                }
            } catch (e: IOException) {
                if (cancelled.get()) throw InterruptedException("Download cancelled")
                lastErr = e
            } finally {
                activeWriters.remove(writer)
                runCatching { ds.close() }
            }
            attempt++
            if (attempt < 3) {
                Thread.sleep(350L * attempt)
            }
        }
        throw lastErr ?: IOException("Failed to download segment: $uri")
    }

    private fun fetchAndCachePlaylistText(uri: Uri): Pair<Uri, String>? {
        val ds = cacheDataSourceFactory.createDataSource()
        return try {
            ds.open(DataSpec(uri))
            val effectiveUri = ds.uri ?: uri
            val out = ByteArrayOutputStream(8192)
            val buf = ByteArray(8192)
            while (true) {
                if (cancelled.get()) return null
                val n = ds.read(buf, 0, buf.size)
                if (n == C.RESULT_END_OF_INPUT || n < 0) break
                if (n > 0) {
                    out.write(buf, 0, n)
                    if (out.size() > MAX_PLAYLIST_BYTES) return null
                }
            }
            effectiveUri to String(out.toByteArray(), Charsets.UTF_8)
        } catch (_: Exception) {
            null
        } finally {
            runCatching { ds.close() }
        }
    }

    override fun cancel() {
        cancelled.set(true)
        activeWriters.forEach { runCatching { it.cancel() } }
        activePool?.shutdownNow()
        fallbackDownloader.cancel()
    }

    override fun remove() {
        fallbackDownloader.remove()
    }

    companion object {
        private const val MAX_PLAYLIST_BYTES = 4 * 1024 * 1024
    }
}

@OptIn(UnstableApi::class)
internal class TurboProgressiveDownloader(
    private val request: DownloadRequest,
    private val downloadCache: Cache,
    private val okHttpClient: OkHttpClient,
    private val rawHeaders: Map<String, String>,
    private val fallbackDownloader: Downloader,
    private val parallelThreads: Int = 6
) : Downloader {

    private val cancelled = AtomicBoolean(false)

    @Volatile
    private var activeWriter: CacheWriter? = null

    @Volatile
    private var activeRangeSource: ParallelRangeDataSource? = null

    override fun download(progressListener: Downloader.ProgressListener?) {
        cancelled.set(false)
        val probe = probeRangeSupport(request.uri.toString())
        if (cancelled.get()) throw InterruptedException("Download cancelled")

        if (probe == null || probe.totalBytes < MIN_TURBO_PROGRESSIVE_BYTES) {
            fallbackDownloader.download(progressListener)
            return
        }

        val rangeSourceFactory = DataSource.Factory {
            ParallelRangeDataSource(
                okHttpClient = okHttpClient,
                rawHeaders = rawHeaders,
                resolvedUrl = probe.finalUrl,
                totalContentLength = probe.totalBytes,
                parallelThreads = parallelThreads.coerceIn(2, 8),
                chunkSizeBytes = CHUNK_SIZE_BYTES
            ).also { activeRangeSource = it }
        }

        val cacheDataSource = CacheDataSource.Factory()
            .setCache(downloadCache)
            .setUpstreamDataSourceFactory(rangeSourceFactory)
            .createDataSource()

        val dataSpec = DataSpec.Builder()
            .setUri(request.uri)
            .setKey(request.customCacheKey)
            .setFlags(DataSpec.FLAG_ALLOW_CACHE_FRAGMENTATION)
            .build()

        val writer = CacheWriter(
            cacheDataSource,
            dataSpec,
            ByteArray(128 * 1024)
        ) { requestLength, bytesCached, _ ->
            val effTotal = if (requestLength > 0L) requestLength else probe.totalBytes
            val pct = if (effTotal > 0L) {
                ((bytesCached.toDouble() / effTotal.toDouble()) * 100.0).toFloat().coerceIn(0f, 100f)
            } else {
                C.PERCENTAGE_UNSET.toFloat()
            }
            progressListener?.onProgress(effTotal, bytesCached, pct)
        }
        activeWriter = writer

        try {
            writer.cache()
        } catch (e: IOException) {
            if (cancelled.get()) throw InterruptedException("Download cancelled")
            // Fallback to single-thread if server rejects parallel range mid-stream
            val isRangeIssue = e.message?.contains("range", ignoreCase = true) == true
            if (isRangeIssue) {
                fallbackDownloader.download(progressListener)
                return
            }
            throw e
        } finally {
            activeWriter = null
            activeRangeSource = null
            runCatching { cacheDataSource.close() }
        }
    }

    override fun cancel() {
        cancelled.set(true)
        runCatching { activeWriter?.cancel() }
        runCatching { activeRangeSource?.abortAll() }
        fallbackDownloader.cancel()
    }

    override fun remove() {
        fallbackDownloader.remove()
    }

    private data class RangeProbe(val finalUrl: String, val totalBytes: Long)

    private fun probeRangeSupport(url: String): RangeProbe? {
        val (ua, extra) = GalxDownloadEngine.buildSanitizedHeaders(rawHeaders)
        val reqBuilder = Request.Builder()
            .url(url)
            .header("User-Agent", ua)
            .header("Range", "bytes=0-0")
        extra.forEach { (k, v) -> reqBuilder.header(k, v) }

        return try {
            okHttpClient.newCall(reqBuilder.build()).execute().use { resp ->
                if (resp.code != 206) return null
                val total = parseTotalBytesFromContentRange(resp.header("Content-Range"))
                if (total <= 0L) return null
                RangeProbe(finalUrl = resp.request.url.toString(), totalBytes = total)
            }
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        private const val MIN_TURBO_PROGRESSIVE_BYTES = 4L * 1024L * 1024L
        private const val CHUNK_SIZE_BYTES = 2 * 1024 * 1024

        internal fun parseTotalBytesFromContentRange(contentRange: String?): Long {
            if (contentRange.isNullOrBlank()) return -1L
            val slashIdx = contentRange.lastIndexOf('/')
            if (slashIdx == -1 || slashIdx == contentRange.lastIndex) return -1L
            val totalPart = contentRange.substring(slashIdx + 1).trim()
            if (totalPart == "*") return -1L
            return totalPart.toLongOrNull()?.takeIf { it > 0L } ?: -1L
        }
    }
}

@OptIn(UnstableApi::class)
private class ParallelRangeDataSource(
    private val okHttpClient: OkHttpClient,
    private val rawHeaders: Map<String, String>,
    private val resolvedUrl: String,
    private val totalContentLength: Long,
    private val parallelThreads: Int,
    private val chunkSizeBytes: Int
) : BaseDataSource(/* isNetwork = */ true) {

    private var openedSpec: DataSpec? = null
    private var rangeStart: Long = 0L
    private var rangeEnd: Long = -1L
    private var totalChunks: Int = 0

    private val completedChunks = ConcurrentHashMap<Int, ByteArray>()
    private val activeCalls = Collections.newSetFromMap(ConcurrentHashMap<Call, Boolean>())
    private val chunkReadyLock = Object()
    private val closed = AtomicBoolean(false)
    private val fatalError = AtomicReference<IOException?>(null)

    private var windowSemaphore: Semaphore? = null
    private var workerPool: ExecutorService? = null

    private var currentChunkIdx: Int = 0
    private var currentChunkBytes: ByteArray? = null
    private var currentChunkOffset: Int = 0
    private var bytesRemaining: Long = 0L

    override fun open(dataSpec: DataSpec): Long {
        transferInitializing(dataSpec)
        openedSpec = dataSpec
        closed.set(false)
        fatalError.set(null)
        completedChunks.clear()

        val start = dataSpec.position
        if (start >= totalContentLength) {
            bytesRemaining = 0L
            transferStarted(dataSpec)
            return 0L
        }

        val end = if (dataSpec.length != C.LENGTH_UNSET.toLong()) {
            minOf(totalContentLength - 1L, start + dataSpec.length - 1L)
        } else {
            totalContentLength - 1L
        }
        val lengthToRead = (end - start + 1L).coerceAtLeast(0L)
        rangeStart = start
        rangeEnd = end
        bytesRemaining = lengthToRead
        currentChunkIdx = 0
        currentChunkBytes = null
        currentChunkOffset = 0

        totalChunks = ((lengthToRead + chunkSizeBytes - 1L) / chunkSizeBytes).toInt().coerceAtLeast(1)
        val workerCount = parallelThreads.coerceAtMost(totalChunks)
        val windowCapacity = workerCount + 2
        val semaphore = Semaphore(windowCapacity)
        windowSemaphore = semaphore

        val nextChunkToAssign = AtomicInteger(0)
        val assignLock = Any()
        val (userAgent, extraHeaders) = GalxDownloadEngine.buildSanitizedHeaders(rawHeaders)

        val pool = Executors.newFixedThreadPool(workerCount) { r ->
            Thread(r, "galx-turbo-range").apply { isDaemon = true }
        }
        workerPool = pool

        repeat(workerCount) {
            pool.execute {
                try {
                    while (!closed.get() && fatalError.get() == null) {
                        semaphore.acquire()
                        val idx = synchronized(assignLock) {
                            nextChunkToAssign.getAndIncrement()
                        }
                        if (idx >= totalChunks || closed.get() || fatalError.get() != null) {
                            semaphore.release()
                            break
                        }

                        val cStart = rangeStart + idx.toLong() * chunkSizeBytes.toLong()
                        val cEnd = minOf(rangeEnd, cStart + chunkSizeBytes.toLong() - 1L)
                        val expectedLen = (cEnd - cStart + 1L).toInt()

                        try {
                            val chunkData = fetchChunkWithRetry(
                                url = resolvedUrl,
                                userAgent = userAgent,
                                extraHeaders = extraHeaders,
                                cStart = cStart,
                                cEnd = cEnd,
                                expectedLen = expectedLen,
                                dataSpec = dataSpec
                            )
                            completedChunks[idx] = chunkData
                            synchronized(chunkReadyLock) {
                                chunkReadyLock.notifyAll()
                            }
                        } catch (e: IOException) {
                            semaphore.release()
                            if (!closed.get()) {
                                fatalError.compareAndSet(null, e)
                                synchronized(chunkReadyLock) {
                                    chunkReadyLock.notifyAll()
                                }
                            }
                            break
                        }
                    }
                } catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                }
            }
        }

        transferStarted(dataSpec)
        return lengthToRead
    }

    private fun fetchChunkWithRetry(
        url: String,
        userAgent: String,
        extraHeaders: Map<String, String>,
        cStart: Long,
        cEnd: Long,
        expectedLen: Int,
        dataSpec: DataSpec
    ): ByteArray {
        var attempt = 0
        var lastError: IOException? = null

        while (attempt < 3) {
            if (closed.get()) throw IOException("Cancelled")
            val reqBuilder = Request.Builder()
                .url(url)
                .header("User-Agent", userAgent)
                .header("Range", "bytes=$cStart-$cEnd")
            extraHeaders.forEach { (k, v) -> reqBuilder.header(k, v) }

            val call = okHttpClient.newCall(reqBuilder.build())
            activeCalls.add(call)
            try {
                call.execute().use { resp ->
                    if (resp.code != 206) {
                        val headerFields = resp.headers.toMultimap()
                        if (resp.code in 400..599) {
                            throw HttpDataSource.InvalidResponseCodeException(
                                resp.code,
                                resp.message,
                                null,
                                headerFields,
                                dataSpec,
                                ByteArray(0)
                            )
                        }
                        throw IOException("Server did not return partial range (HTTP ${resp.code})")
                    }
                    val body = resp.body ?: throw IOException("Empty chunk body")
                    val out = ByteArray(expectedLen)
                    var readTotal = 0
                    body.byteStream().use { input ->
                        while (readTotal < expectedLen) {
                            if (closed.get()) throw IOException("Cancelled")
                            val n = input.read(out, readTotal, expectedLen - readTotal)
                            if (n == -1) {
                                throw EOFException("Unexpected EOF in range chunk ($readTotal/$expectedLen)")
                            }
                            readTotal += n
                        }
                    }
                    return out
                }
            } catch (e: HttpDataSource.InvalidResponseCodeException) {
                lastError = e
                if (e.responseCode in 400..499 && e.responseCode != 408 && e.responseCode != 429) {
                    throw e
                }
            } catch (e: IOException) {
                if (closed.get()) throw e
                lastError = e
            } finally {
                activeCalls.remove(call)
            }
            attempt++
            if (attempt < 3) {
                try {
                    Thread.sleep(350L * attempt)
                } catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                    throw IOException("Interrupted")
                }
            }
        }
        throw lastError ?: IOException("Failed to fetch range bytes=$cStart-$cEnd")
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (length == 0) return 0
        if (bytesRemaining <= 0L) return C.RESULT_END_OF_INPUT

        while (currentChunkBytes == null || currentChunkOffset >= currentChunkBytes!!.size) {
            if (currentChunkBytes != null) {
                currentChunkBytes = null
                currentChunkOffset = 0
                currentChunkIdx++
                windowSemaphore?.release()
            }
            if (currentChunkIdx >= totalChunks || bytesRemaining <= 0L) {
                return C.RESULT_END_OF_INPUT
            }

            var ready = completedChunks.remove(currentChunkIdx)
            while (ready == null) {
                fatalError.get()?.let { throw it }
                if (closed.get()) throw IOException("Download cancelled")
                synchronized(chunkReadyLock) {
                    ready = completedChunks.remove(currentChunkIdx)
                    if (ready == null && fatalError.get() == null && !closed.get()) {
                        try {
                            chunkReadyLock.wait(250L)
                        } catch (_: InterruptedException) {
                            Thread.currentThread().interrupt()
                            throw IOException("Interrupted while reading chunk")
                        }
                    }
                }
            }
            currentChunkBytes = ready
            currentChunkOffset = 0
        }

        val chunk = currentChunkBytes!!
        val available = chunk.size - currentChunkOffset
        val toCopy = minOf(length, available)
        System.arraycopy(chunk, currentChunkOffset, buffer, offset, toCopy)
        currentChunkOffset += toCopy
        bytesRemaining -= toCopy.toLong()
        bytesTransferred(toCopy)
        return toCopy
    }

    override fun getUri(): Uri? = openedSpec?.uri

    fun abortAll() {
        closed.set(true)
        activeCalls.forEach { runCatching { it.cancel() } }
        activeCalls.clear()
        workerPool?.shutdownNow()
        synchronized(chunkReadyLock) {
            chunkReadyLock.notifyAll()
        }
    }

    override fun close() {
        val wasOpen = openedSpec != null
        abortAll()
        workerPool = null
        windowSemaphore = null
        completedChunks.clear()
        currentChunkBytes = null
        openedSpec = null
        if (wasOpen) {
            transferEnded()
        }
    }
}
