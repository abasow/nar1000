package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import java.util.Locale

/**
 * Curated word-to-illustration catalog matching BÜLBÜL's alphabet card visual style.
 * Maps high-frequency concepts across AZ, EN, TR, DE, RU, ES, IT, FR, EL, and AR to
 * vivid, memorable object art so lesson and game cards look alive instead of repeating
 * a single generic topic icon.
 */
object WordVisualCatalog {

    /**
     * Strict visual rule:
     * - [exactWords]: matched ONLY as a complete word token (never as a substring inside another word).
     * - [stems]: explicitly curated morphological stems (>= 5 chars) matched ONLY as a word PREFIX.
     * - [phrases]: multi-word phrases matched at word boundaries.
     * - [soloAzWords]: ambiguous short/homograph Azerbaijani meanings (e.g. "at", "it", "ay")
     *   matched ONLY when the entire cleaned Azerbaijani gloss equals that word.
     * - [forbiddenHints]: if any of these tokens appear in the entry, skip this rule (homograph guard).
     */
    private data class VisualRule(
        val emoji: String,
        val exactWords: Set<String> = emptySet(),
        val stems: Set<String> = emptySet(),
        val phrases: Set<String> = emptySet(),
        val soloAzWords: Set<String> = emptySet(),
        val forbiddenHints: Set<String> = emptySet()
    )

    private val PAREN_REGEX = Regex("\\([^)]*\\)|\\[[^]]*]")
    private val GLOSS_SPLIT_REGEX = Regex("[;/,|]")
    private val TOKEN_SPLIT_REGEX = Regex("[^\\p{L}\\p{M}\\p{N}]+")

