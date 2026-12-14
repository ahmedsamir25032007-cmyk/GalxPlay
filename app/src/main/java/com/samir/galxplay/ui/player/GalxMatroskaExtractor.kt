package com.samir.galxplay.ui.player

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.extractor.ChunkIndex
import androidx.media3.extractor.Extractor
import androidx.media3.extractor.ExtractorInput
import androidx.media3.extractor.ExtractorOutput
import androidx.media3.extractor.PositionHolder
import androidx.media3.extractor.SeekMap
import androidx.media3.extractor.SeekPoint
import androidx.media3.extractor.TrackOutput
import androidx.media3.extractor.mkv.MatroskaExtractor
import kotlin.math.min

/**
 * Wraps Media3's MatroskaExtractor so MKV files whose initial SeekHead omits Cues
 * (e.g. chained trailing SeekHead or muxers that append Cues at EOF) remain smoothly seekable
 * instead of resetting back to 00:00.
 */
@OptIn(UnstableApi::class)
class GalxMatroskaExtractor(
    private val delegate: MatroskaExtractor
) : Extractor {

    private var realOutput: ExtractorOutput? = null

    private var headerInspected = false
    private var tailScanState = TailScanState.NONE
    private var targetTailScanOffset = -1L

    private var segmentContentPos = -1L
    private var firstClusterPos = -1L
    private var timecodeScaleNs = DEFAULT_TIMECODE_SCALE_NS
    private var knownFileLength = C.LENGTH_UNSET.toLong()

    private var parsedCueTimesUs: LongArray? = null
    private var parsedCueOffsets: LongArray? = null

    private var pendingClusterResync = false

    private enum class TailScanState {
        NONE,
        SEEKING_TAIL,
        SEEKING_EXACT_CUES,
        RETURNING_TO_START,
        DONE
    }

    override fun sniff(input: ExtractorInput): Boolean = delegate.sniff(input)

    override fun init(output: ExtractorOutput) {
        realOutput = output
        delegate.init(InterceptingExtractorOutput(output))
    }

    override fun read(input: ExtractorInput, seekPosition: PositionHolder): Int {
        if (knownFileLength <= 0L && input.length > 0L) {
            knownFileLength = input.length
        }

        // After any non-zero seek, verify we are aligned on an MKV Cluster header (1F 43 B6 75)
        if (pendingClusterResync) {
            pendingClusterResync = false
            alignToNextClusterIfNeeded(input)
        }

        // One-time header inspection at byte 0 before delegate starts parsing
        if (!headerInspected && input.position == 0L) {
            headerInspected = true
            val fileLen = input.length
            if (fileLen > MIN_TAIL_SCAN_FILE_SIZE) {
                val headBuf = peekUpTo(input, HEADER_PEEK_BYTES)
                val info = MatroskaHeaderScanner.inspectHeader(headBuf)
                segmentContentPos = info.segmentContentPos
                firstClusterPos = info.firstClusterPos
                timecodeScaleNs = info.timecodeScaleNs

                if (info.isMkv && !info.seekHeadHasCues && info.segmentContentPos > 0L) {
                    val tailStart = (fileLen - TAIL_SCAN_BYTES).coerceAtLeast(info.segmentContentPos)
                    tailScanState = TailScanState.SEEKING_TAIL
                    targetTailScanOffset = tailStart
                    seekPosition.position = tailStart
                    return Extractor.RESULT_SEEK
                }
            }
            tailScanState = TailScanState.DONE
        }

        // Handle tail Cues scan before handing stream back to delegate at byte 0
        when (tailScanState) {
            TailScanState.SEEKING_TAIL -> {
                val tailBuf = readUpTo(input, TAIL_SCAN_BYTES)
                val cues = MatroskaHeaderScanner.parseCuesFromBuffer(
                    buf = tailBuf,
                    segmentContentPos = segmentContentPos,
                    timecodeScaleNs = timecodeScaleNs,
                    fileLength = knownFileLength
                )
                if (cues != null) {
                    parsedCueTimesUs = cues.first
                    parsedCueOffsets = cues.second
                    tailScanState = TailScanState.RETURNING_TO_START
                    seekPosition.position = 0L
                    return Extractor.RESULT_SEEK
                }

                // If Cues were larger than 512KB, check trailing SeekHead for exact Cues offset
                val exactCuesOffset = MatroskaHeaderScanner.findCuesOffsetInTrailingSeekHead(
                    buf = tailBuf,
                    segmentContentPos = segmentContentPos,
                    fileLength = knownFileLength
                )
                if (exactCuesOffset > 0L && exactCuesOffset < targetTailScanOffset) {
                    tailScanState = TailScanState.SEEKING_EXACT_CUES
                    targetTailScanOffset = exactCuesOffset
                    seekPosition.position = exactCuesOffset
                    return Extractor.RESULT_SEEK
                }

                tailScanState = TailScanState.RETURNING_TO_START
                seekPosition.position = 0L
                return Extractor.RESULT_SEEK
            }

            TailScanState.SEEKING_EXACT_CUES -> {
                val cueBuf = readUpTo(input, MAX_EXACT_CUES_BYTES)
                val cues = MatroskaHeaderScanner.parseCuesFromBuffer(
                    buf = cueBuf,
                    segmentContentPos = segmentContentPos,
                    timecodeScaleNs = timecodeScaleNs,
                    fileLength = knownFileLength
                )
                if (cues != null) {
                    parsedCueTimesUs = cues.first
                    parsedCueOffsets = cues.second
                }
                tailScanState = TailScanState.RETURNING_TO_START
                seekPosition.position = 0L
                return Extractor.RESULT_SEEK
            }

            TailScanState.RETURNING_TO_START -> {
                tailScanState = TailScanState.DONE
                // Now positioned cleanly at 0L -> fall through to delegate
            }

            TailScanState.NONE, TailScanState.DONE -> Unit
        }

        return delegate.read(input, seekPosition)
    }

    override fun seek(position: Long, timeUs: Long) {
        pendingClusterResync = position > 0L && (segmentContentPos <= 0L || position >= segmentContentPos)
        delegate.seek(position, timeUs)
    }

    override fun release() {
        delegate.release()
    }

    private fun alignToNextClusterIfNeeded(input: ExtractorInput) {
        val magic = ByteArray(4)
        val peeked = peekExact(input, magic, 4)
        if (peeked < 4) return
        if (isClusterHeader(magic, 0)) {
            return
        }

        // Scan forward up to 4MB to snap onto the next valid MKV Cluster element
        val chunk = ByteArray(CLUSTER_RESYNC_CHUNK)
        var scanned = 0
        while (scanned < MAX_CLUSTER_RESYNC_BYTES) {
            val got = peekExact(input, chunk, chunk.size)
            if (got < 6) return
            val idx = findValidClusterOffset(chunk, got)
            if (idx >= 0) {
                if (idx > 0) {
                    input.skipFully(idx)
                }
                return
            }
            val advance = (got - 8).coerceAtLeast(1)
            input.skipFully(advance)
            scanned += advance
        }
    }

    private inner class InterceptingExtractorOutput(
        private val downstream: ExtractorOutput
    ) : ExtractorOutput {

        override fun track(id: Int, type: Int): TrackOutput = downstream.track(id, type)

        override fun endTracks() = downstream.endTracks()

        override fun seekMap(seekMap: SeekMap) {
            if (seekMap.isSeekable) {
                downstream.seekMap(seekMap)
                return
            }

            val durUs = seekMap.durationUs
            val times = parsedCueTimesUs
            val offsets = parsedCueOffsets

            // 1. Best case: build exact frame-accurate ChunkIndex from tail Cues
            if (times != null && offsets != null && times.size >= 2 && knownFileLength > 0L) {
                val chunkIndex = MatroskaHeaderScanner.buildChunkIndex(
                    timesUs = times,
                    offsets = offsets,
                    fileLength = knownFileLength,
                    fallbackDurationUs = durUs
                )
                downstream.seekMap(chunkIndex)
                return
            }

            // 2. Fallback: MKV has no Cues anywhere -> approximate byte seek + Cluster resync
            val dataStart = firstClusterPos.takeIf { it > 0L }
                ?: segmentContentPos.takeIf { it > 0L }
                ?: 0L
            if (durUs > 0L && knownFileLength > dataStart + 65536L) {
                downstream.seekMap(
                    ApproximateClusterSeekMap(
                        dataStartOffset = dataStart,
                        fileLength = knownFileLength,
                        durationUs = durUs
                    )
                )
                return
            }

            downstream.seekMap(seekMap)
        }
    }

    private class ApproximateClusterSeekMap(
        private val dataStartOffset: Long,
        private val fileLength: Long,
        private val durationUs: Long
    ) : SeekMap {
        override fun isSeekable(): Boolean = true
        override fun getDurationUs(): Long = durationUs
        override fun getSeekPoints(timeUs: Long): SeekMap.SeekPoints {
            val clampedTime = timeUs.coerceIn(0L, durationUs)
            val usableBytes = (fileLength - dataStartOffset - 65536L).coerceAtLeast(0L)
            val ratio = clampedTime.toDouble() / durationUs.toDouble()
            val targetOffset = dataStartOffset + (usableBytes * ratio).toLong()
            val point = SeekPoint(clampedTime, targetOffset.coerceIn(dataStartOffset, fileLength - 1L))
            return SeekMap.SeekPoints(point)
        }
    }

    companion object {
        private const val DEFAULT_TIMECODE_SCALE_NS = 1_000_000L
        private const val HEADER_PEEK_BYTES = 16 * 1024
        private const val TAIL_SCAN_BYTES = 512 * 1024
        private const val MAX_EXACT_CUES_BYTES = 1024 * 1024
        private const val MIN_TAIL_SCAN_FILE_SIZE = 128L * 1024L
        private const val CLUSTER_RESYNC_CHUNK = 32 * 1024
        private const val MAX_CLUSTER_RESYNC_BYTES = 4 * 1024 * 1024

        private fun peekUpTo(input: ExtractorInput, maxBytes: Int): ByteArray {
            val cap = if (input.length > 0L) min(maxBytes.toLong(), input.length).toInt() else maxBytes
            val buf = ByteArray(cap)
            var total = 0
            while (total < cap) {
                val n = input.peek(buf, total, cap - total)
                if (n == C.RESULT_END_OF_INPUT || n <= 0) break
                total += n
            }
            input.resetPeekPosition()
            return if (total == cap) buf else buf.copyOf(total)
        }

        private fun peekExact(input: ExtractorInput, out: ByteArray, length: Int): Int {
            var total = 0
            while (total < length) {
                val n = input.peek(out, total, length - total)
                if (n == C.RESULT_END_OF_INPUT || n <= 0) break
                total += n
            }
            input.resetPeekPosition()
            return total
        }

        private fun readUpTo(input: ExtractorInput, maxBytes: Int): ByteArray {
            val remaining = if (input.length > 0L) (input.length - input.position).coerceAtLeast(0L) else maxBytes.toLong()
            val cap = min(maxBytes.toLong(), remaining).toInt()
            if (cap <= 0) return ByteArray(0)
            val buf = ByteArray(cap)
            var total = 0
            while (total < cap) {
                val n = input.read(buf, total, cap - total)
                if (n == C.RESULT_END_OF_INPUT || n <= 0) break
                total += n
            }
            return if (total == cap) buf else buf.copyOf(total)
        }

        private fun isClusterHeader(buf: ByteArray, offset: Int): Boolean {
            return offset + 3 < buf.size &&
                buf[offset] == 0x1F.toByte() &&
                buf[offset + 1] == 0x43.toByte() &&
                buf[offset + 2] == 0xB6.toByte() &&
                buf[offset + 3] == 0x75.toByte()
        }

        private fun findValidClusterOffset(buf: ByteArray, limit: Int): Int {
            var i = 0
            val maxStart = limit - 6
            while (i <= maxStart) {
                if (isClusterHeader(buf, i)) {
                    val sizeVint = MatroskaHeaderScanner.readDataVint(buf, i + 4, limit)
                    if (sizeVint != null) {
                        val contentStart = i + 4 + sizeVint.second
                        // Valid Cluster almost always starts with Timecode (0xE7) or Position (0xA7)
                        if (contentStart < limit &&
                            (buf[contentStart] == 0xE7.toByte() || buf[contentStart] == 0xA7.toByte())
                        ) {
                            return i
                        }
                    }
                }
                i++
            }
            return -1
        }
    }
}

