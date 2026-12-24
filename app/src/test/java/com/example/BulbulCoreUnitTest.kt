package com.example

import com.example.data.content.CurriculumCatalog
import com.example.domain.FlashcardRating
import com.example.domain.MemoryBand
import com.example.domain.MemoryStrengthEngine
import com.example.domain.TaskDifficultyWeight
import com.example.i18n.CefrLevel
import com.example.i18n.LearningLanguage
import com.example.i18n.StringsProvider
import com.example.i18n.UiLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BulbulCoreUnitTest {

    @Test
    fun memoryStrengthEngine_growsAndDecaysWithoutZeroingOnSingleError() {
        val now = 1_700_000_000_000L
        var rec = MemoryStrengthEngine.recordAttempt(
            existing = null,
            language = "en",
            itemId = "w1",
            itemType = "word",
            displayTitle = "hello",
            translationAz = "salam",
            cefrLevel = "A1",
            topic = "greetings",
            isCorrect = true,
            responseMs = 1500L,
            taskWeight = TaskDifficultyWeight.SPELLING,
            nowMs = now
        )
        assertTrue(rec.strength > 30)

        rec = MemoryStrengthEngine.recordAttempt(
            existing = rec,
            language = "en",
            itemId = "w1",
            itemType = "word",
            displayTitle = "hello",
            translationAz = "salam",
            cefrLevel = "A1",
            topic = "greetings",
            isCorrect = false,
            responseMs = 3000L,
            taskWeight = TaskDifficultyWeight.MULTIPLE_CHOICE,
            nowMs = now + 10_000L
        )
        assertTrue("Single mistake should not reset strength to 0", rec.strength >= 4)

        val boosted = MemoryStrengthEngine.applyFlashcardRating(rec, FlashcardRating.EASY, now + 20_000L)
        assertTrue(boosted.strength > rec.strength)
        assertEquals(MemoryBand.MASTERED, MemoryBand.fromStrength(98))
    }

    @Test
    fun curriculumCatalog_coversAllLanguagesAndCefrLevels() {
        LearningLanguage.entries.forEach { lang ->
            val lessons = CurriculumCatalog.getLessonsForLanguage(lang)
            assertTrue("Lessons missing for $lang", lessons.size >= 10)
            CefrLevel.entries.forEach { level ->
                assertTrue(
                    "Missing $level lesson for $lang",
                    lessons.any { it.cefrLevel == level && it.exercises.isNotEmpty() }
                )
            }
            val placement = CurriculumCatalog.buildPlacementQuestions(lang)
            assertTrue(placement.size >= 8)
        }
        assertEquals(CefrLevel.A1, CurriculumCatalog.evaluatePlacementLevel(1, 10))
        assertEquals(CefrLevel.B2, CurriculumCatalog.evaluatePlacementLevel(7, 10))
        assertEquals(CefrLevel.C2, CurriculumCatalog.evaluatePlacementLevel(10, 10))
    }

    @Test
    fun uiStrings_coverAllEightInterfaceLanguages() {
        assertEquals(8, UiLanguage.entries.size)
        UiLanguage.entries.forEach { ui ->
            val s = StringsProvider.forLanguage(ui)
            assertTrue("appTitle missing for $ui", s.appTitle.isNotBlank())
            assertTrue("signInWithGoogle missing for $ui", s.signInWithGoogle.isNotBlank())
            assertTrue("skipAsGuest missing for $ui", s.skipAsGuest.isNotBlank())
            assertTrue("mascotWelcome missing for $ui", s.mascotWelcome.isNotBlank())
            assertTrue("guestGateTitle missing for $ui", s.guestGateTitle.isNotBlank())
            assertTrue("guestCompeteGateBody missing for $ui", s.guestCompeteGateBody.isNotBlank())
            assertTrue("guestProfileLockedNote missing for $ui", s.guestProfileLockedNote.isNotBlank())
            assertTrue("downloadAllWordsBtn missing for $ui", s.downloadAllWordsBtn.isNotBlank())
            assertTrue("navLearn missing for $ui", s.navLearn.isNotBlank())
            assertTrue("offlineManagerTitle missing for $ui", s.offlineManagerTitle.isNotBlank())
            LearningLanguage.entries.forEach { ll ->
                assertTrue("displayName missing for $ll in $ui", ll.displayName(ui).isNotBlank())
            }
        }
        assertTrue(com.example.data.content.CourseCatalog.allCourses.size >= 34)
        listOf("tr", "fr", "es_es", "it").forEach { id ->
            val pack = com.example.data.content.CourseCatalog.starterPackFor(id)
            assertTrue("Starter pack missing for $id", pack != null)
            assertTrue("Starter letters empty for $id", pack!!.letters.isNotEmpty())
            assertTrue("Starter rules empty for $id", pack.rules.isNotEmpty())
            assertTrue("Starter words empty for $id", pack.words.size >= 8)
            assertTrue("Starter phrases empty for $id", pack.phrases.size >= 4)
        }
        // Phase 1 full structured Turkish A1–C2 course verification
        val trFull = com.example.data.content.CourseCatalog.structuredCourseFor("tr")
        assertTrue("Turkish structured full course missing", trFull != null)
        assertEquals(29, trFull!!.letters.size)
        assertTrue("Expected >=10 Turkish TDK rules", trFull.rules.size >= 10)
        assertTrue("Expected >=150 verified Turkish words", trFull.vocabulary.size >= 150)
        assertTrue("Expected >=12 Turkish grammar lessons", trFull.grammarLessons.size >= 12)
        assertTrue("Expected >=18 Turkish A1-C2 chapters", trFull.chapters.size >= 18)
        CefrLevel.entries.forEach { lvl ->
            assertTrue("Missing Turkish vocab for ${lvl.code}", trFull.vocabulary.any { it.cefrLevel == lvl.code })
            assertTrue("Missing Turkish chapters for ${lvl.code}", trFull.chapters.any { it.cefrLevel == lvl.code })
        }
        // Russian soft sign Ь must clarify «y» instead of bare superscript ʲ
        val ruSoftRule = com.example.data.content.AlphabetAndPhoneticsCatalog
            .ruleGroupsFor(LearningLanguage.RU)
            .flatMap { it.rules }
            .first { it.id == "ru_soft_sign" }
        assertTrue("Russian Ь badge must not show bare ʲ", ruSoftRule.ipa != "ʲ")
        assertTrue("Russian Ь explanation must mention «y»", ruSoftRule.explanationAz.contains("«y»"))
    }

    @Test
    fun grammarVideoListening_coverAllLanguagesAndRichCefrBreadth() {
        LearningLanguage.entries.forEach { lang ->
            val grammar = com.example.data.content.GrammarAndMediaCatalog.grammarForLanguage(lang)
            val videos = com.example.data.content.GrammarAndMediaCatalog.videosForLanguage(lang)
            val listening = com.example.data.content.GrammarAndMediaCatalog.listeningForLanguage(lang)

            assertTrue("Grammar count too small for $lang", grammar.size >= 10)
            assertTrue("Videos count too small for $lang", videos.size >= 5)
            assertTrue("Listening count too small for $lang", listening.size >= 6)

            CefrLevel.entries.forEach { level ->
                assertTrue("Missing $level grammar for $lang", grammar.any { it.cefrLevel == level })
            }
            grammar.forEach { rule ->
                assertTrue("Grammar rule ${rule.id} should have >=5 drills", rule.drills.size >= 5)
                assertTrue("Grammar rule ${rule.id} should have breakdownTable", rule.breakdownTable.isNotEmpty())
            }
            videos.forEach { vid ->
                assertTrue("Video ${vid.id} should have pronunciationFocus", vid.pronunciationFocus.isNotEmpty())
            }
        }
    }

    @Test
    fun dynamicQuiz_filtersCrossLanguageLeakageForRuAndDe() {
        fun sampleVocab(id: String, word: String, az: String, en: String, ru: String, de: String) =
            com.example.data.local.VocabEntity(
                id = id,
                language = "ru",
                moduleId = "ru_a1",
                word = word,
                cefrLevel = "A1",
                topic = "daily",
                partOfSpeech = "noun",
                ipa = "[$word]",
                translationAz = az,
                translationEn = en,
                translationRu = ru,
                translationDe = de,
                exampleSentence = word,
                exampleTranslationAz = az,
                synonyms = "",
                antonyms = "",
                forms = "",
                usageNote = ""
            )

        val mixedRuPool = listOf(
            sampleVocab("ru_bad_latin", "hello", "salam", "hello", "привет", "hallo"),
            sampleVocab("ru_1", "привет", "salam", "hello", "привет", "hallo"),
            sampleVocab("ru_2", "книга", "kitab", "book", "книга", "Buch"),
            sampleVocab("ru_3", "вода", "su", "water", "вода", "Wasser"),
            sampleVocab("ru_4", "дом", "ev", "house", "дом", "Haus"),
            sampleVocab("ru_5", "друг", "dost", "friend", "друг", "Freund")
        )
        val generated = CurriculumCatalog.buildDynamicQuiz(
            lang = LearningLanguage.RU,
            uiLang = UiLanguage.AZ,
            mode = "quick",
            targetCefr = CefrLevel.A1,
            vocabPool = mixedRuPool,
            openMistakes = emptyList()
        )
        assertTrue(generated.isNotEmpty())
        assertTrue(
            "Russian quiz must never leak Latin English words like 'hello'",
            generated.none { it.correctAnswer.equals("hello", ignoreCase = true) }
        )
    }

    @Test
    fun busuuCurriculum_has175ChaptersPerLanguageWith40InA1BriefingsAndChapterTests() {
        val expectedCounts = mapOf(
            CefrLevel.A1 to 40,
            CefrLevel.A2 to 30,
            CefrLevel.B1 to 30,
            CefrLevel.B2 to 30,
            CefrLevel.C1 to 25,
            CefrLevel.C2 to 20
        )
        LearningLanguage.entries.forEach { lang ->
            val chapters = CurriculumCatalog.getChaptersForLanguage(lang)
            assertEquals("Expected 175 chapters for $lang (525 total)", 175, chapters.size)
            assertEquals("Chapter IDs must be unique for $lang", chapters.size, chapters.map { it.id }.distinct().size)

            expectedCounts.forEach { (level, expectedCount) ->
                val lvlChapters = chapters.filter { it.cefrLevel == level }
                assertEquals("Expected $expectedCount chapters in $level for $lang", expectedCount, lvlChapters.size)
            }

            // Verify all 40 existing A1 chapters (*_a1_ch1..40) are preserved intact
            val a1Ids = chapters.filter { it.cefrLevel == CefrLevel.A1 }.map { it.id }.toSet()
            for (n in 1..40) {
                assertTrue("Preserved A1 chapter ${lang.code}_a1_ch$n missing", "${lang.code}_a1_ch$n" in a1Ids)
            }

            val lessons = CurriculumCatalog.getLessonsForLanguage(lang)
            assertTrue("Expected >=1400 sub-lessons for $lang, got ${lessons.size}", lessons.size >= 1400)
            assertEquals("Sub-lesson IDs must be unique for $lang", lessons.size, lessons.map { it.id }.distinct().size)

            chapters.forEach { ch ->
                val kinds = ch.lessons.map { it.subLessonKind }.toSet()
                assertTrue("Chapter ${ch.id} missing SPEAKING_KP", com.example.data.content.SubLessonKind.SPEAKING_KP in kinds)
                assertTrue("Chapter ${ch.id} missing AI_CHAT_SI", com.example.data.content.SubLessonKind.AI_CHAT_SI in kinds)
                val test = ch.chapterTestLesson
                assertTrue("Chapter ${ch.id} missing CHAPTER_TEST", test != null && test.exercises.size == 8)
                assertTrue("Chapter ${ch.id} AI scenario starter missing", ch.aiScenario.starterLine[lang]?.isNotBlank() == true)
                ch.lessons.forEach { sub ->
                    val b = sub.briefing
                    assertTrue(
                        "Sub-lesson ${sub.id} missing structured LessonBriefing",
                        b != null && b.objective(UiLanguage.AZ).isNotBlank() && b.vocabulary.isNotEmpty()
                    )
                }
            }
        }
    }

    @Test
    fun checkpointsEvery5Chapters_andWeakTopicsDrill_workAcrossAllLanguages() {
        val expectedCheckpoints = mapOf(
            CefrLevel.A1 to 8,
            CefrLevel.A2 to 6,
            CefrLevel.B1 to 6,
            CefrLevel.B2 to 6,
            CefrLevel.C1 to 5,
            CefrLevel.C2 to 4
        )
        LearningLanguage.entries.forEach { lang ->
            expectedCheckpoints.forEach { (level, expectedCpCount) ->
                val cps = CurriculumCatalog.getCheckpointsForLevel(lang, level)
                assertEquals("Expected $expectedCpCount checkpoints in $lang $level", expectedCpCount, cps.size)
                val firstQuiz = CurriculumCatalog.buildCheckpointQuiz(lang, level, cps.first().checkpointNumber)
                assertTrue("Checkpoint quiz should have 8..12 questions in $lang $level", firstQuiz.size in 8..12)
                assertTrue("Checkpoint quiz questions must match CEFR $level", firstQuiz.all { it.cefrLevel == level.code })
            }
            val weakDrill = CurriculumCatalog.buildWeakTopicsDrill(
                lang = lang,
                cefr = CefrLevel.A1,
                weakTopics = listOf("greetings", "vocabulary"),
                uiLang = UiLanguage.AZ
            )
            assertTrue("Weak topics recovery drill should not be empty for $lang", weakDrill.isNotEmpty())
        }
    }

    @Test
    fun filmotVideoMatcher_matchesStrictlyWithinSameLanguage() {
        LearningLanguage.entries.forEach { lang ->
            val chapters = CurriculumCatalog.getChaptersForLanguage(lang)
            var matchedCount = 0
            chapters.forEach { ch ->
                val match = com.example.domain.LessonVideoMatcher.matchForChapter(ch)
                if (match != null) {
                    matchedCount++
                    assertEquals("Filmot matched foreign video for ${ch.id}", lang, match.video.language)
                    assertTrue("Matched video must have positive score", match.score >= 18)
                }
            }
            assertTrue("Expected at least 5 Filmot chapter matches for $lang", matchedCount >= 5)
        }
    }

    @Test
    fun cefrAdvancementExam_hasExactly50UniqueLanguagePureQuestionsPerLevel() {
        val cyrillicRegex = Regex("[А-Яа-яЁё]")
        LearningLanguage.entries.forEach { lang ->
            CefrLevel.entries.forEach { level ->
                val exam = CurriculumCatalog.buildCefrAdvancementExam(lang, level, UiLanguage.AZ)
                assertEquals("Expected exactly 50 exam questions for $lang $level", 50, exam.size)
                assertEquals("Exam question IDs must be unique for $lang $level", 50, exam.map { it.id }.distinct().size)
                exam.forEach { q ->
                    assertEquals("Exam question leaked wrong CEFR level for $lang $level", level.code, q.cefrLevel)
                    assertTrue("Exam question missing correctAnswer in options", q.correctAnswer in q.options)
                    val minOpts = if (q.type == com.example.data.content.ExerciseType.TRUE_FALSE) 2 else 3
                    assertTrue("Exam question must have at least $minOpts options", q.options.size >= minOpts)
                    if (lang != LearningLanguage.RU) {
                        assertTrue(
                            "Non-Russian exam leaked Cyrillic in $lang $level: ${q.correctAnswer}",
                            !cyrillicRegex.containsMatchIn(q.correctAnswer)
                        )
                    } else {
                        assertTrue(
                            "Russian exam question missing Cyrillic in $level: ${q.targetText} / ${q.audioText} / ${q.correctAnswer}",
                            cyrillicRegex.containsMatchIn(q.targetText) ||
                                cyrillicRegex.containsMatchIn(q.audioText) ||
                                cyrillicRegex.containsMatchIn(q.correctAnswer)
                        )
                    }
                }
            }
        }
    }

    @Test
    fun scopedQuiz_inA1Chapter5_neverLeaksFutureChaptersOrHigherCefr() {
        LearningLanguage.entries.forEach { lang ->
            val completedCsv = (1..4).joinToString(",") { "${lang.code}_a1_ch${it}_test" }
            val progressAtChapter5 = com.example.data.local.LanguageProgressEntity(
                language = lang.code,
                currentLevel = "A1",
                highestUnlockedIndex = 0,
                placementCompleted = true,
                completedLessonIdsCsv = completedCsv
            )
            val scope = CurriculumCatalog.computeCurrentScope(lang, CefrLevel.A1, progressAtChapter5)
            assertEquals(5, scope.frontierUnitNumber)
            assertEquals(40, scope.totalUnitsInLevel)
            assertTrue("Expected at least 35 allowed lessons in chapters 1..5", scope.allowedLessons.size >= 35)
            assertTrue("Allowed lessons must only come from chapters 1..5", scope.allowedLessons.all { it.chapterNumber in 1..5 })
            val allowedItemIds = scope.allowedLessons.flatMap { it.exercises }.map { it.itemId }.toSet()

            // Even if user attempts to select a locked higher CEFR (e.g. C1), scope clamps to A1
            val lockedScope = CurriculumCatalog.computeCurrentScope(lang, CefrLevel.C1, progressAtChapter5)
            assertEquals(CefrLevel.A1, lockedScope.effectiveCefr)

            listOf("quick", "daily", "vocab", "adaptive", "mistakes").forEach { mode ->
                val quiz = CurriculumCatalog.buildScopedQuiz(
                    lang = lang,
                    uiLang = UiLanguage.AZ,
                    mode = mode,
                    selectedCefr = CefrLevel.A1,
                    progress = progressAtChapter5,
                    memoryRecords = emptyList(),
                    openMistakes = emptyList()
                )
                assertTrue("Quiz for $lang ($mode) should not be empty", quiz.isNotEmpty())
                quiz.forEach { q ->
                    assertEquals("Quiz leaked non-A1 level in $lang ($mode)", "A1", q.cefrLevel)
                    assertTrue("Quiz leaked unlearned chapter item ${q.itemId} in $lang ($mode)", q.itemId in allowedItemIds)
                    assertTrue(
                        "Speed quiz should only use tappable choices, found ${q.type}",
                        q.type in setOf(
                            com.example.data.content.ExerciseType.MULTIPLE_CHOICE,
                            com.example.data.content.ExerciseType.LISTENING_SELECT,
                            com.example.data.content.ExerciseType.GRAMMAR_FILL,
                            com.example.data.content.ExerciseType.TRUE_FALSE,
                            com.example.data.content.ExerciseType.CORRECT_MISTAKE,
                            com.example.data.content.ExerciseType.READING_COMPREHENSION,
                            com.example.data.content.ExerciseType.DIALOGUE_COMPLETION,
                            com.example.data.content.ExerciseType.SITUATION_RESPONSE
                        )
                    )
                    assertTrue("Quiz options must contain correctAnswer", q.correctAnswer in q.options)
                }
            }
        }
    }

    @Test
    fun bundledVocabPacks_provide7000CoreAnd12000TotalUniqueWordsPerLanguage() {
        val assetsRoot = listOf(
            java.io.File("src/main/assets"),
            java.io.File("app/src/main/assets")
        ).first { it.exists() }

        val manifestText = java.io.File(assetsRoot, "packs/packs_manifest.json").readText()
        val entryRegex = Regex(
            """\"language\"\s*:\s*\"([^\"]+)\".*?\"category\"\s*:\s*\"([^\"]+)\".*?\"assetPath\"\s*:\s*\"([^\"]+)\"""",
            setOf(RegexOption.DOT_MATCHES_ALL)
        )

        val coreWordsByLang = mutableMapOf<String, MutableSet<String>>()
        val allWordsByLang = mutableMapOf<String, MutableSet<String>>()
        val blockRegex = Regex("""\{[^}]+\}""")

        for (block in blockRegex.findAll(manifestText)) {
            val m = entryRegex.find(block.value) ?: continue
            val lang = m.groupValues[1]
            val category = m.groupValues[2]
            val assetPath = m.groupValues[3]
            val gzFile = java.io.File(assetsRoot, assetPath)
            assertTrue("Missing pack asset $assetPath", gzFile.exists())

            java.util.zip.GZIPInputStream(gzFile.inputStream().buffered()).bufferedReader(Charsets.UTF_8).use { br ->
                br.lineSequence().forEach { line ->
                    val cols = line.split('\t')
                    if (cols.size >= 10) {
                        val word = cols[1].trim()
                        val az = cols[6].trim()
                        assertTrue("Empty word or AZ translation in $assetPath", word.isNotBlank() && az.isNotBlank())
                        allWordsByLang.getOrPut(lang) { mutableSetOf() }.add(word.lowercase())
                        if (category == "vocabulary") {
                            coreWordsByLang.getOrPut(lang) { mutableSetOf() }.add(word.lowercase())
                        }
                    }
                }
            }
        }

        listOf("en", "ru", "de").forEach { lang ->
            val coreCount = coreWordsByLang[lang]?.size ?: 0
            val totalCount = allWordsByLang[lang]?.size ?: 0
            assertTrue("Expected 7000 unique core words for $lang, got $coreCount", coreCount >= 7000)
            assertTrue("Expected 12000 unique total words for $lang, got $totalCount", totalCount >= 12000)
        }
    }

    @Test
    fun strictLanguageIsolation_acrossGrammarMediaAndCurriculum() {
        val cyrillicRegex = Regex("[А-Яа-яЁё]")
        LearningLanguage.entries.forEach { lang ->
            val prefix = "${lang.code}_"

            // 1. Grammar rules & drills must belong strictly to `lang`
            val grammar = com.example.data.content.GrammarAndMediaCatalog.grammarForLanguage(lang)
            assertTrue("Expected at least 10 clean grammar rules for $lang, got ${grammar.size}", grammar.size >= 10)
            grammar.forEach { rule ->
                assertEquals("Grammar rule ${rule.id} has mismatched language", lang, rule.language)
                assertTrue("Grammar rule ${rule.id} leaked into $lang", rule.id.startsWith(prefix))
                if (lang != LearningLanguage.RU) {
                    assertTrue(
                        "Non-Russian grammar formula leaked Cyrillic in ${rule.id}: ${rule.formula}",
                        !cyrillicRegex.containsMatchIn(rule.formula)
                    )
                    rule.examples.forEach { (ex, _) ->
                        assertTrue(
                            "Non-Russian grammar example leaked Cyrillic in ${rule.id}: $ex",
                            !cyrillicRegex.containsMatchIn(ex)
                        )
                    }
                    rule.drills.forEach { d ->
                        assertTrue("Drill ${d.id} leaked into $lang", d.id.startsWith(prefix))
                        assertTrue(
                            "Non-Russian drill answer leaked Cyrillic in ${d.id}: ${d.correctAnswer}",
                            !cyrillicRegex.containsMatchIn(d.correctAnswer)
                        )
                        d.options.forEach { opt ->
                            assertTrue(
                                "Non-Russian drill option leaked Cyrillic in ${d.id}: $opt",
                                !cyrillicRegex.containsMatchIn(opt)
                            )
                        }
                    }
                } else {
                    rule.drills.forEach { d ->
                        assertTrue("Russian drill ${d.id} must start with ru_", d.id.startsWith("ru_"))
                    }
                }
            }

            // 2. Videos must belong strictly to `lang`
            val videos = com.example.data.content.GrammarAndMediaCatalog.videosForLanguage(lang)
            videos.forEach { vid ->
                assertEquals("Video ${vid.id} has mismatched language", lang, vid.language)
                assertTrue("Video ${vid.id} leaked into $lang", vid.id.startsWith(prefix))
                if (lang != LearningLanguage.RU) {
                    assertTrue("Non-Russian video title leaked Cyrillic: ${vid.title}", !cyrillicRegex.containsMatchIn(vid.title))
                    vid.cues.forEach { c ->
                        assertTrue("Non-Russian subtitle cue leaked Cyrillic in ${vid.id}: ${c.text}", !cyrillicRegex.containsMatchIn(c.text))
                    }
                }
            }

            // 3. Listening lessons must belong strictly to `lang`
            val listening = com.example.data.content.GrammarAndMediaCatalog.listeningForLanguage(lang)
            listening.forEach { item ->
                assertEquals("Listening ${item.id} has mismatched language", lang, item.language)
                assertTrue("Listening ${item.id} leaked into $lang", item.id.startsWith(prefix))
                if (lang != LearningLanguage.RU) {
                    assertTrue("Non-Russian audioScript leaked Cyrillic in ${item.id}", !cyrillicRegex.containsMatchIn(item.audioScript))
                } else {
                    assertTrue("Russian audioScript must contain Cyrillic in ${item.id}", cyrillicRegex.containsMatchIn(item.audioScript))
                }
            }

            // 4. Curriculum lessons & linked grammarIds must belong strictly to `lang`
            val lessons = CurriculumCatalog.getLessonsForLanguage(lang)
            lessons.forEach { lesson ->
                assertEquals("Lesson ${lesson.id} has mismatched language", lang, lesson.language)
                assertTrue("Lesson ${lesson.id} leaked into $lang", lesson.id.startsWith(prefix))
                lesson.grammarRuleId?.let { gid ->
                    assertTrue("Lesson ${lesson.id} links foreign grammarRuleId $gid", gid.startsWith(prefix))
                }
                lesson.videoLessonId?.let { vid ->
                    assertTrue("Lesson ${lesson.id} links foreign videoLessonId $vid", vid.startsWith(prefix))
                }
            }
        }
    }

    @Test
    fun ewaMovieSceneCatalog_matcher_and_7StepBuilder_arePureAndStrict() {
        val cyrillicRegex = Regex("[А-Яа-яЁё]")
        LearningLanguage.entries.forEach { lang ->
            val scenes = com.example.data.content.MovieSceneCatalog.scenesForLanguage(lang)
            assertEquals("Expected 10 EWA movie scenes for $lang", 10, scenes.size)
            assertEquals("Scene IDs must be unique for $lang", scenes.size, scenes.map { it.id }.distinct().size)

            CefrLevel.entries.forEach { level ->
                assertTrue("Missing EWA scene for $lang $level", scenes.any { it.cefrLevel == level })
            }

            scenes.forEach { sc ->
                assertEquals("Scene language mismatch for ${sc.id}", lang, sc.language)
                assertTrue("Scene ${sc.id} must have valid clip range", sc.endSec > sc.startSec)
                assertTrue("Scene ${sc.id} must have >= 3 subtitle cues", sc.cues.size >= 3)
                assertTrue("Scene ${sc.id} must have Azerbaijani situation note", sc.situationNoteAz.isNotBlank())
                assertTrue("Scene ${sc.id} must have valid comprehension answer", sc.comprehensionCorrect in sc.comprehensionOptions)

                sc.cues.forEach { cue ->
                    assertTrue("Cue text blank in ${sc.id}", cue.text.isNotBlank())
                    assertTrue("Cue AZ translation blank in ${sc.id}", cue.translationAz.isNotBlank())
                    if (lang != LearningLanguage.RU) {
                        assertTrue("Non-RU scene ${sc.id} leaked Cyrillic: ${cue.text}", !cyrillicRegex.containsMatchIn(cue.text))
                    } else {
                        assertTrue("RU scene ${sc.id} missing Cyrillic: ${cue.text}", cyrillicRegex.containsMatchIn(cue.text))
                    }
                }

                // Verify all 7 automatic post-scene tasks build cleanly
                val bundle = com.example.domain.EwaSceneExerciseBuilder.buildForScene(sc)
                assertTrue("Step 1 options invalid for ${sc.id}", bundle.step1ListenExpression.correctOption in bundle.step1ListenExpression.options)
                assertTrue("Step 2 blank invalid for ${sc.id}", bundle.step2FillBlank.correctOption in bundle.step2FillBlank.options)
                assertTrue("Step 3 translation invalid for ${sc.id}", bundle.step3Translation.correctOption in bundle.step3Translation.options)
                assertTrue("Step 4 sentence tokens empty for ${sc.id}", bundle.step4BuildSentence.orderedTokens.size >= 2)
                assertTrue("Step 5 comprehension invalid for ${sc.id}", bundle.step5Comprehension.correctOption in bundle.step5Comprehension.options)
                assertTrue("Step 6 repeat line blank for ${sc.id}", bundle.step6RepeatLine.targetLine.isNotBlank())
                assertTrue("Step 7 continuation prompt blank for ${sc.id}", bundle.step7ContinueDialogue.characterLine.isNotBlank())
            }

            // Strict spoken word matching + anti-repeat rotation check
            val chapters = CurriculumCatalog.getChaptersForLanguage(lang)
            val a1Ch1 = chapters.first { it.id == "${lang.code}_a1_ch1" }
            val a1Ch1Matches = com.example.domain.EwaSceneMatcher.matchScenesForChapter(a1Ch1)
            assertTrue("A1 Chapter 1 (${a1Ch1.id}) MUST match at least 1 EWA scene!", a1Ch1Matches.isNotEmpty())
            val a1Ch1WatchedHistory = a1Ch1Matches.map {
                com.example.data.local.SceneWatchEntity(
                    id = "${lang.code}_${it.scene.id}",
                    sceneId = it.scene.id,
                    language = lang.code,
                    chapterId = a1Ch1.id,
                    watchCount = 5,
                    tasksCompleted = true,
                    lastWatchedAtMs = 1_700_000_000_000L
                )
            }
            val a1Ch1AfterWatching = com.example.domain.EwaSceneMatcher.matchScenesForChapter(a1Ch1, a1Ch1WatchedHistory)
            assertTrue(
                "Watched scenes in ${a1Ch1.id} must NEVER disappear after watching!",
                a1Ch1AfterWatching.isNotEmpty()
            )

            var matchedChapters = 0
            var matchedA1 = 0
            val unmatchedA1 = mutableListOf<String>()
            var multiMatchChapter: com.example.data.content.CurriculumChapter? = null
            var multiMatches: List<com.example.domain.MatchedSceneResult> = emptyList()

            chapters.forEach { ch ->
                val matches = com.example.domain.EwaSceneMatcher.matchScenesForChapter(ch)
                if (matches.isNotEmpty()) {
                    matchedChapters++
                    if (ch.cefrLevel == CefrLevel.A1) matchedA1++
                    matches.forEach { m ->
                        assertEquals("EWA matcher returned foreign scene for ${ch.id}", lang, m.scene.language)
                        assertTrue("EWA matcher must never return scene with 0 spoken target words for ${ch.id}", m.matchedWords.isNotEmpty())
                    }
                    if (matches.size >= 2 && multiMatchChapter == null) {
                        multiMatchChapter = ch
                        multiMatches = matches
                    }
                } else if (ch.cefrLevel == CefrLevel.A1) {
                    unmatchedA1.add("${ch.id}(${ch.topic}):${ch.allTargetWords().take(5).joinToString(",")}")
                }
            }
            println("EWA_COVERAGE lang=${lang.code} total=$matchedChapters/${chapters.size} a1=$matchedA1/40 unmatchedA1=${unmatchedA1.take(10)}")
            assertTrue("Expected >= 15 matched chapters for $lang, got $matchedChapters", matchedChapters >= 15)

            // Verify anti-repeat rotation puts unwatched alternative ahead of already-watched top scene
            val ch = multiMatchChapter
            if (ch != null && multiMatches.size >= 2) {
                val firstId = multiMatches.first().scene.id
                val history = listOf(
                    com.example.data.local.SceneWatchEntity(
                        id = "${lang.code}_$firstId",
                        sceneId = firstId,
                        language = lang.code,
                        chapterId = ch.id,
                        watchCount = 2,
                        tasksCompleted = true,
                        lastWatchedAtMs = 1_700_000_000_000L
                    )
                )
                val rotated = com.example.domain.EwaSceneMatcher.matchScenesForChapter(ch, history)
                assertTrue(
                    "Anti-repeat rotation should surface an unwatched alternative ahead of already-watched $firstId",
                    rotated.first().scene.id != firstId
                )
            }
        }
    }

    @Test
    fun curriculumCatalog_handlesBothUncompressedApkTsvAndGzippedStreams() {
        val assetsRoot = listOf(
            java.io.File("src/main/assets"),
            java.io.File("app/src/main/assets")
        ).first { it.exists() }

        LearningLanguage.entries.forEach { lang ->
            val gzFile = java.io.File(assetsRoot, "curriculum/${lang.code}_curriculum.tsv.gz")
            assertTrue("Missing curriculum asset for $lang", gzFile.exists())

            // Simulate AAPT2-decompressed plain .tsv stream inside Android APK
            val plainBytes = java.util.zip.GZIPInputStream(gzFile.inputStream().buffered()).use { it.readBytes() }
            val fromPlain = CurriculumCatalog.parseChaptersFromReader(
                lang,
                CurriculumCatalog.openBufferedReaderForStream(java.io.ByteArrayInputStream(plainBytes))
            )
            assertEquals("Expected 175 chapters from uncompressed APK .tsv for $lang", 175, fromPlain.size)
            assertEquals("Expected 40 A1 chapters from uncompressed APK .tsv for $lang", 40, fromPlain.count { it.cefrLevel == CefrLevel.A1 })

            // Simulate raw gzipped .tsv.gz stream
            val fromGz = CurriculumCatalog.parseChaptersFromReader(
                lang,
                CurriculumCatalog.openBufferedReaderForStream(gzFile.inputStream())
            )
            assertEquals("Expected 175 chapters from gzipped .tsv.gz for $lang", 175, fromGz.size)
        }
    }

    @Test
    fun uiLocalizer_coversTopicsModesCefrAndLeaguesAcrossAllEightLanguages() {
        val allLanguages = UiLanguage.entries
        assertEquals(8, allLanguages.size)

        val azLabels = com.example.i18n.UiLocalizer.labels(UiLanguage.AZ)
        allLanguages.forEach { ui ->
            val l = com.example.i18n.UiLocalizer.labels(ui)
            assertTrue("alphabet blank for $ui", l.alphabet.isNotBlank())
            assertTrue("pickGame blank for $ui", l.pickGame.isNotBlank())
            assertTrue("lessonModes blank for $ui", l.lessonModes.isNotBlank())
            assertTrue("aiDialogue blank for $ui", l.aiDialogue.isNotBlank())
            assertTrue("chapterTest blank for $ui", l.chapterTest.isNotBlank())
            assertTrue("courses blank for $ui", l.courses.isNotBlank())
            assertTrue("offlineNoneDownloaded blank for $ui", l.offlineNoneDownloaded.isNotBlank())

            if (ui != UiLanguage.AZ) {
                if (ui != UiLanguage.TR) {
                    assertTrue("pickGame should not stay AZ for $ui", l.pickGame != azLabels.pickGame)
                }
                assertTrue("chapterTest should not stay AZ for $ui", l.chapterTest != azLabels.chapterTest)
            }

            com.example.ui.screens.TopicCatalogMeta.topics.forEach { topic ->
                val title = topic.title(ui)
                assertTrue("topic title blank for ${topic.dbTopic} / $ui", title.isNotBlank())
                if (ui != UiLanguage.AZ) {
                    assertTrue(
                        "topic ${topic.dbTopic} should not stay AZ for $ui",
                        title != topic.title(UiLanguage.AZ)
                    )
                }
            }

            com.example.ui.screens.TopicGameMode.entries.forEach { mode ->
                val modeTitle = mode.title(ui)
                assertTrue("mode title blank for ${mode.id} / $ui", modeTitle.isNotBlank())
                if (ui != UiLanguage.AZ && mode.id != "video_scene" && !(ui == UiLanguage.TR && mode.id in setOf("listen_select", "complete_word", "listen_write"))) {
                    assertTrue(
                        "mode ${mode.id} should differ from AZ for $ui (got '$modeTitle')",
                        modeTitle != mode.title(UiLanguage.AZ)
                    )
                }
            }

            CefrLevel.entries.forEach { lvl ->
                assertTrue(
                    "cefr title blank for ${lvl.code} / $ui",
                    com.example.i18n.UiLocalizer.cefrTitle(lvl.code, ui).isNotBlank()
                )
            }

            listOf("bronze", "silver", "gold", "diamond").forEach { tier ->
                assertTrue(
                    "league title blank for $tier / $ui",
                    com.example.i18n.UiLocalizer.leagueTitle(tier, ui).isNotBlank()
                )
            }

            val prompt = com.example.i18n.UiLocalizer.promptListenSelect(ui)
            assertTrue("listen prompt blank for $ui", prompt.isNotBlank())
            if (ui != UiLanguage.AZ) {
                assertTrue("listen prompt should not stay AZ for $ui", prompt != com.example.i18n.UiLocalizer.promptListenSelect(UiLanguage.AZ))
            }
        }
    }
}
