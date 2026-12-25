package com.samir.galxplay.data

import android.content.Context
import com.google.gson.Gson

data class SavedMangaEntry(
    val key: String,
    val providerId: String,
    val title: String,
    val url: String,
    val posterUrl: String,
    val isNsfw: Boolean = false,
    val savedAtMs: Long = System.currentTimeMillis()
)

data class MangaHistoryEntry(
    val key: String,
    val providerId: String,
    val mangaTitle: String,
    val mangaUrl: String,
    val posterUrl: String,
    val chapterId: String,
    val chapterTitle: String,
    val chapterUrl: String,
    val pageIndex: Int = 0,
    val totalPages: Int = 0,
    val isNsfw: Boolean = false,
    val updatedAtMs: Long = System.currentTimeMillis()
)

data class MangaLibraryState(
    val saved: List<SavedMangaEntry> = emptyList(),
    val history: List<MangaHistoryEntry> = emptyList(),
    val readChapterKeys: Set<String> = emptySet(),
    val readerMode: String = "webtoon",
    val activeProviderId: String? = null
)

class MangaLibraryStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()
    private val lock = Any()

    fun load(): MangaLibraryState = synchronized(lock) {
        val raw = prefs.getString(KEY_STATE, null) ?: return MangaLibraryState()
        return try {
            val parsed = gson.fromJson(raw, MangaLibraryState::class.java) ?: MangaLibraryState()
            MangaLibraryState(
                saved = parsed.saved.orEmpty().sortedByDescending { it.savedAtMs },
                history = parsed.history.orEmpty().sortedByDescending { it.updatedAtMs },
                readChapterKeys = parsed.readChapterKeys.orEmpty(),
                readerMode = parsed.readerMode.ifBlank { "webtoon" },
                activeProviderId = parsed.activeProviderId?.takeIf { it.isNotBlank() }
            )
        } catch (_: Exception) {
            MangaLibraryState()
        }
    }

    private fun saveLocked(state: MangaLibraryState): MangaLibraryState {
        prefs.edit().putString(KEY_STATE, gson.toJson(state)).apply()
        return state
    }

    fun toggleSave(entry: SavedMangaEntry): MangaLibraryState = synchronized(lock) {
        val current = load()
        val exists = current.saved.any { it.key == entry.key }
        val nextSaved = if (exists) {
            current.saved.filterNot { it.key == entry.key }
        } else {
            (listOf(entry.copy(savedAtMs = System.currentTimeMillis())) +
                current.saved.filterNot { it.key == entry.key }).take(MAX_SAVED)
        }
        saveLocked(current.copy(saved = nextSaved))
    }

    fun recordProgress(entry: MangaHistoryEntry, chapterKey: String? = null): MangaLibraryState = synchronized(lock) {
        val current = load()
        val nextHistory = (listOf(entry.copy(updatedAtMs = System.currentTimeMillis())) +
            current.history.filterNot { it.key == entry.key }).take(MAX_HISTORY)
        val nextRead = if (!chapterKey.isNullOrBlank()) {
            current.readChapterKeys + chapterKey
        } else {
            current.readChapterKeys
        }
        saveLocked(current.copy(history = nextHistory, readChapterKeys = nextRead))
    }

    fun markChapterRead(chapterKey: String): MangaLibraryState = synchronized(lock) {
        val current = load()
        saveLocked(current.copy(readChapterKeys = current.readChapterKeys + chapterKey))
    }

    fun removeHistory(key: String): MangaLibraryState = synchronized(lock) {
        val current = load()
        saveLocked(current.copy(history = current.history.filterNot { it.key == key }))
    }

    fun setReaderMode(mode: String): MangaLibraryState = synchronized(lock) {
        val current = load()
        val normalized = when (mode.lowercase()) {
            "paged_rtl", "paged_ltr", "webtoon" -> mode.lowercase()
            else -> "webtoon"
        }
        saveLocked(current.copy(readerMode = normalized))
    }

    fun setActiveProviderId(providerId: String?): MangaLibraryState = synchronized(lock) {
        val current = load()
        saveLocked(current.copy(activeProviderId = providerId?.takeIf { it.isNotBlank() }))
    }

    companion object {
        private const val PREFS_NAME = "galx_manga_verse_store"
        private const val KEY_STATE = "state_v1"
        private const val MAX_SAVED = 300
        private const val MAX_HISTORY = 120

        fun mangaKey(providerId: String, mangaUrl: String): String =
            "${providerId.trim().lowercase()}|${mangaUrl.trim()}"

        fun chapterKey(providerId: String, chapterUrl: String): String =
            "${providerId.trim().lowercase()}|${chapterUrl.trim()}"
    }
}
