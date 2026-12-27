package com.samir.galxplay.engine

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.samir.galxplay.domain.model.UrlNormalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Response
import kotlin.coroutines.coroutineContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.jsoup.Jsoup
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.InetAddress
import java.net.URI
import java.security.MessageDigest
import java.util.Base64
import java.util.concurrent.TimeUnit

data class HttpResponseData(
    val status: Int,
    val finalUrl: String,
    val body: String,
    val headers: Map<String, String> = emptyMap()
)

data class StreamProbeResult(
    val status: Int,
    val contentType: String,
    val sampleText: String,
    val isAlive: Boolean
)

interface GalxHttpFetcher {
    suspend fun get(url: String, headers: Map<String, String> = emptyMap()): HttpResponseData

    suspend fun post(
        url: String,
        body: String = "",
        headers: Map<String, String> = emptyMap()
    ): HttpResponseData = throw UnsupportedOperationException("HTTP POST is not supported by this fetcher")

    suspend fun probeStream(
        url: String,
        headers: Map<String, String> = emptyMap(),
        isHls: Boolean = false
    ): StreamProbeResult = StreamProbeResult(
        status = 200,
        contentType = "",
        sampleText = "",
        isAlive = true
    )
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
        val addresses = GalxDnsManager.lookup(host)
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
        .dns(GalxDnsManager.dns)
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(14, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .callTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private suspend fun Call.awaitResponse(): Response = suspendCancellableCoroutine { cont ->
        cont.invokeOnCancellation { cancel() }
        enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (cont.isActive) cont.resumeWith(Result.failure(e))
            }

            override fun onResponse(call: Call, response: Response) {
                if (cont.isActive) {
                    cont.resumeWith(Result.success(response))
                } else {
                    response.close()
                }
            }
        })
    }

    private suspend inline fun <T> Call.executeCancellable(block: (Response) -> T): T {
        val cancelHandle = coroutineContext[Job]?.invokeOnCompletion { cause ->
            if (cause != null) cancel()
        }
        return try {
            awaitResponse().use(block)
        } finally {
            cancelHandle?.dispose()
        }
    }

    private val http1Client: OkHttpClient by lazy {
        client.newBuilder()
            .protocols(listOf(okhttp3.Protocol.HTTP_1_1))
            .build()
    }

    private suspend fun executeHttpRequest(request: Request): HttpResponseData {
        suspend fun runWith(targetClient: OkHttpClient): HttpResponseData {
            return targetClient.newCall(request).executeCancellable { response ->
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
                    body = text,
                    headers = extractResponseHeaders(response)
                )
            }
        }

        val first = try {
            runWith(client)
        } catch (e: IOException) {
            val msg = e.message.orEmpty()
            if (
                msg.contains("103") ||
                msg.contains("PROTOCOL_ERROR", ignoreCase = true) ||
                msg.contains("stream was reset", ignoreCase = true)
            ) {
                return runWith(http1Client)
            }
            throw e
        }

        return if (first.status in 100..199) {
            runWith(http1Client)
        } else {
            first
        }
    }

    private val probeClient: OkHttpClient by lazy {
        client.newBuilder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .callTimeout(10, TimeUnit.SECONDS)
            .build()
    }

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

            executeHttpRequest(builder.build())
        }

    override suspend fun post(
        url: String,
        body: String,
        headers: Map<String, String>
    ): HttpResponseData = withContext(Dispatchers.IO) {
        val safeUrl = HostUrlGuard.validateSyntaxAndHost(url)
        val host = URI(safeUrl).host
        HostUrlGuard.validateResolvedHost(host)

        val contentTypeHeader = headers.entries
            .firstOrNull { it.key.trim().equals("Content-Type", ignoreCase = true) }
            ?.value
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: "application/x-www-form-urlencoded; charset=UTF-8"

        val requestBody = body.toRequestBody(contentTypeHeader.toMediaTypeOrNull())
        val builder = Request.Builder()
            .url(safeUrl)
            .post(requestBody)
            .header("User-Agent", DEFAULT_USER_AGENT)
            .header("Accept", "text/html,application/xhtml+xml,application/json;q=0.9,*/*;q=0.8")

        headers.forEach { (key, value) ->
            val cleanKey = key.trim()
            if (cleanKey.isNotEmpty() && !cleanKey.equals("Host", ignoreCase = true)) {
                builder.header(cleanKey, value)
            }
        }

        client.newCall(builder.build()).executeCancellable { response ->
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
                body = text,
                headers = extractResponseHeaders(response)
            )
        }
    }

    override suspend fun probeStream(
        url: String,
        headers: Map<String, String>,
        isHls: Boolean
    ): StreamProbeResult = withContext(Dispatchers.IO) {
        try {
            val safeUrl = HostUrlGuard.validateSyntaxAndHost(url)
            val host = URI(safeUrl).host
            HostUrlGuard.validateResolvedHost(host)

            val builder = Request.Builder()
                .url(safeUrl)
                .header("User-Agent", DEFAULT_USER_AGENT)
                .header("Accept", "*/*")

            var hasRange = false
            headers.forEach { (key, value) ->
                val cleanKey = key.trim()
                if (cleanKey.isNotEmpty() && !cleanKey.equals("Host", ignoreCase = true)) {
                    if (cleanKey.equals("Range", ignoreCase = true)) hasRange = true
                    builder.header(cleanKey, value)
                }
            }
            if (!isHls && !hasRange) {
                builder.header("Range", "bytes=0-511")
            }

            probeClient.newCall(builder.build()).executeCancellable { response ->
                val code = response.code
                val contentType = response.header("Content-Type").orEmpty().lowercase()
                if (code !in 200..299) {
                    return@withContext StreamProbeResult(
                        status = code,
                        contentType = contentType,
                        sampleText = "",
                        isAlive = false
                    )
                }

                val sampleBytes = ByteArray(1024)
                val readCount = response.body?.byteStream()?.use { stream ->
                    var total = 0
                    while (total < sampleBytes.size) {
                        val n = stream.read(sampleBytes, total, sampleBytes.size - total)
                        if (n <= 0) break
                        total += n
                    }
                    total
                } ?: 0

                val sample = if (readCount > 0) {
                    String(sampleBytes, 0, readCount, Charsets.UTF_8)
                } else {
                    ""
                }
                val trimmedLower = sample.trimStart().lowercase()

                val alive = if (isHls) {
                    sample.contains("#EXTM3U")
                } else {
                    val isZipHeader = readCount >= 4 &&
                        sampleBytes[0] == 0x50.toByte() &&
                        sampleBytes[1] == 0x4B.toByte() &&
                        sampleBytes[2] == 0x03.toByte() &&
                        sampleBytes[3] == 0x04.toByte()
                    val isErrorMime = contentType.contains("text/html") ||
                        contentType.contains("application/json") ||
                        contentType.contains("text/plain") ||
                        contentType.contains("application/zip") ||
                        contentType.contains("application/x-rar")
                    val isErrorBody = trimmedLower.startsWith("<!doctype") ||
                        trimmedLower.startsWith("<html") ||
                        trimmedLower.startsWith("{\"error") ||
                        trimmedLower.contains("file not found") ||
                        trimmedLower.contains("file is deleted")
                    !isZipHeader && !isErrorMime && !isErrorBody
                }

                StreamProbeResult(
                    status = code,
                    contentType = contentType,
                    sampleText = sample.take(120),
                    isAlive = alive
                )
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            // Do not falsely discard a stream on transient network timeouts
            StreamProbeResult(
                status = 0,
                contentType = "",
                sampleText = "",
                isAlive = true
            )
        }
    }

    private fun extractResponseHeaders(response: okhttp3.Response): Map<String, String> {
        val map = LinkedHashMap<String, String>()
        val rawHeaders = response.headers
        for (i in 0 until rawHeaders.size) {
            val name = rawHeaders.name(i).lowercase()
            val value = rawHeaders.value(i)
            val existing = map[name]
            map[name] = if (existing == null) value else "$existing; $value"
        }
        return map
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
    private val gson: Gson = Gson(),
    private val kvStore: ProviderKvStore? = null
) {
    @Volatile
    private var activeProviderId: String = ""

    fun setActiveProviderId(providerId: String) {
        val clean = providerId.trim()
        if (clean.isNotEmpty()) {
            activeProviderId = clean
        }
    }

    fun kvGetRaw(key: String): String {
        val store = kvStore ?: return ""
        val pid = activeProviderId.ifBlank { return "" }
        val value = store.get(pid, key) ?: return ""
        return "1:$value"
    }

    fun kvSetRaw(key: String, serializedValue: String): String {
        val store = kvStore ?: return "0"
        val pid = activeProviderId.ifBlank { return "0" }
        return if (store.set(pid, key, serializedValue)) "1" else "0"
    }

    fun kvDelete(key: String): String {
        val store = kvStore ?: return "0"
        val pid = activeProviderId.ifBlank { return "0" }
        return if (store.delete(pid, key)) "1" else "0"
    }

    fun kvKeysJson(): String {
        val store = kvStore ?: return "[]"
        val pid = activeProviderId.ifBlank { return "[]" }
        return gson.toJson(store.keys(pid))
    }

    fun kvClear(): String {
        val store = kvStore ?: return "0"
        val pid = activeProviderId.ifBlank { return "0" }
        return if (store.clear(pid)) "1" else "0"
    }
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
            val baseHeaders = parseHeadersMap(headersJson)
            val effectiveHeaders = CloudflareWafManager.applyCachedClearance(safeUrl, baseHeaders)
            var res = fetcher.get(safeUrl, effectiveHeaders)
            if (CloudflareWafManager.isChallenge(res.status, res.headers, res.body)) {
                log("[WAF] Cloudflare challenge detected for $safeUrl")
                val solved = CloudflareWafManager.solveChallenge(safeUrl, effectiveHeaders)
                if (solved != null) {
                    if (solved.html.isNotBlank() && !CloudflareWafManager.isChallenge(200, emptyMap(), solved.html)) {
                        res = res.copy(status = 200, finalUrl = solved.url.ifBlank { safeUrl }, body = solved.html)
                    } else {
                        val retryHeaders = CloudflareWafManager.applyCachedClearance(safeUrl, baseHeaders)
                        res = fetcher.get(safeUrl, retryHeaders)
                    }
                }
            }
            val headersObj = JsonObject().apply {
                res.headers.forEach { (k, v) -> addProperty(k.lowercase(), v) }
            }
            val obj = JsonObject().apply {
                addProperty("status", res.status)
                addProperty("ok", res.status in 200..299)
                addProperty("url", res.finalUrl)
                addProperty("body", res.body)
                add("headers", headersObj)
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
                add("headers", JsonObject())
                addProperty("error", e.message ?: "Network request failed")
            }
            gson.toJson(obj)
        }
    }

    suspend fun httpPostJson(rawUrl: String, body: String?, headersJson: String?): String {
        return try {
            val safeUrl = HostUrlGuard.validateSyntaxAndHost(rawUrl)
            val headers = parseHeadersMap(headersJson)
            val res = fetcher.post(safeUrl, body.orEmpty(), headers)
            val headersObj = JsonObject().apply {
                res.headers.forEach { (k, v) -> addProperty(k.lowercase(), v) }
            }
            val obj = JsonObject().apply {
                addProperty("status", res.status)
                addProperty("ok", res.status in 200..299)
                addProperty("url", res.finalUrl)
                addProperty("body", res.body)
                add("headers", headersObj)
            }
            gson.toJson(obj)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            log("[HTTP POST ERR] $rawUrl -> ${e.message ?: e.javaClass.simpleName}")
            val obj = JsonObject().apply {
                addProperty("status", 0)
                addProperty("ok", false)
                addProperty("url", rawUrl)
                addProperty("body", "")
                add("headers", JsonObject())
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

    /**
     * Native fast SHA-256 PoW solver + XOR keystream unsealer for HDPlay4u `window.__PA_PLAY__.k`.
     * Runs in ~20-60 ms on Android instead of seconds inside QuickJS.
     */
    fun unsealHdPlayJson(kJson: String, sealKey: String = ""): String {
        if (kJson.isBlank()) return ""
        return try {
            val obj = JsonParser.parseString(kJson).asJsonObject
            val s = obj.get("s")?.asString?.trim().orEmpty()
            val cHex = obj.get("c")?.asString?.trim().orEmpty()
            val b64 = obj.get("b")?.asString?.trim().orEmpty()
            val maxN = (obj.get("m")?.asInt ?: 200_000).coerceIn(1, 500_000)
            if (s.isEmpty() || cHex.length != 64 || b64.isEmpty()) return ""

            val targetBytes = hexToBytes(cHex) ?: return ""
            val md = MessageDigest.getInstance("SHA-256")
            val sBytes = s.toByteArray(Charsets.UTF_8)
            val digitBuf = ByteArray(12)

            var powN = -1
            for (n in 0..maxN) {
                md.reset()
                md.update(sBytes)
                val len = writeAsciiInt(n, digitBuf)
                md.update(digitBuf, digitBuf.size - len, len)
                if (md.digest().contentEquals(targetBytes)) {
                    powN = n
                    break
                }
            }
            if (powN < 0) {
                log("[UNSEAL] PoW not solved within $maxN")
                return ""
            }

            val cleanedB64 = b64.replace("\n", "").replace("\r", "")
            val paddedB64 = when (cleanedB64.length % 4) {
                2 -> "$cleanedB64=="
                3 -> "$cleanedB64="
                else -> cleanedB64
            }
            val rawBytes = try {
                Base64.getDecoder().decode(paddedB64)
            } catch (_: IllegalArgumentException) {
                Base64.getUrlDecoder().decode(paddedB64)
            }
            if (rawBytes.isEmpty()) return ""

            val candidates = linkedSetOf<String>()
            candidates.add(HDPLAY_SEAL_SECRET_HEX)
            if (sealKey.isNotBlank()) {
                candidates.add(sha256Hex(md, sealKey))
                candidates.add(sealKey)
            }

            val out = ByteArray(rawBytes.size)
            val ctrBuf = ByteArray(4)

            for (secret in candidates) {
                md.reset()
                val masterKey = md.digest("$s:$powN:$secret".toByteArray(Charsets.UTF_8))
                var off = 0
                var ctr = 0
                while (off < rawBytes.size) {
                    ctrBuf[0] = (ctr ushr 24).toByte()
                    ctrBuf[1] = (ctr ushr 16).toByte()
                    ctrBuf[2] = (ctr ushr 8).toByte()
                    ctrBuf[3] = ctr.toByte()
                    md.reset()
                    md.update(masterKey)
                    md.update(ctrBuf)
                    val blk = md.digest()
                    val chunk = minOf(32, rawBytes.size - off)
                    for (j in 0 until chunk) {
                        out[off + j] = (rawBytes[off + j].toInt() xor blk[j].toInt()).toByte()
                    }
                    off += 32
                    ctr++
                }
                val text = String(out, Charsets.UTF_8).trim()
                if (text.startsWith("[") || text.startsWith("{")) {
                    try {
                        JsonParser.parseString(text)
                        return text
                    } catch (_: Exception) {
                        // Try next candidate secret
                    }
                }
            }
            log("[UNSEAL] Keystream mismatch after PoW=$powN")
            ""
        } catch (e: Exception) {
            log("[UNSEAL ERR] ${e.message ?: e.javaClass.simpleName}")
            ""
        }
    }

    private fun writeAsciiInt(value: Int, buf: ByteArray): Int {
        var v = value
        var idx = buf.size
        if (v == 0) {
            buf[--idx] = '0'.code.toByte()
            return 1
        }
        while (v > 0) {
            buf[--idx] = ('0'.code + (v % 10)).toByte()
            v /= 10
        }
        return buf.size - idx
    }

    private fun hexToBytes(hex: String): ByteArray? {
        if (hex.length % 2 != 0) return null
        val out = ByteArray(hex.length / 2)
        for (i in out.indices) {
            val hi = Character.digit(hex[i * 2], 16)
            val lo = Character.digit(hex[i * 2 + 1], 16)
            if (hi < 0 || lo < 0) return null
            out[i] = ((hi shl 4) or lo).toByte()
        }
        return out
    }

    private fun sha256Hex(md: MessageDigest, text: String): String {
        md.reset()
        val digest = md.digest(text.toByteArray(Charsets.UTF_8))
        val sb = StringBuilder(digest.size * 2)
        for (b in digest) {
            val v = b.toInt() and 0xFF
            sb.append(HEX_CHARS[v ushr 4])
            sb.append(HEX_CHARS[v and 0x0F])
        }
        return sb.toString()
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

    companion object {
        private const val HDPLAY_SEAL_SECRET_HEX =
            "f7329be5140bfa12d1865b74cb5b39a310bf83344e86a977dce89065d549f926"
        private const val HEX_CHARS = "0123456789abcdef"
    }
}