internal data class MatroskaHeaderInfo(
    val isMkv: Boolean,
    val segmentContentPos: Long,
    val firstClusterPos: Long,
    val timecodeScaleNs: Long,
    val seekHeadHasCues: Boolean
)

internal object MatroskaHeaderScanner {
    private val EBML_ID = byteArrayOf(0x1A, 0x45, 0xDF.toByte(), 0xA3.toByte())
    private val SEGMENT_ID = byteArrayOf(0x18, 0x53, 0x80.toByte(), 0x67)
    private val SEEKHEAD_ID = byteArrayOf(0x11, 0x4D, 0x9B.toByte(), 0x74)
    private val INFO_ID = byteArrayOf(0x15, 0x49, 0xA9.toByte(), 0x66)
    private val CUES_ID = byteArrayOf(0x1C, 0x53, 0xBB.toByte(), 0x6B)
    private val CLUSTER_ID = byteArrayOf(0x1F, 0x43, 0xB6.toByte(), 0x75)

    private const val ID_TIMECODE_SCALE = 0x2AD7B1L
    private const val ID_SEEK = 0x4DBBL
    private const val ID_SEEK_ID = 0x53ABL
    private const val ID_SEEK_POSITION = 0x53ACL
    private const val ID_CUES_LONG = 0x1C53BB6BL
    private const val ID_CUE_POINT = 0xBBL
    private const val ID_CUE_TIME = 0xB3L
    private const val ID_CUE_TRACK_POSITIONS = 0xB7L
    private const val ID_CUE_CLUSTER_POSITION = 0xF1L

