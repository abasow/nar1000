package com.example.core

import android.util.Log
import com.example.data.local.EnglishAccent
import com.example.data.local.VoiceGender
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.resume
import kotlin.math.roundToInt

/**
 * Specification for a supported Microsoft Edge Read Aloud Neural language pair.
 */
data class EdgeVoiceSpec(
    val code: String,
    val displayNameAz: String,
    val flag: String,
    val femaleVoice: String,
    val maleVoice: String,
    val sampleText: String
)

/**
 * Direct Microsoft Edge Read Aloud Neural TTS WebSocket client.
 *
 * Uses zero API keys, computes the rolling SHA-256 `Sec-MS-GEC` token with automatic
 * server `Date` clock-skew compensation, and streams 24kHz 48kbps mono MP3 bytes.
 */
object EdgeTtsClient {
    private const val TAG = "EdgeTtsClient"
    const val DEFAULT_RATE_PERCENT = 0
    const val MIN_RATE_PERCENT = -40
    const val MAX_RATE_PERCENT = 40

    private const val TRUSTED_CLIENT_TOKEN = "6A5AA1D4EAFF4E9FB37E23D68491D6F4"
    private const val CHROMIUM_FULL_VERSION = "143.0.3650.75"
    private const val CHROMIUM_MAJOR = "143"
    private const val SEC_MS_GEC_VERSION = "1-$CHROMIUM_FULL_VERSION"
    private const val WSS_BASE =
        "wss://speech.platform.bing.com/consumer/speech/synthesize/readaloud/edge/v1"
    private const val ORIGIN = "chrome-extension://jdiccldimpdaibmpdkjnbmckianbfold"
    private const val USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/$CHROMIUM_MAJOR.0.0.0 Safari/537.36 Edg/$CHROMIUM_MAJOR.0.0.0"

    private const val WIN_EPOCH_SECONDS = 11_644_473_600L
    private const val WINDOW_SECONDS = 300L
    private const val TICKS_PER_SECOND = 10_000_000L

    private val VOICE_NAME_REGEX = Regex("^[a-z]{2,3}-[A-Z]{2}-[A-Za-z0-9]+Neural$")
    private val clockOffsetSeconds = AtomicLong(0L)
    private val secureRandom = SecureRandom()

