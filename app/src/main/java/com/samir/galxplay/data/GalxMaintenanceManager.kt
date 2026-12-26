package com.samir.galxplay.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import coil.imageLoader
import com.google.gson.JsonParser
import com.samir.galxplay.BuildConfig
import com.samir.galxplay.engine.OkHttpGalxFetcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.Locale
import java.util.concurrent.TimeUnit

data class StorageStats(
    val downloadsBytes: Long,
    val imageCacheBytes: Long
) {
    val totalBytes: Long get() = downloadsBytes + imageCacheBytes
}

sealed class UpdateCheckResult {
    data class UpdateAvailable(
        val latestVersion: String,
        val releaseNotes: String,
        val downloadUrl: String
    ) : UpdateCheckResult()

    data class UpToDate(val currentVersion: String) : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

object GalxMaintenanceManager {

    internal const val AUTO_UPDATE_CHECK_INTERVAL_MS = 30L * 60L * 1000L

    internal fun shouldRunAutoUpdateCheck(
        lastCheckMs: Long,
        nowMs: Long,
        intervalMs: Long = AUTO_UPDATE_CHECK_INTERVAL_MS
    ): Boolean {
        if (lastCheckMs <= 0L) return true
        val elapsed = nowMs - lastCheckMs
        return elapsed < 0L || elapsed >= intervalMs
    }

    const val DEVELOPER_NAME = "Samir Ahmed Sardar"
    const val SUPPORT_UPI_ID = "Smirahmed2503@ptyes"
    const val SUPPORT_EMAIL = "ahmedsamir25032007@gmail.com"
    const val GITHUB_REPO_URL = "https://github.com/ahmedsamir25032007-cmyk/GalxPlay"
    private const val GITHUB_LATEST_RELEASE_API =
        "https://api.github.com/repos/ahmedsamir25032007-cmyk/GalxPlay/releases/latest"