    fun inspectHeader(buf: ByteArray): MatroskaHeaderInfo {
        if (buf.size < 32 || !matchesAt(buf, 0, EBML_ID)) {
            return MatroskaHeaderInfo(false, -1L, -1L, 1_000_000L, false)
        }

        val segIdx = indexOfBytes(buf, SEGMENT_ID, 4, min(buf.size, 256))
        if (segIdx < 0) {
            return MatroskaHeaderInfo(true, -1L, -1L, 1_000_000L, false)
        }
        val segSizeVint = readDataVint(buf, segIdx + 4, buf.size)
            ?: return MatroskaHeaderInfo(true, -1L, -1L, 1_000_000L, false)
        val segmentContentPos = (segIdx + 4 + segSizeVint.second).toLong()

        var seekHeadHasCues = false
        val shIdx = indexOfBytes(buf, SEEKHEAD_ID, segmentContentPos.toInt(), min(buf.size, 4096))
        if (shIdx >= 0) {
            val shSizeVint = readDataVint(buf, shIdx + 4, buf.size)
            if (shSizeVint != null && shSizeVint.first > 0L) {
                val shStart = shIdx + 4 + shSizeVint.second
                val shEnd = min(buf.size, (shStart + shSizeVint.first).toInt())
                seekHeadHasCues = indexOfBytes(buf, CUES_ID, shStart, shEnd) >= 0
            }
        }

        // Also check if Cues is already right at the start of the file
        if (!seekHeadHasCues && indexOfBytes(buf, CUES_ID, segmentContentPos.toInt(), buf.size) >= 0) {
            seekHeadHasCues = true
        }

        var timecodeScaleNs = 1_000_000L
        val infoIdx = indexOfBytes(buf, INFO_ID, segmentContentPos.toInt(), buf.size)
        if (infoIdx >= 0) {
            val infoSizeVint = readDataVint(buf, infoIdx + 4, buf.size)
            if (infoSizeVint != null && infoSizeVint.first > 0L) {
                val start = infoIdx + 4 + infoSizeVint.second
                val end = min(buf.size, (start + infoSizeVint.first).toInt())
                val parsedScale = parseTimecodeScale(buf, start, end)
                if (parsedScale > 0L) {
                    timecodeScaleNs = parsedScale
                }
            }
        }

        val clusterIdx = indexOfBytes(buf, CLUSTER_ID, segmentContentPos.toInt(), buf.size)
        return MatroskaHeaderInfo(
            isMkv = true,
            segmentContentPos = segmentContentPos,
            firstClusterPos = clusterIdx.toLong(),
            timecodeScaleNs = timecodeScaleNs,
            seekHeadHasCues = seekHeadHasCues
        )
    }

