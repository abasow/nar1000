package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.RoleplayScenario
import com.example.data.remote.AiRoleplaySummary
import com.example.data.remote.AiRoleplayTurnResult
import com.example.data.remote.AiSceneContinuationResult
import com.example.data.remote.AiSpeechCoachResult
import com.example.data.remote.AiTutorRepository
import com.example.data.remote.AiWordDeepDive
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface WordAiState {
    data object Idle : WordAiState
    data object Loading : WordAiState
    data class Success(val data: AiWordDeepDive) : WordAiState
    data class Error(val message: String) : WordAiState
}

data class RoleplayChatBubble(
    val isUser: Boolean,
    val text: String,
    val translation: String = "",
    val correction: String = "",
    val feedback: String = ""
)

sealed interface RoleplayUiState {
    data object Idle : RoleplayUiState
    data object Loading : RoleplayUiState
    data class Active(
        val scenario: RoleplayScenario,
        val messages: List<RoleplayChatBubble>,
        val error: String? = null
    ) : RoleplayUiState
}

sealed interface SpeechCoachUiState {
    data object Idle : SpeechCoachUiState
    data object Loading : SpeechCoachUiState
    data class Success(val data: AiSpeechCoachResult) : SpeechCoachUiState
    data class Error(val message: String) : SpeechCoachUiState
}

sealed interface RoleplaySummaryUiState {
    data object Idle : RoleplaySummaryUiState
    data object Loading : RoleplaySummaryUiState
    data class Success(val data: AiRoleplaySummary) : RoleplaySummaryUiState
    data class Error(val message: String) : RoleplaySummaryUiState
}

sealed interface SceneContinuationUiState {
    data object Idle : SceneContinuationUiState
    data object Loading : SceneContinuationUiState
    data class Success(val data: AiSceneContinuationResult) : SceneContinuationUiState
    data class Error(val message: String) : SceneContinuationUiState
}

class PracticeAiViewModel : ViewModel() {
    private val aiRepo = AiTutorRepository()

    private val _wordAiState = MutableStateFlow<WordAiState>(WordAiState.Idle)
    val wordAiState: StateFlow<WordAiState> = _wordAiState.asStateFlow()

    private val _roleplayState = MutableStateFlow<RoleplayUiState>(RoleplayUiState.Idle)
    val roleplayState: StateFlow<RoleplayUiState> = _roleplayState.asStateFlow()

    private val _speechCoachState = MutableStateFlow<SpeechCoachUiState>(SpeechCoachUiState.Idle)
    val speechCoachState: StateFlow<SpeechCoachUiState> = _speechCoachState.asStateFlow()

    private val _roleplaySummaryState = MutableStateFlow<RoleplaySummaryUiState>(RoleplaySummaryUiState.Idle)
    val roleplaySummaryState: StateFlow<RoleplaySummaryUiState> = _roleplaySummaryState.asStateFlow()

    private val _sceneContinuationState = MutableStateFlow<SceneContinuationUiState>(SceneContinuationUiState.Idle)
    val sceneContinuationState: StateFlow<SceneContinuationUiState> = _sceneContinuationState.asStateFlow()

    fun resetWordAi() {
        _wordAiState.value = WordAiState.Idle
    }

