package com.example.core

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import com.example.data.local.AudioPlaybackMode
import com.example.data.local.EnglishAccent
import com.example.data.local.VoiceGender
import com.example.i18n.LearningLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileNotFoundException
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.max
import kotlin.math.min

data class SpeechRecognitionState(
    val isListening: Boolean = false,
    val partialText: String = "",
    val finalText: String = "",
    val error: String? = null
)

data class PronunciationResult(
    val targetPhrase: String,
    val spokenPhrase: String,
    val scorePercent: Int,
    val matchedWords: List<Pair<String, Boolean>>
)

enum class AudioSourceKind {
    IDLE,
    LOCAL_ASSET,
    ERROR
}

data class AudioEngineStatus(
    val isSynthesizing: Boolean = false,
    val isPlaying: Boolean = false,
    val activeSource: AudioSourceKind = AudioSourceKind.IDLE,
    val lastText: String = "",
    val errorMessage: String? = null
)

/**
 * Plays pre-generated natural Edge TTS MP3 files bundled directly inside the APK
 * under `assets/audio/{lang}/...`, indexed by `assets/audio/manifest.json` where
 * `manifest[lang][text]` maps to a path like `"/audio/en/abc.mp3"`.
 *
 * Strictly NO external TTS server, NO Gemini TTS, NO Web Speech API, and
 * NO robotic Android TextToSpeech fallback. If an MP3 is missing, an explicit
 * error message is surfaced instead.
 */
class AudioSpeechManager(context: Context) {
    companion object {
        private const val TAG = "BulbulAudio"
        private const val MANIFEST_ASSET_PATH = "audio/manifest.json"
        private val WHITESPACE_REGEX = Regex("\\s+")

        /**
         * Edge TTS voice mapping for every language present in the app
         * (7 LearningLanguage courses + 2 UI-only languages: az, fr).
         */
        val EDGE_VOICE_MAP: Map<String, String> = mapOf(
            // Learning languages
            "en" to "en-US-JennyNeural",
            "tr" to "tr-TR-EmelNeural",
            "de" to "de-DE-KatjaNeural",
            "ru" to "ru-RU-SvetlanaNeural",
            "es" to "es-ES-ElviraNeural",
            "el" to "el-GR-AthinaNeural",
            "it" to "it-IT-ElsaNeural",
            // UI-only languages
            "az" to "az-AZ-BanuNeural",
            "fr" to "fr-FR-DeniseNeural"
        )
    }

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val tempAudioDir = File(appContext.cacheDir, "bulbul_asset_mp3_tmp").apply { mkdirs() }

    @Volatile
    private var manifestCache: Map<String, Map<String, String>>? = null

    @Volatile
    private var normalizedManifestCache: Map<String, Map<String, String>>? = null

    private var speechRecognizer: SpeechRecognizer? = null
    private var mediaPlayer: MediaPlayer? = null
    private var activePlayJob: Job? = null

    @Volatile
    var englishAccent: EnglishAccent = EnglishAccent.US
        private set

    @Volatile
    var voiceGender: VoiceGender = VoiceGender.FEMALE
        private set

    @Volatile
    var preferNeuralVoice: Boolean = true
        private set

    private val _speechState = MutableStateFlow(SpeechRecognitionState())
    val speechState: StateFlow<SpeechRecognitionState> = _speechState.asStateFlow()

    private val _audioStatus = MutableStateFlow(AudioEngineStatus())
    val audioStatus: StateFlow<AudioEngineStatus> = _audioStatus.asStateFlow()

    fun updateVoicePreferences(
        accent: EnglishAccent,
        gender: VoiceGender,
        preferNeural: Boolean
    ) {
        this.englishAccent = accent
        this.voiceGender = gender
        this.preferNeuralVoice = preferNeural
    }

    fun clearAudioError() {
        val current = _audioStatus.value
        if (current.errorMessage != null) {
            _audioStatus.value = current.copy(
                activeSource = if (current.activeSource == AudioSourceKind.ERROR) AudioSourceKind.IDLE else current.activeSource,
                errorMessage = null
            )
        }
    }

    fun voiceForLang(langCode: String): String? = EDGE_VOICE_MAP[normalizeLangCode(langCode)]