    private val RULES: List<VisualRule> = listOf(
        // Communication, Email & Media (checked early so "chat"/"email"/"OK"/"newspaper" stay accurate)
        VisualRule(
            emoji = "📧",
            exactWords = setOf(
                "email", "emails", "e-mail", "epoct", "gmail", "inbox", "newsletter",
                "correo", "courriel", "emaille", "почта", "почты", "электронная", "بريد"
            ),
            phrases = setOf(
                "e mail", "e poçt", "elektron poçt", "e-poçt", "electronic mail",
                "электронная почта", "correo electrónico", "courrier électronique", "posta elettronica"
            )
        ),
        VisualRule(
            emoji = "📰",
            exactWords = setOf(
                "newspaper", "newspapers", "magazine", "journal", "journalism", "press", "news",
                "qəzet", "jurnal", "jurnalistika", "xəbər", "xəbərlər", "mətbuat",
                "gazete", "dergi", "haber", "zeitung", "zeitschrift", "nachrichten",
                "газета", "журнал", "новости", "пресса", "periódico", "revista", "noticias",
                "giornale", "notizie", "quotidien", "actualités", "εφημερίδα", "νέα", "صحيفة", "أخبار"
            ),
            stems = setOf("journalis", "jurnalist", "журналист", "gazeteci", "zeitungs")
        ),
        VisualRule(
            emoji = "📄",
            exactWords = setOf(
                "article", "articles", "document", "documents", "report", "reports", "essay", "contract", "form",
                "məqalə", "məqalələr", "sənəd", "sənədlər", "hesabat", "müqavilə", "mətn",
                "makale", "belge", "rapor", "sözleşme", "metin",
                "artikel", "dokument", "bericht", "vertrag", "text",
                "статья", "документ", "отчёт", "отчет", "договор", "текст",
                "artículo", "documento", "informe", "contrato", "articolo", "documento", "rapporto",
                "document", "rapport", "contrat", "δημοσίευμα", "άρθρο", "مقالة", "وثيقة", "تقرير"
            )
        ),
        VisualRule(
            emoji = "🏆",
            exactWords = setOf(
                "win", "winner", "victory", "champion", "succeed", "success", "trophy", "medal", "prize", "award",
                "qalib", "qələbə", "uğur", "mükafat", "çempion", "medal", "kubok", "udmaq", "zəfər",
                "gewinnen", "sieger", "sieg", "erfolg", "pokal",
                "победа", "победитель", "выиграть", "успех", "чемпион", "награда", "медаль",
                "ganar", "victoria", "éxito", "campeón", "vincere", "gagner", "νίκη", "فوز"
            ),
            phrases = setOf("qalib gəlmək", "uğur qazanmaq", "mükafat almaq")
        ),
        VisualRule(
            emoji = "🔊",
            exactWords = setOf(
                "noise", "noisy", "loud", "volume", "sound", "alarm", "siren",
                "səs-küy", "səs-küylü", "səsli", "gurultu", "gurultulu", "ucadan",
                "lärm", "laut", "geräusch", "шум", "шумный", "громкий", "громко",
                "ruido", "ruidoso", "rumore", "bruit", "θόρυβος", "ضوضاء"
            )
        ),
        VisualRule(
            emoji = "👜",
            exactWords = setOf("handbag", "purse", "wallet", "cüzdan"),
            phrases = setOf("qadın çantası", "pul kisəsi", "pul qabı", "əl çantası")
        ),
        VisualRule(
            emoji = "🏋️",
            exactWords = setOf("gym", "fitness", "workout", "gymnasium", "gimnasio", "γυμναστήριο"),
            phrases = setOf("idman zalı", "məşq zalı")
        ),
        VisualRule(
            emoji = "🧺",
            exactWords = setOf("dishwasher", "laundry", "lavadora", "lavatrice"),
            phrases = setOf("paltaryuyan maşın", "qabyuyan maşın", "paltar yumaq")
        ),
        VisualRule(
            emoji = "🌅",
            exactWords = setOf("sunrise", "sunset", "dawn", "dusk"),
            phrases = setOf("gün doğuşu", "gün batımı", "günəş doğuşu")
        ),
        VisualRule(
            emoji = "🦐",
            exactWords = setOf("seafood", "shrimp", "lobster", "crab", "θαλασσινά"),
            phrases = setOf("dəniz məhsulları")
        ),
        VisualRule(
            emoji = "💵",
            phrases = setOf("çay pulu")
        ),
        VisualRule(
            emoji = "❓",
            exactWords = setOf(
                "ask", "asked", "asking", "question", "questions", "inquire", "inquiry", "quiz", "doubt",
                "soruş", "soruşmaq", "sual", "suallar", "şübhə",
                "sor", "sormak", "soru", "sorular", "şüphe",
                "frage", "fragen", "zweifel",
                "спросить", "спрашивать", "вопрос", "вопросы", "сомнение",
                "pregunta", "preguntar", "domanda", "chiedere", "demander", "ρωτάω", "ερώτηση", "سأل", "سؤال"
            )
        ),
        VisualRule(
            emoji = "💬",
            exactWords = setOf(
                "chat", "chats", "chatting", "dialogue", "dialog", "conversation", "communication",
                "söhbət", "dialoq", "rabitə", "ünsiyyət", "kommunikasiya", "müzakirə", "mesaj", "message", "messages",
                "sohbet", "iletişim", "diyalog", "gespräch", "kommunikation", "nachricht",
                "беседа", "диалог", "общение", "связь", "сообщение", "чат",
                "conversación", "comunicación", "diálogo", "mensaje", "conversazione", "messaggio",
                "discussion", "entretien", "συνομιλία", "διάλογος", "επικοινωνία", "محادثة", "تواصل", "رسالة"
            ),
            phrases = setOf("söhbət etmək", "danışıq aparmaq", "fikir mübadiləsi"),
            forbiddenHints = setOf("pişik", "kedi", "cat", "кошка", "кот", "gato", "gatto", "katze")
        ),
        VisualRule(
            emoji = "📱",
            exactWords = setOf(
                "phone", "phones", "telephone", "mobile", "smartphone", "call", "calls", "caller", "voicemail",
                "telefon", "zəng", "smartfon", "handy", "telefonieren", "anrufen", "anruf",
                "телефон", "звонок", "звонить", "позвонить", "мобильный",
                "teléfono", "llamar", "llamada", "telefono", "chiamare", "téléphone", "appeler",
                "τηλέφωνο", "هاتف", "اتصال"
            ),
            stems = setOf("телефон", "telefon", "telephon")
        ),

        // Greetings & polite expressions
        VisualRule(
            emoji = "👋",
            exactWords = setOf(
                "hello", "hi", "hey", "greetings", "goodbye", "bye", "farewell",
                "salam", "əlvida", "hələlik", "görüşərik", "merhaba", "selam",
                "hallo", "tschüss", "tschüs", "привет", "здравствуйте", "пока",
                "hola", "adiós", "ciao", "arrivederci", "bonjour", "salut", "γεια", "αντίο", "مرحبا", "مرحباً"
            ),
            phrases = setOf(
                "good morning", "good afternoon", "good evening", "good night", "see you", "welcome",
                "sabahınız xeyir", "sabahın xeyir", "axşamınız xeyir", "gecəniz xeyir", "xoş gəlmisiniz",
                "salamat qalın", "sağ olun", "hoşça kal", "hoşçakal", "güle güle", "iyi günler",
                "guten tag", "guten morgen", "guten abend", "auf wiedersehen", "до свидания", "доброе утро",
                "buenos días", "buenas noches", "buongiorno", "au revoir", "bonne nuit", "مع السلامة", "hasta luego"
            )
        ),
        VisualRule(
            emoji = "🙏",
            exactWords = setOf(
                "please", "thank", "thanks", "thankful", "grateful", "sorry", "excuse", "pardon", "apologize", "apology",
                "təşəkkür", "təşəkkürlər", "minnətdar", "üzr", "bağışla", "bağışlayın",
                "teşekkür", "teşekkürler", "lütfen", "pardon", "özür",
                "danke", "danken", "bitte", "entschuldigung", "verzeihung",
                "спасибо", "благодарю", "пожалуйста", "извини", "извините", "простите",
                "gracias", "perdón", "disculpa", "grazie", "prego", "scusa", "merci", "ευχαριστώ", "παρακαλώ", "شكرا", "شكراً"
            ),
            stems = setOf("təşəkkür", "teşekkür", "entschuldig", "извин", "благодар"),
            phrases = setOf("thank you", "zəhmət olmasa", "sağ ol", "üzr istəyirəm", "por favor", "excuse me", "s'il vous plaît", "bağışlayın məni")
        ),
        VisualRule(
            emoji = "👍",
            exactWords = setOf(
                "yes", "yeah", "yep", "ok", "okay", "sure", "agree", "agreed", "correct",
                "good", "fine", "great", "excellent", "wonderful", "awesome",
                "bəli", "yaxşı", "yaxşıyam", "əla", "mükəmməl", "razı", "razıyam", "düzgün", "doğru",
                "evet", "tamam", "harika", "güzel", "gut", "prima", "wunderbar", "ja",
                "да", "хорошо", "отлично", "ладно", "согласен", "правильно", "верно",
                "sí", "bueno", "excelente", "bene", "ottimo", "oui", "bien", "parfait", "ναι", "نعم"
            ),
            stems = setOf("хорош", "отличн", "mükəmməl"),
            soloAzWords = setOf("hə"),
            forbiddenHints = setOf("ox", "arrow", "yay", "être", "aimé", "parecido", "más", "ahora", "que", "rifah")
        ),
        VisualRule(
            emoji = "👎",
            exactWords = setOf(
                "no", "nope", "wrong", "incorrect", "worse", "worst", "terrible", "awful",
                "xeyr", "yox", "pis", "səhv", "yanlış", "hayır", "kötü",
                "nein", "nicht", "schlecht", "falsch", "нет", "плохо", "плохой", "неправильно",
                "malo", "non", "mauvais", "όχι", "لا"
            ),
            stems = setOf("неправильн", "schlecht"),
            soloAzWords = setOf("bad"),
            forbiddenHints = setOf("hamam", "bath", "üzmək", "swim", "ванна", "душевая", "shower")
        ),

        // People & family
        VisualRule(
            emoji = "👨",
            exactWords = setOf(
                "man", "men", "male", "gentleman", "father", "dad", "daddy", "husband", "uncle",
                "kişi", "ata", "adam", "əmi", "dayı", "bəy",
                "erkek", "adam", "amca", "dayı", "mann", "vater", "ehemann", "onkel",
                "мужчина", "муж", "папа", "отец", "дядя", "супруг",
                "hombre", "padre", "marido", "uomo", "homme", "père", "mari", "άντρας", "رجل", "أب"
            ),
            soloAzWords = setOf("ər"),
            forbiddenHints = setOf("ümumi şəxs", "şəxs", "pronoun", "əvəzlik", "tanış olmağa şadam", "manner", "tərz", "mənim", "my")
        ),
        VisualRule(
            emoji = "👩",
            exactWords = setOf(
                "woman", "women", "female", "lady", "mother", "mom", "mum", "wife", "aunt",
                "qadın", "ana", "arvad", "xala", "bibi", "xanım",
                "kadın", "anne", "bayan", "frau", "mutter", "ehefrau", "tante",
                "женщина", "мама", "мать", "жена", "тётя", "супруга",
                "mujer", "madre", "esposa", "donna", "femme", "mère", "γυναίκα", "امرأة", "أم"
            ),
            forbiddenHints = setOf("əvəzlik", "pronoun")
        ),
        VisualRule(
            emoji = "👦",
            exactWords = setOf(
                "boy", "boys", "brother", "brothers", "oğlan", "oğul", "qardaş", "qardaşlar",
                "erkek çocuk", "abi", "junge", "bruder", "sohn",
                "мальчик", "сын", "брат", "niño", "hijo", "hermano",
                "ragazzo", "figlio", "fratello", "garçon", "fils", "frère", "αγόρι", "ولد", "أخ"
            ),
            forbiddenHints = setOf("axırıncı", "last", "final", "end", "sonuncu", "son dərəcə", "həftə sonu", "pinqvin", "penguin")
        ),
        VisualRule(
            emoji = "👧",
            exactWords = setOf(
                "girl", "girls", "daughter", "sister", "sisters", "qız", "bacı", "bacılar",
                "abla", "kız", "mädchen", "schwester", "tochter",
                "девочка", "дочь", "сестра", "niña", "hija", "hermana",
                "ragazza", "figlia", "sorella", "fille", "sœur", "κορίτσι", "بنت", "أخت"
            )
        ),
        VisualRule(
            emoji = "👶",
            exactWords = setOf(
                "baby", "babies", "infant", "child", "children", "kid", "kids", "toddler",
                "körpə", "uşaq", "uşaqlar", "övlad", "bebek", "çocuk", "kind", "kinder",
                "ребёнок", "ребенок", "малыш", "дети", "bebé", "bambino", "bébé", "enfant", "παιδί", "طفل"
            )
        ),
        VisualRule(
            emoji = "👴",
            exactWords = setOf(
                "grandfather", "grandpa", "grandad", "elderly", "baba", "dede", "dədə",
                "opa", "großvater", "дедушка", "дед", "abuelo", "nonno", "grand-père", "παππούς", "جد"
            )
        ),
        VisualRule(
            emoji = "👵",
            exactWords = setOf(
                "grandmother", "grandma", "granny", "nənə", "anneanne", "babaanne",
                "oma", "großmutter", "бабушка", "abuela", "nonna", "grand-mère", "γιαγιά", "جدة"
            )
        ),
        VisualRule(
            emoji = "👨‍👩‍👧‍👦",
            exactWords = setOf(
                "family", "families", "parents", "relatives", "ailə", "valideyn", "valideynlər",
                "aile", "familie", "eltern", "семья", "родители",
                "familia", "padres", "famiglia", "famille", "οικογένεια", "عائلة"
            )
        ),
        VisualRule(
            emoji = "🤝",
            exactWords = setOf(
                "friend", "friends", "friendship", "buddy", "partner", "colleague", "mate",
                "dost", "yoldaş", "dostluq", "arkadaş", "freund", "freundin", "freundschaft",
                "друг", "подруга", "друзья", "дружба", "amigo", "amiga", "amico", "ami", "φίλος", "صديق"
            ),
            phrases = setOf("nice to meet you", "tanış olmağa şadam", "xoş gördük", "pleased to meet you")
        ),
        VisualRule(
            emoji = "🧑‍🏫",
            exactWords = setOf(
                "teacher", "teachers", "professor", "tutor", "instructor", "lecturer",
                "müəllim", "müəllimə", "professor", "öğretmen", "lehrer", "lehrerin",
                "учитель", "учительница", "преподаватель", "profesor", "insegnante", "professeur", "δάσκαλος", "معلم"
            )
        ),
        VisualRule(
            emoji = "👨‍⚕️",
            exactWords = setOf(
                "doctor", "doctors", "physician", "nurse", "surgeon", "dentist",
                "həkim", "tibb bacısı", "doktor", "arzt", "ärztin", "krankenschwester",
                "врач", "доктор", "медсестра", "médico", "medico", "médecin", "γιατρός", "طبيب"
            )
        ),
        VisualRule(
            emoji = "🧑‍🎓",
            exactWords = setOf(
                "student", "students", "pupil", "graduate", "scholar",
                "tələbə", "şagird", "öğrenci", "schüler", "studentin",
                "студент", "ученик", "estudiante", "studente", "étudiant", "μαθητής", "طالب"
            )
        ),
        VisualRule(
            emoji = "🧑‍🍳",
            exactWords = setOf(
                "chef", "baker", "aşpaz", "aşçı", "koch", "köchin",
                "повар", "cocinero", "cuoco", "cuisinier"
            )
        ),

        // Food & Drink
        VisualRule(
            emoji = "🍎",
            exactWords = setOf(
                "apple", "apples", "alma", "elma", "apfel", "äpfel",
                "яблоко", "яблоки", "manzana", "mela", "pomme", "μήλο", "تفاح", "تفاحة"
            )
        ),
        VisualRule(
            emoji = "🍌",
            exactWords = setOf("banana", "bananas", "banan", "muz", "banane", "банан", "plátano", "μπανάνα", "موز")
        ),
        VisualRule(
            emoji = "🍊",
            exactWords = setOf(
                "orange", "oranges", "portağal", "portakal", "апельсин",
                "naranja", "arancia", "πορτοκάλι", "برتقال"
            ),
            forbiddenHints = setOf("color", "colour", "rəng", "renk")
        ),
        VisualRule(
            emoji = "🍋",
            exactWords = setOf("lemon", "lemons", "limon", "zitrone", "лимон", "limón", "limone", "citron")
        ),
        VisualRule(
            emoji = "🍇",
            exactWords = setOf("grape", "grapes", "üzüm", "traube", "weintraube", "виноград", "uva", "raisin")
        ),
        VisualRule(
            emoji = "🍓",
            exactWords = setOf("strawberry", "strawberries", "çiyələk", "çilek", "erdbeere", "клубника", "fresa", "fragola", "fraise")
        ),
        VisualRule(
            emoji = "🍉",
            exactWords = setOf("watermelon", "qarpız", "karpuz", "wassermelone", "арбуз", "sandía", "anguria", "pastèque")
        ),
        VisualRule(
            emoji = "🍅",
            exactWords = setOf("tomato", "tomatoes", "pomidor", "domates", "tomate", "помидор", "томат", "pomodoro")
        ),
        VisualRule(
            emoji = "🥕",
            exactWords = setOf("carrot", "carrots", "yerkökü", "havuç", "karotte", "möhre", "морковь", "zanahoria", "carota", "carotte")
        ),
        VisualRule(
            emoji = "🥔",
            exactWords = setOf("potato", "potatoes", "kartof", "patates", "kartoffel", "картофель", "картошка", "patata"),
            phrases = setOf("pomme de terre")
        ),
        VisualRule(
            emoji = "🍞",
            exactWords = setOf(
                "bread", "loaf", "toast", "bakery", "çörək", "ekmek", "brot", "brötchen", "bäckerei",
                "хлеб", "булка", "pane", "ψωμί", "خبز"
            ),
            soloAzWords = setOf("pan", "pain"),
            forbiddenHints = setOf("ağrı", "hurt", "ache", "sore", "tava", "parça", "боль", "больно", "schmerz", "dolor", "dolore", "ألم")
        ),
        VisualRule(
            emoji = "🧀",
            exactWords = setOf("cheese", "pendir", "peynir", "käse", "сыр", "queso", "formaggio", "fromage", "τυρί", "جبن")
        ),
        VisualRule(
            emoji = "🥚",
            exactWords = setOf("egg", "eggs", "yumurta", "ei", "eier", "яйцо", "яйца", "huevo", "uovo", "œuf", "αυγό", "بيض")
        ),
        VisualRule(
            emoji = "🥩",
            exactWords = setOf(
                "meat", "beef", "steak", "pork", "fleisch", "мясо", "стейк",
                "carne", "viande", "κρέας", "لحم"
            ),
            soloAzWords = setOf("ət", "et")
        ),
        VisualRule(
            emoji = "🍗",
            exactWords = setOf(
                "chicken", "poultry", "toyuq", "tavuk", "huhn", "hähnchen",
                "курица", "цыплёнок", "pollo", "poulet", "κοτόπουλο", "دجاج"
            )
        ),
        VisualRule(
            emoji = "🐟",
            exactWords = setOf(
                "fish", "salmon", "tuna", "balıq", "balık", "fisch",
                "рыба", "pescado", "pesce", "poisson", "ψάρι", "سمك"
            )
        ),
        VisualRule(
            emoji = "🍚",
            exactWords = setOf(
                "rice", "düyü", "pilav", "pirinç", "reis", "рис",
                "arroz", "riso", "riz", "ρύζι", "أرز"
            )
        ),
        VisualRule(
            emoji = "🍕",
            exactWords = setOf("pizza", "pitsa", "пицца")
        ),
        VisualRule(
            emoji = "🍔",
            exactWords = setOf("burger", "hamburger", "бургер", "гамбургер")
        ),
        VisualRule(
            emoji = "🥗",
            exactWords = setOf(
                "salad", "vegetable", "vegetables", "salat", "tərəvəz", "tərəvəzlər", "sebze", "gemüse",
                "салат", "овощ", "овощи", "ensalada", "insalata", "salade", "verdura"
            )
        ),
        VisualRule(
            emoji = "🍲",
            exactWords = setOf("soup", "stew", "broth", "şorba", "çorba", "suppe", "суп", "sopa", "zuppa", "soupe")
        ),
        VisualRule(
            emoji = "🍰",
            exactWords = setOf(
                "cake", "dessert", "pastry", "sweet", "tort", "şirniyyat", "tatlı", "kuchen",
                "торт", "пирог", "десерт", "сладкий", "pastel", "torta", "gâteau"
            ),
            forbiddenHints = setOf("makaron", "spaghetti", "spagetti", "noodle", "эриште", "əriştə")
        ),
        VisualRule(
            emoji = "🍫",
            exactWords = setOf("chocolate", "şokolad", "çikolata", "schokolade", "шоколад", "cioccolato", "chocolat")
        ),
        VisualRule(
            emoji = "🍯",
            exactWords = setOf("honey", "sugar", "bal", "şəkər", "şeker", "zucker", "honig", "мёд", "мед", "сахар", "miel", "miele", "zucchero")
        ),
        VisualRule(
            emoji = "🧂",
            exactWords = setOf("salt", "duz", "tuz", "salz", "соль", "sale"),
            forbiddenHints = setOf("flood", "fəlakət", "daşqın")
        ),
        VisualRule(
            emoji = "🫒",
            exactWords = setOf("oil", "olive", "olives", "yağ", "zeytun", "zeytin", "масло", "олива", "aceite", "olio", "huile"),
            soloAzWords = setOf("öl")
        ),
        VisualRule(
            emoji = "☕",
            exactWords = setOf(
                "coffee", "espresso", "latte", "cappuccino", "cafe", "café",
                "qəhvə", "kafe", "kahve", "kaffee", "кофе", "caffè", "καφές", "قهوة"
            )
        ),
        VisualRule(
            emoji = "🍵",
            exactWords = setOf("tea", "çay", "tee", "чай", "thé", "τσάι", "شاي"),
            soloAzWords = setOf("té"),
            forbiddenHints = setOf("river", "fluss", "река", "río", "fiume", "rivière", "dəniz", "göl", "lake", "axın")
        ),
        VisualRule(
            emoji = "🥛",
            exactWords = setOf("milk", "dairy", "süd", "süt", "milch", "молоко", "leche", "lait", "γάλα", "حليب")
        ),
        VisualRule(
            emoji = "💧",
            exactWords = setOf("water", "wasser", "вода", "agua", "acqua", "eau", "νερό", "ماء"),
            soloAzWords = setOf("su")
        ),
        VisualRule(
            emoji = "🧃",
            exactWords = setOf("juice", "şirə", "saft", "сок", "zumo", "jugo", "succo", "jus"),
            phrases = setOf("meyvə şirəsi", "meyve suyu")
        ),
        VisualRule(
            emoji = "🍽️",
            exactWords = setOf(
                "food", "meal", "dinner", "lunch", "breakfast", "restaurant", "delicious", "tasty", "eat", "hungry",
                "yemək", "qida", "nahar", "restoran", "ləzzətli", "ac", "kahvaltı", "yemek",
                "essen", "lecker", "еда", "ужин", "обед", "завтрак", "ресторан", "вкусный", "есть",
                "comida", "restaurante", "cibo", "repas", "φαγητό", "طعام"
            ),
            phrases = setOf("səhər yeməyi", "şam yeməyi", "axşam yeməyi")
        ),

        // Animals (strict whole-word / solo-gloss so "at", "it", "chat", "ours" never leak!)
        VisualRule(
            emoji = "🐶",
            exactWords = setOf(
                "dog", "dogs", "puppy", "köpək", "köpek", "hund", "hunde",
                "собака", "щенок", "пёс", "perro", "cane", "chien", "σκύλος", "كلب"
            ),
            soloAzWords = setOf("it")
        ),
        VisualRule(
            emoji = "🐱",
            exactWords = setOf(
                "cat", "cats", "kitten", "pişik", "kedi", "katze", "katzen",
                "кошка", "кот", "котёнок", "gato", "gatto", "γάτα", "قطة", "قط"
            ),
            forbiddenHints = setOf("söhbət", "conversation", "talk", "speak", "dialoq", "message", "mesaj", "rabitə")
        ),
        VisualRule(
            emoji = "🐴",
            exactWords = setOf(
                "horse", "horses", "pony", "pferd", "pferde",
                "лошадь", "конь", "caballo", "cavallo", "cheval", "άλογο", "حصان"
            ),
            soloAzWords = setOf("at")
        ),
        VisualRule(
            emoji = "🐮",
            exactWords = setOf("cow", "cows", "bull", "inək", "inek", "kuh", "корова", "vaca", "mucca", "vache"),
            forbiddenHints = setOf("muzdlu", "cowboy", "bulldozer", "sələf")
        ),
        VisualRule(
            emoji = "🐑",
            exactWords = setOf("sheep", "lamb", "qoyun", "quzu", "koyun", "schaf", "овца", "баран", "oveja", "pecora", "mouton")
        ),
        VisualRule(
            emoji = "🦁",
            exactWords = setOf("lion", "lions", "şir", "aslan", "löwe", "лев", "león", "leone"),
            forbiddenHints = setOf("zəncirotu", "dandelion", "diente")
        ),
        VisualRule(
            emoji = "🐘",
            exactWords = setOf("elephant", "fil", "elefant", "слон", "elefante", "éléphant")
        ),
        VisualRule(
            emoji = "🐻",
            exactWords = setOf("bear", "bears", "ayı", "bär", "медведь", "oso", "orso"),
            forbiddenHints = setOf("suiti", "seal", "balığı")
        ),
        VisualRule(
            emoji = "🐰",
            exactWords = setOf("rabbit", "bunny", "dovşan", "tavşan", "hase", "kaninchen", "кролик", "заяц", "conejo", "coniglio", "lapin")
        ),
        VisualRule(
            emoji = "🐦",
            exactWords = setOf("bird", "birds", "quş", "kuş", "vogel", "vögel", "птица", "птицы", "pájaro", "uccello", "oiseau", "πουλί", "طائر"),
            forbiddenHints = setOf("pinqvin", "penguin")
        ),
        VisualRule(
            emoji = "🦋",
            exactWords = setOf("butterfly", "kəpənək", "kelebek", "schmetterling", "бабочка", "mariposa", "farfalla", "papillon")
        ),
        VisualRule(
            emoji = "🐝",
            exactWords = setOf("bee", "bees", "arı", "biene", "пчела", "abeja", "abeille"),
            forbiddenHints = setOf("təmiz", "clean", "sili")
        ),
        VisualRule(
            emoji = "🐢",
            exactWords = setOf("turtle", "tortoise", "tısbağa", "kaplumbağa", "schildkröte", "черепаха", "tortuga", "tortue")
        ),

        // Shopping & Money (before generic positive words so "supermarket" never becomes thumbs-up!)
        VisualRule(
            emoji = "🛒",
            exactWords = setOf(
                "supermarket", "hypermarket", "grocery", "market", "shopping", "mall", "bazaar",
                "supermarket", "market", "mağaza", "bazar", "alış-veriş", "alışveriş",
                "supermarkt", "markt", "einkauf", "einkaufen",
                "супермаркет", "рынок", "покупки", "mercado", "supermercado", "mercato", "marché", "αγορά", "υπεραγορά", "سوق"
            ),
            forbiddenHints = setOf("həftə sonu", "weekend", "bazar ertəsi", "bazar günü", "monday", "sunday", "altı")
        ),
        VisualRule(
            emoji = "💰",
            exactWords = setOf(
                "money", "price", "cost", "buy", "pay", "payment", "bank", "cash", "salary", "budget", "shop", "store", "expensive", "cheap",
                "pul", "qiymət", "ödə", "ödəmək", "bank", "maaş", "büdcə", "ucuz", "baha", "satın",
                "para", "fiyat", "geld", "preis", "kaufen", "zahlen", "bezahlen", "kosten",
                "деньги", "цена", "купить", "платить", "банк", "зарплата", "магазин",
                "dinero", "precio", "comprar", "pagar", "soldi", "argent", "χρήματα", "مال"
            )
        ),

        // Home, furniture & everyday objects
        VisualRule(
            emoji = "🏠",
            exactWords = setOf(
                "house", "home", "housing", "ev", "haus", "дом", "жильё",
                "casa", "maison", "σπίτι", "بيت", "منزل"
            )
        ),
        VisualRule(
            emoji = "🏢",
            exactWords = setOf(
                "apartment", "flat", "building", "office", "bina", "ofis", "mənzil",
                "wohnung", "büro", "gebäude", "квартира", "офис", "здание",
                "edificio", "apartamento", "palazzo", "ufficio", "immeuble", "bureau"
            )
        ),
        VisualRule(
            emoji = "🚪",
            exactWords = setOf("door", "doors", "gate", "qapı", "kapı", "tür", "дверь", "puerta", "porta", "porte", "πόρτα", "باب")
        ),
        VisualRule(
            emoji = "🪟",
            exactWords = setOf("window", "windows", "pəncərə", "pencere", "fenster", "окно", "ventana", "finestra", "fenêtre", "παράθυρο", "نافذة")
        ),
        VisualRule(
            emoji = "🛏️",
            exactWords = setOf(
                "bed", "bedroom", "pillow", "çarpayı", "yataq", "yatak", "bett", "schlafzimmer",
                "кровать", "спальня", "cama", "letto", "κρεβάτι", "سرير"
            ),
            soloAzWords = setOf("lit"),
            forbiddenHints = setOf("süni", "artificial")
        ),
        VisualRule(
            emoji = "🪑",
            exactWords = setOf("chair", "seat", "armchair", "table", "stul", "kreslo", "masa", "sandalye", "stuhl", "tisch", "стул", "стол", "silla", "mesa", "sedia", "tavolo", "chaise"),
            forbiddenHints = setOf("ruedas", "tekerlekli", "əlil", "wheelchair", "montar", "yəhər", "saddle")
        ),
        VisualRule(
            emoji = "🛋️",
            exactWords = setOf("sofa", "couch", "divan", "koltuk", "диван", "sofá", "divano", "canapé")
        ),
        VisualRule(
            emoji = "🔑",
            exactWords = setOf("key", "keys", "açar", "anahtar", "schlüssel", "ключ", "llave", "chiave", "clé", "κλειδί", "مفتاح")
        ),
        VisualRule(
            emoji = "🍳",
            exactWords = setOf(
                "kitchen", "cook", "cooking", "mətbəx", "mutfak", "küche",
                "кухня", "cocina", "cucina", "cuisine"
            )
        ),
        VisualRule(
            emoji = "🛁",
            exactWords = setOf(
                "bath", "bathroom", "shower", "towel", "soap", "hamam", "duş", "dəsmal", "sabun",
                "havlu", "badezimmer", "dusche", "handtuch", "ванна", "ванная", "душ", "полотенце", "toalla", "bain", "doccia"
            )
        ),
        VisualRule(
            emoji = "🗑️",
            exactWords = setOf("trash", "bin", "garbage", "rubbish", "waste", "zibil", "çöp", "müll", "мусор", "basura", "poubelle")
        ),
        VisualRule(
            emoji = "🪞",
            exactWords = setOf("mirror", "güzgü", "ayna", "spiegel", "зеркало", "espejo", "specchio", "miroir")
        ),
        VisualRule(
            emoji = "💡",
            exactWords = setOf(
                "lamp", "bulb", "idea", "ideas", "advice", "advise", "advisor", "counsel", "suggestion", "recommendation",
                "işıq", "lampa", "fikir", "məsləhət", "məsləhətçi", "tövsiyə", "tavsiye",
                "licht", "lampe", "idee", "rat", "ratgeber", "empfehlung",
                "лампа", "свет", "идея", "совет", "советовать", "рекомендация",
                "luz", "luce", "lumière", "idée", "consejo", "consiglio", "conseil", "συμβουλή", "نصيحة"
            ),
            phrases = setOf("məsləhət görmək", "məsləhət vermək", "faydalı məsləhət"),
            forbiddenHints = setOf("yüngül", "açıq", "white", "ağ", "color", "colour", "rəng", "weight", "çay pulu")
        ),
        VisualRule(
            emoji = "🎁",
            exactWords = setOf(
                "gift", "gifts", "surprise", "hədiyyə", "hədiyyələr", "hediye", "geschenk",
                "подарок", "сюрприз", "regalo", "cadeau", "δῶρο", "هدية"
            )
        ),
        VisualRule(
            emoji = "🎈",
            exactWords = setOf(
                "party", "birthday", "celebration", "celebrate", "festival",
                "parti", "ad günü", "bayram", "geburtstag", "feier", "feiern",
                "праздник", "вечеринка", "день рождения", "fiesta", "cumpleaños", "festa", "fête", "anniversaire"
            )
        ),

        // Transport & Travel
        VisualRule(
            emoji = "🚗",
            exactWords = setOf(
                "car", "cars", "automobile", "drive", "driver", "taxi",
                "maşın", "avtomobil", "sürücü", "taksi", "araba", "auto", "wagen", "fahren",
                "машина", "автомобиль", "водитель", "такси", "coche", "macchina", "voiture", "αυτοκίνητο", "سيارة"
            )
        ),
        VisualRule(
            emoji = "🚌",
            exactWords = setOf("bus", "avtobus", "otobüs", "автобус", "autobús", "autobus", "λεωφορείο", "حافلة")
        ),
        VisualRule(
            emoji = "🚆",
            exactWords = setOf(
                "train", "trains", "metro", "subway", "railway", "station",
                "qatar", "vağzal", "tren", "zug", "bahnhof", "поезд", "вокзал", "метро",
                "treno", "gare", "stazione", "قطار"
            )
        ),
        VisualRule(
            emoji = "✈️",
            exactWords = setOf(
                "plane", "airplane", "flight", "airport", "fly", "pilot",
                "təyyarə", "uçuş", "uçak", "hava limanı", "aeroport",
                "flugzeug", "flughafen", "flug", "fliegen",
                "самолёт", "самолет", "аэропорт", "полёт", "полет",
                "avión", "aeropuerto", "aereo", "avion", "αεροπλάνο", "طائرة"
            )
        ),
        VisualRule(
            emoji = "🚲",
            exactWords = setOf("bike", "bicycle", "velosiped", "bisiklet", "fahrrad", "велосипед", "bicicleta", "bicicletta", "vélo")
        ),
        VisualRule(
            emoji = "🚢",
            exactWords = setOf(
                "ship", "boat", "ferry", "harbor", "port", "gəmi", "qayıq", "liman", "gemi",
                "schiff", "boot", "hafen", "корабль", "лодка", "порт", "barco", "nave", "bateau"
            )
        ),
        VisualRule(
            emoji = "🏨",
            exactWords = setOf("hotel", "hostel", "otel", "mehmanxana", "гостиница", "отель", "albergo", "hôtel", "ξενοδοχείο", "فندق")
        ),
        VisualRule(
            emoji = "🗺️",
            exactWords = setOf(
                "map", "street", "road", "city", "town", "village", "bridge",
                "xəritə", "küçə", "yol", "şəhər", "kənd", "körpü", "harita", "sokak", "şehir",
                "karte", "straße", "stadt", "dorf", "карта", "улица", "дорога", "город", "деревня",
                "mapa", "calle", "ciudad", "mappa", "città", "ville", "مدينة"
            )
        ),
        VisualRule(
            emoji = "🧳",
            exactWords = setOf(
                "travel", "trip", "journey", "suitcase", "luggage", "bag", "backpack",
                "səyahət", "çamadan", "seyahat", "bavul", "çanta", "reise", "koffer", "tasche",
                "путешествие", "поездка", "чемодан", "сумка", "viaje", "viaggio", "voyage", "ταξίδι", "سفر"
            ),
            stems = setOf("путешеств", "səyahət", "seyahat")
        ),
        VisualRule(
            emoji = "🎫",
            exactWords = setOf(
                "ticket", "tickets", "passport", "visa", "boarding",
                "bilet", "pasport", "viza", "ticket", "pass", "билет", "паспорт", "виза",
                "billete", "biglietto", "billet", "εισιτήριο", "تذكرة"
            )
        ),
        VisualRule(
            emoji = "🏖️",
            exactWords = setOf(
                "beach", "vacation", "holiday", "resort", "çimərlik", "tətil", "plaj", "tatil",
                "strand", "urlaub", "пляж", "отпуск", "playa", "spiaggia", "plage"
            )
        ),

        // Nature, Weather & Time
        VisualRule(
            emoji = "☀️",
            exactWords = setOf(
                "sun", "sunny", "summer", "hot", "warm", "morning", "sunshine",
                "günəş", "günəşli", "yay", "isti", "səhər", "güneş", "sıcak", "sabah",
                "sonne", "sommer", "warm", "morgen", "morgens", "солнце", "солнечно", "лето", "летом", "тепло", "жарко", "утро", "утром",
                "verano", "sole", "soleado", "estate", "soleil", "été", "ήλιος", "شمس"
            )
        ),
        VisualRule(
            emoji = "🌙",
            exactWords = setOf(
                "moon", "night", "midnight", "evening", "tonight",
                "gecə", "axşam", "gece", "akşam", "mond", "nacht", "nachts", "abend", "abends",
                "луна", "ночь", "вечер", "вечером", "luna", "noche", "notte", "lune", "nuit", "φεγγάρι", "قمر", "ليل"
            ),
            forbiddenHints = setOf("monday", "lunes", "lunedì", "bazar ertəsi")
        ),
        VisualRule(
            emoji = "🌧️",
            exactWords = setOf(
                "rain", "rainy", "umbrella", "storm", "yağış", "yağışlı", "çətir", "yağmur", "yağmurlu", "şemsiye",
                "regen", "regnerisch", "schirm", "дождь", "зонт", "lluvia", "llover", "pioggia", "pluie", "βροχή", "مطر"
            )
        ),
        VisualRule(
            emoji = "❄️",
            exactWords = setOf(
                "snow", "snowy", "winter", "cold", "ice", "freezing",
                "qar", "qarlı", "qış", "soyuq", "buz", "kar", "kış", "soğuk",
                "schnee", "winter", "kalt", "eis", "снег", "зима", "зимой", "холод", "холодно", "лёд", "лед",
                "nieve", "invierno", "neve", "inverno", "neige", "hiver", "χιόνι", "ثلج"
            )
        ),
        VisualRule(
            emoji = "🌬️",
            exactWords = setOf(
                "wind", "windy", "air", "breeze", "külək", "küləkli", "hava", "rüzgar",
                "wind", "luft", "ветер", "воздух", "viento", "vento", "vent", "άνεμος", "رياح"
            )
        ),
        VisualRule(
            emoji = "🌈",
            exactWords = setOf(
                "rainbow", "weather", "sky", "cloud", "cloudy", "bulud", "buludlu", "səma", "gökyüzü",
                "regenbogen", "wetter", "himmel", "wolke", "небо", "погода", "облако",
                "cielo", "tiempo", "tempo", "nuage", "göy qurşağı"
            ),
            phrases = setOf("göy qurşağı", "hava proqnozu")
        ),
        VisualRule(
            emoji = "🔥",
            exactWords = setOf("fire", "flame", "alov", "ateş", "feuer", "огонь", "пожар", "fuego", "fuoco", "feu", "φωτιά", "نار"),
            soloAzWords = setOf("od")
        ),
        VisualRule(
            emoji = "🌊",
            exactWords = setOf(
                "sea", "ocean", "river", "lake", "wave", "dəniz", "göl", "okean", "deniz", "nehir",
                "meer", "ozean", "fluss", "море", "океан", "река", "озеро",
                "mar", "mare", "mer", "θάλασσα", "بحر"
            ),
            forbiddenHints = setOf("tea", "tee", "чай", "thé", "τσάι", "شاي")
        ),
        VisualRule(
            emoji = "⛰️",
            exactWords = setOf("mountain", "mountains", "hill", "dağ", "dağlar", "berg", "berge", "гора", "горы", "montaña", "montagna", "montagne", "βουνό", "جبل")
        ),
        VisualRule(
            emoji = "🌳",
            exactWords = setOf(
                "tree", "trees", "forest", "woods", "park", "ağac", "meşə", "ağaç", "orman",
                "baum", "bäume", "wald", "дерево", "лес", "парк", "árbol", "bosque", "albero", "arbre", "δέντρο", "شجرة"
            )
        ),
        VisualRule(
            emoji = "🌸",
            exactWords = setOf(
                "flower", "flowers", "garden", "spring", "rose", "gül", "çiçək", "bağça", "bahar",
                "blume", "blumen", "garten", "frühling", "цветок", "цветы", "сад", "весна",
                "flor", "jardín", "fiore", "primavera", "fleur", "jardin", "λουλούδι", "وردة"
            )
        ),
        VisualRule(
            emoji = "⏰",
            exactWords = setOf(
                "time", "clock", "hour", "minute", "now", "today", "tomorrow", "yesterday", "early", "late",
                "vaxt", "saat", "dəqiqə", "saniyə", "indi", "bugün", "dünən", "erkən", "gec", "zaman", "şimdi",
                "zeit", "uhr", "stunde", "minute", "jetzt", "heute", "gestern",
                "время", "час", "часы", "минута", "сейчас", "сегодня", "завтра", "вчера",
                "hora", "ahora", "hoy", "adesso", "oggi", "heure", "maintenant", "ώρα", "وقت", "ساعة"
            ),
            soloAzWords = setOf("ora")
        ),
        VisualRule(
            emoji = "📅",
            exactWords = setOf(
                "day", "days", "week", "weekend", "finde", "month", "year", "date", "calendar",
                "monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday",
                "january", "february", "march", "april", "june", "july", "august", "september", "october", "november", "december",
                "gün", "həftə", "tarix", "təqvim", "hafta", "yıl", "tag", "woche", "wochenende", "monat", "jahr",
                "день", "неделя", "месяц", "год", "дата", "календарь", "понедельник", "воскресенье", "выходные", "выходной",
                "día", "semana", "año", "lunes", "giorno", "lunedì", "jour", "semaine", "ημέρα", "يوم"
            ),
            soloAzWords = setOf("ay", "il", "mes"),
            phrases = setOf("həftə sonu", "altı bazar", "altı-bazar", "bazar ertəsi", "bazar günü", "bu gün"),
            forbiddenHints = setOf("səma", "göy", "qəmər", "قَمَرٌ", "قمر", "moon", "luna", "mond", "луна", "lune")
        ),

        // Education, Work & Tech
        VisualRule(
            emoji = "📚",
            exactWords = setOf(
                "book", "books", "library", "read", "reading", "study", "learn", "education", "exam", "test", "homework",
                "kitab", "kitabxana", "oxu", "oxumaq", "öyrən", "öyrənmək", "təhsil", "imtahan", "kitap", "oku",
                "buch", "bücher", "bibliothek", "lesen", "lernen", "studium", "prüfung",
                "книга", "библиотека", "читать", "учить", "учиться", "экзамен", "учёба",
                "libro", "leer", "estudiar", "leggere", "livre", "lire", "βιβλίο", "كتاب"
            ),
            stems = setOf("biblioth", "библиот", "kitabxan")
        ),
        VisualRule(
            emoji = "✍️",
            exactWords = setOf(
                "write", "writer", "writing", "letter", "pen", "pencil", "paper", "note", "notebook", "sign", "signature",
                "yazmaq", "yazıçı", "məktub", "qələm", "kağız", "dəftər", "imza", "kalem",
                "schreiben", "unterschreiben", "brief", "stift", "papier", "heft",
                "писать", "написать", "письмо", "ручка", "карандаш", "бумага", "тетрадь", "подпись",
                "escribir", "carta", "scrivere", "écrire", "lettre", "γράφω", "كتب"
            ),
            forbiddenHints = setOf("spring", "bahar", "rəqəm", "рəбіъ", "رَبِيع")
        ),
        VisualRule(
            emoji = "🏫",
            exactWords = setOf(
                "school", "university", "college", "class", "classroom", "lesson", "course",
                "məktəb", "universitet", "dərs", "sinif", "okul", "schule", "universität", "klasse",
                "школа", "университет", "урок", "класс", "escuela", "scuola", "école", "σχολείο", "مدرسة"
            )
        ),
        VisualRule(
            emoji = "💼",
            exactWords = setOf(
                "work", "job", "career", "business", "company", "manager", "boss", "meeting", "interview", "cv",
                "peşə", "karyera", "biznes", "şirkət", "menecer", "iclas", "müsahibə", "çalışmaq", "işləmək",
                "arbeit", "arbeiten", "beruf", "karriere", "firma", "besprechung",
                "работа", "работать", "профессия", "карьера", "бизнес", "компания", "встреча", "собеседование",
                "trabajo", "lavoro", "travail", "δουλειά", "عمل"
            ),
            soloAzWords = setOf("iş")
        ),
        VisualRule(
            emoji = "💻",
            exactWords = setOf(
                "computer", "laptop", "internet", "website", "software", "app", "program", "technology", "digital", "robot", "keyboard",
                "kompüter", "noutbuk", "internet", "proqram", "texnologiya", "rəqəmsal", "bilgisayar",
                "computer", "laptop", "programm", "technologie", "компьютер", "ноутбук", "интернет", "программа", "технология",
                "ordenador", "computadora", "ordinateur", "υπολογιστής", "حاسوب"
            ),
            phrases = setOf("süni intellekt", "artificial intelligence")
        ),
        VisualRule(
            emoji = "📷",
            exactWords = setOf(
                "photo", "photograph", "camera", "picture", "image", "selfie",
                "şəkil", "foto", "kamera", "fotoğraf", "kamera", "bild", "foto",
                "фото", "фотография", "камера", "картинка", "cámara", "foto", "immagine", "φωτογραφία", "صورة"
            )
        ),

        // Clothes
        VisualRule(
            emoji = "👗",
            exactWords = setOf("dress", "skirt", "ətək", "elbise", "kleid", "rock", "платье", "юбка", "vestido", "abito", "robe"),
            soloAzWords = setOf("don"),
            forbiddenHints = setOf("lord", "sir", "mr", "cənab", "gala", "studenten")
        ),
        VisualRule(
            emoji = "👕",
            exactWords = setOf(
                "shirt", "t-shirt", "tshirt", "clothes", "clothing", "wear", "sweater",
                "köynək", "geyim", "paltar", "gömlek", "kıyafet", "hemd", "kleidung",
                "рубашка", "одежда", "футболка", "camisa", "ropa", "camicia", "chemise", "ρούχα", "قميص"
            )
        ),
        VisualRule(
            emoji = "🧥",
            exactWords = setOf("coat", "jacket", "palto", "pencək", "gödəkçə", "mantel", "jacke", "пальто", "куртка", "abrigo", "chaqueta", "cappotto", "manteau")
        ),
        VisualRule(
            emoji = "👖",
            exactWords = setOf("pants", "jeans", "trousers", "şalvar", "cins", "pantolon", "hose", "брюки", "джинсы", "pantalón", "pantaloni", "pantalon")
        ),
        VisualRule(
            emoji = "👟",
            exactWords = setOf("shoe", "shoes", "boots", "sneakers", "ayaqqabı", "ayakkabı", "schuh", "schuhe", "обувь", "туфли", "zapato", "scarpa", "chaussure", "παπούτσι", "حذاء")
        ),
        VisualRule(
            emoji = "🎩",
            exactWords = setOf("hat", "cap", "papaq", "şapka", "mütze", "шляпа", "шапка", "sombrero", "cappello", "chapeau"),
            soloAzWords = setOf("hut"),
            forbiddenHints = setOf("koma", "daxma", "cabin", "diri")
        ),

        // Health, Body & Emotions
        VisualRule(
            emoji = "❤️",
            exactWords = setOf(
                "love", "lovely", "heart", "romantic", "affection",
                "sevgi", "ürək", "sevmək", "aşk", "kalp", "liebe", "lieben", "herz",
                "любовь", "любить", "сердце", "amor", "corazón", "amore", "cuore", "amour", "cœur", "αγάπη", "حب"
            ),
            stems = setOf("любов", "sevgil")
        ),
        VisualRule(
            emoji = "😊",
            exactWords = setOf(
                "happy", "smile", "smiling", "joy", "cheerful", "glad", "laugh", "fun",
                "xoşbəxt", "gülümsə", "şən", "sevinc", "mutlu", "gülümse",
                "glücklich", "lächeln", "froh", "freude", "счастливый", "счастье", "улыбка", "радость",
                "feliz", "sonrisa", "felice", "heureux", "sourire", "χαρούμενος", "سعيد"
            ),
            stems = setOf("счастлив", "lächel", "gülüms")
        ),
        VisualRule(
            emoji = "😢",
            exactWords = setOf(
                "sad", "unhappy", "cry", "crying", "tears",
                "kədərli", "kədər", "ağla", "ağlamaq", "qəmgin", "üzgün",
                "traurig", "weinen", "грустный", "грусть", "плакать", "triste", "λύπ"
            ),
            forbiddenHints = setOf("düzgün", "correct", "right", "exact")
        ),
        VisualRule(
            emoji = "😡",
            exactWords = setOf(
                "angry", "mad", "furious", "anger", "qəzəbli", "əsəbi", "kızgın", "sinirli",
                "wütend", "zornig", "злой", "сердитый", "гнев", "enojado", "arrabbiato", "colère"
            )
        ),
        VisualRule(
            emoji = "😴",
            exactWords = setOf(
                "sleep", "asleep", "sleepy", "tired", "nap", "yawn",
                "yat", "yatmaq", "yuxu", "yorğun", "uyku", "yorgun", "schlaf", "schlafen", "müde",
                "спать", "сон", "устал", "усталый", "dormir", "cansado", "dormire", "ύπνος", "نوم"
            )
        ),
        VisualRule(
            emoji = "🏥",
            exactWords = setOf(
                "hospital", "clinic", "health", "healthy", "sick", "ill", "pain", "hurt", "medicine", "pharmacy", "pill",
                "xəstəxana", "klinika", "sağlam", "sağlamlıq", "xəstə", "ağrı", "dərman", "aptek",
                "hastane", "sağlık", "hasta", "ilaç", "krankenhaus", "gesund", "krank", "schmerz", "medizin", "apotheke",
                "больница", "здоровье", "здоровый", "больной", "болит", "боль", "лекарство", "аптека",
                "hospital", "salud", "dolor", "ospedale", "salute", "hôpital", "santé", "νοσοκομείο", "مستشفى"
            ),
            stems = setOf("больниц", "лекарств", "здоров"),
            forbiddenHints = setOf("bread", "çörək", "ekmek", "хлеб", "bäckerei")
        ),
        VisualRule(
            emoji = "👁️",
            exactWords = setOf(
                "eye", "eyes", "see", "look", "sight", "glasses",
                "göz", "gözlər", "görmək", "baxmaq", "bakmak", "auge", "augen", "sehen", "blick",
                "глаз", "глаза", "видеть", "смотреть", "ojo", "occhio", "vedere", "œil", "voir", "μάτι", "عين"
            ),
            forbiddenHints = setOf("icazə", "qurd", "worm", "allow", "permit")
        ),
        VisualRule(
            emoji = "👂",
            exactWords = setOf(
                "ear", "ears", "hear", "listen", "hearing",
                "qulaq", "eşit", "eşitmək", "dinlə", "dinləmək", "kulak", "dinle", "ohr", "ohren", "hören", "zuhören",
                "ухо", "уши", "слышать", "слушать", "oído", "oreille", "αυτί", "أذن"
            )
        ),
        VisualRule(
            emoji = "🗣️",
            exactWords = setOf(
                "speak", "speaking", "talk", "talking", "tell", "voice", "language", "pronounce",
                "danış", "danışmaq", "səs", "dil", "konuş", "konuşmak", "sprechen", "sagen", "sprache", "stimme",
                "говорить", "сказать", "голос", "язык", "hablar", "decir", "parlare", "parler", "μιλώ", "لغة"
            ),
            forbiddenHints = setOf("sayı", "rəqəm", "number", "count", "count on", "balığı", "sole")
        ),
        VisualRule(
            emoji = "✋",
            exactWords = setOf(
                "hand", "hands", "finger", "fingers", "palm",
                "barmaq", "parmak", "hand", "hände", "finger",
                "рука", "руки", "палец", "mano", "main", "χέρι", "يد"
            ),
            soloAzWords = setOf("əl", "el")
        ),
        VisualRule(
            emoji = "🧠",
            exactWords = setOf(
                "brain", "think", "thought", "know", "knowledge", "mind", "memory", "remember", "smart", "clever", "understand",
                "beyin", "düşün", "düşünmək", "bilmək", "xatırla", "yaddaş", "ağıl", "ağıllı", "anla",
                "denken", "wissen", "verstehen", "gedächtnis", "gehirn", "klug",
                "мозг", "думать", "знать", "помнить", "память", "ум", "понимать",
                "pensar", "saber", "pensare", "penser", "μυαλό", "عقل"
            )
        ),

        // Music, Sport & Hobbies
        VisualRule(
            emoji = "🎵",
            exactWords = setOf(
                "music", "song", "sing", "singing", "melody", "concert", "radio",
                "musiqi", "mahnı", "müzik", "şarkı", "musik", "lied", "singen",
                "музыка", "песня", "петь", "концерт", "música", "canción", "musica", "musique", "chanson", "μουσική", "موسيقى"
            ),
            forbiddenHints = setOf("kitab", "book", "read", "lesen", "читать")
        ),
        VisualRule(
            emoji = "🎹",
            exactWords = setOf("piano", "pianino", "klavier", "пианино")
        ),
        VisualRule(
            emoji = "🎸",
            exactWords = setOf("guitar", "violin", "drum", "instrument", "gitara", "gitarre", "гитара", "guitarra", "chitarra", "guitare")
        ),
        VisualRule(
            emoji = "⚽",
            exactWords = setOf(
                "sport", "sports", "football", "soccer", "basketball", "tennis", "volleyball", "game", "games", "ball", "play", "player", "match", "team",
                "idman", "futbol", "oyun", "oynamaq", "oyunçu", "komanda", "spor",
                "spiel", "spielen", "fußball", "ball", "mannschaft",
                "спорт", "футбол", "игра", "играть", "игрок", "мяч", "команда",
                "deporte", "fútbol", "juego", "gioco", "calcio", "jeu", "ποδόσφαιρο", "كرة"
            ),
            soloAzWords = setOf("top"),
            forbiddenHints = setOf("mövzu", "topic", "laptop", "stop", "natəmiz", "dirty", "example", "misal", "rolle", "peak", "best")
        ),
        VisualRule(
            emoji = "🏃",
            exactWords = setOf(
                "run", "running", "walk", "walking", "jog", "move", "jump", "go", "come",
                "qaç", "qaçmaq", "gəz", "gəzmək", "tullan", "tullanmaq", "getmək", "gəlmək", "koş", "yürü",
                "laufen", "gehen", "kommen", "springen", "rennen",
                "бегать", "бежать", "идти", "прийти", "гулять", "прыгать",
                "correr", "caminar", "correre", "courir", "τρέχω", "يجري"
            )
        ),
        VisualRule(
            emoji = "🎬",
            exactWords = setOf(
                "movie", "movies", "film", "films", "cinema", "video", "actor", "actress", "theater", "theatre",
                "kino", "film", "video", "aktyor", "aktrisa", "teatr", "sinema",
                "фильм", "кино", "видео", "актёр", "театр", "película", "cine", "cinéma", "ταινία", "فيلم"
            )
        ),
        VisualRule(
            emoji = "🎨",
            exactWords = setOf(
                "arts", "paint", "painting", "draw", "drawing", "color", "colour", "artist", "museum", "design",
                "rəsm", "incəsənət", "rəng", "rəssam", "muzey", "dizayn", "sanat", "renk",
                "kunst", "farbe", "malen", "künstler", "искусство", "цвет", "рисовать", "художник",
                "arte", "colore", "couleur", "τέχνη", "فن"
            ),
            soloAzWords = setOf("art"),
            forbiddenHints = setOf("növ", "tərz", "arxa", "dalbadal")
        ),

        // Colors
        VisualRule(emoji = "🔴", exactWords = setOf("red", "qırmızı", "kırmızı", "rot", "красный", "красная", "красное", "rojo", "rosso", "rouge", "κόκκινο", "κόκκινος", "أحمر")),
        VisualRule(emoji = "🔵", exactWords = setOf("blue", "mavi", "göy", "blau", "синий", "голубой", "azul", "blu", "bleu", "μπλε", "أزرق")),
        VisualRule(emoji = "🟢", exactWords = setOf("green", "yaşıl", "yeşil", "grün", "зелёный", "зеленый", "verde", "vert", "πράσινο", "πράσινος", "أخضر")),
        VisualRule(emoji = "🟡", exactWords = setOf("yellow", "sarı", "sari", "gelb", "жёлтый", "желтый", "amarillo", "giallo", "jaune", "κίτρινο", "κίτρινος", "أصفر")),
        VisualRule(emoji = "⚫", exactWords = setOf("black", "dark", "qara", "siyah", "schwarz", "чёрный", "черный", "negro", "nero", "noir", "μαύρο", "μαύρος", "أسود")),
        VisualRule(emoji = "⚪", exactWords = setOf("white", "bəyaz", "beyaz", "weiß", "weiss", "белый", "белая", "blanco", "bianco", "blanc", "blanche", "άσπρο", "άσπρος", "أبيض"), soloAzWords = setOf("ağ")),

        // Numbers & Directions
        VisualRule(emoji = "1️⃣", exactWords = setOf("one", "first", "eins", "erste", "один", "первый", "uno", "primero", "ένα", "واحد"), soloAzWords = setOf("bir")),
        VisualRule(emoji = "2️⃣", exactWords = setOf("two", "second", "iki", "ikinci", "zwei", "zweite", "два", "второй", "due", "deux", "δύο", "اثنان"), soloAzWords = setOf("dos"), forbiddenHints = setOf("arxa", "geri", "back")),
        VisualRule(emoji = "3️⃣", exactWords = setOf("three", "third", "üç", "üçüncü", "drei", "dritte", "три", "третий", "tres", "tre", "trois", "τρία", "ثلاثة")),
        VisualRule(
            emoji = "🧭",
            exactWords = setOf(
                "north", "south", "east", "west", "left", "right", "direction", "compass", "here", "there", "where",
                "şimal", "cənub", "şərq", "qərb", "sağ", "istiqamət", "bura", "ora", "harada",
                "links", "rechts", "norden", "süden", "osten", "westen", "wo",
                "север", "юг", "восток", "запад", "лево", "право", "где",
                "izquierda", "derecha", "sinistra", "destra", "gauche", "droite"
            ),
            soloAzWords = setOf("sol"),
            forbiddenHints = setOf("sun", "sunny", "günəş", "solaire", "soleil", "correct", "düzgün", "doğru", "übrig", "qalıq")
        ),
        VisualRule(
            emoji = "⭐",
            exactWords = setOf(
                "star", "stars", "dream", "hope", "luck", "lucky",
                "ulduz", "xəyal", "ümid", "şans", "yıldız",
                "stern", "traum", "glück", "звезда", "мечта", "надежда", "удача",
                "estrella", "stella", "étoile", "αστέρι", "نجمة"
            )
        ),
        VisualRule(
            emoji = "🌍",
            exactWords = setOf(
                "world", "earth", "planet", "country", "countries", "nation", "global", "international",
                "dünya", "yer", "planet", "ölkə", "ölkələr", "ülke",
                "welt", "erde", "land", "länder", "мир", "земля", "страна",
                "mundo", "país", "tierra", "mondo", "monde", "κόσμος", "عالم"
            )
        )
    )