    fun explainWord(word: String, cefr: String, learningLang: LearningLanguage, uiLang: UiLanguage) {
        viewModelScope.launch {
            _wordAiState.value = WordAiState.Loading
            try {
                val res = aiRepo.explainWordDeepDive(word, cefr, learningLang, uiLang)
                _wordAiState.value = res.fold(
                    onSuccess = { WordAiState.Success(it) },
                    onFailure = { WordAiState.Error(it.localizedMessage ?: "AI explanation failed") }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _wordAiState.value = WordAiState.Error(e.localizedMessage ?: "AI error")
            }
        }
    }

    fun startScenario(scenario: RoleplayScenario, learningLang: LearningLanguage) {
        val opening = scenario.starterLine[learningLang].orEmpty()
        _roleplayState.value = RoleplayUiState.Active(
            scenario = scenario,
            messages = listOf(RoleplayChatBubble(isUser = false, text = opening))
        )
    }

    fun sendRoleplayMessage(userMessage: String, learningLang: LearningLanguage, uiLang: UiLanguage) {
        val current = _roleplayState.value as? RoleplayUiState.Active ?: return
        val trimmed = userMessage.trim()
        if (trimmed.isBlank()) return

        val updatedHistory = current.messages + RoleplayChatBubble(isUser = true, text = trimmed)
        _roleplayState.value = RoleplayUiState.Active(current.scenario, updatedHistory, error = null)

        viewModelScope.launch {
            try {
                val pairs = updatedHistory.map { (if (it.isUser) "User" else "Tutor") to it.text }
                val res = aiRepo.generateRoleplayTurn(
                    scenarioTitle = current.scenario.title(uiLang),
                    historyPairs = pairs,
                    userMessage = trimmed,
                    learningLang = learningLang,
                    uiLang = uiLang
                )
                res.fold(
                    onSuccess = { turn: AiRoleplayTurnResult ->
                        val nextMsgs = updatedHistory + RoleplayChatBubble(
                            isUser = false,
                            text = turn.replyInTargetLang,
                            translation = turn.translationInUiLang,
                            correction = turn.correctedUserSentence,
                            feedback = turn.grammarFeedbackInUiLang
                        )
                        _roleplayState.value = RoleplayUiState.Active(current.scenario, nextMsgs, error = null)
                    },
                    onFailure = { err ->
                        _roleplayState.value = RoleplayUiState.Active(
                            current.scenario,
                            updatedHistory,
                            error = err.localizedMessage ?: "AI reply failed"
                        )
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _roleplayState.value = RoleplayUiState.Active(
                    current.scenario,
                    updatedHistory,
                    error = e.localizedMessage ?: "AI error"
                )
            }
        }
    }

    fun analyzeSpeechWithAi(targetPhrase: String, spokenText: String, learningLang: LearningLanguage, uiLang: UiLanguage) {
        viewModelScope.launch {
            _speechCoachState.value = SpeechCoachUiState.Loading
            try {
                val res = aiRepo.evaluateSpeechWithAi(targetPhrase, spokenText, learningLang, uiLang)
                _speechCoachState.value = res.fold(
                    onSuccess = { SpeechCoachUiState.Success(it) },
                    onFailure = { SpeechCoachUiState.Error(it.localizedMessage ?: "Speech coach failed") }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _speechCoachState.value = SpeechCoachUiState.Error(e.localizedMessage ?: "Speech coach error")
            }
        }
    }

    fun requestRoleplaySummary(learningLang: LearningLanguage, uiLang: UiLanguage) {
        val current = _roleplayState.value as? RoleplayUiState.Active ?: return
        viewModelScope.launch {
            _roleplaySummaryState.value = RoleplaySummaryUiState.Loading
            try {
                val pairs = current.messages.map { (if (it.isUser) "User" else "Tutor") to it.text }
                val res = aiRepo.summarizeRoleplaySession(
                    scenarioTitle = current.scenario.title(uiLang),
                    historyPairs = pairs,
                    learningLang = learningLang,
                    uiLang = uiLang
                )
                _roleplaySummaryState.value = res.fold(
                    onSuccess = { RoleplaySummaryUiState.Success(it) },
                    onFailure = { RoleplaySummaryUiState.Error(it.localizedMessage ?: "Summary failed") }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _roleplaySummaryState.value = RoleplaySummaryUiState.Error(e.localizedMessage ?: "Summary error")
            }
        }
    }

    fun evaluateSceneContinuation(
        sceneTitle: String,
        cefrCode: String,
        characterLine: String,
        situationNoteAz: String,
        userReply: String,
        learningLang: LearningLanguage
    ) {
        val trimmed = userReply.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            _sceneContinuationState.value = SceneContinuationUiState.Loading
            try {
                val res = aiRepo.evaluateSceneContinuation(
                    sceneTitle = sceneTitle,
                    cefrCode = cefrCode,
                    characterLine = characterLine,
                    situationNoteAz = situationNoteAz,
                    userReply = trimmed,
                    learningLang = learningLang
                )
                _sceneContinuationState.value = res.fold(
                    onSuccess = { SceneContinuationUiState.Success(it) },
                    onFailure = { SceneContinuationUiState.Error(it.localizedMessage ?: "AI dialoq qiymətləndirməsi alınmadı.") }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _sceneContinuationState.value = SceneContinuationUiState.Error(e.localizedMessage ?: "AI xətası baş verdi.")
            }
        }
    }

    fun resetSceneExercises() {
        _speechCoachState.value = SpeechCoachUiState.Idle
        _sceneContinuationState.value = SceneContinuationUiState.Idle
    }

    fun resetSpeechCoach() {
        _speechCoachState.value = SpeechCoachUiState.Idle
    }

    fun resetRoleplay() {
        _roleplayState.value = RoleplayUiState.Idle
        _roleplaySummaryState.value = RoleplaySummaryUiState.Idle
    }

    fun resetForLanguageChange() {
        _wordAiState.value = WordAiState.Idle
        _roleplayState.value = RoleplayUiState.Idle
        _speechCoachState.value = SpeechCoachUiState.Idle
        _roleplaySummaryState.value = RoleplaySummaryUiState.Idle
        _sceneContinuationState.value = SceneContinuationUiState.Idle
    }
}
