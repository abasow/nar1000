package com.example.data.remote

import android.util.Log
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class AiWordDeepDive(
    val meaningSummary: String,
    val polysemySenses: List<String>,
    val collocations: List<String>,
    val examplesWithTranslations: List<String>,
    val memoryTip: String
)

data class AiRoleplayTurnResult(
    val replyInTargetLang: String,
    val translationInUiLang: String,
    val grammarFeedbackInUiLang: String,
    val correctedUserSentence: String
)

data class AiSpeechCoachResult(
    val naturalnessScore: Int,
    val feedbackInUiLang: String,
    val nativeSuggestion: String
)

data class AiRoleplaySummary(
    val mistakesAz: List<String>,
    val newWords: List<String>,
    val grammarNotesAz: List<String>,
    val recommendationAz: String
)

data class AiSceneContinuationResult(
    val score: Int,
    val isNatural: Boolean,
    val grammarNoteAz: String,
    val betterPhrase: String,
    val characterReply: String,
    val characterReplyAz: String
)

class AiTutorRepository {
    companion object {
        private const val TAG = "AiTutorRepository"
        private const val PRIMARY_MODEL = "gemini-4-hydrogen"
        private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
        private const val PRIMARY_TIMEOUT_MS = 25_000L
        private const val FALLBACK_TIMEOUT_MS = 35_000L

        private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        private val TRANSIENT_PHRASES = listOf(
            "unavailable", "overloaded", "high demand", "resource exhausted",
            "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
        )
    }

    private val wordSchema = Schema.obj(
        properties = mapOf(
            "meaningSummary" to Schema.string("Clear explanation of core meaning in the user's interface language"),
            "polysemySenses" to Schema.array(Schema.string(), "2-4 distinct senses or contexts"),
            "collocations" to Schema.array(Schema.string(), "3-5 common collocations"),
            "examplesWithTranslations" to Schema.array(Schema.string(), "3 natural sentences paired with translations"),
            "memoryTip" to Schema.string("Creative mnemonic tip in user's interface language")
        )
    )

    private val roleplaySchema = Schema.obj(
        properties = mapOf(
            "replyInTargetLang" to Schema.string("Natural conversational reply strictly in the target learning language"),
            "translationInUiLang" to Schema.string("Accurate translation of the reply into user's interface language"),
            "grammarFeedbackInUiLang" to Schema.string("Gentle helpful feedback on user's message written in interface language"),
            "correctedUserSentence" to Schema.string("Improved natural version of the user's sentence in target language")
        )
    )

    private val speechCoachSchema = Schema.obj(
        properties = mapOf(
            "naturalnessScore" to Schema.integer("Score from 0 to 100"),
            "feedbackInUiLang" to Schema.string("Encouraging pronunciation, grammar, word choice, stress and intonation note in user's interface language"),
            "nativeSuggestion" to Schema.string("Ideal native phrasing in the target language")
        )
    )

    private val roleplaySummarySchema = Schema.obj(
        properties = mapOf(
            "mistakesAz" to Schema.array(Schema.string(), "List of specific mistakes the learner made and their corrections, explained in Azerbaijani"),
            "newWords" to Schema.array(Schema.string(), "3-5 useful target-language words/expressions from this chat with Azerbaijani translations"),
            "grammarNotesAz" to Schema.array(Schema.string(), "2-3 concise grammar takeaways in Azerbaijani"),
            "recommendationAz" to Schema.string("Encouraging next-step study recommendation in Azerbaijani")
        )
    )

    private val sceneContinuationSchema = Schema.obj(
        properties = mapOf(
            "score" to Schema.integer("Overall appropriateness and naturalness score from 0 to 100"),
            "isNatural" to Schema.boolean("True if the learner's response fits the movie scene naturally"),
            "grammarNoteAz" to Schema.string("Clear, encouraging grammar and usage feedback strictly in Azerbaijani"),
            "betterPhrase" to Schema.string("One natural native-sounding way to say the learner's reply in the target language"),
            "characterReply" to Schema.string("In-character next dialogue line strictly in the target learning language"),
            "characterReplyAz" to Schema.string("Accurate Azerbaijani translation of characterReply")
        )
    )