    fun findCuesOffsetInTrailingSeekHead(
        buf: ByteArray,
        segmentContentPos: Long,
        fileLength: Long
    ): Long {
        if (buf.isEmpty() || segmentContentPos <= 0L) return -1L
        var searchFrom = 0
        while (searchFrom < buf.size - 8) {
            val shIdx = indexOfBytes(buf, SEEKHEAD_ID, searchFrom, buf.size)
            if (shIdx < 0) break
            val shSize = readDataVint(buf, shIdx + 4, buf.size)
            if (shSize != null && shSize.first > 0L && shSize.first < 65536L) {
                val start = shIdx + 4 + shSize.second
                val end = min(buf.size, (start + shSize.first).toInt())
                val relPos = parseSeekHeadForCues(buf, start, end)
                if (relPos >= 0L) {
                    val absPos = segmentContentPos + relPos
                    if (absPos in segmentContentPos until fileLength) {
                        return absPos
                    }
                }
            }
            searchFrom = shIdx + 4
        }
        return -1L
    }

    fun parseCuesFromBuffer(
        buf: ByteArray,
        segmentContentPos: Long,
        timecodeScaleNs: Long,
        fileLength: Long
    ): Pair<LongArray, LongArray>? {
        if (buf.size < 16 || segmentContentPos <= 0L) return null
        var searchFrom = 0
        while (searchFrom < buf.size - 12) {
            val cuesIdx = indexOfBytes(buf, CUES_ID, searchFrom, buf.size)
            if (cuesIdx < 0) return null

            val cuesSize = readDataVint(buf, cuesIdx + 4, buf.size)
            if (cuesSize != null && (cuesSize.first == -1L || cuesSize.first >= 10L)) {
                val contentStart = cuesIdx + 4 + cuesSize.second
                val contentEnd = if (cuesSize.first > 0L) {
                    min(buf.size, (contentStart + cuesSize.first).toInt())
                } else {
                    buf.size
                }
                val parsed = parseCuePoints(
                    buf = buf,
                    start = contentStart,
                    end = contentEnd,
                    segmentContentPos = segmentContentPos,
                    timecodeScaleNs = timecodeScaleNs,
                    fileLength = fileLength
                )
                if (parsed != null) {
                    return parsed
                }
            }
            searchFrom = cuesIdx + 4
        }
        return null
    }

