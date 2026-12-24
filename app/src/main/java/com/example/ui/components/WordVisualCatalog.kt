package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

/**
 * Curated word-to-illustration catalog matching BÜLBÜL's alphabet card visual style.
 * Maps high-frequency concepts across AZ, EN, TR, DE, RU, ES, IT, FR, EL, and AR to
 * vivid, memorable object art so lesson and game cards look alive instead of repeating
 * a single generic topic icon.
 */
object WordVisualCatalog {

    private data class VisualRule(val emoji: String, val keywords: Set<String>)

    private val RULES: List<VisualRule> = listOf(
        // Greetings & polite expressions
        VisualRule("👋", setOf("hello", "hi", "salam", "merhaba", "hallo", "привет", "здравствуйте", "hola", "ciao", "bonjour", "salut", "γεια", "مرحبا", "مرحباً", "goodbye", "bye", "əlvida", "hələlik", "hoşça", "güle", "tschüss", "пока", "adiós", "arrivederci", "au revoir", "αντίο")),
        VisualRule("🙏", setOf("please", "thank", "thanks", "təşəkkür", "sağ ol", "zəhmət", "teşekkür", "lütfen", "danke", "bitte", "спасибо", "пожалуйста", "gracias", "por favor", "grazie", "prego", "merci", "ευχαριστώ", "شكرا", "شكراً", "sorry", "excuse", "pardon", "bağışla", "üzr", "entschuldigung", "извини", "perdón", "scusa")),
        VisualRule("👍", setOf("yes", "bəli", "hə", "evet", "ja", "да", "sí", "oui", "ναι", "نعم", "good", "great", "yaxşı", "əla", "harika", "gut", "хорош", "bueno", "bene", "bon")),
        VisualRule("👎", setOf("no", "xeyr", "yox", "hayır", "nein", "нет", "non", "όχι", "لا", "bad", "pis", "kötü", "schlecht", "плох", "malo", "male")),

        // People & family
        VisualRule("👨", setOf("man", "father", "dad", "husband", "kişi", "ata", "ər", "adam", "baba", "mann", "vater", "муж", "папа", "отец", "hombre", "padre", "uomo", "homme", "père", "άντρας", "رجل", "أب")),
        VisualRule("👩", setOf("woman", "mother", "mom", "wife", "qadın", "ana", "arvad", "kadın", "anne", "frau", "mutter", "женщина", "мама", "мать", "mujer", "madre", "donna", "femme", "mère", "γυναίκα", "امرأة", "أم")),
        VisualRule("👦", setOf("boy", "son", "brother", "oğlan", "oğul", "qardaş", "erkek", "kardeş", "abi", "junge", "bruder", "sohn", "мальчик", "сын", "брат", "niño", "hermano", "ragazzo", "garçon", "frère", "αγόρι", "ولد", "أخ")),
        VisualRule("👧", setOf("girl", "daughter", "sister", "qız", "bacı", "abla", "mädchen", "schwester", "tochter", "девочка", "дочь", "сестра", "niña", "hermana", "ragazza", "fille", "sœur", "κορίτσι", "بنت", "أخت")),
        VisualRule("👶", setOf("baby", "child", "kid", "körpə", "uşaq", "bebek", "çocuk", "kind", "ребёнок", "малыш", "bebé", "bambino", "bébé", "enfant", "παιδί", "طفل")),
        VisualRule("👴", setOf("grandfather", "grandpa", "old man", "baba", "dede", "opa", "großvater", "дедушка", "abuelo", "nonno", "grand-père", "παππούς", "جد")),
        VisualRule("👵", setOf("grandmother", "grandma", "nənə", "anneanne", "oma", "großmutter", "бабушка", "abuela", "nonna", "grand-mère", "γιαγιά", "جدة")),
        VisualRule("👨‍👩‍👧‍👦", setOf("family", "parents", "ailə", "valideyn", "aile", "familie", "семья", "familia", "famiglia", "famille", "οικογένεια", "عائلة")),
        VisualRule("🤝", setOf("friend", "dost", "yoldaş", "arkadaş", "freund", "друг", "подруга", "amigo", "amico", "ami", "φίλος", "صديق")),
        VisualRule("🧑‍🏫", setOf("teacher", "professor", "müəllim", "öğretmen", "lehrer", "учитель", "преподаватель", "profesor", "insegnante", "professeur", "δάσκαλος", "معلم")),
        VisualRule("👨‍⚕️", setOf("doctor", "nurse", "həkim", "tibb", "doktor", "arzt", "врач", "доктор", "médico", "medico", "médecin", "γιατρός", "طبيب")),
        VisualRule("🧑‍🎓", setOf("student", "pupil", "tələbə", "şagird", "öğrenci", "schüler", "студент", "ученик", "estudiante", "studente", "étudiant", "μαθητής", "طالب")),
        VisualRule("🧑‍🍳", setOf("chef", "cook", "aşpaz", "aşçı", "koch", "повар", "cocinero", "cuoco", "cuisinier")),

        // Food & Drink
        VisualRule("🍎", setOf("apple", "alma", "elma", "apfel", "яблок", "manzana", "mela", "pomme", "μήλο", "تفاح")),
        VisualRule("🍌", setOf("banana", "banan", "muz", "banane", "банан", "plátano", "μπανάνα", "موز")),
        VisualRule("🍊", setOf("orange", "portağal", "narıncı", "portakal", "апельсин", "naranja", "arancia", "πορτοκάλι", "برتقال")),
        VisualRule("🍋", setOf("lemon", "limon", "zitrone", "лимон", "limón", "limone", "citron")),
        VisualRule("🍇", setOf("grape", "üzüm", "traube", "виноград", "uva", "raisin")),
        VisualRule("🍓", setOf("strawberry", "çiyələk", "çilek", "erdbeere", "клубника", "fresa", "fragola", "fraise")),
        VisualRule("🍉", setOf("watermelon", "qarpız", "karpuz", "wassermelone", "арбуз", "sandía", "anguria", "pastèque")),
        VisualRule("🍅", setOf("tomato", "pomidor", "domates", "tomate", "помидор", "pomodoro")),
        VisualRule("🥕", setOf("carrot", "yerkökü", "havuç", "karotte", "möhre", "морковь", "zanahoria", "carota", "carotte")),
        VisualRule("🥔", setOf("potato", "kartof", "patates", "kartoffel", "картофел", "картош", "patata", "pomme de terre")),
        VisualRule("🍞", setOf("bread", "bakery", "çörək", "ekmek", "brot", "хлеб", "pan", "pane", "pain", "ψωμί", "خبز")),
        VisualRule("🧀", setOf("cheese", "pendir", "peynir", "käse", "сыр", "queso", "formaggio", "fromage", "τυρί", "جبن")),
        VisualRule("🥚", setOf("egg", "yumurta", "ei", "яйц", "huevo", "uovo", "œuf", "αυγό", "بيض")),
        VisualRule("🥩", setOf("meat", "steak", "ət", "et", "fleisch", "мясо", "carne", "viande", "κρέας", "لحم")),
        VisualRule("🍗", setOf("chicken", "toyuq", "tavuk", "huhn", "hähnchen", "курица", "pollo", "poulet", "κοτόπουλο", "دجاج")),
        VisualRule("🐟", setOf("fish", "balıq", "balık", "fisch", "рыба", "pescado", "pesce", "poisson", "ψάρι", "سمك")),
        VisualRule("🍚", setOf("rice", "düyü", "pilav", "pirinç", "reis", "рис", "arroz", "riso", "riz", "ρύζι", "أرز")),
        VisualRule("🍕", setOf("pizza", "pitsa", "пицца")),
        VisualRule("🍔", setOf("burger", "hamburger", "бургер")),
        VisualRule("🥗", setOf("salad", "vegetable", "salat", "tərəvəz", "sebze", "gemüse", "салат", "овощ", "ensalada", "insalata", "salade")),
        VisualRule("🍲", setOf("soup", "stew", "şorba", "çorba", "suppe", "суп", "sopa", "zuppa", "soupe")),
        VisualRule("🍰", setOf("cake", "dessert", "sweet", "tort", "şirniyyat", "pasta", "tatlı", "kuchen", "торт", "сладк", "pastel", "torta", "gâteau")),
        VisualRule("🍫", setOf("chocolate", "şokolad", "çikolata", "schokolade", "шоколад", "cioccolato", "chocolat")),
        VisualRule("🍯", setOf("honey", "sugar", "bal", "şəkər", "zucker", "honig", "мёд", "сахар", "miel", "miele")),
        VisualRule("🧂", setOf("salt", "duz", "tuz", "salz", "соль", "sal", "sale", "sel")),
        VisualRule("🫒", setOf("oil", "olive", "yağ", "zeytun", "zeytin", "öl", "масло", "aceite", "olio", "huile")),
        VisualRule("☕", setOf("coffee", "qəhvə", "kahve", "kaffee", "кофе", "café", "caffè", "καφές", "قهوة")),
        VisualRule("🍵", setOf("tea", "çay", "tee", "чай", "té", "thé", "τσάι", "شاي")),
        VisualRule("🥛", setOf("milk", "süd", "süt", "milch", "молоко", "leche", "latte", "lait", "γάλα", "حليب")),
        VisualRule("💧", setOf("water", "su", "wasser", "вода", "agua", "acqua", "eau", "νερό", "ماء")),
        VisualRule("🧃", setOf("juice", "şirə", "meyve suyu", "saft", "сок", "zumo", "jugo", "succo", "jus")),
        VisualRule("🍽️", setOf("food", "meal", "dinner", "lunch", "breakfast", "restaurant", "yemək", "nahar", "şam", "səhər yeməyi", "restoran", "kahvaltı", "yemek", "essen", "еда", "ужин", "обед", "завтрак", "comida", "cibo", "repas", "φαγητό", "طعام")),

        // Animals
        VisualRule("🐶", setOf("dog", "puppy", "it", "köpek", "hund", "собака", "perro", "cane", "chien", "σκύλος", "كلب")),
        VisualRule("🐱", setOf("cat", "kitten", "pişik", "kedi", "katze", "кошка", "кот", "gato", "gatto", "chat", "γάτα", "قطة", "قط")),
        VisualRule("🐴", setOf("horse", "at", "pferd", "лошадь", "конь", "caballo", "cavallo", "cheval", "άλογο", "حصان")),
        VisualRule("🐮", setOf("cow", "inək", "inek", "kuh", "корова", "vaca", "mucca", "vache")),
        VisualRule("🐑", setOf("sheep", "lamb", "qoyun", "quzu", "koyun", "schaf", "овца", "oveja", "pecora", "mouton")),
        VisualRule("🦁", setOf("lion", "şir", "aslan", "löwe", "лев", "león", "leone", "lion")),
        VisualRule("🐘", setOf("elephant", "fil", "elefant", "слон", "elefante", "éléphant")),
        VisualRule("🐻", setOf("bear", "ayı", "bär", "медведь", "oso", "orso", "ours")),
        VisualRule("🐰", setOf("rabbit", "dovşan", "tavşan", "hase", "кролик", "заяц", "conejo", "coniglio", "lapin")),
        VisualRule("🐦", setOf("bird", "quş", "kuş", "vogel", "птица", "pájaro", "uccello", "oiseau", "πουλί", "طائر")),
        VisualRule("🦋", setOf("butterfly", "kəpənək", "kelebek", "schmetterling", "бабочка", "mariposa", "farfalla", "papillon")),
        VisualRule("🐝", setOf("bee", "arı", "biene", "пчела", "abeja", "ape", "abeille")),
        VisualRule("🐢", setOf("turtle", "tısbağa", "kaplumbağa", "schildkröte", "черепаха")),

        // Home, furniture & everyday objects
        VisualRule("🏠", setOf("house", "home", "ev", "haus", "дом", "casa", "maison", "σπίτι", "بيت", "منزل")),
        VisualRule("🏢", setOf("apartment", "building", "office", "bina", "ofis", "mənzil", "wohnung", "büro", "квартира", "офис", "edificio", "palazzo", "immeuble")),
        VisualRule("🚪", setOf("door", "qapı", "kapı", "tür", "дверь", "puerta", "porta", "porte", "πόρτα", "باب")),
        VisualRule("🪟", setOf("window", "pəncərə", "pencere", "fenster", "окно", "ventana", "finestra", "fenêtre", "παράθυρο", "نافذة")),
        VisualRule("🛏️", setOf("bed", "bedroom", "çarpayı", "yataq", "yatak", "bett", "кровать", "cama", "letto", "lit", "κρεβάτι", "سرير")),
        VisualRule("🪑", setOf("chair", "seat", "stul", "sandalye", "stuhl", "стул", "silla", "sedia", "chaise")),
        VisualRule("🛋️", setOf("sofa", "couch", "divan", "koltuk", "sofa", "диван", "sofá", "divano", "canapé")),
        VisualRule("🔑", setOf("key", "açar", "anahtar", "schlüssel", "ключ", "llave", "chiave", "clé", "κλειδί", "مفتاح")),
        VisualRule("🍽️", setOf("kitchen", "table", "mətbəx", "masa", "mutfak", "küche", "tisch", "кухня", "стол", "cocina", "cucina", "cuisine")),
        VisualRule("🛁", setOf("bath", "shower", "towel", "hamam", "duş", "dəsmal", "havlu", "bad", "handtuch", "душ", "полотенце", "toalla", "bain")),
        VisualRule("🗑️", setOf("trash", "bin", "garbage", "zibil", "çöp", "müll", "мусор", "basura", "poubelle")),
        VisualRule("🪞", setOf("mirror", "güzgü", "ayna", "spiegel", "зеркало", "espejo", "specchio", "miroir")),
        VisualRule("💡", setOf("light", "lamp", "idea", "işıq", "lampa", "fikir", "licht", "lampe", "idee", "свет", "идея", "luz", "luce", "lumière")),
        VisualRule("🎁", setOf("gift", "present", "hədiyyə", "hediye", "geschenk", "подарок", "regalo", "cadeau", "δῶρο", "هدية")),
        VisualRule("🎈", setOf("party", "birthday", "celebrat", "parti", "ad günü", "doğum", "party", "geburtstag", "праздник", "вечеринк", "fiesta", "festa", "fête")),

        // Transport & Travel
        VisualRule("🚗", setOf("car", "auto", "drive", "maşın", "avtomobil", "araba", "auto", "wagen", "машина", "автомобиль", "coche", "macchina", "voiture", "αυτοκίνητο", "سيارة")),
        VisualRule("🚌", setOf("bus", "avtobus", "otobüs", "автобус", "autobús", "autobus")),
        VisualRule("🚆", setOf("train", "station", "qatar", "vağzal", "tren", "zug", "bahnhof", "поезд", "вокзал", "tren", "treno", "gare", "τρόνο", "قطار")),
        VisualRule("✈️", setOf("plane", "airplane", "flight", "airport", "təyyarə", "uçuş", "uçak", "hava limanı", "flugzeug", "flughafen", "самолёт", "самолет", "аэропорт", "avión", "aereo", "avion", "αεροπλάνο", "طائرة")),
        VisualRule("🚲", setOf("bike", "bicycle", "velosiped", "bisiklet", "fahrrad", "велосипед", "bicicleta", "bicicletta", "vélo")),
        VisualRule("🚢", setOf("ship", "boat", "sea", "gəmi", "qayıq", "gemi", "schiff", "boot", "корабль", "лодка", "barco", "nave", "bateau")),
        VisualRule("🏨", setOf("hotel", "otel", "mehmanxana", "гостиница", "отель", "albergo", "hôtel", "ξενοδοχείο", "فندق")),
        VisualRule("🗺️", setOf("map", "street", "road", "city", "xəritə", "küçə", "yol", "şəhər", "harita", "sokak", "şehir", "karte", "straße", "stadt", "карта", "улица", "город", "mapa", "calle", "ciudad", "mappa", "città", "carte", "ville", "مدينة")),
        VisualRule("🧳", setOf("travel", "trip", "bag", "suitcase", "səyahət", "çamadan", "seyahat", "bavul", "reise", "koffer", "путешеств", "чемодан", "viaje", "viaggio", "voyage", "ταξίδι", "سفر")),
        VisualRule("🎫", setOf("ticket", "passport", "bilet", "pasport", "ticket", "pass", "билет", "паспорт", "billete", "biglietto", "billet", "εισιτήριο", "تذكرة")),
        VisualRule("🏖️", setOf("beach", "vacation", "holiday", "çimərlik", "tətil", "plaj", "tatil", "strand", "urlaub", "пляж", "отпуск", "playa", "spiaggia", "plage")),

        // Nature, Weather & Time
        VisualRule("☀️", setOf("sun", "summer", "hot", "warm", "morning", "günəş", "yay", "isti", "səhər", "güneş", "yaz", "sıcak", "sabah", "sonne", "sommer", "warm", "morgen", "солнце", "лето", "тепл", "утро", "sol", "verano", "sole", "estate", "soleil", "été", "ήλιος", "شمس")),
        VisualRule("🌙", setOf("moon", "night", "evening", "ay", "gecə", "axşam", "gece", "akşam", "mond", "nacht", "abend", "луна", "ночь", "вечер", "luna", "noche", "notte", "lune", "nuit", "φεγγάρι", "قمر", "ليل")),
        VisualRule("🌧️", setOf("rain", "umbrella", "yağış", "çətir", "yağmur", "şemsiye", "regen", "schirm", "дождь", "зонт", "lluvia", "pioggia", "pluie", "βροχή", "مطر")),
        VisualRule("❄️", setOf("snow", "winter", "cold", "ice", "qar", "qış", "soyuq", "buz", "kar", "kış", "soğuk", "schnee", "winter", "kalt", "снег", "зима", "холод", "nieve", "invierno", "neve", "inverno", "neige", "hiver", "χιόνι", "ثلج")),
        VisualRule("🌬️", setOf("wind", "air", "külək", "hava", "rüzgar", "wind", "luft", "ветер", "воздух", "viento", "vento", "vent", "άνεμος", "رياح")),
        VisualRule("🌈", setOf("rainbow", "weather", "sky", "göy qurşağı", "səma", "gökyüzü", "regenbogen", "wetter", "himmel", "небо", "погода", "cielo", "tiempo", "tempo")),
        VisualRule("🔥", setOf("fire", "od", "alov", "ateş", "feuer", "огонь", "fuego", "fuoco", "feu", "φωτιά", "نار")),
        VisualRule("🌊", setOf("sea", "ocean", "river", "lake", "dəniz", "çay", "göl", "deniz", "nehir", "meer", "fluss", "море", "река", "озеро", "mar", "mare", "mer", "θάλασσα", "بحر")),
        VisualRule("⛰️", setOf("mountain", "hill", "dağ", "dağlar", "berg", "гора", "montaña", "montagna", "montagne", "βουνό", "جبل")),
        VisualRule("🌳", setOf("tree", "forest", "park", "ağac", "meşə", "ağaç", "orman", "baum", "wald", "дерево", "лес", "árbol", "albero", "arbre", "δέντρο", "شجرة")),
        VisualRule("🌸", setOf("flower", "garden", "spring", "gül", "çiçək", "bağça", "yaz", "bahar", "blume", "garten", "frühling", "цветок", "сад", "весна", "flor", "fiore", "fleur", "λουλούδι", "وردة")),
        VisualRule("⏰", setOf("time", "clock", "hour", "minute", "now", "today", "tomorrow", "yesterday", "vaxt", "saat", "dəqiqə", "indi", "bugün", "sabah", "dünən", "zaman", "şimdi", "zeit", "uhr", "stunde", "jetzt", "heute", "morgen", "gestern", "время", "час", "сейчас", "сегодня", "завтра", "вчера", "hora", "ahora", "hoy", "adesso", "oggi", "heure", "maintenant", "ώρα", "وقت", "ساعة")),
        VisualRule("📅", setOf("day", "week", "month", "year", "calendar", "gün", "həftə", "ay", "il", "hafta", "yıl", "tag", "woche", "monat", "jahr", "день", "неделя", "месяц", "год", "día", "semana", "giorno", "jour", "ημέρα", "يوم")),

        // Education, Work & Tech
        VisualRule("📚", setOf("book", "library", "read", "study", "learn", "kitab", "oxu", "öyrən", "kitap", "oku", "buch", "lesen", "lernen", "книга", "читать", "учить", "libro", "leer", "leggere", "livre", "lire", "βιβλίο", "كتاب")),
        VisualRule("✍️", setOf("write", "letter", "pen", "pencil", "paper", "yaz", "məktub", "qələm", "kağız", "kalem", "schreiben", "brief", "stift", "papier", "писать", "письмо", "ручка", "бумага", "escribir", "carta", "scrivere", "écrire", "lettre", "γράφω", "كتب")),
        VisualRule("🏫", setOf("school", "university", "class", "lesson", "məktəb", "dərs", "sinif", "okul", "schule", "klasse", "школа", "урок", "класс", "escuela", "scuola", "école", "σχολείο", "مدرسة")),
        VisualRule("💼", setOf("work", "job", "business", "iş", "işləmək", "çalışmak", "arbeit", "beruf", "работа", "работать", "trabajo", "lavoro", "travail", "δουλειά", "عمل")),
        VisualRule("💻", setOf("computer", "laptop", "internet", "website", "kompüter", "bilgisayar", "computer", "компьютер", "ordenador", "ordinateur", "υπολογιστής", "حاسوب")),
        VisualRule("📱", setOf("phone", "mobile", "call", "message", "telefon", "zəng", "mesaj", "handy", "anrufen", "телефон", "звонить", "teléfono", "telefono", "téléphone", "τηλέφωνο", "هاتف")),
        VisualRule("📷", setOf("photo", "camera", "picture", "şəkil", "foto", "kamera", "foto", "фото", "cámara", "immagine", "φωτογραφία", "صورة")),
        VisualRule("💰", setOf("money", "price", "buy", "pay", "bank", "shop", "store", "pul", "qiymət", "al", "ödə", "mağaza", "para", "fiyat", "satın", "geld", "preis", "kaufen", "zahlen", "деньги", "цена", "купить", "магазин", "dinero", "comprar", "soldi", "argent", "χρήματα", "مال")),
        VisualRule("🛒", setOf("market", "shopping", "bazar", "alış-veriş", "markt", "einkauf", "рынок", "покупки", "mercado", "mercato", "marché", "αγορά", "سوق")),

        // Clothes
        VisualRule("👕", setOf("shirt", "t-shirt", "clothes", "wear", "köynək", "geyim", "gömlek", "kıyafet", "hemd", "kleidung", "рубашка", "одежда", "camisa", "ropa", "camicia", "chemise", "ρούχα", "قميص")),
        VisualRule("🧥", setOf("coat", "jacket", "palto", "pencək", "gödəkçə", "mantel", "jacke", "пальто", "куртка", "abrigo", "chaqueta", "cappotto", "manteau")),
        VisualRule("👖", setOf("pants", "jeans", "trousers", "şalvar", "pantolon", "hose", "брюки", "джинсы", "pantalón", "pantaloni", "pantalon")),
        VisualRule("👗", setOf("dress", "skirt", "don", "ətək", "elbise", "kleid", "платье", "vestido", "abito", "robe")),
        VisualRule("👟", setOf("shoe", "shoes", "boots", "ayaqqabı", "ayakkabı", "schuh", "обувь", "туфли", "zapato", "scarpa", "chaussure", "παπούτσι", "حذاء")),
        VisualRule("🎩", setOf("hat", "cap", "papaq", "şapka", "hut", "mütze", "шляпа", "шапка", "sombrero", "cappello", "chapeau")),

        // Health, Body & Emotions
        VisualRule("❤️", setOf("love", "heart", "like", "sevgi", "ürək", "sevmək", "aşk", "kalp", "liebe", "herz", "любов", "сердце", "amor", "corazón", "amore", "cuore", "amour", "cœur", "αγάπη", "حب")),
        VisualRule("😊", setOf("happy", "smile", "joy", "fun", "xoşbəxt", "gülümsə", "şən", "mutlu", "glücklich", "lächeln", "счастлив", "улыбка", "feliz", "felice", "heureux", "χαρούμενος", "سعيد")),
        VisualRule("😢", setOf("sad", "cry", "kədərli", "ağla", "üzgün", "traurig", "weinen", "грустн", "плакать", "triste", "λύπ")),
        VisualRule("😡", setOf("angry", "mad", "qəzəbli", "əsəbi", "kızgın", "wütend", "злой", "сердит", "enojado", "arrabbiato", "colère")),
        VisualRule("😴", setOf("sleep", "tired", "night", "yat", "yuxu", "yorğun", "uyku", "yorgun", "schlaf", "müde", "спать", "устал", "dormir", "dormire", "ύπνος", "نوم")),
        VisualRule("🏥", setOf("hospital", "health", "sick", "pain", "medicine", "xəstəxana", "sağlam", "xəstə", "ağrı", "dərman", "hastane", "sağlık", "krankenhaus", "gesund", "krank", "больниц", "здоров", "болит", "лекарств", "hospital", "salud", "ospedale", "salute", "hôpital", "santé", "νοσοκομείο", "مستشفى")),
        VisualRule("👁️", setOf("eye", "see", "look", "watch", "göz", "gör", "bax", "bak", "auge", "sehen", "глаз", "смотреть", "видеть", "ojo", "ver", "occhio", "vedere", "œil", "voir", "μάτι", "عين")),
        VisualRule("👂", setOf("ear", "hear", "listen", "qulaq", "eşit", "dinlə", "kulak", "dinle", "ohr", "hören", "ухо", "слушать", "слышать", "oído", "oreille", "αυτί", "أذن")),
        VisualRule("🗣️", setOf("speak", "talk", "say", "tell", "voice", "language", "danış", "de", "səs", "dil", "konuş", "sprech", "sagen", "sprache", "говорить", "сказать", "язык", "hablar", "parlare", "parler", "μιλώ", "لغة")),
        VisualRule("✋", setOf("hand", "finger", "əl", "barmaq", "el", "parmak", "hand", "finger", "рука", "палец", "mano", "main", "χέρι", "يد")),
        VisualRule("🧠", setOf("brain", "think", "know", "mind", "remember", "beyin", "düşün", "bil", "xatırla", "ağıl", "düşün", "denken", "wissen", "думать", "знать", "помнить", "pensar", "pensare", "penser", "μυαλό", "عقل")),

        // Music, Sport & Hobbies
        VisualRule("🎵", setOf("music", "song", "sing", "musiqi", "mahnı", "müzik", "şarkı", "musik", "lied", "singen", "музыка", "песня", "música", "musica", "musique", "μουσική", "موسيقى")),
        VisualRule("🎸", setOf("guitar", "piano", "instrument", "gitara", "piano", "gitarre", "гитара", "guitarra", "chitarra", "guitare")),
        VisualRule("⚽", setOf("sport", "football", "soccer", "play", "game", "ball", "idman", "futbol", "oyun", "oyna", "top", "spor", "spiel", "fußball", "ball", "спорт", "игра", "мяч", "футбол", "deporte", "fútbol", "gioco", "calcio", "sport", "jeu", "ποδόσφαιρο", "كرة")),
        VisualRule("🏃", setOf("run", "walk", "go", "come", "move", "jump", "qaç", "gəz", "get", "gəl", "tullan", "koş", "yürü", "laufen", "gehen", "kommen", "springen", "бегать", "идти", "прийти", "correr", "correre", "courir", "τρέχω", "يجري")),
        VisualRule("🎬", setOf("movie", "film", "cinema", "video", "kino", "film", "video", "sinema", "kino", "фильм", "кино", "película", "cine", "cinéma", "ταινία", "فيلم")),
        VisualRule("🎨", setOf("art", "paint", "draw", "color", "rəsm", "incəsənət", "rəng", "sanat", "renk", "kunst", "farbe", "malen", "искусство", "цвет", "arte", "color", "colore", "couleur", "τέχνη", "فن")),

        // Colors
        VisualRule("🔴", setOf("red", "qırmızı", "kırmızı", "rot", "красн", "rojo", "rosso", "rouge", "κόκκινο", "أحمر")),
        VisualRule("🔵", setOf("blue", "mavi", "göy", "blau", "син", "голуб", "azul", "blu", "bleu", "μπλε", "أزرق")),
        VisualRule("🟢", setOf("green", "yaşıl", "yeşil", "grün", "зелён", "зелен", "verde", "vert", "πράσινο", "أخضر")),
        VisualRule("🟡", setOf("yellow", "sarı", "gelb", "жёлт", "желт", "amarillo", "giallo", "jaune", "κίτρινο", "أصفر")),
        VisualRule("⚫", setOf("black", "qara", "siyah", "schwarz", "чёрн", "черн", "negro", "nero", "noir", "μαύρο", "أسود")),
        VisualRule("⚪", setOf("white", "ağ", "beyaz", "weiß", "бел", "blanco", "bianco", "blanc", "άσπρο", "أبيض")),

        // Numbers & Directions
        VisualRule("1️⃣", setOf("one", "bir", "eins", "один", "uno", "un", "ένα", "واحد")),
        VisualRule("2️⃣", setOf("two", "iki", "zwei", "два", "dos", "due", "deux", "δύο", "اثنان")),
        VisualRule("3️⃣", setOf("three", "üç", "drei", "три", "tres", "tre", "trois", "τρία", "ثلاثة")),
        VisualRule("🧭", setOf("north", "south", "east", "west", "left", "right", "here", "there", "where", "şimal", "cənub", "şərq", "qərb", "sol", "sağ", "bura", "ora", "harada", "links", "rechts", "wo", "лево", "право", "где", "izquierda", "derecha", "sinistra", "destra", "gauche", "droite")),
        VisualRule("⭐", setOf("star", "dream", "hope", "luck", "win", "ulduz", "xəyal", "ümid", "uğur", "yıldız", "stern", "traum", "звезда", "мечта", "estrella", "stella", "étoile", "αστέρι", "نجمة")),
        VisualRule("🌍", setOf("world", "earth", "country", "language", "dünya", "ölkə", "ülke", "welt", "land", "мир", "страна", "mundo", "país", "mondo", "monde", "κόσμος", "عالم"))
    )