    fun speak(
        text: String,
        language: LearningLanguage,
        rate: Float = 1.0f,
        genderOverride: VoiceGender? = null
    ) {
        val cleaned = text.trim()
        if (cleaned.isBlank()) return
        stopSpeaking()
        val safeRate = rate.coerceIn(0.60f, 1.40f)
        activePlayJob = scope.launch {
            playSingleSegment(cleaned, resolveLangCode(language), safeRate)
        }
    }

    fun speakWithBcp47(
        text: String,
        bcp47: String,
        rate: Float = 1.0f,
        genderOverride: VoiceGender? = null
    ) {
        val cleaned = text.trim()
        if (cleaned.isBlank()) return
        stopSpeaking()
        val safeRate = rate.coerceIn(0.60f, 1.40f)
        activePlayJob = scope.launch {
            playSingleSegment(cleaned, normalizeLangCode(bcp47), safeRate)
        }
    }

    fun speakWithMode(
        text: String,
        language: LearningLanguage,
        mode: AudioPlaybackMode
    ) {
        val cleaned = text.trim()
        if (cleaned.isBlank()) return
        stopSpeaking()
        val langCode = resolveLangCode(language)
        activePlayJob = scope.launch {
            when (mode) {
                AudioPlaybackMode.NORMAL -> {
                    playSingleSegment(cleaned, langCode, 1.0f)
                }
                AudioPlaybackMode.SLOW -> {
                    playSingleSegment(cleaned, langCode, 0.74f)
                }
                AudioPlaybackMode.WORD_BY_WORD -> {
                    // Play the full sentence if bundled, otherwise try word-by-word
                    val words = cleaned.split(WHITESPACE_REGEX).filter { it.isNotBlank() }.take(18)
                    val anyWordInManifest = words.any { lookupAssetPathSync(it, langCode) != null }
                    if (anyWordInManifest) {
                        for (w in words) {
                            val ok = playSingleSegment(w, langCode, 0.85f)
                            if (!ok) break
                            delay(280L)
                        }
                    } else {
                        playSingleSegment(cleaned, langCode, 0.82f)
                    }
                }
                AudioPlaybackMode.CHUNKED -> {
                    val chunks = splitIntoNaturalChunks(cleaned)
                    val allChunksBundled = chunks.all { lookupAssetPathSync(it, langCode) != null }
                    if (allChunksBundled) {
                        for (chunk in chunks) {
                            val ok = playSingleSegment(chunk, langCode, 0.90f)
                            if (!ok) break
                            delay(360L)
                        }
                    } else {
                        playSingleSegment(cleaned, langCode, 0.88f)
                    }
                }
            }
        }
    }

    fun speakDialogue(
        turns: List<Pair<String, VoiceGender>>,
        language: LearningLanguage,
        rate: Float = 1.0f
    ) {
        if (turns.isEmpty()) return
        stopSpeaking()
        val langCode = resolveLangCode(language)
        val safeRate = rate.coerceIn(0.60f, 1.40f)
        activePlayJob = scope.launch {
            for ((line, _) in turns) {
                val clean = line.trim()
                if (clean.isNotBlank()) {
                    val ok = playSingleSegment(clean, langCode, safeRate)
                    if (!ok) break
                    delay(320L)
                }
            }
        }
    }

    private fun splitIntoNaturalChunks(text: String): List<String> {
        val punctuationChunks = text.split(Regex("(?<=[,.!?;:])\\s+")).filter { it.isNotBlank() }
        if (punctuationChunks.size > 1) return punctuationChunks
        val words = text.split(WHITESPACE_REGEX).filter { it.isNotBlank() }
        if (words.size <= 4) return listOf(text)
        return words.chunked(3).map { it.joinToString(" ") }
    }

    suspend fun hasLocalAudio(text: String, langCode: String): Boolean = withContext(Dispatchers.IO) {
        ensureManifestLoaded()
        lookupAssetPathSync(text, normalizeLangCode(langCode)) != null
    }

    suspend fun manifestEntryCount(langCode: String): Int = withContext(Dispatchers.IO) {
        ensureManifestLoaded()
        manifestCache?.get(normalizeLangCode(langCode))?.size ?: 0
    }

