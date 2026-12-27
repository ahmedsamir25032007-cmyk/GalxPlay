package com.samir.galxplay.engine

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.File
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

class ProviderKvStore(
    private val storageDir: File
) {
    private val gson = Gson()
    private val locks = ConcurrentHashMap<String, Any>()
    private val memoryCache = ConcurrentHashMap<String, MutableMap<String, String>>()

    fun get(providerId: String, key: String): String? {
        val pid = sanitizeProviderId(providerId) ?: return null
        val cleanKey = key.trim().take(MAX_KEY_LEN)
        if (cleanKey.isEmpty()) return null
        synchronized(lockFor(pid)) {
            return loadMapLocked(pid)[cleanKey]
        }
    }

    fun set(providerId: String, key: String, serializedValue: String): Boolean {
        val pid = sanitizeProviderId(providerId) ?: return false
        val cleanKey = key.trim().take(MAX_KEY_LEN)
        if (cleanKey.isEmpty()) return false
        if (serializedValue.length > MAX_VALUE_CHARS) return false

        synchronized(lockFor(pid)) {
            val map = loadMapLocked(pid)
            if (!map.containsKey(cleanKey) && map.size >= MAX_KEYS_PER_PROVIDER) {
                return false
            }
            val nextTotal = map.entries.sumOf { (k, v) ->
                if (k == cleanKey) 0 else (k.length + v.length)
            } + cleanKey.length + serializedValue.length
            if (nextTotal > MAX_TOTAL_CHARS_PER_PROVIDER) {
                return false
            }
            map[cleanKey] = serializedValue
            writeMapLocked(pid, map)
            return true
        }
    }

    fun delete(providerId: String, key: String): Boolean {
        val pid = sanitizeProviderId(providerId) ?: return false
        val cleanKey = key.trim().take(MAX_KEY_LEN)
        if (cleanKey.isEmpty()) return false
        synchronized(lockFor(pid)) {
            val map = loadMapLocked(pid)
            val removed = map.remove(cleanKey) != null
            if (removed) {
                writeMapLocked(pid, map)
            }
            return removed
        }
    }

    fun keys(providerId: String): List<String> {
        val pid = sanitizeProviderId(providerId) ?: return emptyList()
        synchronized(lockFor(pid)) {
            return loadMapLocked(pid).keys.sorted()
        }
    }

    fun clear(providerId: String): Boolean {
        val pid = sanitizeProviderId(providerId) ?: return false
        synchronized(lockFor(pid)) {
            memoryCache.remove(pid)
            val file = fileFor(pid)
            return if (file.exists()) file.delete() else true
        }
    }

    private fun lockFor(pid: String): Any = locks.computeIfAbsent(pid) { Any() }

    private fun sanitizeProviderId(raw: String): String? {
        val cleaned = raw.trim()
            .lowercase(Locale.US)
            .replace(Regex("""[^a-z0-9._-]+"""), "_")
            .trim('_')
            .take(48)
        return cleaned.ifEmpty { null }
    }

    private fun fileFor(pid: String): File = File(storageDir, "$pid.json")

    private fun loadMapLocked(pid: String): MutableMap<String, String> {
        memoryCache[pid]?.let { return it }
        val file = fileFor(pid)
        val map = linkedMapOf<String, String>()
        if (file.exists()) {
            runCatching {
                val parsed = JsonParser.parseString(file.readText(Charsets.UTF_8))
                if (parsed.isJsonObject) {
                    for ((k, v) in parsed.asJsonObject.entrySet()) {
                        if (v.isJsonPrimitive) {
                            map[k] = v.asString
                        }
                    }
                }
            }
        }
        memoryCache[pid] = map
        return map
    }

    private fun writeMapLocked(pid: String, map: Map<String, String>) {
        if (!storageDir.exists()) storageDir.mkdirs()
        val obj = JsonObject()
        for ((k, v) in map) {
            obj.addProperty(k, v)
        }
        val target = fileFor(pid)
        val tmp = File(storageDir, "$pid.json.tmp")
        val content = gson.toJson(obj)
        tmp.writeText(content, Charsets.UTF_8)
        if (target.exists() && !target.delete()) {
            target.writeText(content, Charsets.UTF_8)
            tmp.delete()
        } else if (!tmp.renameTo(target)) {
            target.writeText(content, Charsets.UTF_8)
            tmp.delete()
        }
    }

    companion object {
        private const val MAX_KEYS_PER_PROVIDER = 64
        private const val MAX_KEY_LEN = 64
        private const val MAX_VALUE_CHARS = 32_768
        private const val MAX_TOTAL_CHARS_PER_PROVIDER = 131_072
    }
}
