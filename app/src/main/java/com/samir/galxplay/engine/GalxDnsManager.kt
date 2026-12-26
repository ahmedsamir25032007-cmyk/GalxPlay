package com.samir.galxplay.engine

import android.content.SharedPreferences
import okhttp3.Dns
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.dnsoverhttps.DnsOverHttps
import java.net.InetAddress
import java.net.UnknownHostException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

enum class DohMode(
    val id: String,
    val label: String,
    val badge: String,
    val subtitle: String
) {
    CLOUDFLARE(
        id = "cloudflare",
        label = "Cloudflare (1.1.1.1)",
        badge = "1.1.1.1",
        subtitle = "Fast encrypted DNS · bypasses ISP blocks"
    ),
    GOOGLE(
        id = "google",
        label = "Google (8.8.8.8)",
        badge = "8.8.8.8",
        subtitle = "Reliable Google DNS over HTTPS"
    ),
    ADGUARD(
        id = "adguard",
        label = "AdGuard DNS",
        badge = "ADGUARD",
        subtitle = "Encrypted DNS with ad & tracker filtering"
    ),
    SYSTEM(
        id = "system",
        label = "System DNS (Off)",
        badge = "SYSTEM",
        subtitle = "Use device or ISP default DNS"
    );

    fun next(): DohMode {
        val all = entries
        return all[(ordinal + 1) % all.size]
    }

    companion object {
        fun fromId(raw: String?): DohMode {
            val clean = raw?.trim()?.lowercase().orEmpty()
            return entries.firstOrNull { it.id == clean } ?: CLOUDFLARE
        }
    }
}

object GalxDnsManager {
    const val PREF_KEY_DOH_MODE = "network_doh_mode"
    private const val CACHE_TTL_MS = 5L * 60L * 1000L
    private const val MAX_CACHE_ENTRIES = 256

    private data class CachedDnsEntry(
        val addresses: List<InetAddress>,
        val expiresAtMs: Long
    )

    // Defaults to SYSTEM until Application.onCreate() calls init(prefs) so JVM unit tests never hit external DoH
    @Volatile
    private var currentMode: DohMode = DohMode.SYSTEM

    @Volatile
    private var activeResolver: Dns = Dns.SYSTEM

    private val cache = ConcurrentHashMap<String, CachedDnsEntry>()

    private val bootstrapClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(6, TimeUnit.SECONDS)
            .writeTimeout(5, TimeUnit.SECONDS)
            .callTimeout(8, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    private val resolverByMode = ConcurrentHashMap<DohMode, Dns>()

    val dns: Dns = object : Dns {
        override fun lookup(hostname: String): List<InetAddress> = this@GalxDnsManager.lookup(hostname)
    }

    fun getMode(): DohMode = currentMode

    fun init(prefs: SharedPreferences): DohMode {
        val saved = DohMode.fromId(prefs.getString(PREF_KEY_DOH_MODE, DohMode.CLOUDFLARE.id))
        applyMode(saved)
        return saved
    }

    fun setMode(prefs: SharedPreferences, mode: DohMode) {
        prefs.edit().putString(PREF_KEY_DOH_MODE, mode.id).apply()
        applyMode(mode)
    }

    fun applyMode(mode: DohMode) {
        currentMode = mode
        activeResolver = if (mode == DohMode.SYSTEM) Dns.SYSTEM else getOrCreateDohResolver(mode)
        cache.clear()
    }

    fun clearCache() {
        cache.clear()
    }

    @Throws(UnknownHostException::class)
    fun lookup(hostname: String): List<InetAddress> {
        val host = hostname.trim().lowercase().trimEnd('.')
        if (host.isEmpty()) throw UnknownHostException("Empty hostname")

        // Never send localhost or literal IP addresses through external DoH
        if (host == "localhost" || host == "localhost.localdomain" || isLiteralIp(host)) {
            return Dns.SYSTEM.lookup(hostname)
        }

        val mode = currentMode
        if (mode == DohMode.SYSTEM) {
            return Dns.SYSTEM.lookup(hostname)
        }

        val now = System.currentTimeMillis()
        cache[host]?.let { cached ->
            if (cached.expiresAtMs > now && cached.addresses.isNotEmpty()) {
                return cached.addresses
            }
        }

        val resolved = try {
            activeResolver.lookup(host).takeIf { it.isNotEmpty() }
        } catch (_: Exception) {
            null
        } ?: Dns.SYSTEM.lookup(hostname)

        if (resolved.isNotEmpty()) {
            if (cache.size >= MAX_CACHE_ENTRIES) {
                cache.clear()
            }
            cache[host] = CachedDnsEntry(
                addresses = resolved,
                expiresAtMs = now + CACHE_TTL_MS
            )
        }
        return resolved
    }

    private fun getOrCreateDohResolver(mode: DohMode): Dns {
        return resolverByMode.computeIfAbsent(mode) { target ->
            try {
                when (target) {
                    DohMode.CLOUDFLARE -> DnsOverHttps.Builder()
                        .client(bootstrapClient)
                        .url("https://cloudflare-dns.com/dns-query".toHttpUrl())
                        .bootstrapDnsHosts(
                            InetAddress.getByName("1.1.1.1"),
                            InetAddress.getByName("1.0.0.1")
                        )
                        .build()

                    DohMode.GOOGLE -> DnsOverHttps.Builder()
                        .client(bootstrapClient)
                        .url("https://dns.google/dns-query".toHttpUrl())
                        .bootstrapDnsHosts(
                            InetAddress.getByName("8.8.8.8"),
                            InetAddress.getByName("8.8.4.4")
                        )
                        .build()

                    DohMode.ADGUARD -> DnsOverHttps.Builder()
                        .client(bootstrapClient)
                        .url("https://dns.adguard-dns.com/dns-query".toHttpUrl())
                        .bootstrapDnsHosts(
                            InetAddress.getByName("94.140.14.14"),
                            InetAddress.getByName("94.140.15.15")
                        )
                        .build()

                    DohMode.SYSTEM -> Dns.SYSTEM
                }
            } catch (_: Exception) {
                Dns.SYSTEM
            }
        }
    }

    private fun isLiteralIp(host: String): Boolean {
        val clean = host.removePrefix("[").removeSuffix("]")
        if (clean.contains(':')) return true
        val parts = clean.split('.')
        return parts.size == 4 && parts.all { it.toIntOrNull() in 0..255 }
    }
}
