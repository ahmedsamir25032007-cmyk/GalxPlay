package com.samir.galxplay.data

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.samir.galxplay.domain.model.Episode
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.domain.model.MediaType
import java.io.File

data class WatchHistoryEntry(
    val mediaItem: MediaItem,
    val targetUrl: String,
    val episodeId: String? = null,
    val season: Int? = null,
    val episodeNumber: Int? = null,
    val episodeTitle: String? = null,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val updatedAtMs: Long = 0L
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) {
            (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }

    val isCompleted: Boolean
        get() = durationMs > 0L && positionMs >= (durationMs * WatchHistoryStore.COMPLETION_THRESHOLD).toLong()

    val badgeLabel: String
        get() = if (season != null && episodeNumber != null) {
            "S${season} · E${episodeNumber}"
        } else {
            mediaItem.quality
        }
}

private data class ResumePoint(
    val positionMs: Long,
    val durationMs: Long
)

private data class WatchHistoryState(
    val entries: MutableList<WatchHistoryEntry>,
    val resumePoints: MutableMap<String, ResumePoint>
)

/**
 * Persists Continue Watching history and per-movie / per-episode playback positions locally.
 */
class WatchHistoryStore(
    private val storageFile: File
) {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()
    private val lock = Any()

    fun listContinueWatching(): List<WatchHistoryEntry> = synchronized(lock) {
        readStateLocked().entries
            .filter { it.positionMs >= MIN_RESUME_MS && !it.isCompleted }
            .sortedByDescending { it.updatedAtMs }
    }

    fun getLatestEntryForTitle(mediaItem: MediaItem): WatchHistoryEntry? = synchronized(lock) {
        val key = titleKey(mediaItem.providerId, mediaItem.id)
        readStateLocked().entries.firstOrNull {
            titleKey(it.mediaItem.providerId, it.mediaItem.id) == key
        }
    }

    fun getResumePositionMs(
        providerId: String,
        mediaId: String,
        episodeId: String? = null
    ): Long = synchronized(lock) {
        val key = targetKey(providerId, mediaId, episodeId)
        val point = readStateLocked().resumePoints[key] ?: return 0L
        if (point.positionMs < MIN_RESUME_MS) return 0L
        if (point.durationMs > 0L && point.positionMs >= (point.durationMs * COMPLETION_THRESHOLD).toLong()) {
            return 0L
        }
        point.positionMs
    }

    fun saveProgress(
        mediaItem: MediaItem,
        episode: Episode?,
        positionMs: Long,
        durationMs: Long,
        nowMs: Long = System.currentTimeMillis()
    ) = synchronized(lock) {
        val safePos = positionMs.coerceAtLeast(0L)
        val safeDur = durationMs.coerceAtLeast(0L)
        if (safePos < MIN_RESUME_MS && safeDur <= 0L) return@synchronized

        val state = readStateLocked()
        val rKey = targetKey(mediaItem.providerId, mediaItem.id, episode?.id)
        state.resumePoints[rKey] = ResumePoint(positionMs = safePos, durationMs = safeDur)

        val tKey = titleKey(mediaItem.providerId, mediaItem.id)
        state.entries.removeAll { titleKey(it.mediaItem.providerId, it.mediaItem.id) == tKey }
        state.entries.add(
            0,
            WatchHistoryEntry(
                mediaItem = mediaItem,
                targetUrl = episode?.url ?: mediaItem.url,
                episodeId = episode?.id,
                season = episode?.season,
                episodeNumber = episode?.number,
                episodeTitle = episode?.title,
                positionMs = safePos,
                durationMs = safeDur,
                updatedAtMs = nowMs
            )
        )

        if (state.entries.size > MAX_ENTRIES) {
            state.entries.subList(MAX_ENTRIES, state.entries.size).clear()
        }
        writeStateLocked(state)
    }

    fun removeTitle(providerId: String, mediaId: String): Boolean = synchronized(lock) {
        val state = readStateLocked()
        val tKey = titleKey(providerId, mediaId)
        val prefix = "$tKey::"
        val removedEntry = state.entries.removeAll {
            titleKey(it.mediaItem.providerId, it.mediaItem.id) == tKey
        }
        val removedPoints = state.resumePoints.keys.removeAll { it.startsWith(prefix) }
        if (removedEntry || removedPoints) {
            writeStateLocked(state)
            true
        } else {
            false
        }
    }

    private fun readStateLocked(): WatchHistoryState {
        if (!storageFile.exists()) {
            return WatchHistoryState(mutableListOf(), linkedMapOf())
        }
        return try {
            val text = storageFile.readText(Charsets.UTF_8)
            val parsed = JsonParser.parseString(text)
            if (!parsed.isJsonObject) {
                return WatchHistoryState(mutableListOf(), linkedMapOf())
            }
            val root = parsed.asJsonObject
            val entries = mutableListOf<WatchHistoryEntry>()
            val entriesArr = root.get("entries")?.takeIf { it.isJsonArray }?.asJsonArray
            if (entriesArr != null) {
                for (el in entriesArr) {
                    if (!el.isJsonObject) continue
                    parseEntry(el.asJsonObject)?.let(entries::add)
                }
            }

            val resumePoints = linkedMapOf<String, ResumePoint>()
            val resumeObj = root.get("resumePoints")?.takeIf { it.isJsonObject }?.asJsonObject
            if (resumeObj != null) {
                for ((k, v) in resumeObj.entrySet()) {
                    if (!v.isJsonObject) continue
                    val po = v.asJsonObject
                    resumePoints[k] = ResumePoint(
                        positionMs = po.longOr("positionMs", 0L),
                        durationMs = po.longOr("durationMs", 0L)
                    )
                }
            }
            WatchHistoryState(entries, resumePoints)
        } catch (_: Exception) {
            WatchHistoryState(mutableListOf(), linkedMapOf())
        }
    }

    private fun writeStateLocked(state: WatchHistoryState) {
        storageFile.parentFile?.let { parent ->
            if (!parent.exists()) parent.mkdirs()
        }
        val root = JsonObject()
        val entriesArr = JsonArray()
        for (entry in state.entries) {
            val item = entry.mediaItem
            val itemObj = JsonObject().apply {
                addProperty("id", item.id)
                addProperty("title", item.title)
                addProperty("url", item.url)
                addProperty("posterUrl", item.posterUrl)
                addProperty("backdropUrl", item.backdropUrl)
                addProperty("type", item.type.name)
                addProperty("year", item.year)
                addProperty("quality", item.quality)
                add("languages", toJsonArray(item.languages))
                add("genres", toJsonArray(item.genres))
                addProperty("rating", item.rating)
                addProperty("synopsis", item.synopsis)
                addProperty("providerId", item.providerId)
                addProperty("imdbId", item.imdbId)
            }
            val entryObj = JsonObject().apply {
                add("mediaItem", itemObj)
                addProperty("targetUrl", entry.targetUrl)
                entry.episodeId?.let { addProperty("episodeId", it) }
                entry.season?.let { addProperty("season", it) }
                entry.episodeNumber?.let { addProperty("episodeNumber", it) }
                entry.episodeTitle?.let { addProperty("episodeTitle", it) }
                addProperty("positionMs", entry.positionMs)
                addProperty("durationMs", entry.durationMs)
                addProperty("updatedAtMs", entry.updatedAtMs)
            }
            entriesArr.add(entryObj)
        }
        root.add("entries", entriesArr)

        val resumeObj = JsonObject()
        for ((k, point) in state.resumePoints) {
            val po = JsonObject().apply {
                addProperty("positionMs", point.positionMs)
                addProperty("durationMs", point.durationMs)
            }
            resumeObj.add(k, po)
        }
        root.add("resumePoints", resumeObj)

        writeAtomicText(storageFile, gson.toJson(root))
    }

    private fun parseEntry(o: JsonObject): WatchHistoryEntry? {
        val itemObj = o.get("mediaItem")?.takeIf { it.isJsonObject }?.asJsonObject ?: return null
        val id = itemObj.str("id")
        val title = itemObj.str("title")
        val url = itemObj.str("url")
        if (id.isBlank() || title.isBlank() || url.isBlank()) return null

        val type = when (itemObj.str("type").uppercase()) {
            "SERIES" -> MediaType.SERIES
            else -> MediaType.MOVIE
        }
        val item = MediaItem(
            id = id,
            title = title,
            url = url,
            posterUrl = itemObj.str("posterUrl"),
            backdropUrl = itemObj.str("backdropUrl"),
            type = type,
            year = itemObj.str("year"),
            quality = itemObj.str("quality").ifBlank { "HD" },
            languages = itemObj.strList("languages"),
            genres = itemObj.strList("genres"),
            rating = itemObj.str("rating"),
            synopsis = itemObj.str("synopsis"),
            providerId = itemObj.str("providerId").ifBlank { "custom" },
            imdbId = itemObj.str("imdbId")
        )
        return WatchHistoryEntry(
            mediaItem = item,
            targetUrl = o.str("targetUrl").ifBlank { item.url },
            episodeId = o.str("episodeId").takeIf { it.isNotBlank() },
            season = o.intOrNull("season"),
            episodeNumber = o.intOrNull("episodeNumber"),
            episodeTitle = o.str("episodeTitle").takeIf { it.isNotBlank() },
            positionMs = o.longOr("positionMs", 0L),
            durationMs = o.longOr("durationMs", 0L),
            updatedAtMs = o.longOr("updatedAtMs", 0L)
        )
    }

    private fun toJsonArray(values: List<String>): JsonArray {
        val arr = JsonArray()
        values.forEach { arr.add(it) }
        return arr
    }

    private fun writeAtomicText(target: File, content: String) {
        val temp = File(target.parentFile, "${target.name}.tmp")
        temp.writeText(content, Charsets.UTF_8)
        if (target.exists() && !target.delete()) {
            target.writeText(content, Charsets.UTF_8)
            temp.delete()
        } else if (!temp.renameTo(target)) {
            target.writeText(content, Charsets.UTF_8)
            temp.delete()
        }
    }

    private fun JsonObject.str(key: String): String {
        val el = get(key) ?: return ""
        return if (el.isJsonNull || !el.isJsonPrimitive) "" else el.asString
    }

    private fun JsonObject.longOr(key: String, default: Long): Long {
        val el = get(key) ?: return default
        return try {
            if (el.isJsonNull || !el.isJsonPrimitive) default else el.asLong
        } catch (_: Exception) {
            default
        }
    }

    private fun JsonObject.intOrNull(key: String): Int? {
        val el = get(key) ?: return null
        return try {
            if (el.isJsonNull || !el.isJsonPrimitive) null else el.asInt
        } catch (_: Exception) {
            null
        }
    }

    private fun JsonObject.strList(key: String): List<String> {
        val el = get(key) ?: return emptyList()
        if (!el.isJsonArray) return emptyList()
        return el.asJsonArray.mapNotNull { item ->
            if (!item.isJsonNull && item.isJsonPrimitive) item.asString.takeIf { it.isNotBlank() }
            else null
        }
    }

    companion object {
        const val MIN_RESUME_MS = 5_000L
        const val COMPLETION_THRESHOLD = 0.95
        private const val MAX_ENTRIES = 40

        fun titleKey(providerId: String, mediaId: String): String = "$providerId::$mediaId"

        fun targetKey(providerId: String, mediaId: String, episodeId: String?): String =
            "${titleKey(providerId, mediaId)}::${episodeId ?: "movie"}"
    }
}