    private val TOPIC_FALLBACK: List<Pair<String, String>> = listOf(
        "food" to "🍽️", "qida" to "🍽️", "restaurant" to "🍽️",
        "travel" to "✈️", "səyahət" to "✈️", "hotel" to "🏨",
        "family" to "👨‍👩‍👧‍👦", "ailə" to "👨‍👩‍👧‍👦",
        "health" to "🏥", "sağlamlıq" to "🏥", "body" to "🫀",
        "work" to "💼", "business" to "💼", "office" to "💼", "iş" to "💼",
        "school" to "📚", "education" to "🎓", "təhsil" to "🎓",
        "tech" to "💻", "digital" to "💻", "media" to "📱",
        "nature" to "🌿", "weather" to "🌤️", "təbiət" to "🌿",
        "sport" to "⚽", "hobby" to "🎯", "music" to "🎵",
        "cloth" to "👕", "geyim" to "👕", "shop" to "🛒",
        "time" to "⏰", "zaman" to "⏰", "daily" to "☀️",
        "animal" to "🐾", "heyvan" to "🐾",
        "home" to "🏠", "house" to "🏠", "ev" to "🏠",
        "greet" to "👋", "ünsiyyət" to "💬", "comm" to "💬",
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
     * Resolves a vivid object illustration emoji for a word using both its target-language
     * text and its translation(s), falling back to a clean topic illustration.
     */
    fun emojiForWord(
        targetText: String,
        translation: String = "",
        topic: String = "",
        fallbackEmoji: String = "📘"
    ): String {
        val haystack = "${targetText.trim()} ${translation.trim()}".lowercase(Locale.ROOT)
        // Exact token match first (highest precision)
        val tokens = haystack.split(Regex("[\\s/(),.;:!?\"'«»—\\-]+")).filter { it.length >= 2 }
        for (rule in RULES) {
            if (tokens.any { it in rule.keywords }) return rule.emoji
        }
        // Prefix/substring match for inflected words & phrases
        for (rule in RULES) {
            if (rule.keywords.any { kw -> kw.length >= 4 && haystack.contains(kw) }) return rule.emoji
        }
        val topicLower = topic.lowercase(Locale.ROOT)
        for ((key, emo) in TOPIC_FALLBACK) {
            if (topicLower.contains(key)) return emo
        }
        return fallbackEmoji
    }

    /** Soft pastel backdrop tinted consistently per word/concept. */
    fun pastelBackgroundFor(key: String): Color {
        val idx = (key.hashCode() and 0x7FFFFFFF) % PASTEL_PALETTE.size
        return PASTEL_PALETTE[idx]
    }
}

/**
 * Clean, elevated white/pastel word illustration card mirroring BÜLBÜL's beloved
 * Alphabet Letter Study card aesthetic (`RoundedCornerShape(28.dp)`, gentle shadow,
 * large centered object visual, optional corner badge).
 */
@Composable
fun WordIllustrationCard(
    emoji: String,
    accentColor: Color,
    badgeText: String? = null,
    caption: String? = null,
    cardSize: Dp = 172.dp,
    emojiSize: TextUnit = 82.sp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val surfaceBg = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFAF9F7),
            accentColor.copy(alpha = 0.14f)
        )
    )
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFFFAF9F7),
        shadowElevation = 6.dp,
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.28f)),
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
            if (!badgeText.isNullOrBlank()) {
                Surface(
                    color = accentColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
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
    }
}
