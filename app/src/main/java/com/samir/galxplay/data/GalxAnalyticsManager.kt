package com.samir.galxplay.data

import android.content.Context
import android.os.Bundle
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.samir.galxplay.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import okhttp3.FormBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URLEncoder
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.UUID
import java.util.concurrent.TimeUnit

data class ReleaseDownloadEntry(
    val tagName: String,
    val title: String,
    val downloads: Int,
    val publishedAt: String
)

data class GitHubDownloadStats(
    val totalDownloads: Int,
    val releases: List<ReleaseDownloadEntry>,
    val fetchedAtMs: Long
)

data class VersionUserCount(
    val version: String,
    val count: Int
)

data class ActiveUserStats(
    val totalUniqueDevices: Int,
    val onlineLast15Min: Int,
    val activeToday: Int,
    val activeLast7Days: Int,
    val newToday: Int,
    val versionBreakdown: List<VersionUserCount>,
    val fetchedAtMs: Long
)

data class RemoteAnnouncement(
    val id: String,
    val enabled: Boolean,
    val title: String,
    val message: String,
    val ctaLabel: String = "",
    val ctaAction: String = "",
    val tone: String = "info",
    val updatedAtMs: Long = 0L
)

data class OwnerAuthResult(
    val success: Boolean,
    val email: String = "",
    val error: String? = null
)

private data class FirebaseRuntimeConfig(
    val databaseUrl: String,
    val apiKey: String
)

object GalxAnalyticsManager {

    internal const val RESUME_PING_INTERVAL_MS = 10L * 60L * 1000L

    private const val PREFS_NAME = "galxplay_analytics"
    private const val KEY_INSTALL_ID = "install_id"
    private const val KEY_FIRST_SEEN_UTC = "first_seen_utc"
    private const val KEY_OWNER_EMAIL = "owner_email"
    private const val KEY_OWNER_REFRESH_TOKEN = "owner_refresh_token"
    private const val GITHUB_RELEASES_URL =
        "https://api.github.com/repos/ahmedsamir25032007-cmyk/GalxPlay/releases?per_page=30"

    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    private val DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    @Volatile
    private var cachedIdToken: String? = null

    @Volatile
    private var cachedTokenExpiryMs: Long = 0L

    private val analyticsScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val heartbeatInFlight = AtomicBoolean(false)

    @Volatile
    private var lastHeartbeatSuccessMs: Long = 0L

    internal fun shouldSendResumeHeartbeat(
        lastPingMs: Long,
        nowMs: Long,
        minIntervalMs: Long = RESUME_PING_INTERVAL_MS
    ): Boolean {
        if (lastPingMs <= 0L) return true
        val elapsed = nowMs - lastPingMs
        return elapsed < 0L || elapsed >= minIntervalMs
    }

    fun todayUtcDate(nowMs: Long = System.currentTimeMillis()): String {
        return Instant.ofEpochMilli(nowMs).atZone(ZoneOffset.UTC).toLocalDate().format(DATE_FORMATTER)
    }

    fun daysAgoUtcDate(days: Long, nowMs: Long = System.currentTimeMillis()): String {
        return Instant.ofEpochMilli(nowMs)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()
            .minusDays(days)
            .format(DATE_FORMATTER)
    }

    internal fun buildHeartbeatPayloadJson(
        versionName: String,
        versionCode: Int,
        todayUtc: String,
        firstSeenUtc: String
    ): String {
        val safeVersion = versionName.trim().ifBlank { "0.0.0" }.take(24)
        val tsObj = JsonObject().apply {
            addProperty(".sv", "timestamp")
        }
        val root = JsonObject().apply {
            addProperty("v", safeVersion)
            addProperty("vc", versionCode)
            addProperty("d", todayUtc)
            add("ts", tsObj)
            addProperty("fs", firstSeenUtc)
        }
        return root.toString()
    }

