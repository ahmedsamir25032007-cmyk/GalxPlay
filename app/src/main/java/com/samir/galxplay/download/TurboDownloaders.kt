package com.samir.galxplay.download

import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.StreamKey
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.HttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.CacheWriter
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.Downloader
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.net.URI
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.security.MessageDigest
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicLongArray
import java.util.concurrent.atomic.AtomicReference

internal class RollingSpeedMeter(
    private val windowMs: Long = 2200L
) {
    private data class Sample(val timestampMs: Long, val totalBytes: Long)

    private val lock = Any()
    private val samples = ArrayDeque<Sample>()
    private var lastBps: Long = 0L

    fun record(totalBytes: Long, nowMs: Long = System.currentTimeMillis()): Long = synchronized(lock) {
        val safeBytes = totalBytes.coerceAtLeast(0L)
        if (samples.isEmpty()) {
            samples.addLast(Sample(nowMs, safeBytes))
            return 0L
        }

        val last = samples.last()
        if (nowMs > last.timestampMs || safeBytes > last.totalBytes) {
            samples.addLast(Sample(nowMs, safeBytes))
        }

        while (samples.size > 2 && nowMs - samples.first().timestampMs > windowMs) {
            samples.removeFirst()
        }

        val oldest = samples.first()
        val elapsedMs = nowMs - oldest.timestampMs
        val deltaBytes = (safeBytes - oldest.totalBytes).coerceAtLeast(0L)

        if (elapsedMs < 200L) {
            return lastBps
        }
        val instant = (deltaBytes * 1000L) / elapsedMs
        lastBps = if (lastBps <= 0L) {
            instant
        } else {
            ((lastBps * 0.45) + (instant * 0.55)).toLong().coerceAtLeast(0L)
        }
        return lastBps
    }

    fun reset() = synchronized(lock) {
        samples.clear()
        lastBps = 0L
    }
}

internal data class DownloadPartState(
    val id: Int,
    val start: Long,
    @Volatile var end: Long,
    @Volatile var current: Long = start
) {
    fun remaining(): Long = (end - current + 1L).coerceAtLeast(0L)
}

