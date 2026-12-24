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
import android.speech.tts.UtteranceProgressListener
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
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.io.File
import java.io.FileNotFoundException
import java.security.MessageDigest
import java.util.Locale
import java.util.UUID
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
    EDGE_TTS_CACHE,
    EDGE_TTS_LIVE,
    DEVICE_TTS,
    ERROR
}

data class AudioEngineStatus(
    val isSynthesizing: Boolean = false,
    val isPlaying: Boolean = false,
    val activeSource: AudioSourceKind = AudioSourceKind.IDLE,
    val activeVoice: String = "",
    val lastText: String = "",
    val errorMessage: String? = null,
    val isNetworkError: Boolean = false,
    val cacheSizeBytes: Long = 0L
)

/**
 * Multi-tier natural speech engine for BÜLBÜL:
 * 1. Bundled MP3 inside `assets/audio/{lang}/...` via `assets/audio/manifest.json` (if present).
 * 2. Persistent disk cache of previously synthesized Microsoft Edge Neural TTS MP3 files
 *    keyed by `(voiceName, ratePercent, normalizedText)`.
 * 3. Live Microsoft Edge Neural TTS WebSocket synthesis ([EdgeTtsClient]) — natural human voices,
 *    zero API keys, supports male/female voices, all 10 languages, and adjustable speed (-10% default).
 * 4. Offline Android [TextToSpeech] fallback when offline or if Edge TTS cannot be reached,
 *    while clearly surfacing internet / missing-voice errors without freezing the UI.
 */
class AudioSpeechManager(context: Context) {
    companion object {
        private const val TAG = "BulbulAudio"
        private const val MANIFEST_ASSET_PATH = "audio/manifest.json"
        private const val EDGE_TTS_TIMEOUT_MS = 14_000L
        private val WHITESPACE_REGEX = Regex("\\s+")

        /**
         * Primary Edge TTS female default voice mapping for all 10 supported languages.
         */
        val EDGE_VOICE_MAP: Map<String, String> =
            EdgeTtsClient.VOICE_CATALOG.associate { it.code to it.femaleVoice }
    }

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val tempAudioDir = File(appContext.cacheDir, "bulbul_asset_mp3_tmp").apply { mkdirs() }
    private val edgeCacheDir = File(appContext.cacheDir, "bulbul_edge_tts_mp3").apply { mkdirs() }

    @Volatile
    private var manifestCache: Map<String, Map<String, String>>? = null

    @Volatile
    private var normalizedManifestCache: Map<String, Map<String, String>>? = null

    private var speechRecognizer: SpeechRecognizer? = null
    private var mediaPlayer: MediaPlayer? = null
    private var activePlayJob: Job? = null

    @Volatile
    private var deviceTts: TextToSpeech? = null

    @Volatile
    private var deviceTtsReady: Boolean = false

    @Volatile
    var englishAccent: EnglishAccent = EnglishAccent.US
        private set

    @Volatile
    var voiceGender: VoiceGender = VoiceGender.FEMALE
        private set

    @Volatile
    var preferNeuralVoice: Boolean = false
        private set

    @Volatile
    var speechRatePercent: Int = 0
        private set

    private val _speechState = MutableStateFlow(SpeechRecognitionState())
    val speechState: StateFlow<SpeechRecognitionState> = _speechState.asStateFlow()

    private val _audioStatus = MutableStateFlow(AudioEngineStatus())
    val audioStatus: StateFlow<AudioEngineStatus> = _audioStatus.asStateFlow()

    init {
        initDeviceTts()
        refreshCacheSizeAsync()
    }

    private fun initDeviceTts() {
        runCatching {
            deviceTts = TextToSpeech(appContext) { status ->
                deviceTtsReady = status == TextToSpeech.SUCCESS
            }
        }.onFailure {
            Log.w(TAG, "Device TTS init unavailable: ${it.message}")
        }
    }

    fun updateVoicePreferences(
        accent: EnglishAccent,
        gender: VoiceGender,
        preferNeural: Boolean,
        speechRatePercent: Int = this.speechRatePercent
    ) {
        this.englishAccent = accent
        this.voiceGender = gender
        this.preferNeuralVoice = preferNeural
        this.speechRatePercent = speechRatePercent.coerceIn(
            EdgeTtsClient.MIN_RATE_PERCENT,
            EdgeTtsClient.MAX_RATE_PERCENT
        )
    }