    val VOICE_CATALOG: List<EdgeVoiceSpec> = listOf(
        EdgeVoiceSpec(
            code = "en",
            displayNameAz = "İngilis",
            flag = "🇺🇸",
            femaleVoice = "en-US-AvaMultilingualNeural",
            maleVoice = "en-US-AndrewMultilingualNeural",
            sampleText = "Hello! Welcome to BÜLBÜL. Edge neural voice is working great."
        ),
        EdgeVoiceSpec(
            code = "de",
            displayNameAz = "Alman",
            flag = "🇩🇪",
            femaleVoice = "de-DE-SeraphinaMultilingualNeural",
            maleVoice = "de-DE-FlorianMultilingualNeural",
            sampleText = "Hallo! Willkommen bei BÜLBÜL. Die natürliche Stimme funktioniert."
        ),
        EdgeVoiceSpec(
            code = "fr",
            displayNameAz = "Fransız",
            flag = "🇫🇷",
            femaleVoice = "fr-FR-VivienneMultilingualNeural",
            maleVoice = "fr-FR-RemyMultilingualNeural",
            sampleText = "Bonjour ! Bienvenue sur BÜLBÜL. La voix naturelle fonctionne parfaitement."
        ),
        EdgeVoiceSpec(
            code = "it",
            displayNameAz = "İtalyan",
            flag = "🇮🇹",
            femaleVoice = "it-IT-IsabellaNeural",
            maleVoice = "it-IT-GiuseppeMultilingualNeural",
            sampleText = "Ciao! Benvenuto su BÜLBÜL. La voce naturale funziona benissimo."
        ),
        EdgeVoiceSpec(
            code = "es",
            displayNameAz = "İspan",
            flag = "🇪🇸",
            femaleVoice = "es-ES-XimenaNeural",
            maleVoice = "es-ES-AlvaroNeural",
            sampleText = "¡Hola! Bienvenido a BÜLBÜL. La voz natural funciona perfectamente."
        ),
        EdgeVoiceSpec(
            code = "ru",
            displayNameAz = "Rus",
            flag = "🇷🇺",
            femaleVoice = "ru-RU-SvetlanaNeural",
            maleVoice = "ru-RU-DmitryNeural",
            sampleText = "Привет! Добро пожаловать в BÜLBÜL. Естественный голос работает отлично."
        ),
        EdgeVoiceSpec(
            code = "tr",
            displayNameAz = "Türk",
            flag = "🇹🇷",
            femaleVoice = "tr-TR-EmelNeural",
            maleVoice = "tr-TR-AhmetNeural",
            sampleText = "Merhaba! BÜLBÜL uygulamasına hoş geldiniz. Doğal ses çalışıyor."
        ),
        EdgeVoiceSpec(
            code = "az",
            displayNameAz = "Azərbaycan",
            flag = "🇦🇿",
            femaleVoice = "az-AZ-BanuNeural",
            maleVoice = "az-AZ-BabekNeural",
            sampleText = "Salam! BÜLBÜL tətbiqinə xoş gəlmisiniz. Təbii səs əla işləyir."
        ),
        EdgeVoiceSpec(
            code = "el",
            displayNameAz = "Yunan",
            flag = "🇬🇷",
            femaleVoice = "el-GR-AthinaNeural",
            maleVoice = "el-GR-NestorasNeural",
            sampleText = "Γεια σου! Καλώς ήρθες στο BÜLBÜL. Η φυσική φωνή λειτουργεί."
        ),
        EdgeVoiceSpec(
            code = "ar",
            displayNameAz = "Ərəb",
            flag = "🇸🇦",
            femaleVoice = "ar-SA-ZariyahNeural",
            maleVoice = "ar-SA-HamedNeural",
            sampleText = "مَرْحَبًا! أَهْلًا وَسَهْلًا بِكَ فِي بُلْبُل. الصَّوْتُ الطَّبِيعِيُّ يَعْمَلُ بِشَكْلٍ مُمْتَازٍ."
        )
    )

    private val VOICE_MAP_BY_CODE: Map<String, EdgeVoiceSpec> = VOICE_CATALOG.associateBy { it.code }