    private val TOPIC_FALLBACK: List<Pair<String, String>> = listOf(
        "food" to "🍽️", "qida" to "🍽️", "restaurant" to "🍽️",
        "travel" to "✈️", "səyahət" to "✈️", "hotel" to "🏨",
        "family" to "👨‍👩‍👧‍👦", "ailə" to "👨‍👩‍👧‍👦",
        "health" to "🏥", "sağlamlıq" to "🏥", "body" to "🫀",
        "work" to "💼", "business" to "💼", "office" to "💼", "iş" to "💼",
        "school" to "📚", "education" to "🎓", "təhsil" to "🎓",
        "tech" to "💻", "digital" to "💻", "media" to "📰",
        "nature" to "🌿", "weather" to "🌤️", "təbiət" to "🌿",
        "sport" to "⚽", "hobby" to "🎯", "music" to "🎵",
        "cloth" to "👕", "geyim" to "👕", "shop" to "🛒",
        "time" to "⏰", "zaman" to "⏰", "daily" to "☀️",
        "animal" to "🐾", "heyvan" to "🐾",
        "home" to "🏠", "house" to "🏠", "ev" to "🏠",
        "greet" to "👋", "ünsiyyət" to "💬", "rabitə" to "💬", "comm" to "💬",
        "color" to "🎨", "rəng" to "🎨",
        "number" to "🔢", "say" to "🔢",
        "city" to "🏙️", "şəhər" to "🏙️",
        "emotion" to "😊", "feel" to "💛",
        "verb" to "⚡", "feil" to "⚡",
        "adj" to "✨", "sifət" to "✨"
    )

