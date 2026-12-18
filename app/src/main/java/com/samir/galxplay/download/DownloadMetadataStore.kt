package com.samir.galxplay.download

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.samir.galxplay.domain.model.Episode
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.domain.model.MediaType
import com.samir.galxplay.domain.model.StreamSource
import com.samir.galxplay.domain.model.SubtitleTrack
import java.io.File

data class DownloadRecord(
    val downloadId: String,
    val mediaItem: MediaItem,
    val episode: Episode? = null,
    val stream: StreamSource,
    val addedAtMs: Long = System.currentTimeMillis()
) {
    val displayTitle: String
        get() = episode?.let {
            "${mediaItem.title} · S${it.season}E${it.number} ${it.title}"
        } ?: mediaItem.title

    val badgeLabel: String
        get() = episode?.let { "S${it.season} · E${it.number}" } ?: stream.quality
}

/**
 * Persists metadata for Media3 offline downloads so the OFFLINE tab can render
 * posters, titles, seasons, episodes and custom headers even without internet.
 */
class DownloadMetadataStore(
    private val storageFile: File
) {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()
    private val lock = Any()

    fun listAll(): List<DownloadRecord> = synchronized(lock) {
        readAllLocked().sortedByDescending { it.addedAtMs }
    }

    fun getById(downloadId: String): DownloadRecord? = synchronized(lock) {
        readAllLocked().firstOrNull { it.downloadId == downloadId }
    }

    fun upsert(record: DownloadRecord) = synchronized(lock) {
        val current = readAllLocked().toMutableList()
        current.removeAll { it.downloadId == record.downloadId }
        current.add(0, record)
        writeAllLocked(current)
    }

    fun remove(downloadId: String): Boolean = synchronized(lock) {
        val current = readAllLocked().toMutableList()
        val removed = current.removeAll { it.downloadId == downloadId }
        if (removed) {
            writeAllLocked(current)
        }
        removed
    }

    private fun readAllLocked(): List<DownloadRecord> {
        if (!storageFile.exists()) return emptyList()
        return try {
            val text = storageFile.readText(Charsets.UTF_8)
            val parsed = JsonParser.parseString(text)
            if (!parsed.isJsonArray) return emptyList()
            val list = mutableListOf<DownloadRecord>()
            for (el in parsed.asJsonArray) {
                if (!el.isJsonObject) continue
                parseRecord(el.asJsonObject)?.let(list::add)
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun writeAllLocked(records: List<DownloadRecord>) {
        storageFile.parentFile?.let { parent ->
            if (!parent.exists()) parent.mkdirs()
        }
        val arr = JsonArray()
        for (rec in records) {
            val item = rec.mediaItem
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
            }

            val streamObj = JsonObject().apply {
                addProperty("url", rec.stream.url)
                addProperty("quality", rec.stream.quality)
                addProperty("isHls", rec.stream.isHls)
                val headersObj = JsonObject()
                rec.stream.headers.forEach { (k, v) -> headersObj.addProperty(k, v) }
                add("headers", headersObj)
                add("audioLanguages", toJsonArray(rec.stream.audioLanguages))
                val subsArr = JsonArray()
                rec.stream.subtitles.forEach { sub ->
                    subsArr.add(
                        JsonObject().apply {
                            addProperty("url", sub.url)
                            addProperty("label", sub.label)
                            addProperty("language", sub.language)
                            addProperty("mimeType", sub.mimeType)
                        }
                    )
                }
                add("subtitles", subsArr)
            }

            val recObj = JsonObject().apply {
                addProperty("downloadId", rec.downloadId)
                add("mediaItem", itemObj)
                rec.episode?.let { ep ->
                    add(
                        "episode",
                        JsonObject().apply {
                            addProperty("id", ep.id)
                            addProperty("season", ep.season)
                            addProperty("number", ep.number)
                            addProperty("title", ep.title)
                            addProperty("url", ep.url)
                            addProperty("thumbnailUrl", ep.thumbnailUrl)
                        }
                    )
                }
                add("stream", streamObj)
                addProperty("addedAtMs", rec.addedAtMs)
            }
            arr.add(recObj)
        }
        writeAtomicText(storageFile, gson.toJson(arr))
    }

    private fun parseRecord(o: JsonObject): DownloadRecord? {
        val downloadId = o.str("downloadId")
        val itemObj = o.obj("mediaItem") ?: return null
        val streamObj = o.obj("stream") ?: return null
        if (downloadId.isBlank()) return null

        val id = itemObj.str("id")
        val title = itemObj.str("title")
        val url = itemObj.str("url")
        val streamUrl = streamObj.str("url")
        if (id.isBlank() || title.isBlank() || url.isBlank() || streamUrl.isBlank()) return null

        val type = when (itemObj.str("type").uppercase()) {
            "SERIES" -> MediaType.SERIES
            else -> MediaType.MOVIE
        }
        val mediaItem = MediaItem(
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
            providerId = itemObj.str("providerId").ifBlank { "custom" }
        )

        val epObj = o.obj("episode")
        val episode = epObj?.let {
            val epId = it.str("id")
            val epUrl = it.str("url")
            if (epId.isBlank() || epUrl.isBlank()) null
            else Episode(
                id = epId,
                season = it.intOr("season", 1),
                number = it.intOr("number", 1),
                title = it.str("title").ifBlank { "Episode" },
                url = epUrl,
                thumbnailUrl = it.str("thumbnailUrl")
            )
        }

        val headers = linkedMapOf<String, String>()
        streamObj.obj("headers")?.entrySet()?.forEach { (k, v) ->
            if (!v.isJsonNull && v.isJsonPrimitive) headers[k] = v.asString
        }

        val subtitles = mutableListOf<SubtitleTrack>()
        streamObj.arr("subtitles")?.forEach { el ->
            if (!el.isJsonObject) return@forEach
            val so = el.asJsonObject
            val subUrl = so.str("url")
            if (subUrl.isNotBlank()) {
                subtitles.add(
                    SubtitleTrack(
                        url = subUrl,
                        label = so.str("label").ifBlank { "Subtitle" },
                        language = so.str("language"),
                        mimeType = so.str("mimeType")
                    )
                )
            }
        }

        val stream = StreamSource(
            url = streamUrl,
            quality = streamObj.str("quality").ifBlank { "Auto" },
            isHls = streamObj.boolOr("isHls", streamUrl.contains(".m3u8", ignoreCase = true)),
            headers = headers,
            audioLanguages = streamObj.strList("audioLanguages"),
            subtitles = subtitles
        )

        return DownloadRecord(
            downloadId = downloadId,
            mediaItem = mediaItem,
            episode = episode,
            stream = stream,
            addedAtMs = o.longOr("addedAtMs", 0L)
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

    private fun JsonObject.intOr(key: String, default: Int): Int {
        val el = get(key) ?: return default
        return try {
            if (el.isJsonNull || !el.isJsonPrimitive) default else el.asInt
        } catch (_: Exception) {
            default
        }
    }

    private fun JsonObject.longOr(key: String, default: Long): Long {
        val el = get(key) ?: return default
        return try {
            if (el.isJsonNull || !el.isJsonPrimitive) default else el.asLong
        } catch (_: Exception) {
            default
        }
    }

    private fun JsonObject.boolOr(key: String, default: Boolean): Boolean {
        val el = get(key) ?: return default
        return try {
            if (el.isJsonNull || !el.isJsonPrimitive) default else el.asBoolean
        } catch (_: Exception) {
            default
        }
    }

    private fun JsonObject.obj(key: String): JsonObject? {
        val el = get(key) ?: return null
        return if (el.isJsonObject) el.asJsonObject else null
    }

    private fun JsonObject.arr(key: String): JsonArray? {
        val el = get(key) ?: return null
        return if (el.isJsonArray) el.asJsonArray else null
    }

    private fun JsonObject.strList(key: String): List<String> {
        val el = arr(key) ?: return emptyList()
        return el.mapNotNull { item ->
            if (!item.isJsonNull && item.isJsonPrimitive) item.asString.takeIf { it.isNotBlank() }
            else null
        }
    }

    companion object {
        fun buildId(providerId: String, mediaId: String, episodeId: String?): String =
            "${providerId.trim()}::${mediaId.trim()}::${episodeId?.trim()?.ifBlank { null } ?: "movie"}"
    }
}