    internal fun parseGitHubReleasesJson(
        json: String,
        nowMs: Long = System.currentTimeMillis()
    ): GitHubDownloadStats {
        val trimmed = json.trim()
        if (trimmed.isEmpty() || !trimmed.startsWith("[")) {
            return GitHubDownloadStats(0, emptyList(), nowMs)
        }
        val array = JsonParser.parseString(trimmed).asJsonArray
        val entries = mutableListOf<ReleaseDownloadEntry>()
        var grandTotal = 0

        for (el in array) {
            if (!el.isJsonObject) continue
            val obj = el.asJsonObject
            val tag = obj.get("tag_name")?.takeIf { it.isJsonPrimitive }?.asString?.trim().orEmpty()
            if (tag.isEmpty()) continue
            val title = obj.get("name")?.takeIf { it.isJsonPrimitive }?.asString?.trim().orEmpty().ifBlank { tag }
            val published = obj.get("published_at")?.takeIf { it.isJsonPrimitive }?.asString?.take(10).orEmpty()

            var relDownloads = 0
            val assets = obj.get("assets")?.takeIf { it.isJsonArray }?.asJsonArray
            if (assets != null) {
                for (assetEl in assets) {
                    if (!assetEl.isJsonObject) continue
                    val count = assetEl.asJsonObject.get("download_count")
                        ?.takeIf { it.isJsonPrimitive }
                        ?.asInt ?: 0
                    relDownloads += count.coerceAtLeast(0)
                }
            }
            grandTotal += relDownloads
            entries.add(
                ReleaseDownloadEntry(
                    tagName = tag,
                    title = title,
                    downloads = relDownloads,
                    publishedAt = published
                )
            )
        }

        return GitHubDownloadStats(
            totalDownloads = grandTotal,
            releases = entries,
            fetchedAtMs = nowMs
        )
    }

    internal fun parseFirebaseDevicesJson(
        json: String,
        nowMs: Long = System.currentTimeMillis(),
        todayUtc: String = todayUtcDate(nowMs),
        sevenDaysAgoUtc: String = daysAgoUtcDate(6, nowMs)
    ): ActiveUserStats {
        val trimmed = json.trim()
        if (trimmed.isEmpty() || trimmed == "null" || !trimmed.startsWith("{")) {
            return ActiveUserStats(0, 0, 0, 0, 0, emptyList(), nowMs)
        }

        val root = JsonParser.parseString(trimmed).asJsonObject
        var total = 0
        var online15m = 0
        var activeToday = 0
        var active7d = 0
        var newToday = 0
        val versionMap = mutableMapOf<String, Int>()
        val onlineWindowMs = 15L * 60L * 1000L
        val futureSkewMs = 5L * 60L * 1000L

        for ((_, value) in root.entrySet()) {
            if (!value.isJsonObject) continue
            val dev = value.asJsonObject
            total++

            val version = dev.get("v")
                ?.takeIf { it.isJsonPrimitive }
                ?.asString
                ?.trim()
                .orEmpty()
                .ifBlank { "unknown" }
            versionMap[version] = (versionMap[version] ?: 0) + 1

            val lastDay = dev.get("d")
                ?.takeIf { it.isJsonPrimitive }
                ?.asString
                ?.trim()
                .orEmpty()
            val firstSeen = dev.get("fs")
                ?.takeIf { it.isJsonPrimitive }
                ?.asString
                ?.trim()
                .orEmpty()
            val lastTs = runCatching {
                dev.get("ts")?.takeIf { it.isJsonPrimitive }?.asLong ?: 0L
            }.getOrDefault(0L)

            if (lastDay == todayUtc) activeToday++
            if (lastDay.length == 10 && lastDay >= sevenDaysAgoUtc) active7d++
            if (firstSeen == todayUtc) newToday++
            if (lastTs > 0L) {
                val delta = nowMs - lastTs
                if (delta in (-futureSkewMs)..onlineWindowMs) {
                    online15m++
                }
            }
        }

        val breakdown = versionMap.entries
            .map { VersionUserCount(it.key, it.value) }
            .sortedWith(compareByDescending<VersionUserCount> { it.count }.thenByDescending { it.version })

        return ActiveUserStats(
            totalUniqueDevices = total,
            onlineLast15Min = online15m,
            activeToday = activeToday,
            activeLast7Days = active7d,
            newToday = newToday,
            versionBreakdown = breakdown,
            fetchedAtMs = nowMs
        )
    }

