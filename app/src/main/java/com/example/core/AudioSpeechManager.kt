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
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice as AndroidTtsVoice
import android.util.Log
import com.example.data.local.AudioPlaybackMode
import com.example.data.local.EnglishAccent
import com.example.data.local.VoiceGender
import com.example.i18n.LearningLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.generationConfig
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
import kotlinx.coroutines.withTimeout
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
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
    NEURAL_AI,
    DEVICE_NEURAL
}

data class AudioEngineStatus(
    val isSynthesizing: Boolean = false,
    val isPlaying: Boolean = false,
    val activeSource: AudioSourceKind = AudioSourceKind.IDLE,
    val lastText: String = ""
)

class AudioSpeechManager(context: Context) {
    companion object {
        private const val TAG = "BulbulAudio"
        private const val NEURAL_TTS_MODEL = "gemini-3.1-flash-tts-preview"
        private const val NEURAL_TIMEOUT_MS = 12_000L
        private const val MAX_CACHE_BYTES = 32L * 1024L * 1024L
    }

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val cacheDir = File(appContext.cacheDir, "bulbul_voice_cache").apply { mkdirs() }

    private var tts: TextToSpeech? = null
    private var ttsReady = false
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

    init {
        tts = TextToSpeech(appContext) { status ->
            ttsReady = (status == TextToSpeech.SUCCESS)
            if (!ttsReady) {
                Log.w(TAG, "Device TextToSpeech init failed with status $status")
            }
        }
    }

    fun updateVoicePreferences(
        accent: EnglishAccent,
        gender: VoiceGender,
        preferNeural: Boolean
    ) {
        this.englishAccent = accent
        this.voiceGender = gender
        this.preferNeuralVoice = preferNeural
    }

    fun speak(
        text: String,
        language: LearningLanguage,
        rate: Float = 1.0f,
        genderOverride: VoiceGender? = null
    ) {
        val cleaned = text.trim()
        if (cleaned.isBlank()) return
        stopSpeaking()
        val chosenGender = genderOverride ?: voiceGender
        activePlayJob = scope.launch {
            playSingleSegment(cleaned, language, rate.coerceIn(0.60f, 1.40f), chosenGender)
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
        val chosenGender = genderOverride ?: voiceGender
        val safeRate = rate.coerceIn(0.60f, 1.40f)
        activePlayJob = scope.launch {
            val voiceName = if (chosenGender == VoiceGender.FEMALE) "Kore" else "Charon"
            if (preferNeuralVoice && cleaned.length <= 420) {
                val cached = cacheFileFor(cleaned, bcp47, voiceName)
                if (cached.exists() && cached.length() > 44L) {
                    _audioStatus.value = AudioEngineStatus(false, true, AudioSourceKind.NEURAL_AI, cleaned)
                    if (playAudioFile(cached, safeRate)) {
                        _audioStatus.value = AudioEngineStatus(activeSource = AudioSourceKind.IDLE)
                        return@launch
                    }
                }
                _audioStatus.value = AudioEngineStatus(true, false, AudioSourceKind.NEURAL_AI, cleaned)
                val synthesized = synthesizeNeuralAudioToCache(cleaned, bcp47, voiceName, cached)
                if (synthesized != null && synthesized.exists()) {
                    _audioStatus.value = AudioEngineStatus(false, true, AudioSourceKind.NEURAL_AI, cleaned)
                    if (playAudioFile(synthesized, safeRate)) {
                        _audioStatus.value = AudioEngineStatus(activeSource = AudioSourceKind.IDLE)
                        return@launch
                    }
                }
            }
            _audioStatus.value = AudioEngineStatus(false, true, AudioSourceKind.DEVICE_NEURAL, cleaned)
            speakWithDeviceLocale(cleaned, bcp47, safeRate, chosenGender)
            val estMs = ((cleaned.length * 65L) / safeRate.coerceAtLeast(0.6f)).toLong().coerceIn(450L, 4500L)
            delay(estMs)
            _audioStatus.value = AudioEngineStatus(activeSource = AudioSourceKind.IDLE)
        }
    }

    private fun speakWithDeviceLocale(
        text: String,
        bcp47: String,
        rate: Float,
        gender: VoiceGender
    ) {
        val engine = tts ?: return
        if (!ttsReady || text.isBlank()) return
        val locale = Locale.forLanguageTag(bcp47)
        engine.language = locale
        runCatching {
            val voices = engine.voices.orEmpty()
            val matching = voices.filter { v ->
                v.locale.language.equals(locale.language, ignoreCase = true)
            }
            val best = matching.maxByOrNull { scoreDeviceVoice(it, gender) }
            if (best != null) engine.voice = best
        }
        engine.setPitch(if (gender == VoiceGender.MALE) 0.94f else 1.03f)
        engine.setSpeechRate(rate.coerceIn(0.55f, 1.45f))
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "bulbul_${System.currentTimeMillis()}")
    }

