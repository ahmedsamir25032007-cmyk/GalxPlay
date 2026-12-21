package com.samir.galxplay.ui.ticket

import android.content.ContentValues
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
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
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
 * Renders a collector-grade 1080x1720 perforated Cinema Ticket Stub PNG featuring:
 * - Full uncropped 2:3 portrait poster over a soft blurred ambient cinema stage
 * - High-contrast Gold Foil "✓ GALXPLAY VERIFIED" top badge + tilted embossed seal stamp
 * - Clean multi-line title wrapping, balanced stub spacing, vintage barcode & 1-tap Gallery Save/Share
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

    suspend fun saveTicketToGallery(context: Context, ticket: CinemaTicket): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val posterBmp = downloadPosterBitmap(ticket.posterUrl)
                val rendered = renderTicketBitmap(ticket, posterBmp)
                runCatching { posterBmp?.recycle() }

                val safeSlug = ticket.title.replace(Regex("[^A-Za-z0-9]+"), "_").take(24).ifBlank { "ticket" }
                val displayName = "GalxPlay_Ticket_${safeSlug}_${System.currentTimeMillis()}.png"
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/GalxPlay Tickets")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }

                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: throw IllegalStateException("Could not create MediaStore entry")

                resolver.openOutputStream(uri)?.use { out ->
                    if (!rendered.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                        throw IllegalStateException("PNG compression failed")
                    }
                } ?: throw IllegalStateException("Could not open gallery output stream")

                rendered.recycle()

                val doneValues = ContentValues().apply {
                    put(MediaStore.Images.Media.IS_PENDING, 0)
                }
                resolver.update(uri, doneValues, null, null)
                Result.success("Pictures/GalxPlay Tickets")
            } catch (e: Throwable) {
                Result.failure(e)
            }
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
        val h = 1720
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        // 1) Deep luxury velvet theater background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(Color.parseColor("#0A0609"), Color.parseColor("#1A0F15"), Color.parseColor("#08070E")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        // Warm gold projector spotlight halo behind ticket
        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.5f, h * 0.34f, w * 0.72f,
                intArrayOf(Color.argb(72, 240, 208, 132), Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP
            )
        }
        c.drawCircle(w * 0.5f, h * 0.34f, w * 0.72f, haloPaint)

        // 2) Perforated Ticket Silhouette
        val left = 82f
        val right = w - 82f
        val top = 86f
        val bottom = h - 86f
        val corner = 44f
        val tearY = top + (bottom - top) * 0.625f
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

        val cardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                left, top, right, bottom,
                intArrayOf(Color.parseColor("#25161B"), Color.parseColor("#160E13"), Color.parseColor("#1D130E")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        c.drawPath(ticketPath, cardFill)

        // Outer metallic gold foil border
        val goldStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 5f
            shader = LinearGradient(
                left, top, right, bottom,
                intArrayOf(Color.parseColor("#F8DF9C"), Color.parseColor("#B88934"), Color.parseColor("#F4D484")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        c.drawPath(ticketPath, goldStroke)

        // Delicate inner recessed hairline frame inside upper ticket
        val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
            color = Color.argb(72, 240, 208, 132)
        }
        c.drawRoundRect(
            RectF(left + 20f, top + 20f, right - 20f, bottom - 20f),
            30f, 30f,
            innerBorder
        )

        val serifBold = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        val sansBold = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        val sansReg = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)

        // 3) TOP HEADER: Left "ADMIT ONE · GALXPLAY" + Right Prominent Gold "✓ GALXPLAY VERIFIED" Pill
        val headerLeftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F0D084")
            textSize = 27f
            letterSpacing = 0.16f
            typeface = serifBold
            textAlign = Paint.Align.LEFT
        }
        c.drawText("ADMIT ONE · CINEMA", left + 48f, top + 74f, headerLeftPaint)

        // High-contrast Verified Gold Foil Badge (top right)
        val badgeRect = RectF(right - 332f, top + 40f, right - 44f, top + 90f)
        val badgeFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                badgeRect.left, badgeRect.top, badgeRect.right, badgeRect.bottom,
                Color.parseColor("#F6DA8E"), Color.parseColor("#C99A41"), Shader.TileMode.CLAMP
            )
        }
        c.drawRoundRect(badgeRect, 25f, 25f, badgeFill)
        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1D1008")
            textSize = 21f
            letterSpacing = 0.08f
            typeface = sansBold
            textAlign = Paint.Align.CENTER
        }
        c.drawText("✓ GALXPLAY VERIFIED", badgeRect.centerX(), badgeRect.centerY() + 7.5f, badgeTextPaint)

        // 4) HERO POSTER STAGE: Ambient Blurred Backdrop + FULL UNCROPPED 2:3 PORTRAIT POSTER
        val stageRect = RectF(left + 48f, top + 114f, right - 48f, top + 686f)
        c.save()
        val stageClip = Path().apply { addRoundRect(stageRect, 28f, 28f, Path.Direction.CW) }
        c.clipPath(stageClip)

        if (poster != null) {
            // Soft blurred dark ambient backdrop built by downscaling poster
            val tiny = Bitmap.createScaledBitmap(poster, 28, 42, true)
            val ambientPaint = Paint(Paint.FILTER_BITMAP_FLAG)
            c.drawBitmap(tiny, null, stageRect, ambientPaint)
            tiny.recycle()

            // Darken ambient wall so center portrait poster pops cleanly
            c.drawRect(stageRect, Paint().apply { color = Color.argb(158, 12, 7, 10) })
            val stageVignette = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    stageRect.centerX(), stageRect.centerY(), stageRect.width() * 0.65f,
                    intArrayOf(Color.argb(35, 240, 208, 132), Color.argb(195, 10, 6, 9)),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            c.drawRect(stageRect, stageVignette)
        } else {
            val fallbackStage = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    stageRect.left, stageRect.top, stageRect.right, stageRect.bottom,
                    Color.parseColor("#381825"), Color.parseColor("#160E1F"), Shader.TileMode.CLAMP
                )
            }
            c.drawRect(stageRect, fallbackStage)
        }
        c.restore()

        val stageBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.2f
            color = Color.argb(125, 240, 208, 132)
        }
        c.drawRoundRect(stageRect, 28f, 28f, stageBorder)

        // Centered UNCROPPED 2:3 Portrait Poster inside the stage
        val posterH = 516f
        val posterW = posterH * (2f / 3f) // 344f -> exact 2:3 cinema poster aspect ratio
        val pLeft = stageRect.centerX() - posterW / 2f
        val pTop = stageRect.centerY() - posterH / 2f
        val posterRect = RectF(pLeft, pTop, pLeft + posterW, pTop + posterH)

        // Soft poster drop shadow
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(175, 0, 0, 0)
            setShadowLayer(28f, 0f, 14f, Color.argb(210, 0, 0, 0))
        }
        c.drawRoundRect(posterRect, 22f, 22f, shadowPaint)

        c.save()
        val pClip = Path().apply { addRoundRect(posterRect, 22f, 22f, Path.Direction.CW) }
        c.clipPath(pClip)
        if (poster != null) {
            // Fit inside 2:3 with minimal safe crop only if image is ultra-wide/tall
            val srcRatio = poster.width.toFloat() / poster.height.toFloat().coerceAtLeast(1f)
            val dstRatio = posterRect.width() / posterRect.height()
            val srcRect = if (srcRatio > dstRatio * 1.06f) {
                val cropW = (poster.height * dstRatio).toInt().coerceIn(1, poster.width)
                val sx = ((poster.width - cropW) / 2).coerceAtLeast(0)
                Rect(sx, 0, (sx + cropW).coerceAtMost(poster.width), poster.height)
            } else if (srcRatio < dstRatio * 0.94f) {
                val cropH = (poster.width / dstRatio).toInt().coerceIn(1, poster.height)
                val sy = ((poster.height - cropH) / 2).coerceAtLeast(0)
                Rect(0, sy, poster.width, (sy + cropH).coerceAtMost(poster.height))
            } else {
                Rect(0, 0, poster.width, poster.height)
            }
            c.drawBitmap(poster, srcRect, posterRect, Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG))
        } else {
            val noImgP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#2A1822")
            }
            c.drawRect(posterRect, noImgP)
        }
        c.restore()

        val posterFrame = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3.5f
            color = Color.parseColor("#F0D084")
        }
        c.drawRoundRect(posterRect, 22f, 22f, posterFrame)

        // 5) MULTI-LINE AUTO-WRAPPED TITLE + METADATA (between stage bottom and tearY)
        val titleMaxW = (right - left - 110f).toInt().coerceAtLeast(300)
        val titleTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFF6E5")
            textSize = if (ticket.title.length > 26) 44f else 52f
            typeface = serifBold
        }
        val titleLayout = StaticLayout.Builder
            .obtain(ticket.title, 0, ticket.title.length, titleTp, titleMaxW)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setMaxLines(2)
            .setLineSpacing(4f, 1.0f)
            .build()

        val availTop = stageRect.bottom + 24f
        val availBot = tearY - 64f
        val titleTop = (availTop + ((availBot - availTop - titleLayout.height) * 0.45f)).coerceAtLeast(availTop)
        c.save()
        c.translate(left + 55f, titleTop)
        titleLayout.draw(c)
        c.restore()

        val metaLine = listOf(
            if (ticket.mediaType == "SERIES") "WEB SERIES" else "FEATURE FILM",
            ticket.subtitle,
            ticket.year
        ).filter { it.isNotBlank() }.joinToString("  ·  ")
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D4BE98")
            textSize = 27f
            typeface = sansReg
            textAlign = Paint.Align.CENTER
        }
        c.drawText(metaLine.take(52), w * 0.5f, tearY - 30f, subPaint)

        // 6) PERFORATED GOLDEN DOTTED TEAR-LINE
        val tearPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(205, 240, 208, 132)
            style = Paint.Style.STROKE
            strokeWidth = 3.8f
            pathEffect = DashPathEffect(floatArrayOf(16f, 14f), 0f)
        }
        c.drawLine(left + notchR + 18f, tearY, right - notchR - 18f, tearY, tearPaint)

        // 7) LOWER STUB (BALANCED SPACING + EMBOSSED CIRCULAR GOLD SEAL STAMP)
        val hallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5D589")
            textSize = 33f
            letterSpacing = 0.14f
            typeface = sansBold
            textAlign = Paint.Align.CENTER
        }
        c.drawText(ticket.hallSeatLine, w * 0.5f, tearY + 76f, hallPaint)

        val dateFmt = SimpleDateFormat("dd MMM yyyy  ·  hh:mm a", Locale.US)
        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C2AE8E")
            textSize = 26f
            typeface = sansReg
            textAlign = Paint.Align.CENTER
        }
        c.drawText(dateFmt.format(Date(ticket.watchedAtMs)), w * 0.5f, tearY + 122f, datePaint)

        // Star Rating Strip
        val fullStars = ticket.rating.toInt().coerceIn(1, 5)
        val starsStr = "★".repeat(fullStars) + "☆".repeat(5 - fullStars) + "   ${String.format(Locale.US, "%.1f", ticket.rating)} / 5"
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FBBF24")
            textSize = 42f
            typeface = sansBold
            textAlign = Paint.Align.CENTER
        }
        c.drawText(starsStr, w * 0.5f, tearY + 190f, starPaint)

        // Review Quote Pill OR Official Collector Ornament (eliminates empty dead space!)
        val midStubY = tearY + 258f
        if (ticket.reviewNote.isNotBlank()) {
            val quoteBox = RectF(left + 72f, midStubY - 38f, right - 72f, midStubY + 34f)
            c.drawRoundRect(quoteBox, 18f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(38, 240, 208, 132)
            })
            c.drawRoundRect(quoteBox, 18f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1.6f
                color = Color.argb(95, 240, 208, 132)
            })
            val quotePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FFF0D4")
                textSize = 26f
                typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
                textAlign = Paint.Align.CENTER
            }
            c.drawText("“${ticket.reviewNote.take(52)}”", w * 0.5f, midStubY + 8f, quotePaint)
        } else {
            val lineP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(95, 240, 208, 132)
                strokeWidth = 2f
            }
            c.drawLine(left + 110f, midStubY, w * 0.5f - 175f, midStubY, lineP)
            c.drawLine(w * 0.5f + 175f, midStubY, right - 110f, midStubY, lineP)
            val crestP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#E3C27A")
                textSize = 21f
                letterSpacing = 0.22f
                typeface = serifBold
                textAlign = Paint.Align.CENTER
            }
            c.drawText("✦ COLLECTOR'S STUB ✦", w * 0.5f, midStubY + 7f, crestP)
        }

        // Embossed Circular Gold Stamp Seal (bottom-right of stub, tilted -14 deg)
        drawEmbossedVerifiedSeal(c, right - 134f, tearY + 148f, 64f)

        // 8) VINTAGE CINEMA BARCODE + SERIAL FOOTER
        val barTop = bottom - 186f
        val barBottom = bottom - 92f
        val barLeft = left + 92f
        val barRight = right - 92f
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(230, 248, 236, 212)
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
            color = Color.parseColor("#F0D084")
            textSize = 25f
            letterSpacing = 0.20f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        c.drawText("${ticket.ticketCode}  ·  GALXPLAY CINEMA", w * 0.5f, bottom - 44f, codePaint)

        return bmp
    }

    private fun drawEmbossedVerifiedSeal(c: Canvas, cx: Float, cy: Float, radius: Float) {
        c.save()
        c.rotate(-14f, cx, cy)

        val fillP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(34, 240, 208, 132)
        }
        c.drawCircle(cx, cy, radius, fillP)

        val outerRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3.2f
            color = Color.argb(205, 244, 212, 132)
        }
        c.drawCircle(cx, cy, radius, outerRing)

        val innerRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
            color = Color.argb(150, 244, 212, 132)
            pathEffect = DashPathEffect(floatArrayOf(6f, 5f), 0f)
        }
        c.drawCircle(cx, cy, radius - 9f, innerRing)

        val topTxt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(220, 248, 224, 158)
            textSize = 15f
            letterSpacing = 0.14f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        c.drawText("GALXPLAY", cx, cy - 12f, topTxt)

        val midTxt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFE49E")
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        c.drawText("★ ✓ ★", cx, cy + 10f, midTxt)

        val botTxt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(215, 240, 208, 132)
            textSize = 14f
            letterSpacing = 0.14f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        c.drawText("VERIFIED", cx, cy + 30f, botTxt)

        c.restore()
    }
}
