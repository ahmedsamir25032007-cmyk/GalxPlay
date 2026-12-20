package com.samir.galxplay.data

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class ScenePin(
    val id: String,
    val mediaKey: String,
    val title: String,
    val positionMs: Long,
    val note: String,
    val createdAtMs: Long = System.currentTimeMillis()
)

class ScenePinStore(private val storageFile: File) {
    private val lock = Any()

    fun listPins(mediaKey: String): List<ScenePin> = synchronized(lock) {
        readAllLocked()
            .filter { it.mediaKey == mediaKey }
            .sortedBy { it.positionMs }
    }

    fun addPin(mediaKey: String, title: String, positionMs: Long, note: String): List<ScenePin> = synchronized(lock) {
        val all = readAllLocked().toMutableList()
        val cleanNote = note.trim().take(120).ifBlank { "Favourite Scene" }
        all.add(
            ScenePin(
                id = "pin_${UUID.randomUUID().toString().take(8)}",
                mediaKey = mediaKey,
                title = title.trim(),
                positionMs = positionMs.coerceAtLeast(0L),
                note = cleanNote,
                createdAtMs = System.currentTimeMillis()
            )
        )
        writeAllLocked(all.takeLast(400))
        all.filter { it.mediaKey == mediaKey }.sortedBy { it.positionMs }
    }

    fun removePin(mediaKey: String, pinId: String): List<ScenePin> = synchronized(lock) {
        val remaining = readAllLocked().filterNot { it.id == pinId }
        writeAllLocked(remaining)
        remaining.filter { it.mediaKey == mediaKey }.sortedBy { it.positionMs }
    }

    private fun readAllLocked(): List<ScenePin> {
        if (!storageFile.exists()) return emptyList()
        return try {
            val arr = JSONArray(storageFile.readText(Charsets.UTF_8))
            val out = mutableListOf<ScenePin>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val id = o.optString("id").trim()
                val key = o.optString("mediaKey").trim()
                if (id.isEmpty() || key.isEmpty()) continue
                out.add(
                    ScenePin(
                        id = id,
                        mediaKey = key,
                        title = o.optString("title"),
                        positionMs = o.optLong("positionMs", 0L),
                        note = o.optString("note"),
                        createdAtMs = o.optLong("createdAtMs", 0L)
                    )
                )
            }
            out
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun writeAllLocked(items: List<ScenePin>) {
        val arr = JSONArray()
        items.forEach { p ->
            val o = JSONObject()
            o.put("id", p.id)
            o.put("mediaKey", p.mediaKey)
            o.put("title", p.title)
            o.put("positionMs", p.positionMs)
            o.put("note", p.note)
            o.put("createdAtMs", p.createdAtMs)
            arr.put(o)
        }
        storageFile.parentFile?.mkdirs()
        val tmp = File(storageFile.parentFile, "${storageFile.name}.tmp")
        tmp.writeText(arr.toString(), Charsets.UTF_8)
        if (!tmp.renameTo(storageFile)) {
            storageFile.writeText(arr.toString(), Charsets.UTF_8)
            tmp.delete()
        }
    }
}