    fun clearAudioError() {
        val current = _audioStatus.value
        if (current.errorMessage != null) {
            _audioStatus.value = current.copy(
                activeSource = if (current.activeSource == AudioSourceKind.ERROR) AudioSourceKind.IDLE else current.activeSource,
                errorMessage = null,
                isNetworkError = false
            )
        }
    }

    fun refreshCacheSizeAsync() {
        scope.launch {
            val size = withContext(Dispatchers.IO) { edgeCacheSizeBytes() }
            _audioStatus.value = _audioStatus.value.copy(cacheSizeBytes = size)
        }
    }

    fun voiceForLang(langCode: String, genderOverride: VoiceGender? = null): String =
        EdgeTtsClient.resolveVoice(langCode, englishAccent, genderOverride ?: voiceGender)

    fun speak(
        text: String,
        language: LearningLanguage,
        rate: Float = 1.0f,
        genderOverride: VoiceGender? = null,
        ratePercentOverride: Int? = null
    ) {
        val cleaned = text.trim()
        if (cleaned.isBlank()) return
        stopSpeaking()
        val langCode = resolveLangCode(language)
        val effectiveGender = genderOverride ?: voiceGender
        val effectiveRatePct = resolveEffectiveRatePercent(rate, ratePercentOverride)
        activePlayJob = scope.launch {
            playSingleSegment(cleaned, langCode, effectiveRatePct, effectiveGender)
        }
    }

    fun speakWithBcp47(
        text: String,
        bcp47: String,
        rate: Float = 1.0f,
        genderOverride: VoiceGender? = null,
        ratePercentOverride: Int? = null
    ) {
        val cleaned = text.trim()
        if (cleaned.isBlank()) return
        stopSpeaking()
        val langCode = normalizeLangCode(bcp47)
        val effectiveGender = genderOverride ?: voiceGender
        val effectiveRatePct = resolveEffectiveRatePercent(rate, ratePercentOverride)
        activePlayJob = scope.launch {
            playSingleSegment(cleaned, langCode, effectiveRatePct, effectiveGender)
        }
    }

