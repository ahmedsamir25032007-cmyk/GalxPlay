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
import com.samir.galxplay.domain.model.MangaPage
import com.samir.galxplay.domain.model.StreamSource
import com.samir.galxplay.domain.model.UrlNormalizer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.URI

internal val KNOWN_NSFW_PROVIDER_IDS: Set<String> = setOf(
    "missav", "hentaimama", "hentaihaven", "pornhub", "xhamster", "eporner", "manhwa18", "hentaifox"
)

internal val KNOWN_MANGA_PROVIDER_IDS: Set<String> = setOf(
    "weebcentral", "mangapill", "manhwa18", "hentaifox"
)

internal val KNOWN_LANDSCAPE_PROVIDER_IDS: Set<String> = setOf(
    "rareanimes", "raretoon", "missav", "pornhub", "xhamster", "eporner"
)

data class StoredProviderMeta(
    val id: String,
    val name: String,
    val version: String,
    val defaultBaseUrl: String,
    val baseUrlOverride: String? = null,
    val sourceUrl: String? = null,
    val isBuiltIn: Boolean = false,
    val enabled: Boolean = true,
    val installedAtMs: Long = System.currentTimeMillis(),
    val repoUrl: String? = null,
    val repoName: String? = null,
    val iconUrl: String? = null,
    val lastTestPassed: Boolean? = null,
    val lastTestSummary: String? = null,
    val lastTestElapsedMs: Long = 0L,
    val lastTestedAtMs: Long = 0L,
    val isNsfw: Boolean = false,
    val posterStyle: String = "portrait",
    val contentType: String = "video",
    val deprecatedByRepo: Boolean = false
) {
    val effectiveBaseUrl: String
        get() = baseUrlOverride?.takeIf { it.isNotBlank() } ?: defaultBaseUrl

    val effectiveNsfw: Boolean
        get() = isNsfw || id.lowercase() in KNOWN_NSFW_PROVIDER_IDS

    val effectivePosterStyle: String
        get() = if (posterStyle.equals("landscape", ignoreCase = true) || id.lowercase() in KNOWN_LANDSCAPE_PROVIDER_IDS) {
            "landscape"
        } else {
            "portrait"
        }

    val effectiveContentType: String
        get() = if (contentType.equals("manga", ignoreCase = true) || id.lowercase() in KNOWN_MANGA_PROVIDER_IDS) "manga" else "video"

    val isManga: Boolean
        get() = effectiveContentType == "manga"

    fun toProviderInfo(): ProviderInfo = ProviderInfo(
        id = id,
        name = name,
        version = version,
        baseUrl = effectiveBaseUrl,
        status = if (enabled) ProviderStatus.READY else ProviderStatus.DISABLED,
        isBuiltIn = isBuiltIn,
        isNsfw = effectiveNsfw,
        posterStyle = effectivePosterStyle,
        contentType = effectiveContentType
    )
}

data class RepoCatalogProvider(
    val id: String,
    val name: String,
    val scriptUrl: String,
    val version: String = "",
    val iconUrl: String? = null,
    val region: String = "Global",
    val isNsfw: Boolean = false,
    val posterStyle: String = "portrait",
    val contentType: String = "video",
    val disabled: Boolean = false
) {
    val effectiveNsfw: Boolean
        get() = isNsfw || id.lowercase() in KNOWN_NSFW_PROVIDER_IDS

    val effectivePosterStyle: String
        get() = if (posterStyle.equals("landscape", ignoreCase = true) || id.lowercase() in KNOWN_LANDSCAPE_PROVIDER_IDS) {
            "landscape"
        } else {
            "portrait"
        }

    val effectiveContentType: String
        get() = if (contentType.equals("manga", ignoreCase = true) || id.lowercase() in KNOWN_MANGA_PROVIDER_IDS) "manga" else "video"

    val isManga: Boolean
        get() = effectiveContentType == "manga"
}

data class SavedRepoSource(
    val url: String,
    val name: String,
    val version: String = "",
    val lastSyncedAtMs: Long = 0L,
    val providers: List<RepoCatalogProvider> = emptyList()
)

data class RepoInstallResult(
    val installed: List<StoredProviderMeta>,
    val failed: List<Pair<String, String>>,
    val repoName: String? = null
)

data class RepoSyncSummary(
    val reposChecked: Int,
    val updatedCount: Int,
    val newlyInstalledCount: Int,
    val failedRepos: List<Pair<String, String>> = emptyList()
)

