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
    fun title(ui: UiLanguage): String = com.example.i18n.ContentLocalizer.fallbackFromMap(titleMap, ui)
    fun summary(ui: UiLanguage): String = com.example.i18n.ContentLocalizer.fallbackFromMap(summaryMap, ui)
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
    fun title(ui: UiLanguage): String = com.example.i18n.ContentLocalizer.fallbackFromMap(titleMap, ui)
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
                LearningLanguage.DE to "Willkommen im Café Bülbül! Was möchten Sie heute bestellen?",
                LearningLanguage.TR to "Bülbül Kafe'ye hoş geldiniz! Bugün ne sipariş etmek istersiniz?",
                LearningLanguage.ES to "¡Bienvenido al Café Bülbül! ¿Qué le gustaría pedir hoy?",
                LearningLanguage.IT to "Benvenuto al Caffè Bülbül! Cosa desidera ordinare oggi?",
                LearningLanguage.EL to "Καλώς ήρθατε στο Καφέ Bülbül! Τι θα θέλατε να παραγγείλετε σήμερα;"
            ),
            level = CefrLevel.A1
        ),
        RoleplayScenario(
            id = "interview",
            titleMap = m("İş müsahibəsi", "Job Interview", "Собеседование", "Vorstellungsgespräch"),
            starterLine = mapOf(
                LearningLanguage.EN to "Thanks for joining us! Could you briefly introduce your experience and strengths?",
                LearningLanguage.RU to "Рады видеть вас! Расскажите кратко о своём опыте и сильных сторонах.",
                LearningLanguage.DE to "Schön, dass Sie da sind! Können Sie kurz Ihre Erfahrungen und Stärken vorstellen?",
                LearningLanguage.TR to "Katıldığınız için teşekkürler! Deneyiminizden ve güçlü yönlerinizden kısaca bahseder misiniz?",
                LearningLanguage.ES to "¡Gracias por acompañarnos! ¿Podría presentar brevemente su experiencia y fortalezas?",
                LearningLanguage.IT to "Grazie per essere qui! Può presentare brevemente la sua esperienza e i suoi punti di forza?",
                LearningLanguage.EL to "Ευχαριστούμε που είστε εδώ! Μπορείτε να μας πείτε λίγα λόγια για την εμπειρία σας;"
            ),
            level = CefrLevel.B1
        ),
        RoleplayScenario(
            id = "airport",
            titleMap = m("Hava limanında yardım", "Airport Check-in", "В аэропорту", "Am Flughafen"),
            starterLine = mapOf(
                LearningLanguage.EN to "Hello! May I see your passport and boarding pass, please?",
                LearningLanguage.RU to "Здравствуйте! Покажите, пожалуйста, ваш паспорт и посадочный талон.",
                LearningLanguage.DE to "Guten Tag! Darf ich bitte Ihren Reisepass und Ihre Bordkarte sehen?",
                LearningLanguage.TR to "Merhaba! Pasaportunuzu ve biniş kartınızı görebilir miyim lütfen?",
                LearningLanguage.ES to "¡Hola! ¿Puedo ver su pasaporte y tarjeta de embarque, por favor?",
                LearningLanguage.IT to "Salve! Posso vedere il suo passaporto e la carta d'imbarco, per favore?",
                LearningLanguage.EL to "Γεια σας! Μπορώ να δω το διαβατήριό σας και την κάρτα επιβίβασης, παρακαλώ;"
            ),
            level = CefrLevel.A2
        )
    )
}
