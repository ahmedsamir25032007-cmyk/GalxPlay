package com.samir.galxplay.shelf

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class GalxShelfStore(private val storageFile: File) {
    private val lock = Any()

    fun load(): GalxShelfState = synchronized(lock) {
        readLocked()
    }

    fun toggleWatched(bookId: String): GalxShelfState = synchronized(lock) {
        val current = readLocked()
        val updated = if (bookId in current.watchedIds) {
            current.watchedIds - bookId
        } else {
            current.watchedIds + bookId
        }
        val next = current.copy(watchedIds = updated)
        writeLocked(next)
        next
    }

    fun setSoundEnabled(enabled: Boolean): GalxShelfState = synchronized(lock) {
        val current = readLocked()
        val next = current.copy(soundEnabled = enabled)
        writeLocked(next)
        next
    }

    fun createCustomShelf(name: String, theme: BookLeatherTheme): GalxShelfState = synchronized(lock) {
        val cleanName = name.trim().take(40)
        val current = readLocked()
        if (cleanName.isEmpty()) return current
        val record = CustomShelfRecord(
            id = "cs_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            theme = theme,
            createdAtMs = System.currentTimeMillis(),
            books = emptyList()
        )
        val next = current.copy(customShelves = current.customShelves + record)
        writeLocked(next)
        next
    }

    fun deleteCustomShelf(shelfId: String): GalxShelfState = synchronized(lock) {
        val current = readLocked()
        val next = current.copy(customShelves = current.customShelves.filterNot { it.id == shelfId })
        writeLocked(next)
        next
    }

    fun addBookToCustomShelf(shelfId: String, book: ShelfBook): GalxShelfState = synchronized(lock) {
        val current = readLocked()
        val updated = current.customShelves.map { shelf ->
            if (shelf.id != shelfId) {
                shelf
            } else {
                val exists = shelf.books.any {
                    (book.imdbId.isNotBlank() && it.imdbId.equals(book.imdbId, ignoreCase = true)) ||
                        it.title.equals(book.title, ignoreCase = true)
                }
                if (exists) {
                    shelf
                } else {
                    val assigned = book.copy(
                        id = if (book.isCustom) book.id else "cb_${shelf.id}_${System.currentTimeMillis()}_${shelf.books.size + 1}",
                        number = shelf.books.size + 1,
                        isCustom = true
                    )
                    shelf.copy(books = shelf.books + assigned)
                }
            }
        }
        val next = current.copy(customShelves = updated)
        writeLocked(next)
        next
    }

    fun removeBookFromCustomShelf(shelfId: String, bookId: String): GalxShelfState = synchronized(lock) {
        val current = readLocked()
        val updated = current.customShelves.map { shelf ->
            if (shelf.id != shelfId) {
                shelf
            } else {
                val remaining = shelf.books.filterNot { it.id == bookId }
                    .mapIndexed { idx, b -> b.copy(number = idx + 1) }
                shelf.copy(books = remaining)
            }
        }
        val next = current.copy(customShelves = updated)
        writeLocked(next)
        next
    }

    fun updateCustomBookNote(shelfId: String, bookId: String, note: String): GalxShelfState = synchronized(lock) {
        val current = readLocked()
        val cleanNote = note.trim().take(180)
        val updated = current.customShelves.map { shelf ->
            if (shelf.id != shelfId) {
                shelf
            } else {
                shelf.copy(
                    books = shelf.books.map { b ->
                        if (b.id == bookId) b.copy(customNote = cleanNote) else b
                    }
                )
            }
        }
        val next = current.copy(customShelves = updated)
        writeLocked(next)
        next
    }

    fun cacheMeta(cacheKey: String, meta: CachedShelfMeta): GalxShelfState = synchronized(lock) {
        val current = readLocked()
        if (cacheKey.isBlank()) return current
        val nextMap = current.metaCache.toMutableMap().apply {
            put(cacheKey, meta)
        }
        val next = current.copy(metaCache = nextMap)
        writeLocked(next)
        next
    }

    private fun readLocked(): GalxShelfState {
        if (!storageFile.exists()) return GalxShelfState()
        return try {
            val raw = storageFile.readText(Charsets.UTF_8)
            val root = JSONObject(raw)

            val watchedSet = mutableSetOf<String>()
            val wArr = root.optJSONArray("watchedIds")
            if (wArr != null) {
                for (i in 0 until wArr.length()) {
                    val v = wArr.optString(i).trim()
                    if (v.isNotEmpty()) watchedSet.add(v)
                }
            }

            val shelves = mutableListOf<CustomShelfRecord>()
            val sArr = root.optJSONArray("customShelves")
            if (sArr != null) {
                for (i in 0 until sArr.length()) {
                    val sObj = sArr.optJSONObject(i) ?: continue
                    val id = sObj.optString("id").trim()
                    val name = sObj.optString("name").trim()
                    if (id.isEmpty() || name.isEmpty()) continue
                    val theme = BookLeatherTheme.fromName(sObj.optString("theme"))
                    val created = sObj.optLong("createdAtMs", System.currentTimeMillis())
                    val bArr = sObj.optJSONArray("books")
                    val books = mutableListOf<ShelfBook>()
                    if (bArr != null) {
                        for (j in 0 until bArr.length()) {
                            val bObj = bArr.optJSONObject(j) ?: continue
                            val bTitle = bObj.optString("title").trim()
                            if (bTitle.isEmpty()) continue
                            val kind = if (bObj.optString("kind").equals("SERIES", ignoreCase = true)) {
                                ShelfMediaKind.SERIES
                            } else {
                                ShelfMediaKind.MOVIE
                            }
                            val gArr = bObj.optJSONArray("genres")
                            val genres = mutableListOf<String>()
                            if (gArr != null) {
                                for (k in 0 until gArr.length()) {
                                    val g = gArr.optString(k).trim()
                                    if (g.isNotEmpty()) genres.add(g)
                                }
                            }
                            books.add(
                                ShelfBook(
                                    id = bObj.optString("id").ifBlank { "cb_${id}_${j + 1}" },
                                    number = j + 1,
                                    title = bTitle,
                                    year = bObj.optString("year"),
                                    kind = kind,
                                    imdbId = bObj.optString("imdbId"),
                                    genres = genres,
                                    ratingHint = bObj.optString("ratingHint"),
                                    hook = bObj.optString("hook"),
                                    country = bObj.optString("country"),
                                    leatherTheme = BookLeatherTheme.fromName(bObj.optString("leatherTheme", theme.name)),
                                    widthFactor = bObj.optDouble("widthFactor", 1.0).toFloat().coerceIn(0.9f, 1.15f),
                                    heightFactor = bObj.optDouble("heightFactor", 1.0).toFloat().coerceIn(0.9f, 1.08f),
                                    isCustom = true,
                                    customNote = bObj.optString("customNote"),
                                    posterUrlOverride = bObj.optString("posterUrlOverride")
                                )
                            )
                        }
                    }
                    shelves.add(
                        CustomShelfRecord(
                            id = id,
                            name = name,
                            theme = theme,
                            createdAtMs = created,
                            books = books
                        )
                    )
                }
            }

            val cacheMap = mutableMapOf<String, CachedShelfMeta>()
            val cObj = root.optJSONObject("metaCache")
            if (cObj != null) {
                val keys = cObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val mObj = cObj.optJSONObject(key) ?: continue
                    cacheMap[key] = CachedShelfMeta(
                        posterUrl = mObj.optString("posterUrl"),
                        imdbRating = mObj.optString("imdbRating"),
                        overview = mObj.optString("overview")
                    )
                }
            }

            GalxShelfState(
                watchedIds = watchedSet,
                customShelves = shelves,
                soundEnabled = root.optBoolean("soundEnabled", true),
                metaCache = cacheMap
            )
        } catch (_: Exception) {
            GalxShelfState()
        }
    }

    private fun writeLocked(state: GalxShelfState) {
        val root = JSONObject()
        val wArr = JSONArray()
        state.watchedIds.sorted().forEach { wArr.put(it) }
        root.put("watchedIds", wArr)
        root.put("soundEnabled", state.soundEnabled)

        val sArr = JSONArray()
        state.customShelves.forEach { shelf ->
            val sObj = JSONObject()
            sObj.put("id", shelf.id)
            sObj.put("name", shelf.name)
            sObj.put("theme", shelf.theme.name)
            sObj.put("createdAtMs", shelf.createdAtMs)
            val bArr = JSONArray()
            shelf.books.forEach { b ->
                val bObj = JSONObject()
                bObj.put("id", b.id)
                bObj.put("title", b.title)
                bObj.put("year", b.year)
                bObj.put("kind", b.kind.name)
                bObj.put("imdbId", b.imdbId)
                val gArr = JSONArray()
                b.genres.forEach { gArr.put(it) }
                bObj.put("genres", gArr)
                bObj.put("ratingHint", b.ratingHint)
                bObj.put("hook", b.hook)
                bObj.put("country", b.country)
                bObj.put("leatherTheme", b.leatherTheme.name)
                bObj.put("widthFactor", b.widthFactor.toDouble())
                bObj.put("heightFactor", b.heightFactor.toDouble())
                bObj.put("customNote", b.customNote)
                bObj.put("posterUrlOverride", b.posterUrlOverride)
                bArr.put(bObj)
            }
            sObj.put("books", bArr)
            sArr.put(sObj)
        }
        root.put("customShelves", sArr)

        val cObj = JSONObject()
        state.metaCache.entries.take(260).forEach { (k, v) ->
            val mObj = JSONObject()
            mObj.put("posterUrl", v.posterUrl)
            mObj.put("imdbRating", v.imdbRating)
            mObj.put("overview", v.overview)
            cObj.put(k, mObj)
        }
        root.put("metaCache", cObj)

        storageFile.parentFile?.mkdirs()
        val tmp = File(storageFile.parentFile, "${storageFile.name}.tmp")
        tmp.writeText(root.toString(), Charsets.UTF_8)
        if (!tmp.renameTo(storageFile)) {
            storageFile.writeText(root.toString(), Charsets.UTF_8)
            tmp.delete()
        }
    }
}