    private fun ensureManifestLoaded() {
        if (manifestCache != null) return
        synchronized(this) {
            if (manifestCache != null) return
            val exactMap = mutableMapOf<String, MutableMap<String, String>>()
            val normMap = mutableMapOf<String, MutableMap<String, String>>()
            try {
                val jsonText = appContext.assets.open(MANIFEST_ASSET_PATH)
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                val root = JSONObject(jsonText)
                val langKeys = root.keys()
                while (langKeys.hasNext()) {
                    val lang = langKeys.next().trim().lowercase(Locale.ROOT)
                    val obj = root.optJSONObject(lang) ?: continue
                    val exactLang = exactMap.getOrPut(lang) { mutableMapOf() }
                    val normLang = normMap.getOrPut(lang) { mutableMapOf() }
                    val textKeys = obj.keys()
                    while (textKeys.hasNext()) {
                        val phrase = textKeys.next()
                        val rawPath = obj.optString(phrase, "").trim()
                        val safeAssetPath = sanitizeAudioAssetPath(rawPath) ?: continue
                        exactLang[phrase] = safeAssetPath
                        normLang[normalizeKey(phrase)] = safeAssetPath
                    }
                }
            } catch (e: FileNotFoundException) {
                Log.w(TAG, "Audio manifest missing at assets/$MANIFEST_ASSET_PATH")
            } catch (t: Throwable) {
                Log.e(TAG, "Failed parsing $MANIFEST_ASSET_PATH: ${t.message}")
            }
            manifestCache = exactMap
            normalizedManifestCache = normMap
        }
    }

    /**
     * Converts a manifest path like `"/audio/en/abc.mp3"` to an APK asset path `"audio/en/abc.mp3"`.
     * Rejects path traversal (`..`), backslashes, and paths outside `audio/`.
     */
    private fun sanitizeAudioAssetPath(rawPath: String): String? {
        if (rawPath.isBlank()) return null
        if (rawPath.contains('\\') || rawPath.contains('\u0000')) return null
        val trimmed = rawPath.removePrefix("/").trim()
        if (!trimmed.startsWith("audio/") || !trimmed.lowercase(Locale.ROOT).endsWith(".mp3")) return null
        if (trimmed.split('/').any { it.isEmpty() || it == "." || it == ".." }) return null
        return trimmed
    }

    private fun normalizeKey(text: String): String =
        text.trim().replace(WHITESPACE_REGEX, " ").lowercase(Locale.ROOT)

    private fun lookupAssetPathSync(text: String, langCode: String): String? {
        val exact = manifestCache?.get(langCode) ?: return null
        exact[text]?.let { return it }
        val trimmed = text.trim()
        exact[trimmed]?.let { return it }
        return normalizedManifestCache?.get(langCode)?.get(normalizeKey(trimmed))
    }

