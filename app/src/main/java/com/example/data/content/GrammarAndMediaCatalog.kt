package com.example.data.content

import com.example.i18n.CefrLevel
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage

data class GrammarRuleLesson(
    val id: String,
    val language: LearningLanguage,
    val cefrLevel: CefrLevel,
    val titleMap: Map<UiLanguage, String>,
    val summaryMap: Map<UiLanguage, String>,
    val formula: String,
    val breakdownTable: List<Pair<String, String>>,
    val examples: List<Pair<String, String>>,
    val drills: List<ExerciseItem>
) {
    fun title(ui: UiLanguage): String = titleMap[ui] ?: titleMap[UiLanguage.AZ] ?: ""
    fun summary(ui: UiLanguage): String = summaryMap[ui] ?: summaryMap[UiLanguage.AZ] ?: ""
}

data class SubtitleCue(
    val startSec: Int,
    val text: String,
    val transAz: String,
    val transEn: String,
    val transRu: String,
    val transDe: String
) {
    fun translation(ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> transAz
        UiLanguage.EN -> transEn
        UiLanguage.RU -> transRu
        UiLanguage.DE -> transDe
        UiLanguage.TR -> transAz.ifBlank { transEn }
        UiLanguage.FR, UiLanguage.ES, UiLanguage.IT -> transEn.ifBlank { transAz }
    }
}

data class PronunciationFocusItem(
    val phrase: String,
    val ipa: String,
    val tipAz: String,
    val tipEn: String,
    val tipRu: String,
    val tipDe: String
) {
    fun tip(ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> tipAz
        UiLanguage.EN -> tipEn
        UiLanguage.RU -> tipRu
        UiLanguage.DE -> tipDe
        UiLanguage.TR -> tipAz.ifBlank { tipEn }
        UiLanguage.FR, UiLanguage.ES, UiLanguage.IT -> tipEn.ifBlank { tipAz }
    }
}

data class VideoLessonItem(
    val id: String,
    val language: LearningLanguage,
    val cefrLevel: CefrLevel,
    val title: String,
    val youtubeId: String,
    val topic: String,
    val cues: List<SubtitleCue>,
    val pronunciationFocus: List<PronunciationFocusItem> = emptyList(),
    val quiz: List<ExerciseItem>
)

data class ListeningLessonItem(
    val id: String,
    val language: LearningLanguage,
    val cefrLevel: CefrLevel,
    val title: String,
    val audioScript: String,
    val dictationPhrase: String,
    val comprehensionQuestion: ExerciseItem
)

data class RoleplayScenario(
    val id: String,
    val titleMap: Map<UiLanguage, String>,
    val starterLine: Map<LearningLanguage, String>,
    val level: CefrLevel
) {
    fun title(ui: UiLanguage): String = titleMap[ui] ?: titleMap[UiLanguage.AZ] ?: ""
}

object GrammarAndMediaCatalog {
    private fun m(az: String, en: String, ru: String, de: String) =
        mapOf(UiLanguage.AZ to az, UiLanguage.EN to en, UiLanguage.RU to ru, UiLanguage.DE to de)

    fun grammarForLanguage(lang: LearningLanguage): List<GrammarRuleLesson> =
        GrammarCatalogData.forLanguage(lang)

    fun videosForLanguage(lang: LearningLanguage): List<VideoLessonItem> =
        MediaCatalogData.videosForLanguage(lang)

    fun listeningForLanguage(lang: LearningLanguage): List<ListeningLessonItem> =
        MediaCatalogData.listeningForLanguage(lang)

    val roleplayScenarios: List<RoleplayScenario> = listOf(
        RoleplayScenario(
            id = "cafe",
            titleMap = m("Kafedə sifariş", "Ordering at a Cafe", "Заказ в кафе", "Im Café bestellen"),
            starterLine = mapOf(
                LearningLanguage.EN to "Welcome to Bülbül Cafe! What would you like to order today?",
                LearningLanguage.RU to "Добро пожаловать в кафе «Бюльбюль»! Что вы хотите заказать?",
                LearningLanguage.DE to "Willkommen im Café Bülbül! Was möchten Sie heute bestellen?"
            ),
            level = CefrLevel.A1
        ),
        RoleplayScenario(
            id = "interview",
            titleMap = m("İş müsahibəsi", "Job Interview", "Собеседование", "Vorstellungsgespräch"),
            starterLine = mapOf(
                LearningLanguage.EN to "Thanks for joining us! Could you briefly introduce your experience and strengths?",
                LearningLanguage.RU to "Рады видеть вас! Расскажите кратко о своём опыте и сильных сторонах.",
                LearningLanguage.DE to "Schön, dass Sie da sind! Können Sie kurz Ihre Erfahrungen und Stärken vorstellen?"
            ),
            level = CefrLevel.B1
        ),
        RoleplayScenario(
            id = "airport",
            titleMap = m("Hava limanında yardım", "Airport Check-in", "В аэропорту", "Am Flughafen"),
            starterLine = mapOf(
                LearningLanguage.EN to "Hello! May I see your passport and boarding pass, please?",
                LearningLanguage.RU to "Здравствуйте! Покажите, пожалуйста, ваш паспорт и посадочный талон.",
                LearningLanguage.DE to "Guten Tag! Darf ich bitte Ihren Reisepass und Ihre Bordkarte sehen?"
            ),
            level = CefrLevel.A2
        )
    )
}