class ProviderRepository(
    private val storageDir: File,
    private val fetcher: GalxHttpFetcher = OkHttpGalxFetcher(),
    private val runtime: QuickJsProviderRuntime = QuickJsProviderRuntime(fetcher = fetcher)
) {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()
    private val lock = Any()
    val kvStore: ProviderKvStore = ProviderKvStore(File(storageDir, "kv_store"))

    init {
        runtime.attachKvStore(kvStore)
    }
    @Volatile var lastSeedError: String? = null
        private set
    private val scriptsDir = File(storageDir, "scripts")
    private val registryFile = File(storageDir, "registry.json")
    private val safeIdRegex = Regex("^[a-zA-Z0-9._-]{2,48}$")

    private data class RegistryState(
        val activeProviderId: String?,
        val providers: List<StoredProviderMeta>,
        val savedRepos: List<SavedRepoSource> = emptyList(),
        val dismissedProviderIds: Set<String> = emptySet()
    )

    private data class ParsedRepoManifest(
        val name: String,
        val version: String,
        val entries: List<RepoCatalogProvider>
    )

    fun listProviders(): List<StoredProviderMeta> = synchronized(lock) {
        readRegistryLocked().providers
    }

    fun listSavedRepos(): List<SavedRepoSource> = synchronized(lock) {
        readRegistryLocked().savedRepos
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
                val state = synchronized(lock) { readRegistryLocked() }
                if (manifest.id in state.dismissedProviderIds) continue

                val existing = state.providers.firstOrNull { it.id == manifest.id }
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
        isBuiltIn: Boolean = false,
        repoUrl: String? = null,
        repoName: String? = null,
        iconUrl: String? = null,
        isNsfw: Boolean? = null,
        posterStyle: String? = null,
        contentType: String? = null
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

            val versionChanged = existing != null && existing.version != manifest.version
            val updatedMeta = StoredProviderMeta(
                id = manifest.id,
                name = manifest.name,
                version = manifest.version,
                defaultBaseUrl = manifest.baseUrl,
                baseUrlOverride = existing?.baseUrlOverride,
                sourceUrl = sourceUrl ?: existing?.sourceUrl,
                isBuiltIn = isBuiltIn || (existing?.isBuiltIn == true),
                enabled = existing?.enabled ?: true,
                installedAtMs = System.currentTimeMillis(),
                repoUrl = repoUrl ?: existing?.repoUrl,
                repoName = repoName ?: existing?.repoName,
                iconUrl = iconUrl ?: existing?.iconUrl,
                lastTestPassed = if (versionChanged) null else existing?.lastTestPassed,
                lastTestSummary = if (versionChanged) null else existing?.lastTestSummary,
                lastTestElapsedMs = if (versionChanged) 0L else (existing?.lastTestElapsedMs ?: 0L),
                lastTestedAtMs = if (versionChanged) 0L else (existing?.lastTestedAtMs ?: 0L),
                isNsfw = isNsfw ?: (manifest.isNsfw || (existing?.isNsfw == true) || manifest.id.lowercase() in KNOWN_NSFW_PROVIDER_IDS),
                posterStyle = posterStyle?.takeIf { it.isNotBlank() }
                    ?: manifest.posterStyle.takeIf { it.equals("landscape", ignoreCase = true) }
                    ?: existing?.posterStyle?.takeIf { it.equals("landscape", ignoreCase = true) }
                    ?: if (manifest.id.lowercase() in KNOWN_LANDSCAPE_PROVIDER_IDS) "landscape" else "portrait",
                contentType = contentType?.takeIf { it.isNotBlank() }
                    ?: manifest.contentType.takeIf { it.equals("manga", ignoreCase = true) }
                    ?: existing?.contentType?.takeIf { it.equals("manga", ignoreCase = true) }
                    ?: "video"
            )

            val updatedList = current.providers
                .filterNot { it.id == manifest.id } + updatedMeta
            val nextActive = current.activeProviderId
                ?.takeIf { id -> updatedList.any { it.id == id && !it.isManga } }
                ?: updatedList.firstOrNull { !it.isManga }?.id
                ?: updatedMeta.id

            writeRegistryLocked(
                current.copy(
                    activeProviderId = nextActive,
                    providers = updatedList,
                    dismissedProviderIds = current.dismissedProviderIds - manifest.id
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

        val parsedRepo = tryParseRepoManifest(body, response.finalUrl)
        if (parsedRepo != null) {
            require(parsedRepo.entries.isNotEmpty()) { "Repository manifest contains no provider URLs." }
            val installed = mutableListOf<StoredProviderMeta>()
            val failed = mutableListOf<Pair<String, String>>()
            val resolvedCatalog = mutableListOf<RepoCatalogProvider>()

            parsedRepo.entries.take(MAX_REPO_PROVIDERS).forEach { entry ->
                if (entry.effectiveNsfw) {
                    // 18+ Adult providers stay gated in the 18+ Vault (never auto-installed)
                    val normalizedItemUrl = runCatching {
                        HostUrlGuard.validateSyntaxAndHost(normalizeRepoOrScriptUrl(entry.scriptUrl))
                    }.getOrDefault(entry.scriptUrl)
                    resolvedCatalog.add(entry.copy(scriptUrl = normalizedItemUrl, isNsfw = true))
                    return@forEach
                }
                if (entry.disabled) {
                    resolvedCatalog.add(entry)
                    return@forEach
                }
                try {
                    val itemUrl = HostUrlGuard.validateSyntaxAndHost(normalizeRepoOrScriptUrl(entry.scriptUrl))
                    val scriptRes = fetcher.get(itemUrl)
                    if (scriptRes.status !in 200..299) {
                        throw IOException("HTTP ${scriptRes.status}")
                    }
                    val meta = importFromScript(
                        scriptSource = scriptRes.body,
                        sourceUrl = itemUrl,
                        repoUrl = safeUrl,
                        repoName = parsedRepo.name,
                        iconUrl = entry.iconUrl,
                        isNsfw = entry.effectiveNsfw,
                        posterStyle = entry.effectivePosterStyle,
                        contentType = entry.effectiveContentType
                    )
                    installed.add(meta)
                    resolvedCatalog.add(
                        entry.copy(
                            id = meta.id,
                            name = meta.name,
                            scriptUrl = itemUrl,
                            version = meta.version,
                            isNsfw = meta.effectiveNsfw,
                            posterStyle = meta.effectivePosterStyle,
                            contentType = meta.effectiveContentType
                        )
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    failed.add(entry.name to (e.message ?: "Install failed"))
                    resolvedCatalog.add(entry)
                }
            }

            saveOrUpdateRepoSource(
                SavedRepoSource(
                    url = safeUrl,
                    name = parsedRepo.name,
                    version = parsedRepo.version,
                    lastSyncedAtMs = System.currentTimeMillis(),
                    providers = resolvedCatalog
                )
            )

            RepoInstallResult(
                installed = installed,
                failed = failed,
                repoName = parsedRepo.name
            )
        } else {
            val meta = importFromScript(body, sourceUrl = safeUrl)
            RepoInstallResult(installed = listOf(meta), failed = emptyList())
        }
    }

    suspend fun installFromCatalog(
        repoUrl: String,
        entry: RepoCatalogProvider
    ): StoredProviderMeta = withContext(Dispatchers.IO) {
        val repoName = synchronized(lock) {
            readRegistryLocked().savedRepos.firstOrNull { it.url == repoUrl }?.name
        }
        val itemUrl = HostUrlGuard.validateSyntaxAndHost(normalizeRepoOrScriptUrl(entry.scriptUrl))
        val scriptRes = fetcher.get(itemUrl)
        if (scriptRes.status !in 200..299) {
            throw IOException("Failed to download ${entry.name}: HTTP ${scriptRes.status}")
        }
        val meta = importFromScript(
            scriptSource = scriptRes.body,
            sourceUrl = itemUrl,
            repoUrl = repoUrl,
            repoName = repoName,
            iconUrl = entry.iconUrl,
            isNsfw = entry.effectiveNsfw,
            posterStyle = entry.effectivePosterStyle,
            contentType = entry.effectiveContentType
        )

        synchronized(lock) {
            val state = readRegistryLocked()
            val updatedRepos = state.savedRepos.map { repo ->
                if (repo.url != repoUrl) {
                    repo
                } else {
                    repo.copy(
                        providers = repo.providers.map { p ->
                            if (p.scriptUrl == entry.scriptUrl || p.id == entry.id) {
                                p.copy(
                                    id = meta.id,
                                    name = meta.name,
                                    scriptUrl = itemUrl,
                                    version = meta.version,
                                    contentType = meta.effectiveContentType
                                )
                            } else {
                                p
                            }
                        }
                    )
                }
            }
            writeRegistryLocked(
                state.copy(
                    savedRepos = updatedRepos,
                    dismissedProviderIds = state.dismissedProviderIds - entry.id - meta.id
                )
            )
        }
        meta
    }

    suspend fun syncSavedRepos(): RepoSyncSummary = withContext(Dispatchers.IO) {
        val repos = listSavedRepos()
        if (repos.isEmpty()) {
            return@withContext RepoSyncSummary(
                reposChecked = 0,
                updatedCount = 0,
                newlyInstalledCount = 0
            )
        }

        var updatedCount = 0
        var newlyInstalledCount = 0
        val failedRepos = mutableListOf<Pair<String, String>>()

        for (savedRepo in repos) {
            try {
                val safeUrl = HostUrlGuard.validateSyntaxAndHost(normalizeRepoOrScriptUrl(savedRepo.url))
                val res = fetcher.get(safeUrl, mapOf("Cache-Control" to "no-cache"))
                if (res.status !in 200..299) {
                    throw IOException("HTTP ${res.status}")
                }
                val parsed = tryParseRepoManifest(res.body.trim(), res.finalUrl)
                    ?: throw IOException("Invalid repo manifest")

                val previousByUrl = savedRepo.providers.associateBy { it.scriptUrl }
                val previousById = savedRepo.providers.associateBy { it.id }
                val refreshedCatalog = mutableListOf<RepoCatalogProvider>()

                for (rawEntry in parsed.entries.take(MAX_REPO_PROVIDERS)) {
                    val itemUrl = try {
                        HostUrlGuard.validateSyntaxAndHost(normalizeRepoOrScriptUrl(rawEntry.scriptUrl))
                    } catch (_: Exception) {
                        rawEntry.scriptUrl
                    }
                    val prev = previousByUrl[itemUrl] ?: previousById[rawEntry.id]
                    val normalizedEntry = rawEntry.copy(
                        scriptUrl = itemUrl,
                        version = rawEntry.version.ifBlank { prev?.version.orEmpty() },
                        iconUrl = rawEntry.iconUrl ?: prev?.iconUrl
                    )

                    val stateNow = synchronized(lock) { readRegistryLocked() }
                    val installedExisting = stateNow.providers.firstOrNull {
                        it.id == normalizedEntry.id ||
                            (it.sourceUrl != null && it.sourceUrl == itemUrl)
                    }
                    val isDismissed = normalizedEntry.id in stateNow.dismissedProviderIds ||
                        (prev != null && prev.id in stateNow.dismissedProviderIds)

                    if (installedExisting != null && normalizedEntry.disabled) {
                        setDeprecatedByRepo(installedExisting.id, true)
                        attachRepoMetaIfMissing(
                            providerId = installedExisting.id,
                            repoUrl = safeUrl,
                            repoName = parsed.name,
                            iconUrl = normalizedEntry.iconUrl
                        )
                        refreshedCatalog.add(
                            normalizedEntry.copy(
                                id = installedExisting.id,
                                name = installedExisting.name,
                                version = installedExisting.version,
                                disabled = true
                            )
                        )
                    } else if (installedExisting != null) {
                        setDeprecatedByRepo(installedExisting.id, false)
                        try {
                            val scriptRes = fetcher.get(itemUrl)
                            if (scriptRes.status in 200..299 && scriptRes.body.isNotBlank()) {
                                val remoteTrimmed = scriptRes.body.trim()
                                val localTrimmed = readScript(installedExisting.id)?.trim().orEmpty()
                                val remoteManifest = runtime.readManifest(remoteTrimmed)
                                val changed = remoteManifest.version != installedExisting.version ||
                                    remoteTrimmed != localTrimmed
                                if (changed) {
                                    val updatedMeta = importFromScript(
                                        scriptSource = remoteTrimmed,
                                        sourceUrl = itemUrl,
                                        repoUrl = safeUrl,
                                        repoName = parsed.name,
                                        iconUrl = normalizedEntry.iconUrl,
                                        isNsfw = normalizedEntry.effectiveNsfw,
                                        posterStyle = normalizedEntry.effectivePosterStyle,
                                        contentType = normalizedEntry.effectiveContentType
                                    )
                                    updatedCount++
                                    refreshedCatalog.add(
                                        normalizedEntry.copy(
                                            id = updatedMeta.id,
                                            name = updatedMeta.name,
                                            version = updatedMeta.version
                                        )
                                    )
                                } else {
                                    attachRepoMetaIfMissing(
                                        providerId = installedExisting.id,
                                        repoUrl = safeUrl,
                                        repoName = parsed.name,
                                        iconUrl = normalizedEntry.iconUrl
                                    )
                                    refreshedCatalog.add(
                                        normalizedEntry.copy(
                                            id = installedExisting.id,
                                            name = installedExisting.name,
                                            version = installedExisting.version
                                        )
                                    )
                                }
                            } else {
                                refreshedCatalog.add(
                                    normalizedEntry.copy(
                                        id = installedExisting.id,
                                        name = installedExisting.name,
                                        version = installedExisting.version
                                    )
                                )
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            refreshedCatalog.add(
                                normalizedEntry.copy(
                                    id = installedExisting.id,
                                    name = installedExisting.name,
                                    version = installedExisting.version
                                )
                            )
                        }
                    } else if (!isDismissed && !normalizedEntry.effectiveNsfw && !normalizedEntry.disabled) {
                        // Brand-new SFW provider added to the repo -> auto-install (18+ stays gated in 18+ Vault)
                        try {
                            val scriptRes = fetcher.get(itemUrl)
                            if (scriptRes.status in 200..299 && scriptRes.body.isNotBlank()) {
                                val installedMeta = importFromScript(
                                    scriptSource = scriptRes.body,
                                    sourceUrl = itemUrl,
                                    repoUrl = safeUrl,
                                    repoName = parsed.name,
                                    iconUrl = normalizedEntry.iconUrl,
                                    isNsfw = false,
                                    posterStyle = normalizedEntry.effectivePosterStyle,
                                    contentType = normalizedEntry.effectiveContentType
                                )
                                newlyInstalledCount++
                                refreshedCatalog.add(
                                    normalizedEntry.copy(
                                        id = installedMeta.id,
                                        name = installedMeta.name,
                                        version = installedMeta.version,
                                        contentType = installedMeta.effectiveContentType
                                    )
                                )
                            } else {
                                refreshedCatalog.add(normalizedEntry)
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            refreshedCatalog.add(normalizedEntry)
                        }
                    } else {
                        // User explicitly uninstalled it -> keep available, do not force reinstall
                        refreshedCatalog.add(normalizedEntry)
                    }
                }

                saveOrUpdateRepoSource(
                    SavedRepoSource(
                        url = safeUrl,
                        name = parsed.name,
                        version = parsed.version,
                        lastSyncedAtMs = System.currentTimeMillis(),
                        providers = refreshedCatalog
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                failedRepos.add(savedRepo.name to (e.message ?: "Sync failed"))
            }
        }

        RepoSyncSummary(
            reposChecked = repos.size,
            updatedCount = updatedCount,
            newlyInstalledCount = newlyInstalledCount,
            failedRepos = failedRepos
        )
    }

    fun removeSavedRepo(repoUrl: String): Boolean = synchronized(lock) {
        val state = readRegistryLocked()
        if (state.savedRepos.none { it.url == repoUrl }) return false
        writeRegistryLocked(state.copy(savedRepos = state.savedRepos.filterNot { it.url == repoUrl }))
        true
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
        kvStore.clear(providerId)
        val remaining = state.providers.filterNot { it.id == providerId }
        val nextActive = if (state.activeProviderId == providerId) {
            remaining.firstOrNull()?.id
        } else {
            state.activeProviderId
        }
        writeRegistryLocked(
            state.copy(
                activeProviderId = nextActive,
                providers = remaining,
                dismissedProviderIds = state.dismissedProviderIds + providerId
            )
        )
        true
    }

    suspend fun testProvider(providerId: String): ProviderHealthReport {
        val (meta, script) = requireMetaAndScript(providerId)
        val report = runtime.runHealthCheck(
            scriptSource = script,
            baseUrlOverride = meta.baseUrlOverride
        )
        recordTestResult(
            providerId = providerId,
            passed = report.manifestOk && report.runtimeOk,
            summary = if (report.manifestOk && report.runtimeOk) {
                "${report.sectionCount} sections, ${report.itemCount} items"
            } else {
                report.error ?: "Health check failed"
            },
            elapsedMs = report.elapsedMs
        )
        return report
    }

    suspend fun runDeepProviderTest(
        providerId: String,
        onProgress: suspend (DeepProviderTestReport) -> Unit = {}
    ): DeepProviderTestReport {
        val (meta, script) = requireMetaAndScript(providerId)
        val totalStart = System.currentTimeMillis()

        val steps = mutableListOf(
            DeepTestStepState(DeepTestStepId.CATALOG, DeepTestStepStatus.RUNNING, "Loading home catalog..."),
            DeepTestStepState(DeepTestStepId.SEARCH, DeepTestStepStatus.PENDING),
            DeepTestStepState(DeepTestStepId.METADATA, DeepTestStepStatus.PENDING),
            DeepTestStepState(DeepTestStepId.STREAMS, DeepTestStepStatus.PENDING),
            DeepTestStepState(DeepTestStepId.PLAYBACK, DeepTestStepStatus.PENDING)
        )

        var sectionCount = 0
        var itemCount = 0
        var catalogLabel: String? = null
        var testedTitle: String? = null
        var episodeLabel: String? = null
        var streamCount = 0
        var playbackSummary: String? = null

        fun snapshot(passed: Boolean = false, error: String? = null): DeepProviderTestReport =
            DeepProviderTestReport(
                providerId = meta.id,
                providerName = meta.name,
                passed = passed,
                steps = steps.toList(),
                sectionCount = sectionCount,
                itemCount = itemCount,
                catalogLabel = catalogLabel,
                testedTitle = testedTitle,
                episodeLabel = episodeLabel,
                streamCount = streamCount,
                playbackSummary = playbackSummary,
                totalElapsedMs = System.currentTimeMillis() - totalStart,
                error = error
            )

        fun setStep(
            id: DeepTestStepId,
            status: DeepTestStepStatus,
            detail: String = "",
            elapsedMs: Long = 0L
        ) {
            val idx = steps.indexOfFirst { it.id == id }
            if (idx >= 0) {
                steps[idx] = DeepTestStepState(id = id, status = status, detail = detail, elapsedMs = elapsedMs)
            }
        }

        fun skipRemainingFrom(startId: DeepTestStepId) {
            var skipping = false
            for (i in steps.indices) {
                if (steps[i].id == startId) skipping = true
                if (skipping && steps[i].status == DeepTestStepStatus.PENDING) {
                    steps[i] = steps[i].copy(status = DeepTestStepStatus.SKIPPED, detail = "Skipped")
                }
            }
        }

        onProgress(snapshot())

        // 1. CATALOG (getHome)
        val catStart = System.currentTimeMillis()
        val sections = try {
            runtime.getHome(scriptSource = script, page = 1, baseUrlOverride = meta.baseUrlOverride)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val err = e.message ?: "Catalog failed"
            setStep(DeepTestStepId.CATALOG, DeepTestStepStatus.FAILED, err.take(80), System.currentTimeMillis() - catStart)
            skipRemainingFrom(DeepTestStepId.SEARCH)
            val finalReport = snapshot(passed = false, error = err)
            recordTestResult(meta.id, false, "Catalog failed", finalReport.totalElapsedMs)
            onProgress(finalReport)
            return finalReport
        }

        sectionCount = sections.size
        itemCount = sections.sumOf { it.items.size }
        val firstSection = sections.firstOrNull { it.items.isNotEmpty() }
        val sampleItem = firstSection?.items?.firstOrNull()
        catalogLabel = firstSection?.title?.takeIf { it.isNotBlank() }

        if (sampleItem == null) {
            val err = "Home returned 0 playable titles"
            setStep(DeepTestStepId.CATALOG, DeepTestStepStatus.FAILED, err, System.currentTimeMillis() - catStart)
            skipRemainingFrom(DeepTestStepId.SEARCH)
            val finalReport = snapshot(passed = false, error = err)
            recordTestResult(meta.id, false, err, finalReport.totalElapsedMs)
            onProgress(finalReport)
            return finalReport
        }

        testedTitle = sampleItem.title
        setStep(
            DeepTestStepId.CATALOG,
            DeepTestStepStatus.PASSED,
            "$sectionCount sections · $itemCount items",
            System.currentTimeMillis() - catStart
        )

        // 2. SEARCH
        val query = pickSearchQuery(sampleItem.title)
        setStep(DeepTestStepId.SEARCH, DeepTestStepStatus.RUNNING, "Searching \"$query\"...")
        onProgress(snapshot())

        val searchStart = System.currentTimeMillis()
        try {
            var results = runtime.search(
                scriptSource = script,
                query = query,
                page = 1,
                baseUrlOverride = meta.baseUrlOverride
            )
            var usedQuery = query
            if (results.isEmpty() && !query.equals("a", ignoreCase = true)) {
                results = runtime.search(
                    scriptSource = script,
                    query = "movie",
                    page = 1,
                    baseUrlOverride = meta.baseUrlOverride
                )
                if (results.isNotEmpty()) usedQuery = "movie"
            }
            val detailText = if (results.isNotEmpty()) {
                "${results.size} hits for \"$usedQuery\""
            } else {
                "0 hits (API ok)"
            }
            setStep(DeepTestStepId.SEARCH, DeepTestStepStatus.PASSED, detailText, System.currentTimeMillis() - searchStart)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Search issue does not block testing details & streams
            setStep(
                DeepTestStepId.SEARCH,
                DeepTestStepStatus.FAILED,
                (e.message ?: "Search failed").take(70),
                System.currentTimeMillis() - searchStart
            )
        }

        // 3. METADATA (getDetails)
        setStep(DeepTestStepId.METADATA, DeepTestStepStatus.RUNNING, "Loading ${sampleItem.title.take(28)}...")
        onProgress(snapshot())

        val metaStart = System.currentTimeMillis()
        val details = try {
            runtime.getDetails(
                scriptSource = script,
                mediaUrl = sampleItem.url,
                baseUrlOverride = meta.baseUrlOverride
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val err = e.message ?: "Details failed"
            setStep(DeepTestStepId.METADATA, DeepTestStepStatus.FAILED, err.take(80), System.currentTimeMillis() - metaStart)
            skipRemainingFrom(DeepTestStepId.STREAMS)
            val finalReport = snapshot(passed = false, error = err)
            recordTestResult(meta.id, false, "Metadata failed", finalReport.totalElapsedMs)
            onProgress(finalReport)
            return finalReport
        }

        testedTitle = details.item.title.ifBlank { sampleItem.title }
        val firstEpisode = details.episodes.firstOrNull()
        val streamTargetUrl = firstEpisode?.url?.takeIf { it.isNotBlank() }
            ?: details.item.url.ifBlank { sampleItem.url }
        episodeLabel = firstEpisode?.let { ep ->
            val tag = "S${ep.season}E${ep.number}"
            if (ep.title.isNotBlank() && !ep.title.equals(tag, ignoreCase = true)) "$tag · ${ep.title}" else tag
        }

        val metaDetail = if (details.episodes.isNotEmpty()) {
            "${testedTitle!!.take(28)} · ${details.episodes.size} eps"
        } else {
            testedTitle!!.take(40)
        }
        setStep(DeepTestStepId.METADATA, DeepTestStepStatus.PASSED, metaDetail, System.currentTimeMillis() - metaStart)

        // 4. STREAMS (getStreams)
        setStep(DeepTestStepId.STREAMS, DeepTestStepStatus.RUNNING, "Extracting stream links...")
        onProgress(snapshot())

        val streamStart = System.currentTimeMillis()
        val rawStreams = try {
            runtime.getStreams(
                scriptSource = script,
                targetUrl = streamTargetUrl,
                baseUrlOverride = meta.baseUrlOverride
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val err = e.message ?: "Stream extraction failed"
            setStep(DeepTestStepId.STREAMS, DeepTestStepStatus.FAILED, err.take(80), System.currentTimeMillis() - streamStart)
            skipRemainingFrom(DeepTestStepId.PLAYBACK)
            val finalReport = snapshot(passed = false, error = err)
            recordTestResult(meta.id, false, "Streams failed", finalReport.totalElapsedMs)
            onProgress(finalReport)
            return finalReport
        }

        streamCount = rawStreams.size
        if (rawStreams.isEmpty()) {
            val err = "No playable stream URLs returned"
            setStep(DeepTestStepId.STREAMS, DeepTestStepStatus.FAILED, err, System.currentTimeMillis() - streamStart)
            skipRemainingFrom(DeepTestStepId.PLAYBACK)
            val finalReport = snapshot(passed = false, error = err)
            recordTestResult(meta.id, false, "0 streams", finalReport.totalElapsedMs)
            onProgress(finalReport)
            return finalReport
        }

        val topQuality = rawStreams.first().quality.ifBlank { "Stream" }
        setStep(
            DeepTestStepId.STREAMS,
            DeepTestStepStatus.PASSED,
            "$streamCount found · ${topQuality.take(26)}",
            System.currentTimeMillis() - streamStart
        )

        // 5. PLAYBACK PROBE
        setStep(DeepTestStepId.PLAYBACK, DeepTestStepStatus.RUNNING, "Verifying video response...")
        onProgress(snapshot())

        val probeStart = System.currentTimeMillis()
        var aliveStream: Pair<StreamSource, StreamProbeResult>? = null
        var lastDeadProbe: StreamProbeResult? = null

        for (candidate in rawStreams.take(3)) {
            val isHls = candidate.isHls || candidate.url.contains(".m3u8", ignoreCase = true)
            val probe = fetcher.probeStream(
                url = candidate.url,
                headers = candidate.headers,
                isHls = isHls
            )
            if (probe.isAlive) {
                aliveStream = candidate to probe
                break
            } else {
                lastDeadProbe = probe
            }
        }

        val finalReport = if (aliveStream != null) {
            val (chosenStream, probe) = aliveStream
            val kind = if (chosenStream.isHls || chosenStream.url.contains(".m3u8", ignoreCase = true)) "HLS" else "Direct"
            val statusTxt = if (probe.status in 200..299) "HTTP ${probe.status} · $kind OK" else "$kind reachable"
            playbackSummary = "${chosenStream.quality.ifBlank { kind }} ($statusTxt)"
            setStep(DeepTestStepId.PLAYBACK, DeepTestStepStatus.PASSED, statusTxt, System.currentTimeMillis() - probeStart)
            val rep = snapshot(passed = true)
            recordTestResult(meta.id, true, "$streamCount streams · $kind OK", rep.totalElapsedMs)
            rep
        } else {
            val statusCode = lastDeadProbe?.status ?: 0
            val err = if (statusCode in 400..599) "Stream dead (HTTP $statusCode)" else "Stream returned non-video response"
            playbackSummary = err
            setStep(DeepTestStepId.PLAYBACK, DeepTestStepStatus.FAILED, err, System.currentTimeMillis() - probeStart)
            val rep = snapshot(passed = false, error = err)
            recordTestResult(meta.id, false, err, rep.totalElapsedMs)
            rep
        }

        onProgress(finalReport)
        return finalReport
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

    suspend fun loadPages(
        providerId: String,
        chapterUrl: String
    ): List<MangaPage> {
        val (meta, script) = requireMetaAndScript(providerId)
        return runtime.getPages(
            scriptSource = script,
            chapterUrl = chapterUrl,
            baseUrlOverride = meta.baseUrlOverride
        )
    }

    suspend fun loadStreams(
        providerId: String,
        targetUrl: String,
        isDownload: Boolean = false
    ): List<StreamSource> {
        val (meta, script) = requireMetaAndScript(providerId)
        val rawStreams = runtime.getStreams(
            scriptSource = script,
            targetUrl = targetUrl,
            baseUrlOverride = meta.baseUrlOverride,
            isDownload = isDownload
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

        val alive = checked
            .filter { it.second.isAlive }
            .sortedByDescending { if (it.second.status in 200..299) 1 else 0 }
            .map { it.first }
        if (alive.isNotEmpty()) return alive

        val deadStatus = checked.firstOrNull { it.second.status in 400..599 }?.second?.status
        val statusSuffix = if (deadStatus != null) " (HTTP $deadStatus)" else ""
        throw IOException("All stream links are unavailable or expired$statusSuffix. Try another provider.")
    }

    private fun saveOrUpdateRepoSource(source: SavedRepoSource) = synchronized(lock) {
        val state = readRegistryLocked()
        val updatedRepos = state.savedRepos.filterNot { it.url == source.url } + source
        writeRegistryLocked(state.copy(savedRepos = updatedRepos))
    }

    private fun attachRepoMetaIfMissing(
        providerId: String,
        repoUrl: String,
        repoName: String,
        iconUrl: String?
    ) = synchronized(lock) {
        val state = readRegistryLocked()
        var changed = false
        val updated = state.providers.map { p ->
            if (p.id != providerId) {
                p
            } else {
                val nextRepoUrl = p.repoUrl ?: repoUrl
                val nextRepoName = p.repoName ?: repoName
                val nextIcon = p.iconUrl ?: iconUrl
                if (nextRepoUrl != p.repoUrl || nextRepoName != p.repoName || nextIcon != p.iconUrl) {
                    changed = true
                    p.copy(repoUrl = nextRepoUrl, repoName = nextRepoName, iconUrl = nextIcon)
                } else {
                    p
                }
            }
        }
        if (changed) {
            writeRegistryLocked(state.copy(providers = updated))
        }
    }

    private fun setDeprecatedByRepo(providerId: String, deprecated: Boolean) = synchronized(lock) {
        val state = readRegistryLocked()
        var changed = false
        val updated = state.providers.map { p ->
            if (p.id == providerId && p.deprecatedByRepo != deprecated) {
                changed = true
                p.copy(deprecatedByRepo = deprecated)
            } else {
                p
            }
        }
        if (changed) {
            writeRegistryLocked(state.copy(providers = updated))
        }
    }

    suspend fun restoreBackupProviderConfig(
        repoUrls: List<String>,
        domainOverrides: Map<String, String>,
        preferredActiveId: String? = null
    ): Int {
        var restoredRepos = 0
        val existingRepoUrls = listSavedRepos().map { it.url.trim() }.toSet()
        for (rawUrl in repoUrls) {
            val clean = rawUrl.trim()
            if (clean.isBlank() || clean in existingRepoUrls) continue
            runCatching {
                installFromUrl(clean)
                restoredRepos++
            }
        }
        val installedIds = listProviders().map { it.id }.toSet()
        for ((pid, overrideUrl) in domainOverrides) {
            if (pid in installedIds && overrideUrl.isNotBlank()) {
                runCatching { updateBaseUrlOverride(pid, overrideUrl) }
            }
        }
        if (!preferredActiveId.isNullOrBlank() && preferredActiveId in installedIds) {
            setActiveProviderId(preferredActiveId)
        }
        return restoredRepos
    }

    private fun recordTestResult(
        providerId: String,
        passed: Boolean,
        summary: String,
        elapsedMs: Long
    ) = synchronized(lock) {
        val state = readRegistryLocked()
        if (state.providers.none { it.id == providerId }) return@synchronized
        val now = System.currentTimeMillis()
        val updated = state.providers.map { p ->
            if (p.id == providerId) {
                p.copy(
                    lastTestPassed = passed,
                    lastTestSummary = summary.take(120),
                    lastTestElapsedMs = elapsedMs,
                    lastTestedAtMs = now
                )
            } else {
                p
            }
        }
        writeRegistryLocked(state.copy(providers = updated))
    }

    private fun pickSearchQuery(title: String): String {
        val cleaned = title
            .replace(Regex("\\(\\d{4}\\)"), " ")
            .replace(Regex("[^a-zA-Z0-9\\s]"), " ")
            .trim()
        val stopWords = setOf("the", "and", "for", "with", "from", "part", "season")
        val tokens = cleaned.split(Regex("\\s+")).filter { it.isNotBlank() }
        val good = tokens.firstOrNull { it.length >= 3 && it.lowercase() !in stopWords }
            ?: tokens.firstOrNull { it.length >= 2 }
            ?: "movie"
        return good.take(18)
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

    private fun deriveRepoName(url: String): String {
        return try {
            val uri = URI(url)
            val segments = uri.path.orEmpty().split("/").filter { it.isNotBlank() }
            if (uri.host.orEmpty().contains("githubusercontent.com", ignoreCase = true) && segments.size >= 2) {
                segments[1]
            } else {
                uri.host?.removePrefix("www.") ?: "Custom Repo"
            }
        } catch (_: Exception) {
            "Custom Repo"
        }
    }

    private fun deriveIdFromUrl(url: String): String {
        val fileName = url.substringAfterLast('/').substringBefore('?').substringBeforeLast('.')
        val cleaned = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "").take(40)
        return if (cleaned.length >= 2) cleaned.lowercase() else "provider_${url.hashCode().toUInt()}"
    }

    private fun tryParseRepoManifest(body: String, baseUrl: String): ParsedRepoManifest? {
        val firstChar = body.firstOrNull() ?: return null
        if (firstChar != '{' && firstChar != '[') return null
        return try {
            val parsed = JsonParser.parseString(body)
            var repoName = deriveRepoName(baseUrl)
            var repoVersion = ""
            val arr: JsonArray = when {
                parsed.isJsonArray -> parsed.asJsonArray
                parsed.isJsonObject -> {
                    val obj = parsed.asJsonObject
                    val candidate = obj.get("providers") ?: obj.get("plugins")
                    if (candidate == null || !candidate.isJsonArray) return null
                    repoName = obj.str("name").ifBlank { repoName }
                    repoVersion = obj.str("version")
                    candidate.asJsonArray
                }
                else -> return null
            }

            val entries = mutableListOf<RepoCatalogProvider>()
            for (el in arr) {
                when {
                    el.isJsonPrimitive && el.asJsonPrimitive.isString -> {
                        val raw = el.asString.trim()
                        val resolved = UrlNormalizer.resolve(baseUrl, raw) ?: continue
                        val id = deriveIdFromUrl(resolved)
                        entries.add(
                            RepoCatalogProvider(
                                id = id,
                                name = id.replaceFirstChar { it.uppercase() },
                                scriptUrl = resolved
                            )
                        )
                    }
                    el.isJsonObject -> {
                        val o = el.asJsonObject
                        val raw = o.str("url").ifBlank { o.str("scriptUrl") }.trim()
                        if (raw.isEmpty()) continue
                        val resolved = UrlNormalizer.resolve(baseUrl, raw) ?: continue
                        val id = o.str("id").ifBlank { deriveIdFromUrl(resolved) }
                        val label = o.str("name").ifBlank { id }
                        val version = o.str("version")
                        val rawIcon = o.str("icon").ifBlank { o.str("iconUrl") }
                        val resolvedIcon = rawIcon.takeIf { it.isNotBlank() }?.let { UrlNormalizer.resolve(baseUrl, it) }
                        val region = o.str("region").ifBlank { "Global" }
                        val isNsfw = o.boolOr("nsfw", false) || o.boolOr("isNsfw", false) || id.lowercase() in KNOWN_NSFW_PROVIDER_IDS
                        val posterStyle = o.str("posterStyle").trim().lowercase().ifBlank {
                            if (id.lowercase() in KNOWN_LANDSCAPE_PROVIDER_IDS) "landscape" else "portrait"
                        }
                        val contentType = o.str("contentType").trim().lowercase().ifBlank { "video" }
                        val disabled = o.boolOr("disabled", false) || o.boolOr("deprecated", false)
                        entries.add(
                            RepoCatalogProvider(
                                id = id,
                                name = label,
                                scriptUrl = resolved,
                                version = version,
                                iconUrl = resolvedIcon,
                                region = region,
                                isNsfw = isNsfw,
                                posterStyle = posterStyle,
                                contentType = contentType,
                                disabled = disabled
                            )
                        )
                    }
                }
            }
            ParsedRepoManifest(name = repoName, version = repoVersion, entries = entries)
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
                        installedAtMs = o.longOr("installedAtMs", 0L),
                        repoUrl = o.strOrNull("repoUrl"),
                        repoName = o.strOrNull("repoName"),
                        iconUrl = o.strOrNull("iconUrl"),
                        lastTestPassed = o.boolOrNull("lastTestPassed"),
                        lastTestSummary = o.strOrNull("lastTestSummary"),
                        lastTestElapsedMs = o.longOr("lastTestElapsedMs", 0L),
                        lastTestedAtMs = o.longOr("lastTestedAtMs", 0L),
                        isNsfw = o.boolOr("isNsfw", false) || id.lowercase() in KNOWN_NSFW_PROVIDER_IDS,
                        posterStyle = o.str("posterStyle").ifBlank {
                            if (id.lowercase() in KNOWN_LANDSCAPE_PROVIDER_IDS) "landscape" else "portrait"
                        },
                        contentType = o.str("contentType").ifBlank {
                            if (id.lowercase() in KNOWN_MANGA_PROVIDER_IDS) "manga" else "video"
                        },
                        deprecatedByRepo = o.boolOr("deprecatedByRepo", false)
                    )
                )
            }

            val reposArr = root.getAsJsonArray("savedRepos") ?: JsonArray()
            val savedRepos = mutableListOf<SavedRepoSource>()
            for (el in reposArr) {
                if (!el.isJsonObject) continue
                val ro = el.asJsonObject
                val url = ro.str("url")
                if (url.isBlank()) continue
                val name = ro.str("name").ifBlank { deriveRepoName(url) }
                val version = ro.str("version")
                val lastSyncedAtMs = ro.longOr("lastSyncedAtMs", 0L)
                val catArr = ro.getAsJsonArray("providers") ?: JsonArray()
                val catList = mutableListOf<RepoCatalogProvider>()
                for (ce in catArr) {
                    if (!ce.isJsonObject) continue
                    val co = ce.asJsonObject
                    val scriptUrl = co.str("scriptUrl")
                    if (scriptUrl.isBlank()) continue
                    val cid = co.str("id").ifBlank { deriveIdFromUrl(scriptUrl) }
                    val cname = co.str("name").ifBlank { cid }
                    catList.add(
                        RepoCatalogProvider(
                            id = cid,
                            name = cname,
                            scriptUrl = scriptUrl,
                            version = co.str("version"),
                            iconUrl = co.strOrNull("iconUrl"),
                            region = co.str("region").ifBlank { "Global" },
                            isNsfw = co.boolOr("isNsfw", false) || cid.lowercase() in KNOWN_NSFW_PROVIDER_IDS,
                            posterStyle = co.str("posterStyle").ifBlank {
                                if (cid.lowercase() in KNOWN_LANDSCAPE_PROVIDER_IDS) "landscape" else "portrait"
                            },
                            contentType = co.str("contentType").ifBlank {
                                if (cid.lowercase() in KNOWN_MANGA_PROVIDER_IDS) "manga" else "video"
                            },
                            disabled = co.boolOr("disabled", false)
                        )
                    )
                }
                savedRepos.add(
                    SavedRepoSource(
                        url = url,
                        name = name,
                        version = version,
                        lastSyncedAtMs = lastSyncedAtMs,
                        providers = catList
                    )
                )
            }

            val dismissedArr = root.getAsJsonArray("dismissedProviderIds") ?: JsonArray()
            val dismissed = linkedSetOf<String>()
            for (el in dismissedArr) {
                if (el.isJsonPrimitive && el.asJsonPrimitive.isString) {
                    val v = el.asString.trim()
                    if (v.isNotEmpty()) dismissed.add(v)
                }
            }

            RegistryState(
                activeProviderId = activeId,
                providers = list,
                savedRepos = savedRepos,
                dismissedProviderIds = dismissed
            )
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
                if (!p.repoUrl.isNullOrBlank()) addProperty("repoUrl", p.repoUrl)
                if (!p.repoName.isNullOrBlank()) addProperty("repoName", p.repoName)
                if (!p.iconUrl.isNullOrBlank()) addProperty("iconUrl", p.iconUrl)
                if (p.lastTestPassed != null) addProperty("lastTestPassed", p.lastTestPassed)
                if (!p.lastTestSummary.isNullOrBlank()) addProperty("lastTestSummary", p.lastTestSummary)
                if (p.lastTestElapsedMs > 0L) addProperty("lastTestElapsedMs", p.lastTestElapsedMs)
                if (p.lastTestedAtMs > 0L) addProperty("lastTestedAtMs", p.lastTestedAtMs)
                if (p.effectiveNsfw) addProperty("isNsfw", true)
                if (p.effectivePosterStyle != "portrait") addProperty("posterStyle", p.effectivePosterStyle)
                if (p.isManga) addProperty("contentType", "manga")
                if (p.deprecatedByRepo) addProperty("deprecatedByRepo", true)
            }
            arr.add(o)
        }

        val reposArr = JsonArray()
        for (repo in state.savedRepos) {
            val catArr = JsonArray()
            for (c in repo.providers) {
                val co = JsonObject().apply {
                    addProperty("id", c.id)
                    addProperty("name", c.name)
                    addProperty("scriptUrl", c.scriptUrl)
                    if (c.version.isNotBlank()) addProperty("version", c.version)
                    if (!c.iconUrl.isNullOrBlank()) addProperty("iconUrl", c.iconUrl)
                    addProperty("region", c.region)
                    if (c.effectiveNsfw) addProperty("isNsfw", true)
                    if (c.effectivePosterStyle != "portrait") addProperty("posterStyle", c.effectivePosterStyle)
                    if (c.isManga) addProperty("contentType", "manga")
                    if (c.disabled) addProperty("disabled", true)
                }
                catArr.add(co)
            }
            val ro = JsonObject().apply {
                addProperty("url", repo.url)
                addProperty("name", repo.name)
                if (repo.version.isNotBlank()) addProperty("version", repo.version)
                if (repo.lastSyncedAtMs > 0L) addProperty("lastSyncedAtMs", repo.lastSyncedAtMs)
                add("providers", catArr)
            }
            reposArr.add(ro)
        }

        val dismissedArr = JsonArray()
        for (id in state.dismissedProviderIds) {
            dismissedArr.add(id)
        }

        val root = JsonObject().apply {
            if (!state.activeProviderId.isNullOrBlank()) {
                addProperty("activeProviderId", state.activeProviderId)
            }
            add("providers", arr)
            add("savedRepos", reposArr)
            add("dismissedProviderIds", dismissedArr)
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

    private fun JsonObject.boolOrNull(key: String): Boolean? {
        val el = get(key) ?: return null
        return try {
            if (el.isJsonNull || !el.isJsonPrimitive) null else el.asBoolean
        } catch (_: Exception) {
            null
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
        const val MAX_REPO_PROVIDERS = 150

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
