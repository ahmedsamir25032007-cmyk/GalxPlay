package com.samir.galxplay.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.samir.galxplay.engine.OkHttpGalxFetcher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.Locale
import java.util.concurrent.TimeUnit

sealed class ApkUpdateState {
    data object Idle : ApkUpdateState()

    data class Downloading(
        val version: String,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val progress: Float
    ) : ApkUpdateState()

    data class ReadyToInstall(
        val version: String,
        val apkFile: File,
        val sizeBytes: Long
    ) : ApkUpdateState()

    data class PermissionRequired(
        val version: String,
        val apkFile: File,
        val sizeBytes: Long
    ) : ApkUpdateState()

    data class Failed(
        val version: String,
        val message: String,
        val fallbackUrl: String
    ) : ApkUpdateState()
}

object InAppApkUpdater {

    private const val UPDATES_DIR = "apk_updates"
    private const val MIN_VALID_APK_BYTES = 512L * 1024L

    private val updaterScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val downloadClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    private val _state = MutableStateFlow<ApkUpdateState>(ApkUpdateState.Idle)
    val state: StateFlow<ApkUpdateState> = _state.asStateFlow()

    @Volatile
    private var activeJob: Job? = null

    internal fun sanitizeApkFileName(version: String): String {
        val clean = version.trim()
            .replace(Regex("[^a-zA-Z0-9._-]+"), "_")
            .trim('_')
            .ifEmpty { "latest" }
        return "GalxPlay-$clean.apk"
    }

    internal fun computeDownloadProgress(downloadedBytes: Long, totalBytes: Long): Float {
        if (totalBytes <= 0L) return -1f
        return (downloadedBytes.toDouble() / totalBytes.toDouble()).toFloat().coerceIn(0f, 1f)
    }

    internal fun hasZipMagicHeader(header: ByteArray): Boolean {
        return header.size >= 2 && header[0] == 0x50.toByte() && header[1] == 0x4B.toByte()
    }