internal class WorkStealingRangeScheduler(
    val totalBytes: Long,
    initialRanges: List<Pair<Long, Long>>,
    private val minStealSplitBytes: Long = 2L * 1024L * 1024L
) {
    private val lock = Any()
    private val pending = ArrayDeque<DownloadPartState>()
    private val active = mutableListOf<DownloadPartState>()
    private var nextId = 0

    init {
        for ((s, e) in initialRanges) {
            if (s <= e && s >= 0L && e < totalBytes) {
                pending.addLast(DownloadPartState(nextId++, s, e, s))
            }
        }
    }

    fun acquireNext(): DownloadPartState? = synchronized(lock) {
        if (pending.isNotEmpty()) {
            val part = pending.removeFirst()
            active.add(part)
            return part
        }

        val victim = active.maxByOrNull { it.remaining() } ?: return null
        val rem = victim.remaining()
        if (rem < minStealSplitBytes) return null

        val oldEnd = victim.end
        val stealStart = victim.current + (rem / 2L)
        if (stealStart <= victim.current || stealStart > oldEnd) return null

        victim.end = stealStart - 1L
        val stolen = DownloadPartState(nextId++, stealStart, oldEnd, stealStart)
        active.add(stolen)
        return stolen
    }

    fun claimWriteRegion(part: DownloadPartState, requestedBytes: Int): Pair<Long, Int> = synchronized(lock) {
        if (requestedBytes <= 0) return part.current to 0
        val rem = (part.end - part.current + 1L).coerceAtLeast(0L)
        if (rem <= 0L) return part.current to 0
        val toWrite = minOf(requestedBytes.toLong(), rem).toInt()
        val offset = part.current
        part.current += toWrite.toLong()
        offset to toWrite
    }

    fun remainingFor(part: DownloadPartState): Long = synchronized(lock) {
        (part.end - part.current + 1L).coerceAtLeast(0L)
    }

    fun currentRangeFor(part: DownloadPartState): Pair<Long, Long>? = synchronized(lock) {
        if (part.current > part.end) null else (part.current to part.end)
    }

    fun markFinished(part: DownloadPartState) = synchronized(lock) {
        active.remove(part)
        if (part.current <= part.end) {
            pending.addLast(DownloadPartState(nextId++, part.current, part.end, part.current))
        }
    }

    fun snapshotRemainingRanges(): List<Pair<Long, Long>> = synchronized(lock) {
        val raw = mutableListOf<Pair<Long, Long>>()
        for (p in active) {
            if (p.current <= p.end) raw.add(p.current to p.end)
        }
        for (p in pending) {
            if (p.current <= p.end) raw.add(p.current to p.end)
        }
        if (raw.size <= 1) return raw
        raw.sortBy { it.first }
        val merged = mutableListOf<Pair<Long, Long>>()
        var curStart = raw[0].first
        var curEnd = raw[0].second
        for (i in 1 until raw.size) {
            val (s, e) = raw[i]
            if (s <= curEnd + 1L) {
                if (e > curEnd) curEnd = e
            } else {
                merged.add(curStart to curEnd)
                curStart = s
                curEnd = e
            }
        }
        merged.add(curStart to curEnd)
        merged
    }

    fun totalRemainingBytes(): Long = synchronized(lock) {
        var sum = 0L
        for (p in active) sum += p.remaining()
        for (p in pending) sum += p.remaining()
        sum
    }

    companion object {
        fun initialSplit(
            totalBytes: Long,
            partCount: Int,
            minPartBytes: Long = 1024L * 1024L
        ): List<Pair<Long, Long>> {
            if (totalBytes <= 0L) return emptyList()
            val maxBySize = ((totalBytes + minPartBytes - 1L) / minPartBytes).toInt().coerceAtLeast(1)
            val count = partCount.coerceIn(1, 12).coerceAtMost(maxBySize)
            val chunkSize = totalBytes / count
            val result = mutableListOf<Pair<Long, Long>>()
            var start = 0L
            for (i in 0 until count) {
                val end = if (i == count - 1) totalBytes - 1L else (start + chunkSize - 1L)
                result.add(start to end)
                start = end + 1L
            }
            return result
        }
    }
}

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
    private val parallelThreads: Int = 6,
    private val onLiveProgress: ((bytesDownloaded: Long, contentLength: Long, percent: Float, bytesPerSecond: Long) -> Unit)? = null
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
        val speedMeter = RollingSpeedMeter()
        val firstFailure = AtomicReference<Throwable?>(null)
        val hitRateLimit = AtomicBoolean(false)
        val latch = CountDownLatch(workerCount)

        fun emitProgress(force: Boolean = false) {
            val now = System.currentTimeMillis()
            val prev = lastProgressEmitMs.get()
            if (!force && now - prev < 140L) return
            if (!force && !lastProgressEmitMs.compareAndSet(prev, now)) return
            val done = completedCount.get()
            val bytes = totalCachedBytes.get()
            val pct = ((done.toFloat() / totalSegments.toFloat()) * 98f).coerceIn(0f, 98f)
            val bps = speedMeter.record(bytes, now)
            onLiveProgress?.invoke(bytes, C.LENGTH_UNSET.toLong(), pct, bps)
            progressListener?.onProgress(C.LENGTH_UNSET.toLong(), bytes, pct)
        }

        val pool = Executors.newFixedThreadPool(workerCount) { runnable ->
            Thread(runnable, "galx-turbo-hls").apply { isDaemon = true }
        }
        activePool = pool

        try {
            repeat(workerCount) {
                pool.execute {
                    val tempBuf = ByteArray(32 * 1024)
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

        val prefetchedBytes = totalCachedBytes.get()
        fallbackDownloader.download { contentLength, bytesDownloaded, percentDownloaded ->
            val safeBytes = maxOf(prefetchedBytes, bytesDownloaded)
            val safePct = if (percentDownloaded >= 99.9f) 100f else maxOf(98f, percentDownloaded.coerceIn(0f, 100f))
            onLiveProgress?.invoke(safeBytes, contentLength, safePct, 0L)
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
    private val directFilesDir: File,
    private val okHttpClient: OkHttpClient,
    private val rawHeaders: Map<String, String>,
    private val fallbackDownloader: Downloader,
    private val parallelThreads: Int = 8,
    private val onLiveProgress: ((bytesDownloaded: Long, contentLength: Long, percent: Float, bytesPerSecond: Long) -> Unit)? = null
) : Downloader {

    private val cancelled = AtomicBoolean(false)
    private val activeCalls = Collections.newSetFromMap(ConcurrentHashMap<Call, Boolean>())

    @Volatile
    private var activePool: ExecutorService? = null

    override fun download(progressListener: Downloader.ProgressListener?) {
        cancelled.set(false)
        directFilesDir.mkdirs()

        val finalFile = finalFileFor(directFilesDir, request.id)
        if (finalFile.exists() && finalFile.length() > 0L) {
            val len = finalFile.length()
            onLiveProgress?.invoke(len, len, 100f, 0L)
            progressListener?.onProgress(len, len, 100f)
            return
        }

        val partFile = partFileFor(directFilesDir, request.id)
        val stateFile = stateFileFor(directFilesDir, request.id)
        val hasExistingResumeState = partFile.exists() && stateFile.exists()

        val probe = probeRangeSupport(
            url = request.uri.toString(),
            maxAttempts = if (hasExistingResumeState) 3 else 1
        )
        if (cancelled.get()) throw InterruptedException("Download cancelled")

        if (probe == null) {
            if (hasExistingResumeState) {
                throw IOException("Temporary probe failure while resuming download")
            }
            fallbackDownloader.download(progressListener)
            return
        }

        if (probe.totalBytes < MIN_TURBO_PROGRESSIVE_BYTES) {
            fallbackDownloader.download(progressListener)
            return
        }

        val totalBytes = probe.totalBytes
        val workerCount = parallelThreads.coerceIn(2, maxWorkersForUrl(probe.finalUrl))

        val savedRanges = loadSavedRanges(stateFile, totalBytes, partFile)
        val initialRanges = if (!savedRanges.isNullOrEmpty()) {
            savedRanges
        } else {
            WorkStealingRangeScheduler.initialSplit(totalBytes, workerCount)
        }

        val scheduler = WorkStealingRangeScheduler(
            totalBytes = totalBytes,
            initialRanges = initialRanges
        )
        val alreadyDone = (totalBytes - scheduler.totalRemainingBytes()).coerceIn(0L, totalBytes)
        val downloadedBytes = AtomicLong(alreadyDone)
        val lastProgressEmitMs = AtomicLong(0L)
        val lastStateSaveMs = AtomicLong(System.currentTimeMillis())
        val speedMeter = RollingSpeedMeter()
        val firstFailure = AtomicReference<Throwable?>(null)
        val hitRangeRejection = AtomicBoolean(false)

        val raf = RandomAccessFile(partFile, "rw")
        try {
            if (raf.length() != totalBytes) {
                raf.setLength(totalBytes)
            }
            val channel = raf.channel
            val (userAgent, extraHeaders) = GalxDownloadEngine.buildSanitizedHeaders(rawHeaders)

            fun emitProgress(force: Boolean = false) {
                val now = System.currentTimeMillis()
                val prev = lastProgressEmitMs.get()
                if (!force && now - prev < 150L) return
                if (!force && !lastProgressEmitMs.compareAndSet(prev, now)) return
                val bytes = downloadedBytes.get().coerceAtMost(totalBytes)
                val pct = ((bytes.toDouble() / totalBytes.toDouble()) * 100.0).toFloat().coerceIn(0f, 99.9f)
                val bps = speedMeter.record(bytes, now)
                onLiveProgress?.invoke(bytes, totalBytes, pct, bps)
                progressListener?.onProgress(totalBytes, bytes, pct)

                val prevSave = lastStateSaveMs.get()
                if (now - prevSave >= 1800L && lastStateSaveMs.compareAndSet(prevSave, now)) {
                    saveState(stateFile, totalBytes, scheduler.snapshotRemainingRanges())
                }
            }

            emitProgress(force = true)

            fun shouldAbortWorkers(): Boolean =
                cancelled.get() || firstFailure.get() != null || hitRangeRejection.get()

            fun abortActiveCalls() {
                activeCalls.forEach { runCatching { it.cancel() } }
            }

            val latch = CountDownLatch(workerCount)
            val pool = Executors.newFixedThreadPool(workerCount) { r ->
                Thread(r, "galx-1dm-worker").apply { isDaemon = true }
            }
            activePool = pool

            try {
                repeat(workerCount) {
                    pool.execute {
                        val buf = ByteArray(64 * 1024)
                        try {
                            while (!shouldAbortWorkers()) {
                                val part = scheduler.acquireNext() ?: break
                                try {
                                    downloadPartWithRetry(
                                        url = probe.finalUrl,
                                        userAgent = userAgent,
                                        extraHeaders = extraHeaders,
                                        part = part,
                                        scheduler = scheduler,
                                        channel = channel,
                                        buf = buf,
                                        shouldAbort = ::shouldAbortWorkers,
                                        onBytesWritten = { n ->
                                            downloadedBytes.addAndGet(n.toLong())
                                            emitProgress(force = false)
                                        },
                                        onRangeRejected = {
                                            if (hitRangeRejection.compareAndSet(false, true)) {
                                                abortActiveCalls()
                                            }
                                        }
                                    )
                                } finally {
                                    scheduler.markFinished(part)
                                }
                            }
                        } catch (_: InterruptedException) {
                            Thread.currentThread().interrupt()
                        } catch (t: Throwable) {
                            if (!shouldAbortWorkers()) {
                                if (firstFailure.compareAndSet(null, t)) {
                                    abortActiveCalls()
                                }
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
                activeCalls.clear()
            }

            runCatching { channel.force(false) }

            val remainingAfter = scheduler.snapshotRemainingRanges()
            if (cancelled.get()) {
                if (remainingAfter.isNotEmpty()) {
                    saveState(stateFile, totalBytes, remainingAfter)
                }
                throw InterruptedException("Download cancelled")
            }

            if (hitRangeRejection.get()) {
                cleanupFiles(directFilesDir, request.id)
                fallbackDownloader.download(progressListener)
                return
            }

            firstFailure.get()?.let { err ->
                if (remainingAfter.isNotEmpty()) {
                    saveState(stateFile, totalBytes, remainingAfter)
                }
                when (err) {
                    is IOException -> throw err
                    is InterruptedException -> throw err
                    else -> throw IOException(err.message ?: "Direct multi-part download failed", err)
                }
            }

            if (remainingAfter.isNotEmpty()) {
                saveState(stateFile, totalBytes, remainingAfter)
                throw IOException("Incomplete download (${remainingAfter.size} range(s) remaining)")
            }
        } finally {
            runCatching { raf.close() }
        }

        if (!partFile.exists() || partFile.length() != totalBytes) {
            throw IOException("Downloaded file size mismatch (expected=$totalBytes, actual=${partFile.length()})")
        }
        if (finalFile.exists()) finalFile.delete()
        if (!partFile.renameTo(finalFile)) {
            partFile.copyTo(finalFile, overwrite = true)
            partFile.delete()
        }
        stateFile.delete()
        onLiveProgress?.invoke(totalBytes, totalBytes, 100f, 0L)
        progressListener?.onProgress(totalBytes, totalBytes, 100f)
    }

    private fun downloadPartWithRetry(
        url: String,
        userAgent: String,
        extraHeaders: Map<String, String>,
        part: DownloadPartState,
        scheduler: WorkStealingRangeScheduler,
        channel: FileChannel,
        buf: ByteArray,
        shouldAbort: () -> Boolean,
        onBytesWritten: (Int) -> Unit,
        onRangeRejected: () -> Unit
    ) {
        var attempt = 0
        var lastErr: IOException? = null
        val maxAttempts = 6

        while (attempt < maxAttempts) {
            if (cancelled.get()) throw InterruptedException("Download cancelled")
            if (shouldAbort()) return
            val range = scheduler.currentRangeFor(part) ?: return
            val reqStart = range.first
            val reqEnd = range.second

            val reqBuilder = Request.Builder()
                .url(url)
                .header("User-Agent", userAgent)
                .header("Range", "bytes=$reqStart-$reqEnd")
            extraHeaders.forEach { (k, v) -> reqBuilder.header(k, v) }

            val call = okHttpClient.newCall(reqBuilder.build())
            activeCalls.add(call)
            var progressedThisAttempt = false

            try {
                if (shouldAbort()) {
                    call.cancel()
                    return
                }
                call.execute().use { resp ->
                    if (resp.code == 200) {
                        onRangeRejected()
                        return
                    }
                    if (resp.code == 416 && scheduler.remainingFor(part) <= 0L) {
                        return
                    }
                    if (resp.code != 206) {
                        val headerFields = resp.headers.toMultimap()
                        if (resp.code in 400..599) {
                            throw HttpDataSource.InvalidResponseCodeException(
                                resp.code,
                                resp.message,
                                null,
                                headerFields,
                                DataSpec(request.uri),
                                ByteArray(0)
                            )
                        }
                        throw IOException("Unexpected HTTP ${resp.code} for range bytes=$reqStart-$reqEnd")
                    }
                    val body = resp.body ?: throw IOException("Empty response body")
                    body.byteStream().use { input ->
                        while (!shouldAbort()) {
                            val leftNow = scheduler.remainingFor(part)
                            if (leftNow <= 0L) return
                            val toRead = minOf(buf.size.toLong(), leftNow).toInt()
                            val n = input.read(buf, 0, toRead)
                            if (n == -1) break
                            if (n == 0) continue

                            val (writeOffset, toWrite) = scheduler.claimWriteRegion(part, n)
                            if (toWrite <= 0) return

                            writeFully(channel, buf, toWrite, writeOffset)
                            progressedThisAttempt = true
                            onBytesWritten(toWrite)

                            if (toWrite < n || scheduler.remainingFor(part) <= 0L) {
                                return
                            }
                        }
                    }
                }
                if (shouldAbort()) return
                if (scheduler.remainingFor(part) <= 0L) return
                lastErr = IOException("Connection closed early (${scheduler.remainingFor(part)} bytes left)")
            } catch (e: HttpDataSource.InvalidResponseCodeException) {
                if (shouldAbort()) return
                lastErr = e
                if (e.responseCode in 400..499 && e.responseCode != 408 && e.responseCode != 429) {
                    throw e
                }
                if (e.responseCode == 429 || e.responseCode == 503) {
                    Thread.sleep(1000L * (attempt + 1))
                }
            } catch (e: IOException) {
                if (cancelled.get()) throw InterruptedException("Download cancelled")
                if (shouldAbort()) return
                lastErr = e
            } finally {
                activeCalls.remove(call)
            }

            if (shouldAbort()) return
            if (progressedThisAttempt) {
                attempt = 0
            } else {
                attempt++
                if (attempt < maxAttempts) {
                    Thread.sleep(500L * attempt)
                }
            }
        }
        throw lastErr ?: IOException("Failed to complete range for part #${part.id}")
    }

    private fun writeFully(channel: FileChannel, buf: ByteArray, length: Int, startOffset: Long) {
        val bb = ByteBuffer.wrap(buf, 0, length)
        var offset = startOffset
        while (bb.hasRemaining()) {
            val written = channel.write(bb, offset)
            if (written <= 0) throw IOException("Disk write stalled")
            offset += written.toLong()
        }
    }

    override fun cancel() {
        cancelled.set(true)
        activeCalls.forEach { runCatching { it.cancel() } }
        activePool?.shutdownNow()
        fallbackDownloader.cancel()
    }

    override fun remove() {
        cleanupFiles(directFilesDir, request.id)
        fallbackDownloader.remove()
    }

    private data class RangeProbe(val finalUrl: String, val totalBytes: Long)

    private fun probeRangeSupport(url: String, maxAttempts: Int = 1): RangeProbe? {
        val (ua, extra) = GalxDownloadEngine.buildSanitizedHeaders(rawHeaders)
        var attempt = 0
        while (attempt < maxAttempts) {
            if (cancelled.get()) return null
            val reqBuilder = Request.Builder()
                .url(url)
                .header("User-Agent", ua)
                .header("Range", "bytes=0-0")
            extra.forEach { (k, v) -> reqBuilder.header(k, v) }

            val call = okHttpClient.newCall(reqBuilder.build())
            activeCalls.add(call)
            try {
                call.execute().use { resp ->
                    if (resp.code == 206) {
                        val total = parseTotalBytesFromContentRange(resp.header("Content-Range"))
                        if (total > 0L) {
                            return RangeProbe(finalUrl = resp.request.url.toString(), totalBytes = total)
                        }
                        return null
                    }
                    if (resp.code == 200) return null
                }
            } catch (_: Exception) {
                // Retry transient network errors if attempts remain
            } finally {
                activeCalls.remove(call)
            }
            attempt++
            if (attempt < maxAttempts && !cancelled.get()) {
                runCatching { Thread.sleep(500L * attempt) }
            }
        }
        return null
    }

    private fun saveState(stateFile: File, totalBytes: Long, remaining: List<Pair<Long, Long>>) {
        runCatching {
            val obj = JsonObject().apply {
                addProperty("totalBytes", totalBytes)
                val arr = JsonArray()
                for ((s, e) in remaining) {
                    val item = JsonObject()
                    item.addProperty("s", s)
                    item.addProperty("e", e)
                    arr.add(item)
                }
                add("remaining", arr)
            }
            val tmp = File(stateFile.parentFile, "${stateFile.name}.tmp")
            tmp.writeText(obj.toString(), Charsets.UTF_8)
            if (stateFile.exists()) stateFile.delete()
            tmp.renameTo(stateFile)
        }
    }

    private fun loadSavedRanges(stateFile: File, expectedTotalBytes: Long, partFile: File): List<Pair<Long, Long>>? {
        if (!stateFile.exists() || !partFile.exists()) return null
        if (partFile.length() != expectedTotalBytes) return null
        return try {
            val root = JsonParser.parseString(stateFile.readText(Charsets.UTF_8)).asJsonObject
            val savedTotal = root.get("totalBytes")?.asLong ?: return null
            if (savedTotal != expectedTotalBytes) return null
            val arr = root.getAsJsonArray("remaining") ?: return null
            val out = mutableListOf<Pair<Long, Long>>()
            for (el in arr) {
                val o = el.asJsonObject
                val s = o.get("s")?.asLong ?: continue
                val e = o.get("e")?.asLong ?: continue
                if (s in 0L..e && e < expectedTotalBytes) {
                    out.add(s to e)
                }
            }
            out
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        private const val MIN_TURBO_PROGRESSIVE_BYTES = 2L * 1024L * 1024L

        internal fun maxWorkersForUrl(url: String): Int {
            val host = runCatching { URI(url).host?.lowercase().orEmpty() }.getOrDefault("")
            return if (host.contains("pixeldrain")) 4 else 10
        }

        internal fun parseTotalBytesFromContentRange(contentRange: String?): Long {
            if (contentRange.isNullOrBlank()) return -1L
            val slashIdx = contentRange.lastIndexOf('/')
            if (slashIdx == -1 || slashIdx == contentRange.lastIndex) return -1L
            val totalPart = contentRange.substring(slashIdx + 1).trim()
            if (totalPart == "*") return -1L
            return totalPart.toLongOrNull()?.takeIf { it > 0L } ?: -1L
        }

        internal fun safeKey(downloadId: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(downloadId.toByteArray(Charsets.UTF_8))
            return digest.take(16).joinToString("") { "%02x".format(it) }
        }

        internal fun finalFileFor(dir: File, downloadId: String): File = File(dir, "${safeKey(downloadId)}.bin")

        internal fun partFileFor(dir: File, downloadId: String): File = File(dir, "${safeKey(downloadId)}.part")

        internal fun stateFileFor(dir: File, downloadId: String): File = File(dir, "${safeKey(downloadId)}.state.json")

        internal fun cleanupFiles(dir: File, downloadId: String) {
            runCatching { finalFileFor(dir, downloadId).delete() }
            runCatching { partFileFor(dir, downloadId).delete() }
            runCatching { stateFileFor(dir, downloadId).delete() }
        }
    }
}
