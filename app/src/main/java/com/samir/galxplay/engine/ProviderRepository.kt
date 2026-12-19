package com.samir.galxplay.engine

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.samir.galxplay.domain.model.HomeSection
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.domain.model.ProviderInfo
import com.samir.galxplay.domain.model.ProviderStatus
import com.samir.galxplay.domain.model.StreamSource
import com.samir.galxplay.domain.model.UrlNormalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

data class StoredProviderMeta(
    val id: String,
    val name: String,
    val version: String,
    val defaultBaseUrl: String,
    val baseUrlOverride: String? = null,
    val sourceUrl: String? = null,
    val isBuiltIn: Boolean = false,
    val enabled: Boolean = true,
    val installedAtMs: Long = System.currentTimeMillis()
) {
    val effectiveBaseUrl: String
        get() = baseUrlOverride?.takeIf { it.isNotBlank() } ?: defaultBaseUrl

    fun toProviderInfo(): ProviderInfo = ProviderInfo(
        id = id,
        name = name,
        version = version,
        baseUrl = effectiveBaseUrl,
        status = if (enabled) ProviderStatus.READY else ProviderStatus.DISABLED,
        isBuiltIn = isBuiltIn
    )
}

data class RepoInstallResult(
    val installed: List<StoredProviderMeta>,
    val failed: List<Pair<String, String>>
)