    private fun resolveFirebaseConfig(context: Context): FirebaseRuntimeConfig? {
        val appContext = context.applicationContext
        val options = runCatching {
            val apps = FirebaseApp.getApps(appContext)
            if (apps.isNotEmpty()) apps.first().options else FirebaseApp.initializeApp(appContext)?.options
        }.getOrNull()

        var dbUrl = options?.databaseUrl?.trim().orEmpty()
        var apiKey = options?.apiKey?.trim().orEmpty()

        if (dbUrl.isBlank()) {
            val resId = appContext.resources.getIdentifier(
                "firebase_database_url",
                "string",
                appContext.packageName
            )
            if (resId != 0) dbUrl = runCatching { appContext.getString(resId).trim() }.getOrDefault("")
        }
        if (apiKey.isBlank()) {
            val resId = appContext.resources.getIdentifier(
                "google_api_key",
                "string",
                appContext.packageName
            )
            if (resId != 0) apiKey = runCatching { appContext.getString(resId).trim() }.getOrDefault("")
        }

        dbUrl = dbUrl.trimEnd('/')
        if (dbUrl.isBlank() || apiKey.isBlank()) return null
        return FirebaseRuntimeConfig(databaseUrl = dbUrl, apiKey = apiKey)
    }

    private fun getOrCreateInstallId(context: Context): String {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_INSTALL_ID, null)?.trim()
        if (!existing.isNullOrBlank() && existing.length in 12..64) {
            return existing
        }
        val generated = UUID.randomUUID().toString()
        prefs.edit().putString(KEY_INSTALL_ID, generated).apply()
        return generated
    }

    private fun getOrCreateFirstSeenUtc(context: Context, todayUtc: String): String {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_FIRST_SEEN_UTC, null)?.trim()
        if (!existing.isNullOrBlank() && existing.length == 10) {
            return existing
        }
        prefs.edit().putString(KEY_FIRST_SEEN_UTC, todayUtc).apply()
        return todayUtc
    }

    suspend fun initAndPingOnLaunch(context: Context) {
        val appContext = context.applicationContext
        runCatching {
            val analytics = FirebaseAnalytics.getInstance(appContext)
            val bundle = Bundle().apply {
                putString("app_version", BuildConfig.VERSION_NAME)
                putInt("version_code", BuildConfig.VERSION_CODE)
            }
            analytics.logEvent("galx_app_launch", bundle)
        }
        sendHeartbeatIfDue(appContext)
    }

    fun onAppResumed(context: Context) {
        val appContext = context.applicationContext
        if (!shouldSendResumeHeartbeat(lastHeartbeatSuccessMs, System.currentTimeMillis())) return
        analyticsScope.launch {
            sendHeartbeatIfDue(appContext)
        }
    }

    suspend fun sendHeartbeatIfDue(context: Context): Boolean {
        if (!shouldSendResumeHeartbeat(lastHeartbeatSuccessMs, System.currentTimeMillis())) {
            return false
        }
        return sendDeviceHeartbeat(context)
    }

    suspend fun sendDeviceHeartbeat(context: Context): Boolean = withContext(Dispatchers.IO) {
        if (!heartbeatInFlight.compareAndSet(false, true)) return@withContext false
        try {
            runCatching {
                val cfg = resolveFirebaseConfig(context) ?: return@runCatching false
                val installId = getOrCreateInstallId(context)
                val todayUtc = todayUtcDate()
                val firstSeenUtc = getOrCreateFirstSeenUtc(context, todayUtc)
                val payload = buildHeartbeatPayloadJson(
                    versionName = BuildConfig.VERSION_NAME,
                    versionCode = BuildConfig.VERSION_CODE,
                    todayUtc = todayUtc,
                    firstSeenUtc = firstSeenUtc
                )
                val url = "${cfg.databaseUrl}/devices/$installId.json"
                val req = Request.Builder()
                    .url(url)
                    .put(payload.toRequestBody(JSON_MEDIA_TYPE))
                    .header("Accept", "application/json")
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) {
                        lastHeartbeatSuccessMs = System.currentTimeMillis()
                        true
                    } else {
                        false
                    }
                }
            }.getOrDefault(false)
        } finally {
            heartbeatInFlight.set(false)
        }
    }

    suspend fun fetchGitHubDownloadStats(): Result<GitHubDownloadStats> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url(GITHUB_RELEASES_URL)
                .get()
                .header("User-Agent", "GalxPlay-App/${BuildConfig.VERSION_NAME}")
                .header("Accept", "application/vnd.github+json")
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    error("GitHub API HTTP ${resp.code}")
                }
                parseGitHubReleasesJson(body)
            }
        }
    }

    fun getSavedOwnerEmail(context: Context): String? {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_OWNER_EMAIL, null)?.takeIf { it.isNotBlank() }
    }

    fun hasSavedOwnerSession(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return !prefs.getString(KEY_OWNER_REFRESH_TOKEN, null).isNullOrBlank()
    }

    fun signOutOwner(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .remove(KEY_OWNER_EMAIL)
            .remove(KEY_OWNER_REFRESH_TOKEN)
            .apply()
        cachedIdToken = null
        cachedTokenExpiryMs = 0L
    }

    suspend fun signInOwner(
        context: Context,
        email: String,
        password: String
    ): OwnerAuthResult = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || password.isBlank()) {
            return@withContext OwnerAuthResult(false, error = "Enter email and password")
        }
        val cfg = resolveFirebaseConfig(context)
            ?: return@withContext OwnerAuthResult(
                false,
                error = "Firebase config missing in this build"
            )

        runCatching {
            val bodyObj = JsonObject().apply {
                addProperty("email", cleanEmail)
                addProperty("password", password)
                addProperty("returnSecureToken", true)
            }
            val url =
                "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=${
                    URLEncoder.encode(cfg.apiKey, "UTF-8")
                }"
            val req = Request.Builder()
                .url(url)
                .post(bodyObj.toString().toRequestBody(JSON_MEDIA_TYPE))
                .build()

            httpClient.newCall(req).execute().use { resp ->
                val text = resp.body?.string().orEmpty()
                val parsed = runCatching { JsonParser.parseString(text).asJsonObject }.getOrNull()
                if (!resp.isSuccessful || parsed == null) {
                    val fbMsg = parsed?.getAsJsonObject("error")?.get("message")?.asString
                    val friendly = when (fbMsg) {
                        "INVALID_LOGIN_CREDENTIALS", "INVALID_PASSWORD", "EMAIL_NOT_FOUND" ->
                            "Wrong email or password"
                        "TOO_MANY_ATTEMPTS_TRY_LATER" ->
                            "Too many attempts — try again later"
                        else -> fbMsg ?: "Sign-in failed (HTTP ${resp.code})"
                    }
                    return@withContext OwnerAuthResult(false, error = friendly)
                }

                val idToken = parsed.get("idToken")?.asString.orEmpty()
                val refreshToken = parsed.get("refreshToken")?.asString.orEmpty()
                val expiresSec = parsed.get("expiresIn")?.asString?.toLongOrNull() ?: 3600L
                if (idToken.isBlank() || refreshToken.isBlank()) {
                    return@withContext OwnerAuthResult(false, error = "Invalid auth token response")
                }

                cachedIdToken = idToken
                cachedTokenExpiryMs = System.currentTimeMillis() + (expiresSec * 1000L)

                val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                prefs.edit()
                    .putString(KEY_OWNER_EMAIL, cleanEmail)
                    .putString(KEY_OWNER_REFRESH_TOKEN, refreshToken)
                    .apply()

                OwnerAuthResult(success = true, email = cleanEmail)
            }
        }.getOrElse { err ->
            OwnerAuthResult(false, error = err.message ?: "Network error while signing in")
        }
    }

    private fun obtainValidIdToken(context: Context, cfg: FirebaseRuntimeConfig): String? {
        val now = System.currentTimeMillis()
        val existing = cachedIdToken
        if (!existing.isNullOrBlank() && now < cachedTokenExpiryMs - 60_000L) {
            return existing
        }

        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val refreshToken = prefs.getString(KEY_OWNER_REFRESH_TOKEN, null)?.trim()
        if (refreshToken.isNullOrBlank()) return null

        val form = FormBody.Builder()
            .add("grant_type", "refresh_token")
            .add("refresh_token", refreshToken)
            .build()
        val url = "https://securetoken.googleapis.com/v1/token?key=${URLEncoder.encode(cfg.apiKey, "UTF-8")}"
        val req = Request.Builder().url(url).post(form).build()

        httpClient.newCall(req).execute().use { resp ->
            val text = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) return null
            val obj = runCatching { JsonParser.parseString(text).asJsonObject }.getOrNull() ?: return null
            val newIdToken = obj.get("id_token")?.asString.orEmpty()
            val newRefresh = obj.get("refresh_token")?.asString.orEmpty()
            val expiresSec = obj.get("expires_in")?.asString?.toLongOrNull() ?: 3600L
            if (newIdToken.isBlank()) return null

            cachedIdToken = newIdToken
            cachedTokenExpiryMs = System.currentTimeMillis() + (expiresSec * 1000L)
            if (newRefresh.isNotBlank()) {
                prefs.edit().putString(KEY_OWNER_REFRESH_TOKEN, newRefresh).apply()
            }
            return newIdToken
        }
    }

    suspend fun fetchActiveUserStats(context: Context): Result<ActiveUserStats> = withContext(Dispatchers.IO) {
        runCatching {
            val cfg = resolveFirebaseConfig(context)
                ?: error("Firebase config missing in this APK build")
            val idToken = obtainValidIdToken(context, cfg)
                ?: error("Not signed in — please sign in with your Owner account")

            val url = "${cfg.databaseUrl}/devices.json?auth=${URLEncoder.encode(idToken, "UTF-8")}"
            val req = Request.Builder()
                .url(url)
                .get()
                .header("Accept", "application/json")
                .build()

            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (resp.code == 401 || resp.code == 403) {
                    cachedIdToken = null
                    cachedTokenExpiryMs = 0L
                    error("Access denied (HTTP ${resp.code}) — check Owner UID in Firebase Rules")
                }
                if (!resp.isSuccessful) {
                    error("Firebase DB error (HTTP ${resp.code})")
                }
                parseFirebaseDevicesJson(body)
            }
        }
    }

    internal fun sanitizeAnalyticsTag(raw: String, maxLen: Int = 32): String {
        val cleaned = raw.trim().lowercase(java.util.Locale.US).replace(Regex("[^a-z0-9_-]+"), "_").trim('_')
        return cleaned.take(maxLen).ifEmpty { "unknown" }
    }

    fun logProviderHealth(
        context: Context,
        providerId: String,
        operation: String,
        success: Boolean,
        itemCount: Int = 0,
        errorHint: String? = null
    ) {
        val appContext = context.applicationContext
        val safeProvider = sanitizeAnalyticsTag(providerId, 32)
        val safeOp = sanitizeAnalyticsTag(operation, 20)
        runCatching {
            val analytics = FirebaseAnalytics.getInstance(appContext)
            val bundle = Bundle().apply {
                putString("provider_id", safeProvider)
                putString("operation", safeOp)
                putString("status", if (success) "ok" else "fail")
                putInt("item_count", itemCount.coerceAtLeast(0))
                putString("app_version", BuildConfig.VERSION_NAME)
            }
            analytics.logEvent("galx_provider_health", bundle)
        }
        if (!success) {
            runCatching {
                val safeErr = errorHint?.take(80).orEmpty()
                FirebaseCrashlytics.getInstance().log("provider_fail:$safeProvider:$safeOp:$safeErr")
            }
        }
    }

    internal fun buildAnnouncementPayloadJson(notice: RemoteAnnouncement): String {
        val obj = JsonObject().apply {
            addProperty("id", notice.id.ifBlank { "notice_default" })
            addProperty("enabled", notice.enabled)
            addProperty("title", notice.title.trim())
            addProperty("message", notice.message.trim())
            addProperty("ctaLabel", notice.ctaLabel.trim())
            addProperty("ctaAction", notice.ctaAction.trim())
            addProperty("tone", notice.tone.trim().ifBlank { "info" })
            addProperty("updatedAtMs", if (notice.updatedAtMs > 0L) notice.updatedAtMs else System.currentTimeMillis())
        }
        return obj.toString()
    }

    internal fun parseAnnouncementJson(rawJson: String, includeDisabled: Boolean = false): RemoteAnnouncement? {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty() || trimmed == "null") return null
        val rootEl = runCatching { JsonParser.parseString(trimmed) }.getOrNull() ?: return null
        if (!rootEl.isJsonObject) return null
        val obj = rootEl.asJsonObject
        val enabled = runCatching { obj.get("enabled")?.asBoolean }.getOrNull() ?: false
        val message = runCatching { obj.get("message")?.asString?.trim() }.getOrNull().orEmpty()
        if (!includeDisabled && (!enabled || message.isBlank())) return null
        val title = runCatching { obj.get("title")?.asString?.trim() }.getOrNull().orEmpty()
        val id = runCatching { obj.get("id")?.asString?.trim() }.getOrNull().orEmpty().ifBlank {
            "notice_${title.hashCode()}_${message.hashCode()}"
        }
        val ctaLabel = runCatching { obj.get("ctaLabel")?.asString?.trim() }.getOrNull().orEmpty()
        val ctaAction = runCatching { obj.get("ctaAction")?.asString?.trim() }.getOrNull().orEmpty()
        val tone = runCatching { obj.get("tone")?.asString?.trim() }.getOrNull().orEmpty().ifBlank { "info" }
        val updatedAtMs = runCatching { obj.get("updatedAtMs")?.asLong }.getOrNull() ?: 0L
        return RemoteAnnouncement(
            id = id,
            enabled = enabled,
            title = title,
            message = message,
            ctaLabel = ctaLabel,
            ctaAction = ctaAction,
            tone = tone,
            updatedAtMs = updatedAtMs
        )
    }

    suspend fun fetchRemoteAnnouncement(
        context: Context,
        includeDisabled: Boolean = false
    ): RemoteAnnouncement? = withContext(Dispatchers.IO) {
        runCatching {
            val cfg = resolveFirebaseConfig(context) ?: return@runCatching null
            val url = "${cfg.databaseUrl}/announcement.json"
            val req = Request.Builder()
                .url(url)
                .get()
                .header("Accept", "application/json")
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                parseAnnouncementJson(resp.body?.string().orEmpty(), includeDisabled = includeDisabled)
            }
        }.getOrNull()
    }

    suspend fun publishRemoteAnnouncement(
        context: Context,
        notice: RemoteAnnouncement
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val cfg = resolveFirebaseConfig(context)
                ?: error("Firebase config missing in this APK build")
            val idToken = obtainValidIdToken(context, cfg)
                ?: error("Not signed in — please sign in with your Owner account")
            val payload = buildAnnouncementPayloadJson(notice)
            val url = "${cfg.databaseUrl}/announcement.json?auth=${URLEncoder.encode(idToken, "UTF-8")}"
            val req = Request.Builder()
                .url(url)
                .put(payload.toRequestBody(JSON_MEDIA_TYPE))
                .header("Accept", "application/json")
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (resp.code == 401 || resp.code == 403) {
                    cachedIdToken = null
                    cachedTokenExpiryMs = 0L
                    error("Access denied (HTTP ${resp.code}) — check announcement rule in Firebase Rules")
                }
                if (!resp.isSuccessful) {
                    error("Firebase DB error (HTTP ${resp.code})")
                }
                Unit
            }
        }
    }
}