    private suspend fun playSingleSegment(
        text: String,
        langCode: String,
        rate: Float
    ): Boolean {
        if (!EDGE_VOICE_MAP.containsKey(langCode)) {
            setErrorState(text, "Bu dil üçün səs dəstəklənmir: $langCode")
            return false
        }

        val assetPath = withContext(Dispatchers.IO) {
            ensureManifestLoaded()
            lookupAssetPathSync(text, langCode)
        }

        if (assetPath == null) {
            setErrorState(
                text,
                "Bu mətn üçün audio faylı tapılmadı (assets/audio/manifest.json → \"$langCode\")."
            )
            return false
        }

        _audioStatus.value = AudioEngineStatus(
            isSynthesizing = false,
            isPlaying = true,
            activeSource = AudioSourceKind.LOCAL_ASSET,
            lastText = text
        )

        return try {
            val played = playBundledMp3(assetPath, rate)
            if (played) {
                _audioStatus.value = AudioEngineStatus(activeSource = AudioSourceKind.IDLE)
                true
            } else {
                setErrorState(text, "Audio faylı oxudula bilmədi: /$assetPath")
                false
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: FileNotFoundException) {
            setErrorState(text, "Audio faylı APK-da tapılmadı: assets/$assetPath")
            false
        } catch (t: Throwable) {
            setErrorState(text, "Audio xətası: ${t.message ?: t::class.simpleName}")
            false
        }
    }

    private suspend fun playBundledMp3(assetPath: String, rate: Float): Boolean {
        // First try zero-copy AssetFileDescriptor (works when MP3 is stored uncompressed in APK)
        val afdPlayed = tryPlayWithAssetFd(assetPath, rate)
        if (afdPlayed != null) return afdPlayed

        // Fallback if AAPT compressed the asset: extract to temp cache file and play
        val extracted = withContext(Dispatchers.IO) {
            val safeName = assetPath.replace('/', '_')
            val outFile = File(tempAudioDir, safeName)
            if (!outFile.exists() || outFile.length() < 100L) {
                appContext.assets.open(assetPath).use { input ->
                    outFile.outputStream().use { output -> input.copyTo(output) }
                }
            }
            outFile
        }
        return playAudioFile(extracted, rate)
    }

    private suspend fun tryPlayWithAssetFd(assetPath: String, rate: Float): Boolean? =
        suspendCancellableCoroutine { cont ->
            val afd = try {
                appContext.assets.openFd(assetPath)
            } catch (fnf: FileNotFoundException) {
                // Asset truly missing — propagate explicitly
                cont.resumeWith(Result.failure(fnf))
                return@suspendCancellableCoroutine
            } catch (_: Throwable) {
                // Asset is compressed inside APK — return null so caller copies to temp file
                cont.resume(null)
                return@suspendCancellableCoroutine
            }

            try {
                releaseMediaPlayer()
                val mp = MediaPlayer()
                mediaPlayer = mp
                mp.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                mp.setOnPreparedListener { player ->
                    runCatching {
                        if (rate != 1.0f) {
                            player.playbackParams = PlaybackParams().setSpeed(rate.coerceIn(0.60f, 1.40f))
                        }
                    }
                    player.start()
                }
                mp.setOnCompletionListener { player ->
                    if (mediaPlayer === player) releaseMediaPlayer()
                    if (cont.isActive) cont.resume(true)
                }
                mp.setOnErrorListener { player, _, _ ->
                    if (mediaPlayer === player) releaseMediaPlayer()
                    if (cont.isActive) cont.resume(false)
                    true
                }
                cont.invokeOnCancellation {
                    if (mediaPlayer === mp) releaseMediaPlayer()
                }
                mp.prepareAsync()
            } catch (t: Throwable) {
                runCatching { afd.close() }
                Log.w(TAG, "MediaPlayer AssetFD error: ${t.message}")
                releaseMediaPlayer()
                if (cont.isActive) cont.resume(false)
            }
        }

    private suspend fun playAudioFile(file: File, rate: Float): Boolean =
        suspendCancellableCoroutine { cont ->
            try {
                releaseMediaPlayer()
                val mp = MediaPlayer()
                mediaPlayer = mp
                mp.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                mp.setDataSource(file.absolutePath)
                mp.setOnPreparedListener { player ->
                    runCatching {
                        if (rate != 1.0f) {
                            player.playbackParams = PlaybackParams().setSpeed(rate.coerceIn(0.60f, 1.40f))
                        }
                    }
                    player.start()
                }
                mp.setOnCompletionListener { player ->
                    if (mediaPlayer === player) releaseMediaPlayer()
                    if (cont.isActive) cont.resume(true)
                }
                mp.setOnErrorListener { player, _, _ ->
                    if (mediaPlayer === player) releaseMediaPlayer()
                    if (cont.isActive) cont.resume(false)
                    true
                }
                cont.invokeOnCancellation {
                    if (mediaPlayer === mp) releaseMediaPlayer()
                }
                mp.prepareAsync()
            } catch (t: Throwable) {
                Log.w(TAG, "MediaPlayer error: ${t.message}")
                releaseMediaPlayer()
                if (cont.isActive) cont.resume(false)
            }
        }

    private fun setErrorState(text: String, message: String) {
        Log.w(TAG, "Local asset audio error: $message")
        _audioStatus.value = AudioEngineStatus(
            isSynthesizing = false,
            isPlaying = false,
            activeSource = AudioSourceKind.ERROR,
            lastText = text,
            errorMessage = message
        )
    }

    private fun resolveLangCode(language: LearningLanguage): String = when (language) {
        LearningLanguage.EN -> "en"
        LearningLanguage.DE -> "de"
        LearningLanguage.RU -> "ru"
        LearningLanguage.TR -> "tr"
        LearningLanguage.ES -> "es"
        LearningLanguage.IT -> "it"
        LearningLanguage.EL -> "el"
    }

    private fun normalizeLangCode(raw: String): String =
        raw.trim().lowercase(Locale.ROOT).split('-', '_').firstOrNull().orEmpty()

    private fun resolveBcp47(language: LearningLanguage): String = when (language) {
        LearningLanguage.EN -> englishAccent.bcp47
        LearningLanguage.DE -> "de-DE"
        LearningLanguage.RU -> "ru-RU"
        LearningLanguage.TR -> "tr-TR"
        LearningLanguage.ES -> "es-ES"
        LearningLanguage.IT -> "it-IT"
        LearningLanguage.EL -> "el-GR"
    }

    private fun releaseMediaPlayer() {
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
    }

    fun stopSpeaking() {
        activePlayJob?.cancel()
        activePlayJob = null
        releaseMediaPlayer()
        _audioStatus.value = AudioEngineStatus(activeSource = AudioSourceKind.IDLE)
    }

    fun startListening(language: LearningLanguage, onFinalResult: (String) -> Unit) {
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            _speechState.value = SpeechRecognitionState(
                isListening = false,
                error = "Speech recognition service unavailable on this device."
            )
            return
        }
        stopListening()
        val recognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
        speechRecognizer = recognizer
        _speechState.value = SpeechRecognitionState(isListening = true)

        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _speechState.value = _speechState.value.copy(isListening = true, error = null)
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                _speechState.value = _speechState.value.copy(isListening = false)
            }
            override fun onError(error: Int) {
                val msg = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "No speech matched. Try speaking clearly."
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Listening timed out. Tap mic to retry."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission required."
                    else -> "Speech recognition error ($error)"
                }
                _speechState.value = SpeechRecognitionState(isListening = false, error = msg)
            }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val best = matches?.firstOrNull().orEmpty()
                _speechState.value = SpeechRecognitionState(isListening = false, finalText = best)
                if (best.isNotBlank()) onFinalResult(best)
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val partial = matches?.firstOrNull().orEmpty()
                if (partial.isNotBlank()) {
                    _speechState.value = _speechState.value.copy(partialText = partial)
                }
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, resolveBcp47(language))
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        try {
            recognizer.startListening(intent)
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to start SpeechRecognizer: ${t.message}")
            runCatching { recognizer.destroy() }
            speechRecognizer = null
            _speechState.value = SpeechRecognitionState(
                isListening = false,
                error = "Speech recognition failed to start. Check microphone permission."
            )
        }
    }

    fun stopListening() {
        val current = speechRecognizer
        speechRecognizer = null
        if (current != null) {
            runCatching { current.stopListening() }
            runCatching { current.destroy() }
        }
        _speechState.value = _speechState.value.copy(isListening = false)
    }

    fun evaluatePronunciation(target: String, spoken: String): PronunciationResult {
        val normTarget = normalizeTokens(target)
        val normSpoken = normalizeTokens(spoken)
        if (normTarget.isEmpty()) {
            return PronunciationResult(target, spoken, 0, emptyList())
        }
        val matched = normTarget.map { tWord ->
            val ok = normSpoken.any { sWord ->
                sWord == tWord || similarity(tWord, sWord) >= 0.72f
            }
            tWord to ok
        }
        val fullSim = similarity(normTarget.joinToString(" "), normSpoken.joinToString(" "))
        val wordRatio = matched.count { it.second }.toFloat() / matched.size.toFloat()
        val score = ((fullSim * 0.45f + wordRatio * 0.55f) * 100f).toInt().coerceIn(0, 100)
        return PronunciationResult(target, spoken, score, matched)
    }

    private fun normalizeTokens(s: String): List<String> =
        s.lowercase()
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .split(WHITESPACE_REGEX)
            .filter { it.isNotBlank() }

    private fun similarity(a: String, b: String): Float {
        if (a == b) return 1f
        val maxLen = max(a.length, b.length)
        if (maxLen == 0) return 1f
        val dist = levenshtein(a, b)
        return (1f - dist.toFloat() / maxLen.toFloat()).coerceIn(0f, 1f)
    }

    private fun levenshtein(a: String, b: String): Int {
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = min(
                    min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        return dp[a.length][b.length]
    }

    fun release() {
        stopSpeaking()
        stopListening()
        scope.cancel()
    }
}