    private val PASTEL_PALETTE = listOf(
        Color(0xFFECFDF5), // mint
        Color(0xFFEFF6FF), // sky
        Color(0xFFFFFBEB), // buttercream
        Color(0xFFF5F3FF), // lavender
        Color(0xFFFFF1F2), // rose
        Color(0xFFF0FDFA)  // seafoam
    )

    /**
     * Removes parenthetical notes like "(kişi)", "(computer science)" and discards
     * long WordNet/dictionary definition sentences so prepositions like "at" or "it"
     * never hijack the visual illustration.
     */
    private fun sanitizeGlosses(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        val noParens = PAREN_REGEX.replace(raw, " ")
        return noParens
            .split(GLOSS_SPLIT_REGEX)
            .map { it.trim().lowercase(Locale.ROOT) }
            .filter { chunk ->
                if (chunk.isBlank()) return@filter false
                val wc = chunk.split(Regex("\\s+")).count { it.isNotBlank() }
                wc in 1..4
            }
    }

    private fun tokenize(text: String): List<String> =
        text.lowercase(Locale.ROOT)
            .split(TOKEN_SPLIT_REGEX)
            .filter { it.length >= 2 }

    private fun containsWholePhrase(text: String, phrase: String): Boolean {
        val normText = " ${tokenize(text).joinToString(" ")} "
        val normPhrase = " ${tokenize(phrase).joinToString(" ")} "
        return normPhrase.trim().isNotEmpty() && normText.contains(normPhrase)
    }

