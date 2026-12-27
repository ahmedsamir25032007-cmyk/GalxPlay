package com.samir.galxplay.engine

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import java.net.URI
import java.util.concurrent.ConcurrentHashMap

data class CloudflareChallengeRequest(
    val url: String,
    val host: String,
    val headers: Map<String, String>
)

data class CloudflareSolveResult(
    val url: String,
    val cookies: String,
    val userAgent: String,
    val html: String
)

private data class CachedClearance(
    val cookies: String,
    val userAgent: String,
    val expiresAtMs: Long
)

object CloudflareWafManager {
    private const val CLEARANCE_TTL_MS = 25L * 60L * 1000L
    private const val CANCEL_COOLDOWN_MS = 25L * 1000L
    private const val SOLVE_TIMEOUT_MS = 90L * 1000L

    private val clearanceCache = ConcurrentHashMap<String, CachedClearance>()
    private val cancelCooldownByHost = ConcurrentHashMap<String, Long>()
    private val solveMutex = Mutex()

    private val _activeRequest = MutableStateFlow<CloudflareChallengeRequest?>(null)
    val activeRequest: StateFlow<CloudflareChallengeRequest?> = _activeRequest.asStateFlow()

    @Volatile
    private var pendingDeferred: CompletableDeferred<CloudflareSolveResult?>? = null

    fun extractHost(url: String): String {
        return runCatching { URI(url).host?.lowercase()?.removePrefix("www.").orEmpty() }
            .getOrDefault("")
    }

    fun isChallenge(status: Int, headers: Map<String, String>, body: String): Boolean {
        val cfMitigated = headers.entries.any { (k, v) ->
            k.equals("cf-mitigated", ignoreCase = true) && v.contains("challenge", ignoreCase = true)
        }
        if (cfMitigated) return true

        val isCloudflareServer = headers.entries.any { (k, v) ->
            k.equals("server", ignoreCase = true) && v.contains("cloudflare", ignoreCase = true)
        }
        if ((status == 403 || status == 503) && isCloudflareServer) {
            return true
        }

        if (status == 403 || status == 503 || status == 429) {
            val lower = body.lowercase()
            if (
                lower.contains("<title>just a moment...</title>") ||
                lower.contains("challenges.cloudflare.com") ||
                lower.contains("cf-chl-widget") ||
                lower.contains("attention required! | cloudflare") ||
                lower.contains("_cf_chl_opt") ||
                (lower.contains("cloudflare") && lower.contains("ray id"))
            ) {
                return true
            }
        }
        return false
    }

    fun mergeCookieHeader(existingCookie: String?, newCookie: String): String {
        val map = LinkedHashMap<String, String>()
        fun absorb(raw: String?) {
            if (raw.isNullOrBlank()) return
            raw.split(";").forEach { part ->
                val trimmed = part.trim()
                val eq = trimmed.indexOf('=')
                if (eq > 0) {
                    val name = trimmed.substring(0, eq).trim()
                    val value = trimmed.substring(eq + 1).trim()
                    if (name.isNotEmpty()) {
                        map[name] = value
                    }
                }
            }
        }
        absorb(existingCookie)
        absorb(newCookie)
        return map.entries.joinToString("; ") { "${it.key}=${it.value}" }
    }

    fun applyCachedClearance(url: String, headers: Map<String, String>): Map<String, String> {
        val host = extractHost(url)
        if (host.isBlank()) return headers
        val cached = clearanceCache[host] ?: return headers
        if (System.currentTimeMillis() > cached.expiresAtMs) {
            clearanceCache.remove(host)
            return headers
        }

        val merged = LinkedHashMap<String, String>(headers)
        val existingCookieKey = merged.keys.firstOrNull { it.equals("Cookie", ignoreCase = true) }
        val existingCookie = existingCookieKey?.let { merged[it] }
        if (existingCookieKey != null && existingCookieKey != "Cookie") {
            merged.remove(existingCookieKey)
        }
        if (cached.cookies.isNotBlank()) {
            merged["Cookie"] = mergeCookieHeader(existingCookie, cached.cookies)
        }
        if (cached.userAgent.isNotBlank()) {
            val existingUaKey = merged.keys.firstOrNull { it.equals("User-Agent", ignoreCase = true) }
            if (existingUaKey != null && existingUaKey != "User-Agent") {
                merged.remove(existingUaKey)
            }
            merged["User-Agent"] = cached.userAgent
        }
        return merged
    }

    suspend fun solveChallenge(url: String, headers: Map<String, String>): CloudflareSolveResult? {
        val host = extractHost(url)
        if (host.isBlank()) return null

        return solveMutex.withLock {
            val now = System.currentTimeMillis()
            // Re-check cache in case another concurrent request just solved it
            val cached = clearanceCache[host]
            if (cached != null && now <= cached.expiresAtMs && cached.cookies.contains("cf_clearance")) {
                return@withLock CloudflareSolveResult(
                    url = url,
                    cookies = cached.cookies,
                    userAgent = cached.userAgent,
                    html = ""
                )
            }

            // Respect short cooldown if user just cancelled for this host
            val cooldownUntil = cancelCooldownByHost[host] ?: 0L
            if (now < cooldownUntil) {
                return@withLock null
            }

            val deferred = CompletableDeferred<CloudflareSolveResult?>()
            pendingDeferred = deferred
            _activeRequest.value = CloudflareChallengeRequest(
                url = url,
                host = host,
                headers = headers
            )

            val result = try {
                withTimeoutOrNull(SOLVE_TIMEOUT_MS) {
                    deferred.await()
                }
            } finally {
                if (pendingDeferred === deferred) {
                    pendingDeferred = null
                }
                _activeRequest.value = null
            }

            if (result != null && result.cookies.isNotBlank()) {
                clearanceCache[host] = CachedClearance(
                    cookies = result.cookies,
                    userAgent = result.userAgent,
                    expiresAtMs = System.currentTimeMillis() + CLEARANCE_TTL_MS
                )
                cancelCooldownByHost.remove(host)
            } else {
                cancelCooldownByHost[host] = System.currentTimeMillis() + CANCEL_COOLDOWN_MS
            }
            result
        }
    }

    fun completeChallenge(result: CloudflareSolveResult?) {
        val d = pendingDeferred
        pendingDeferred = null
        _activeRequest.value = null
        d?.complete(result)
    }
}