    private fun jsonModel(modelName: String, level: ThinkingLevel, schema: Schema): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryWordModel by lazy { jsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, wordSchema) }
    private val fallbackWordModel by lazy { jsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, wordSchema) }

    private val primaryRoleplayModel by lazy { jsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, roleplaySchema) }
    private val fallbackRoleplayModel by lazy { jsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, roleplaySchema) }

    private val primarySpeechModel by lazy { jsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, speechCoachSchema) }
    private val fallbackSpeechModel by lazy { jsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, speechCoachSchema) }

    private val primarySummaryModel by lazy { jsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, roleplaySummarySchema) }
    private val fallbackSummaryModel by lazy { jsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, roleplaySummarySchema) }

    private val primarySceneContModel by lazy { jsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, sceneContinuationSchema) }
    private val fallbackSceneContModel by lazy { jsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, sceneContinuationSchema) }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun explainWordDeepDive(
        word: String,
        cefrLevel: String,
        learningLang: LearningLanguage,
        uiLang: UiLanguage
    ): Result<AiWordDeepDive> {
        val prompt = """
            You are BÜLBÜL AI Language Tutor.
            Target word: "$word" (CEFR $cefrLevel, Language: ${learningLang.titleEn}).
            User Interface Language for ALL explanations and translations: ${uiLang.nativeName} (${uiLang.code}).
            Provide accurate polysemy senses, useful collocations, 3 realistic example sentences in ${learningLang.titleEn} each paired with a ${uiLang.nativeName} translation, and a memorable mnemonic tip in ${uiLang.nativeName}.
        """.trimIndent()

        return try {
            val jsonStr = runWithFallback(primaryWordModel, fallbackWordModel) { model ->
                val sb = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    chunk.text?.let { sb.append(it) }
                }
                sb.toString()
            }
            if (jsonStr.isBlank()) return Result.failure(IllegalStateException("AI returned an empty response."))
            val json = JSONObject(jsonStr)
            Result.success(
                AiWordDeepDive(
                    meaningSummary = json.optString("meaningSummary"),
                    polysemySenses = json.optJSONArray("polysemySenses").toStringList(),
                    collocations = json.optJSONArray("collocations").toStringList(),
                    examplesWithTranslations = json.optJSONArray("examplesWithTranslations").toStringList(),
                    memoryTip = json.optString("memoryTip")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "explainWordDeepDive timed out", e)
            Result.failure(IllegalStateException("AI request timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "explainWordDeepDive failed", e)
            Result.failure(e)
        }
    }

    suspend fun generateRoleplayTurn(
        scenarioTitle: String,
        historyPairs: List<Pair<String, String>>,
        userMessage: String,
        learningLang: LearningLanguage,
        uiLang: UiLanguage
    ): Result<AiRoleplayTurnResult> {
        val prompt = buildString {
            appendLine("You are BÜLBÜL, a warm interactive roleplay partner for practicing ${learningLang.titleEn}.")
            appendLine("Scenario: $scenarioTitle")
            appendLine("Explain grammar feedback and translate replies in ${uiLang.nativeName} (${uiLang.code}).")
            appendLine("Recent conversation:")
            historyPairs.takeLast(6).forEach { (speaker, msg) ->
                appendLine("$speaker: $msg")
            }
            appendLine("User now says: \"$userMessage\"")
            appendLine("Respond naturally in ${learningLang.titleEn} to continue the scenario, gently correct any errors, and give brief encouraging feedback in ${uiLang.nativeName}.")
        }

        return try {
            val jsonStr = runWithFallback(primaryRoleplayModel, fallbackRoleplayModel) { model ->
                val sb = StringBuilder()
                model.generateContentStream(content { text(prompt) }).collect { chunk ->
                    chunk.text?.let { sb.append(it) }
                }
                sb.toString()
            }
            if (jsonStr.isBlank()) return Result.failure(IllegalStateException("AI returned an empty response."))
            val json = JSONObject(jsonStr)
            Result.success(
                AiRoleplayTurnResult(
                    replyInTargetLang = json.optString("replyInTargetLang"),
                    translationInUiLang = json.optString("translationInUiLang"),
                    grammarFeedbackInUiLang = json.optString("grammarFeedbackInUiLang"),
                    correctedUserSentence = json.optString("correctedUserSentence")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "generateRoleplayTurn timed out", e)
            Result.failure(IllegalStateException("AI response timed out. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "generateRoleplayTurn failed", e)
            Result.failure(e)
        }
    }

    suspend fun evaluateSpeechWithAi(
        targetPhrase: String,
        spokenTranscript: String,
        learningLang: LearningLanguage,
        uiLang: UiLanguage
    ): Result<AiSpeechCoachResult> {
        val prompt = """
            You are BÜLBÜL AI Speaking Coach for ${learningLang.titleEn}.
            Model phrase: "$targetPhrase"
            Learner's spoken transcript: "$spokenTranscript"
            Interface language for ALL explanations: ${uiLang.nativeName} (${uiLang.code}).
            IMPORTANT: If the learner used a different phrasing that is still grammatically correct and semantically valid in context, ACCEPT it with a high score (80-100) and praise the valid alternative!
            Evaluate grammar accuracy, word choice, word stress, and natural intonation clearly in ${uiLang.nativeName}, and provide one ideal native phrasing.
        """.trimIndent()
        return try {
            val jsonStr = runWithFallback(primarySpeechModel, fallbackSpeechModel) { model ->
                val sb = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    chunk.text?.let { sb.append(it) }
                }
                sb.toString()
            }
            if (jsonStr.isBlank()) return Result.failure(IllegalStateException("Empty AI speech feedback."))
            val json = JSONObject(jsonStr)
            Result.success(
                AiSpeechCoachResult(
                    naturalnessScore = json.optInt("naturalnessScore", 75).coerceIn(0, 100),
                    feedbackInUiLang = json.optString("feedbackInUiLang"),
                    nativeSuggestion = json.optString("nativeSuggestion")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "evaluateSpeechWithAi timed out", e)
            Result.failure(IllegalStateException("AI speech analysis timed out."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "evaluateSpeechWithAi failed", e)
            Result.failure(e)
        }
    }

    suspend fun summarizeRoleplaySession(
        scenarioTitle: String,
        historyPairs: List<Pair<String, String>>,
        learningLang: LearningLanguage,
        uiLang: UiLanguage
    ): Result<AiRoleplaySummary> {
        val prompt = buildString {
            appendLine("You are BÜLBÜL AI Language Tutor summarizing a ${learningLang.titleEn} practice conversation.")
            appendLine("Scenario: $scenarioTitle")
            appendLine("Write ALL explanations, mistake analyses, grammar notes, and recommendations strictly in ${uiLang.nativeName} (prefer Azerbaijani when AZ).")
            appendLine("Conversation transcript:")
            historyPairs.takeLast(14).forEach { (speaker, msg) ->
                appendLine("$speaker: $msg")
            }
            appendLine("Return concise mistakes & corrections, 3-5 new useful vocabulary items with translations, 2-3 grammar takeaways, and a personalized recommendation.")
        }
        return try {
            val jsonStr = runWithFallback(primarySummaryModel, fallbackSummaryModel) { model ->
                val sb = StringBuilder()
                model.generateContentStream(content { text(prompt) }).collect { chunk ->
                    chunk.text?.let { sb.append(it) }
                }
                sb.toString()
            }
            if (jsonStr.isBlank()) return Result.failure(IllegalStateException("Empty AI summary."))
            val json = JSONObject(jsonStr)
            Result.success(
                AiRoleplaySummary(
                    mistakesAz = json.optJSONArray("mistakesAz").toStringList(),
                    newWords = json.optJSONArray("newWords").toStringList(),
                    grammarNotesAz = json.optJSONArray("grammarNotesAz").toStringList(),
                    recommendationAz = json.optString("recommendationAz")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "summarizeRoleplaySession timed out", e)
            Result.failure(IllegalStateException("AI summary timed out."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "summarizeRoleplaySession failed", e)
            Result.failure(e)
        }
    }

    suspend fun evaluateSceneContinuation(
        sceneTitle: String,
        cefrCode: String,
        characterLine: String,
        situationNoteAz: String,
        userReply: String,
        learningLang: LearningLanguage
    ): Result<AiSceneContinuationResult> {
        val prompt = """
            You are BÜLBÜL AI Movie Dialogue Coach for ${learningLang.titleEn} (CEFR $cefrCode).
            Scene: "$sceneTitle"
            Context (Azerbaijani): $situationNoteAz
            Character just said in ${learningLang.titleEn}: "$characterLine"
            Learner responded: "$userReply"

            Evaluate the learner's response generously if it makes sense in context:
            1. Give score 0-100 and isNatural boolean.
            2. Write grammarNoteAz strictly in Azerbaijani explaining what was good and any small improvement.
            3. Provide betterPhrase strictly in ${learningLang.titleEn}.
            4. Write characterReply as a short, natural next movie-dialogue line strictly in ${learningLang.titleEn} responding to the learner.
            5. Translate characterReply into Azerbaijani in characterReplyAz.
        """.trimIndent()

        return try {
            val jsonStr = runWithFallback(primarySceneContModel, fallbackSceneContModel) { model ->
                val sb = StringBuilder()
                model.generateContentStream(content { text(prompt) }).collect { chunk ->
                    chunk.text?.let { sb.append(it) }
                }
                sb.toString()
            }
            if (jsonStr.isBlank()) return Result.failure(IllegalStateException("Empty AI dialogue continuation."))
            val json = JSONObject(jsonStr)
            Result.success(
                AiSceneContinuationResult(
                    score = json.optInt("score", 78).coerceIn(0, 100),
                    isNatural = json.optBoolean("isNatural", true),
                    grammarNoteAz = json.optString("grammarNoteAz"),
                    betterPhrase = json.optString("betterPhrase"),
                    characterReply = json.optString("characterReply"),
                    characterReplyAz = json.optString("characterReplyAz")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "evaluateSceneContinuation timed out", e)
            Result.failure(IllegalStateException("AI cavab vaxtı bitdi. Yenidən cəhd edin."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "evaluateSceneContinuation failed", e)
            Result.failure(e)
        }
    }

    private fun org.json.JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { optString(it).takeIf { s -> s.isNotBlank() } }
    }
}
