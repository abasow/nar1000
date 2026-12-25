package com.example.viewmodel

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import androidx.core.graphics.scale
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.AudioSpeechManager
import com.example.core.NetworkAndStorageUtils
import com.example.core.ReminderNotificationHelper
import com.example.core.StorageStats
import com.example.data.content.CurriculumCatalog
import com.example.data.content.ExerciseItem
import com.example.data.content.GrammarAndMediaCatalog
import com.example.data.local.AssessmentResultEntity
import com.example.data.local.BulbulDatabase
import com.example.data.local.CefrWordCount
import com.example.data.local.DarkModePreference
import com.example.data.local.DownloadedModuleEntity
import com.example.data.local.TopicLevelCount
import com.example.data.local.EnglishAccent
import com.example.data.local.LanguageProgressEntity
import com.example.data.local.LocalAppPrefs
import com.example.data.local.MemoryRecordEntity
import com.example.data.local.MistakeEntity
import com.example.data.local.PendingSyncEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.SceneWatchEntity
import com.example.data.local.SkillStatEntity
import com.example.data.local.VocabEntity
import com.example.data.local.VoiceGender
import com.example.data.remote.AdminModuleDoc
import com.example.data.remote.AdminVideoDoc
import com.example.data.remote.AdminVocabDoc
import com.example.data.remote.AuthManager
import com.example.data.remote.CloudLeaderboardEntry
import com.example.data.remote.CloudSyncRepository
import com.example.domain.FlashcardRating
import com.example.domain.MemoryAnalytics
import com.example.domain.MemoryStrengthEngine
import com.example.domain.OfflinePackManager
import com.example.domain.TaskDifficultyWeight
import com.example.i18n.CefrLevel
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class VocabFilterState(
    val query: String = "",
    val cefr: String = "ALL",
    val topic: String = "ALL",
    val letter: String = "ALL",
    val page: Int = 0,
    val pageSize: Int = 50
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val appContext: Context,
    val currentUserId: String?
) : ViewModel() {

    private val prefsManager = PreferencesManager(appContext)
    private val db = BulbulDatabase.getInstance(appContext)
    private val dao = db.dao()
    val audioManager = AudioSpeechManager(appContext)
    val offlinePackManager = OfflinePackManager(appContext, dao)
    private val cloudRepo = CloudSyncRepository(appContext)

    val prefs: StateFlow<LocalAppPrefs> = prefsManager.prefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), LocalAppPrefs())

    val isOnline: StateFlow<Boolean> = NetworkAndStorageUtils.observeConnectivity(appContext)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), NetworkAndStorageUtils.isOnline(appContext))

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _storageStats = MutableStateFlow(NetworkAndStorageUtils.getStorageStats(appContext))
    val storageStats: StateFlow<StorageStats> = _storageStats.asStateFlow()

    private val _vocabFilter = MutableStateFlow(VocabFilterState())
    val vocabFilter: StateFlow<VocabFilterState> = _vocabFilter.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isDeletingAccount = MutableStateFlow(false)
    val isDeletingAccount: StateFlow<Boolean> = _isDeletingAccount.asStateFlow()

    private val _isInstallingFullVocab = MutableStateFlow(false)
    val isInstallingFullVocab: StateFlow<Boolean> = _isInstallingFullVocab.asStateFlow()

    private val _downloadingLevel = MutableStateFlow<String?>(null)
    val downloadingLevel: StateFlow<String?> = _downloadingLevel.asStateFlow()

    val modules: StateFlow<List<DownloadedModuleEntity>> = offlinePackManager.observeModules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val pendingSyncCount: StateFlow<Int> = dao.observePendingSync()
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    val activeLanguageProgress: StateFlow<LanguageProgressEntity> = prefs
        .flatMapLatest { p ->
            dao.observeLanguageProgress(p.activeLearningLang).map { lp ->
                lp ?: LanguageProgressEntity(language = p.activeLearningLang)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), LanguageProgressEntity("en"))

    val allLanguageProgress: StateFlow<List<LanguageProgressEntity>> = dao.observeAllLanguageProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeVocabCount: StateFlow<Int> = prefs
        .flatMapLatest { p -> dao.observeVocabCount(p.activeLearningLang) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    val topicLevelCounts: StateFlow<List<TopicLevelCount>> = prefs
        .flatMapLatest { p -> dao.observeTopicLevelCounts(p.activeLearningLang) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val levelWordCounts: StateFlow<List<CefrWordCount>> = prefs
        .flatMapLatest { p -> dao.observeLevelCounts(p.activeLearningLang) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _topicGameProgress = MutableStateFlow<Map<String, Map<String, Float>>>(emptyMap())
    val topicGameProgress: StateFlow<Map<String, Map<String, Float>>> = _topicGameProgress.asStateFlow()

    val vocabFilteredCount: StateFlow<Int> = combine(prefs, _vocabFilter) { p, f ->
        p.activeLearningLang to f
    }.flatMapLatest { (lang, filter) ->
        val (lUp, lLow) = if (filter.letter == "ALL" || filter.letter.isBlank()) {
            "ALL" to "ALL"
        } else {
            filter.letter.uppercase(Locale.ROOT) to filter.letter.lowercase(Locale.ROOT)
        }
        dao.countVocabFiltered(lang, filter.cefr, filter.topic, lUp, lLow, filter.query.trim())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    val searchVocabResults: StateFlow<List<VocabEntity>> = combine(prefs, _vocabFilter) { p, f ->
        p.activeLearningLang to f
    }.flatMapLatest { (lang, filter) ->
        val (lUp, lLow) = if (filter.letter == "ALL" || filter.letter.isBlank()) {
            "ALL" to "ALL"
        } else {
            filter.letter.uppercase(Locale.ROOT) to filter.letter.lowercase(Locale.ROOT)
        }
        val safeOffset = (filter.page.coerceAtLeast(0)) * filter.pageSize
        dao.searchVocabPaged(
            lang = lang,
            cefr = filter.cefr,
            topic = filter.topic,
            letterUpper = lUp,
            letterLower = lLow,
            query = filter.query.trim(),
            limit = filter.pageSize,
            offset = safeOffset
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val memoryRecords: StateFlow<List<MemoryRecordEntity>> = prefs
        .flatMapLatest { p -> dao.observeMemoryRecords(p.activeLearningLang) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val memoryAnalytics: StateFlow<MemoryAnalytics> = memoryRecords
        .map { MemoryStrengthEngine.computeAnalytics(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), MemoryAnalytics())

    val openMistakes: StateFlow<List<MistakeEntity>> = prefs
        .flatMapLatest { p -> dao.observeOpenMistakes(p.activeLearningLang) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val skillStats: StateFlow<List<SkillStatEntity>> = prefs
        .flatMapLatest { p -> dao.observeSkillStats(p.activeLearningLang) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val assessmentResults: StateFlow<List<AssessmentResultEntity>> = prefs
        .flatMapLatest { p -> dao.observeAssessmentResults(p.activeLearningLang) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val sceneWatchHistory: StateFlow<List<SceneWatchEntity>> = prefs
        .flatMapLatest { p -> dao.observeSceneWatchHistory(p.activeLearningLang) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _leaderboardWeekly = MutableStateFlow(true)
    val leaderboardWeekly: StateFlow<Boolean> = _leaderboardWeekly.asStateFlow()

    val leaderboardEntries: StateFlow<List<CloudLeaderboardEntry>> =
        if (currentUserId.isNullOrBlank()) {
            MutableStateFlow(emptyList())
        } else {
            _leaderboardWeekly.flatMapLatest { weekly ->
                safeFirestoreFlow(cloudRepo.observeLeaderboard(weekly), emptyList())
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    val adminModules: StateFlow<List<AdminModuleDoc>> =
        if (currentUserId.isNullOrBlank()) MutableStateFlow(emptyList())
        else safeFirestoreFlow(cloudRepo.observeAdminModules(), emptyList())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminVocab: StateFlow<List<AdminVocabDoc>> =
        if (currentUserId.isNullOrBlank()) MutableStateFlow(emptyList())
        else safeFirestoreFlow(cloudRepo.observeAdminVocab(), emptyList())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminVideos: StateFlow<List<AdminVideoDoc>> =
        if (currentUserId.isNullOrBlank()) MutableStateFlow(emptyList())
        else safeFirestoreFlow(cloudRepo.observeAdminVideos(), emptyList())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private fun <T> safeFirestoreFlow(upstream: Flow<T>, fallback: T): Flow<T> =
        upstream.catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            Log.w("MainViewModel", "Firestore stream issue: ${(fsErr ?: error).message}")
            emit(fallback)
        }

    init {
        CurriculumCatalog.init(appContext)
        viewModelScope.launch {
            val initialPrefs = prefsManager.prefsFlow.first()
            offlinePackManager.seedCatalogAndStarterWordsIfNeeded(priorityLang = initialPrefs.activeLearningLang)
            refreshStorageStats()
            // Ensure progress rows exist for all 7 supported languages
            com.example.i18n.LearningLanguage.entries.forEach { lang ->
                if (dao.getLanguageProgress(lang.code) == null) {
                    dao.upsertLanguageProgress(LanguageProgressEntity(language = lang.code))
                }
            }
            if (!currentUserId.isNullOrBlank()) {
                val user = runCatching { Firebase.auth.currentUser }.getOrNull()
                _isAdmin.value = AuthManager.checkIsAdmin(appContext, user)
                performInitialCloudMigrationAndSync()
            }
        }
        viewModelScope.launch {
            isOnline.collect { online ->
                if (online && !currentUserId.isNullOrBlank()) {
                    cloudRepo.flushPendingQueue(dao, prefs.value)
                }
            }
        }
        viewModelScope.launch {
            prefs.collect { p ->
                audioManager.updateVoicePreferences(
                    accent = p.englishAccent,
                    gender = p.voiceGender,
                    preferNeural = p.preferNeuralVoice,
                    speechRatePercent = p.speechRatePercent
                )
            }
        }
        viewModelScope.launch {
            adminModules.collect { remoteList ->
                if (remoteList.isNotEmpty()) {
                    val map = remoteList.associate { it.moduleId to it.version }
                    offlinePackManager.applyRemoteModuleUpdates(map)
                }
            }
        }
    }

    private suspend fun performInitialCloudMigrationAndSync() {
        val currentPrefs = prefs.value
        val localLangs = dao.getAllLanguageProgressOnce()
        val mems = dao.getAllMemoryRecordsOnce()
        val mistakes = dao.getAllOpenMistakesOnce()

        val result = cloudRepo.migrateGuestAndSyncProfile(currentPrefs, localLangs, mems, mistakes)
        result.getOrNull()?.let { cloudProfile ->
            prefsManager.applyCloudSnapshot(
                displayName = cloudProfile.displayName,
                avatarBase64 = cloudProfile.avatarThumbBase64.orEmpty(),
                uiLang = cloudProfile.uiLanguage,
                learningLang = cloudProfile.activeLearningLang,
                goal = cloudProfile.learningGoal,
                dailyMinutes = cloudProfile.dailyGoalMinutes,
                totalXp = cloudProfile.totalXp,
                weeklyXp = cloudProfile.weeklyXp,
                monthlyXp = cloudProfile.monthlyXp,
                streak = cloudProfile.streak,
                freezes = cloudProfile.streakFreezes,
                lastStudyDate = cloudProfile.lastStudyDate,
                badges = cloudProfile.badges
            )
        }
        cloudRepo.flushPendingQueue(dao, prefs.value)
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
        offlinePackManager.clearError()
    }

    fun postMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun markWelcomeSeen() = viewModelScope.launch { prefsManager.setWelcomeSeen(true) }

    fun enterGuestMode() = viewModelScope.launch {
        prefsManager.setWelcomeSeen(true)
        prefsManager.setGuestMode(true)
    }

    fun setUiLanguage(lang: UiLanguage) = viewModelScope.launch {
        prefsManager.setUiLanguage(lang.code)
        enqueueOrSyncProfile()
    }

    fun setActiveLearningLang(lang: LearningLanguage) = viewModelScope.launch {
        _vocabFilter.value = VocabFilterState()
        prefsManager.setActiveLearningLang(lang.code)
        if (dao.getLanguageProgress(lang.code) == null) {
            dao.upsertLanguageProgress(LanguageProgressEntity(language = lang.code))
        }
        enqueueOrSyncProfile()
    }

    fun completeOnboardingSetup(
        uiLang: UiLanguage,
        learningLang: LearningLanguage,
        goal: String,
        dailyMinutes: Int
    ) = viewModelScope.launch {
        _vocabFilter.value = VocabFilterState()
        prefsManager.completeOnboarding(uiLang.code, learningLang.code, goal, dailyMinutes)
        if (dao.getLanguageProgress(learningLang.code) == null) {
            dao.upsertLanguageProgress(LanguageProgressEntity(language = learningLang.code))
        }
        enqueueOrSyncProfile()
    }

    fun finishPlacement(level: CefrLevel) = viewModelScope.launch {
        val lang = prefs.value.activeLearningLang
        val existing = dao.getLanguageProgress(lang) ?: LanguageProgressEntity(language = lang)
        val updated = existing.copy(
            currentLevel = level.code,
            highestUnlockedIndex = maxOf(existing.highestUnlockedIndex, level.index),
            placementCompleted = true,
            updatedAtMs = System.currentTimeMillis()
        )
        dao.upsertLanguageProgress(updated)
        enqueueOrSyncLangProgress(updated)
    }

    fun updateSearchFilter(
        query: String? = null,
        cefr: String? = null,
        topic: String? = null,
        letter: String? = null
    ) {
        val cur = _vocabFilter.value
        _vocabFilter.value = cur.copy(
            query = query ?: cur.query,
            cefr = cefr ?: cur.cefr,
            topic = topic ?: cur.topic,
            letter = letter ?: cur.letter,
            page = 0
        )
    }

    fun updateVocabPage(newPage: Int) {
        val cur = _vocabFilter.value
        _vocabFilter.value = cur.copy(page = newPage.coerceAtLeast(0))
    }

    fun setLeaderboardWeekly(weekly: Boolean) {
        _leaderboardWeekly.value = weekly
    }

    fun setDarkMode(pref: DarkModePreference) = viewModelScope.launch {
        prefsManager.setDarkMode(pref)
    }

    fun updateVoiceSettings(
        accent: EnglishAccent? = null,
        gender: VoiceGender? = null,
        preferNeural: Boolean? = null,
        speechRatePercent: Int? = null
    ) = viewModelScope.launch {
        prefsManager.setVoiceSettings(accent, gender, preferNeural, speechRatePercent)
    }

    fun toggleReminder(
        enabled: Boolean,
        title: String,
        body: String,
        useCryingMascot: Boolean = false
    ) = viewModelScope.launch {
        prefsManager.setReminder(enabled)
        if (enabled) {
            ReminderNotificationHelper.showReminderNow(
                appContext,
                title,
                body,
                useCryingMascot = useCryingMascot
            )
        }
    }

    fun updateProfileDetails(displayName: String, avatarUri: Uri?) = viewModelScope.launch {
        var encodedAvatar: String? = null
        if (avatarUri != null) {
            encodedAvatar = withContext(Dispatchers.IO) { encodeThumbnailBase64(avatarUri) }
        }
        prefsManager.updateProfileMeta(
            displayName = displayName.trim().take(60).ifBlank { null },
            avatarBase64 = encodedAvatar
        )
        enqueueOrSyncProfile()
    }

    private fun encodeThumbnailBase64(uri: Uri): String? {
        return try {
            val raw = appContext.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                ?: return null
            val maxDim = 200
            val scale = minOf(maxDim.toFloat() / raw.width, maxDim.toFloat() / raw.height, 1f)
            val w = (raw.width * scale).toInt().coerceAtLeast(1)
            val h = (raw.height * scale).toInt().coerceAtLeast(1)
            val resized = raw.scale(w, h)
            try {
                val out = ByteArrayOutputStream()
                resized.compress(Bitmap.CompressFormat.JPEG, 76, out)
                val bytes = out.toByteArray()
                if (bytes.size > 85_000) {
                    out.reset()
                    resized.compress(Bitmap.CompressFormat.JPEG, 55, out)
                }
                Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            } finally {
                if (resized !== raw) resized.recycle()
                raw.recycle()
            }
        } catch (e: Exception) {
            Log.e("MainViewModel", "Avatar compression failed", e)
            null
        }
    }

    fun recordExerciseAttempt(
        item: ExerciseItem,
        isCorrect: Boolean,
        userAnswer: String,
        responseMs: Long,
        uiLang: UiLanguage
    ) = viewModelScope.launch {
        val lang = prefs.value.activeLearningLang
        val recId = "${lang}_${item.itemId}"
        val existing = dao.getMemoryRecord(recId)
        val weight = when (item.type) {
            com.example.data.content.ExerciseType.SPELLING_INPUT -> TaskDifficultyWeight.SPELLING
            com.example.data.content.ExerciseType.SPEAKING_REPEAT -> TaskDifficultyWeight.SPEAKING
            com.example.data.content.ExerciseType.LISTENING_SELECT -> TaskDifficultyWeight.AUDIO_RECOGNITION
            com.example.data.content.ExerciseType.SENTENCE_ORDER -> TaskDifficultyWeight.CONTEXT_SENTENCE
            com.example.data.content.ExerciseType.GRAMMAR_FILL -> TaskDifficultyWeight.BIDIRECTIONAL
            else -> TaskDifficultyWeight.MULTIPLE_CHOICE
        }
        val updated = MemoryStrengthEngine.recordAttempt(
            existing = existing,
            language = lang,
            itemId = item.itemId,
            itemType = if (item.topic == "grammar") "grammar" else "word",
            displayTitle = item.targetText,
            translationAz = item.explanation(uiLang),
            cefrLevel = item.cefrLevel,
            topic = item.topic,
            isCorrect = isCorrect,
            responseMs = responseMs,
            taskWeight = weight
        ).copy(
            isFavorite = existing?.isFavorite ?: false,
            isDifficult = if (!isCorrect && (existing?.wrongCount ?: 0) >= 1) true else (existing?.isDifficult ?: false),
            exampleSentence = existing?.exampleSentence?.ifBlank { item.audioText } ?: item.audioText
        )
        dao.upsertMemoryRecord(updated)

        // Update independent per-language skill mastery statistics
        val skillKey = item.skillKey()
        val skillId = "${lang}_$skillKey"
        val prevSkill = dao.getSkillStat(skillId) ?: SkillStatEntity(id = skillId, language = lang, skillKey = skillKey)
        dao.upsertSkillStat(
            prevSkill.copy(
                correctCount = prevSkill.correctCount + if (isCorrect) 1 else 0,
                totalCount = prevSkill.totalCount + 1,
                updatedAtMs = System.currentTimeMillis()
            )
        )

        val existingMistake = dao.getMistake("${lang}_${item.itemId}")
        val updatedMistake = com.example.domain.ReviewMasteryEngine.applyAttempt(
            existing = existingMistake,
            language = lang,
            item = item,
            isCorrect = isCorrect,
            userAnswer = userAnswer,
            promptText = item.prompt(uiLang),
            explanationText = item.explanation(uiLang)
        )
        if (updatedMistake != null) {
            dao.upsertMistake(updatedMistake)
            if (!currentUserId.isNullOrBlank() && isOnline.value) {
                cloudRepo.syncMistake(updatedMistake)
            }
        }
        if (!currentUserId.isNullOrBlank() && isOnline.value) {
            cloudRepo.syncMemoryRecord(updated)
        } else {
            dao.enqueueSyncEvent(PendingSyncEntity(eventType = "memory", targetId = recId))
        }
    }

    fun toggleFavoriteWord(recordId: String, favorite: Boolean) = viewModelScope.launch {
        dao.setMemoryFavorite(recordId, favorite)
    }

    fun toggleDifficultWord(recordId: String, difficult: Boolean) = viewModelScope.launch {
        dao.setMemoryDifficult(recordId, difficult)
    }

    fun saveVocabToMemory(vocab: VocabEntity, markFavorite: Boolean = false, markDifficult: Boolean = false) =
        viewModelScope.launch {
            val recId = "${vocab.language}_${vocab.id}"
            val existing = dao.getMemoryRecord(recId)
            val now = System.currentTimeMillis()
            val updated = if (existing != null) {
                existing.copy(
                    isFavorite = if (markFavorite) !existing.isFavorite else existing.isFavorite,
                    isDifficult = if (markDifficult) !existing.isDifficult else existing.isDifficult,
                    exampleSentence = existing.exampleSentence.ifBlank { vocab.exampleSentence }
                )
            } else {
                MemoryRecordEntity(
                    id = recId,
                    language = vocab.language,
                    itemId = vocab.id,
                    itemType = "word",
                    displayTitle = vocab.word,
                    translationAz = vocab.translationAz,
                    cefrLevel = vocab.cefrLevel,
                    topic = vocab.topic,
                    strength = 35,
                    correctCount = 0,
                    wrongCount = 0,
                    streak = 0,
                    avgResponseMs = 0L,
                    nextReviewAtMs = now,
                    lastReviewedAtMs = now,
                    isFavorite = markFavorite,
                    isDifficult = markDifficult,
                    exampleSentence = vocab.exampleSentence
                )
            }
            dao.upsertMemoryRecord(updated)
        }

    fun recordAssessmentResult(
        assessmentId: String,
        cefrLevel: CefrLevel,
        kind: String,
        scorePercent: Int,
        passed: Boolean,
        weakTopics: List<String>
    ) = viewModelScope.launch {
        val lang = prefs.value.activeLearningLang
        dao.upsertAssessmentResult(
            AssessmentResultEntity(
                id = assessmentId,
                language = lang,
                cefrLevel = cefrLevel.code,
                kind = kind,
                scorePercent = scorePercent,
                passed = passed,
                weakTopicsCsv = weakTopics.distinct().joinToString(","),
                completedAtMs = System.currentTimeMillis()
            )
        )
    }

    fun recordSceneWatch(
        sceneId: String,
        chapterId: String = "",
        tasksCompleted: Boolean = false,
        earnedXp: Int = 0
    ) = viewModelScope.launch {
        val lang = prefs.value.activeLearningLang
        val key = "${lang}_$sceneId"
        val prev = dao.getSceneWatch(key)
        dao.upsertSceneWatch(
            SceneWatchEntity(
                id = key,
                sceneId = sceneId,
                language = lang,
                chapterId = chapterId.ifBlank { prev?.chapterId.orEmpty() },
                watchCount = (prev?.watchCount ?: 0) + 1,
                tasksCompleted = tasksCompleted || (prev?.tasksCompleted == true),
                lastWatchedAtMs = System.currentTimeMillis()
            )
        )
        if (earnedXp > 0) {
            val todayIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            prefsManager.recordXpAndStreak(earnedXp, todayIso, System.currentTimeMillis())
        }
    }

    suspend fun lookupWordInDictionary(lang: LearningLanguage, rawWord: String): VocabEntity? {
        val cleaned = rawWord.trim().trim('.', ',', '?', '!', '"', '\'', '«', '»', ';', ':')
        if (cleaned.isBlank()) return null
        return dao.findVocabExact(lang.code, cleaned)
    }

    suspend fun loadWordsForTopic(
        topic: String,
        cefr: String,
        letter: String = "ALL",
        limit: Int = 60
    ): List<VocabEntity> = withContext(Dispatchers.IO) {
        val lang = prefs.value.activeLearningLang
        val (lUp, lLow) = if (letter == "ALL" || letter.isBlank()) "ALL" to "ALL"
        else letter.uppercase(Locale.ROOT) to letter.lowercase(Locale.ROOT)
        if (topic == "ALL") {
            dao.getVocabForTopic(lang, "ALL", cefr, lUp, lLow, limit)
        } else {
            val aliases = com.example.ui.screens.TopicCatalogMeta.dbTopicAliasesFor(topic)
            dao.getVocabForTopics(lang, aliases, cefr, lUp, lLow, limit)
        }
    }

    suspend fun loadWordsForTopicAliases(
        aliases: List<String>,
        cefr: String,
        limit: Int = 16
    ): List<VocabEntity> = withContext(Dispatchers.IO) {
        if (aliases.isEmpty()) return@withContext emptyList()
        val lang = prefs.value.activeLearningLang
        dao.getVocabForTopics(lang, aliases, cefr, "ALL", "ALL", limit)
    }

    fun recordTopicGameModeProgress(
        sessionKey: String,
        modeId: String,
        progressValue: Float,
        earnedXp: Int = 15
    ) = viewModelScope.launch {
        val cur = _topicGameProgress.value.toMutableMap()
        val perMode = (cur[sessionKey] ?: emptyMap()).toMutableMap()
        perMode[modeId] = maxOf(perMode[modeId] ?: 0f, progressValue.coerceIn(0f, 1f))
        cur[sessionKey] = perMode
        _topicGameProgress.value = cur
        if (earnedXp > 0) {
            val todayIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            prefsManager.recordXpAndStreak(earnedXp, todayIso, System.currentTimeMillis())
        }
    }

    fun saveSceneWordToMemory(
        word: String,
        translationAz: String,
        cefrLevel: String,
        topic: String,
        exampleSentence: String
    ) = viewModelScope.launch {
        val lang = prefs.value.activeLearningLang
        val cleaned = word.trim().lowercase(Locale.ROOT)
        if (cleaned.isBlank()) return@launch
        val recId = "${lang}_scene_$cleaned"
        val existing = dao.getMemoryRecord(recId)
        val now = System.currentTimeMillis()
        val updated = existing?.copy(
            isFavorite = true,
            exampleSentence = existing.exampleSentence.ifBlank { exampleSentence }
        ) ?: MemoryRecordEntity(
            id = recId,
            language = lang,
            itemId = "scene_$cleaned",
            itemType = "word",
            displayTitle = word.trim(),
            translationAz = translationAz.ifBlank { word.trim() },
            cefrLevel = cefrLevel,
            topic = topic,
            strength = 40,
            correctCount = 1,
            wrongCount = 0,
            streak = 1,
            avgResponseMs = 0L,
            nextReviewAtMs = now + 24 * 60 * 60 * 1000L,
            lastReviewedAtMs = now,
            isFavorite = true,
            isDifficult = false,
            exampleSentence = exampleSentence
        )
        dao.upsertMemoryRecord(updated)
        postMessage("\"$word\" yaddaş bazasına (SRS) əlavə edildi!")
    }

    fun rateFlashcard(record: MemoryRecordEntity, rating: FlashcardRating) = viewModelScope.launch {
        val updated = MemoryStrengthEngine.applyFlashcardRating(record, rating).copy(
            isFavorite = record.isFavorite,
            isDifficult = if (rating == FlashcardRating.AGAIN) true else record.isDifficult,
            exampleSentence = record.exampleSentence
        )
        dao.upsertMemoryRecord(updated)
        if (!currentUserId.isNullOrBlank() && isOnline.value) {
            cloudRepo.syncMemoryRecord(updated)
        } else {
            dao.enqueueSyncEvent(PendingSyncEntity(eventType = "memory", targetId = updated.id))
        }
    }

    fun completeLessonOrExam(
        lessonId: String?,
        earnedXp: Int,
        scorePercent: Int,
        isExam: Boolean,
        examCefrLevel: CefrLevel? = null,
        isChapterTest: Boolean = false
    ) = viewModelScope.launch {
        val lang = prefs.value.activeLearningLang
        val todayIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        prefsManager.recordXpAndStreak(earnedXp, todayIso, System.currentTimeMillis())

        val cur = dao.getLanguageProgress(lang) ?: LanguageProgressEntity(language = lang)
        val completedSet = cur.completedLessonIdsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        val passedChapterTest = !isChapterTest || scorePercent >= CurriculumCatalog.CHAPTER_TEST_PASS_PERCENT
        if (!lessonId.isNullOrBlank() && passedChapterTest) {
            completedSet.add(lessonId)
        }

        val passedSet = cur.passedExamLevelsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        var nextHighest = cur.highestUnlockedIndex
        var nextCurrent = cur.currentLevel
        if (isExam && examCefrLevel != null && scorePercent >= CurriculumCatalog.CEFR_ADVANCEMENT_EXAM_PASS_PERCENT) {
            passedSet.add(examCefrLevel.code)
            if (examCefrLevel.index >= cur.highestUnlockedIndex && cur.highestUnlockedIndex < 5) {
                nextHighest = cur.highestUnlockedIndex + 1
                nextCurrent = CefrLevel.fromIndex(nextHighest).code
                prefsManager.awardBadge("cefr_${examCefrLevel.code.lowercase()}")
            }
        }
        if (completedSet.size == 1) prefsManager.awardBadge("first_lesson")

        val updatedProgress = cur.copy(
            currentLevel = nextCurrent,
            highestUnlockedIndex = nextHighest,
            placementCompleted = true,
            completedLessonIdsCsv = completedSet.joinToString(","),
            passedExamLevelsCsv = passedSet.joinToString(","),
            lastExamScore = if (isExam) scorePercent else cur.lastExamScore,
            xp = cur.xp + earnedXp,
            wordsLearned = cur.wordsLearned + maxOf(3, earnedXp / 5),
            updatedAtMs = System.currentTimeMillis()
        )
        dao.upsertLanguageProgress(updatedProgress)
        enqueueOrSyncProfile()
        enqueueOrSyncLangProgress(updatedProgress)
    }

    fun claimReward(rewardId: String, bonusXp: Int, bonusFreeze: Int = 0) = viewModelScope.launch {
        prefsManager.claimReward(rewardId, bonusXp, bonusFreeze)
        enqueueOrSyncProfile()
    }

    suspend fun getQuizQuestions(mode: String, cefr: CefrLevel, uiLang: UiLanguage): List<ExerciseItem> {
        val lang = LearningLanguage.fromCode(prefs.value.activeLearningLang)
        return withContext(Dispatchers.IO) {
            val progress = dao.getLanguageProgress(lang.code) ?: LanguageProgressEntity(language = lang.code)
            val memoryRecords = dao.getAllMemoryRecordsOnce().filter { it.language == lang.code }
            val mistakes = dao.getAllOpenMistakesOnce().filter { it.language == lang.code }
            CurriculumCatalog.buildScopedQuiz(
                lang = lang,
                uiLang = uiLang,
                mode = mode,
                selectedCefr = cefr,
                progress = progress,
                memoryRecords = memoryRecords,
                openMistakes = mistakes
            )
        }
    }

    // --- Offline Modules ---
    fun startDownload(moduleId: String) = viewModelScope.launch {
        offlinePackManager.startOrResumeDownload(moduleId)
        refreshStorageStats()
    }

    fun pauseDownload(moduleId: String) = viewModelScope.launch {
        offlinePackManager.pauseDownload(moduleId)
    }

    fun cancelDownload(moduleId: String) = viewModelScope.launch {
        offlinePackManager.cancelDownload(moduleId)
        refreshStorageStats()
    }

    fun deleteModule(moduleId: String) = viewModelScope.launch {
        offlinePackManager.deleteModule(moduleId)
        refreshStorageStats()
    }

    fun installAllVocabForActiveLanguage() = viewModelScope.launch {
        if (_isInstallingFullVocab.value) return@launch
        _isInstallingFullVocab.value = true
        try {
            val lang = prefs.value.activeLearningLang
            offlinePackManager.installAllModulesForLanguage(lang)
            refreshStorageStats()
            val total = withContext(Dispatchers.IO) { dao.countVocab(lang) }
            _statusMessage.value = "${lang.uppercase()}: $total"
        } finally {
            _isInstallingFullVocab.value = false
        }
    }

    fun downloadLevelBundle(cefr: CefrLevel) = viewModelScope.launch {
        if (_downloadingLevel.value != null) return@launch
        val lang = prefs.value.activeLearningLang
        _downloadingLevel.value = "${lang}_${cefr.code}"
        try {
            offlinePackManager.downloadLevelBundle(lang, cefr.code)
            refreshStorageStats()
            _statusMessage.value = "${cefr.code} (${lang.uppercase()}) oflayn yükləndi"
        } finally {
            _downloadingLevel.value = null
        }
    }

    fun downloadChapterBundle(cefr: CefrLevel, chapterId: String, chapterTitle: String, lessonCount: Int) = viewModelScope.launch {
        val lang = prefs.value.activeLearningLang
        offlinePackManager.downloadChapterBundle(lang, cefr.code, chapterId, chapterTitle, lessonCount)
        refreshStorageStats()
        _statusMessage.value = "$chapterTitle oflayn yükləndi"
    }

    fun refreshStorageStats() {
        _storageStats.value = NetworkAndStorageUtils.getStorageStats(appContext)
    }

    fun syncPendingNow() = viewModelScope.launch {
        if (currentUserId.isNullOrBlank() || !isOnline.value) return@launch
        val count = cloudRepo.flushPendingQueue(dao, prefs.value)
        cloudRepo.syncProfileOnly(prefs.value)
        _statusMessage.value = "Synced ($count)"
    }

    fun deleteAccount(activity: Activity?, onSuccess: () -> Unit = {}) = viewModelScope.launch {
        if (_isDeletingAccount.value) return@launch
        _isDeletingAccount.value = true
        try {
            if (!currentUserId.isNullOrBlank()) {
                val res = AuthManager.deleteAuthenticatedAccount(activity) { uid ->
                    cloudRepo.deleteAllUserCloudData(uid).getOrThrow()
                }
                if (res.isFailure) {
                    _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Account deletion failed"
                    return@launch
                }
            }
            withContext(Dispatchers.IO) {
                dao.clearLanguageProgress()
                dao.clearMemoryRecords()
                dao.clearMistakes()
                dao.clearSkillStats()
                dao.clearAssessmentResults()
                dao.clearSceneWatchHistory()
                dao.clearAllSyncEvents()
            }
            prefsManager.resetAll()
            onSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _statusMessage.value = e.localizedMessage ?: "Account deletion failed"
        } finally {
            _isDeletingAccount.value = false
        }
    }

    // --- Admin CRUD ---
    fun saveAdminModule(doc: AdminModuleDoc) = viewModelScope.launch {
        val res = cloudRepo.saveAdminModule(doc)
        _statusMessage.value = if (res.isSuccess) "Module saved" else (res.exceptionOrNull()?.localizedMessage ?: "Error")
    }

    fun deleteAdminModule(moduleId: String) = viewModelScope.launch {
        val res = cloudRepo.deleteAdminModule(moduleId)
        _statusMessage.value = if (res.isSuccess) "Module deleted" else (res.exceptionOrNull()?.localizedMessage ?: "Error")
    }

    fun saveAdminVocab(doc: AdminVocabDoc) = viewModelScope.launch {
        val res = cloudRepo.saveAdminVocab(doc)
        if (res.isSuccess) {
            dao.insertVocabBatch(
                listOf(
                    VocabEntity(
                        id = doc.wordId,
                        language = doc.language,
                        moduleId = "admin_custom",
                        word = doc.word,
                        cefrLevel = doc.cefrLevel,
                        topic = doc.topic,
                        partOfSpeech = doc.partOfSpeech,
                        ipa = doc.ipa,
                        translationAz = doc.translationAz,
                        translationEn = doc.translationEn,
                        translationRu = doc.translationRu,
                        translationDe = doc.translationDe,
                        exampleSentence = doc.exampleSentence,
                        exampleTranslationAz = doc.exampleTranslationAz,
                        synonyms = doc.synonyms,
                        antonyms = doc.antonyms,
                        forms = "",
                        usageNote = doc.usageNote
                    )
                )
            )
        }
        _statusMessage.value = if (res.isSuccess) "Word saved" else (res.exceptionOrNull()?.localizedMessage ?: "Error")
    }

    fun deleteAdminVocab(wordId: String) = viewModelScope.launch {
        val res = cloudRepo.deleteAdminVocab(wordId)
        if (res.isSuccess) dao.deleteVocabById(wordId)
        _statusMessage.value = if (res.isSuccess) "Word deleted" else (res.exceptionOrNull()?.localizedMessage ?: "Error")
    }

    fun saveAdminVideo(doc: AdminVideoDoc) = viewModelScope.launch {
        val res = cloudRepo.saveAdminVideo(doc)
        _statusMessage.value = if (res.isSuccess) "Video saved" else (res.exceptionOrNull()?.localizedMessage ?: "Error")
    }

    fun deleteAdminVideo(videoId: String) = viewModelScope.launch {
        val res = cloudRepo.deleteAdminVideo(videoId)
        _statusMessage.value = if (res.isSuccess) "Video deleted" else (res.exceptionOrNull()?.localizedMessage ?: "Error")
    }

    private suspend fun enqueueOrSyncProfile() {
        val p = prefs.value
        if (!currentUserId.isNullOrBlank() && isOnline.value) {
            val res = cloudRepo.syncProfileOnly(p)
            if (res.isFailure) {
                dao.enqueueSyncEvent(PendingSyncEntity(eventType = "profile", targetId = "user"))
            }
        } else if (!currentUserId.isNullOrBlank()) {
            dao.enqueueSyncEvent(PendingSyncEntity(eventType = "profile", targetId = "user"))
        }
    }

    private suspend fun enqueueOrSyncLangProgress(lp: LanguageProgressEntity) {
        if (!currentUserId.isNullOrBlank() && isOnline.value) {
            val res = cloudRepo.syncLanguageProgress(lp)
            if (res.isFailure) {
                dao.enqueueSyncEvent(PendingSyncEntity(eventType = "lang_progress", targetId = lp.language))
            }
        } else if (!currentUserId.isNullOrBlank()) {
            dao.enqueueSyncEvent(PendingSyncEntity(eventType = "lang_progress", targetId = lp.language))
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioManager.release()
    }

    class Factory(
        private val context: Context,
        private val userId: String?
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(context.applicationContext, userId) as T
        }
    }
}
