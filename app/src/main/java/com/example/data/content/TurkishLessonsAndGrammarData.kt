package com.example.data.content

/**
 * 12 complete Turkish A1–C2 grammar lessons + 18 structured A1–C2 chapters (3 per CEFR level),
 * each with dialogue, Azerbaijani explanation, and interactive quiz questions.
 */
object TurkishLessonsAndGrammarData {

    val grammarLessons: List<StructuredGrammarLesson> = listOf(
        StructuredGrammarLesson(
            id = "tr_g1", cefrLevel = "A1",
            titleAz = "Cəm şəkilçisi: -lar / -ler",
            summaryAz = "Son hecadakı sait qalın (a, ı, o, u) olarsa «-lar», incə (e, i, ö, ü) olarsa «-ler» artırılır. Rəqəmdən sonra isim cəmdə işlənmir (üç kitap, beş elma).",
            formula = "İsim + -lar (a,ı,o,u) / -ler (e,i,ö,ü)",
            breakdown = listOf(
                "kitap →" to "kitaplar (a = qalın)",
                "ev →" to "evler (e = incə)",
                "okul →" to "okullar (u = qalın)",
                "üç elma →" to "üç alma (cəm şəkilçisi YOXDUR!)"
            ),
            examples = listOf(
                Triple("Masada iki kitap var.", "Masada iki kitab var.", "Rəqəmdən sonra -lar işlənməz."),
                Triple("Öğrenciler sınıfta.", "Şagirdlər sinifdədir.", "i incədir → -ler")
            ),
            drills = listOf(
                StructuredQuizItem("Düzgün cəm formasını seçin: «araba»", "araba + ?", "arabalar", listOf("arabalar", "arabeler", "arabiler", "arabalarlar"), "«a» qalın saitdir → -lar"),
                StructuredQuizItem("Düzgün cəm formasını seçin: «göz»", "göz + ?", "gözler", listOf("gözlar", "gözler", "gözlür", "gözlör"), "«ö» incə saitdir → -ler"),
                StructuredQuizItem("Düzgün ifadəni seçin:", "5 kitab", "beş kitap", listOf("beş kitap", "beş kitaplar", "beş kitabler", "beş kitabı"), "Rəqəmdən sonra cəm şəkilçisi gəlmir.")
            )
        ),
        StructuredGrammarLesson(
            id = "tr_g2", cefrLevel = "A1",
            titleAz = "Var / Yok və -de / -da yerlik halı",
            summaryAz = "Bir şeyin mövcudluğunu bildirmək üçün «var / yok» işlənir. Yerlik halı (-de/-da/-te/-ta) «harada?» sualına cavab verir; kar samitdən sonra t olur (Fıstıkçı Şahap).",
            formula = "Yer + -de/-da/-te/-ta + İsim + var / yok",
            breakdown = listOf(
                "Evde →" to "evdə (v cingiltili, e incə)",
                "Mutfakta →" to "mətbəxdə (k kar, a qalın)",
                "Sınıfta →" to "sinifdə (f kar, ı qalın)",
                "Çay var mı? →" to "Çay varmı?"
            ),
            examples = listOf(
                Triple("Evde sıcak çay var.", "Evdə isti çay var.", "ev + de"),
                Triple("Mutfakta şeker yok.", "Mətbəxdə şəkər yoxdur.", "mutfak + ta (k → t)")
            ),
            drills = listOf(
                StructuredQuizItem("Boşluğu doldurun: «Kitap çanta___»", "çanta + ?", "çantada", listOf("çantada", "çantade", "çantata", "çantate"), "«a» qalın sait, saitdən sonra → -da"),
                StructuredQuizItem("Boşluğu doldurun: «Öğrenci sınıf___»", "sınıf + ?", "sınıfta", listOf("sınıfda", "sınıfta", "sınıfte", "sınıfde"), "«f» kar samitdir (Fıstıkçı Şahap) → -ta")
            )
        ),
        StructuredGrammarLesson(
            id = "tr_g3", cefrLevel = "A1",
            titleAz = "İndiki zaman: -iyor",
            summaryAz = "Hazırda baş verən və ya vərdiş halını alan hərəkətləri bildirir. Kökdən sonra 4-lü sait uyumu (ı, i, u, ü) + yor + şəxs şəkilçisi artırılır.",
            formula = "Feil kökü + -(ı/i/u/ü)yor + şəxs",
            breakdown = listOf(
                "gelmek →" to "geliyorum (gəlirəm)",
                "yapmak →" to "yapıyorsun (edirsən)",
                "okumak →" to "okuyor (oxuyur)",
                "görmek →" to "görüyoruz (görürük)"
            ),
            examples = listOf(
                Triple("Her gün Türkçe çalışıyorum.", "Hər gün türkcə çalışıram.", "çalış + ıyor + um"),
                Triple("Kahve içmiyoruz.", "Qəhvə içmirik.", "İnkar: -mıyor/-miyor")
            ),
            drills = listOf(
                StructuredQuizItem("«Ben» üçün düzgün forma: «gelmek»", "gel + ?", "geliyorum", listOf("geliyorum", "gelıyoruz", "gelıyor", "gelemiyorum"), "e/i → -iyor + um"),
                StructuredQuizItem("«O» üçün düzgün forma: «okumak»", "oku + ?", "okuyor", listOf("okuyum", "okuyor", "okuyorlar", "okiyer"), "u + yor = okuyor")
            )
        ),
        StructuredGrammarLesson(
            id = "tr_g4", cefrLevel = "A2",
            titleAz = "Keçmiş zaman: -di / -dı / -du / -dü",
            summaryAz = "Şahidi olduğumuz və dəqiq bildiyimiz keçmiş hadisələr üçün işlənir. Kar samitdən sonra (Fıstıkçı Şahap) «d» hərfi «t» olur.",
            formula = "Feil kökü + -(d/t)(ı/i/u/ü) + şəxs",
            breakdown = listOf(
                "gelmek →" to "geldim (gəldim)",
                "almak →" to "aldık (aldıq)",
                "gitmek →" to "gittim (getdim — t → t)",
                "konuşmak →" to "konuştu (danışdı — ş → t)"
            ),
            examples = listOf(
                Triple("Dün İstanbul'a gittim.", "Dünən İstanbula getdim.", "t kar samitdir → -tim"),
                Triple("Sınavı başarıyla geçtik.", "İmtahanı uğurla keçdik.", "ç kar samitdir → -tik")
            ),
            drills = listOf(
                StructuredQuizItem("Düzgün keçmiş zaman: «konuşmak (o)»", "konuş + ?", "konuştu", listOf("konuşdu", "konuştu", "konuşti", "konuşdı"), "ş kar samitdir, u yuvarlaqdır → -tu"),
                StructuredQuizItem("Düzgün keçmiş zaman: «yazmak (ben)»", "yaz + ?", "yazdım", listOf("yaztım", "yazdım", "yazdim", "yazdum"), "z cingiltilidir, a qalındır → -dım")
            )
        ),
        StructuredGrammarLesson(
            id = "tr_g5", cefrLevel = "A2",
            titleAz = "Gələcək zaman: -ecek / -acak",
            summaryAz = "Gələcəkdə baş verəcək hadisələri ifadə edir. «Ben/biz» şəxslərində saitlə başlayan şəkilçi gəldiyi üçün k → ğ yumuşaması baş verir (geleceğim, yapacağız).",
            formula = "Feil kökü + -(y)ecek / -(y)acak + şəxs",
            breakdown = listOf(
                "gelmek →" to "geleceğim (gələcəyəm)",
                "yapmak →" to "yapacaksın (edəcəksən)",
                "okumak →" to "okuyacak (oxuyacaq — y bağlayıcı)",
                "görmek →" to "göreceğiz (görəcəyik)"
            ),
            examples = listOf(
                Triple("Yarın arkadaşlarımla buluşacağım.", "Sabah dostlarımla görüşəcəyəm.", "k → ğ yumuşaması"),
                Triple("Gelecek hafta tatile çıkıyoruz.", "Gələn həftə tətilə çıxırıq.", "Planlı gələcək")
            ),
            drills = listOf(
                StructuredQuizItem("Düzgün gələcək zaman: «gelmek (ben)»", "gel + ?", "geleceğim", listOf("geleceğim", "gelecekim", "gelacağım", "gelmişim"), "İncə sait → -ecek, k → ğ → geleceğim"),
                StructuredQuizItem("Düzgün gələcək zaman: «okumak (o)»", "oku + ?", "okuyacak", listOf("okuacak", "okuyacak", "okuyecek", "okudacak"), "İki sait arasına «y» girir → okuyacak")
            )
        ),
        StructuredGrammarLesson(
            id = "tr_g6", cefrLevel = "A2",
            titleAz = "İsmin halları: -i, -e, -de, -den",
            summaryAz = "Azərbaycan dilindəki hallarla demək olar eynidir, lakin sərtləşmə (t) və kaynaştırma (y, n) qaydalarına diqqət edilir.",
            formula = "Təsirlik -(y)i | Yönlük -(y)e | Yerlik -de/te | Çıxışlıq -den/ten",
            breakdown = listOf(
                "Evi (təsirlik) →" to "evi",
                "Eve (yönlük) →" to "evə",
                "Evde (yerlik) →" to "evdə",
                "Evden (çıxışlıq) →" to "evdən"
            ),
            examples = listOf(
                Triple("Okuldan eve yürüyerek döndüm.", "Məktəbdən evə piyada qayıtdım.", "okul+dan, ev+e"),
                Triple("Bu kitabı mutlaka oku.", "Bu kitabı mütləq oxu.", "p → b yumuşaması")
            ),
            drills = listOf(
                StructuredQuizItem("«Məktəbdən» türkcə necə yazılır?", "okul + ?", "okuldan", listOf("okuldan", "okultan", "okulden", "okulda"), "l cingiltilidir → -dan"),
                StructuredQuizItem("«Mətbəxdən» türkcə necə yazılır?", "mutfak + ?", "mutfaktan", listOf("mutfakdan", "mutfaktan", "mutfakten", "mutfaka"), "k kar samitdir → -tan")
            )
        ),
        StructuredGrammarLesson(
            id = "tr_g7", cefrLevel = "B1",
            titleAz = "Bacarıq və icazə: -(y)ebilmek / -(y)abilmek",
            summaryAz = "«Edə bilmək» və nəzakətli xahiş («verebilir misiniz?») üçün işlənir. İnkarda isə -ema/-eme işlənir (gelemiyorum = gələ bilmirəm).",
            formula = "Feil + -(y)ebil / -(y)abil + zaman + şəxs",
            breakdown = listOf(
                "gidebilirim →" to "gedə bilərəm",
                "yardım edebilir misiniz? →" to "kömək edə bilərsinizmi?",
                "yapamıyorum →" to "edə bilmirəm (inkar!)"
            ),
            examples = listOf(
                Triple("Türkçeyi rahatça anlayabiliyorum.", "Türkcəni rahat başa düşə bilirəm.", "anla + yabil + iyor + um"),
                Triple("Bugün toplantıya katılamam.", "Bu gün iclasa qatıla bilmərəm.", "katıl + ama + m")
            ),
            drills = listOf(
                StructuredQuizItem("«Gələ bilmirəm» necə deyilir?", "gelmek (inkar bacarıq)", "gelemiyorum", listOf("gelmiyorum", "gelemiyorum", "gelebilirim", "gittim"), "-eme inkar bacarıq göstərir."),
                StructuredQuizItem("Nəzakətli xahişi seçin:", "Pəncərəni aça bilərsinizmi?", "Pencereyi açabilir misiniz?", listOf("Pencereyi aç!", "Pencereyi açabilir misiniz?", "Pencere açıldı.", "Pencere açmadım."), "-abilir misiniz? rəsmi nəzakət formasıdır.")
            )
        ),
        StructuredGrammarLesson(
            id = "tr_g8", cefrLevel = "B1",
            titleAz = "Eşidilən keçmiş zaman: -miş / -mış / -muş / -müş",
            summaryAz = "Başqasından eşitdiyimiz, sonradan fərqinə vardığımız və ya nağıl/xəbər dili ilə nəql edilən hadisələr üçün işlənir.",
            formula = "Feil kökü + -mış/-miş/-muş/-müş + şəxs",
            breakdown = listOf(
                "gelmiş →" to "gəlib / gəlmiş",
                "yağmış →" to "yağıb (səhər görüb fərqinə varanda)",
                "unutmuşum →" to "unutmuşam"
            ),
            examples = listOf(
                Triple("Gece kar yağmış!", "Gecə qar yağıb! (səhər gördüm)", "Sonradan fərq edilən hadisə"),
                Triple("Dün erken uyumuş.", "Dünən tez yatıb (dedilər).", "Eşidilən məlumat")
            ),
            drills = listOf(
                StructuredQuizItem("«Açarımı unutmuşam» necə yazılır?", "unut + ?", "unutmuşum", listOf("unutmişim", "unutmuşum", "unutmışım", "unutdum"), "u yuvarlaq qalındır → -muşum")
            )
        ),
        StructuredGrammarLesson(
            id = "tr_g9", cefrLevel = "B2",
            titleAz = "Şərt şəkli: -se / -sa və -(y)se",
            summaryAz = "Real və ya xəyali şərt cümlələri qurmaq üçün «eğer» ilə birlikdə və ya tək -se/-sa işlənir.",
            formula = "Feil + -se/-sa + şəxs  |  İsim + -(y)se",
            breakdown = listOf(
                "vaktin varsa →" to "vaxtın varsa",
                "çalışırsan →" to "çalışsan",
                "bilseydim →" to "bilsəydim (keçmiş xəyali)"
            ),
            examples = listOf(
                Triple("Erken çıkarsak trafiğe kalmayız.", "Tez çıxsaq tıxaca düşmərik.", "çıkar + sa + k"),
                Triple("Keşke daha önce söyleseydin.", "Kaş daha əvvəl desəydin.", "söyle + seydin")
            ),
            drills = listOf(
                StructuredQuizItem("«Vaxtım olsa gələcəyəm» necə tamamlanır?", "Vaktim ___ geleceğim.", "olursa", listOf("olursa", "olurse", "oldu", "olan"), "u qalındır → -sa")
            )
        ),
        StructuredGrammarLesson(
            id = "tr_g10", cefrLevel = "B2",
            titleAz = "Məchul növ (Edilgen): -il / -ıl / -in / -ın",
            summaryAz = "Hərəkəti kimin etdiyi yox, nəyin baş verdiyi önəmli olduqda işlənir. Xəbər, elm və rəsmi yazılarda geniş istifadə olunur.",
            formula = "Feil + -ıl/-il/-ul/-ül  (l/sait sonrası: -ın/-in/-un/-ün)",
            breakdown = listOf(
                "yapmak →" to "yapılmak (edilmək)",
                "almak →" to "alınmak (alınmaq — l sonrası n!)",
                "okumak →" to "okunmak (oxunmaq)"
            ),
            examples = listOf(
                Triple("Toplantı yarına ertelendi.", "İclas sabaha təxirə salındı.", "ertele + n + di"),
                Triple("Bu kitap birçok dile çevrildi.", "Bu kitab bir çox dilə tərcümə olundu.", "çevir + il + di")
            ),
            drills = listOf(
                StructuredQuizItem("«Müqavilə imzalandı» cümləsində düzgün forma:", "imzala + ?", "imzalandı", listOf("imzalaldı", "imzalandı", "imzaladı", "imzalanacak"), "Saitdən sonra məchul -n- ilə qurulur.")
            )
        ),
        StructuredGrammarLesson(
            id = "tr_g11", cefrLevel = "C1",
            titleAz = "Feli sifət: -en/-an, -dik/-dık, -(y)ecek",
            summaryAz = "İngilis və rus dillərindəki nisbi cümlələr türkcədə tək feli sifət şəkilçisi ilə yığcam qurulur.",
            formula = "Subyekt: -(y)en/-an  |  Obyekt: -dik/-dık + mənsubiyyət",
            breakdown = listOf(
                "gelen öğrenci →" to "gələn tələbə",
                "okuduğum kitap →" to "oxuduğum kitab",
                "gideceğimiz şehir →" to "gedəcəyimiz şəhər"
            ),
            examples = listOf(
                Triple("Dün izlediğim film çok etkileyiciydi.", "Dünən izlədiyim film çox təsirli idi.", "izle + diğ + im"),
                Triple("Bu konuda çalışan uzmanlarla görüştük.", "Bu mövzuda çalışan mütəxəssislərlə danışdıq.", "çalış + an")
            ),
            drills = listOf(
                StructuredQuizItem("«Mənim yazdığım məktub» necə deyilir?", "benim ___ mektup", "yazdığım", listOf("yazan", "yazdığım", "yazacak", "yazıp"), "Obyekt üçün -dık + ım (k → ğ)")
            )
        ),
        StructuredGrammarLesson(
            id = "tr_g12", cefrLevel = "C2",
            titleAz = "Feli bağlama (Zarf-fiil): -ip, -erek, -ken, -dikçe",
            summaryAz = "Akademik və ədəbi üslubda cümlələri axıcı birləşdirmək üçün istifadə olunur: ardıcıl (-ip), tərz (-erek), zaman (-ken), müntəzəm artım (-dikçe).",
            formula = "-ıp/-ip  •  -(y)erek/arak  •  -(y)ken  •  -dikçe/-dıkça",
            breakdown = listOf(
                "okuyup anladı →" to "oxuyub başa düşdü",
                "gülerek konuştu →" to "gülərək danışdı",
                "çalışırken →" to "işləyərkən",
                "pratik yaptıkça →" to "məşq etdikcə"
            ),
            examples = listOf(
                Triple("Pratik yaptıkça akıcılığınız belirgin biçimde artar.", "Məşq etdikcə səlisliyiniz nəzərəçarpacaq dərəcədə artır.", "yap + tıkça")
            ),
            drills = listOf(
                StructuredQuizItem("«Dinlədikcə daha yaxşı başa düşürəm»:", "Dinle___ daha iyi anlıyorum.", "dikçe", listOf("dikçe", "dıkça", "ip", "ken"), "e incədir, d cingiltili → -dikçe")
            )
        )
    )