class ProviderRepository(
    private val storageDir: File,
    private val fetcher: GalxHttpFetcher = OkHttpGalxFetcher(),
    private val runtime: QuickJsProviderRuntime = QuickJsProviderRuntime(fetcher = fetcher)
) {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()
    private val lock = Any()
    @Volatile var lastSeedError: String? = null
        private set
    private val scriptsDir = File(storageDir, "scripts")
    private val registryFile = File(storageDir, "registry.json")
    private val safeIdRegex = Regex("^[a-zA-Z0-9._-]{2,48}$")

    private data class RegistryState(
        val activeProviderId: String?,
        val providers: List<StoredProviderMeta>
    )

    fun listProviders(): List<StoredProviderMeta> = synchronized(lock) {
        readRegistryLocked().providers
    }

    fun getActiveProviderId(): String? = synchronized(lock) {
        readRegistryLocked().activeProviderId
    }

    fun getActiveProvider(): StoredProviderMeta? = synchronized(lock) {
        val state = readRegistryLocked()
        state.providers.firstOrNull { it.id == state.activeProviderId }
            ?: state.providers.firstOrNull()
    }

    fun setActiveProviderId(providerId: String): Boolean = synchronized(lock) {
        val state = readRegistryLocked()
        if (state.providers.none { it.id == providerId }) return false
        writeRegistryLocked(state.copy(activeProviderId = providerId))
        true
    }

    fun readScript(providerId: String): String? = synchronized(lock) {
        if (!isSafeId(providerId)) return null
        val file = scriptFileFor(providerId)
        if (!file.exists()) null else file.readText(Charsets.UTF_8)
    }

    suspend fun ensureBuiltInProviders(
        builtInScripts: List<String>,
        preferredDefaultId: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        var changed = false
        for (script in builtInScripts) {
            val trimmed = script.trim()
            if (trimmed.isEmpty()) continue
            try {
                val manifest = runtime.readManifest(trimmed)
                if (!isSafeId(manifest.id)) continue
                val existing = synchronized(lock) {
                    readRegistryLocked().providers.firstOrNull { it.id == manifest.id }
                }
                val existingScript = if (existing != null) readScript(manifest.id) else null
                val needsInstall = existing == null || existingScript.isNullOrBlank()
                val needsUpdate = existing != null && (
                    existing.version != manifest.version ||
                    !existing.isBuiltIn
                )
                if (needsInstall || needsUpdate) {
                    importFromScript(
                        scriptSource = trimmed,
                        sourceUrl = existing?.sourceUrl,
                        isBuiltIn = true
                    )
                    if (needsInstall && preferredDefaultId != null && manifest.id == preferredDefaultId) {
                        setActiveProviderId(manifest.id)
                    }
                    changed = true
                }
            } catch (e: Exception) {
                lastSeedError = "${e.javaClass.simpleName}: ${e.message ?: "Provider seed failed"}"
            }
        }
        changed
    }

    suspend fun importFromScript(
        scriptSource: String,
        sourceUrl: String? = null,
        isBuiltIn: Boolean = false
    ): StoredProviderMeta = withContext(Dispatchers.IO) {
        val trimmed = scriptSource.trim()
        require(trimmed.isNotEmpty()) { "Provider script cannot be empty." }
        val byteLen = trimmed.toByteArray(Charsets.UTF_8).size
        require(byteLen <= MAX_SCRIPT_BYTES) {
            "Provider script exceeds ${MAX_SCRIPT_BYTES / 1024} KB limit."
        }

        val manifest = runtime.readManifest(trimmed)
        require(isSafeId(manifest.id)) { "Unsafe provider id: ${manifest.id}" }

        synchronized(lock) {
            ensureDirsLocked()
            val current = readRegistryLocked()
            val existing = current.providers.firstOrNull { it.id == manifest.id }

            writeAtomicText(scriptFileFor(manifest.id), trimmed)

            val updatedMeta = StoredProviderMeta(
                id = manifest.id,
                name = manifest.name,
                version = manifest.version,
                defaultBaseUrl = manifest.baseUrl,
                baseUrlOverride = existing?.baseUrlOverride,
                sourceUrl = sourceUrl ?: existing?.sourceUrl,
                isBuiltIn = isBuiltIn || (existing?.isBuiltIn == true),
                enabled = existing?.enabled ?: true,
                installedAtMs = System.currentTimeMillis()
            )

            val updatedList = current.providers
                .filterNot { it.id == manifest.id } + updatedMeta
            val nextActive = current.activeProviderId
                ?.takeIf { id -> updatedList.any { it.id == id } }
                ?: updatedMeta.id

            writeRegistryLocked(
                RegistryState(
                    activeProviderId = nextActive,
                    providers = updatedList
                )
            )
            updatedMeta
        }
    }

    suspend fun installFromUrl(rawUrl: String): RepoInstallResult = withContext(Dispatchers.IO) {
        val normalizedUrl = normalizeRepoOrScriptUrl(rawUrl)
        val safeUrl = HostUrlGuard.validateSyntaxAndHost(normalizedUrl)
        val response = fetcher.get(safeUrl)
        if (response.status !in 200..299) {
            throw IOException("Failed to download ($safeUrl): HTTP ${response.status}")
        }

        val body = response.body.trim()
        require(body.isNotEmpty()) { "Downloaded file from $safeUrl is empty." }

        val manifestUrls = tryParseRepoManifestUrls(body, response.finalUrl)
        if (manifestUrls != null) {
            require(manifestUrls.isNotEmpty()) { "Repository manifest contains no provider URLs." }
            val installed = mutableListOf<StoredProviderMeta>()
            val failed = mutableListOf<Pair<String, String>>()

            manifestUrls.take(MAX_REPO_PROVIDERS).forEach { entry ->
                try {
                    val itemUrl = HostUrlGuard.validateSyntaxAndHost(normalizeRepoOrScriptUrl(entry.url))
                    val scriptRes = fetcher.get(itemUrl)
                    if (scriptRes.status !in 200..299) {
                        throw IOException("HTTP ${scriptRes.status}")
                    }
                    val meta = importFromScript(scriptRes.body, sourceUrl = itemUrl)
                    installed.add(meta)
                } catch (e: Exception) {
                    failed.add(entry.label to (e.message ?: "Install failed"))
                }
            }
            RepoInstallResult(installed = installed, failed = failed)
        } else {
            val meta = importFromScript(body, sourceUrl = safeUrl)
            RepoInstallResult(installed = listOf(meta), failed = emptyList())
        }
    }

    suspend fun updateBaseUrlOverride(
        providerId: String,
        newBaseUrl: String?
    ): StoredProviderMeta = withContext(Dispatchers.IO) {
        val cleaned = newBaseUrl?.trim()?.takeIf { it.isNotEmpty() }
        val validated = cleaned?.let { HostUrlGuard.validateSyntaxAndHost(it) }

        synchronized(lock) {
            val state = readRegistryLocked()
            val target = state.providers.firstOrNull { it.id == providerId }
                ?: throw IllegalArgumentException("Provider not found: $providerId")
            val updated = target.copy(baseUrlOverride = validated)
            val newList = state.providers.map { if (it.id == providerId) updated else it }
            writeRegistryLocked(state.copy(providers = newList))
            updated
        }
    }

    fun removeProvider(providerId: String): Boolean = synchronized(lock) {
        val state = readRegistryLocked()
        if (state.providers.none { it.id == providerId }) return false

        if (isSafeId(providerId)) {
            scriptFileFor(providerId).delete()
        }
        val remaining = state.providers.filterNot { it.id == providerId }
        val nextActive = if (state.activeProviderId == providerId) {
            remaining.firstOrNull()?.id
        } else {
            state.activeProviderId
        }
        writeRegistryLocked(RegistryState(activeProviderId = nextActive, providers = remaining))
        true
    }

    suspend fun testProvider(providerId: String): ProviderHealthReport {
        val (meta, script) = requireMetaAndScript(providerId)
        return runtime.runHealthCheck(
            scriptSource = script,
            baseUrlOverride = meta.baseUrlOverride
        )
    }

    suspend fun loadHome(providerId: String, page: Int = 1): List<HomeSection> {
        val (meta, script) = requireMetaAndScript(providerId)
        return runtime.getHome(
            scriptSource = script,
            page = page,
            baseUrlOverride = meta.baseUrlOverride
        )
    }

    suspend fun loadCategory(providerId: String, categoryId: String, page: Int = 1): List<MediaItem>? {
        val (meta, script) = requireMetaAndScript(providerId)
        return runtime.getCategory(
            scriptSource = script,
            categoryId = categoryId,
            page = page,
            baseUrlOverride = meta.baseUrlOverride
        )
    }

    suspend fun search(providerId: String, query: String, page: Int = 1): List<MediaItem> {
        val (meta, script) = requireMetaAndScript(providerId)
        return runtime.search(
            scriptSource = script,
            query = query,
            page = page,
            baseUrlOverride = meta.baseUrlOverride
        )
    }

    suspend fun loadDetails(providerId: String, mediaUrl: String): MediaDetails {
        val (meta, script) = requireMetaAndScript(providerId)
        return runtime.getDetails(
            scriptSource = script,
            mediaUrl = mediaUrl,
            baseUrlOverride = meta.baseUrlOverride
        )
    }

    suspend fun loadStreams(providerId: String, targetUrl: String): List<StreamSource> {
        val (meta, script) = requireMetaAndScript(providerId)
        val rawStreams = runtime.getStreams(
            scriptSource = script,
            targetUrl = targetUrl,
            baseUrlOverride = meta.baseUrlOverride
        )
        if (rawStreams.isEmpty()) return emptyList()

        val checked = coroutineScope {
            rawStreams.map { stream ->
                async {
                    val isHls = stream.isHls || stream.url.contains(".m3u8", ignoreCase = true)
                    val probe = fetcher.probeStream(
                        url = stream.url,
                        headers = stream.headers,
                        isHls = isHls
                    )
                    stream to probe
                }
            }.awaitAll()
        }

        val alive = checked.filter { it.second.isAlive }.map { it.first }
        if (alive.isNotEmpty()) return alive

        val deadStatus = checked.firstOrNull { it.second.status in 400..599 }?.second?.status
        val statusSuffix = if (deadStatus != null) " (HTTP $deadStatus)" else ""
        throw IOException("All stream links are unavailable or expired$statusSuffix. Try another provider.")
    }

    private fun requireMetaAndScript(providerId: String): Pair<StoredProviderMeta, String> =
        synchronized(lock) {
            val state = readRegistryLocked()
            val meta = state.providers.firstOrNull { it.id == providerId }
                ?: throw IllegalArgumentException("Provider not found: $providerId")
            val script = readScript(providerId)
                ?: throw IllegalStateException("Script file missing for provider: $providerId")
            meta to script
        }

    private data class RepoEntry(val label: String, val url: String)

    private fun tryParseRepoManifestUrls(body: String, baseUrl: String): List<RepoEntry>? {
        val firstChar = body.firstOrNull() ?: return null
        if (firstChar != '{' && firstChar != '[') return null
        return try {
            val parsed = JsonParser.parseString(body)
            val arr: JsonArray = when {
                parsed.isJsonArray -> parsed.asJsonArray
                parsed.isJsonObject -> {
                    val obj = parsed.asJsonObject
                    val candidate = obj.get("providers") ?: obj.get("plugins")
                    if (candidate != null && candidate.isJsonArray) candidate.asJsonArray else return null
                }
                else -> return null
            }

            val entries = mutableListOf<RepoEntry>()
            for (el in arr) {
                when {
                    el.isJsonPrimitive && el.asJsonPrimitive.isString -> {
                        val raw = el.asString.trim()
                        val resolved = UrlNormalizer.resolve(baseUrl, raw) ?: continue
                        entries.add(RepoEntry(label = raw, url = resolved))
                    }
                    el.isJsonObject -> {
                        val o = el.asJsonObject
                        val raw = o.str("url").ifBlank { o.str("scriptUrl") }.trim()
                        if (raw.isEmpty()) continue
                        val resolved = UrlNormalizer.resolve(baseUrl, raw) ?: continue
                        val label = o.str("name").ifBlank { o.str("id") }.ifBlank { raw }
                        entries.add(RepoEntry(label = label, url = resolved))
                    }
                }
            }
            entries
        } catch (_: Exception) {
            null
        }
    }

    private fun ensureDirsLocked() {
        if (!storageDir.exists()) storageDir.mkdirs()
        if (!scriptsDir.exists()) scriptsDir.mkdirs()
    }

    private fun isSafeId(id: String): Boolean {
        return safeIdRegex.matches(id) && !id.contains("..") && !id.contains("/") && !id.contains("\\")
    }

    private fun scriptFileFor(id: String): File = File(scriptsDir, "$id.js")

    private fun readRegistryLocked(): RegistryState {
        if (!registryFile.exists()) return RegistryState(activeProviderId = null, providers = emptyList())
        return try {
            val text = registryFile.readText(Charsets.UTF_8)
            val root = JsonParser.parseString(text).asJsonObject
            val activeId = root.strOrNull("activeProviderId")
            val arr = root.getAsJsonArray("providers") ?: JsonArray()
            val list = mutableListOf<StoredProviderMeta>()
            for (el in arr) {
                if (!el.isJsonObject) continue
                val o = el.asJsonObject
                val id = o.str("id")
                val name = o.str("name")
                val defaultBaseUrl = o.str("defaultBaseUrl")
                if (id.isBlank() || name.isBlank() || defaultBaseUrl.isBlank()) continue
                list.add(
                    StoredProviderMeta(
                        id = id,
                        name = name,
                        version = o.str("version").ifBlank { "1.0.0" },
                        defaultBaseUrl = defaultBaseUrl,
                        baseUrlOverride = o.strOrNull("baseUrlOverride"),
                        sourceUrl = o.strOrNull("sourceUrl"),
                        isBuiltIn = o.boolOr("isBuiltIn", false),
                        enabled = o.boolOr("enabled", true),
                        installedAtMs = o.longOr("installedAtMs", 0L)
                    )
                )
            }
            RegistryState(activeProviderId = activeId, providers = list)
        } catch (_: Exception) {
            RegistryState(activeProviderId = null, providers = emptyList())
        }
    }

    private fun writeRegistryLocked(state: RegistryState) {
        ensureDirsLocked()
        val arr = JsonArray()
        for (p in state.providers) {
            val o = JsonObject().apply {
                addProperty("id", p.id)
                addProperty("name", p.name)
                addProperty("version", p.version)
                addProperty("defaultBaseUrl", p.defaultBaseUrl)
                if (!p.baseUrlOverride.isNullOrBlank()) addProperty("baseUrlOverride", p.baseUrlOverride)
                if (!p.sourceUrl.isNullOrBlank()) addProperty("sourceUrl", p.sourceUrl)
                addProperty("isBuiltIn", p.isBuiltIn)
                addProperty("enabled", p.enabled)
                addProperty("installedAtMs", p.installedAtMs)
            }
            arr.add(o)
        }
        val root = JsonObject().apply {
            if (!state.activeProviderId.isNullOrBlank()) {
                addProperty("activeProviderId", state.activeProviderId)
            }
            add("providers", arr)
        }
        writeAtomicText(registryFile, gson.toJson(root))
    }

    private fun writeAtomicText(target: File, content: String) {
        val temp = File(target.parentFile, "${target.name}.tmp")
        temp.writeText(content, Charsets.UTF_8)
        if (target.exists() && !target.delete()) {
            target.writeText(content, Charsets.UTF_8)
            temp.delete()
        } else if (!temp.renameTo(target)) {
            target.writeText(content, Charsets.UTF_8)
            temp.delete()
        }
    }

    private fun JsonObject.str(key: String): String {
        val el = get(key) ?: return ""
        return if (el.isJsonNull || !el.isJsonPrimitive) "" else el.asString
    }

    private fun JsonObject.strOrNull(key: String): String? = str(key).takeIf { it.isNotBlank() }

    private fun JsonObject.boolOr(key: String, default: Boolean): Boolean {
        val el = get(key) ?: return default
        return try {
            if (el.isJsonNull || !el.isJsonPrimitive) default else el.asBoolean
        } catch (_: Exception) {
            default
        }
    }

    private fun JsonObject.longOr(key: String, default: Long): Long {
        val el = get(key) ?: return default
        return try {
            if (el.isJsonNull || !el.isJsonPrimitive) default else el.asLong
        } catch (_: Exception) {
            default
        }
    }

    companion object {
        const val MAX_SCRIPT_BYTES = 512 * 1024
        const val MAX_REPO_PROVIDERS = 25

        private val githubBlobRegex =
            Regex("^https?://github\\.com/([^/]+)/([^/]+)/blob/([^?#]+).*$")

        fun normalizeRepoOrScriptUrl(rawUrl: String): String {
            val trimmed = rawUrl.trim()
            val match = githubBlobRegex.matchEntire(trimmed)
            return if (match != null) {
                val (owner, repo, path) = match.destructured
                "https://raw.githubusercontent.com/$owner/$repo/$path"
            } else {
                trimmed
            }
        }
    }
}
