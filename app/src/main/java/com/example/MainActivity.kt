package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.configureAppCheck
import com.example.core.isFirebaseConfigured
import com.example.data.content.CheckpointInfo
import com.example.data.content.CurriculumCatalog
import com.example.data.content.CurriculumChapter
import com.example.data.content.CurriculumLesson
import com.example.data.content.ExerciseItem
import com.example.data.content.LessonBriefing
import com.example.data.content.MovieSceneItem
import com.example.data.local.DarkModePreference
import com.example.data.remote.AuthManager
import com.example.domain.MatchedSceneResult
import com.example.i18n.CefrLevel
import com.example.i18n.LearningLanguage
import com.example.i18n.StringsProvider
import com.example.i18n.UiLanguage
import com.example.ui.screens.AdminPanelOverlay
import com.example.ui.screens.AuthSignInScreen
import com.example.ui.screens.ChapterAiChatOverlay
import com.example.ui.screens.CompeteTabScreen
import com.example.ui.screens.EwaScenePlayerOverlay
import com.example.ui.screens.GoalAndLangSetupScreen
import com.example.ui.screens.GrammarRuleStudyOverlay
import com.example.ui.screens.InteractiveTopicGameOverlay
import com.example.ui.screens.LearnTabScreen
import com.example.ui.screens.LearnTopHeaderHud
import com.example.ui.screens.LessonExercisePlayer
import com.example.ui.screens.OfflineManagerOverlay
import com.example.ui.screens.PlacementOrZeroScreen
import com.example.ui.screens.PracticeTabScreen
import com.example.ui.screens.ProfileTabScreen
import com.example.ui.screens.SentenceGameMode
import com.example.ui.screens.SentenceGamePlayerOverlay
import com.example.ui.screens.SleekVocabFlashcardOverlay
import com.example.ui.screens.StackedMatchPairsOverlay
import com.example.ui.screens.TopicCatalogMeta
import com.example.ui.screens.TopicExerciseBuilder
import com.example.ui.screens.TopicGameMode
import com.example.ui.screens.TopicGamePickerOverlay
import com.example.ui.screens.TopicGameSession
import com.example.ui.screens.TopicStudyItem
import com.example.ui.screens.VocabularyMemoryScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.BulbulTheme
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.PracticeAiViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

private data class ActiveExerciseSession(
    val title: String,
    val exercises: List<ExerciseItem>,
    val lessonId: String? = null,
    val briefing: LessonBriefing? = null,
    val checkpointInfo: CheckpointInfo? = null,
    val cefrLevel: CefrLevel? = null,
    val isPlacement: Boolean = false,
    val isCefrExam: Boolean = false,
    val examCefrLevel: CefrLevel? = null,
    val isSpeedQuiz: Boolean = false,
    val isExamMode: Boolean = false,
    val isChapterTest: Boolean = false,
    val questionTimeSeconds: Int = 10,
    val topicSessionKey: String? = null,
    val topicModeId: String? = null
)

private data class ActiveMovieSceneSession(
    val scene: MovieSceneItem,
    val alternatives: List<MatchedSceneResult>,
    val matchedWords: List<String>,
    val chapterId: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Phase 1: Configure App Check BEFORE setContent, ViewModels, or Firebase operations
        configureAppCheck(this, intent)
        super.onCreate(savedInstanceState)
        CurriculumCatalog.init(this)
        com.example.ui.components.WordVisualPackManager.ensureExtractedAsync(this)
        enableEdgeToEdge()
        setContent {
            BulbulRootApp()
        }
    }
}

@Composable
fun BulbulRootApp() {
    val context = LocalContext.current
    val firebaseReady = remember { isFirebaseConfigured(context) }
    var currentUser by remember {
        mutableStateOf(
            if (firebaseReady) runCatching { Firebase.auth.currentUser }.getOrNull() else null
        )
    }

    DisposableEffect(firebaseReady) {
        if (!firebaseReady) return@DisposableEffect onDispose {}
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        val authInstance = runCatching { Firebase.auth }.getOrNull()
            ?: return@DisposableEffect onDispose {}
        authInstance.addAuthStateListener(listener)
        onDispose { authInstance.removeAuthStateListener(listener) }
    }

    LaunchedEffect(firebaseReady) {
        if (firebaseReady && runCatching { Firebase.auth.currentUser }.getOrNull() == null) {
            AuthManager.attemptSilentSignIn(context)
        }
    }

    val uid = currentUser?.uid
    val scopeKey = uid ?: "guest"

    key(scopeKey) {
        val mainViewModel: MainViewModel = viewModel(
            key = scopeKey,
            factory = MainViewModel.Factory(context, uid)
        )
        val aiViewModel: PracticeAiViewModel = viewModel(key = "ai_$scopeKey")
        BulbulAppShell(
            currentUserId = uid,
            vm = mainViewModel,
            aiVm = aiViewModel
        )
    }
}