    fun speakWithMode(
        text: String,
        language: LearningLanguage,
        mode: AudioPlaybackMode
    ) {
        val cleaned = text.trim()
        if (cleaned.isBlank()) return
        stopSpeaking()
        activePlayJob = scope.launch {
            when (mode) {
                AudioPlaybackMode.NORMAL -> {
                    playSingleSegment(cleaned, language, 1.0f, voiceGender)
                }
                AudioPlaybackMode.SLOW -> {
                    playSingleSegment(cleaned, language, 0.74f, voiceGender)
                }
                AudioPlaybackMode.WORD_BY_WORD -> {
                    val words = cleaned.split(Regex("\\s+")).filter { it.isNotBlank() }.take(18)
                    for (w in words) {
                        playSingleSegment(w, language, 0.85f, voiceGender)
                        delay(280L)
                    }
                }
                AudioPlaybackMode.CHUNKED -> {
                    val chunks = splitIntoNaturalChunks(cleaned)
                    for (chunk in chunks) {
                        playSingleSegment(chunk, language, 0.90f, voiceGender)
                        delay(360L)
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
        activePlayJob = scope.launch {
            for ((line, gender) in turns) {
                val clean = line.trim()
                if (clean.isNotBlank()) {
                    playSingleSegment(clean, language, rate, gender)
                    delay(320L)
                }
            }
        }
    }

    private fun splitIntoNaturalChunks(text: String): List<String> {
        val punctuationChunks = text.split(Regex("(?<=[,.!?;:])\\s+")).filter { it.isNotBlank() }
        if (punctuationChunks.size > 1) return punctuationChunks
        val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.size <= 4) return listOf(text)
        return words.chunked(3).map { it.joinToString(" ") }
    }

    private suspend fun playSingleSegment(
        text: String,
        language: LearningLanguage,
        rate: Float,
        gender: VoiceGender
    ) {
        val bcp47 = resolveBcp47(language)
        val voiceName = resolveGeminiVoiceName(language, gender)

        if (preferNeuralVoice && text.length <= 420) {
            val cached = cacheFileFor(text, bcp47, voiceName)
            if (cached.exists() && cached.length() > 44L) {
                _audioStatus.value = AudioEngineStatus(
                    isSynthesizing = false,
                    isPlaying = true,
                    activeSource = AudioSourceKind.NEURAL_AI,
                    lastText = text
                )
                val ok = playAudioFile(cached, rate)
                if (ok) {
                    _audioStatus.value = AudioEngineStatus(activeSource = AudioSourceKind.IDLE)
                    return
                }
            }

            _audioStatus.value = AudioEngineStatus(
                isSynthesizing = true,
                isPlaying = false,
                activeSource = AudioSourceKind.NEURAL_AI,
                lastText = text
            )
            val synthesized = synthesizeNeuralAudioToCache(text, bcp47, voiceName, cached)
            if (synthesized != null && synthesized.exists()) {
                _audioStatus.value = AudioEngineStatus(
                    isSynthesizing = false,
                    isPlaying = true,
                    activeSource = AudioSourceKind.NEURAL_AI,
                    lastText = text
                )
                val ok = playAudioFile(synthesized, rate)
                if (ok) {
                    _audioStatus.value = AudioEngineStatus(activeSource = AudioSourceKind.IDLE)
                    return
                }
            }
        }

        // Seamless offline / fallback: highest quality on-device neural Android TTS voice
        _audioStatus.value = AudioEngineStatus(
            isSynthesizing = false,
            isPlaying = true,
            activeSource = AudioSourceKind.DEVICE_NEURAL,
            lastText = text
        )
        speakWithBestDeviceVoice(text, language, rate, gender)
        // Allow short duration estimate before marking idle
        val estMs = ((text.length * 65L) / rate.coerceAtLeast(0.6f)).toLong().coerceIn(450L, 4500L)
        delay(estMs)
        _audioStatus.value = AudioEngineStatus(activeSource = AudioSourceKind.IDLE)
    }

    @OptIn(PublicPreviewAPI::class)
    private suspend fun synthesizeNeuralAudioToCache(
        text: String,
        bcp47: String,
        voiceName: String,
        targetFile: File
    ): File? = withContext(Dispatchers.IO) {
        try {
            val model = Firebase.ai.generativeModel(
                modelName = NEURAL_TTS_MODEL,
                generationConfig = generationConfig {
                    responseModalities = listOf(ResponseModality.AUDIO)
                    speechConfig = SpeechConfig(
                        voice = Voice(voiceName),
                        languageCode = bcp47
                    )
                }
            )
            val prompt = "Read aloud naturally with authentic native pronunciation and clear intonation, without adding any commentary:\n$text"
            val response = withTimeout(NEURAL_TIMEOUT_MS) {
                model.generateContent(prompt)
            }
            val audioPart = response.candidates
                .firstOrNull()
                ?.content
                ?.parts
                ?.filterIsInstance<InlineDataPart>()
                ?.firstOrNull()
                ?: return@withContext null

            val rawBytes = audioPart.inlineData
            if (rawBytes.isEmpty()) return@withContext null

            val mime = audioPart.mimeType.lowercase(Locale.ROOT)
            val finalBytes = if (mime.contains("l16") || mime.contains("pcm")) {
                val sampleRate = Regex("rate=(\\d+)").find(mime)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 24000
                wrapPcm16MonoToWav(rawBytes, sampleRate)
            } else {
                rawBytes
            }

            val tmp = File(cacheDir, "${targetFile.name}.${System.nanoTime()}.tmp")
            try {
                tmp.writeBytes(finalBytes)
                if (targetFile.exists()) targetFile.delete()
                if (!tmp.renameTo(targetFile)) {
                    tmp.copyTo(targetFile, overwrite = true)
                    tmp.delete()
                }
            } catch (io: Throwable) {
                tmp.delete()
                throw io
            }
            pruneCacheIfNeeded()
            targetFile
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Log.w(TAG, "Gemini Neural TTS fallback to device voice: ${t.message}")
            null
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

    private fun speakWithBestDeviceVoice(
        text: String,
        language: LearningLanguage,
        rate: Float,
        gender: VoiceGender
    ) {
        val engine = tts ?: return
        if (!ttsReady || text.isBlank()) return
        val locale = resolveLocale(language)
        engine.language = locale
        runCatching {
            val voices = engine.voices.orEmpty()
            val matching = voices.filter { v ->
                v.locale.language.equals(locale.language, ignoreCase = true) &&
                    (language != LearningLanguage.EN || v.locale.country.equals(locale.country, ignoreCase = true))
            }.ifEmpty {
                voices.filter { it.locale.language.equals(locale.language, ignoreCase = true) }
            }
            val best = matching.maxByOrNull { scoreDeviceVoice(it, gender) }
            if (best != null) {
                engine.voice = best
            }
        }
        engine.setPitch(if (gender == VoiceGender.MALE) 0.94f else 1.03f)
        engine.setSpeechRate(rate.coerceIn(0.55f, 1.45f))
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "bulbul_${System.currentTimeMillis()}")
    }

    private fun scoreDeviceVoice(v: AndroidTtsVoice, gender: VoiceGender): Int {
        var s = v.quality
        val n = v.name.lowercase(Locale.ROOT)
        if ("neural" in n || "wavenet" in n || "network" in n || "studio" in n) s += 400
        if (!v.isNetworkConnectionRequired) s += 80
        val wantsMale = gender == VoiceGender.MALE
        if (wantsMale && ("male" in n || "-b-" in n || "-d-" in n || "m-" in n)) s += 150
        if (!wantsMale && ("female" in n || "-a-" in n || "-c-" in n || "-f-" in n)) s += 150
        return s
    }

    private fun resolveBcp47(language: LearningLanguage): String = when (language) {
        LearningLanguage.EN -> englishAccent.bcp47
        LearningLanguage.DE -> "de-DE"
        LearningLanguage.RU -> "ru-RU"
    }

    private fun resolveLocale(language: LearningLanguage): Locale = when (language) {
        LearningLanguage.EN -> if (englishAccent == EnglishAccent.UK) Locale.UK else Locale.US
        LearningLanguage.DE -> Locale.GERMANY
        LearningLanguage.RU -> Locale.forLanguageTag("ru-RU")
    }

    private fun resolveGeminiVoiceName(language: LearningLanguage, gender: VoiceGender): String =
        when (gender) {
            VoiceGender.FEMALE -> if (language == LearningLanguage.DE) "Aoede" else "Kore"
            VoiceGender.MALE -> if (language == LearningLanguage.RU) "Puck" else "Charon"
        }

    private fun cacheFileFor(text: String, bcp47: String, voiceName: String): File {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$bcp47|$voiceName|$text".toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { "%02x".format(it) }.take(32)
        return File(cacheDir, "$hex.wav")
    }

    private fun pruneCacheIfNeeded() {
        val files = cacheDir.listFiles()?.filter { it.isFile } ?: return
        var total = files.sumOf { it.length() }
        if (total <= MAX_CACHE_BYTES) return
        for (f in files.sortedBy { it.lastModified() }) {
            if (total <= MAX_CACHE_BYTES * 3 / 4) break
            total -= f.length()
            f.delete()
        }
    }

    private fun wrapPcm16MonoToWav(pcmData: ByteArray, sampleRate: Int): ByteArray {
        val channels = 1
        val bitsPerSample = 16
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val dataSize = pcmData.size
        val chunkSize = 36 + dataSize
        val out = ByteArrayOutputStream(44 + dataSize)
        fun writeAscii(s: String) = out.write(s.toByteArray(Charsets.US_ASCII))
        fun writeIntLE(v: Int) {
            out.write(v and 0xFF)
            out.write((v shr 8) and 0xFF)
            out.write((v shr 16) and 0xFF)
            out.write((v shr 24) and 0xFF)
        }
        fun writeShortLE(v: Int) {
            out.write(v and 0xFF)
            out.write((v shr 8) and 0xFF)
        }
        writeAscii("RIFF")
        writeIntLE(chunkSize)
        writeAscii("WAVE")
        writeAscii("fmt ")
        writeIntLE(16)
        writeShortLE(1) // PCM
        writeShortLE(channels)
        writeIntLE(sampleRate)
        writeIntLE(byteRate)
        writeShortLE(channels * bitsPerSample / 8)
        writeShortLE(bitsPerSample)
        writeAscii("data")
        writeIntLE(dataSize)
        out.write(pcmData)
        return out.toByteArray()
    }

    private fun releaseMediaPlayer() {
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    fun stopSpeaking() {
        activePlayJob?.cancel()
        activePlayJob = null
        releaseMediaPlayer()
        tts?.stop()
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
            .split(Regex("\\s+"))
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
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