    @OptIn(UnstableApi::class)
    fun buildChunkIndex(
        timesUs: LongArray,
        offsets: LongArray,
        fileLength: Long,
        fallbackDurationUs: Long
    ): ChunkIndex {
        val count = timesUs.size
        val sizes = IntArray(count)
        val durationsUs = LongArray(count)

        for (i in 0 until count) {
            val nextOffset = if (i + 1 < count) offsets[i + 1] else fileLength
            sizes[i] = (nextOffset - offsets[i]).coerceIn(1L, Int.MAX_VALUE.toLong()).toInt()

            val nextTime = if (i + 1 < count) {
                timesUs[i + 1]
            } else {
                if (fallbackDurationUs > timesUs[i]) fallbackDurationUs else timesUs[i] + 1_000_000L
            }
            durationsUs[i] = (nextTime - timesUs[i]).coerceAtLeast(1L)
        }
        return ChunkIndex(sizes, offsets, durationsUs, timesUs)
    }

    private fun parseCuePoints(
        buf: ByteArray,
        start: Int,
        end: Int,
        segmentContentPos: Long,
        timecodeScaleNs: Long,
        fileLength: Long
    ): Pair<LongArray, LongArray>? {
        val pairs = ArrayList<Pair<Long, Long>>(256)
        var pos = start

        while (pos < end - 2) {
            val idVint = readIdVint(buf, pos, end) ?: break
            val elemId = idVint.first
            pos += idVint.second
            val sizeVint = readDataVint(buf, pos, end) ?: break
            val elemSize = sizeVint.first
            pos += sizeVint.second
            if (elemSize < 0L || pos + elemSize > end) break
            val elemEnd = pos + elemSize.toInt()

            if (elemId == ID_CUE_POINT) {
                var cueTime = -1L
                var clusterRelPos = -1L
                var p = pos
                while (p < elemEnd - 1) {
                    val subId = readIdVint(buf, p, elemEnd) ?: break
                    p += subId.second
                    val subSize = readDataVint(buf, p, elemEnd) ?: break
                    p += subSize.second
                    if (subSize.first < 0L || p + subSize.first > elemEnd) break
                    val subEnd = p + subSize.first.toInt()

                    when (subId.first) {
                        ID_CUE_TIME -> {
                            cueTime = readUnsignedInt(buf, p, subSize.first.toInt())
                        }
                        ID_CUE_TRACK_POSITIONS -> {
                            if (clusterRelPos < 0L) {
                                clusterRelPos = parseCueTrackPosition(buf, p, subEnd)
                            }
                        }
                    }
                    p = subEnd
                }

                if (cueTime >= 0L && clusterRelPos >= 0L) {
                    val absOffset = segmentContentPos + clusterRelPos
                    if (absOffset in segmentContentPos until fileLength) {
                        val timeUs = (cueTime * timecodeScaleNs) / 1000L
                        pairs.add(timeUs to absOffset)
                    }
                }
            } else if (pairs.isNotEmpty()) {
                // Reached next top-level element after Cues
                break
            } else {
                // False positive 1C 53 BB 6B inside non-Cue bytes
                return null
            }

            pos = elemEnd
        }

        if (pairs.size < 2) return null

        pairs.sortBy { it.first }
        val dedupTimes = ArrayList<Long>(pairs.size)
        val dedupOffsets = ArrayList<Long>(pairs.size)
        var lastTime = -1L
        for ((t, o) in pairs) {
            if (t > lastTime) {
                dedupTimes.add(t)
                dedupOffsets.add(o)
                lastTime = t
            }
        }
        if (dedupTimes.size < 2) return null

        return dedupTimes.toLongArray() to dedupOffsets.toLongArray()
    }