    private val updateClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(7, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .callTimeout(10, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    fun resolveDrawableId(context: Context, drawableName: String): Int {
        return context.resources.getIdentifier(drawableName, "drawable", context.packageName)
    }

    suspend fun computeStorageStats(context: Context): StorageStats = withContext(Dispatchers.IO) {
        val candidateDownloadDirs = listOfNotNull(
            context.getExternalFilesDir(null)?.let { File(it, "galx_downloads") },
            File(context.filesDir, "galx_downloads")
        ).distinctBy { runCatching { it.canonicalPath }.getOrElse { it.absolutePath } }

        val diskDlBytes = candidateDownloadDirs.sumOf { directorySizeBytes(it) }
        val engineDlBytes = runCatching {
            com.samir.galxplay.download.GalxDownloadEngine
                .getInstance(context)
                .downloads
                .value
                .sumOf { it.bytesDownloaded.coerceAtLeast(0L) }
        }.getOrDefault(0L)

        val imageCacheDir = File(context.cacheDir, "image_cache")
        val httpCacheDir = File(context.cacheDir, "http_cache")
        val dlBytes = maxOf(diskDlBytes, engineDlBytes)
        val cacheBytes = directorySizeBytes(imageCacheDir) + directorySizeBytes(httpCacheDir)
        StorageStats(downloadsBytes = dlBytes, imageCacheBytes = cacheBytes)
    }

    suspend fun clearImageCache(context: Context): Long = withContext(Dispatchers.IO) {
        val imageCacheDir = File(context.cacheDir, "image_cache")
        val httpCacheDir = File(context.cacheDir, "http_cache")
        val before = directorySizeBytes(imageCacheDir) + directorySizeBytes(httpCacheDir)
        runCatching { context.imageLoader.memoryCache?.clear() }
        runCatching { imageCacheDir.deleteRecursively() }
        runCatching { httpCacheDir.deleteRecursively() }
        before
    }

    suspend fun checkForUpdates(): UpdateCheckResult = withContext(Dispatchers.IO) {
        val current = BuildConfig.VERSION_NAME
        val req = Request.Builder()
            .url(GITHUB_LATEST_RELEASE_API)
            .header("User-Agent", OkHttpGalxFetcher.DEFAULT_USER_AGENT)
            .header("Accept", "application/vnd.github+json")
            .build()
        try {
            updateClient.newCall(req).execute().use { res ->
                if (res.code == 404) {
                    return@withContext UpdateCheckResult.UpToDate(current)
                }
                if (!res.isSuccessful) {
                    return@withContext UpdateCheckResult.Error("Server responded with HTTP ${res.code}")
                }
                val body = res.body?.string().orEmpty()
                val obj = JsonParser.parseString(body).asJsonObject
                val tag = obj.get("tag_name")?.takeIf { !it.isJsonNull }?.asString?.trim().orEmpty()
                val notes = obj.get("body")?.takeIf { !it.isJsonNull }?.asString?.trim().orEmpty()
                var downloadUrl = obj.get("html_url")?.takeIf { !it.isJsonNull }?.asString?.trim().orEmpty()

                val assets = obj.getAsJsonArray("assets")
                if (assets != null) {
                    for (el in assets) {
                        if (!el.isJsonObject) continue
                        val assetObj = el.asJsonObject
                        val name = assetObj.get("name")?.takeIf { !it.isJsonNull }?.asString.orEmpty()
                        val url = assetObj.get("browser_download_url")?.takeIf { !it.isJsonNull }?.asString.orEmpty()
                        if (name.endsWith(".apk", ignoreCase = true) && url.startsWith("http")) {
                            downloadUrl = url
                            break
                        }
                    }
                }

                if (tag.isBlank()) {
                    return@withContext UpdateCheckResult.UpToDate(current)
                }
                if (isNewerVersion(latest = tag, current = current)) {
                    UpdateCheckResult.UpdateAvailable(
                        latestVersion = tag,
                        releaseNotes = notes.ifBlank { "Bug fixes, playback stability & performance improvements." },
                        downloadUrl = downloadUrl.ifBlank { "$GITHUB_REPO_URL/releases" }
                    )
                } else {
                    UpdateCheckResult.UpToDate(current)
                }
            }
        } catch (e: Exception) {
            UpdateCheckResult.Error(e.message ?: "Could not reach update server")
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun launchUpiPayment(context: Context, amountInr: Int? = null): Boolean {
        val builder = Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", SUPPORT_UPI_ID)
            .appendQueryParameter("pn", DEVELOPER_NAME)
            .appendQueryParameter("tn", "Buy a coffee for GalxPlay")
            .appendQueryParameter("cu", "INR")
        if (amountInr != null && amountInr > 0) {
            builder.appendQueryParameter("am", amountInr.toString())
        }
        val intent = Intent(Intent.ACTION_VIEW, builder.build())
        return try {
            context.startActivity(Intent.createChooser(intent, "Pay via UPI"))
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openExternalUrl(context: Context, url: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun shareGalxPlay(context: Context) {
        val shareText = buildString {
            append("Check out GalxPlay — a fast, ad-free, Liquid Glass streaming & offline player for Android!\n")
            append("Built solo by $DEVELOPER_NAME.\n")
            append(GITHUB_REPO_URL)
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "GalxPlay — Streaming & Media Player")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "Share GalxPlay"))
        }
    }

    fun sendFeedbackEmail(
        context: Context,
        isBugReport: Boolean,
        title: String,
        details: String,
        attachmentUri: Uri?
    ): Boolean {
        val tag = if (isBugReport) "Bug Report" else "Feature Idea"
        val subject = "[GalxPlay $tag] ${title.trim().ifBlank { "User Feedback" }}"
        val body = buildString {
            append(details.trim())
            append("\n\n---\n")
            append("App: GalxPlay v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})\n")
            append("Device: ${Build.MANUFACTURER} ${Build.MODEL}\n")
            append("Android: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})\n")
        }

        val intent = if (attachmentUri != null) {
            Intent(Intent.ACTION_SEND).apply {
                type = "image/*"
                putExtra(Intent.EXTRA_EMAIL, arrayOf(SUPPORT_EMAIL))
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
                putExtra(Intent.EXTRA_STREAM, attachmentUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                clipData = ClipData.newRawUri("attachment", attachmentUri)
            }
        } else {
            Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_EMAIL, arrayOf(SUPPORT_EMAIL))
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
            }
        }

        return try {
            context.startActivity(Intent.createChooser(intent, "Send via Email"))
            true
        } catch (_: Exception) {
            false
        }
    }

    fun formatBytesReadable(bytes: Long): String {
        if (bytes <= 0L) return "0 MB"
        val mb = bytes / (1024.0 * 1024.0)
        return when {
            mb >= 1024.0 -> String.format(Locale.US, "%.2f GB", mb / 1024.0)
            mb >= 10.0 -> String.format(Locale.US, "%.1f MB", mb)
            mb >= 0.1 -> String.format(Locale.US, "%.2f MB", mb)
            else -> "${(bytes / 1024L).coerceAtLeast(1L)} KB"
        }
    }

    private fun directorySizeBytes(file: File): Long {
        if (!file.exists()) return 0L
        if (file.isFile) return file.length()
        var total = 0L
        file.listFiles()?.forEach { child ->
            total += directorySizeBytes(child)
        }
        return total
    }

    private fun isNewerVersion(latest: String, current: String): Boolean {
        val latestParts = extractVersionParts(latest)
        val currentParts = extractVersionParts(current)
        if (latestParts.isEmpty()) return false
        val maxLen = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l != c) return l > c
        }
        return false
    }

    private fun extractVersionParts(raw: String): List<Int> {
        return Regex("""\d+""").findAll(raw).mapNotNull { it.value.toIntOrNull() }.toList()
    }
}
