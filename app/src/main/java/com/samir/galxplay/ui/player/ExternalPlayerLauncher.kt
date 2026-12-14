package com.samir.galxplay.ui.player

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.samir.galxplay.domain.model.StreamSource
import com.samir.galxplay.engine.HostUrlGuard

object ExternalPlayerLauncher {

    fun open(
        context: Context,
        title: String,
        stream: StreamSource
    ): Result<Unit> {
        return try {
            val safeUrl = HostUrlGuard.validateSyntaxAndHost(stream.url)
            val mimeType = if (stream.isHls || safeUrl.contains(".m3u8", ignoreCase = true)) {
                "application/x-mpegURL"
            } else {
                "video/*"
            }

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(Uri.parse(safeUrl), mimeType)
                putExtra("title", title)
                if (stream.headers.isNotEmpty()) {
                    val flatHeaders = ArrayList<String>(stream.headers.size * 2)
                    stream.headers.forEach { (k, v) ->
                        flatHeaders.add(k)
                        flatHeaders.add(v)
                    }
                    putExtra("headers", flatHeaders.toTypedArray())
                }
            }

            val chooser = Intent.createChooser(intent, "Open stream with...")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
            Result.success(Unit)
        } catch (_: ActivityNotFoundException) {
            Result.failure(IllegalStateException("No external video player (VLC / MX Player) found"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
