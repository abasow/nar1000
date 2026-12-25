package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BulbulDao {
    // --- Modules ---
    @Query("SELECT * FROM downloaded_modules ORDER BY language ASC, cefrLevel ASC, moduleId ASC")
    fun observeAllModules(): Flow<List<DownloadedModuleEntity>>

    @Query("SELECT * FROM downloaded_modules WHERE language = :lang ORDER BY cefrLevel ASC, moduleId ASC")
    fun observeModulesByLang(lang: String): Flow<List<DownloadedModuleEntity>>

    @Query("SELECT * FROM downloaded_modules WHERE moduleId = :moduleId")
    suspend fun getModule(moduleId: String): DownloadedModuleEntity?

    @Query("SELECT COUNT(*) FROM downloaded_modules")
    suspend fun countModules(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertModules(modules: List<DownloadedModuleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertModule(module: DownloadedModuleEntity)

    @Query("DELETE FROM downloaded_modules WHERE moduleId = :moduleId")
    suspend fun deleteModuleRow(moduleId: String)

    // --- Vocab ---
    @Query("SELECT COUNT(*) FROM vocab_entries WHERE language = :lang")
    fun observeVocabCount(lang: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM vocab_entries WHERE language = :lang")
    suspend fun countVocab(lang: String): Int

    @Query("SELECT COUNT(*) FROM vocab_entries WHERE language = :lang AND cefrLevel = :cefr")
    suspend fun countVocabByLevel(lang: String, cefr: String): Int

    @Query(
        """
        SELECT * FROM vocab_entries
        WHERE language = :lang
          AND (:cefr = 'ALL' OR cefrLevel = :cefr)
          AND (:topic = 'ALL' OR topic = :topic)
          AND (:letterUpper = 'ALL' OR word LIKE :letterUpper || '%' OR word LIKE :letterLower || '%')
          AND (:query = '' OR word LIKE '%' || :query || '%' OR translationAz LIKE '%' || :query || '%' OR translationEn LIKE '%' || :query || '%' OR translationRu LIKE '%' || :query || '%' OR translationDe LIKE '%' || :query || '%' OR ipa LIKE '%' || :query || '%')
        ORDER BY LOWER(word) ASC, word ASC
        LIMIT :limit OFFSET :offset
        """
    )
    fun searchVocabPaged(
        lang: String,
        cefr: String,
        topic: String,
        letterUpper: String,
        letterLower: String,
        query: String,
        limit: Int = 50,
        offset: Int = 0
    ): Flow<List<VocabEntity>>

    @Query(
        """
        SELECT COUNT(*) FROM vocab_entries
        WHERE language = :lang
          AND (:cefr = 'ALL' OR cefrLevel = :cefr)
          AND (:topic = 'ALL' OR topic = :topic)
          AND (:letterUpper = 'ALL' OR word LIKE :letterUpper || '%' OR word LIKE :letterLower || '%')
          AND (:query = '' OR word LIKE '%' || :query || '%' OR translationAz LIKE '%' || :query || '%' OR translationEn LIKE '%' || :query || '%' OR translationRu LIKE '%' || :query || '%' OR translationDe LIKE '%' || :query || '%' OR ipa LIKE '%' || :query || '%')
        """
    )
    fun countVocabFiltered(
        lang: String,
        cefr: String,
        topic: String,
        letterUpper: String,
        letterLower: String,
        query: String
    ): Flow<Int>

    @Query("SELECT * FROM vocab_entries WHERE language = :lang ORDER BY RANDOM() LIMIT :limit")
    suspend fun getRandomVocab(lang: String, limit: Int): List<VocabEntity>

    @Query(
        """
        SELECT * FROM vocab_entries
        WHERE language = :lang
          AND (:cefr = 'ALL' OR cefrLevel = :cefr)
          AND translationAz != ''
          AND LOWER(translationAz) != LOWER(translationEn)
        ORDER BY RANDOM()
        LIMIT :limit
        """
    )
    suspend fun getQuizVocabPool(lang: String, cefr: String, limit: Int): List<VocabEntity>

    @Query("SELECT * FROM vocab_entries WHERE language = :lang AND cefrLevel = :cefr ORDER BY RANDOM() LIMIT :limit")
    suspend fun getVocabByLevel(lang: String, cefr: String, limit: Int): List<VocabEntity>

    @Query("SELECT * FROM vocab_entries WHERE id IN (:ids)")
    suspend fun getVocabByIds(ids: List<String>): List<VocabEntity>

    @Query("SELECT * FROM vocab_entries WHERE language = :lang AND LOWER(word) = LOWER(:word) LIMIT 1")
    suspend fun findVocabExact(lang: String, word: String): VocabEntity?

    @Query(
        """
        SELECT topic, cefrLevel, COUNT(*) AS wordCount
        FROM vocab_entries
        WHERE language = :lang
        GROUP BY topic, cefrLevel
        ORDER BY topic ASC, cefrLevel ASC
        """
    )
    fun observeTopicLevelCounts(lang: String): Flow<List<TopicLevelCount>>

    @Query(
        """
        SELECT cefrLevel, COUNT(*) AS wordCount
        FROM vocab_entries
        WHERE language = :lang
        GROUP BY cefrLevel
        """
    )
    fun observeLevelCounts(lang: String): Flow<List<CefrWordCount>>

    @Query(
        """
        SELECT * FROM vocab_entries
        WHERE language = :lang
          AND (:topic = 'ALL' OR topic = :topic)
          AND (:cefr = 'ALL' OR cefrLevel = :cefr)
          AND (:letterUpper = 'ALL' OR word LIKE :letterUpper || '%' OR word LIKE :letterLower || '%')
          AND translationAz != ''
        ORDER BY LOWER(word) ASC
        LIMIT :limit
        """
    )
    suspend fun getVocabForTopic(
        lang: String,
        topic: String,
        cefr: String,
        letterUpper: String = "ALL",
        letterLower: String = "ALL",
        limit: Int = 80
    ): List<VocabEntity>

    @Query(
        """
        SELECT * FROM vocab_entries
        WHERE language = :lang
          AND topic IN (:topics)
          AND (:cefr = 'ALL' OR cefrLevel = :cefr)
          AND (:letterUpper = 'ALL' OR word LIKE :letterUpper || '%' OR word LIKE :letterLower || '%')
          AND translationAz != ''
        ORDER BY LOWER(word) ASC
        LIMIT :limit
        """
    )
    suspend fun getVocabForTopics(
        lang: String,
        topics: List<String>,
        cefr: String,
        letterUpper: String = "ALL",
        letterLower: String = "ALL",
        limit: Int = 80
    ): List<VocabEntity>


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVocabBatch(items: List<VocabEntity>)

    @Query("DELETE FROM vocab_entries WHERE moduleId = :moduleId")
    suspend fun deleteVocabByModule(moduleId: String)

    @Query("DELETE FROM vocab_entries WHERE id = :wordId")
    suspend fun deleteVocabById(wordId: String)

    @Query("DELETE FROM vocab_entries WHERE moduleId LIKE '%_starter_%'")
    suspend fun deleteStarterVocab()

    @Query("DELETE FROM vocab_entries WHERE language = :lang AND moduleId != 'admin_custom'")
    suspend fun deleteNonAdminVocabByLanguage(lang: String)

    // --- Per-Language CEFR Progress ---
    @Query("SELECT * FROM language_progress")
    fun observeAllLanguageProgress(): Flow<List<LanguageProgressEntity>>

    @Query("SELECT * FROM language_progress WHERE language = :lang")
    fun observeLanguageProgress(lang: String): Flow<LanguageProgressEntity?>

    @Query("SELECT * FROM language_progress WHERE language = :lang")
    suspend fun getLanguageProgress(lang: String): LanguageProgressEntity?

    @Query("SELECT * FROM language_progress")
    suspend fun getAllLanguageProgressOnce(): List<LanguageProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLanguageProgress(progress: LanguageProgressEntity)

    // --- Memory Strength ---
    @Query("SELECT * FROM memory_records WHERE language = :lang ORDER BY strength ASC, lastReviewedAtMs DESC")
    fun observeMemoryRecords(lang: String): Flow<List<MemoryRecordEntity>>

    @Query("SELECT * FROM memory_records")
    suspend fun getAllMemoryRecordsOnce(): List<MemoryRecordEntity>

    @Query("SELECT * FROM memory_records WHERE id = :id")
    suspend fun getMemoryRecord(id: String): MemoryRecordEntity?

    @Query("SELECT * FROM memory_records WHERE language = :lang AND nextReviewAtMs <= :nowMs ORDER BY strength ASC, nextReviewAtMs ASC LIMIT :limit")
    suspend fun getDueMemoryRecords(lang: String, nowMs: Long, limit: Int): List<MemoryRecordEntity>

    @Query("SELECT * FROM memory_records WHERE language = :lang AND strength < 50 ORDER BY strength ASC LIMIT :limit")
    suspend fun getWeakMemoryRecords(lang: String, limit: Int): List<MemoryRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMemoryRecord(record: MemoryRecordEntity)

    @Query("UPDATE memory_records SET isFavorite = :favorite WHERE id = :id")
    suspend fun setMemoryFavorite(id: String, favorite: Boolean)

    @Query("UPDATE memory_records SET isDifficult = :difficult WHERE id = :id")
    suspend fun setMemoryDifficult(id: String, difficult: Boolean)

    // --- Per-Language Skill Stats ---
    @Query("SELECT * FROM skill_stats WHERE language = :lang ORDER BY skillKey ASC")
    fun observeSkillStats(lang: String): Flow<List<SkillStatEntity>>

    @Query("SELECT * FROM skill_stats WHERE id = :id")
    suspend fun getSkillStat(id: String): SkillStatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSkillStat(stat: SkillStatEntity)

    // --- Checkpoints & Final Exam Assessments ---
    @Query("SELECT * FROM assessment_results WHERE language = :lang ORDER BY completedAtMs DESC")
    fun observeAssessmentResults(lang: String): Flow<List<AssessmentResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAssessmentResult(result: AssessmentResultEntity)

    // --- Mistakes ---
    @Query("SELECT * FROM mistakes WHERE language = :lang AND resolved = 0 ORDER BY createdAtMs DESC")
    fun observeOpenMistakes(lang: String): Flow<List<MistakeEntity>>

    @Query("SELECT * FROM mistakes WHERE resolved = 0")
    suspend fun getAllOpenMistakesOnce(): List<MistakeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMistake(mistake: MistakeEntity)

    @Query("SELECT * FROM mistakes WHERE id = :id")
    suspend fun getMistake(id: String): MistakeEntity?

    @Query("UPDATE mistakes SET resolved = 1 WHERE id = :id")
    suspend fun resolveMistake(id: String)

    // --- Pending Offline Sync Queue ---
    @Query("SELECT * FROM pending_sync_events ORDER BY createdAtMs ASC")
    fun observePendingSync(): Flow<List<PendingSyncEntity>>

    @Query("SELECT * FROM pending_sync_events ORDER BY createdAtMs ASC")
    suspend fun getPendingSyncOnce(): List<PendingSyncEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueueSyncEvent(event: PendingSyncEntity)

    @Query("DELETE FROM pending_sync_events WHERE id IN (:ids)")
    suspend fun deleteSyncEvents(ids: List<Long>)

    @Query("DELETE FROM pending_sync_events")
    suspend fun clearAllSyncEvents()

    @Query("DELETE FROM language_progress")
    suspend fun clearLanguageProgress()

    @Query("DELETE FROM memory_records")
    suspend fun clearMemoryRecords()

    @Query("DELETE FROM mistakes")
    suspend fun clearMistakes()

    @Query("DELETE FROM skill_stats")
    suspend fun clearSkillStats()

    @Query("DELETE FROM assessment_results")
    suspend fun clearAssessmentResults()

    // --- EWA Movie/Series Scene Watch History (Anti-Repeat Rotation) ---
    @Query("SELECT * FROM scene_watch_history WHERE language = :lang ORDER BY lastWatchedAtMs DESC")
    fun observeSceneWatchHistory(lang: String): Flow<List<SceneWatchEntity>>

    @Query("SELECT * FROM scene_watch_history WHERE id = :id")
    suspend fun getSceneWatch(id: String): SceneWatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSceneWatch(watch: SceneWatchEntity)

    @Query("DELETE FROM scene_watch_history")
    suspend fun clearSceneWatchHistory()
}
