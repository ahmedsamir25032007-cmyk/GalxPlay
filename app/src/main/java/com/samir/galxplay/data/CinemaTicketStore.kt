package com.samir.galxplay.data

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale
import java.util.UUID
import kotlin.math.abs

data class CinemaTicket(
    val id: String,
    val mediaKey: String,
    val title: String,
    val subtitle: String = "",
    val year: String = "",
    val mediaType: String = "MOVIE", // MOVIE or SERIES
    val posterUrl: String = "",
    val watchedAtMs: Long = System.currentTimeMillis(),
    val hallNumber: Int = 1,
    val rowLetter: String = "G",
    val seatNumber: Int = 12,
    val rating: Float = 5.0f,        // 1.0 .. 5.0
    val reviewNote: String = "",
    val ticketCode: String = "GLX-0001"
) {
    val hallSeatLine: String
        get() = String.format(
            Locale.US,
            "HALL %02d · ROW %s · SEAT %02d",
            hallNumber,
            rowLetter,
            seatNumber
        )
}

class CinemaTicketStore(private val storageFile: File) {
    private val lock = Any()

    fun listTickets(): List<CinemaTicket> = synchronized(lock) {
        readAllLocked().sortedByDescending { it.watchedAtMs }
    }

    fun hasTicketForMediaKey(mediaKey: String): Boolean = synchronized(lock) {
        if (mediaKey.isBlank()) return false
        readAllLocked().any { it.mediaKey.equals(mediaKey, ignoreCase = true) }
    }

    fun mintOrUpdateTicket(
        mediaKey: String,
        title: String,
        subtitle: String = "",
        year: String = "",
        mediaType: String = "MOVIE",
        posterUrl: String = "",
        rating: Float = 5.0f,
        reviewNote: String = ""
    ): CinemaTicket = synchronized(lock) {
        val all = readAllLocked().toMutableList()
        val cleanTitle = title.trim().ifBlank { "Untitled Feature" }
        val cleanKey = mediaKey.trim().ifBlank { cleanTitle.lowercase(Locale.US) }
        val cleanRating = rating.coerceIn(1f, 5f)
        val cleanNote = reviewNote.trim().take(140)

        val existingIdx = all.indexOfFirst { it.mediaKey.equals(cleanKey, ignoreCase = true) }
        val ticket = if (existingIdx >= 0) {
            val prev = all[existingIdx]
            prev.copy(
                title = cleanTitle,
                subtitle = subtitle.trim().ifBlank { prev.subtitle },
                year = year.trim().ifBlank { prev.year },
                posterUrl = posterUrl.trim().ifBlank { prev.posterUrl },
                watchedAtMs = System.currentTimeMillis(),
                rating = cleanRating,
                reviewNote = cleanNote
            ).also { all[existingIdx] = it }
        } else {
            val seed = abs((cleanKey + cleanTitle).hashCode())
            val hall = (seed % 8) + 1
            val rows = listOf("A", "B", "C", "D", "E", "F", "G", "H", "J", "K")
            val row = rows[(seed / 7) % rows.size]
            val seat = ((seed / 13) % 24) + 1
            val seq = all.size + 1
            val code = String.format(Locale.US, "GLX-%02d%s-%04d", hall, row, seq)
            CinemaTicket(
                id = "tkt_${UUID.randomUUID().toString().take(8)}",
                mediaKey = cleanKey,
                title = cleanTitle,
                subtitle = subtitle.trim(),
                year = year.trim(),
                mediaType = if (mediaType.equals("SERIES", ignoreCase = true)) "SERIES" else "MOVIE",
                posterUrl = posterUrl.trim(),
                watchedAtMs = System.currentTimeMillis(),
                hallNumber = hall,
                rowLetter = row,
                seatNumber = seat,
                rating = cleanRating,
                reviewNote = cleanNote,
                ticketCode = code
            ).also { all.add(it) }
        }

        writeAllLocked(all.takeLast(500))
        ticket
    }

    fun deleteTicket(ticketId: String): List<CinemaTicket> = synchronized(lock) {
        val next = readAllLocked().filterNot { it.id == ticketId }
        writeAllLocked(next)
        next.sortedByDescending { it.watchedAtMs }
    }

    private fun readAllLocked(): List<CinemaTicket> {
        if (!storageFile.exists()) return emptyList()
        return try {
            val arr = JSONArray(storageFile.readText(Charsets.UTF_8))
            val out = mutableListOf<CinemaTicket>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val id = o.optString("id").trim()
                val title = o.optString("title").trim()
                if (id.isEmpty() || title.isEmpty()) continue
                out.add(
                    CinemaTicket(
                        id = id,
                        mediaKey = o.optString("mediaKey").ifBlank { title.lowercase(Locale.US) },
                        title = title,
                        subtitle = o.optString("subtitle"),
                        year = o.optString("year"),
                        mediaType = o.optString("mediaType", "MOVIE"),
                        posterUrl = o.optString("posterUrl"),
                        watchedAtMs = o.optLong("watchedAtMs", System.currentTimeMillis()),
                        hallNumber = o.optInt("hallNumber", 1).coerceIn(1, 12),
                        rowLetter = o.optString("rowLetter", "G").ifBlank { "G" },
                        seatNumber = o.optInt("seatNumber", 12).coerceIn(1, 30),
                        rating = o.optDouble("rating", 5.0).toFloat().coerceIn(1f, 5f),
                        reviewNote = o.optString("reviewNote"),
                        ticketCode = o.optString("ticketCode", "GLX-0001")
                    )
                )
            }
            out
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun writeAllLocked(items: List<CinemaTicket>) {
        val arr = JSONArray()
        items.forEach { t ->
            val o = JSONObject()
            o.put("id", t.id)
            o.put("mediaKey", t.mediaKey)
            o.put("title", t.title)
            o.put("subtitle", t.subtitle)
            o.put("year", t.year)
            o.put("mediaType", t.mediaType)
            o.put("posterUrl", t.posterUrl)
            o.put("watchedAtMs", t.watchedAtMs)
            o.put("hallNumber", t.hallNumber)
            o.put("rowLetter", t.rowLetter)
            o.put("seatNumber", t.seatNumber)
            o.put("rating", t.rating.toDouble())
            o.put("reviewNote", t.reviewNote)
            o.put("ticketCode", t.ticketCode)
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
