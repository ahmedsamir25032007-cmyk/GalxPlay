package com.samir.galxplay.data

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.domain.model.MediaType
import java.io.File

/**
 * Persists bookmarked MediaItem entries locally so live items from any
 * installed .js provider survive app restarts and provider switches.
 */
class SavedMediaStore(
    private val storageFile: File
) {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()
    private val lock = Any()

    fun listSaved(): List<MediaItem> = synchronized(lock) {
        readAllLocked()
    }

    fun isSaved(item: MediaItem): Boolean = synchronized(lock) {
        val targetKey = keyFor(item)
        readAllLocked().any { keyFor(it) == targetKey }
    }

    /**
     * Adds the item if absent, or removes it if already saved.
     * Returns true when saved after the toggle, false when removed.
     */
    fun toggle(item: MediaItem): Boolean = synchronized(lock) {
        val current = readAllLocked().toMutableList()
        val targetKey = keyFor(item)
        val existingIndex = current.indexOfFirst { keyFor(it) == targetKey }
        val nowSaved = if (existingIndex >= 0) {
            current.removeAt(existingIndex)
            false
        } else {
            current.add(0, item)
            true
        }
        writeAllLocked(current)
        nowSaved
    }

    fun remove(item: MediaItem): Boolean = synchronized(lock) {
        val current = readAllLocked().toMutableList()
        val targetKey = keyFor(item)
        val removed = current.removeAll { keyFor(it) == targetKey }
        if (removed) {
            writeAllLocked(current)
        }
        removed
    }

    private fun readAllLocked(): List<MediaItem> {
        if (!storageFile.exists()) return emptyList()
        return try {
            val text = storageFile.readText(Charsets.UTF_8)
            val parsed = JsonParser.parseString(text)
            if (!parsed.isJsonArray) return emptyList()
            val list = mutableListOf<MediaItem>()
            for (el in parsed.asJsonArray) {
                if (!el.isJsonObject) continue
                val o = el.asJsonObject
                val id = o.str("id")
                val title = o.str("title")
                val url = o.str("url")
                if (id.isBlank() || title.isBlank() || url.isBlank()) continue
                val type = when (o.str("type").uppercase()) {
                    "SERIES" -> MediaType.SERIES
                    else -> MediaType.MOVIE
                }
                list.add(
                    MediaItem(
                        id = id,
                        title = title,
                        url = url,
                        posterUrl = o.str("posterUrl"),
                        backdropUrl = o.str("backdropUrl"),
                        type = type,
                        year = o.str("year"),
                        quality = o.str("quality").ifBlank { "HD" },
                        languages = o.strList("languages"),
                        genres = o.strList("genres"),
                        rating = o.str("rating"),
                        synopsis = o.str("synopsis"),
                        providerId = o.str("providerId").ifBlank { "custom" }
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun writeAllLocked(items: List<MediaItem>) {
        storageFile.parentFile?.let { parent ->
            if (!parent.exists()) parent.mkdirs()
        }
        val arr = JsonArray()
        for (item in items) {
            val o = JsonObject().apply {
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
            arr.add(o)
        }
        writeAtomicText(storageFile, gson.toJson(arr))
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

    private fun JsonObject.strList(key: String): List<String> {
        val el = get(key) ?: return emptyList()
        if (!el.isJsonArray) return emptyList()
        return el.asJsonArray.mapNotNull { item ->
            if (!item.isJsonNull && item.isJsonPrimitive) item.asString.takeIf { it.isNotBlank() }
            else null
        }
    }

    companion object {
        fun keyFor(item: MediaItem): String = "${item.providerId}::${item.id}"
    }
}
