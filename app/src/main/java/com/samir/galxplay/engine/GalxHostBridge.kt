package com.samir.galxplay.engine

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.samir.galxplay.domain.model.UrlNormalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.InetAddress
import java.net.URI
import java.util.Base64
import java.util.concurrent.TimeUnit

data class HttpResponseData(
    val status: Int,
    val finalUrl: String,
    val body: String
)

interface GalxHttpFetcher {
    suspend fun get(url: String, headers: Map<String, String> = emptyMap()): HttpResponseData
}

object HostUrlGuard {
    private val allowedSchemes = setOf("http", "https")
    private val blockedHostNames = setOf(
        "localhost",
        "localhost.localdomain",
        "ip6-localhost",
        "ip6-loopback"
    )

    fun validateSyntaxAndHost(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) {
            throw SecurityException("Empty URL is not allowed")
        }
        val uri = try {
            URI(trimmed)
        } catch (_: Exception) {
            throw SecurityException("Invalid URL syntax: $trimmed")
        }
        val scheme = uri.scheme?.lowercase()
        if (scheme !in allowedSchemes) {
            throw SecurityException("Blocked URL scheme: ${scheme ?: "none"}")
        }
        val host = uri.host?.lowercase()?.trimEnd('.')
            ?: throw SecurityException("URL must include a valid host")

        if (host in blockedHostNames || host.endsWith(".local") || host.endsWith(".internal")) {
            throw SecurityException("Blocked private host: $host")
        }
        if (isLiteralPrivateIp(host)) {
            throw SecurityException("Blocked private IP address: $host")
        }
        return uri.toString()
    }

    fun validateResolvedHost(host: String) {
        val addresses = InetAddress.getAllByName(host)
        for (addr in addresses) {
            if (addr.isAnyLocalAddress ||
                addr.isLoopbackAddress ||
                addr.isLinkLocalAddress ||
                addr.isSiteLocalAddress ||
                addr.isMulticastAddress
            ) {
                throw SecurityException("Blocked private network target: $host")
            }
            val ip = addr.hostAddress ?: continue
            if (isLiteralPrivateIp(ip)) {
                throw SecurityException("Blocked restricted IP target: $host")
            }
        }
    }

    private fun isLiteralPrivateIp(rawHost: String): Boolean {
        val host = rawHost.removePrefix("[").removeSuffix("]").lowercase()
        if (host == "::1" || host == "::" || host.startsWith("fe80:") ||
            host.startsWith("fc") || host.startsWith("fd")
        ) {
            return true
        }
        val parts = host.split(".")
        if (parts.size == 4 && parts.all { it.toIntOrNull() in 0..255 }) {
            val a = parts[0].toInt()
            val b = parts[1].toInt()
            if (a == 0 || a == 10 || a == 127) return true
            if (a == 169 && b == 254) return true
            if (a == 172 && b in 16..31) return true
            if (a == 192 && b == 168) return true
            if (a == 100 && b in 64..127) return true
        }
        return false
    }
}

