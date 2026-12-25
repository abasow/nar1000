package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.example.widget.BulbulStreakWidgetProvider

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "bulbul_prefs")

enum class DarkModePreference(val code: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");
    companion object {
        fun fromCode(c: String): DarkModePreference = entries.firstOrNull { it.code == c } ?: DARK
    }
}

enum class EnglishAccent(val code: String, val bcp47: String) {
    US("us", "en-US"),
    UK("uk", "en-GB");
    companion object {
        fun fromCode(c: String): EnglishAccent = entries.firstOrNull { it.code == c } ?: US
    }
}

enum class VoiceGender(val code: String) {
    FEMALE("female"),
    MALE("male");
    companion object {
        fun fromCode(c: String): VoiceGender = entries.firstOrNull { it.code == c } ?: FEMALE
    }
}

enum class AudioPlaybackMode(val code: String) {
    NORMAL("normal"),
    SLOW("slow"),
    WORD_BY_WORD("word"),
    CHUNKED("chunk")
}

data class LocalAppPrefs(
    val welcomeSeen: Boolean = false,
    val isGuestMode: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val uiLanguage: String = "az",
    val activeLearningLang: String = "en",
    val displayName: String = "Qonaq",
    val avatarThumbBase64: String = "",
    val learningGoal: String = "daily",
    val dailyGoalMinutes: Int = 15,
    val darkModePref: DarkModePreference = DarkModePreference.DARK,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val totalXp: Int = 0,
    val weeklyXp: Int = 0,
    val monthlyXp: Int = 0,
    val streak: Int = 0,
    val streakFreezes: Int = 1,
    val lastStudyDate: String = "",
    val lastStudyEpochMs: Long = 0L,
    val badgesCsv: String = "",
    val rewardsClaimedCsv: String = "",
    val englishAccent: EnglishAccent = EnglishAccent.US,
    val voiceGender: VoiceGender = VoiceGender.FEMALE,
    val preferNeuralVoice: Boolean = false,
    val speechRatePercent: Int = 0
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val WELCOME_SEEN = booleanPreferencesKey("welcome_seen")
        val GUEST_MODE = booleanPreferencesKey("guest_mode")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val UI_LANG = stringPreferencesKey("ui_lang")
        val LEARNING_LANG = stringPreferencesKey("learning_lang")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val AVATAR_BASE64 = stringPreferencesKey("avatar_base64")
        val GOAL = stringPreferencesKey("goal")
        val DAILY_MINUTES = intPreferencesKey("daily_minutes")
        val DARK_MODE = stringPreferencesKey("dark_mode")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val TOTAL_XP = intPreferencesKey("total_xp")
        val WEEKLY_XP = intPreferencesKey("weekly_xp")
        val MONTHLY_XP = intPreferencesKey("monthly_xp")
        val STREAK = intPreferencesKey("streak")
        val STREAK_FREEZES = intPreferencesKey("streak_freezes")
        val LAST_STUDY_DATE = stringPreferencesKey("last_study_date")
        val LAST_STUDY_MS = longPreferencesKey("last_study_ms")
        val BADGES = stringPreferencesKey("badges")
        val REWARDS_CLAIMED = stringPreferencesKey("rewards_claimed")
        val ENGLISH_ACCENT = stringPreferencesKey("english_accent")
        val VOICE_GENDER = stringPreferencesKey("voice_gender")
        val PREFER_NEURAL_VOICE = booleanPreferencesKey("prefer_neural_voice")
        val SPEECH_RATE_PERCENT = intPreferencesKey("edge_speech_rate_percent")
    }

    val prefsFlow: Flow<LocalAppPrefs> = context.dataStore.data.map { p ->
        LocalAppPrefs(
            welcomeSeen = p[Keys.WELCOME_SEEN] ?: false,
            isGuestMode = p[Keys.GUEST_MODE] ?: false,
            onboardingCompleted = p[Keys.ONBOARDING_DONE] ?: false,
            uiLanguage = p[Keys.UI_LANG] ?: "az",
            activeLearningLang = p[Keys.LEARNING_LANG] ?: "en",
            displayName = p[Keys.DISPLAY_NAME] ?: "Qonaq",
            avatarThumbBase64 = p[Keys.AVATAR_BASE64] ?: "",
            learningGoal = p[Keys.GOAL] ?: "daily",
            dailyGoalMinutes = p[Keys.DAILY_MINUTES] ?: 15,
            darkModePref = DarkModePreference.fromCode(p[Keys.DARK_MODE] ?: "dark"),
            reminderEnabled = p[Keys.REMINDER_ENABLED] ?: false,
            reminderHour = p[Keys.REMINDER_HOUR] ?: 20,
            reminderMinute = p[Keys.REMINDER_MINUTE] ?: 0,
            totalXp = p[Keys.TOTAL_XP] ?: 0,
            weeklyXp = p[Keys.WEEKLY_XP] ?: 0,
            monthlyXp = p[Keys.MONTHLY_XP] ?: 0,
            streak = p[Keys.STREAK] ?: 0,
            streakFreezes = p[Keys.STREAK_FREEZES] ?: 1,
            lastStudyDate = p[Keys.LAST_STUDY_DATE] ?: "",
            lastStudyEpochMs = p[Keys.LAST_STUDY_MS] ?: 0L,
            badgesCsv = p[Keys.BADGES] ?: "",
            rewardsClaimedCsv = p[Keys.REWARDS_CLAIMED] ?: "",
            englishAccent = EnglishAccent.fromCode(p[Keys.ENGLISH_ACCENT] ?: "us"),
            voiceGender = VoiceGender.fromCode(p[Keys.VOICE_GENDER] ?: "female"),
            preferNeuralVoice = false,
            speechRatePercent = 0
        )
    }

    suspend fun setWelcomeSeen(seen: Boolean) {
        context.dataStore.edit { it[Keys.WELCOME_SEEN] = seen }
    }

    suspend fun setGuestMode(guest: Boolean) {
        context.dataStore.edit { it[Keys.GUEST_MODE] = guest }
    }

    suspend fun setUiLanguage(lang: String) {
        context.dataStore.edit { it[Keys.UI_LANG] = lang }
        BulbulStreakWidgetProvider.updateAll(context)
    }

    suspend fun setActiveLearningLang(lang: String) {
        context.dataStore.edit { it[Keys.LEARNING_LANG] = lang }
    }

    suspend fun completeOnboarding(
        uiLang: String,
        learningLang: String,
        goal: String,
        dailyMinutes: Int
    ) {
        context.dataStore.edit {
            it[Keys.UI_LANG] = uiLang
            it[Keys.LEARNING_LANG] = learningLang
            it[Keys.GOAL] = goal
            it[Keys.DAILY_MINUTES] = dailyMinutes
            it[Keys.ONBOARDING_DONE] = true
        }
    }

    suspend fun updateProfileMeta(displayName: String? = null, avatarBase64: String? = null) {
        context.dataStore.edit {
            if (displayName != null) it[Keys.DISPLAY_NAME] = displayName
            if (avatarBase64 != null) it[Keys.AVATAR_BASE64] = avatarBase64
        }
    }

    suspend fun setDarkMode(pref: DarkModePreference) {
        context.dataStore.edit { it[Keys.DARK_MODE] = pref.code }
    }

    suspend fun setReminder(enabled: Boolean, hour: Int = 20, minute: Int = 0) {
        context.dataStore.edit {
            it[Keys.REMINDER_ENABLED] = enabled
            it[Keys.REMINDER_HOUR] = hour
            it[Keys.REMINDER_MINUTE] = minute
        }
    }

    suspend fun recordXpAndStreak(deltaXp: Int, todayIso: String, nowMs: Long) {
        context.dataStore.edit { p ->
            p[Keys.TOTAL_XP] = (p[Keys.TOTAL_XP] ?: 0) + deltaXp
            p[Keys.WEEKLY_XP] = (p[Keys.WEEKLY_XP] ?: 0) + deltaXp
            p[Keys.MONTHLY_XP] = (p[Keys.MONTHLY_XP] ?: 0) + deltaXp
            val lastDate = p[Keys.LAST_STUDY_DATE] ?: ""
            if (lastDate != todayIso) {
                p[Keys.STREAK] = (p[Keys.STREAK] ?: 0) + 1
                p[Keys.LAST_STUDY_DATE] = todayIso
            }
            p[Keys.LAST_STUDY_MS] = nowMs
        }
        BulbulStreakWidgetProvider.updateAll(context)
    }

    suspend fun awardBadge(badgeId: String) {
        context.dataStore.edit { p ->
            val current = (p[Keys.BADGES] ?: "").split(",").filter { it.isNotBlank() }.toMutableSet()
            current.add(badgeId)
            p[Keys.BADGES] = current.joinToString(",")
        }
    }

    suspend fun claimReward(rewardId: String, bonusXp: Int, bonusFreeze: Int = 0) {
        context.dataStore.edit { p ->
            val current = (p[Keys.REWARDS_CLAIMED] ?: "").split(",").filter { it.isNotBlank() }.toMutableSet()
            if (current.add(rewardId)) {
                p[Keys.REWARDS_CLAIMED] = current.joinToString(",")
                p[Keys.TOTAL_XP] = (p[Keys.TOTAL_XP] ?: 0) + bonusXp
                p[Keys.WEEKLY_XP] = (p[Keys.WEEKLY_XP] ?: 0) + bonusXp
                p[Keys.MONTHLY_XP] = (p[Keys.MONTHLY_XP] ?: 0) + bonusXp
                if (bonusFreeze > 0) {
                    p[Keys.STREAK_FREEZES] = (p[Keys.STREAK_FREEZES] ?: 0) + bonusFreeze
                }
            }
        }
    }

    suspend fun applyCloudSnapshot(
        displayName: String,
        avatarBase64: String,
        uiLang: String,
        learningLang: String,
        goal: String,
        dailyMinutes: Int,
        totalXp: Int,
        weeklyXp: Int,
        monthlyXp: Int,
        streak: Int,
        freezes: Int,
        lastStudyDate: String,
        badges: List<String>
    ) {
        context.dataStore.edit { p ->
            p[Keys.GUEST_MODE] = false
            p[Keys.ONBOARDING_DONE] = true
            p[Keys.WELCOME_SEEN] = true
            p[Keys.DISPLAY_NAME] = displayName
            if (avatarBase64.isNotBlank()) p[Keys.AVATAR_BASE64] = avatarBase64
            p[Keys.UI_LANG] = uiLang
            p[Keys.LEARNING_LANG] = learningLang
            p[Keys.GOAL] = goal
            p[Keys.DAILY_MINUTES] = dailyMinutes
            p[Keys.TOTAL_XP] = maxOf(p[Keys.TOTAL_XP] ?: 0, totalXp)
            p[Keys.WEEKLY_XP] = maxOf(p[Keys.WEEKLY_XP] ?: 0, weeklyXp)
            p[Keys.MONTHLY_XP] = maxOf(p[Keys.MONTHLY_XP] ?: 0, monthlyXp)
            p[Keys.STREAK] = maxOf(p[Keys.STREAK] ?: 0, streak)
            p[Keys.STREAK_FREEZES] = maxOf(p[Keys.STREAK_FREEZES] ?: 1, freezes)
            if (lastStudyDate.isNotBlank()) p[Keys.LAST_STUDY_DATE] = lastStudyDate
            val mergedBadges = ((p[Keys.BADGES] ?: "").split(",").filter { it.isNotBlank() } + badges).distinct()
            p[Keys.BADGES] = mergedBadges.joinToString(",")
        }
        BulbulStreakWidgetProvider.updateAll(context)
    }

    suspend fun setVoiceSettings(
        englishAccent: EnglishAccent? = null,
        voiceGender: VoiceGender? = null,
        preferNeuralVoice: Boolean? = null,
        speechRatePercent: Int? = null
    ) {
        context.dataStore.edit { p ->
            if (englishAccent != null) p[Keys.ENGLISH_ACCENT] = englishAccent.code
            if (voiceGender != null) p[Keys.VOICE_GENDER] = voiceGender.code
            if (preferNeuralVoice != null) p[Keys.PREFER_NEURAL_VOICE] = preferNeuralVoice
            if (speechRatePercent != null) p[Keys.SPEECH_RATE_PERCENT] = speechRatePercent.coerceIn(-40, 40)
        }
    }

    suspend fun resetAll() {
        context.dataStore.edit { it.clear() }
    }
}