    fun specForLang(langCode: String): EdgeVoiceSpec? {
        val code = langCode.trim().lowercase(Locale.ROOT).split('-', '_').firstOrNull().orEmpty()
        return VOICE_MAP_BY_CODE[code]
    }

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(18, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .pingInterval(20, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    /**
     * Resolves the Microsoft Edge Neural voice matching language, accent, and gender.
     */
    fun resolveVoice(
        langCode: String,
        englishAccent: EnglishAccent = EnglishAccent.US,
        gender: VoiceGender = VoiceGender.FEMALE
    ): String {
        val code = langCode.trim().lowercase(Locale.ROOT).split('-', '_').firstOrNull().orEmpty()
        if (code == "en" && englishAccent == EnglishAccent.UK) {
            return if (gender == VoiceGender.MALE) "en-GB-RyanNeural" else "en-GB-SoniaNeural"
        }
        val spec = VOICE_MAP_BY_CODE[code]
            ?: return if (gender == VoiceGender.MALE) "en-US-AndrewMultilingualNeural" else "en-US-AvaMultilingualNeural"
        return if (gender == VoiceGender.MALE) spec.maleVoice else spec.femaleVoice
    }

    fun voiceLocale(voiceName: String): String {
        val parts = voiceName.split('-')
        return if (parts.size >= 2) "${parts[0]}-${parts[1]}" else "en-US"
    }

    class VoiceNotFoundException(message: String, cause: Throwable? = null) : Exception(message, cause)
    private class ClockSkewRetryException(message: String) : Exception(message)

    /**
     * Synthesizes speech MP3 bytes on Dispatchers.IO with a single automatic retry if Microsoft
     * returns 403 due to device clock skew (using the server's HTTP `Date` header).
     */
    suspend fun synthesizeMp3(
        text: String,
        voiceName: String,
        ratePercent: Int = DEFAULT_RATE_PERCENT
    ): Result<ByteArray> = withContext(Dispatchers.IO) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return@withContext Result.failure(IllegalArgumentException("Boş mətn səsləndirilə bilməz"))
        if (!VOICE_NAME_REGEX.matches(voiceName)) {
            return@withContext Result.failure(VoiceNotFoundException("Səs tapılmadı: $voiceName"))
        }

        val safeRate = ratePercent.coerceIn(MIN_RATE_PERCENT, MAX_RATE_PERCENT)
        val first = synthesizeOnce(cleaned, voiceName, safeRate)
        if (first.isSuccess) return@withContext first

        val err = first.exceptionOrNull()
        if (err is ClockSkewRetryException) {
            Log.i(TAG, "Retrying Edge TTS after adjusting clock skew (${clockOffsetSeconds.get()}s)")
            return@withContext synthesizeOnce(cleaned, voiceName, safeRate)
        }
        first
    }

    private suspend fun synthesizeOnce(
        text: String,
        voiceName: String,
        ratePercent: Int
    ): Result<ByteArray> = suspendCancellableCoroutine { cont ->
        val finished = AtomicBoolean(false)
        val connectionId = UUID.randomUUID().toString().replace("-", "")
        val requestId = UUID.randomUUID().toString().replace("-", "")
        val secMsGec = generateSecMsGec()
        val muid = generateRandomMuid()
        val url = "$WSS_BASE?TrustedClientToken=$TRUSTED_CLIENT_TOKEN" +
            "&Sec-MS-GEC=$secMsGec" +
            "&Sec-MS-GEC-Version=$SEC_MS_GEC_VERSION" +
            "&ConnectionId=$connectionId"

        val request = Request.Builder()
            .url(url)
            .header("Pragma", "no-cache")
            .header("Cache-Control", "no-cache")
            .header("Origin", ORIGIN)
            .header("User-Agent", USER_AGENT)
            .header("Accept-Language", "en-US,en;q=0.9")
            .header("Cookie", "muid=$muid;")
            .build()

        val audioStream = ByteArrayOutputStream(16_384)

        val ws = httpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                val ts = jsTimestamp()
                val configMsg = buildString {
                    append("X-Timestamp:$ts\r\n")
                    append("Content-Type:application/json; charset=utf-8\r\n")
                    append("Path:speech.config\r\n\r\n")
                    append("""{"context":{"synthesis":{"audio":{"metadataoptions":{"sentenceBoundaryEnabled":"false","wordBoundaryEnabled":"false"},"outputFormat":"audio-24khz-48kbitrate-mono-mp3"}}}}""")
                }
                webSocket.send(configMsg)

                val rateStr = if (ratePercent >= 0) "+${ratePercent}%" else "${ratePercent}%"
                val locale = voiceLocale(voiceName)
                val escapedText = escapeXml(text)
                val ssml = "<speak version='1.0' xmlns='http://www.w3.org/2001/10/synthesis' xml:lang='$locale'>" +
                    "<voice name='$voiceName'>" +
                    "<prosody pitch='+0Hz' rate='$rateStr' volume='+0%'>$escapedText</prosody>" +
                    "</voice></speak>"
                val ssmlMsg = buildString {
                    append("X-RequestId:$requestId\r\n")
                    append("Content-Type:application/ssml+xml\r\n")
                    append("X-Timestamp:$ts\r\n")
                    append("Path:ssml\r\n\r\n")
                    append(ssml)
                }
                webSocket.send(ssmlMsg)
            }

            override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
                if (finished.get()) return
                val arr = bytes.toByteArray()
                if (arr.size < 2) return
                val headerLen = ((arr[0].toInt() and 0xFF) shl 8) or (arr[1].toInt() and 0xFF)
                val payloadStart = 2 + headerLen
                if (payloadStart > arr.size) return
                val headerText = String(arr, 2, headerLen, Charsets.UTF_8)
                if (headerText.contains("Path:audio", ignoreCase = true) && payloadStart < arr.size) {
                    synchronized(audioStream) {
                        audioStream.write(arr, payloadStart, arr.size - payloadStart)
                    }
                }
            }

