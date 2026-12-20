package com.samir.galxplay.ui.ticket

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.samir.galxplay.data.CinemaTicket
import com.samir.galxplay.engine.OkHttpGalxFetcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs

/**
 * Renders a crisp 1080x1680 collector-grade perforated Cinema Ticket Stub PNG
 * and shares it via Android FileProvider to WhatsApp, Instagram Stories, etc.
 */
object CinemaTicketShareHelper {

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(7, TimeUnit.SECONDS)
            .readTimeout(9, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    suspend fun shareTicketAsImage(context: Context, ticket: CinemaTicket): Result<Unit> {
        return try {
            val outFile = withContext(Dispatchers.IO) {
                val posterBmp = downloadPosterBitmap(ticket.posterUrl)
                val rendered = renderTicketBitmap(ticket, posterBmp)
                runCatching { posterBmp?.recycle() }

                val dir = File(context.cacheDir, "shared_tickets").apply { mkdirs() }
                dir.listFiles()
                    ?.sortedByDescending { it.lastModified() }
                    ?.drop(10)
                    ?.forEach { runCatching { it.delete() } }

                val safeSlug = ticket.title.replace(Regex("[^A-Za-z0-9]+"), "_").take(26).ifBlank { "ticket" }
                val file = File(dir, "GalxPlay_Ticket_${safeSlug}_${System.currentTimeMillis()}.png")
                FileOutputStream(file).use { fos ->
                    rendered.compress(Bitmap.CompressFormat.PNG, 100, fos)
                }
                rendered.recycle()
                file
            }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Just watched ${ticket.title} on GalxPlay Cinema (${ticket.rating}/5 ★) — ${ticket.hallSeatLine}"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Share Cinema Ticket").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(Unit)
        } catch (e: Throwable) {
            Result.failure(e)
        }
    }

    private fun downloadPosterBitmap(url: String): Bitmap? {
        if (!url.startsWith("http")) return null
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", OkHttpGalxFetcher.DEFAULT_USER_AGENT)
                .build()
            httpClient.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return null
                val bytes = res.body?.bytes() ?: return null
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun renderTicketBitmap(ticket: CinemaTicket, poster: Bitmap?): Bitmap {
        val w = 1080
        val h = 1680
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        // Deep cosmic cinema velvet backdrop
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(Color.parseColor("#0A0609"), Color.parseColor("#180E14"), Color.parseColor("#08070E")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        // Soft ambient warm gold halo behind ticket
        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.5f, h * 0.36f, w * 0.68f,
                intArrayOf(Color.argb(66, 231, 196, 120), Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP
            )
        }
        c.drawCircle(w * 0.5f, h * 0.36f, w * 0.68f, haloPaint)

        // Ticket geometry with perforated side notches at tearY
        val left = 96f
        val right = w - 96f
        val top = 110f
        val bottom = h - 110f
        val corner = 44f
        val tearY = top + (bottom - top) * 0.64f
        val notchR = 34f

        val ticketPath = Path().apply {
            moveTo(left + corner, top)
            lineTo(right - corner, top)
            arcTo(RectF(right - corner * 2, top, right, top + corner * 2), -90f, 90f, false)
            lineTo(right, tearY - notchR)
            arcTo(RectF(right - notchR, tearY - notchR, right + notchR, tearY + notchR), -90f, -180f, false)
            lineTo(right, bottom - corner)
            arcTo(RectF(right - corner * 2, bottom - corner * 2, right, bottom), 0f, 90f, false)
            lineTo(left + corner, bottom)
            arcTo(RectF(left, bottom - corner * 2, left + corner * 2, bottom), 90f, 90f, false)
            lineTo(left, tearY + notchR)
            arcTo(RectF(left - notchR, tearY - notchR, left + notchR, tearY + notchR), 90f, -180f, false)
            lineTo(left, top + corner)
            arcTo(RectF(left, top, left + corner * 2, top + corner * 2), 180f, 90f, false)
            close()
        }

        // Fill dark velvet ticket body
        val cardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                left, top, right, bottom,
                intArrayOf(Color.parseColor("#231518"), Color.parseColor("#150E13"), Color.parseColor("#1B120E")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        c.drawPath(ticketPath, cardFill)

        // Gold foil outer & inner double border
        val goldStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4.5f
            shader = LinearGradient(
                left, top, right, bottom,
                intArrayOf(Color.parseColor("#F4D893"), Color.parseColor("#B68A38"), Color.parseColor("#EED083")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        c.drawPath(ticketPath, goldStroke)

        // Top cinema header crest
        val serifBold = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        val sansBold = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        val sansReg = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E7C478")
            textSize = 30f
            letterSpacing = 0.22f
            typeface = serifBold
            textAlign = Paint.Align.CENTER
        }
        c.drawText("ADMIT ONE  ·  GALXPLAY CINEMA", w * 0.5f, top + 66f, headerPaint)

        // Framed poster window inside upper half
        val posterRect = RectF(left + 58f, top + 98f, right - 58f, tearY - 210f)
        c.save()
        val posterClip = Path().apply { addRoundRect(posterRect, 26f, 26f, Path.Direction.CW) }
        c.clipPath(posterClip)
        if (poster != null) {
            val srcRatio = poster.width.toFloat() / poster.height.toFloat().coerceAtLeast(1f)
            val dstRatio = posterRect.width() / posterRect.height()
            val srcRect = if (srcRatio > dstRatio) {
                val cropW = (poster.height * dstRatio).toInt()
                val sx = ((poster.width - cropW) / 2).coerceAtLeast(0)
                Rect(sx, 0, (sx + cropW).coerceAtMost(poster.width), poster.height)
            } else {
                val cropH = (poster.width / dstRatio).toInt()
                val sy = ((poster.height - cropH) / 2).coerceAtLeast(0)
                Rect(0, sy, poster.width, (sy + cropH).coerceAtMost(poster.height))
            }
            c.drawBitmap(poster, srcRect, posterRect, Paint(Paint.FILTER_BITMAP_FLAG))
            // Bottom cinema gradient over poster
            val scrim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, posterRect.bottom - 180f, 0f, posterRect.bottom,
                    Color.TRANSPARENT, Color.argb(210, 18, 11, 13), Shader.TileMode.CLAMP
                )
            }
            c.drawRect(posterRect, scrim)
        } else {
            val fallbackP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    posterRect.left, posterRect.top, posterRect.right, posterRect.bottom,
                    Color.parseColor("#3D1A28"), Color.parseColor("#1B1226"), Shader.TileMode.CLAMP
                )
            }
            c.drawRect(posterRect, fallbackP)
        }
        c.restore()