    internal fun formatTransferSize(bytes: Long): String {
        if (bytes <= 0L) return "0 MB"
        val mb = bytes.toDouble() / (1024.0 * 1024.0)
        return if (mb >= 1.0) {
            String.format(Locale.US, "%.1f MB", mb)
        } else {
            val kb = bytes.toDouble() / 1024.0
            String.format(Locale.US, "%.0f KB", kb)
        }
    }

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching { context.packageManager.canRequestPackageInstalls() }.getOrDefault(false)
        } else {
            true
        }
    }

    fun openUnknownSourcesSettings(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        return runCatching {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun cleanupOldApks(context: Context) {
        if (_state.value is ApkUpdateState.Downloading) return
        val appContext = context.applicationContext
        updaterScope.launch {
            runCatching {
                val dir = File(appContext.cacheDir, UPDATES_DIR)
                if (dir.exists() && dir.isDirectory) {
                    dir.listFiles()?.forEach { f ->
                        if (f.isFile) f.delete()
                    }
                }
            }
        }
    }

    fun cancelDownload(context: Context) {
        activeJob?.cancel()
        activeJob = null
        _state.value = ApkUpdateState.Idle
        cleanupOldApks(context)
    }

    fun resetState() {
        if (_state.value !is ApkUpdateState.Downloading) {
            _state.value = ApkUpdateState.Idle
        }
    }

    fun startDownloadAndInstall(
        context: Context,
        version: String,
        downloadUrl: String
    ) {
        if (_state.value is ApkUpdateState.Downloading) return
        val appContext = context.applicationContext

        activeJob?.cancel()
        _state.value = ApkUpdateState.Downloading(
            version = version,
            downloadedBytes = 0L,
            totalBytes = -1L,
            progress = 0f
        )

        activeJob = updaterScope.launch {
            val updatesDir = File(appContext.cacheDir, UPDATES_DIR).apply { mkdirs() }
            val fileName = sanitizeApkFileName(version)
            val partFile = File(updatesDir, "$fileName.part")
            val finalFile = File(updatesDir, fileName)

            try {
                if (!downloadUrl.startsWith("http", ignoreCase = true)) {
                    error("Invalid APK download link")
                }

                // Reuse already verified APK if present
                if (finalFile.exists() && isVerifiedApkFile(finalFile)) {
                    val size = finalFile.length()
                    _state.value = ApkUpdateState.ReadyToInstall(version, finalFile, size)
                    launchApkInstaller(appContext, version, finalFile, size)
                    return@launch
                }

                if (partFile.exists()) partFile.delete()
                if (finalFile.exists()) finalFile.delete()

                val req = Request.Builder()
                    .url(downloadUrl)
                    .header("User-Agent", OkHttpGalxFetcher.DEFAULT_USER_AGENT)
                    .header("Accept", "application/octet-stream, */*")
                    .build()

                downloadClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        error("Download failed (HTTP ${resp.code})")
                    }
                    val body = resp.body ?: error("Empty download response")
                    val totalBytes = body.contentLength()
                    var downloaded = 0L
                    var lastEmitMs = 0L

                    body.byteStream().use { input ->
                        FileOutputStream(partFile).use { output ->
                            val buffer = ByteArray(16 * 1024)
                            while (true) {
                                if (!isActive) throw CancellationException("Download cancelled")
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                downloaded += read

                                val now = System.currentTimeMillis()
                                if (now - lastEmitMs >= 75L || (totalBytes > 0L && downloaded >= totalBytes)) {
                                    lastEmitMs = now
                                    _state.value = ApkUpdateState.Downloading(
                                        version = version,
                                        downloadedBytes = downloaded,
                                        totalBytes = totalBytes,
                                        progress = computeDownloadProgress(downloaded, totalBytes)
                                    )
                                }
                            }
                            output.flush()
                        }
                    }
                }

                if (!isVerifiedApkFile(partFile)) {
                    partFile.delete()
                    error("Downloaded file is not a valid APK package")
                }

                if (!partFile.renameTo(finalFile)) {
                    partFile.copyTo(finalFile, overwrite = true)
                    partFile.delete()
                }

                val finalSize = finalFile.length()
                _state.value = ApkUpdateState.ReadyToInstall(version, finalFile, finalSize)
                launchApkInstaller(appContext, version, finalFile, finalSize)
            } catch (e: CancellationException) {
                partFile.delete()
                _state.value = ApkUpdateState.Idle
                throw e
            } catch (e: Exception) {
                partFile.delete()
                _state.value = ApkUpdateState.Failed(
                    version = version,
                    message = e.message ?: "Update download failed",
                    fallbackUrl = downloadUrl
                )
            }
        }
    }

    fun installCurrentApk(context: Context): Boolean {
        val current = _state.value
        val (version, file, size) = when (current) {
            is ApkUpdateState.ReadyToInstall -> Triple(current.version, current.apkFile, current.sizeBytes)
            is ApkUpdateState.PermissionRequired -> Triple(current.version, current.apkFile, current.sizeBytes)
            else -> return false
        }
        if (!file.exists()) {
            _state.value = ApkUpdateState.Idle
            return false
        }
        return launchApkInstaller(context.applicationContext, version, file, size)
    }

    private fun launchApkInstaller(
        context: Context,
        version: String,
        apkFile: File,
        sizeBytes: Long
    ): Boolean {
        if (!canInstallPackages(context)) {
            _state.value = ApkUpdateState.PermissionRequired(version, apkFile, sizeBytes)
            return false
        }
        return runCatching {
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            _state.value = ApkUpdateState.ReadyToInstall(version, apkFile, sizeBytes)
            context.startActivity(installIntent)
            true
        }.onFailure { err ->
            _state.value = ApkUpdateState.Failed(
                version = version,
                message = err.message ?: "Could not open Android package installer",
                fallbackUrl = "${GalxMaintenanceManager.GITHUB_REPO_URL}/releases/latest"
            )
        }.getOrDefault(false)
    }

    private fun isVerifiedApkFile(file: File): Boolean {
        if (!file.exists() || file.length() < MIN_VALID_APK_BYTES) return false
        return runCatching {
            val header = ByteArray(4)
            val count = FileInputStream(file).use { it.read(header) }
            count >= 2 && hasZipMagicHeader(header)
        }.getOrDefault(false)
    }
}