    /**
     * Cross-language homograph firewall: target-language words that collide with unrelated
     * words in another language are allowed ONLY when learning one of the specified languages.
     */
    private val TARGET_WORD_ONLY_IN: Map<String, Set<String>> = mapOf(
        "gift" to setOf("en"),
        "plage" to setOf("fr"),
        "plane" to setOf("en"),
        "star" to setOf("en", "fr"),
        "bin" to setOf("en"),
        "hat" to setOf("en"),
        "tür" to setOf("de"),
        "mum" to setOf("en"),
        "salt" to setOf("en"),
        "bank" to setOf("en", "de"),
        "sure" to setOf("en"),
        "merci" to setOf("fr"),
        "eşit" to setOf("az"),
        "red" to setOf("en"),
        "para" to setOf("tr", "az"),
        "alma" to setOf("tr", "az"),
        "sor" to setOf("tr", "az"),
        "hasta" to setOf("tr", "az"),
        "haber" to setOf("tr"),
        "porte" to setOf("fr"),
        "mantel" to setOf("de"),
        "car" to setOf("en"),
        "fil" to setOf("tr", "az"),
        "bal" to setOf("tr", "az"),
        "tort" to setOf("ru", "tr", "az"),
        "torta" to setOf("es"),
        "rock" to setOf("de"),
        "aile" to setOf("tr"),
        "belge" to setOf("tr"),
        "sale" to setOf("it"),
        "chair" to setOf("en"),
        "estate" to setOf("it"),
        "sole" to setOf("it"),
        "main" to setOf("fr"),
        "brief" to setOf("de"),
        "strand" to setOf("de"),
        "handy" to setOf("de"),
        "due" to setOf("it"),
        "rat" to setOf("de"),
        "tag" to setOf("de"),
        "gut" to setOf("de"),
        "kind" to setOf("de"),
        "camera" to setOf("en"),
        "sopa" to setOf("es"),
        "pay" to setOf("en"),
        "water" to setOf("en"),
        "spring" to setOf("en"),
        "piano" to setOf("en", "de", "es", "fr"),
        "see" to setOf("en"),
        "tee" to setOf("de"),
        "trip" to setOf("en"),
        "prima" to setOf("de"),
        "meal" to setOf("en"),
        "metro" to setOf("en", "fr", "tr"),
        "ora" to setOf("tr", "az"),
        "firma" to setOf("de"),
        "leer" to setOf("de"),
        "come" to setOf("en"),
        "mare" to setOf("it"),
        "chat" to setOf("en"),
        "gauche" to setOf("fr"),
        "fine" to setOf("en"),
        "land" to setOf("en", "fr"),
        "auge" to setOf("de"),
        "boot" to setOf("de"),
        "boy" to setOf("en"),
        "cap" to setOf("en"),
        "latte" to setOf("it"),
        "baba" to setOf("tr", "az"),
        "man" to setOf("en"),
        "pis" to setOf("tr", "az"),
        "male" to setOf("en", "de"),
        "ok" to setOf("en"),
        "bien" to setOf("es", "fr"),
        "hot" to setOf("en"),
        "ciao" to setOf("it"),
        "preis" to setOf("de"),
        "boss" to setOf("en", "fr"),
        "baby" to setOf("en"),
        "black" to setOf("en"),
        "book" to setOf("en"),
        "bull" to setOf("en"),
        "course" to setOf("en"),
        "office" to setOf("en"),
        "sofa" to setOf("en", "de"),
        "party" to setOf("en", "de", "fr"),
        "terrible" to setOf("en", "fr"),
        "niña" to setOf("es"),
        "color" to setOf("en", "es"),
        "no" to setOf("en", "es", "it"),
        "non" to setOf("fr"),
        "time" to setOf("en"),
        "key" to setOf("en"),
        "fly" to setOf("en"),
        "correct" to setOf("en"),
        "look" to setOf("en"),
        "meeting" to setOf("en"),
        "amor" to setOf("es"),
        "abito" to setOf("it"),
        "doccia" to setOf("it"),
        "donna" to setOf("it"),
        "rumore" to setOf("it"),
        "uomo" to setOf("it"),
        "bene" to setOf("it"),
        "bar" to setOf("en", "de", "es", "fr", "it", "tr"),
        "form" to setOf("en", "de", "tr"),
        "film" to setOf("en", "de", "it", "tr")
    )

