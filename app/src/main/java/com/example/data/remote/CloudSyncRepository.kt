package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.core.isFirebaseConfigured
import com.example.data.local.BulbulDao
import com.example.data.local.LanguageProgressEntity
import com.example.data.local.LocalAppPrefs
import com.example.data.local.MemoryRecordEntity
import com.example.data.local.MistakeEntity
import com.example.data.local.PendingSyncEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudSyncRepository(context: Context) {
    private val appContext = context.applicationContext
    private val firebaseReady: Boolean get() = isFirebaseConfigured(appContext)
    private val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
    }
    private val auth get() = if (firebaseReady) runCatching { Firebase.auth }.getOrNull() else null

    private fun requireUserId(): String {
        return auth?.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Google Sign-In required before accessing Firestore.")
    }

    fun observeUserProfile(uid: String): Flow<CloudUserProfile?> = flow {
        if (uid.isBlank() || auth?.currentUser?.uid != uid) {
            emit(null)
            return@flow
        }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth?.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllLanguageProgress(uid: String): Flow<List<CloudLanguageProgress>> = flow {
        if (uid.isBlank() || auth?.currentUser?.uid != uid) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/languageProgress"
        emitAll(
            db.collection("users").document(uid).collection("languageProgress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudLanguageProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth?.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeLeaderboard(weekly: Boolean, limitCount: Long = 50L): Flow<List<CloudLeaderboardEntry>> = flow {
        val currentUid = auth?.currentUser?.uid
        if (currentUid.isNullOrBlank()) {
            emit(emptyList())
            return@flow
        }
        val orderField = if (weekly) "weeklyXp" else "monthlyXp"
        val path = "leaderboardEntries"
        emitAll(
            db.collection(path)
                .orderBy(orderField, Query.Direction.DESCENDING)
                .limit(limitCount)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudLeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth?.currentUser?.uid == currentUid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAdminModules(): Flow<List<AdminModuleDoc>> = flow {
        val currentUid = auth?.currentUser?.uid ?: return@flow
        val path = "adminModules"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AdminModuleDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { !it.deleted }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth?.currentUser?.uid == currentUid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAdminVocab(): Flow<List<AdminVocabDoc>> = flow {
        val currentUid = auth?.currentUser?.uid ?: return@flow
        val path = "adminVocab"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AdminVocabDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { !it.deleted }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth?.currentUser?.uid == currentUid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAdminVideos(): Flow<List<AdminVideoDoc>> = flow {
        val currentUid = auth?.currentUser?.uid ?: return@flow
        val path = "adminVideos"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AdminVideoDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { !it.deleted }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth?.currentUser?.uid == currentUid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    /**
     * Migrates local guest progress losslessly into Firestore on Google Sign-In or merges
     * existing cloud data with local increments without overwriting createdAt.
     */
    suspend fun migrateGuestAndSyncProfile(
        prefs: LocalAppPrefs,
        localProgress: List<LanguageProgressEntity>,
        memoryRecords: List<MemoryRecordEntity>,
        mistakes: List<MistakeEntity>
    ): Result<CloudUserProfile?> {
        var docPath = "users/${auth?.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val user = auth?.currentUser
                ?: return Result.failure(IllegalStateException("User signed out during profile sync."))
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            val existingSnap = userRef.get().await()

            val displayName = prefs.displayName
                .takeIf { it.isNotBlank() && it != "Qonaq" }
                ?: user.displayName?.takeIf { it.isNotBlank() }
                ?: "Learner"

            val resolvedProfile: CloudUserProfile
            if (!existingSnap.exists()) {
                val created = CloudUserProfile(
                    userId = uid,
                    displayName = displayName.take(60),
                    email = user.email,
                    avatarThumbBase64 = prefs.avatarThumbBase64.takeIf { it.isNotBlank() },
                    uiLanguage = prefs.uiLanguage,
                    activeLearningLang = prefs.activeLearningLang,
                    learningGoal = prefs.learningGoal,
                    dailyGoalMinutes = prefs.dailyGoalMinutes,
                    totalXp = prefs.totalXp,
                    weeklyXp = prefs.weeklyXp,
                    monthlyXp = prefs.monthlyXp,
                    streak = prefs.streak,
                    streakFreezes = prefs.streakFreezes,
                    lastStudyDate = prefs.lastStudyDate,
                    badges = prefs.badgesCsv.split(",").filter { it.isNotBlank() }
                )
                userRef.set(created.toCreateMap()).await()
                resolvedProfile = created
            } else {
                val cloud = existingSnap.toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                val mergedTotal = maxOf(cloud?.totalXp ?: 0, prefs.totalXp)
                val mergedWeekly = maxOf(cloud?.weeklyXp ?: 0, prefs.weeklyXp)
                val mergedMonthly = maxOf(cloud?.monthlyXp ?: 0, prefs.monthlyXp)
                val mergedStreak = maxOf(cloud?.streak ?: 0, prefs.streak)
                val mergedFreezes = maxOf(cloud?.streakFreezes ?: 1, prefs.streakFreezes)
                val mergedBadges = ((cloud?.badges ?: emptyList()) + prefs.badgesCsv.split(",").filter { it.isNotBlank() }).distinct().take(100)
                val mergedAvatar = prefs.avatarThumbBase64.takeIf { it.isNotBlank() } ?: cloud?.avatarThumbBase64
                val mergedName = cloud?.displayName?.takeIf { it.isNotBlank() } ?: displayName

                val updates = mutableMapOf<String, Any>(
                    "displayName" to mergedName.take(60),
                    "uiLanguage" to (cloud?.uiLanguage ?: prefs.uiLanguage),
                    "activeLearningLang" to (cloud?.activeLearningLang ?: prefs.activeLearningLang),
                    "learningGoal" to (cloud?.learningGoal ?: prefs.learningGoal),
                    "dailyGoalMinutes" to (cloud?.dailyGoalMinutes ?: prefs.dailyGoalMinutes).coerceIn(5, 180),
                    "totalXp" to mergedTotal,
                    "weeklyXp" to mergedWeekly,
                    "monthlyXp" to mergedMonthly,
                    "streak" to mergedStreak,
                    "streakFreezes" to mergedFreezes,
                    "badges" to mergedBadges,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                user.email?.let { updates["email"] = it.take(160) }
                if (!mergedAvatar.isNullOrBlank() && mergedAvatar.length <= 120000) {
                    updates["avatarThumbBase64"] = mergedAvatar
                }
                if (prefs.lastStudyDate.isNotBlank()) updates["lastStudyDate"] = prefs.lastStudyDate
                userRef.update(updates).await()

                resolvedProfile = CloudUserProfile(
                    userId = uid,
                    displayName = mergedName,
                    email = user.email,
                    avatarThumbBase64 = mergedAvatar,
                    uiLanguage = updates["uiLanguage"] as String,
                    activeLearningLang = updates["activeLearningLang"] as String,
                    learningGoal = updates["learningGoal"] as String,
                    dailyGoalMinutes = updates["dailyGoalMinutes"] as Int,
                    totalXp = mergedTotal,
                    weeklyXp = mergedWeekly,
                    monthlyXp = mergedMonthly,
                    streak = mergedStreak,
                    streakFreezes = mergedFreezes,
                    lastStudyDate = prefs.lastStudyDate,
                    badges = mergedBadges
                )
            }

            // Sync each local language progress
            localProgress.forEach { lp ->
                syncLanguageProgress(lp)
            }

            // Sync top memory records
            memoryRecords.take(200).forEach { rec ->
                syncMemoryRecord(rec)
            }

            // Sync open mistakes
            mistakes.take(100).forEach { m ->
                syncMistake(m)
            }

            // Ensure leaderboard entry is created/updated
            upsertLeaderboard(
                displayName = resolvedProfile.displayName,
                avatarThumbBase64 = resolvedProfile.avatarThumbBase64,
                activeLanguage = resolvedProfile.activeLearningLang,
                weeklyXp = resolvedProfile.weeklyXp,
                monthlyXp = resolvedProfile.monthlyXp,
                totalXp = resolvedProfile.totalXp,
                streak = resolvedProfile.streak,
                rewardsClaimed = prefs.rewardsClaimedCsv.split(",").filter { it.isNotBlank() }
            )

            Result.success(resolvedProfile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncProfileOnly(prefs: LocalAppPrefs): Result<Unit> {
        var docPath = "users/${auth?.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val snap = ref.get().await()
            val safeName = prefs.displayName.take(60).ifBlank { auth?.currentUser?.displayName ?: "Learner" }
            if (!snap.exists()) {
                val created = CloudUserProfile(
                    userId = uid,
                    displayName = safeName,
                    email = auth?.currentUser?.email,
                    avatarThumbBase64 = prefs.avatarThumbBase64.takeIf { it.isNotBlank() },
                    uiLanguage = prefs.uiLanguage,
                    activeLearningLang = prefs.activeLearningLang,
                    learningGoal = prefs.learningGoal,
                    dailyGoalMinutes = prefs.dailyGoalMinutes,
                    totalXp = prefs.totalXp,
                    weeklyXp = prefs.weeklyXp,
                    monthlyXp = prefs.monthlyXp,
                    streak = prefs.streak,
                    streakFreezes = prefs.streakFreezes,
                    lastStudyDate = prefs.lastStudyDate,
                    badges = prefs.badgesCsv.split(",").filter { it.isNotBlank() }
                )
                ref.set(created.toCreateMap()).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "displayName" to safeName,
                    "uiLanguage" to prefs.uiLanguage,
                    "activeLearningLang" to prefs.activeLearningLang,
                    "learningGoal" to prefs.learningGoal.take(80),
                    "dailyGoalMinutes" to prefs.dailyGoalMinutes.coerceIn(5, 180),
                    "totalXp" to prefs.totalXp.coerceIn(0, 10_000_000),
                    "weeklyXp" to prefs.weeklyXp.coerceIn(0, 1_000_000),
                    "monthlyXp" to prefs.monthlyXp.coerceIn(0, 5_000_000),
                    "streak" to prefs.streak.coerceIn(0, 10_000),
                    "streakFreezes" to prefs.streakFreezes.coerceIn(0, 100),
                    "lastStudyDate" to prefs.lastStudyDate.take(32),
                    "badges" to prefs.badgesCsv.split(",").filter { it.isNotBlank() }.take(100),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (prefs.avatarThumbBase64.isNotBlank() && prefs.avatarThumbBase64.length <= 120000) {
                    updates["avatarThumbBase64"] = prefs.avatarThumbBase64
                }
                ref.update(updates).await()
            }

            upsertLeaderboard(
                displayName = safeName,
                avatarThumbBase64 = prefs.avatarThumbBase64.takeIf { it.isNotBlank() },
                activeLanguage = prefs.activeLearningLang,
                weeklyXp = prefs.weeklyXp,
                monthlyXp = prefs.monthlyXp,
                totalXp = prefs.totalXp,
                streak = prefs.streak,
                rewardsClaimed = prefs.rewardsClaimedCsv.split(",").filter { it.isNotBlank() }
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncLanguageProgress(lp: LanguageProgressEntity): Result<Unit> {
        var docPath = "users/${auth?.currentUser?.uid ?: "unauthenticated"}/languageProgress/${lp.language}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
                .collection("languageProgress").document(lp.language)
            docPath = ref.path
            val existing = ref.get().await()
            val completedList = lp.completedLessonIdsCsv.split(",").filter { it.isNotBlank() }.distinct().take(500)
            val passedList = lp.passedExamLevelsCsv.split(",").filter { it.isNotBlank() }.distinct().take(6)

            if (!existing.exists()) {
                val created = CloudLanguageProgress(
                    userId = uid,
                    language = lp.language,
                    currentLevel = lp.currentLevel,
                    highestUnlockedIndex = lp.highestUnlockedIndex.coerceIn(0, 5),
                    placementCompleted = lp.placementCompleted,
                    completedLessonIds = completedList,
                    passedExamLevels = passedList,
                    lastExamScore = lp.lastExamScore.coerceIn(0, 100),
                    xp = lp.xp,
                    wordsLearned = lp.wordsLearned
                )
                ref.set(created.toCreateMap()).await()
            } else {
                val existingCloud = existing.toObject(CloudLanguageProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                val mergedCompleted = ((existingCloud?.completedLessonIds ?: emptyList()) + completedList).distinct().take(500)
                val mergedPassed = ((existingCloud?.passedExamLevels ?: emptyList()) + passedList).distinct().take(6)
                val updates = mapOf<String, Any>(
                    "currentLevel" to lp.currentLevel,
                    "highestUnlockedIndex" to lp.highestUnlockedIndex.coerceIn(0, 5),
                    "placementCompleted" to (lp.placementCompleted || (existingCloud?.placementCompleted == true)),
                    "completedLessonIds" to mergedCompleted,
                    "passedExamLevels" to mergedPassed,
                    "lastExamScore" to lp.lastExamScore.coerceIn(0, 100),
                    "xp" to maxOf(existingCloud?.xp ?: 0, lp.xp),
                    "wordsLearned" to maxOf(existingCloud?.wordsLearned ?: 0, lp.wordsLearned),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncMemoryRecord(rec: MemoryRecordEntity): Result<Unit> {
        val safeId = rec.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        var docPath = "users/${auth?.currentUser?.uid ?: "unauthenticated"}/memoryRecords/$safeId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("memoryRecords").document(safeId)
            docPath = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "language" to rec.language,
                    "itemId" to rec.itemId.take(128),
                    "itemType" to (if (rec.itemType == "grammar") "grammar" else "word"),
                    "strength" to rec.strength.coerceIn(0, 100),
                    "correctCount" to rec.correctCount.coerceAtLeast(0),
                    "wrongCount" to rec.wrongCount.coerceAtLeast(0),
                    "streak" to rec.streak.coerceAtLeast(0),
                    "avgResponseMs" to rec.avgResponseMs.coerceAtLeast(0L),
                    "nextReviewAtMs" to rec.nextReviewAtMs.coerceAtLeast(0L),
                    "lastReviewedAtMs" to rec.lastReviewedAtMs.coerceAtLeast(0L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            } else {
                val updates = mapOf(
                    "strength" to rec.strength.coerceIn(0, 100),
                    "correctCount" to rec.correctCount.coerceAtLeast(0),
                    "wrongCount" to rec.wrongCount.coerceAtLeast(0),
                    "streak" to rec.streak.coerceAtLeast(0),
                    "avgResponseMs" to rec.avgResponseMs.coerceAtLeast(0L),
                    "nextReviewAtMs" to rec.nextReviewAtMs.coerceAtLeast(0L),
                    "lastReviewedAtMs" to rec.lastReviewedAtMs.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncMistake(m: MistakeEntity): Result<Unit> {
        val safeId = m.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        var docPath = "users/${auth?.currentUser?.uid ?: "unauthenticated"}/mistakes/$safeId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("mistakes").document(safeId)
            docPath = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "language" to m.language,
                    "itemId" to m.itemId.take(128),
                    "questionText" to m.questionText.take(400).ifBlank { "Question" },
                    "userAnswer" to m.userAnswer.take(200),
                    "correctAnswer" to m.correctAnswer.take(200).ifBlank { "Answer" },
                    "explanation" to m.explanation.take(600),
                    "resolved" to m.resolved,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            } else {
                ref.update(
                    mapOf(
                        "userAnswer" to m.userAnswer.take(200),
                        "resolved" to m.resolved,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertLeaderboard(
        displayName: String,
        avatarThumbBase64: String?,
        activeLanguage: String,
        weeklyXp: Int,
        monthlyXp: Int,
        totalXp: Int,
        streak: Int,
        rewardsClaimed: List<String>
    ): Result<Unit> {
        var docPath = "leaderboardEntries/${auth?.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("leaderboardEntries").document(uid)
            docPath = ref.path
            val snap = ref.get().await()
            val tier = LeagueTier.forXp(weeklyXp).code
            val weekKey = PeriodKeys.currentWeekKey()
            val monthKey = PeriodKeys.currentMonthKey()
            if (!snap.exists()) {
                val entry = CloudLeaderboardEntry(
                    userId = uid,
                    displayName = displayName.take(60).ifBlank { "Learner" },
                    avatarThumbBase64 = avatarThumbBase64,
                    activeLanguage = activeLanguage,
                    weeklyXp = weeklyXp,
                    monthlyXp = monthlyXp,
                    totalXp = totalXp,
                    streak = streak,
                    leagueTier = tier,
                    weekKey = weekKey,
                    monthKey = monthKey,
                    rewardsClaimed = rewardsClaimed.take(50)
                )
                ref.set(entry.toCreateMap()).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "displayName" to displayName.take(60).ifBlank { "Learner" },
                    "activeLanguage" to activeLanguage,
                    "weeklyXp" to weeklyXp.coerceIn(0, 1_000_000),
                    "monthlyXp" to monthlyXp.coerceIn(0, 5_000_000),
                    "totalXp" to totalXp.coerceIn(0, 10_000_000),
                    "streak" to streak.coerceIn(0, 10_000),
                    "leagueTier" to tier,
                    "weekKey" to weekKey,
                    "monthKey" to monthKey,
                    "rewardsClaimed" to rewardsClaimed.take(50),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!avatarThumbBase64.isNullOrBlank() && avatarThumbBase64.length <= 120000) {
                    updates["avatarThumbBase64"] = avatarThumbBase64
                }
                ref.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun flushPendingQueue(dao: BulbulDao, prefs: LocalAppPrefs): Int {
        if (auth?.currentUser == null) return 0
        val events = dao.getPendingSyncOnce()
        if (events.isEmpty()) return 0
        val doneIds = mutableListOf<Long>()
        for (ev in events) {
            val ok = when (ev.eventType) {
                "profile" -> syncProfileOnly(prefs).isSuccess
                "lang_progress" -> dao.getLanguageProgress(ev.targetId)?.let { syncLanguageProgress(it).isSuccess } ?: true
                "memory" -> dao.getMemoryRecord(ev.targetId)?.let { syncMemoryRecord(it).isSuccess } ?: true
                "mistake" -> true // Synced via open mistakes
                else -> true
            }
            if (ok) doneIds.add(ev.id)
        }
        if (doneIds.isNotEmpty()) {
            dao.deleteSyncEvents(doneIds)
        }
        return doneIds.size
    }

    // --- Admin CRUD ---
    suspend fun saveAdminModule(doc: AdminModuleDoc): Result<Unit> {
        val safeId = doc.moduleId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        var docPath = "adminModules/$safeId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("adminModules").document(safeId)
            docPath = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "moduleId" to safeId,
                    "language" to doc.language,
                    "cefrLevel" to doc.cefrLevel,
                    "category" to doc.category.take(40).ifBlank { "unit" },
                    "titleAz" to doc.titleAz.take(120).ifBlank { safeId },
                    "titleEn" to doc.titleEn.take(120).ifBlank { doc.titleAz.take(120).ifBlank { safeId } },
                    "titleRu" to doc.titleRu.take(120),
                    "titleDe" to doc.titleDe.take(120),
                    "description" to doc.description.take(400),
                    "version" to doc.version.coerceIn(1, 100000),
                    "deleted" to false,
                    "updatedBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            } else {
                val payload = mapOf(
                    "language" to doc.language,
                    "cefrLevel" to doc.cefrLevel,
                    "category" to doc.category.take(40).ifBlank { "unit" },
                    "titleAz" to doc.titleAz.take(120).ifBlank { safeId },
                    "titleEn" to doc.titleEn.take(120).ifBlank { doc.titleAz.take(120).ifBlank { safeId } },
                    "titleRu" to doc.titleRu.take(120),
                    "titleDe" to doc.titleDe.take(120),
                    "description" to doc.description.take(400),
                    "version" to (doc.version + 1).coerceIn(1, 100000),
                    "deleted" to false,
                    "updatedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAdminModule(moduleId: String): Result<Unit> {
        val docPath = "adminModules/$moduleId"
        return try {
            requireUserId()
            db.collection("adminModules").document(moduleId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveAdminVocab(doc: AdminVocabDoc): Result<Unit> {
        val safeId = doc.wordId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        var docPath = "adminVocab/$safeId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("adminVocab").document(safeId)
            docPath = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "wordId" to safeId,
                    "language" to doc.language,
                    "cefrLevel" to doc.cefrLevel,
                    "topic" to doc.topic.take(60),
                    "word" to doc.word.take(120).ifBlank { safeId },
                    "ipa" to doc.ipa.take(120),
                    "partOfSpeech" to doc.partOfSpeech.take(40),
                    "translationAz" to doc.translationAz.take(200).ifBlank { doc.word.take(200) },
                    "translationEn" to doc.translationEn.take(200),
                    "translationRu" to doc.translationRu.take(200),
                    "translationDe" to doc.translationDe.take(200),
                    "exampleSentence" to doc.exampleSentence.take(400),
                    "exampleTranslationAz" to doc.exampleTranslationAz.take(400),
                    "synonyms" to doc.synonyms.take(200),
                    "antonyms" to doc.antonyms.take(200),
                    "usageNote" to doc.usageNote.take(400),
                    "deleted" to false,
                    "updatedBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            } else {
                val payload = mapOf(
                    "language" to doc.language,
                    "cefrLevel" to doc.cefrLevel,
                    "topic" to doc.topic.take(60),
                    "word" to doc.word.take(120).ifBlank { safeId },
                    "ipa" to doc.ipa.take(120),
                    "partOfSpeech" to doc.partOfSpeech.take(40),
                    "translationAz" to doc.translationAz.take(200).ifBlank { doc.word.take(200) },
                    "translationEn" to doc.translationEn.take(200),
                    "translationRu" to doc.translationRu.take(200),
                    "translationDe" to doc.translationDe.take(200),
                    "exampleSentence" to doc.exampleSentence.take(400),
                    "exampleTranslationAz" to doc.exampleTranslationAz.take(400),
                    "synonyms" to doc.synonyms.take(200),
                    "antonyms" to doc.antonyms.take(200),
                    "usageNote" to doc.usageNote.take(400),
                    "deleted" to false,
                    "updatedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAdminVocab(wordId: String): Result<Unit> {
        val docPath = "adminVocab/$wordId"
        return try {
            requireUserId()
            db.collection("adminVocab").document(wordId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveAdminVideo(doc: AdminVideoDoc): Result<Unit> {
        val safeId = doc.videoId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        var docPath = "adminVideos/$safeId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("adminVideos").document(safeId)
            docPath = ref.path
            val snap = ref.get().await()
            val cleanYoutubeId = doc.youtubeId.trim().take(32)
            if (cleanYoutubeId.isBlank()) {
                return Result.failure(IllegalArgumentException("YouTube Video ID boş ola bilməz."))
            }
            if (!snap.exists()) {
                val payload = mapOf(
                    "videoId" to safeId,
                    "language" to doc.language,
                    "cefrLevel" to doc.cefrLevel,
                    "topic" to doc.topic.take(60),
                    "title" to doc.title.take(160).ifBlank { safeId },
                    "youtubeId" to cleanYoutubeId,
                    "deleted" to false,
                    "updatedBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            } else {
                val payload = mapOf(
                    "language" to doc.language,
                    "cefrLevel" to doc.cefrLevel,
                    "topic" to doc.topic.take(60),
                    "title" to doc.title.take(160).ifBlank { safeId },
                    "youtubeId" to cleanYoutubeId,
                    "deleted" to false,
                    "updatedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAdminVideo(videoId: String): Result<Unit> {
        val docPath = "adminVideos/$videoId"
        return try {
            requireUserId()
            db.collection("adminVideos").document(videoId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAllUserCloudData(uid: String): Result<Unit> {
        var docPath = "users/$uid"
        return try {
            val authUid = requireUserId()
            require(authUid == uid) { "Authenticated user mismatch for deletion" }

            val userRef = db.collection("users").document(uid)
            val subcollections = listOf("languageProgress", "memoryRecords", "mistakes")
            for (sub in subcollections) {
                docPath = "users/$uid/$sub"
                val snap = userRef.collection(sub).get().await()
                val chunks = snap.documents.chunked(400)
                for (chunk in chunks) {
                    val batch = db.batch()
                    chunk.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }

            docPath = "leaderboardEntries/$uid"
            db.collection("leaderboardEntries").document(uid).delete().await()

            docPath = "users/$uid"
            userRef.delete().await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