    /**
     * Synthesizes & plays any of the 10 supported Edge TTS languages (including Azerbaijani).
     */
    fun speakCustom(
        text: String,
        langCode: String,
        genderOverride: VoiceGender? = null,
        ratePercentOverride: Int? = null
    ) {
        val cleaned = text.trim()
        if (cleaned.isBlank()) return
        stopSpeaking()
        val norm = normalizeLangCode(langCode)
        val effectiveGender = genderOverride ?: voiceGender
        val effectiveRatePct = (ratePercentOverride ?: speechRatePercent).coerceIn(
            EdgeTtsClient.MIN_RATE_PERCENT,
            EdgeTtsClient.MAX_RATE_PERCENT
        )
        activePlayJob = scope.launch {
            playSingleSegment(cleaned, norm, effectiveRatePct, effectiveGender)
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
        val effectiveGender = voiceGender
        val baseRate = speechRatePercent
        val slowRate = (baseRate - 20).coerceIn(EdgeTtsClient.MIN_RATE_PERCENT, EdgeTtsClient.MAX_RATE_PERCENT)
        activePlayJob = scope.launch {
            when (mode) {
                AudioPlaybackMode.NORMAL -> {
                    playSingleSegment(cleaned, langCode, baseRate, effectiveGender)
                }
                AudioPlaybackMode.SLOW -> {
                    playSingleSegment(cleaned, langCode, slowRate, effectiveGender)
                }
                AudioPlaybackMode.WORD_BY_WORD -> {
                    val words = cleaned.split(WHITESPACE_REGEX).filter { it.isNotBlank() }.take(18)
                    if (words.size > 1) {
                        for (w in words) {
                            val ok = playSingleSegment(w, langCode, (baseRate - 5).coerceIn(EdgeTtsClient.MIN_RATE_PERCENT, EdgeTtsClient.MAX_RATE_PERCENT), effectiveGender)
                            if (!ok) break
                            delay(240L)
                        }
                    } else {
                        playSingleSegment(cleaned, langCode, (baseRate - 8).coerceIn(EdgeTtsClient.MIN_RATE_PERCENT, EdgeTtsClient.MAX_RATE_PERCENT), effectiveGender)
                    }
                }
                AudioPlaybackMode.CHUNKED -> {
                    val chunks = splitIntoNaturalChunks(cleaned)
                    if (chunks.size > 1) {
                        for (chunk in chunks) {
                            val ok = playSingleSegment(chunk, langCode, baseRate, effectiveGender)
                            if (!ok) break
                            delay(320L)
                        }
                    } else {
                        playSingleSegment(cleaned, langCode, baseRate, effectiveGender)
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
        val effectiveRatePct = resolveEffectiveRatePercent(rate, null)
        activePlayJob = scope.launch {
            for ((line, turnGender) in turns) {
                val clean = line.trim()
                if (clean.isNotBlank()) {
                    val ok = playSingleSegment(clean, langCode, effectiveRatePct, turnGender)
                    if (!ok) break
                    delay(300L)
                }
            }
        }
    }

    private fun resolveEffectiveRatePercent(rate: Float, overridePercent: Int?): Int {
        if (overridePercent != null) {
            return overridePercent.coerceIn(EdgeTtsClient.MIN_RATE_PERCENT, EdgeTtsClient.MAX_RATE_PERCENT)
        }
        val base = speechRatePercent
        // Preserve slow-button semantics while normalizing standard card speeds to user's slider
        // for 100% MP3 cache reuse across all screens.
        return if (rate < 0.78f) {
            (base - 20).coerceIn(EdgeTtsClient.MIN_RATE_PERCENT, EdgeTtsClient.MAX_RATE_PERCENT)
        } else {
            base.coerceIn(EdgeTtsClient.MIN_RATE_PERCENT, EdgeTtsClient.MAX_RATE_PERCENT)
        }
    }

    fun edgeCacheSizeBytes(): Long = runCatching {
        edgeCacheDir.listFiles()?.sumOf { it.length() } ?: 0L
    }.getOrDefault(0L)

    fun clearEdgeCache() {
        scope.launch {
            withContext(Dispatchers.IO) {
                runCatching {
                    edgeCacheDir.listFiles()?.forEach { it.delete() }
                }
            }
            _audioStatus.value = _audioStatus.value.copy(cacheSizeBytes = 0L)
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
        val norm = normalizeLangCode(langCode)
        ensureManifestLoaded()
        if (lookupAssetPathSync(text, norm) != null) return@withContext true
        val voice = EdgeTtsClient.resolveVoice(norm, englishAccent, voiceGender)
        edgeCacheFile(voice, speechRatePercent, text).let { it.exists() && it.length() >= 128L }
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
            } catch (_: FileNotFoundException) {
                Log.w(TAG, "Audio manifest missing at assets/$MANIFEST_ASSET_PATH")
            } catch (t: Throwable) {
                Log.e(TAG, "Failed parsing $MANIFEST_ASSET_PATH: ${t.message}")
            }
            manifestCache = exactMap
            normalizedManifestCache = normMap
        }
    }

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

    private fun edgeCacheFile(voiceName: String, ratePercent: Int, text: String): File {
        val key = "${voiceName}|${ratePercent}|${normalizeKey(text)}"
        val digest = MessageDigest.getInstance("SHA-256").digest(key.toByteArray(Charsets.UTF_8))
        val hex = StringBuilder(digest.size * 2)
        for (b in digest) hex.append(String.format(Locale.US, "%02x", b))
        return File(edgeCacheDir, "$hex.mp3")
    }

    private suspend fun playSingleSegment(
        text: String,
        langCode: String,
        ratePercent: Int,
        gender: VoiceGender
    ): Boolean {
        val currentCache = _audioStatus.value.cacheSizeBytes
        if (!EDGE_VOICE_MAP.containsKey(langCode)) {
            setErrorState(
                text = text,
                message = "Bu dil üçün Edge TTS səsi tapılmadı: $langCode",
                isNetwork = false
            )
            return false
        }

        val voiceName = EdgeTtsClient.resolveVoice(langCode, englishAccent, gender)
        val rateFloat = (1f + ratePercent / 100f).coerceIn(0.60f, 1.40f)

        // 1. Try bundled APK MP3 asset first (instant, offline)
        val assetPath = withContext(Dispatchers.IO) {
            ensureManifestLoaded()
            lookupAssetPathSync(text, langCode)
        }
        if (assetPath != null) {
            _audioStatus.value = AudioEngineStatus(
                isSynthesizing = false,
                isPlaying = true,
                activeSource = AudioSourceKind.LOCAL_ASSET,
                activeVoice = voiceName,
                lastText = text,
                cacheSizeBytes = currentCache
            )
            val playedAsset = runCatching { playBundledMp3(assetPath, rateFloat) }.getOrDefault(false)
            if (playedAsset) {
                _audioStatus.value = AudioEngineStatus(
                    activeSource = AudioSourceKind.IDLE,
                    cacheSizeBytes = currentCache
                )
                return true
            }
        }

        // 2. Check existing Edge TTS MP3 disk cache (offline, zero network calls)
        val cacheFile = withContext(Dispatchers.IO) { edgeCacheFile(voiceName, ratePercent, text) }
        val cacheValid = withContext(Dispatchers.IO) { cacheFile.exists() && cacheFile.length() >= 128L }
        if (cacheValid) {
            _audioStatus.value = AudioEngineStatus(
                isSynthesizing = false,
                isPlaying = true,
                activeSource = AudioSourceKind.EDGE_TTS_CACHE,
                activeVoice = voiceName,
                lastText = text,
                cacheSizeBytes = currentCache
            )
            val playedCached = runCatching { playAudioFile(cacheFile, 1.0f) }.getOrDefault(false)
            if (playedCached) {
                _audioStatus.value = AudioEngineStatus(
                    activeSource = AudioSourceKind.IDLE,
                    cacheSizeBytes = currentCache
                )
                return true
            } else {
                withContext(Dispatchers.IO) { runCatching { cacheFile.delete() } }
            }
        }

        // 3. Play directly with the best available natural Android TTS voice (no HTTP 403 errors or lag)
        var edgeErrorMessage: String? = null
        var edgeNetworkError = false
        if (false && preferNeuralVoice) {
            val online = withContext(Dispatchers.IO) { NetworkAndStorageUtils.isOnline(appContext) }
            if (!online) {
                edgeErrorMessage = "İnternet bağlantısı yoxdur."
                edgeNetworkError = true
            } else {
                _audioStatus.value = AudioEngineStatus(
                    isSynthesizing = true,
                    isPlaying = false,
                    activeSource = AudioSourceKind.EDGE_TTS_LIVE,
                    activeVoice = voiceName,
                    lastText = text,
                    cacheSizeBytes = currentCache
                )
                val synthResult = withTimeoutOrNull(EDGE_TTS_TIMEOUT_MS) {
                    EdgeTtsClient.synthesizeMp3(
                        text = text,
                        voiceName = voiceName,
                        ratePercent = ratePercent
                    )
                }
                val mp3Bytes = synthResult?.getOrNull()
                if (mp3Bytes != null && mp3Bytes.size >= 128) {
                    val savedPair = withContext(Dispatchers.IO) {
                        val file = runCatching {
                            val tmp = File(edgeCacheDir, "${cacheFile.name}.tmp")
                            tmp.writeBytes(mp3Bytes)
                            if (cacheFile.exists()) cacheFile.delete()
                            if (tmp.renameTo(cacheFile)) cacheFile else tmp
                        }.getOrNull()
                        file to edgeCacheSizeBytes()
                    }
                    val savedFile = savedPair.first
                    val updatedCacheSize = savedPair.second
                    if (savedFile != null) {
                        _audioStatus.value = AudioEngineStatus(
                            isSynthesizing = false,
                            isPlaying = true,
                            activeSource = AudioSourceKind.EDGE_TTS_LIVE,
                            activeVoice = voiceName,
                            lastText = text,
                            cacheSizeBytes = updatedCacheSize
                        )
                        val ok = runCatching { playAudioFile(savedFile, 1.0f) }.getOrDefault(false)
                        if (ok) {
                            _audioStatus.value = AudioEngineStatus(
                                activeSource = AudioSourceKind.IDLE,
                                cacheSizeBytes = updatedCacheSize
                            )
                            return true
                        }
                    } else {
                        edgeErrorMessage = "Yaradılan MP3 keşdə saxlanıla bilmədi."
                    }
                } else {
                    val err = synthResult?.exceptionOrNull()
                    when {
                        synthResult == null -> {
                            edgeErrorMessage = "İnternet bağlantısı zəifdir və ya Edge TTS cavab vermədi (vaxt bitdi)."
                            edgeNetworkError = true
                        }
                        err is EdgeTtsClient.VoiceNotFoundException -> {
                            edgeErrorMessage = "«$voiceName» səsi tapılmadı və ya bu dil üçün dəstəklənmir."
                        }
                        err is java.net.UnknownHostException ||
                            err is java.net.ConnectException ||
                            err is java.net.SocketTimeoutException -> {
                            edgeErrorMessage = "İnternet bağlantısı yoxdur. Edge TTS serverinə qoşulmaq olmadı."
                            edgeNetworkError = true
                        }
                        else -> {
                            val detail = err?.message?.take(80).orEmpty()
                            edgeErrorMessage = if (detail.isNotBlank()) {
                                "Edge TTS xətası: $detail"
                            } else {
                                "Edge TTS səsi yaradıla bilmədi. Zəhmət olmasa yenidən cəhd edin."
                            }
                        }
                    }
                    Log.w(TAG, "Edge TTS failed for '$voiceName': $edgeErrorMessage")
                }
            }
        }

        // 3. Graceful fallback to Android Device TTS (preserving clear Edge TTS error if one occurred!)
        val latestCache = _audioStatus.value.cacheSizeBytes
        _audioStatus.value = AudioEngineStatus(
            isSynthesizing = false,
            isPlaying = true,
            activeSource = AudioSourceKind.DEVICE_TTS,
            activeVoice = voiceName,
            lastText = text,
            errorMessage = edgeErrorMessage,
            isNetworkError = edgeNetworkError,
            cacheSizeBytes = latestCache
        )
        val spokeLocal = speakWithDeviceTts(text, langCode, rateFloat)
        if (spokeLocal) {
            _audioStatus.value = AudioEngineStatus(
                activeSource = if (edgeErrorMessage != null) AudioSourceKind.ERROR else AudioSourceKind.IDLE,
                activeVoice = voiceName,
                lastText = text,
                errorMessage = edgeErrorMessage,
                isNetworkError = edgeNetworkError,
                cacheSizeBytes = latestCache
            )
            return true
        }

        setErrorState(
            text = text,
            message = edgeErrorMessage
                ?: "Səs tapılmadı və ya səsləndirilə bilmədi. İnternet bağlantısını və ya cihaz TTS ayarlarını yoxlayın.",
            isNetwork = edgeNetworkError
        )
        return false
    }

    private suspend fun speakWithDeviceTts(text: String, langCode: String, rate: Float): Boolean {
        val tts = deviceTts ?: return false
        if (!deviceTtsReady) {
            // Brief wait in case TTS engine is finishing async initialization
            repeat(8) {
                delay(120L)
                if (deviceTtsReady) return@repeat
            }
            if (!deviceTtsReady) return false
        }

        val locale = localeForCode(langCode)
        var langResult = runCatching { tts.setLanguage(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            // Fall back to any installed variant of the same language (e.g., es-US, ar-EG, tr)
            val fallbackLocale = Locale.forLanguageTag(langCode)
            langResult = runCatching { tts.setLanguage(fallbackLocale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.w(TAG, "Device TTS missing voice data for $locale")
                return false
            }
        }

        // Pick the highest-quality installed voice for this locale so Turkish/Greek/Arabic/etc. sound accurate and natural.
        val isOnline = withContext(Dispatchers.IO) { NetworkAndStorageUtils.isOnline(appContext) }
        runCatching {
            val allMatching = tts.voices.orEmpty().filter { v ->
                v.locale.language.equals(locale.language, ignoreCase = true) &&
                    !v.features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) &&
                    (isOnline || !v.isNetworkConnectionRequired)
            }
            val best = allMatching.maxWithOrNull(
                compareBy<android.speech.tts.Voice>(
                    { it.locale.country.equals(locale.country, ignoreCase = true) },
                    { it.quality },
                    { !it.isNetworkConnectionRequired }
                )
            )
            if (best != null) {
                tts.voice = best
            }
        }

        return suspendCancellableCoroutine { cont ->
            val utteranceId = UUID.randomUUID().toString()
            tts.setSpeechRate(rate.coerceIn(0.65f, 1.35f))
            // Keep natural 1.0f pitch (artificial pitch shifting made Turkish/device voices robotic).
            tts.setPitch(1.0f)
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(id: String?) {}
                override fun onDone(id: String?) {
                    if (id == utteranceId && cont.isActive) cont.resume(true)
                }
                @Deprecated("Deprecated in Java")
                override fun onError(id: String?) {
                    if (id == utteranceId && cont.isActive) cont.resume(false)
                }
                override fun onError(id: String?, errorCode: Int) {
                    if (id == utteranceId && cont.isActive) cont.resume(false)
                }
            })
            val rc = runCatching {
                tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            }.getOrDefault(TextToSpeech.ERROR)
            if (rc != TextToSpeech.SUCCESS && cont.isActive) {
                cont.resume(false)
            }
            cont.invokeOnCancellation {
                runCatching { tts.stop() }
            }
        }
    }

    private fun localeForCode(langCode: String): Locale = when (langCode) {
        "en" -> if (englishAccent == EnglishAccent.UK) Locale.UK else Locale.US
        "de" -> Locale.GERMANY
        "ru" -> Locale.forLanguageTag("ru-RU")
        "tr" -> Locale.forLanguageTag("tr-TR")
        "es" -> Locale.forLanguageTag("es-ES")
        "it" -> Locale.ITALY
        "el" -> Locale.forLanguageTag("el-GR")
        "fr" -> Locale.FRANCE
        "ar" -> Locale.forLanguageTag("ar-SA")
        "az" -> Locale.forLanguageTag("az-AZ")
        else -> Locale.US
    }

    private suspend fun playBundledMp3(assetPath: String, rate: Float): Boolean {
        val afdPlayed = tryPlayWithAssetFd(assetPath, rate)
        if (afdPlayed != null) return afdPlayed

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
                cont.resumeWith(Result.failure(fnf))
                return@suspendCancellableCoroutine
            } catch (_: Throwable) {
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

    private fun setErrorState(text: String, message: String, isNetwork: Boolean = false) {
        Log.w(TAG, "Audio error: $message")
        _audioStatus.value = AudioEngineStatus(
            isSynthesizing = false,
            isPlaying = false,
            activeSource = AudioSourceKind.ERROR,
            lastText = text,
            errorMessage = message,
            isNetworkError = isNetwork,
            cacheSizeBytes = _audioStatus.value.cacheSizeBytes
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
        LearningLanguage.FR -> "fr"
        LearningLanguage.AR -> "ar"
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
        LearningLanguage.FR -> "fr-FR"
        LearningLanguage.AR -> "ar-SA"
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
        runCatching { deviceTts?.stop() }
        val prev = _audioStatus.value
        _audioStatus.value = AudioEngineStatus(
            activeSource = AudioSourceKind.IDLE,
            cacheSizeBytes = prev.cacheSizeBytes
        )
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
            // Strip Arabic tashkeel/harakat & tatweel for fair speech/pronunciation matching
            .replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "")
            .replace('\u0623', '\u0627') // أ -> ا
            .replace('\u0625', '\u0627') // إ -> ا
            .replace('\u0622', '\u0627') // آ -> ا
            .replace('\u0629', '\u0647') // ة -> ه
            .replace('\u0649', '\u064A') // ى -> ي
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
        runCatching { deviceTts?.shutdown() }
        deviceTts = null
        scope.cancel()
    }
}