    val chapters: List<StructuredChapter> = listOf(
        // A1 (3 chapters)
        StructuredChapter(
            id = "tr_ch1", cefrLevel = "A1", order = 1, emoji = "👋",
            titleAz = "Salamlaşma və Tanışlıq",
            objectiveAz = "İlk görüşdə nəzakətli salamlaşmaq, adını demək və hal-əhval tutmaq.",
            grammarTipAz = "Rəsmi müraciətdə «siz» forması (Nasılsınız?), dostlarla isə «sen» (Nasılsın?) işlədilir.",
            keyWords = listOf("Merhaba", "Günaydın", "Nasılsınız?", "Teşekkür ederim", "Memnun oldum"),
            dialogue = listOf(
                StructuredDialogueLine("Aylin", "Merhaba! Benim adım Aylin. Sizin adınız ne?", "Salam! Mənim adım Aylindir. Sizin adınız nədir?"),
                StructuredDialogueLine("Kənan", "Merhaba Aylin! Ben Kənan. Memnun oldum.", "Salam Aylin! Mən Kənan. Tanışlığımıza şad oldum."),
                StructuredDialogueLine("Aylin", "Ben de memnun oldum. Nasılsınız?", "Mən də şad oldum. Necəsiniz?"),
                StructuredDialogueLine("Kənan", "Çok iyiyim, teşekkür ederim. Siz nasılsınız?", "Çox yaxşıyam, təşəkkür edirəm. Siz necəsiniz?")
            ),
            quiz = listOf(
                StructuredQuizItem("Rəsmi şəkildə «Necəsiniz?» necə soruşulur?", "Nasılsınız?", "Nasılsınız?", listOf("Nasılsınız?", "Nasılsın?", "Hoşça kal!", "Evet."), "Rəsmi «siz» forması -sınız."),
                StructuredQuizItem("«Tanışlığımıza şad oldum» ifadəsi:", "Memnun oldum", "Memnun oldum", listOf("Günaydın", "Memnun oldum", "Lütfen", "Hayır"), "Memnun oldum = Şad oldum.")
            )
        ),
        StructuredChapter(
            id = "tr_ch2", cefrLevel = "A1", order = 2, emoji = "🍵",
            titleAz = "Kafedə və Yemək Sifarişi",
            objectiveAz = "Çay, qəhvə, su sifariş etmək və qiyməti soruşmaq.",
            grammarTipAz = "Nəzakətli sifariş üçün «Alabilir miyim?» (Ala bilərəmmi?) ifadəsi işlədilir.",
            keyWords = listOf("Çay", "Kahve", "Su", "Ekmek", "Lütfen", "Bu ne kadar?"),
            dialogue = listOf(
                StructuredDialogueLine("Müştəri", "Merhaba, bir Türk kahvesi ve bir bardak su alabilir miyim?", "Salam, bir Türk qəhvəsi və bir stəkan su ala bilərəmmi?"),
                StructuredDialogueLine("Ofisiant", "Tabii! Kahveniz orta mı olsun?", "Əlbəttə! Qəhvəniz orta şəkərli olsun?"),
                StructuredDialogueLine("Müştəri", "Evet, lütfen. Bu ne kadar?", "Bəli, zəhmət olmasa. Bu neçəyədir?"),
                StructuredDialogueLine("Ofisiant", "Toplam seksen lira. Afiyet olsun!", "Cəmi səksən lirə. Nuş olsun!")
            ),
            quiz = listOf(
                StructuredQuizItem("«Nuş olsun!» türkcə necə deyilir?", "Afiyet olsun!", "Afiyet olsun!", listOf("Afiyet olsun!", "Günaydın!", "Özür dilerim.", "Hoş geldiniz."), "Afiyet olsun — yeməkdə işlənir."),
                StructuredQuizItem("Qiymət soruşmaq üçün:", "Bu ne kadar?", "Bu ne kadar?", listOf("Bu ne kadar?", "Neredesiniz?", "Saat kaç?", "İyi akşamlar"), "Ne kadar = Neçəyə / Nə qədər.")
            )
        ),
        StructuredChapter(
            id = "tr_ch3", cefrLevel = "A1", order = 3, emoji = "👨‍👩‍👧",
            titleAz = "Ailə və Gündəlik Həyat",
            objectiveAz = "Ailə üzvlərini tanıtmaq və indiki zamanda (-iyor) gündəlik işləri söyləmək.",
            grammarTipAz = "Mənsubiyyət: ev-im (evim), anne-m (anam), kardeş-im (qardaşım/bacım).",
            keyWords = listOf("Aile", "Anne", "Baba", "Arkadaş", "Ev", "Okul"),
            dialogue = listOf(
                StructuredDialogueLine("Ece", "Ailen nerede yaşıyor?", "Ailən harada yaşayır?"),
                StructuredDialogueLine("Murad", "Annem ve babam Bakü'de yaşıyor. Ben İstanbul'da okuyorum.", "Anam və atam Bakıda yaşayır. Mən İstanbulda oxuyuram."),
                StructuredDialogueLine("Ece", "Kardeşin var mı?", "Qardaşın və ya bacın varmı?"),
                StructuredDialogueLine("Murad", "Evet, bir kız kardeşim var.", "Bəli, bir bacım var.")
            ),
            quiz = listOf(
                StructuredQuizItem("«Mən oxuyuram» (-iyor):", "Ben ...", "okuyorum", listOf("okuyorum", "okuyor", "okudum", "okuyacağım"), "oku + yor + um = okuyorum")
            )
        ),

        // A2 (3 chapters)
        StructuredChapter(
            id = "tr_ch4", cefrLevel = "A2", order = 4, emoji = "✈️",
            titleAz = "Hava Limanı və Nəqliyyat",
            objectiveAz = "Bilet almaq, dayanacaq və istiqamət soruşmaq.",
            grammarTipAz = "İstiqamət üçün -e/-a (havaalanına), ayrılma üçün -den/-dan (duraktan).",
            keyWords = listOf("Havaalanı", "Bilet", "Otobüs", "Durak", "Harita", "Bavul"),
            dialogue = listOf(
                StructuredDialogueLine("Yolçu", "Affedersiniz, havaalanına giden otobüs nereden kalkıyor?", "Bağışlayın, hava limanına gedən avtobus haradan qalxır?"),
                StructuredDialogueLine("Görevli", "İlerideki duraktan, on dakikada bir kalkıyor.", "İrəlidəki dayanacaqdan, on dəqiqədən bir çıxır."),
                StructuredDialogueLine("Yolçu", "Çok teşekkür ederim, kolay gelsin!", "Çox təşəkkür edirəm, yorulmayasınız!")
            ),
            quiz = listOf(
                StructuredQuizItem("«Dayanacaqdan» düzgün yazılışı:", "durak + ?", "duraktan", listOf("durakdan", "duraktan", "durakte", "duraka"), "k kar samitdir → -tan")
            )
        ),
        StructuredChapter(
            id = "tr_ch5", cefrLevel = "A2", order = 5, emoji = "🛍️",
            titleAz = "Alış-veriş və Endirim",
            objectiveAz = "Mağazada ölçü, qiymət və endirim haqqında danışmaq.",
            grammarTipAz = "«Mən bəyənirəm» → Beğeniyorum; «Aldım» (keçmiş) / «Alacağım» (gələcək).",
            keyWords = listOf("Mağaza", "Fiyat", "İndirim", "Beden", "Kart"),
            dialogue = listOf(
                StructuredDialogueLine("Müştəri", "Bu ceketin orta bedeni var mı?", "Bu gödəkcənin orta ölçüsü varmı?"),
                StructuredDialogueLine("Satıcı", "Evet var, bugün yüzde yirmi indirimde.", "Bəli var, bu gün iyirmi faiz endirimdədir."),
                StructuredDialogueLine("Müştəri", "Harika! Kartla ödeyebilir miyim?", "Əla! Kartla ödəyə bilərəmmi?")
            ),
            quiz = listOf(
                StructuredQuizItem("«Endirim» sözünün türkcə qarşılığı:", "İndirim", "İndirim", listOf("Fiyat", "İndirim", "Mağaza", "Bavul"), "İndirim = endirim.")
            )
        ),
        StructuredChapter(
            id = "tr_ch6", cefrLevel = "A2", order = 6, emoji = "🩺",
            titleAz = "Sağlamlıq və Həkimdə",
            objectiveAz = "Şikayətləri bildirmək və aptekdən dərman almaq.",
            grammarTipAz = "«Geçmiş olsun!» — xəstəyə və ya xoşagəlməz hal yaşayan hər kəsə deyilir.",
            keyWords = listOf("Hastane", "Eczane", "Doktor", "İlaç", "Geçmiş olsun"),
            dialogue = listOf(
                StructuredDialogueLine("Xəstə", "Merhaba doktor bey, başım ağrıyor.", "Salam həkim bəy, başım ağrıyır."),
                StructuredDialogueLine("Həkim", "Geçmiş olsun! Ne zamandan beri ağrıyor?", "Keçmiş olsun! Nə vaxtdan bəri ağrıyır?"),
                StructuredDialogueLine("Xəstə", "Dün akşamdan beri.", "Dünən axşamdan bəri.")
            ),
            quiz = listOf(
                StructuredQuizItem("Xəstə insana nəzakətli arzu:", "Geçmiş olsun!", "Geçmiş olsun!", listOf("Afiyet olsun!", "Geçmiş olsun!", "Kolay gelsin!", "Elinize sağlık!"), "Geçmiş olsun! = Şəfa tapın!")
            )
        ),

        // B1 (3 chapters)
        StructuredChapter(
            id = "tr_ch7", cefrLevel = "B1", order = 7, emoji = "💼",
            titleAz = "İş Görüşməsi və Karyera",
            objectiveAz = "Təcrübədən danışmaq, iclas təyin etmək və peşəkar ünsiyyət qurmaq.",
            grammarTipAz = "B1-də «-ebilmek» (bacarıq) və «-di» (keçmiş təcrübə) formaları aktiv işlədilir.",
            keyWords = listOf("Toplantı", "Deneyim", "Başarı", "Sözleşme", "Maaş"),
            dialogue = listOf(
                StructuredDialogueLine("Məsul", "Bu alanda kaç yıllık deneyiminiz var?", "Bu sahədə neçə illik təcrübəniz var?"),
                StructuredDialogueLine("Namizəd", "Dört yıldır mobil uygulamalar geliştiriyorum.", "Dörd ildir mobil tətbiqlər hazırlayıram."),
                StructuredDialogueLine("Məsul", "Harika, yarın sözleşme detaylarını konuşabiliriz.", "Əla, sabah müqavilə detallarını danışa bilərik.")
            ),
            quiz = listOf(
                StructuredQuizItem("«Təcrübə» türkcə nədir?", "Deneyim", "Deneyim", listOf("Maaş", "Deneyim", "Sözleşme", "Fırsat"), "Deneyim = təcrübə.")
            )
        ),
        StructuredChapter(
            id = "tr_ch8", cefrLevel = "B1", order = 8, emoji = "🗣️",
            titleAz = "Fikir Bildirmə və Müzakirə",
            objectiveAz = "Razılaşmaq, nəzakətlə etiraz etmək və təklif irəli sürmək.",
            grammarTipAz = "«Bana göre» (mənə görə), «Aynı fikirdeyim» (eyni fikirdəyəm), «Size katılmıyorum» (razı deyiləm).",
            keyWords = listOf("Öneri", "Açıklama", "Tartışma", "Fırsat"),
            dialogue = listOf(
                StructuredDialogueLine("Selin", "Bana göre toplantıyı çevrim içi yapalım.", "Məncə iclası onlayn edək."),
                StructuredDialogueLine("Tarık", "Aynı fikirdeyim, böylece zaman kazanabiliriz.", "Eyni fikirdəyəm, beləliklə vaxt qazana bilərik.")
            ),
            quiz = listOf(
                StructuredQuizItem("«Eyni fikirdəyəm»:", "Aynı fikirdeyim", "Aynı fikirdeyim", listOf("Aynı fikirdeyim", "Farklı düşünüyorum", "Anlamadım", "Görüşürüz"), "Aynı fikirdeyim = razıyam.")
            )
        ),
        StructuredChapter(
            id = "tr_ch9", cefrLevel = "B1", order = 9, emoji = "🎭",
            titleAz = "Mədəniyyət və Ənənələr",
            objectiveAz = "Ənənələrdən və eşidilən/keçmiş hadisələrdən (-miş) danışmaq.",
            grammarTipAz = "Tarixi və ya nəql edilən faktlarda -miş/-mış şəkilçisindən geniş istifadə olunur.",
            keyWords = listOf("Kültür", "Gelenek", "Çevre", "Bölge"),
            dialogue = listOf(
                StructuredDialogueLine("Nigar", "Bu bölgenin misafirperverliği meşhurmuş.", "Deyilənə görə bu bölgənin qonaqpərvərliyi məşhurdur."),
                StructuredDialogueLine("Emre", "Evet, asırlardır süren güzel bir gelenek.", "Bəli, əsrlərdir davam edən gözəl bir ənənədir.")
            ),
            quiz = listOf(
                StructuredQuizItem("«Gelenek» nə deməkdir?", "Ənənə", "Ənənə", listOf("Bölgə", "Ənənə", "Mədəniyyət", "Vərdiş"), "Gelenek = ənənə.")
            )
        ),

        // B2 (3 chapters)
        StructuredChapter(
            id = "tr_ch10", cefrLevel = "B2", order = 10, emoji = "🤖",
            titleAz = "Texnologiya və Süni İntellekt",
            objectiveAz = "Texnoloji dəyişiklikləri təhlil etmək və məchul növ (-il/-in) işlətmək.",
            grammarTipAz = "Rəsmi icmalda məchul növ: «Veriler analiz edildi» (məlumatlar təhlil olundu).",
            keyWords = listOf("Yapay zekâ", "Veri", "Yöntem", "Dönüşüm"),
            dialogue = listOf(
                StructuredDialogueLine("Mütəxəssis", "Yapay zekâ sistemleri verilerle eğitiliyor.", "Süni intellekt sistemləri məlumatlarla öyrədilir."),
                StructuredDialogueLine("Jurnalist", "Bunun iş gücü üzerindeki etkileri neler?", "Bunun işçi qüvvəsinə təsirləri nələrdir?")
            ),
            quiz = listOf(
                StructuredQuizItem("«Yapay zekâ» qarşılığı:", "Süni intellekt", "Süni intellekt", listOf("Məlumat", "Süni intellekt", "Üsul", "Büdcə"), "Yapay zekâ = süni intellekt.")
            )
        ),
        StructuredChapter(
            id = "tr_ch11", cefrLevel = "B2", order = 11, emoji = "♻️",
            titleAz = "Dayanıqlılıq və İqtisadiyyat",
            objectiveAz = "Səbəb-nəticə və ziddiyyət bağlayıcıları (rağmen, oysa, dolayısıyla) ilə danışmaq.",
            grammarTipAz = "«-e rağmen» (baxmayaraq): Zorluklara rağmen başardık.",
            keyWords = listOf("Sürdürülebilir", "Yatırım", "Bütçe", "Rağmen", "Dolayısıyla"),
            dialogue = listOf(
                StructuredDialogueLine("Rəhbər", "Yüksek maliyetlere rağmen yenilenebilir enerjiye yatırım yaptık.", "Yüksək xərclərə baxmayaraq bərpa olunan enerjiyə sərmayə qoyduq."),
                StructuredDialogueLine("Analitik", "Dolayısıyla uzun vadede tasarruf sağlayacağız.", "Buna görə uzunmüddətli dövrdə qənaət edəcəyik.")
            ),
            quiz = listOf(
                StructuredQuizItem("«Baxmayaraq» bağlayıcısı:", "Rağmen", "Rağmen", listOf("Rağmen", "Dolayısıyla", "Oysa", "Üstelik"), "Rağmen = -a/-ə baxmayaraq.")
            )
        ),
        StructuredChapter(
            id = "tr_ch12", cefrLevel = "B2", order = 12, emoji = "🧠",
            titleAz = "Tənqidi Düşüncə və Empatiya",
            objectiveAz = "Şərt cümlələri (-se/-sa) ilə konstruktiv tənqid və rəy vermək.",
            grammarTipAz = "«Önyargısız dinlersek çözüm bulabiliriz» — şərt cümləsi ilə yumşaq təklif.",
            keyWords = listOf("Eleştiri", "Önyargı", "Farkındalık", "Çözüm"),
            dialogue = listOf(
                StructuredDialogueLine("Leyla", "Yapıcı eleştiriyi açık fikirlilikle karşılarsak gelişiriz.", "Konstruktiv tənqidi açıq fikirlə qarşılasaq inkişaf edərik."),
                StructuredDialogueLine("Orxan", "Kesinlikle, önyargılardan uzak durmalıyız.", "Şübhəsiz, qərəzlərdən uzaq durmalıyıq.")
            ),
            quiz = listOf(
                StructuredQuizItem("«Önyargı» nə deməkdir?", "Qərəz / Ön mühakimə", "Qərəz / Ön mühakimə", listOf("Həll", "Qərəz / Ön mühakimə", "Tənqid", "Dəyər"), "Önyargı = qərəz.")
            )
        ),

        // C1 (3 chapters)
        StructuredChapter(
            id = "tr_ch13", cefrLevel = "C1", order = 13, emoji = "📚",
            titleAz = "Akademik Yazı və Təhlil",
            objectiveAz = "Feli sifət (-dik/-dık) strukturları ilə kompleks akademik arqument qurmaq.",
            grammarTipAz = "«Elde ettiğimiz bulgular gösteriyor ki...» — elmi təhlil dili.",
            keyWords = listOf("Yaklaşım", "Ölçüt", "Varsayım", "Tutarlı"),
            dialogue = listOf(
                StructuredDialogueLine("Professor", "Öne sürdüğünüz varsayım hangi ölçütlere dayanıyor?", "İrəli sürdüyünüz fərziyyə hansı meyarlara əsaslanır?"),
                StructuredDialogueLine("Tədqiqatçı", "Veri bütünlüğü ve tutarlı gözlem sonuçlarına dayanıyor.", "Məlumat bütövlüyü və ardıcıl müşahidə nəticələrinə əsaslanır.")
            ),
            quiz = listOf(
                StructuredQuizItem("«Ölçüt» nə deməkdir?", "Meyar", "Meyar", listOf("Fərziyyə", "Meyar", "Ziddiyyət", "Yanaşma"), "Ölçüt = meyar / kriteriya.")
            )
        ),
        StructuredChapter(
            id = "tr_ch14", cefrLevel = "C1", order = 14, emoji = "⚖️",
            titleAz = "Hüquq, Danışıqlar və Razılaşma",
            objectiveAz = "Rəsmi müzakirələrdə mövqe müdafiə etmək və kompromis ifadə etmək.",
            grammarTipAz = "«Söz konusu» (bəhs olunan), «uzlaşmaya varmak» (razılığa gəlmək).",
            keyWords = listOf("Müdahale", "Yaptırım", "Uzlaşma", "Söz konusu"),
            dialogue = listOf(
                StructuredDialogueLine("Tərəf A", "Söz konusu maddede esneklik sağlamamız gerekiyor.", "Bəhs olunan maddədə çeviklik göstərməyimiz lazımdır."),
                StructuredDialogueLine("Tərəf B", "Karşılıklı adımlar atılırsa uzlaşmaya varabiliriz.", "Qarşılıqlı addımlar atılarsa razılığa gələ bilərik.")
            ),
            quiz = listOf(
                StructuredQuizItem("«Uzlaşma» qarşılığı:", "Razılaşma / Kompromis", "Razılaşma / Kompromis", listOf("Müdaxilə", "Razılaşma / Kompromis", "Sanksiya", "Nüfuz"), "Uzlaşma = razılaşma.")
            )
        ),
        StructuredChapter(
            id = "tr_ch15", cefrLevel = "C1", order = 15, emoji = "🚀",
            titleAz = "Rəqəmsal Transformasiya və Liderlik",
            objectiveAz = "Strateji proqnoz vermək (öngörmek) və komanda vizyonunu ifadə etmək.",
            grammarTipAz = "«Öngörmek», «benimsemek», «sağlamak» rəsmi strategiya feilləridir.",
            keyWords = listOf("Dönüşüm", "Nitelikli", "Öngörmek", "Benimsemek"),
            dialogue = listOf(
                StructuredDialogueLine("Direktor", "Gelecek yıl sektörde köklü bir dönüşüm öngörüyoruz.", "Gələn il sektorda köklü dəyişiklik proqnozlaşdırırıq."),
                StructuredDialogueLine("Lider", "Nitelikli ekibimiz bu değişimi hızla benimseyecektir.", "Peşəkar komandamız bu dəyişikliyi sürətlə mənimsəyəcək.")
            ),
            quiz = listOf(
                StructuredQuizItem("«Öncədən görmək / proqnozlaşdırmaq»:", "Öngörmek", "Öngörmek", listOf("Benimsemek", "Öngörmek", "Belirlemek", "Vurgulamak"), "Öngörmek = öncədən görmək.")
            )
        ),

        // C2 (3 chapters)
        StructuredChapter(
            id = "tr_ch16", cefrLevel = "C2", order = 16, emoji = "🎻",
            titleAz = "Üslub İncəlikləri və Ədəbi Dil",
            objectiveAz = "Duyğu və fikirləri incə metafora və zərf-fiillərlə (-dikçe, -erek) ifadə etmək.",
            grammarTipAz = "«Yansıtmak», «kavramak», «özveri» ədəbi nitqi zənginləşdirir.",
            keyWords = listOf("İncelik", "Özveri", "Yansımak", "Kavramak"),
            dialogue = listOf(
                StructuredDialogueLine("Yazar", "Her okuma yeni bir inceliği kavramamızı sağlar.", "Hər oxu yeni bir nüansı qavramağımıza imkan verir."),
                StructuredDialogueLine("Redaktor", "Metnin ruhu okuyucuya doğrudan yansımış.", "Mətnin ruhu oxucuda birbaşa əks olunub.")
            ),
            quiz = listOf(
                StructuredQuizItem("«Özveri» sözünün mənası:", "Fədakarlıq", "Fədakarlıq", listOf("Fədakarlıq", "İntuisiya", "Bütövlük", "İmtiyaz"), "Özveri = fədakarlıq.")
            )
        ),
        StructuredChapter(
            id = "tr_ch17", cefrLevel = "C2", order = 17, emoji = "🎯",
            titleAz = "Deyimlər və Məsəllər",
            objectiveAz = "Təbii ana dili səviyyəsində idiomatik ifadələri yerində işlətmək.",
            grammarTipAz = "«Bir taşla iki kuş vurmak», «göze almak», «kılı kırk yarmak» gündəlik və rəsmi nitqdə canlılıq yaradır.",
            keyWords = listOf("Göze almak", "El ele vermek", "Bir taşla iki kuş", "Kılı kırk yarmak"),
            dialogue = listOf(
                StructuredDialogueLine("Dost A", "Proje için riskleri göze aldık ve el ele verdik.", "Layihə üçün riskləri gözə aldıq və əl-ələ verdik."),
                StructuredDialogueLine("Dost B", "Bu özenle bir taşla iki kuş vuracaksınız!", "Bu diqqətlə bir güllə ilə iki dovşan vuracaqsınız!")
            ),
            quiz = listOf(
                StructuredQuizItem("«Həddən artıq diqqətlə incələmək» deyimi:", "Kılı kırk yarmak", "Kılı kırk yarmak", listOf("Kılı kırk yarmak", "Göze almak", "El ele vermek", "Hoşça kal"), "Kılı kırk yarmak = çox incələmək.")
            )
        ),
        StructuredChapter(
            id = "tr_ch18", cefrLevel = "C2", order = 18, emoji = "🏛️",
            titleAz = "Rəsmi Bəyanat və Natiqlik",
            objectiveAz = "İqtisadi, hüquqi və diplomatik mətnlərdə səlis və yüksək dəqiqlikli nitq qurmaq.",
            grammarTipAz = "«Nihayetinde», «istikrar», «duyarlılık» kimi sözlər çıxışı inandırıcı edir.",
            keyWords = listOf("İstikrar", "Duyarlılık", "Nihayetinde", "Yetkin"),
            dialogue = listOf(
                StructuredDialogueLine("Spiker", "Uzun vadeli istikrar ancak ortak duyarlılıkla korunabilir.", "Uzunmüddətli sabitlik yalnız ortaq həssaslıqla qoruna bilər."),
                StructuredDialogueLine("Şərhçi", "Nihayetinde yetkin bir yönetim kültürü belirleyici oluyor.", "Nəticə etibarilə yetkin idarəetmə mədəniyyəti həlledici olur.")
            ),
            quiz = listOf(
                StructuredQuizItem("«Nəticə etibarilə» ifadəsi:", "Nihayetinde", "Nihayetinde", listOf("Nihayetinde", "Ayrıca", "Halbuki", "Üstelik"), "Nihayetinde = nəticə etibarilə.")
            )
        )
    )
}
