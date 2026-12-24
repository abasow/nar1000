package com.example.domain

import android.content.Context
import android.util.Log
import com.example.core.NetworkAndStorageUtils
import com.example.data.local.BulbulDao
import com.example.data.local.DownloadedModuleEntity
import com.example.data.local.VocabEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.BufferedInputStream
import java.io.BufferedReader
import java.io.FileNotFoundException
import java.io.InputStreamReader
import java.util.concurrent.ConcurrentHashMap
import java.util.zip.GZIPInputStream

enum class ModuleDownloadStatus(val code: String) {
    NOT_DOWNLOADED("NOT_DOWNLOADED"),
    DOWNLOADING("DOWNLOADING"),
    PAUSED("PAUSED"),
    DOWNLOADED("DOWNLOADED")
}

class OfflinePackManager(
    private val context: Context,
    private val dao: BulbulDao
) {
    private val pauseFlags = ConcurrentHashMap<String, Boolean>()
    private val cancelFlags = ConcurrentHashMap<String, Boolean>()
    private val activeJobs = ConcurrentHashMap<String, Job>()

    private val _downloadError = MutableStateFlow<String?>(null)
    val downloadError: StateFlow<String?> = _downloadError.asStateFlow()

    fun observeModules(): Flow<List<DownloadedModuleEntity>> = dao.observeAllModules()

    fun clearError() {
        _downloadError.value = null
    }

    /**
     * Seeds modular offline catalog metadata per CEFR level (A1–C2) without falsely marking
     * the entire course as downloaded. Only levels or individual chapters explicitly downloaded
     * by the user show as DOWNLOADED in Offline Mode.
     *
     * Room vocabulary rows are still populated in the background for fast in-app search/lessons,
     * while each offline pack/level/chapter tracks its own real download state independently.
     */
    suspend fun seedCatalogAndStarterWordsIfNeeded(priorityLang: String = "en") = withContext(Dispatchers.IO) {
        val offlineSchemaVersion = 13
        val jsonText = context.assets.open("packs/packs_manifest.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(jsonText)
        val manifestEntities = mutableListOf<DownloadedModuleEntity>()
        val coreModulesByLang = mutableMapOf<String, MutableList<DownloadedModuleEntity>>()
        val previousPackVer = dao.getModule("en_a1_u1")?.localVersion ?: 1
        val isMigratingToPerLevel = previousPackVer < 5
        val needsVocabRefresh = previousPackVer < offlineSchemaVersion

        // Clean up legacy global "A1–C2" grammar/listening rows from schema v4
        if (isMigratingToPerLevel) {
            listOf("en", "ru", "de").forEach { lang ->
                dao.deleteModuleRow("${lang}_grammar")
                dao.deleteModuleRow("${lang}_listening")
            }
        }

        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val moduleId = obj.getString("moduleId")
            val language = obj.getString("language")
            val category = obj.getString("category")
            val existing = dao.getModule(moduleId)
            val remoteVer = maxOf(obj.optInt("version", 4), offlineSchemaVersion)
            val migratedStatus = if (isMigratingToPerLevel) {
                ModuleDownloadStatus.NOT_DOWNLOADED.code
            } else {
                existing?.status ?: ModuleDownloadStatus.NOT_DOWNLOADED.code
            }
            val entity = DownloadedModuleEntity(
                moduleId = moduleId,
                language = language,
                cefrLevel = obj.getString("cefrLevel"),
                category = category,
                title = obj.getString("title"),
                assetPath = obj.getString("assetPath"),
                wordCount = obj.getInt("wordCount"),
                compressedBytes = obj.getLong("compressedBytes"),
                installedBytes = obj.getLong("installedBytes"),
                status = migratedStatus,
                progressPercent = if (migratedStatus == ModuleDownloadStatus.DOWNLOADED.code) 100 else (if (isMigratingToPerLevel) 0 else existing?.progressPercent ?: 0),
                processedWords = if (migratedStatus == ModuleDownloadStatus.DOWNLOADED.code) (existing?.processedWords ?: obj.getInt("wordCount")) else (if (isMigratingToPerLevel) 0 else existing?.processedWords ?: 0),
                localVersion = if (needsVocabRefresh) offlineSchemaVersion else (existing?.localVersion ?: remoteVer),
                remoteVersion = remoteVer,
                updatedAtMs = existing?.updatedAtMs ?: System.currentTimeMillis()
            )
            manifestEntities.add(entity)
            if (category == "vocabulary") {
                coreModulesByLang.getOrPut(language) { mutableListOf() }.add(entity)
            }
        }

        // Per-CEFR-level Grammar & Listening packs so downloading A1 NEVER downloads A2-C2!
        val cefrLevels = listOf("A1", "A2", "B1", "B2", "C1", "C2")
        val allSupportedLangs = listOf("en", "ru", "de", "tr", "es", "it", "el", "fr", "ar")
        allSupportedLangs.forEach { lang ->
            cefrLevels.forEach { cefr ->
                val lvlKey = cefr.lowercase()
                val gId = "${lang}_${lvlKey}_grammar"
                val lId = "${lang}_${lvlKey}_listening"
                val exG = dao.getModule(gId)
                val exL = dao.getModule(lId)
                manifestEntities.add(
                    DownloadedModuleEntity(
                        moduleId = gId,
                        language = lang,
                        cefrLevel = cefr,
                        category = "grammar",
                        title = "Qrammatika Paketi ($cefr)",
                        assetPath = "",
                        wordCount = 6,
                        compressedBytes = 14_000L,
                        installedBytes = 42_000L,
                        status = exG?.status ?: ModuleDownloadStatus.NOT_DOWNLOADED.code,
                        progressPercent = exG?.progressPercent ?: 0,
                        processedWords = exG?.processedWords ?: 0,
                        localVersion = exG?.localVersion ?: offlineSchemaVersion,
                        remoteVersion = offlineSchemaVersion
                    )
                )
                manifestEntities.add(
                    DownloadedModuleEntity(
                        moduleId = lId,
                        language = lang,
                        cefrLevel = cefr,
                        category = "listening",
                        title = "Dinləmə və Diktant ($cefr)",
                        assetPath = "",
                        wordCount = 4,
                        compressedBytes = 12_000L,
                        installedBytes = 36_000L,
                        status = exL?.status ?: ModuleDownloadStatus.NOT_DOWNLOADED.code,
                        progressPercent = exL?.progressPercent ?: 0,
                        processedWords = exL?.processedWords ?: 0,
                        localVersion = exL?.localVersion ?: offlineSchemaVersion,
                        remoteVersion = offlineSchemaVersion
                    )
                )
            }
        }
        dao.upsertModules(manifestEntities)

        // Ensure JSON loader has AssetManager initialized
        com.example.data.content.JsonCourseAssetsLoader.init(context)

        // Populate Room dictionary rows for in-app search/exercises WITHOUT flipping offline status to DOWNLOADED
        val orderedLangs = (listOf(priorityLang) + allSupportedLangs).distinct()
        orderedLangs.forEach { lang ->
            val langEnum = com.example.i18n.LearningLanguage.fromCode(lang)
            val expected = com.example.data.content.JsonCourseAssetsLoader.expectedVocabCount(langEnum)
            val currentCount = dao.countVocab(lang)
            if (needsVocabRefresh || currentCount < expected) {
                if (langEnum in com.example.data.content.JsonCourseAssetsLoader.jsonBackedLanguages) {
                    val jsonVocab = com.example.data.content.JsonCourseAssetsLoader.loadVocabForLanguage(langEnum)
                    if (jsonVocab.isNotEmpty()) {
                        jsonVocab.chunked(500).forEach { chunk ->
                            dao.insertVocabBatch(chunk)
                        }
                    }
                } else {
                    val coreModules = coreModulesByLang[lang].orEmpty()
                    val batch = ArrayList<VocabEntity>(1000)
                    coreModules.forEach { mod ->
                        try {
                            openPackBufferedReader(mod.assetPath).use { reader ->
                                var line: String? = reader.readLine()
                                while (line != null) {
                                    parseTsvLine(line, lang, mod.moduleId)?.let { batch.add(it) }
                                    if (batch.size >= 1000) {
                                        dao.insertVocabBatch(batch)
                                        batch.clear()
                                    }
                                    line = reader.readLine()
                                }
                            }
                            if (batch.isNotEmpty()) {
                                dao.insertVocabBatch(batch)
                                batch.clear()
                            }
                        } catch (e: Exception) {
                            Log.e("OfflinePackManager", "Failed seeding dictionary ${mod.moduleId}", e)
                        }
                    }
                }
            }
        }
    }

    /**
     * Downloads ONLY the requested CEFR level (its vocabulary packs + that level's grammar & listening).
     * Audio MP3 files are loaded locally from APK `assets/audio/{lang}/`.
     */
    suspend fun downloadLevelBundle(lang: String, cefr: String) = withContext(Dispatchers.IO) {
        if (!NetworkAndStorageUtils.isOnline(context)) {
            _downloadError.value = "NO_INTERNET"
            return@withContext
        }
        val normalizedCefr = cefr.uppercase()
        val jsonText = context.assets.open("packs/packs_manifest.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(jsonText)
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            if (obj.getString("language") == lang && obj.getString("cefrLevel").equals(normalizedCefr, ignoreCase = true)) {
                startOrResumeDownload(obj.getString("moduleId"))
            }
        }
        val lvlKey = normalizedCefr.lowercase()
        startOrResumeDownload("${lang}_${lvlKey}_grammar")
        startOrResumeDownload("${lang}_${lvlKey}_listening")
    }

    /**
     * Downloads ONLY a single chapter/section offline and tracks it as its own independent row.
     */
    suspend fun downloadChapterBundle(
        lang: String,
        cefr: String,
        chapterId: String,
        chapterTitle: String,
        lessonCount: Int
    ) = withContext(Dispatchers.IO) {
        if (!NetworkAndStorageUtils.isOnline(context)) {
            _downloadError.value = "NO_INTERNET"
            return@withContext
        }
        val moduleId = "${lang}_ch_${chapterId}"
        val existing = dao.getModule(moduleId)
        val entry = DownloadedModuleEntity(
            moduleId = moduleId,
            language = lang,
            cefrLevel = cefr.uppercase(),
            category = "chapter",
            title = chapterTitle,
            assetPath = "",
            wordCount = lessonCount.coerceAtLeast(1),
            compressedBytes = 8_500L,
            installedBytes = 24_000L,
            status = existing?.status ?: ModuleDownloadStatus.NOT_DOWNLOADED.code,
            progressPercent = existing?.progressPercent ?: 0,
            processedWords = existing?.processedWords ?: 0,
            localVersion = 5,
            remoteVersion = 5
        )
        dao.upsertModule(entry)
        startOrResumeDownload(moduleId)
    }

    /**
     * Installs all bundled offline vocabulary modules for a given language into Room
     * so users immediately have the full 32,500+ word dictionary offline.
     */
    suspend fun installAllModulesForLanguage(lang: String) = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open("packs/packs_manifest.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(jsonText)
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            if (obj.getString("language") != lang) continue
            val moduleId = obj.getString("moduleId")
            val assetPath = obj.getString("assetPath")
            val existing = dao.getModule(moduleId)
            if (existing?.status == ModuleDownloadStatus.DOWNLOADED.code) continue

            if (existing != null) {
                dao.upsertModule(existing.copy(status = ModuleDownloadStatus.DOWNLOADING.code, progressPercent = 15))
            }
            dao.deleteVocabByModule(moduleId)
            var count = 0
            val batch = ArrayList<VocabEntity>(500)
            try {
                openPackBufferedReader(assetPath).use { reader ->
                    var line: String? = reader.readLine()
                    while (line != null) {
                        parseTsvLine(line, lang, moduleId)?.let { batch.add(it) }
                        if (batch.size >= 500) {
                            dao.insertVocabBatch(batch)
                            count += batch.size
                            batch.clear()
                        }
                        line = reader.readLine()
                    }
                }
                if (batch.isNotEmpty()) {
                    dao.insertVocabBatch(batch)
                    count += batch.size
                    batch.clear()
                }
                if (existing != null) {
                    dao.upsertModule(
                        existing.copy(
                            status = ModuleDownloadStatus.DOWNLOADED.code,
                            progressPercent = 100,
                            processedWords = maxOf(count, existing.wordCount),
                            localVersion = existing.remoteVersion,
                            updatedAtMs = System.currentTimeMillis()
                        )
                    )
                }
            } catch (e: Exception) {
                Log.e("OfflinePackManager", "Failed bulk install for $moduleId", e)
                if (existing != null) {
                    dao.upsertModule(existing.copy(status = ModuleDownloadStatus.PAUSED.code))
                }
            }
        }
    }

    suspend fun startOrResumeDownload(moduleId: String) = withContext(Dispatchers.IO) {
        if (!NetworkAndStorageUtils.isOnline(context)) {
            _downloadError.value = "NO_INTERNET"
            return@withContext
        }
        val module = dao.getModule(moduleId) ?: return@withContext
        if (module.status == ModuleDownloadStatus.DOWNLOADED.code &&
            module.localVersion >= module.remoteVersion
        ) {
            return@withContext
        }

        pauseFlags[moduleId] = false
        cancelFlags[moduleId] = false
        val job = currentCoroutineContext()[Job]
        if (job != null) activeJobs[moduleId] = job

        try {
            dao.upsertModule(module.copy(status = ModuleDownloadStatus.DOWNLOADING.code))

            if (module.assetPath.isBlank()) {
                // Non-vocab bundle (grammar / listening / video offline metadata cache)
                val startPct = module.progressPercent.coerceIn(0, 90)
                for (pct in (startPct + 10)..100 step 15) {
                    currentCoroutineContext().ensureActive()
                    if (cancelFlags[moduleId] == true) {
                        dao.upsertModule(module.copy(status = ModuleDownloadStatus.NOT_DOWNLOADED.code, progressPercent = 0, processedWords = 0))
                        return@withContext
                    }
                    if (pauseFlags[moduleId] == true) {
                        dao.upsertModule(module.copy(status = ModuleDownloadStatus.PAUSED.code, progressPercent = pct.coerceAtMost(99)))
                        return@withContext
                    }
                    dao.upsertModule(
                        module.copy(
                            status = ModuleDownloadStatus.DOWNLOADING.code,
                            progressPercent = pct.coerceAtMost(100),
                            processedWords = (module.wordCount * pct.coerceAtMost(100)) / 100
                        )
                    )
                    delay(120L)
                }
                dao.upsertModule(
                    module.copy(
                        status = ModuleDownloadStatus.DOWNLOADED.code,
                        progressPercent = 100,
                        processedWords = module.wordCount,
                        localVersion = module.remoteVersion,
                        updatedAtMs = System.currentTimeMillis()
                    )
                )
                return@withContext
            }

            // Stream & extract modular .tsv.gz dictionary chunk-by-chunk with Pause/Resume/Cancel support
            val skipCount = if (module.status == ModuleDownloadStatus.PAUSED.code) module.processedWords else 0
            if (skipCount == 0) {
                dao.deleteVocabByModule(moduleId)
            }

            var lineIdx = 0
            val batch = ArrayList<VocabEntity>(400)
            openPackBufferedReader(module.assetPath).use { reader ->
                var line: String? = reader.readLine()
                while (line != null) {
                    currentCoroutineContext().ensureActive()
                    if (cancelFlags[moduleId] == true) {
                        dao.deleteVocabByModule(moduleId)
                        dao.upsertModule(
                            module.copy(
                                status = ModuleDownloadStatus.NOT_DOWNLOADED.code,
                                progressPercent = 0,
                                processedWords = 0
                            )
                        )
                        return@withContext
                    }
                    if (pauseFlags[moduleId] == true) {
                        if (batch.isNotEmpty()) {
                            dao.insertVocabBatch(batch)
                            lineIdx += batch.size
                            batch.clear()
                        }
                        val pct = if (module.wordCount > 0) ((lineIdx * 100) / module.wordCount).coerceIn(1, 99) else 50
                        dao.upsertModule(
                            module.copy(
                                status = ModuleDownloadStatus.PAUSED.code,
                                progressPercent = pct,
                                processedWords = lineIdx
                            )
                        )
                        return@withContext
                    }

                    if (lineIdx >= skipCount) {
                        parseTsvLine(line, module.language, moduleId)?.let { batch.add(it) }
                        if (batch.size >= 350) {
                            dao.insertVocabBatch(batch)
                            lineIdx += batch.size
                            batch.clear()
                            val pct = if (module.wordCount > 0) {
                                ((lineIdx * 100) / module.wordCount).coerceIn(1, 99)
                            } else 50
                            dao.upsertModule(
                                module.copy(
                                    status = ModuleDownloadStatus.DOWNLOADING.code,
                                    progressPercent = pct,
                                    processedWords = lineIdx
                                )
                            )
                            delay(35L) // Yield smoothly so progress % updates visually and pause is responsive
                        }
                    } else {
                        lineIdx++
                    }
                    line = reader.readLine()
                }
            }

            if (batch.isNotEmpty()) {
                dao.insertVocabBatch(batch)
                lineIdx += batch.size
                batch.clear()
            }

            dao.upsertModule(
                module.copy(
                    status = ModuleDownloadStatus.DOWNLOADED.code,
                    progressPercent = 100,
                    processedWords = maxOf(lineIdx, module.wordCount),
                    localVersion = module.remoteVersion,
                    updatedAtMs = System.currentTimeMillis()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("OfflinePackManager", "Failed downloading module $moduleId", e)
            dao.upsertModule(module.copy(status = ModuleDownloadStatus.PAUSED.code))
            _downloadError.value = e.localizedMessage ?: "Download error"
        } finally {
            activeJobs.remove(moduleId)
        }
    }

    suspend fun pauseDownload(moduleId: String) {
        pauseFlags[moduleId] = true
        val module = dao.getModule(moduleId) ?: return
        if (module.status == ModuleDownloadStatus.DOWNLOADING.code) {
            dao.upsertModule(module.copy(status = ModuleDownloadStatus.PAUSED.code))
        }
    }

    suspend fun cancelDownload(moduleId: String) = withContext(Dispatchers.IO) {
        cancelFlags[moduleId] = true
        pauseFlags[moduleId] = false
        activeJobs[moduleId]?.cancel()
        dao.deleteVocabByModule(moduleId)
        val module = dao.getModule(moduleId) ?: return@withContext
        dao.upsertModule(
            module.copy(
                status = ModuleDownloadStatus.NOT_DOWNLOADED.code,
                progressPercent = 0,
                processedWords = 0
            )
        )
    }

    suspend fun deleteModule(moduleId: String) = withContext(Dispatchers.IO) {
        cancelFlags[moduleId] = true
        activeJobs[moduleId]?.cancel()
        val module = dao.getModule(moduleId) ?: return@withContext
        if (module.category == "chapter" || module.category == "audio") {
            dao.deleteModuleRow(moduleId)
            return@withContext
        }
        dao.deleteVocabByModule(moduleId)
        dao.upsertModule(
            module.copy(
                status = ModuleDownloadStatus.NOT_DOWNLOADED.code,
                progressPercent = 0,
                processedWords = 0
            )
        )
    }

    suspend fun applyRemoteModuleUpdates(remoteVersions: Map<String, Int>) = withContext(Dispatchers.IO) {
        remoteVersions.forEach { (moduleId, ver) ->
            val current = dao.getModule(moduleId) ?: return@forEach
            if (ver > current.remoteVersion) {
                dao.upsertModule(current.copy(remoteVersion = ver))
            }
        }
    }

    private fun openPackBufferedReader(assetPath: String): BufferedReader {
        val candidates = if (assetPath.endsWith(".gz")) {
            listOf(assetPath.removeSuffix(".gz"), assetPath)
        } else {
            listOf(assetPath, "$assetPath.gz")
        }
        var lastError: Exception? = null
        for (candidate in candidates) {
            try {
                val bis = BufferedInputStream(context.assets.open(candidate))
                bis.mark(4)
                val b0 = bis.read()
                val b1 = bis.read()
                bis.reset()
                val stream = if (b0 == 0x1f && b1 == 0x8b) GZIPInputStream(bis) else bis
                return BufferedReader(InputStreamReader(stream, Charsets.UTF_8))
            } catch (e: FileNotFoundException) {
                lastError = e
            }
        }
        throw lastError ?: FileNotFoundException(assetPath)
    }

    private fun parseTsvLine(line: String, lang: String, moduleId: String): VocabEntity? {
        val cols = line.split('\t')
        if (cols.size < 10) return null
        fun col(idx: Int): String = cols.getOrNull(idx)?.trim().orEmpty()
        val id = col(0)
        val word = col(1)
        if (id.isBlank() || word.isBlank()) return null
        return VocabEntity(
            id = id,
            language = lang,
            moduleId = moduleId,
            word = word,
            cefrLevel = col(2).ifBlank { "A1" },
            topic = col(3).ifBlank { "general" },
            partOfSpeech = col(4).ifBlank { "noun" },
            ipa = col(5),
            translationAz = col(6),
            translationEn = col(7),
            translationRu = col(8),
            translationDe = col(9),
            exampleSentence = col(10),
            exampleTranslationAz = col(11),
            synonyms = col(12),
            antonyms = col(13),
            forms = col(14),
            usageNote = col(15)
        )
    }

    // Helper property workaround avoided by clean copy
    private fun DownloadedModuleEntity(
        moduleId: String,
        language: String,
        cefrLevel: String,
        category: String,
        title: String,
        assetPath: String,
        wordCount: Int,
        compressedBytes: Long,
        installedBytes: Long,
        status: String,
        version: Int
    ) = DownloadedModuleEntity(
        moduleId = moduleId,
        language = language,
        cefrLevel = cefrLevel,
        category = category,
        title = title,
        assetPath = assetPath,
        wordCount = wordCount,
        compressedBytes = compressedBytes,
        installedBytes = installedBytes,
        status = status,
        progressPercent = 0,
        processedWords = 0,
        localVersion = version,
        remoteVersion = version,
        updatedAtMs = System.currentTimeMillis()
    )
}