            override fun onMessage(webSocket: WebSocket, textMsg: String) {
                if (finished.get()) return
                if (textMsg.contains("Path:turn.end")) {
                    val data = synchronized(audioStream) { audioStream.toByteArray() }
                    runCatching { webSocket.close(1000, "done") }
                    if (finished.compareAndSet(false, true) && cont.isActive) {
                        if (data.size >= 128) {
                            cont.resume(Result.success(data))
                        } else {
                            cont.resume(Result.failure(VoiceNotFoundException("Səs tapılmadı və ya boş audio qayıtdı: $voiceName")))
                        }
                    }
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (finished.compareAndSet(false, true) && cont.isActive) {
                    val code = response?.code
                    val serverDate = response?.header("Date")
                    if (code == 403 && !serverDate.isNullOrBlank()) {
                        val updated = applyServerClockOffset(serverDate)
                        if (updated) {
                            cont.resume(Result.failure(ClockSkewRetryException("HTTP 403 clock skew")))
                            return
                        }
                    }
                    if (code == 400 || code == 404) {
                        Log.w(TAG, "Edge TTS voice rejected (HTTP $code): $voiceName")
                        cont.resume(Result.failure(VoiceNotFoundException("Səs tapılmadı ($voiceName, HTTP $code)", t)))
                        return
                    }
                    val detail = if (code != null) "HTTP $code: ${t.message}" else (t.message ?: "Network error")
                    Log.w(TAG, "Edge TTS WebSocket failure: $detail")
                    cont.resume(Result.failure(IllegalStateException(detail, t)))
                }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                val data = synchronized(audioStream) { audioStream.toByteArray() }
                if (finished.compareAndSet(false, true) && cont.isActive) {
                    if (data.size >= 128) {
                        cont.resume(Result.success(data))
                    } else if (code == 1007 || code == 1008 || reason.contains("voice", ignoreCase = true)) {
                        cont.resume(Result.failure(VoiceNotFoundException("Səs tapılmadı: $voiceName ($reason)")))
                    } else {
                        cont.resume(Result.failure(IllegalStateException("Socket closed before audio ($code $reason)")))
                    }
                }
            }
        })

        cont.invokeOnCancellation {
            finished.set(true)
            runCatching { ws.cancel() }
        }
    }

    fun rateFloatToPercent(rate: Float): Int =
        ((rate.coerceIn(0.60f, 1.45f) - 1.0f) * 100f).roundToInt()

    internal fun generateSecMsGec(unixSecondsOverride: Long? = null): String {
        val nowUnixSec = unixSecondsOverride ?: (System.currentTimeMillis() / 1000L + clockOffsetSeconds.get())
        var winSec = nowUnixSec + WIN_EPOCH_SECONDS
        winSec -= (winSec % WINDOW_SECONDS)
        val ticks = winSec * TICKS_PER_SECOND
        val input = "$ticks$TRUSTED_CLIENT_TOKEN"
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.US_ASCII))
        val hex = StringBuilder(digest.size * 2)
        for (b in digest) {
            hex.append(String.format(Locale.US, "%02X", b))
        }
        return hex.toString()
    }

    private fun generateRandomMuid(): String {
        val bytes = ByteArray(16)
        secureRandom.nextBytes(bytes)
        val hex = StringBuilder(32)
        for (b in bytes) hex.append(String.format(Locale.US, "%02X", b))
        return hex.toString()
    }

    private fun applyServerClockOffset(rfc1123Date: String): Boolean {
        return try {
            val fmt = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("GMT")
            }
            val parsed = fmt.parse(rfc1123Date) ?: return false
            val serverSec = parsed.time / 1000L
            val localSec = System.currentTimeMillis() / 1000L
            val diff = serverSec - localSec
            if (kotlin.math.abs(diff - clockOffsetSeconds.get()) >= 30L) {
                clockOffsetSeconds.set(diff)
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun jsTimestamp(): String {
        val fmt = SimpleDateFormat("EEE MMM dd yyyy HH:mm:ss 'GMT+0000 (Coordinated Universal Time)'", Locale.US)
        fmt.timeZone = TimeZone.getTimeZone("UTC")
        return fmt.format(Date())
    }

    private fun escapeXml(input: String): String = buildString(input.length + 16) {
        for (ch in input) {
            when (ch) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '"' -> append("&quot;")
                '\'' -> append("&apos;")
                '\u0000', '\u0008', '\u000B', '\u000C' -> Unit
                else -> append(ch)
            }
        }
    }
}