    private fun parseCueTrackPosition(buf: ByteArray, start: Int, end: Int): Long {
        var p = start
        while (p < end - 1) {
            val id = readIdVint(buf, p, end) ?: break
            p += id.second
            val size = readDataVint(buf, p, end) ?: break
            p += size.second
            if (size.first < 0L || p + size.first > end) break
            val subEnd = p + size.first.toInt()
            if (id.first == ID_CUE_CLUSTER_POSITION) {
                return readUnsignedInt(buf, p, size.first.toInt())
            }
            p = subEnd
        }
        return -1L
    }

    private fun parseSeekHeadForCues(buf: ByteArray, start: Int, end: Int): Long {
        var pos = start
        while (pos < end - 2) {
            val id = readIdVint(buf, pos, end) ?: break
            pos += id.second
            val size = readDataVint(buf, pos, end) ?: break
            pos += size.second
            if (size.first < 0L || pos + size.first > end) break
            val elemEnd = pos + size.first.toInt()

            if (id.first == ID_SEEK) {
                var seekId = -1L
                var seekPos = -1L
                var p = pos
                while (p < elemEnd - 1) {
                    val subId = readIdVint(buf, p, elemEnd) ?: break
                    p += subId.second
                    val subSize = readDataVint(buf, p, elemEnd) ?: break
                    p += subSize.second
                    if (subSize.first < 0L || p + subSize.first > elemEnd) break
                    val subEnd = p + subSize.first.toInt()
                    when (subId.first) {
                        ID_SEEK_ID -> seekId = readUnsignedInt(buf, p, subSize.first.toInt())
                        ID_SEEK_POSITION -> seekPos = readUnsignedInt(buf, p, subSize.first.toInt())
                    }
                    p = subEnd
                }
                if (seekId == ID_CUES_LONG && seekPos >= 0L) {
                    return seekPos
                }
            }
            pos = elemEnd
        }
        return -1L
    }