    private fun isTokenAllowedForLanguage(token: String, langCode: String): Boolean {
        val allowed = TARGET_WORD_ONLY_IN[token] ?: return true
        if (langCode.isBlank()) return false // fail-safe: block ambiguous cross-language homographs if language unknown
        return langCode in allowed
    }

    /**
     * Resolves a vivid object illustration emoji for a word using both its target-language
     * text and its sanitized short translation gloss(es), optionally falling back to a clean topic illustration.
     */
    fun emojiForWord(
        targetText: String,
        translation: String = "",
        topic: String = "",
        fallbackEmoji: String = "📘",
        language: String = "",
        useTopicFallback: Boolean = true
    ): String {
        val langCode = language.trim().lowercase(Locale.ROOT)
        val cleanTarget = PAREN_REGEX.replace(targetText.trim(), " ").lowercase(Locale.ROOT)
        val transGlosses = sanitizeGlosses(translation)

        val targetTokens = tokenize(cleanTarget)
        val safeTargetTokens = if (targetTokens.size >= 4) {
            emptyList() // avoid matching a single noun inside long compound definitions/sentences
        } else {
            targetTokens.filter { isTokenAllowedForLanguage(it, langCode) }
        }
        val transTokens = transGlosses.flatMap { tokenize(it) }
        val allTokens = targetTokens + transTokens
        val combinedClean = (listOf(cleanTarget) + transGlosses).joinToString(" ")

        // 1. Multi-word phrase match (highest precision)
        for (rule in RULES) {
            if (rule.forbiddenHints.isNotEmpty() && allTokens.any { it in rule.forbiddenHints }) continue
            if (rule.phrases.any { phr -> containsWholePhrase(combinedClean, phr) }) {
                return rule.emoji
            }
        }

        // 2. Exact single-word match:
        //    - Target word tokens match strictly when allowed for [language] (zero cross-language homographs!).
        //    - Translation (AZ) tokens match ONLY when the ENTIRE cleaned gloss is that single word.
        val soloTransGlosses = transGlosses.map { tokenize(it) }.filter { it.size == 1 }.map { it.first() }
        for (rule in RULES) {
            if (rule.forbiddenHints.isNotEmpty() && allTokens.any { it in rule.forbiddenHints }) continue
            if (safeTargetTokens.any { it in rule.exactWords } || soloTransGlosses.any { it in rule.exactWords }) {
                return rule.emoji
            }
        }

        // 3. Ambiguous short/homograph Azerbaijani words (e.g. "at", "it", "ay", "əl"):
        // match ONLY when the entire cleaned TRANSLATION gloss equals that word — never from target text!
        for (rule in RULES) {
            if (rule.soloAzWords.isEmpty()) continue
            if (rule.forbiddenHints.isNotEmpty() && allTokens.any { it in rule.forbiddenHints }) continue
            if (soloTransGlosses.any { it in rule.soloAzWords }) {
                return rule.emoji
            }
        }

        // 4. Explicit safe morphological prefix stems (>= 5 chars, word-start only — NEVER inner substring!)
        for (rule in RULES) {
            if (rule.stems.isEmpty()) continue
            if (rule.forbiddenHints.isNotEmpty() && allTokens.any { it in rule.forbiddenHints }) continue
            if (rule.stems.any { stem -> stem.length >= 5 && (safeTargetTokens.any { it.startsWith(stem) } || soloTransGlosses.any { it.startsWith(stem) }) }) {
                return rule.emoji
            }
        }

        // 5. Optional clean topic fallback (disabled in 2x2 grids so distinct words never repeat one icon)
        if (useTopicFallback) {
            val topicLower = topic.lowercase(Locale.ROOT)
            for ((key, emo) in TOPIC_FALLBACK) {
                if (key == "ev" || key == "home" || key == "house" || key == "daily") continue
                if (topicLower.contains(key)) return emo
            }
        }
        return fallbackEmoji
    }