@Composable
private fun BulbulAppShell(
    currentUserId: String?,
    vm: MainViewModel,
    aiVm: PracticeAiViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val progress by vm.activeLanguageProgress.collectAsStateWithLifecycle()
    val allProgress by vm.allLanguageProgress.collectAsStateWithLifecycle()
    val isAdmin by vm.isAdmin.collectAsStateWithLifecycle()
    val isOnline by vm.isOnline.collectAsStateWithLifecycle()
    val modules by vm.modules.collectAsStateWithLifecycle()
    val storageStats by vm.storageStats.collectAsStateWithLifecycle()
    val pendingSyncCount by vm.pendingSyncCount.collectAsStateWithLifecycle()
    val vocabCount by vm.activeVocabCount.collectAsStateWithLifecycle()
    val vocabResults by vm.searchVocabResults.collectAsStateWithLifecycle()
    val vocabFilter by vm.vocabFilter.collectAsStateWithLifecycle()
    val memoryRecords by vm.memoryRecords.collectAsStateWithLifecycle()
    val memoryAnalytics by vm.memoryAnalytics.collectAsStateWithLifecycle()
    val openMistakes by vm.openMistakes.collectAsStateWithLifecycle()
    val skillStats by vm.skillStats.collectAsStateWithLifecycle()
    val assessmentResults by vm.assessmentResults.collectAsStateWithLifecycle()
    val sceneWatchHistory by vm.sceneWatchHistory.collectAsStateWithLifecycle()
    val leaderboardWeekly by vm.leaderboardWeekly.collectAsStateWithLifecycle()
    val leaderboardEntries by vm.leaderboardEntries.collectAsStateWithLifecycle()
    val adminModules by vm.adminModules.collectAsStateWithLifecycle()
    val adminVocab by vm.adminVocab.collectAsStateWithLifecycle()
    val adminVideos by vm.adminVideos.collectAsStateWithLifecycle()
    val statusMessage by vm.statusMessage.collectAsStateWithLifecycle()
    val downloadError by vm.offlinePackManager.downloadError.collectAsStateWithLifecycle()
    val isDeletingAccount by vm.isDeletingAccount.collectAsStateWithLifecycle()
    val isInstallingFullVocab by vm.isInstallingFullVocab.collectAsStateWithLifecycle()
    val vocabFilteredCount by vm.vocabFilteredCount.collectAsStateWithLifecycle()
    val downloadingLevel by vm.downloadingLevel.collectAsStateWithLifecycle()
    val topicLevelCounts by vm.topicLevelCounts.collectAsStateWithLifecycle()
    val levelWordCounts by vm.levelWordCounts.collectAsStateWithLifecycle()
    val topicGameProgress by vm.topicGameProgress.collectAsStateWithLifecycle()
    val audioStatus by vm.audioManager.audioStatus.collectAsStateWithLifecycle()

    val uiLanguage = UiLanguage.fromCode(prefs.uiLanguage)
    val learningLanguage = LearningLanguage.fromCode(prefs.activeLearningLang)
    val strings = remember(uiLanguage) { StringsProvider.forLanguage(uiLanguage) }

    val darkTheme = when (prefs.darkModePref) {
        DarkModePreference.SYSTEM -> isSystemInDarkTheme()
        DarkModePreference.LIGHT -> false
        DarkModePreference.DARK -> true
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var activeSession by remember { mutableStateOf<ActiveExerciseSession?>(null) }
    var activeChapterAiChat by remember { mutableStateOf<Pair<CurriculumChapter, CurriculumLesson>?>(null) }
    var activeMovieScene by remember { mutableStateOf<ActiveMovieSceneSession?>(null) }
    var activeTopicPicker by remember { mutableStateOf<TopicGameSession?>(null) }
    var activeTopicFlashcards by remember { mutableStateOf<TopicGameSession?>(null) }
    var activeTopicMatchGame by remember { mutableStateOf<TopicGameSession?>(null) }
    var activeInteractiveGame by remember { mutableStateOf<Pair<TopicGameSession, TopicGameMode>?>(null) }
    var activeSentenceGame by remember { mutableStateOf<Pair<SentenceGameMode, CefrLevel>?>(null) }
    var activeCrossword by remember { mutableStateOf<Pair<CefrLevel, TopicGameSession?>?>(null) }
    var activeGrammarStudy by remember { mutableStateOf<Pair<com.example.data.content.GrammarRuleLesson, String?>?>(null) }
    var showOfflineManager by remember { mutableStateOf(false) }
    var showAdminPanel by remember { mutableStateOf(false) }
    var showCoursesHub by remember { mutableStateOf(false) }
    var cryingDialogDismissedDate by remember { mutableStateOf("") }
    var streakNotifSentDate by remember { mutableStateOf("") }

    val todayIso = remember {
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
    }
    val isStreakAtRisk = prefs.streak > 0 &&
        prefs.lastStudyDate.isNotBlank() &&
        prefs.lastStudyDate != todayIso
    val showCryingStreakDialog = isStreakAtRisk &&
        cryingDialogDismissedDate != todayIso &&
        prefs.onboardingCompleted &&
        progress.placementCompleted &&
        selectedTab == 0 &&
        activeSession == null &&
        activeMovieScene == null &&
        activeChapterAiChat == null &&
        activeTopicPicker == null &&
        activeTopicFlashcards == null &&
        activeTopicMatchGame == null &&
        activeInteractiveGame == null &&
        activeSentenceGame == null &&
        activeCrossword == null &&
        activeGrammarStudy == null &&
        !showOfflineManager &&
        !showAdminPanel &&
        !showCoursesHub

    LaunchedEffect(isStreakAtRisk, prefs.reminderEnabled, todayIso, uiLanguage) {
        if (isStreakAtRisk && prefs.reminderEnabled && streakNotifSentDate != todayIso) {
            val copy = com.example.ui.components.streakWarningCopy(uiLanguage, prefs.streak)
            com.example.core.ReminderNotificationHelper.showCryingStreakReminder(
                context = context,
                title = copy.notifTitle,
                body = copy.notifBody
            )
            streakNotifSentDate = todayIso
        }
    }

    LaunchedEffect(prefs.streak, prefs.lastStudyDate, prefs.uiLanguage, todayIso) {
        com.example.widget.BulbulStreakWidgetProvider.updateAll(context)
    }

    LaunchedEffect(learningLanguage) {
        activeSession = null
        activeChapterAiChat = null
        activeMovieScene = null
        activeTopicPicker = null
        activeTopicFlashcards = null
        activeTopicMatchGame = null
        activeInteractiveGame = null
        activeSentenceGame = null
        activeCrossword = null
        activeGrammarStudy = null
        aiVm.resetForLanguageChange()
    }

    LaunchedEffect(statusMessage, downloadError, audioStatus.errorMessage, audioStatus.activeSource) {
        val audioErr = audioStatus.errorMessage.takeIf { audioStatus.activeSource == com.example.core.AudioSourceKind.ERROR }
        val msg = when {
            downloadError == "NO_INTERNET" -> strings.internetRequiredMsg
            !downloadError.isNullOrBlank() -> downloadError
            !audioErr.isNullOrBlank() -> audioErr
            !statusMessage.isNullOrBlank() -> statusMessage
            else -> null
        }
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            if (!audioErr.isNullOrBlank() && msg == audioErr) {
                vm.audioManager.clearAudioError()
            } else {
                vm.clearStatusMessage()
            }
        }
    }

    val sceneSess = activeMovieScene
    val chatPair = activeChapterAiChat
    val sess = activeSession
    val flashSess = activeTopicFlashcards
    val matchSess = activeTopicMatchGame
    val interactivePair = activeInteractiveGame
    val sentenceGamePair = activeSentenceGame
    val grammarStudyPair = activeGrammarStudy
    val pickerSess = activeTopicPicker

    BulbulTheme(darkTheme = darkTheme) {
        when {
            !prefs.welcomeSeen -> {
                WelcomeScreen(
                    strings = strings,
                    uiLanguage = uiLanguage,
                    learningLanguage = learningLanguage,
                    onSelectUiLang = { vm.setUiLanguage(it) },
                    onSelectLearningLang = { vm.setActiveLearningLang(it) },
                    onContinue = { vm.markWelcomeSeen() }
                )
            }

            currentUserId == null && !prefs.isGuestMode -> {
                AuthSignInScreen(
                    strings = strings,
                    onSignedIn = { vm.markWelcomeSeen() },
                    onSkipGuest = { vm.enterGuestMode() }
                )
            }

            !prefs.onboardingCompleted -> {
                GoalAndLangSetupScreen(
                    strings = strings,
                    currentUiLang = uiLanguage,
                    currentLearningLang = learningLanguage,
                    onUiLangChanged = { vm.setUiLanguage(it) },
                    onCompleted = { learnLang, goal, mins ->
                        vm.completeOnboardingSetup(uiLanguage, learnLang, goal, mins)
                    }
                )
            }

            !progress.placementCompleted && activeSession == null -> {
                PlacementOrZeroScreen(
                    strings = strings,
                    uiLanguage = uiLanguage,
                    learningLanguage = learningLanguage,
                    onSpeak = { txt, rate -> vm.audioManager.speak(txt, learningLanguage, rate) },
                    onStartPlacementTest = {
                        activeSession = ActiveExerciseSession(
                            title = strings.takePlacementTest,
                            exercises = CurriculumCatalog.buildPlacementQuestions(learningLanguage),
                            isPlacement = true
                        )
                    },
                    onStartFromZero = { vm.finishPlacement(CefrLevel.A1) }
                )
            }

            flashSess != null -> {
                SleekVocabFlashcardOverlay(
                    session = flashSess,
                    learningLanguage = learningLanguage,
                    audioManager = vm.audioManager,
                    onSaveFavorite = { studyItem ->
                        vm.saveSceneWordToMemory(
                            word = studyItem.targetText,
                            translationAz = studyItem.translationAz,
                            cefrLevel = studyItem.cefrLevel,
                            topic = studyItem.topic,
                            exampleSentence = studyItem.exampleSentence
                        )
                    },
                    onCompleted = { learnedCount ->
                        val l = com.example.i18n.UiLocalizer.labels(uiLanguage)
                        vm.recordTopicGameModeProgress(flashSess.sessionKey, TopicGameMode.FLASHCARDS.id, 1f, 20)
                        vm.postMessage("${l.vocabularyComplete} +20 XP ($learnedCount ${l.wordSingular})")
                        activeTopicFlashcards = null
                    },
                    onClose = { activeTopicFlashcards = null },
                    uiLanguage = uiLanguage
                )
            }

            matchSess != null -> {
                StackedMatchPairsOverlay(
                    session = matchSess,
                    learningLanguage = learningLanguage,
                    audioManager = vm.audioManager,
                    onCompleted = { correct, total ->
                        val l = com.example.i18n.UiLocalizer.labels(uiLanguage)
                        val ratio = if (total > 0) (correct.toFloat() / total.toFloat()).coerceIn(0.4f, 1f) else 1f
                        vm.recordTopicGameModeProgress(matchSess.sessionKey, TopicGameMode.MATCH_PAIRS.id, ratio, 20)
                        vm.postMessage("${l.matchingComplete}: $correct/$total (+20 XP)")
                        activeTopicMatchGame = null
                    },
                    onClose = { activeTopicMatchGame = null },
                    uiLanguage = uiLanguage
                )
            }

            interactivePair != null -> {
                val (iSess, iMode) = interactivePair
                InteractiveTopicGameOverlay(
                    session = iSess,
                    mode = iMode,
                    learningLanguage = learningLanguage,
                    audioManager = vm.audioManager,
                    onRecordAttempt = { studyItem, ok, userAnswer ->
                        val exItem = ExerciseItem(
                            id = "${iSess.sessionKey}_${iMode.id}_${studyItem.id}",
                            type = when (iMode) {
                                TopicGameMode.LISTEN_SELECT -> com.example.data.content.ExerciseType.LISTENING_SELECT
                                TopicGameMode.COMPLETE_WORD -> com.example.data.content.ExerciseType.SPELLING_INPUT
                                TopicGameMode.LISTEN_WRITE -> com.example.data.content.ExerciseType.DICTATION
                                else -> com.example.data.content.ExerciseType.MULTIPLE_CHOICE
                            },
                            itemId = studyItem.id,
                            promptMap = com.example.i18n.UiLocalizer.allUiMap(studyItem.translationAz),
                            targetText = studyItem.targetText,
                            audioText = studyItem.targetText,
                            options = emptyList(),
                            correctAnswer = studyItem.targetText,
                            explanationMap = com.example.i18n.UiLocalizer.allUiMap("${studyItem.targetText} — ${studyItem.translationAz}"),
                            topic = studyItem.topic,
                            cefrLevel = studyItem.cefrLevel
                        )
                        vm.recordExerciseAttempt(exItem, ok, userAnswer, 0L, uiLanguage)
                    },
                    onCompleted = { correct, total ->
                        val ratio = if (total == 0) 1f else (correct.toFloat() / total.toFloat()).coerceIn(0.3f, 1f)
                        vm.recordTopicGameModeProgress(iSess.sessionKey, iMode.id, ratio, 20)
                        vm.postMessage("${iMode.title(uiLanguage)}: $correct/$total (+20 XP)")
                        activeInteractiveGame = null
                    },
                    onClose = { activeInteractiveGame = null },
                    uiLanguage = uiLanguage
                )
            }

            activeCrossword != null -> {
                val (cwCefr, cwSess) = activeCrossword!!
                com.example.ui.screens.CrosswordGameOverlay(
                    cefr = cwCefr,
                    uiLanguage = uiLanguage,
                    learningLanguage = learningLanguage,
                    audioManager = vm.audioManager,
                    topicItems = cwSess?.words.orEmpty(),
                    isChapterScoped = cwSess != null,
                    onCompleted = { solved, total, xp ->
                        val ratio = if (total == 0) 1f else (solved.toFloat() / total.toFloat()).coerceIn(0.4f, 1f)
                        val sessionKey = cwSess?.sessionKey ?: "sentence_games_${learningLanguage.code}"
                        vm.recordTopicGameModeProgress(sessionKey, TopicGameMode.CROSSWORD.id, ratio, xp)
                        vm.postMessage("${com.example.i18n.UiLocalizer.gameModeTitle("crossword", uiLanguage)}: $solved/$total (+$xp XP)")
                        activeCrossword = null
                    },
                    onClose = { activeCrossword = null }
                )
            }

            sentenceGamePair != null -> {
                val (sMode, sCefr) = sentenceGamePair
                if (sMode == SentenceGameMode.CROSSWORD) {
                    LaunchedEffect(sMode, sCefr) {
                        activeCrossword = sCefr to null
                        activeSentenceGame = null
                    }
                } else {
                    SentenceGamePlayerOverlay(
                        mode = sMode,
                        cefr = sCefr,
                        uiLanguage = uiLanguage,
                        learningLanguage = learningLanguage,
                        audioManager = vm.audioManager,
                        onCompleted = { correct, total, xp ->
                            val ratio = if (total == 0) 1f else (correct.toFloat() / total.toFloat()).coerceIn(0.3f, 1f)
                            val awardedXp = xp.coerceAtLeast(15)
                            vm.recordTopicGameModeProgress("sentence_games_${learningLanguage.code}", sMode.id, ratio, awardedXp)
                            vm.postMessage("${sMode.title(uiLanguage)}: $correct/$total (+$awardedXp XP)")
                            activeSentenceGame = null
                        },
                        onClose = { activeSentenceGame = null }
                    )
                }
            }

            grammarStudyPair != null -> {
                val (rule, hubKey) = grammarStudyPair
                GrammarRuleStudyOverlay(
                    rule = rule,
                    uiLanguage = uiLanguage,
                    learningLanguage = learningLanguage,
                    audioManager = vm.audioManager,
                    onStartDrills = {
                        if (hubKey != null) {
                            vm.recordTopicGameModeProgress(hubKey, TopicGameMode.GRAMMAR.id, 0.5f, 10)
                        }
                        activeGrammarStudy = null
                        activeSession = ActiveExerciseSession(
                            title = rule.title(uiLanguage),
                            exercises = rule.drills,
                            cefrLevel = rule.cefrLevel,
                            topicSessionKey = hubKey,
                            topicModeId = if (hubKey != null) TopicGameMode.GRAMMAR.id else null
                        )
                    },
                    onClose = {
                        if (hubKey != null) {
                            vm.recordTopicGameModeProgress(hubKey, TopicGameMode.GRAMMAR.id, 0.35f, 5)
                        }
                        activeGrammarStudy = null
                    }
                )
            }

            sceneSess != null -> {
                EwaScenePlayerOverlay(
                    initialScene = sceneSess.scene,
                    alternatives = sceneSess.alternatives,
                    matchedWords = sceneSess.matchedWords,
                    chapterId = sceneSess.chapterId,
                    isOnline = isOnline,
                    learningLanguage = learningLanguage,
                    uiLanguage = uiLanguage,
                    audioManager = vm.audioManager,
                    aiViewModel = aiVm,
                    onLookupWord = { lang, raw -> vm.lookupWordInDictionary(lang, raw) },
                    onSaveWordToMemory = { word, az, cefr, topic, ex ->
                        vm.saveSceneWordToMemory(word, az, cefr, topic, ex)
                    },
                    onSceneWatched = { sId, chId, done, xp ->
                        vm.recordSceneWatch(sId, chId, done, xp)
                        pickerSess?.let { p ->
                            if (p.chapter?.id == chId) {
                                vm.recordTopicGameModeProgress(p.sessionKey, TopicGameMode.VIDEO_SCENE.id, if (done) 1f else 0.5f, 0)
                            }
                        }
                    },
                    onShowToast = { vm.postMessage(it) },
                    onClose = { activeMovieScene = null }
                )
            }

            chatPair != null -> {
                val (chap, subLesson) = chatPair
                ChapterAiChatOverlay(
                    chapter = chap,
                    subLesson = subLesson,
                    strings = strings,
                    uiLanguage = uiLanguage,
                    learningLanguage = learningLanguage,
                    audioManager = vm.audioManager,
                    aiViewModel = aiVm,
                    onCompleted = {
                        vm.completeLessonOrExam(
                            lessonId = subLesson.id,
                            earnedXp = subLesson.xpReward,
                            scorePercent = 100,
                            isExam = false
                        )
                        vm.postMessage(strings.mascotCelebrate)
                        activeChapterAiChat = null
                    },
                    onClose = { activeChapterAiChat = null }
                )
            }

            pickerSess != null && sess == null -> {
                val doneLessonIds = remember(progress.completedLessonIdsCsv) {
                    progress.completedLessonIdsCsv.split(",").filter { it.isNotBlank() }.toSet()
                }
                val hubLabels = com.example.i18n.UiLocalizer.labels(uiLanguage)
                val hubMistakes = remember(openMistakes, pickerSess, learningLanguage.code, uiLanguage) {
                    val wordIds = pickerSess.words.map { it.id }.toSet()
                    val wordTargets = pickerSess.words.map { it.targetText.lowercase() }.toSet()
                    val wordTranslations = pickerSess.words.map { it.translation(uiLanguage).lowercase() }.toSet()
                    val chapterItemIds = pickerSess.chapter?.lessons.orEmpty()
                        .flatMap { it.exercises }
                        .map { it.itemId }
                        .filter { it.isNotBlank() }
                        .toSet()
                    openMistakes.filter { m ->
                        m.language == learningLanguage.code && !m.resolved && (
                            m.itemId in wordIds ||
                                m.itemId in chapterItemIds ||
                                m.correctAnswer.lowercase() in wordTargets ||
                                m.itemId.lowercase() in wordTargets ||
                                m.correctAnswer.lowercase() in wordTranslations
                            )
                    }.distinctBy { it.id }
                }
                TopicGamePickerOverlay(
                    session = pickerSess,
                    modeProgress = topicGameProgress[pickerSess.sessionKey].orEmpty(),
                    completedLessonIds = doneLessonIds,
                    mistakeCount = hubMistakes.size,
                    uiLanguage = uiLanguage,
                    onSelectMode = { mode ->
                        when (mode) {
                            TopicGameMode.FLASHCARDS -> activeTopicFlashcards = pickerSess
                            TopicGameMode.MATCH_PAIRS -> activeTopicMatchGame = pickerSess
                            TopicGameMode.CROSSWORD -> activeCrossword = CefrLevel.fromCode(pickerSess.cefrLevel) to pickerSess
                            TopicGameMode.GRAMMAR -> {
                                val rule = pickerSess.grammarRule
                                if (rule != null) {
                                    activeGrammarStudy = rule to pickerSess.sessionKey
                                } else {
                                    vm.postMessage(hubLabels.noGrammarRuleAdded)
                                }
                            }
                            TopicGameMode.VIDEO_SCENE -> {
                                val top = pickerSess.matchedMovieScenes.firstOrNull()
                                if (top != null) {
                                    activeMovieScene = ActiveMovieSceneSession(
                                        scene = top.scene,
                                        alternatives = pickerSess.matchedMovieScenes,
                                        matchedWords = top.matchedWords,
                                        chapterId = pickerSess.chapter?.id.orEmpty()
                                    )
                                } else {
                                    vm.postMessage(hubLabels.noSceneFound)
                                }
                            }
                            else -> {
                                if (pickerSess.words.isNotEmpty()) {
                                    activeInteractiveGame = pickerSess to mode
                                } else {
                                    vm.postMessage(hubLabels.notEnoughWords)
                                }
                            }
                        }
                    },
                    onStartMistakeReview = {
                        val reviewExercises = com.example.ui.screens.TopicExerciseBuilder.buildMistakeReviewExercises(
                            session = pickerSess,
                            mistakes = hubMistakes,
                            uiLanguage = uiLanguage
                        )
                        if (reviewExercises.isNotEmpty()) {
                            activeSession = ActiveExerciseSession(
                                title = "${com.example.i18n.UiLocalizer.hubReviewMistakesLabel(uiLanguage)} • ${pickerSess.displayTitle(uiLanguage)}",
                                exercises = reviewExercises,
                                cefrLevel = CefrLevel.fromCode(pickerSess.cefrLevel),
                                topicSessionKey = pickerSess.sessionKey,
                                topicModeId = "review_mistakes"
                            )
                        }
                    },
                    onStartQuickQuiz = {
                        val quizExercises = com.example.ui.screens.TopicExerciseBuilder.buildQuickQuizExercises(
                            session = pickerSess,
                            maxQuestions = 10,
                            uiLanguage = uiLanguage
                        )
                        if (quizExercises.isNotEmpty()) {
                            activeSession = ActiveExerciseSession(
                                title = "${com.example.i18n.UiLocalizer.hubQuickQuizLabel(uiLanguage)} • ${pickerSess.displayTitle(uiLanguage)}",
                                exercises = quizExercises,
                                cefrLevel = CefrLevel.fromCode(pickerSess.cefrLevel),
                                isSpeedQuiz = true,
                                questionTimeSeconds = 10,
                                topicSessionKey = pickerSess.sessionKey,
                                topicModeId = "quick_quiz"
                            )
                        } else {
                            vm.postMessage(hubLabels.notEnoughWords)
                        }
                    },
                    onStartAiChat = {
                        val chap = pickerSess.chapter
                        val aiLesson = pickerSess.chapterAiLesson
                        if (chap != null && aiLesson != null) {
                            activeChapterAiChat = chap to aiLesson
                        }
                    },
                    onStartChapterTest = {
                        val chap = pickerSess.chapter
                        val testLesson = pickerSess.chapterTestLesson
                        if (chap != null && testLesson != null) {
                            activeSession = ActiveExerciseSession(
                                title = "${strings.chapterWord} ${chap.chapterNumber} • ${strings.chapterTestBadge}",
                                exercises = testLesson.exercises,
                                lessonId = testLesson.id,
                                cefrLevel = chap.cefrLevel,
                                isSpeedQuiz = true,
                                isExamMode = true,
                                isChapterTest = true,
                                questionTimeSeconds = 12
                            )
                        }
                    },
                    onStartSubLesson = { subLesson ->
                        val chap = pickerSess.chapter
                        when (subLesson.subLessonKind) {
                            com.example.data.content.SubLessonKind.AI_CHAT_SI -> {
                                if (chap != null) activeChapterAiChat = chap to subLesson
                            }
                            com.example.data.content.SubLessonKind.CHAPTER_TEST -> {
                                if (chap != null) {
                                    activeSession = ActiveExerciseSession(
                                        title = "${strings.chapterWord} ${chap.chapterNumber} • ${strings.chapterTestBadge}",
                                        exercises = subLesson.exercises,
                                        lessonId = subLesson.id,
                                        cefrLevel = chap.cefrLevel,
                                        isSpeedQuiz = true,
                                        isExamMode = true,
                                        isChapterTest = true,
                                        questionTimeSeconds = 12
                                    )
                                }
                            }
                            else -> {
                                activeSession = ActiveExerciseSession(
                                    title = subLesson.title(uiLanguage),
                                    exercises = subLesson.exercises,
                                    lessonId = subLesson.id,
                                    briefing = subLesson.briefing,
                                    cefrLevel = subLesson.cefrLevel
                                )
                            }
                        }
                    },
                    onClose = { activeTopicPicker = null }
                )
            }

            sess != null -> {
                val sessionMissedTopics = remember(sess) { mutableListOf<String>() }
                LessonExercisePlayer(
                    title = sess.title,
                    exercises = sess.exercises,
                    strings = strings,
                    uiLanguage = uiLanguage,
                    learningLanguage = learningLanguage,
                    audioManager = vm.audioManager,
                    briefing = sess.briefing,
                    isSpeedQuizMode = sess.isSpeedQuiz,
                    isExamMode = sess.isExamMode,
                    questionTimeSeconds = sess.questionTimeSeconds,
                    englishAccent = prefs.englishAccent,
                    voiceGender = prefs.voiceGender,
                    onChangeAccent = { vm.updateVoiceSettings(accent = it) },
                    onChangeGender = { vm.updateVoiceSettings(gender = it) },
                    onAttemptRecorded = { item, ok, ans, ms ->
                        if (!ok) {
                            sessionMissedTopics.add(item.topic.ifBlank { item.skillKey() })
                        }
                        vm.recordExerciseAttempt(item, ok, ans, ms, uiLanguage)
                    },
                    onPracticeWeakTopics = { topics ->
                        val lvl = sess.examCefrLevel ?: sess.cefrLevel ?: CefrLevel.fromCode(progress.currentLevel)
                        val drill = CurriculumCatalog.buildWeakTopicsDrill(learningLanguage, lvl, topics, uiLanguage)
                        if (drill.isNotEmpty()) {
                            activeSession = ActiveExerciseSession(
                                title = com.example.i18n.UiLocalizer.weakTopicsTitle(lvl.code, uiLanguage),
                                exercises = drill,
                                cefrLevel = lvl
                            )
                        } else {
                            activeSession = null
                        }
                    },
                    onCompleted = { correct, total, xp ->
                        val pct = if (total == 0) 0 else (correct * 100) / total
                        if (sess.isPlacement) {
                            val lvl = CurriculumCatalog.evaluatePlacementLevel(correct, total)
                            vm.finishPlacement(lvl)
                            vm.postMessage("${strings.mascotLevelUp} ${lvl.code}")
                        } else if (sess.topicSessionKey != null && sess.topicModeId != null) {
                            val ratio = if (total == 0) 0f else (correct.toFloat() / total.toFloat()).coerceIn(0.25f, 1f)
                            vm.recordTopicGameModeProgress(sess.topicSessionKey, sess.topicModeId, ratio, xp.coerceAtLeast(15))
                            vm.postMessage(
                                com.example.i18n.UiLocalizer.gameCompletedToast(correct, total, xp.coerceAtLeast(15), uiLanguage)
                            )
                        } else {
                            vm.completeLessonOrExam(
                                lessonId = sess.lessonId,
                                earnedXp = xp,
                                scorePercent = pct,
                                isExam = sess.isCefrExam,
                                examCefrLevel = sess.examCefrLevel,
                                isChapterTest = sess.isChapterTest
                            )
                            val cp = sess.checkpointInfo
                            if (cp != null) {
                                vm.recordAssessmentResult(
                                    assessmentId = cp.id,
                                    cefrLevel = cp.cefrLevel,
                                    kind = "CHECKPOINT",
                                    scorePercent = pct,
                                    passed = pct >= 70,
                                    weakTopics = sessionMissedTopics
                                )
                            } else if (sess.isCefrExam && sess.examCefrLevel != null) {
                                vm.recordAssessmentResult(
                                    assessmentId = "${learningLanguage.code}_${sess.examCefrLevel.code.lowercase()}_final_exam",
                                    cefrLevel = sess.examCefrLevel,
                                    kind = "FINAL_EXAM",
                                    scorePercent = pct,
                                    passed = pct >= CurriculumCatalog.CEFR_ADVANCEMENT_EXAM_PASS_PERCENT,
                                    weakTopics = sessionMissedTopics
                                )
                            } else if (sess.isChapterTest && sess.lessonId != null) {
                                vm.recordAssessmentResult(
                                    assessmentId = sess.lessonId,
                                    cefrLevel = sess.cefrLevel ?: CefrLevel.fromCode(progress.currentLevel),
                                    kind = "CHAPTER_TEST",
                                    scorePercent = pct,
                                    passed = pct >= CurriculumCatalog.CHAPTER_TEST_PASS_PERCENT,
                                    weakTopics = sessionMissedTopics
                                )
                            }
                            when {
                                sess.isCefrExam && pct >= CurriculumCatalog.CEFR_ADVANCEMENT_EXAM_PASS_PERCENT -> {
                                    vm.postMessage(strings.mascotLevelUp)
                                }
                                sess.isCefrExam -> {
                                    vm.postMessage("$pct% — ${strings.hardExamPassNote}")
                                }
                                sess.isChapterTest && pct < CurriculumCatalog.CHAPTER_TEST_PASS_PERCENT -> {
                                    vm.postMessage("$pct% — ${strings.chapterTestPassHint}")
                                }
                                cp != null -> {
                                    vm.postMessage(
                                        com.example.i18n.UiLocalizer.checkpointResultToast(pct >= 70, pct, uiLanguage)
                                    )
                                }
                            }
                        }
                        activeSession = null
                    },
                    onClose = { activeSession = null }
                )
            }

            showOfflineManager -> {
                OfflineManagerOverlay(
                    strings = strings,
                    uiLanguage = uiLanguage,
                    activeLearningLanguage = learningLanguage,
                    modules = modules,
                    storageStats = storageStats,
                    isOnline = isOnline,
                    pendingSyncCount = pendingSyncCount,
                    onStartDownload = { vm.startDownload(it) },
                    onPauseDownload = { vm.pauseDownload(it) },
                    onCancelDownload = { vm.cancelDownload(it) },
                    onDeleteModule = { vm.deleteModule(it) },
                    onSyncNow = { vm.syncPendingNow() },
                    onClose = { showOfflineManager = false }
                )
            }

            showAdminPanel && isAdmin -> {
                AdminPanelOverlay(
                    strings = strings,
                    adminModules = adminModules,
                    adminVocab = adminVocab,
                    adminVideos = adminVideos,
                    onSaveModule = { vm.saveAdminModule(it) },
                    onDeleteModule = { vm.deleteAdminModule(it) },
                    onSaveVocab = { vm.saveAdminVocab(it) },
                    onDeleteVocab = { vm.deleteAdminVocab(it) },
                    onSaveVideo = { vm.saveAdminVideo(it) },
                    onDeleteVideo = { vm.deleteAdminVideo(it) },
                    onClose = { showAdminPanel = false }
                )
            }

            else -> {
                val navItems = listOf(
                    Triple(0, strings.navLearn, Icons.Default.School),
                    Triple(1, strings.navVocab, Icons.AutoMirrored.Filled.MenuBook),
                    Triple(2, strings.navPractice, Icons.Default.FitnessCenter),
                    Triple(3, strings.navCompete, Icons.Default.EmojiEvents),
                    Triple(4, strings.navProfile, Icons.Default.Person)
                )

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 600.dp

                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        contentWindowInsets = WindowInsets.navigationBars,
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar(
                                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                                    tonalElevation = 0.dp
                                ) {
                                    navItems.forEach { (idx, label, icon) ->
                                        NavigationBarItem(
                                            selected = selectedTab == idx,
                                            onClick = { selectedTab = idx },
                                            icon = { Icon(icon, contentDescription = label) },
                                            label = { Text(label, maxLines = 1) },
                                            colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                                                selectedIconColor = com.example.ui.theme.AmberGold,
                                                selectedTextColor = com.example.ui.theme.AmberGold,
                                                indicatorColor = com.example.ui.theme.AmberGold.copy(alpha = 0.16f),
                                                unselectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                                            ),
                                            modifier = Modifier.testTag("nav_tab_$idx")
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                            if (useRail) {
                                NavigationRail(
                                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
                                ) {
                                    navItems.forEach { (idx, label, icon) ->
                                        NavigationRailItem(
                                            selected = selectedTab == idx,
                                            onClick = { selectedTab = idx },
                                            icon = { Icon(icon, contentDescription = label) },
                                            label = { Text(label) },
                                            colors = androidx.compose.material3.NavigationRailItemDefaults.colors(
                                                selectedIconColor = com.example.ui.theme.AmberGold,
                                                selectedTextColor = com.example.ui.theme.AmberGold,
                                                indicatorColor = com.example.ui.theme.AmberGold.copy(alpha = 0.16f),
                                                unselectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                                LearnTopHeaderHud(
                                    prefs = prefs,
                                    uiLanguage = uiLanguage,
                                    learningLanguage = learningLanguage,
                                    onSwitchLearningLang = { vm.setActiveLearningLang(it) },
                                    onSwitchUiLang = { vm.setUiLanguage(it) },
                                    onOpenOfflineManager = {
                                        vm.refreshStorageStats()
                                        showOfflineManager = true
                                    },
                                    onOpenCoursesHub = { showCoursesHub = true }
                                )

                                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                    when (selectedTab) {
                                        0 -> LearnTabScreen(
                                            strings = strings,
                                            prefs = prefs,
                                            uiLanguage = uiLanguage,
                                            learningLanguage = learningLanguage,
                                            progress = progress,
                                            isGuest = currentUserId.isNullOrBlank(),
                                            isOnline = isOnline,
                                            downloadingLevel = downloadingLevel,
                                            adminModules = adminModules,
                                            adminVideos = adminVideos,
                                            assessmentResults = assessmentResults,
                                            sceneWatchHistory = sceneWatchHistory,
                                            audioManager = vm.audioManager,
                                            onStartLesson = { lesson ->
                                                activeSession = ActiveExerciseSession(
                                                    title = lesson.title(uiLanguage),
                                                    exercises = lesson.exercises,
                                                    lessonId = lesson.id,
                                                    briefing = lesson.briefing,
                                                    cefrLevel = lesson.cefrLevel
                                                )
                                            },
                                            onStartChapterTest = { chapter, testLesson ->
                                                activeSession = ActiveExerciseSession(
                                                    title = "${strings.chapterWord} ${chapter.chapterNumber} • ${strings.chapterTestBadge}",
                                                    exercises = testLesson.exercises,
                                                    lessonId = testLesson.id,
                                                    cefrLevel = chapter.cefrLevel,
                                                    isSpeedQuiz = true,
                                                    isExamMode = true,
                                                    isChapterTest = true,
                                                    questionTimeSeconds = 12
                                                )
                                            },
                                            onStartChapterAiChat = { chapter, aiLesson ->
                                                activeChapterAiChat = chapter to aiLesson
                                            },
                                            onStartCheckpoint = { cp ->
                                                val qs = CurriculumCatalog.buildCheckpointQuiz(learningLanguage, cp.cefrLevel, cp.checkpointNumber)
                                                activeSession = ActiveExerciseSession(
                                                    title = "${com.example.i18n.UiLocalizer.labels(uiLanguage).checkpointLabel} #${cp.checkpointNumber} • ${cp.cefrLevel.code}",
                                                    exercises = qs,
                                                    checkpointInfo = cp,
                                                    cefrLevel = cp.cefrLevel,
                                                    isSpeedQuiz = true,
                                                    isExamMode = true,
                                                    questionTimeSeconds = 14
                                                )
                                            },
                                            onStartCefrExam = { level ->
                                                scope.launch {
                                                    val qs = vm.getQuizQuestions("exam", level, uiLanguage)
                                                    activeSession = ActiveExerciseSession(
                                                        title = "${strings.hardCefrExamTitle} (${level.code})",
                                                        exercises = qs,
                                                        isCefrExam = true,
                                                        examCefrLevel = level,
                                                        isSpeedQuiz = true,
                                                        isExamMode = true,
                                                        questionTimeSeconds = 15
                                                    )
                                                }
                                            },
                                            onStartGrammarDrill = { rule ->
                                                activeGrammarStudy = rule to null
                                            },
                                            onOpenChapterHub = { chapter, linkedGrammar, matchedScenes ->
                                                scope.launch {
                                                    val chapterVocab = buildList {
                                                        chapter.lessons.forEach { sl ->
                                                            sl.briefing?.vocabulary?.forEach { bv ->
                                                                if (bv.word.isNotBlank() && bv.translationAz.isNotBlank()) {
                                                                    val dbWord = vm.lookupWordInDictionary(learningLanguage, bv.word)
                                                                    add(
                                                                        TopicStudyItem(
                                                                            id = dbWord?.id ?: "ch_${chapter.id}_${bv.word.lowercase()}",
                                                                            targetText = bv.word.trim(),
                                                                            translationAz = bv.translationAz.trim().ifBlank { dbWord?.translationAz.orEmpty() },
                                                                            ipa = bv.ipa.ifBlank { dbWord?.ipa.orEmpty() },
                                                                            partOfSpeech = bv.grammarTag.ifBlank { dbWord?.partOfSpeech.orEmpty() },
                                                                            exampleSentence = dbWord?.exampleSentence.orEmpty(),
                                                                            exampleTranslationAz = dbWord?.exampleTranslationAz.orEmpty(),
                                                                            cefrLevel = chapter.cefrLevel.code,
                                                                            topic = chapter.topic,
                                                                            translationEn = bv.translationEn.ifBlank { dbWord?.translationEn.orEmpty() },
                                                                            translationRu = bv.translationRu.ifBlank { dbWord?.translationRu.orEmpty() },
                                                                            translationDe = bv.translationDe.ifBlank { dbWord?.translationDe.orEmpty() },
                                                                            forms = dbWord?.let {
                                                                                com.example.core.ReadablePronunciation.resolveForms(it.word, it.forms, it.usageNote, learningLanguage)
                                                                            }.orEmpty()
                                                                        )
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }.distinctBy { it.targetText.lowercase() }

                                                    // Enrich only with strictly topic-matched words from the dictionary (never dump unrelated generic/alphabetical words).
                                                    val chapterTitleAz = chapter.title(UiLanguage.AZ)
                                                    val strictAliases = TopicCatalogMeta.strictDbTopicAliasesForChapter(chapter.topic)
                                                    val extraRoomRows = if (strictAliases.isNotEmpty() && chapterVocab.size < 18) {
                                                        val targetExtra = (20 - chapterVocab.size).coerceAtLeast(6)
                                                        vm.loadWordsForTopicAliases(
                                                            aliases = strictAliases,
                                                            cefr = chapter.cefrLevel.code,
                                                            limit = targetExtra
                                                        ).ifEmpty {
                                                            vm.loadWordsForTopicAliases(
                                                                aliases = strictAliases,
                                                                cefr = "ALL",
                                                                limit = targetExtra
                                                            )
                                                        }
                                                    } else emptyList()
                                                    val existingKeys = chapterVocab.map { it.targetText.lowercase() }.toSet()
                                                    val enriched = (chapterVocab + extraRoomRows.filter {
                                                        it.word.lowercase() !in existingKeys && it.translationAz.isNotBlank()
                                                    }.map { v ->
                                                        TopicStudyItem(
                                                            id = v.id,
                                                            targetText = v.word,
                                                            translationAz = v.translationAz,
                                                            ipa = v.ipa,
                                                            partOfSpeech = v.partOfSpeech,
                                                            exampleSentence = v.exampleSentence,
                                                            exampleTranslationAz = v.exampleTranslationAz,
                                                            cefrLevel = v.cefrLevel,
                                                            topic = v.topic,
                                                            translationEn = v.translationEn,
                                                            translationRu = v.translationRu,
                                                            translationDe = v.translationDe,
                                                            forms = com.example.core.ReadablePronunciation.resolveForms(
                                                                v.word, v.forms, v.usageNote, LearningLanguage.fromCode(v.language)
                                                            )
                                                        )
                                                    }).take(28)

                                                    if (enriched.isNotEmpty()) {
                                                        val aiSub = chapter.lessons.firstOrNull {
                                                            it.subLessonKind == com.example.data.content.SubLessonKind.AI_CHAT_SI
                                                        }
                                                        val testSub = chapter.chapterTestLesson
                                                        activeTopicPicker = TopicGameSession(
                                                            sessionKey = "hub_${chapter.id}",
                                                            titleAz = "${strings.chapterWord} ${chapter.chapterNumber}: ${chapter.title(uiLanguage)}",
                                                            subtitleAz = "${chapter.cefrLevel.code} • ${com.example.i18n.UiLocalizer.hubWordsCountLabel(enriched.size, uiLanguage)}",
                                                            topicMeta = TopicCatalogMeta.forChapter(chapter.topic, chapterTitleAz),
                                                            cefrLevel = chapter.cefrLevel.code,
                                                            words = enriched,
                                                            chapter = chapter,
                                                            grammarRule = linkedGrammar,
                                                            matchedMovieScenes = matchedScenes,
                                                            chapterAiLesson = aiSub,
                                                            chapterTestLesson = testSub
                                                        )
                                                    } else {
                                                        vm.postMessage(com.example.i18n.UiLocalizer.wordsNotLoadedMsg(uiLanguage))
                                                    }
                                                }
                                            },
                                            onOpenLetterGamePicker = { letter ->
                                                scope.launch {
                                                    val userLvl = progress.currentLevel.ifBlank { "A1" }
                                                    val rows = vm.loadWordsForTopic("ALL", userLvl, letter = letter, limit = 50)
                                                        .ifEmpty { vm.loadWordsForTopic("ALL", "ALL", letter = letter, limit = 50) }
                                                    val studyItems = rows.map { v ->
                                                        TopicStudyItem(
                                                            id = v.id,
                                                            targetText = v.word,
                                                            translationAz = v.translationAz,
                                                            ipa = v.ipa,
                                                            partOfSpeech = v.partOfSpeech,
                                                            exampleSentence = v.exampleSentence,
                                                            exampleTranslationAz = v.exampleTranslationAz,
                                                            cefrLevel = v.cefrLevel,
                                                            topic = v.topic,
                                                            translationEn = v.translationEn,
                                                            translationRu = v.translationRu,
                                                            translationDe = v.translationDe,
                                                            forms = com.example.core.ReadablePronunciation.resolveForms(
                                                                v.word, v.forms, v.usageNote, LearningLanguage.fromCode(v.language)
                                                            )
                                                        )
                                                    }
                                                    if (studyItems.isNotEmpty()) {
                                                        val meta = TopicCatalogMeta.forTopic(studyItems.first().topic)
                                                        activeTopicPicker = TopicGameSession(
                                                            sessionKey = "${learningLanguage.code}_letter_${userLvl}_$letter",
                                                            titleAz = com.example.i18n.UiLocalizer.wordsStartingWithTitle(letter, uiLanguage),
                                                            subtitleAz = "$userLvl • ${studyItems.size} ${com.example.i18n.UiLocalizer.labels(uiLanguage).wordSingular}",
                                                            topicMeta = meta,
                                                            cefrLevel = userLvl,
                                                            words = studyItems
                                                        )
                                                    } else {
                                                        vm.postMessage(com.example.i18n.UiLocalizer.noWordsForLetterMsg(letter, uiLanguage))
                                                    }
                                                }
                                            },
                                            onStartPostVideoQuiz = { vid ->
                                                activeSession = ActiveExerciseSession(
                                                    title = vid.title,
                                                    exercises = vid.quiz
                                                )
                                            },
                                            onOpenMovieScene = { scene, alts, matchedWords, chId ->
                                                activeMovieScene = ActiveMovieSceneSession(
                                                    scene = scene,
                                                    alternatives = alts,
                                                    matchedWords = matchedWords,
                                                    chapterId = chId
                                                )
                                            },
                                            onStartListeningQuiz = { listItem ->
                                                activeSession = ActiveExerciseSession(
                                                    title = listItem.title,
                                                    exercises = listOf(listItem.comprehensionQuestion)
                                                )
                                            },
                                            onDownloadLevel = { level ->
                                                vm.downloadLevelBundle(level)
                                            },
                                            onDownloadChapter = { chapter ->
                                                vm.downloadChapterBundle(
                                                    cefr = chapter.cefrLevel,
                                                    chapterId = chapter.id,
                                                    chapterTitle = chapter.title(uiLanguage),
                                                    lessonCount = chapter.lessons.size
                                                )
                                            },
                                            downloadedModuleIds = remember(modules) {
                                                modules
                                                    .filter { it.status == com.example.domain.ModuleDownloadStatus.DOWNLOADED.code }
                                                    .map { it.moduleId }
                                                    .toSet()
                                            },
                                            onRequireSignIn = { act ->
                                                scope.launch { AuthManager.signInWithGoogleInteractive(act) }
                                            },
                                            onShowToast = { vm.postMessage(it) }
                                        )

                                        1 -> VocabularyMemoryScreen(
                                            strings = strings,
                                            uiLanguage = uiLanguage,
                                            learningLanguage = learningLanguage,
                                            vocabCount = vocabCount,
                                            filteredCount = vocabFilteredCount,
                                            vocabList = vocabResults,
                                            filter = vocabFilter,
                                            memoryRecords = memoryRecords,
                                            memoryAnalytics = memoryAnalytics,
                                            audioManager = vm.audioManager,
                                            aiViewModel = aiVm,
                                            isInstallingFullVocab = isInstallingFullVocab,
                                            onInstallAllVocab = { vm.installAllVocabForActiveLanguage() },
                                            onFilterChange = { q, c, t, l -> vm.updateSearchFilter(q, c, t, l) },
                                            onPageChange = { page -> vm.updateVocabPage(page) },
                                            onOpenOfflineManager = {
                                                vm.refreshStorageStats()
                                                showOfflineManager = true
                                            },
                                            onRateFlashcard = { rec, rating -> vm.rateFlashcard(rec, rating) },
                                            onToggleFavorite = { id, fav -> vm.toggleFavoriteWord(id, fav) },
                                            onToggleDifficult = { id, diff -> vm.toggleDifficultWord(id, diff) },
                                            onSaveVocabToMemory = { v, fav, diff -> vm.saveVocabToMemory(v, fav, diff) },
                                            topicLevelCounts = topicLevelCounts,
                                            levelWordCounts = levelWordCounts,
                                            onOpenTopicGamePicker = { meta, cefrFilter ->
                                                scope.launch {
                                                    val rows = vm.loadWordsForTopic(meta.dbTopic, cefrFilter, limit = 60)
                                                    val studyItems = rows.map { v ->
                                                        TopicStudyItem(
                                                            id = v.id,
                                                            targetText = v.word,
                                                            translationAz = v.translationAz,
                                                            ipa = v.ipa,
                                                            partOfSpeech = v.partOfSpeech,
                                                            exampleSentence = v.exampleSentence,
                                                            exampleTranslationAz = v.exampleTranslationAz,
                                                            cefrLevel = v.cefrLevel,
                                                            topic = v.topic,
                                                            translationEn = v.translationEn,
                                                            translationRu = v.translationRu,
                                                            translationDe = v.translationDe,
                                                            forms = com.example.core.ReadablePronunciation.resolveForms(
                                                                v.word, v.forms, v.usageNote, LearningLanguage.fromCode(v.language)
                                                            )
                                                        )
                                                    }
                                                    if (studyItems.isNotEmpty()) {
                                                        activeTopicPicker = TopicGameSession(
                                                            sessionKey = "${learningLanguage.code}_${meta.dbTopic}_$cefrFilter",
                                                            titleAz = meta.titleAz,
                                                            subtitleAz = if (cefrFilter == "ALL") com.example.i18n.UiLocalizer.hubWordsCountLabel(studyItems.size, uiLanguage)
                                                            else "$cefrFilter • ${com.example.i18n.UiLocalizer.hubWordsCountLabel(studyItems.size, uiLanguage)}",
                                                            topicMeta = meta,
                                                            cefrLevel = if (cefrFilter == "ALL") "A1" else cefrFilter,
                                                            words = studyItems
                                                        )
                                                    } else {
                                                        vm.postMessage(com.example.i18n.UiLocalizer.wordsNotLoadedMsg(uiLanguage))
                                                    }
                                                }
                                            },
                                            onOpenLetterGamePicker = { letter ->
                                                scope.launch {
                                                    val rows = vm.loadWordsForTopic("ALL", "ALL", letter = letter, limit = 50)
                                                    val studyItems = rows.map { v ->
                                                        TopicStudyItem(
                                                            id = v.id,
                                                            targetText = v.word,
                                                            translationAz = v.translationAz,
                                                            ipa = v.ipa,
                                                            partOfSpeech = v.partOfSpeech,
                                                            exampleSentence = v.exampleSentence,
                                                            exampleTranslationAz = v.exampleTranslationAz,
                                                            cefrLevel = v.cefrLevel,
                                                            topic = v.topic,
                                                            translationEn = v.translationEn,
                                                            translationRu = v.translationRu,
                                                            translationDe = v.translationDe,
                                                            forms = com.example.core.ReadablePronunciation.resolveForms(
                                                                v.word, v.forms, v.usageNote, LearningLanguage.fromCode(v.language)
                                                            )
                                                        )
                                                    }
                                                    if (studyItems.isNotEmpty()) {
                                                        val meta = TopicCatalogMeta.forTopic(studyItems.first().topic)
                                                        activeTopicPicker = TopicGameSession(
                                                            sessionKey = "${learningLanguage.code}_letter_$letter",
                                                            titleAz = com.example.i18n.UiLocalizer.wordsStartingWithTitle(letter, uiLanguage),
                                                            subtitleAz = "${studyItems.size} ${com.example.i18n.UiLocalizer.labels(uiLanguage).wordSingular}",
                                                            topicMeta = meta,
                                                            cefrLevel = studyItems.first().cefrLevel,
                                                            words = studyItems
                                                        )
                                                    } else {
                                                        vm.postMessage(com.example.i18n.UiLocalizer.noWordsForLetterMsg(letter, uiLanguage))
                                                    }
                                                }
                                            },
                                            onOpenSentenceGamePicker = { titleAz, level, items ->
                                                val meta = TopicCatalogMeta.forTopic(items.firstOrNull()?.topic ?: "Daily Life")
                                                activeTopicPicker = TopicGameSession(
                                                    sessionKey = "${learningLanguage.code}_sent_${level.code}_${titleAz.hashCode()}",
                                                    titleAz = titleAz,
                                                    subtitleAz = "${level.code} • ${items.size} cümlə",
                                                    topicMeta = meta,
                                                    cefrLevel = level.code,
                                                    words = items,
                                                    isSentences = true
                                                )
                                            },
                                            onOpenSubCategoryGamePicker = { sub, group ->
                                                val baseMeta = TopicCatalogMeta.forChapter(sub.chapterTopic, sub.title)
                                                val meta = baseMeta.copy(
                                                    emoji = sub.emoji,
                                                    cardColor = group.startColor
                                                )
                                                activeTopicPicker = TopicGameSession(
                                                    sessionKey = "${learningLanguage.code}_sub_${sub.id}",
                                                    titleAz = sub.title,
                                                    subtitleAz = "${sub.cefrLevel.code} • ${sub.words.size} söz",
                                                    topicMeta = meta,
                                                    cefrLevel = sub.cefrLevel.code,
                                                    words = sub.words,
                                                    isSentences = false
                                                )
                                            },
                                            defaultCefrLevel = progress.currentLevel
                                        )

                                        2 -> PracticeTabScreen(
                                            strings = strings,
                                            uiLanguage = uiLanguage,
                                            learningLanguage = learningLanguage,
                                            progress = progress,
                                            openMistakes = openMistakes,
                                            audioManager = vm.audioManager,
                                            aiViewModel = aiVm,
                                            onLaunchQuiz = { mode, targetLvl, title ->
                                                scope.launch {
                                                    val qs = vm.getQuizQuestions(mode, targetLvl, uiLanguage)
                                                    val isExam = (mode == "exam")
                                                    val isMistakesReview = (mode == "mistakes")
                                                    activeSession = ActiveExerciseSession(
                                                        title = title,
                                                        exercises = qs,
                                                        isCefrExam = isExam,
                                                        examCefrLevel = if (isExam) targetLvl else null,
                                                        isSpeedQuiz = !isMistakesReview,
                                                        isExamMode = isExam,
                                                        questionTimeSeconds = if (isExam) 15 else 10
                                                    )
                                                }
                                            },
                                            onLaunchSentenceGame = { mode, targetLvl ->
                                                activeSentenceGame = mode to targetLvl
                                            },
                                            onShowToast = { vm.postMessage(it) }
                                        )

                                        3 -> CompeteTabScreen(
                                            strings = strings,
                                            prefs = prefs,
                                            currentUserId = currentUserId,
                                            weeklySelected = leaderboardWeekly,
                                            entries = leaderboardEntries,
                                            onTogglePeriod = { vm.setLeaderboardWeekly(it) },
                                            onClaimReward = { id, xp, freeze -> vm.claimReward(id, xp, freeze) },
                                            onUpgradeGoogle = {
                                                val act = context as? Activity ?: return@CompeteTabScreen
                                                scope.launch { AuthManager.signInWithGoogleInteractive(act) }
                                            }
                                        )

                                        else -> ProfileTabScreen(
                                            strings = strings,
                                            prefs = prefs,
                                            currentUserId = currentUserId,
                                            isAdmin = isAdmin,
                                            uiLanguage = uiLanguage,
                                            allProgress = allProgress,
                                            skillStats = skillStats,
                                            assessmentResults = assessmentResults,
                                            trackedWordsCount = memoryRecords.size,
                                            pendingSyncCount = pendingSyncCount,
                                            isDeletingAccount = isDeletingAccount,
                                            audioManager = vm.audioManager,
                                            onUiLangChanged = { vm.setUiLanguage(it) },
                                            onDarkModeChanged = { vm.setDarkMode(it) },
                                            onUpdateVoiceSettings = { accent, gender, neural ->
                                                vm.updateVoiceSettings(accent, gender, neural)
                                            },
                                            onUpdateSpeechRate = { ratePct ->
                                                vm.updateVoiceSettings(speechRatePercent = ratePct)
                                            },
                                            onPracticeWeakTopics = { lvl, topics ->
                                                val drill = CurriculumCatalog.buildWeakTopicsDrill(learningLanguage, lvl, topics, uiLanguage)
                                                if (drill.isNotEmpty()) {
                                                    activeSession = ActiveExerciseSession(
                                                        title = com.example.i18n.UiLocalizer.weakTopicsTitle(lvl.code, uiLanguage),
                                                        exercises = drill,
                                                        cefrLevel = lvl
                                                    )
                                                } else {
                                                    vm.postMessage(com.example.i18n.UiLocalizer.noExercisesYetMsg(uiLanguage))
                                                }
                                            },
                                            onToggleReminder = { enabled ->
                                                val copy = com.example.ui.components.streakWarningCopy(uiLanguage, prefs.streak.coerceAtLeast(1))
                                                vm.toggleReminder(
                                                    enabled = enabled,
                                                    title = if (isStreakAtRisk) copy.notifTitle else strings.appTitle,
                                                    body = if (isStreakAtRisk) copy.notifBody else strings.mascotSleepReminder,
                                                    useCryingMascot = isStreakAtRisk
                                                )
                                            },
                                            onUpdateProfile = { name, uri -> vm.updateProfileDetails(name, uri) },
                                            onOpenOfflineManager = {
                                                vm.refreshStorageStats()
                                                showOfflineManager = true
                                            },
                                            onOpenAdminPanel = { showAdminPanel = true },
                                            onSignOutOrReset = {
                                                scope.launch { AuthManager.signOut(context) }
                                            },
                                            onDeleteAccount = { act ->
                                                vm.deleteAccount(act) {
                                                    selectedTab = 0
                                                    activeSession = null
                                                    activeMovieScene = null
                                                    showOfflineManager = false
                                                    showAdminPanel = false
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (showCoursesHub) {
            com.example.ui.screens.CoursesHubDialog(
                activeLearningLanguage = learningLanguage,
                audioManager = vm.audioManager,
                onSelectFullLanguage = { vm.setActiveLearningLang(it) },
                onDismiss = { showCoursesHub = false },
                uiLanguage = uiLanguage
            )
        }
        if (showCryingStreakDialog) {
            com.example.ui.components.CryingStreakDialog(
                streakDays = prefs.streak,
                uiLanguage = uiLanguage,
                onSaveStreak = {
                    cryingDialogDismissedDate = todayIso
                    selectedTab = 0
                },
                onDismiss = {
                    cryingDialogDismissedDate = todayIso
                }
            )
        }
    }
}