    private fun parseTimecodeScale(buf: ByteArray, start: Int, end: Int): Long {
        var pos = start
        while (pos < end - 2) {
            val id = readIdVint(buf, pos, end) ?: break
            pos += id.second
            val size = readDataVint(buf, pos, end) ?: break
            pos += size.second
            if (size.first < 0L || pos + size.first > end) break
            val elemEnd = pos + size.first.toInt()
            if (id.first == ID_TIMECODE_SCALE) {
                return readUnsignedInt(buf, pos, size.first.toInt())
            }
            pos = elemEnd
        }
        return -1L
    }

    /** Reads an EBML Element ID VINT (preserving leading marker bit). */
    fun readIdVint(buf: ByteArray, offset: Int, limit: Int): Pair<Long, Int>? {
        if (offset >= limit) return null
        val first = buf[offset].toInt() and 0xFF
        if (first == 0) return null
        val leadingZeros = Integer.numberOfLeadingZeros(first) - 24
        val len = leadingZeros + 1
        if (len > 4 || offset + len > limit) return null
        var value = first.toLong()
        for (i in 1 until len) {
            value = (value shl 8) or (buf[offset + i].toInt() and 0xFF).toLong()
        }
        return value to len
    }

    /** Reads an EBML Data Size VINT (masking out marker bit; returns -1L for unknown size). */
    fun readDataVint(buf: ByteArray, offset: Int, limit: Int): Pair<Long, Int>? {
        if (offset >= limit) return null
        val first = buf[offset].toInt() and 0xFF
        if (first == 0) return null
        val leadingZeros = Integer.numberOfLeadingZeros(first) - 24
        val len = leadingZeros + 1
        if (len > 8 || offset + len > limit) return null
        val mask = (0xFF ushr len)
        var value = (first and mask).toLong()
        for (i in 1 until len) {
            value = (value shl 8) or (buf[offset + i].toInt() and 0xFF).toLong()
        }
        val allOnes = (1L shl (7 * len)) - 1L
        return (if (value == allOnes) -1L else value) to len
    }

    private fun readUnsignedInt(buf: ByteArray, offset: Int, length: Int): Long {
        if (length <= 0 || length > 8 || offset + length > buf.size) return -1L
        var v = 0L
        for (i in 0 until length) {
            v = (v shl 8) or (buf[offset + i].toInt() and 0xFF).toLong()
        }
        return v
    }

    private fun matchesAt(buf: ByteArray, offset: Int, target: ByteArray): Boolean {
        if (offset < 0 || offset + target.size > buf.size) return false
        for (i in target.indices) {
            if (buf[offset + i] != target[i]) return false
        }
        return true
    }

    private fun indexOfBytes(buf: ByteArray, target: ByteArray, start: Int, end: Int): Int {
        val last = min(end, buf.size) - target.size
        if (start < 0 || last < start) return -1
        var i = start
        while (i <= last) {
            if (buf[i] == target[0] && matchesAt(buf, i, target)) {
                return i
            }
            i++
        }
        return -1
    }
}