    private data class DrawableRule(
        @DrawableRes val resId: Int,
        val phrases: Set<String> = emptySet(),
        val exactWords: Set<String> = emptySet(),
        val forbiddenHints: Set<String> = emptySet()
    )

    private val DRAWABLE_RULES: List<DrawableRule> = listOf(
        DrawableRule(
            resId = R.drawable.img_cartoon_hello_1798089333698,
            phrases = setOf("good morning", "sabahın xeyir", "sabahınız xeyir", "доброе утро", "guten morgen", "buenos días", "buongiorno"),
            exactWords = setOf("hello", "salam", "merhaba", "hallo", "привет", "здравствуйте", "hola", "ciao", "bonjour", "γεια", "مرحبا", "مرحباً"),
            forbiddenHints = setOf("qıf", "χαρά", "hələlik", "see you")
        ),
        DrawableRule(
            resId = R.drawable.img_cartoon_goodbye_1798089333789,
            phrases = setOf("see you", "γεια χαρά", "sağ olun", "salamat qalın", "güle güle", "hoşça kal", "auf wiedersehen", "до свидания", "au revoir", "مع السلامة"),
            exactWords = setOf("goodbye", "bye", "farewell", "hələlik", "əlvida", "görüşərik", "hoşçakal", "tschüss", "пока", "adiós", "arrivederci", "αντίο"),
            forbiddenHints = setOf("merci", "thank", "təşəkkür", "momento", "pronto", "ora", "idareten", "παρόν", "while")
        ),
        DrawableRule(
            resId = R.drawable.img_cartoon_how_are_you_1798089334710,
            phrases = setOf("how are you", "как дела", "wie geht", "nasılsın", "comment allez", "cómo estás", "come stai"),
            exactWords = setOf("necəsən", "necəsiniz", "conversation", "dialogue", "dialoq"),
            forbiddenHints = setOf("parlato", "spoken")
        ),
        DrawableRule(
            resId = R.drawable.img_cartoon_good_ok_1798089334063,
            exactWords = setOf("ok", "okay", "good", "yaxşı", "yaxşıyam", "хорошо", "gut", "bueno", "bene", "bien"),
            forbiddenHints = setOf(
                "supermarket", "hipermarket", "υπεραγορά", "delicious", "ləzzətli", "mal", "wares", "goods",
                "supervisor", "manager", "müdir", "goodbye", "farewell", "əlvida", "salamat",
                "please", "zəhmət", "xahiş", "lütfen", "bitte", "пожалуйста", "thank", "təşəkkür", "sağ ol",
                "best", "better", "daha", "ən", "ox", "arrow", "bağırsaq", "intestine", "cord",
                "être", "aimé", "que", "más", "ahora", "parecido", "meno", "male", "iyi ki",
                "come on", "enough", "bəs", "indi", "красотка", "basta", "hurlant", "well", "puits", "بِئْر", "قَلِيب"
            )
        ),
        DrawableRule(
            resId = R.drawable.img_cartoon_man_1798089335055,
            exactWords = setOf("man", "kişi", "mann", "мужчина", "hombre", "uomo", "homme", "άντρας", "رجل"),
            forbiddenHints = setOf(
                "şəxs", "ümumi şəxs", "pronoun", "əvəzlik", "tanış olmağa şadam", "manner", "tərz",
                "sonuncu", "axırıncı", "final", "last", "attack", "sensiblen", "mənim", "my",
                "jack", "hive", "valet", "ruche", "salesman", "vendeur", "countryman",
                "erkək", "male", "mâle", "varón", "мужик", "простолюдин", "commoner"
            )
        )
    )