class OkHttpGalxFetcher(
    private val maxBodyBytes: Int = 5 * 1024 * 1024
) : GalxHttpFetcher {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .writeTimeout(12, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    override suspend fun get(url: String, headers: Map<String, String>): HttpResponseData =
        withContext(Dispatchers.IO) {
            val safeUrl = HostUrlGuard.validateSyntaxAndHost(url)
            val host = URI(safeUrl).host
            HostUrlGuard.validateResolvedHost(host)

            val builder = Request.Builder()
                .url(safeUrl)
                .header("User-Agent", DEFAULT_USER_AGENT)
                .header("Accept", "text/html,application/xhtml+xml,application/json;q=0.9,*/*;q=0.8")

            headers.forEach { (key, value) ->
                val cleanKey = key.trim()
                if (cleanKey.isNotEmpty() && !cleanKey.equals("Host", ignoreCase = true)) {
                    builder.header(cleanKey, value)
                }
            }

            client.newCall(builder.build()).execute().use { response ->
                val finalUrl = response.request.url.toString()
                HostUrlGuard.validateSyntaxAndHost(finalUrl)

                val bodyStream = response.body?.byteStream()
                val text = if (bodyStream != null) {
                    readLimitedUtf8(bodyStream, maxBodyBytes)
                } else {
                    ""
                }

                HttpResponseData(
                    status = response.code,
                    finalUrl = finalUrl,
                    body = text
                )
            }
        }

    private fun readLimitedUtf8(stream: java.io.InputStream, limitBytes: Int): String {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        var total = 0
        while (true) {
            val read = stream.read(buf)
            if (read <= 0) break
            total += read
            if (total > limitBytes) {
                throw IOException("HTTP response exceeded ${limitBytes / (1024 * 1024)} MB limit")
            }
            out.write(buf, 0, read)
        }
        return out.toString(Charsets.UTF_8.name())
    }

    companion object {
        const val DEFAULT_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
    }
}

class GalxHostBridge(
    private val fetcher: GalxHttpFetcher = OkHttpGalxFetcher(),
    private val gson: Gson = Gson()
) {
    private val logs = mutableListOf<String>()

    fun drainLogs(): List<String> = synchronized(logs) {
        val copy = logs.toList()
        logs.clear()
        copy
    }

    fun log(message: String) {
        synchronized(logs) {
            if (logs.size < 30) {
                logs.add(message.take(300))
            }
        }
    }

    suspend fun httpGetJson(rawUrl: String, headersJson: String?): String {
        return try {
            val safeUrl = HostUrlGuard.validateSyntaxAndHost(rawUrl)
            val headers = parseHeadersMap(headersJson)
            val res = fetcher.get(safeUrl, headers)
            val obj = JsonObject().apply {
                addProperty("status", res.status)
                addProperty("ok", res.status in 200..299)
                addProperty("url", res.finalUrl)
                addProperty("body", res.body)
            }
            gson.toJson(obj)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            log("[HTTP ERR] $rawUrl -> ${e.message ?: e.javaClass.simpleName}")
            val obj = JsonObject().apply {
                addProperty("status", 0)
                addProperty("ok", false)
                addProperty("url", rawUrl)
                addProperty("body", "")
                addProperty("error", e.message ?: "Network request failed")
            }
            gson.toJson(obj)
        }
    }

    fun htmlSelectJson(html: String, cssSelector: String, baseUrl: String = ""): String {
        if (html.isBlank() || cssSelector.isBlank()) return "[]"
        val doc = if (baseUrl.isNotBlank()) Jsoup.parse(html, baseUrl) else Jsoup.parse(html)
        val elements = doc.select(cssSelector)
        val result = JsonArray()
        val limit = minOf(elements.size, 200)
        for (i in 0 until limit) {
            val el = elements[i]
            val attrsObj = JsonObject()
            for (attr in el.attributes()) {
                attrsObj.addProperty(attr.key, attr.value)
            }
            val itemObj = JsonObject().apply {
                addProperty("tag", el.tagName())
                addProperty("text", el.text().trim())
                addProperty("html", el.html())
                add("attrs", attrsObj)
            }
            result.add(itemObj)
        }
        return gson.toJson(result)
    }

    fun base64Decode(input: String): String {
        if (input.isBlank()) return ""
        val cleaned = input.trim().replace("\n", "").replace("\r", "")
        val padded = when (cleaned.length % 4) {
            2 -> "$cleaned=="
            3 -> "$cleaned="
            else -> cleaned
        }
        val bytes = try {
            Base64.getDecoder().decode(padded)
        } catch (_: IllegalArgumentException) {
            Base64.getUrlDecoder().decode(padded)
        }
        return String(bytes, Charsets.UTF_8)
    }

    fun base64Encode(input: String): String {
        return Base64.getEncoder().encodeToString(input.toByteArray(Charsets.UTF_8))
    }

    fun resolveUrl(baseUrl: String, rawUrl: String): String {
        return UrlNormalizer.resolve(baseUrl, rawUrl) ?: ""
    }

    private fun parseHeadersMap(headersJson: String?): Map<String, String> {
        if (headersJson.isNullOrBlank()) return emptyMap()
        return try {
            val el = JsonParser.parseString(headersJson)
            if (!el.isJsonObject) return emptyMap()
            val map = linkedMapOf<String, String>()
            for ((k, v) in el.asJsonObject.entrySet()) {
                if (!v.isJsonNull && v.isJsonPrimitive) {
                    map[k] = v.asString
                }
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }
}