        val posterBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.argb(170, 231, 196, 120)
        }
        c.drawRoundRect(posterRect, 26f, 26f, posterBorder)

        // Movie / Series Title & Metadata
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFF4DE")
            textSize = if (ticket.title.length > 24) 44f else 54f
            typeface = serifBold
            textAlign = Paint.Align.CENTER
        }
        val clippedTitle = if (ticket.title.length > 34) ticket.title.take(33) + "…" else ticket.title
        c.drawText(clippedTitle, w * 0.5f, tearY - 126f, titlePaint)

        val metaLine = listOf(
            if (ticket.mediaType == "SERIES") "WEB SERIES" else "FEATURE FILM",
            ticket.subtitle,
            ticket.year
        ).filter { it.isNotBlank() }.joinToString("  ·  ")
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBB58F")
            textSize = 28f
            typeface = sansReg
            textAlign = Paint.Align.CENTER
        }
        c.drawText(metaLine.take(46), w * 0.5f, tearY - 72f, subPaint)

        // Perforated Golden Dotted Tear-Line
        val tearPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(190, 231, 196, 120)
            style = Paint.Style.STROKE
            strokeWidth = 3.5f
            pathEffect = DashPathEffect(floatArrayOf(16f, 14f), 0f)
        }
        c.drawLine(left + notchR + 18f, tearY, right - notchR - 18f, tearY, tearPaint)

        // LOWER STUB DETAILS
        val hallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F1CF82")
            textSize = 31f
            letterSpacing = 0.14f
            typeface = sansBold
            textAlign = Paint.Align.CENTER
        }
        c.drawText(ticket.hallSeatLine, w * 0.5f, tearY + 74f, hallPaint)

        val dateFmt = SimpleDateFormat("dd MMM yyyy  ·  hh:mm a", Locale.US)
        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B8A487")
            textSize = 26f
            typeface = sansReg
            textAlign = Paint.Align.CENTER
        }
        c.drawText(dateFmt.format(Date(ticket.watchedAtMs)), w * 0.5f, tearY + 118f, datePaint)

        // Star Rating Strip
        val fullStars = ticket.rating.toInt().coerceIn(1, 5)
        val starsStr = "★".repeat(fullStars) + "☆".repeat(5 - fullStars) + "   ${String.format(Locale.US, "%.1f", ticket.rating)} / 5"
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FBBF24")
            textSize = 40f
            typeface = sansBold
            textAlign = Paint.Align.CENTER
        }
        c.drawText(starsStr, w * 0.5f, tearY + 184f, starPaint)

        // Personal 1-Line Review Quote (if present)
        if (ticket.reviewNote.isNotBlank()) {
            val quotePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#F6E9D0")
                textSize = 27f
                typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
                textAlign = Paint.Align.CENTER
            }
            val noteText = "“${ticket.reviewNote.take(54)}”"
            c.drawText(noteText, w * 0.5f, tearY + 244f, quotePaint)
        }

        // Vintage Cinema Barcode at Bottom of Stub
        val barTop = bottom - 178f
        val barBottom = bottom - 86f
        val barLeft = left + 95f
        val barRight = right - 95f
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(215, 245, 232, 205)
        }
        var bx = barLeft
        var seed = abs((ticket.ticketCode + ticket.title).hashCode())
        while (bx < barRight - 10f) {
            seed = (seed * 1103515245 + 12345) and 0x7fffffff
            val barW = (4 + (seed % 9)).toFloat()
            val gap = (5 + ((seed / 11) % 8)).toFloat()
            if (bx + barW <= barRight) {
                c.drawRect(bx, barTop, bx + barW, barBottom, barPaint)
            }
            bx += barW + gap
        }

        val codePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C7A76B")
            textSize = 24f
            letterSpacing = 0.24f
            typeface = Typeface.MONOSPACE
            textAlign = Paint.Align.CENTER
        }
        c.drawText("${ticket.ticketCode}  ·  GALX VERIFIED", w * 0.5f, bottom - 42f, codePaint)

        return bmp
    }
}