    /**
     * Resolves a bundled 3D Pixar/clay cartoon drawable illustration strictly by whole phrase
     * or whole token on sanitized short text (never substring-matching inside definitions or
     * cross-language homographs).
     */
    @DrawableRes
    fun drawableForWord(
        targetText: String,
        translation: String = "",
        topic: String = "",
        language: String = ""
    ): Int? {
        val langCode = language.trim().lowercase(Locale.ROOT)
        val cleanTarget = PAREN_REGEX.replace(targetText.trim(), " ").lowercase(Locale.ROOT)
        val transGlosses = sanitizeGlosses(translation)
        val targetTokens = tokenize(cleanTarget)
        val safeTargetTokens = if (targetTokens.size >= 4) {
            emptyList()
        } else {
            targetTokens.filter { isTokenAllowedForLanguage(it, langCode) }
        }
        val soloTransGlosses = transGlosses.map { tokenize(it) }.filter { it.size == 1 }.map { it.first() }
        val allTokens = targetTokens + transGlosses.flatMap { tokenize(it) }
        val combinedClean = (listOf(cleanTarget) + transGlosses).joinToString(" ")

        // 1. Exact phrase match (only on short entries so sentences don't hijack!)
        for (rule in DRAWABLE_RULES) {
            if (rule.forbiddenHints.isNotEmpty() && allTokens.any { it in rule.forbiddenHints }) continue
            if (rule.phrases.any { phr -> containsWholePhrase(combinedClean, phr) }) {
                return rule.resId
            }
        }
        // 2. Exact whole-token match (single-word target or single-word AZ gloss only!)
        if (targetTokens.size <= 2) {
            for (rule in DRAWABLE_RULES) {
                if (rule.forbiddenHints.isNotEmpty() && allTokens.any { it in rule.forbiddenHints }) continue
                if (safeTargetTokens.any { it in rule.exactWords } || soloTransGlosses.any { it in rule.exactWords }) {
                    return rule.resId
                }
            }
        }
        return null
    }

    /** Soft pastel backdrop tinted consistently per word/concept. */
    fun pastelBackgroundFor(key: String): Color {
        val idx = (key.hashCode() and 0x7FFFFFFF) % PASTEL_PALETTE.size
        return PASTEL_PALETTE[idx]
    }
}

/**
 * Clean, elevated rounded cartoon illustration card displaying a real 3D clay/Pixar
 * illustration when matched, or a lively pastel cartoon-styled art card otherwise.
 */
@Composable
fun WordIllustrationCard(
    emoji: String,
    accentColor: Color,
    badgeText: String? = null,
    caption: String? = null,
    @DrawableRes drawableRes: Int? = null,
    cardSize: Dp = 172.dp,
    emojiSize: TextUnit = 82.sp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val surfaceBg = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFAF9F7),
            accentColor.copy(alpha = 0.22f)
        )
    )
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFFFAF9F7),
        shadowElevation = 6.dp,
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.34f)),
        modifier = modifier
            .size(cardSize)
            .clip(RoundedCornerShape(28.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(surfaceBg),
            contentAlignment = Alignment.Center
        ) {
            if (drawableRes != null) {
                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = caption ?: emoji,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // Soft cartoon bubble shapes behind the central visual
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = accentColor.copy(alpha = 0.14f),
                        radius = size.minDimension * 0.40f,
                        center = Offset(size.width * 0.5f, size.height * 0.5f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.55f),
                        radius = size.minDimension * 0.12f,
                        center = Offset(size.width * 0.80f, size.height * 0.22f)
                    )
                    drawCircle(
                        color = accentColor.copy(alpha = 0.18f),
                        radius = size.minDimension * 0.08f,
                        center = Offset(size.width * 0.18f, size.height * 0.78f)
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(10.dp)
                ) {
                    Text(
                        text = emoji,
                        fontSize = emojiSize,
                        textAlign = TextAlign.Center
                    )
                    if (!caption.isNullOrBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = caption,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF334155),
                            maxLines = 1,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            if (!badgeText.isNullOrBlank()) {
                Surface(
                    color = if (drawableRes != null) Color(0xCC0F172A) else accentColor.copy(alpha = 0.20f),
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (drawableRes != null) Color.White else Color(0xFF0F172A),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

/**
 * Wide cartoon illustration banner for sentence exercises and lessons so screens never
 * fall back to blank slate boxes.
 */
@Composable
fun CartoonConceptBanner(
    targetText: String,
    translation: String,
    topic: String,
    accentColor: Color,
    height: Dp = 176.dp,
    badgeText: String? = null,
    overlayText: String? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val drawableRes = WordVisualCatalog.drawableForWord(targetText, translation, topic)
    val emoji = WordVisualCatalog.emojiForWord(targetText, translation, topic)
    val pastelBg = WordVisualCatalog.pastelBackgroundFor("$targetText|$translation")

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = pastelBg,
        shadowElevation = 4.dp,
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.32f)),
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(24.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (drawableRes != null) {
                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = translation.ifBlank { targetText },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(pastelBg, accentColor.copy(alpha = 0.22f))
                            )
                        )
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.50f),
                        radius = size.minDimension * 0.44f,
                        center = Offset(size.width * 0.5f, size.height * 0.46f)
                    )
                    drawCircle(
                        color = accentColor.copy(alpha = 0.16f),
                        radius = size.minDimension * 0.18f,
                        center = Offset(size.width * 0.14f, size.height * 0.24f)
                    )
                    drawCircle(
                        color = accentColor.copy(alpha = 0.14f),
                        radius = size.minDimension * 0.22f,
                        center = Offset(size.width * 0.88f, size.height * 0.76f)
                    )
                }
                Text(
                    text = emoji,
                    fontSize = if (overlayText.isNullOrBlank()) 78.sp else 54.sp,
                    modifier = Modifier.padding(bottom = if (overlayText.isNullOrBlank()) 0.dp else 34.dp)
                )
            }

            if (!overlayText.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xD90F172A),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = overlayText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            if (!badgeText.isNullOrBlank()) {
                Surface(
                    color = accentColor.copy(alpha = 0.90f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

