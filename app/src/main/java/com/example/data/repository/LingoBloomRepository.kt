package com.example.data.repository

import com.example.data.local.FlashcardProgressEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.LingoBloomDao
import com.example.data.local.ModuleQuizResultEntity
import com.example.data.local.StoryProgressEntity
import com.example.data.local.UserProfileEntity
import com.example.model.BackupFlashcardProgress
import com.example.model.BackupLessonProgress
import com.example.model.BackupModuleQuizResult
import com.example.model.BackupProfile
import com.example.model.BackupStoryProgress
import com.example.model.CurriculumCatalog
import com.example.model.LingoBloomBackup
import com.example.model.StoryCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import java.util.concurrent.TimeUnit

class LingoBloomRepository(
    private val dao: LingoBloomDao,
    private val onBulkDatabaseWrite: (suspend () -> Unit)? = null,
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val profileFlow: Flow<UserProfileEntity> = dao.observeProfile().map { entity ->
        entity ?: UserProfileEntity()
    }

    val lessonProgressFlow: Flow<Map<String, LessonProgressEntity>> =
        dao.observeAllLessonProgress().map { list ->
            list.associateBy { it.lessonId }
        }

    val flashcardProgressFlow: Flow<Map<String, FlashcardProgressEntity>> =
        dao.observeAllFlashcardProgress().map { list ->
            list.associateBy { it.cardId }
        }

    val storyProgressFlow: Flow<Map<String, StoryProgressEntity>> =
        dao.observeAllStoryProgress().map { list ->
            list.associateBy { it.storyId }
        }

    val moduleQuizResultsFlow: Flow<Map<String, ModuleQuizResultEntity>> =
        dao.observeAllModuleQuizResults().map { list ->
            list.associateBy { it.quizId }
        }

    suspend fun ensureInitialized() {
        val existingProfile = dao.getProfileOnce()
        if (existingProfile == null) {
            dao.upsertProfile(
                UserProfileEntity(
                    id = 1,
                    username = "",
                    hasCompletedUsernameSetup = false,
                    xp = 0,
                    streakDays = 0,
                    dailyGoalMinutes = 15,
                    todayMinutes = 0,
                    selectedCourseId = "en",
                    adsWatchedCount = 0,
                    lastActiveEpochDay = 0L,
                    coins = 0,
                    hearts = 5,
                    streakFreezes = 0,
                    isXpBoostActive = false,
                )
            )
        } else if (existingProfile.selectedCourseId == "es") {
            dao.upsertProfile(existingProfile.copy(selectedCourseId = "zh"))
        }

        if (dao.countLessonProgress() < CurriculumCatalog.lessons.size) {
            val existingLessonIds = dao.getExistingLessonIds().toHashSet()
            val lessonsToInsert = CurriculumCatalog.lessons.mapNotNull { lesson ->
                if (existingLessonIds.contains(lesson.id)) {
                    null
                } else {
                    LessonProgressEntity(
                        lessonId = lesson.id,
                        isUnlocked = lesson.isFreeByDefault,
                        isCompleted = false,
                    )
                }
            }
            if (lessonsToInsert.isNotEmpty()) {
                dao.upsertAllLessonProgress(lessonsToInsert)
            }
        }

        if (dao.countStoryProgress() < StoryCatalog.stories.size) {
            val existingStoryIds = dao.getExistingStoryIds().toHashSet()
            val storiesToInsert = StoryCatalog.stories.mapNotNull { story ->
                if (existingStoryIds.contains(story.id)) {
                    null
                } else {
                    StoryProgressEntity(
                        storyId = story.id,
                        isUnlocked = story.isFreeByDefault,
                        isCompleted = false,
                    )
                }
            }
            if (storiesToInsert.isNotEmpty()) {
                dao.upsertAllStoryProgress(storiesToInsert)
            }
        }
    }

    suspend fun getProfileOnce(): UserProfileEntity? = dao.getProfileOnce()

    suspend fun updateUsername(newUsername: String) {
        val clean = newUsername.trim().take(24).ifEmpty { "Pembelajar" }
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(
            current.copy(
                username = clean,
                hasCompletedUsernameSetup = true,
            )
        )
    }

    suspend fun markUsernameSetupCompleted() {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        if (!current.hasCompletedUsernameSetup) {
            dao.upsertProfile(current.copy(hasCompletedUsernameSetup = true))
        }
    }

    suspend fun selectCourse(courseId: String) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(current.copy(selectedCourseId = courseId))
    }

    suspend fun updateDailyGoal(minutes: Int) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(current.copy(dailyGoalMinutes = minutes.coerceIn(5, 60)))
    }

    suspend fun updatePreferences(
        username: String,
        learningGoalNote: String,
        dailyGoalMinutes: Int,
        ttsSpeedModeId: String,
        darkModeEnabled: Boolean,
        soundEffectsEnabled: Boolean,
        voicePitchStyleId: String,
        celebrationChimeStyleId: String,
        autoPlayCompletionVoice: Boolean,
    ) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        val cleanName = username.trim().take(24).ifEmpty { current.username }
        dao.upsertProfile(
            current.copy(
                username = cleanName,
                learningGoalNote = learningGoalNote.trim().take(80).ifEmpty { current.learningGoalNote },
                dailyGoalMinutes = dailyGoalMinutes.coerceIn(5, 60),
                ttsSpeedModeId = ttsSpeedModeId,
                darkModeEnabled = darkModeEnabled,
                soundEffectsEnabled = soundEffectsEnabled,
                voicePitchStyleId = voicePitchStyleId,
                celebrationChimeStyleId = celebrationChimeStyleId,
                autoPlayCompletionVoice = autoPlayCompletionVoice,
            )
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(current.copy(darkModeEnabled = enabled))
    }

    suspend fun setSoundEffects(enabled: Boolean) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(current.copy(soundEffectsEnabled = enabled))
    }

    suspend fun unlockLessonViaAd(lessonId: String) {
        val existing = dao.getLessonProgress(lessonId)
            ?: LessonProgressEntity(lessonId = lessonId, isUnlocked = true)
        dao.upsertLessonProgress(
            existing.copy(
                isUnlocked = true,
                unlockedViaAd = true,
            )
        )
        val profile = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(profile.copy(adsWatchedCount = profile.adsWatchedCount + 1))
    }

    suspend fun unlockStoryViaAd(storyId: String) {
        val existing = dao.getStoryProgress(storyId)
            ?: StoryProgressEntity(storyId = storyId, isUnlocked = true)
        dao.upsertStoryProgress(
            existing.copy(
                isUnlocked = true,
                unlockedViaAd = true,
            )
        )
        val profile = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(profile.copy(adsWatchedCount = profile.adsWatchedCount + 1))
    }

    suspend fun unlockStoryTranslationViaAd(storyId: String) {
        val defaultUnlocked = StoryCatalog.storyById(storyId)?.isFreeByDefault == true
        val existing = dao.getStoryProgress(storyId)
            ?: StoryProgressEntity(storyId = storyId, isUnlocked = defaultUnlocked)
        dao.upsertStoryProgress(
            existing.copy(
                isTranslationUnlocked = true,
            )
        )
        val profile = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(profile.copy(adsWatchedCount = profile.adsWatchedCount + 1))
    }

    suspend fun unlockStoryWithCoins(storyId: String, coinCost: Int): Boolean {
        val profile = dao.getProfileOnce() ?: UserProfileEntity()
        if (profile.coins < coinCost) return false
        val existing = dao.getStoryProgress(storyId)
            ?: StoryProgressEntity(storyId = storyId, isUnlocked = true)
        dao.upsertStoryProgress(existing.copy(isUnlocked = true))
        dao.upsertProfile(profile.copy(coins = (profile.coins - coinCost).coerceAtLeast(0)))
        return true
    }

    suspend fun recordStoryCompletion(storyId: String, baseXp: Int, minutesSpent: Int): Int {
        val now = System.currentTimeMillis()
        val todayEpochDay = TimeUnit.MILLISECONDS.toDays(now)
        val existing = dao.getStoryProgress(storyId)
            ?: StoryProgressEntity(storyId = storyId, isUnlocked = true)
        dao.upsertStoryProgress(
            existing.copy(
                isUnlocked = true,
                isCompleted = true,
                lastReadAtMs = now,
            )
        )
        val profile = dao.getProfileOnce() ?: UserProfileEntity()
        val finalXp = if (profile.isXpBoostActive) baseXp * 2 else baseXp
        val isNewDay = profile.lastActiveEpochDay != 0L && todayEpochDay > profile.lastActiveEpochDay
        val newTodayMinutes = if (isNewDay) minutesSpent else profile.todayMinutes + minutesSpent
        val storyCourseId = StoryCatalog.storyById(storyId)?.courseId ?: profile.selectedCourseId
        val issuedAt = resolveCertificateIssuedAt(
            existingIssuedAtMs = profile.certificateIssuedAtMs,
            courseId = storyCourseId,
            nowMs = now,
        )
        val newStreak = when {
            profile.lastActiveEpochDay == 0L || profile.streakDays == 0 -> 1
            todayEpochDay == profile.lastActiveEpochDay -> profile.streakDays
            todayEpochDay == profile.lastActiveEpochDay + 1 -> profile.streakDays + 1
            else -> 1
        }
        dao.upsertProfile(
            profile.copy(
                xp = profile.xp + finalXp,
                coins = profile.coins + 5,
                streakDays = newStreak,
                isXpBoostActive = false,
                todayMinutes = newTodayMinutes,
                lastActiveEpochDay = todayEpochDay,
                certificateIssuedAtMs = issuedAt,
            )
        )
        return finalXp
    }

    suspend fun recordLessonCompletion(
        lessonId: String,
        scorePercent: Int,
        xpEarned: Int,
        minutesSpent: Int,
    ) {
        val now = System.currentTimeMillis()
        val todayEpochDay = TimeUnit.MILLISECONDS.toDays(now)
        val stars = when {
            scorePercent >= 90 -> 3
            scorePercent >= 70 -> 2
            else -> 1
        }
        val prevLesson = dao.getLessonProgress(lessonId)
            ?: LessonProgressEntity(lessonId = lessonId, isUnlocked = true)
        dao.upsertLessonProgress(
            prevLesson.copy(
                isUnlocked = true,
                isCompleted = true,
                bestScorePercent = maxOf(prevLesson.bestScorePercent, scorePercent),
                starsEarned = maxOf(prevLesson.starsEarned, stars),
                lastPracticedAtMs = now,
            )
        )

        // Automatically unlock the next sequential lesson in the same course
        val completedCatalogLesson = CurriculumCatalog.lessonById(lessonId)
        if (completedCatalogLesson != null) {
            val nextLesson = CurriculumCatalog.lessonsForCourse(completedCatalogLesson.courseId)
                .firstOrNull { it.orderInCourse > completedCatalogLesson.orderInCourse }
            if (nextLesson != null) {
                val existingNext = dao.getLessonProgress(nextLesson.id)
                if (existingNext == null) {
                    dao.upsertLessonProgress(
                        LessonProgressEntity(
                            lessonId = nextLesson.id,
                            isUnlocked = true,
                            isCompleted = false,
                        )
                    )
                } else if (!existingNext.isUnlocked) {
                    dao.upsertLessonProgress(existingNext.copy(isUnlocked = true))
                }
            }
        }

        val profile = dao.getProfileOnce() ?: UserProfileEntity()
        val finalXp = if (profile.isXpBoostActive) xpEarned * 2 else xpEarned
        val isNewDay = profile.lastActiveEpochDay != 0L && todayEpochDay > profile.lastActiveEpochDay
        val newStreak = when {
            profile.lastActiveEpochDay == 0L -> 1
            todayEpochDay == profile.lastActiveEpochDay -> profile.streakDays
            todayEpochDay == profile.lastActiveEpochDay + 1 -> profile.streakDays + 1
            else -> 1
        }
        val newTodayMinutes = if (isNewDay) minutesSpent else profile.todayMinutes + minutesSpent
        val lessonCourseId = completedCatalogLesson?.courseId ?: profile.selectedCourseId
        val issuedAt = resolveCertificateIssuedAt(
            existingIssuedAtMs = profile.certificateIssuedAtMs,
            courseId = lessonCourseId,
            nowMs = now,
        )
        dao.upsertProfile(
            profile.copy(
                xp = profile.xp + finalXp,
                coins = profile.coins + 3,
                isXpBoostActive = false,
                streakDays = newStreak,
                todayMinutes = newTodayMinutes,
                lastActiveEpochDay = todayEpochDay,
                certificateIssuedAtMs = issuedAt,
            )
        )
    }

    private suspend fun resolveCertificateIssuedAt(
        existingIssuedAtMs: Long,
        courseId: String,
        nowMs: Long,
    ): Long {
        if (existingIssuedAtMs > 0L) return existingIssuedAtMs
        return if (isCourseCertificateUnlocked(courseId)) nowMs else 0L
    }

    suspend fun isCourseCertificateUnlocked(courseId: String): Boolean {
        val courseLessons = CurriculumCatalog.lessonsForCourse(courseId)
        val courseStories = StoryCatalog.storiesForCourse(courseId)
        if (courseLessons.isEmpty() || courseStories.isEmpty()) return false
        val completedLessons = dao.getCompletedLessonIds().toHashSet()
        val completedStories = dao.getCompletedStoryIds().toHashSet()
        return courseLessons.all { it.id in completedLessons } &&
            courseStories.all { it.id in completedStories }
    }

    suspend fun saveCertificateHolderName(rawName: String): Result<String> {
        val clean = rawName.trim().take(48)
        if (clean.isEmpty()) {
            return Result.failure(IllegalArgumentException("Nama sertifikat tidak boleh kosong."))
        }
        val profile = dao.getProfileOnce() ?: UserProfileEntity()
        val eligible = isCourseCertificateUnlocked(profile.selectedCourseId)
        if (!eligible) {
            val totalLessonsCount = CurriculumCatalog.lessonsForCourse(profile.selectedCourseId).size
            val totalStoriesCount = StoryCatalog.storiesForCourse(profile.selectedCourseId).size
            return Result.failure(
                IllegalStateException("Selesaikan seluruh pelajaran ($totalLessonsCount/$totalLessonsCount) dan seluruh tugas cerita ($totalStoriesCount/$totalStoriesCount) terlebih dahulu untuk mengatur nama sertifikat.")
            )
        }
        if (profile.certificateHolderName.isBlank()) {
            val now = System.currentTimeMillis()
            dao.upsertProfile(
                profile.copy(
                    certificateHolderName = clean,
                    certificateNameChangesUsed = 0,
                    certificateIssuedAtMs = if (profile.certificateIssuedAtMs > 0L) profile.certificateIssuedAtMs else now,
                )
            )
            return Result.success("Nama sertifikat \"$clean\" berhasil disimpan! Anda memiliki 1× kesempatan lagi jika ingin mengubahnya.")
        }
        if (clean == profile.certificateHolderName) {
            return Result.failure(IllegalArgumentException("Nama sertifikat masih sama dengan nama yang tersimpan."))
        }
        if (profile.certificateNameChangesUsed >= 1) {
            return Result.failure(IllegalStateException("Pergantian nama sertifikat hanya dapat dilakukan 1 kali dan saat ini sudah bersifat permanen."))
        }
        dao.upsertProfile(
            profile.copy(
                certificateHolderName = clean,
                certificateNameChangesUsed = 1,
            )
        )
        return Result.success("Nama sertifikat diperbarui menjadi \"$clean\". Batas 1× pergantian nama telah terpakai.")
    }

    suspend fun recordFlashcardReview(cardId: String, mastered: Boolean) {
        val now = System.currentTimeMillis()
        val prev = dao.getFlashcardProgress(cardId) ?: FlashcardProgressEntity(cardId = cardId)
        val nextLevel = if (mastered) (prev.masteryLevel + 1).coerceAtMost(3) else 0
        val nextStreak = if (mastered) prev.correctStreak + 1 else 0
        dao.upsertFlashcardProgress(
            prev.copy(
                masteryLevel = nextLevel,
                correctStreak = nextStreak,
                lastReviewedAtMs = now,
            )
        )
        if (mastered) {
            val profile = dao.getProfileOnce() ?: UserProfileEntity()
            dao.upsertProfile(profile.copy(xp = profile.xp + 5))
        }
    }

    suspend fun toggleFlashcardBookmark(cardId: String) {
        val prev = dao.getFlashcardProgress(cardId) ?: FlashcardProgressEntity(cardId = cardId)
        dao.upsertFlashcardProgress(prev.copy(isBookmarked = !prev.isBookmarked))
    }

    suspend fun recordModuleQuizCompletion(
        quizId: String,
        correctAnswers: Int,
        totalQuestions: Int,
        passingScorePercent: Int,
        xpBonus: Int,
    ) {
        val now = System.currentTimeMillis()
        val scorePercent = if (totalQuestions > 0) (correctAnswers * 100) / totalQuestions else 0
        val passed = scorePercent >= passingScorePercent
        val prev = dao.getModuleQuizResult(quizId)
        val firstTimePassing = passed && (prev?.isPassed != true)

        dao.upsertModuleQuizResult(
            ModuleQuizResultEntity(
                quizId = quizId,
                isPassed = passed || (prev?.isPassed == true),
                bestScorePercent = maxOf(prev?.bestScorePercent ?: 0, scorePercent),
                correctAnswers = if (scorePercent >= (prev?.bestScorePercent ?: 0)) correctAnswers else (prev?.correctAnswers ?: correctAnswers),
                totalQuestions = totalQuestions,
                attemptsCount = (prev?.attemptsCount ?: 0) + 1,
                lastTakenAtMs = now,
            )
        )

        val earnedXp = when {
            firstTimePassing -> xpBonus
            passed -> (xpBonus * 0.35).toInt().coerceAtLeast(10)
            else -> 10
        }
        val profile = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(
            profile.copy(
                xp = profile.xp + earnedXp,
                coins = profile.coins + if (firstTimePassing) 10 else 2,
            )
        )
    }

    suspend fun buyStreakFreeze(cost: Int = 20): Result<Unit> {
        val profile = dao.getProfileOnce() ?: UserProfileEntity()
        if (profile.streakFreezes >= 2) {
            return Result.failure(IllegalStateException("Stok Streak Freeze sudah maksimal (2/2)."))
        }
        if (profile.coins < cost) {
            return Result.failure(IllegalStateException("Koin tidak cukup. Butuh $cost Koin."))
        }
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins - cost,
                streakFreezes = (profile.streakFreezes + 1).coerceAtMost(2),
            )
        )
        return Result.success(Unit)
    }

    suspend fun refillHearts(cost: Int = 15): Result<Unit> {
        val profile = dao.getProfileOnce() ?: UserProfileEntity()
        if (profile.hearts >= 5) {
            return Result.failure(IllegalStateException("Nyawa Anda sudah penuh (5/5)."))
        }
        if (profile.coins < cost) {
            return Result.failure(IllegalStateException("Koin tidak cukup. Butuh $cost Koin."))
        }
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins - cost,
                hearts = 5,
            )
        )
        return Result.success(Unit)
    }

    suspend fun buyXpBoost(cost: Int = 25): Result<Unit> {
        val profile = dao.getProfileOnce() ?: UserProfileEntity()
        if (profile.isXpBoostActive) {
            return Result.failure(IllegalStateException("Pengganda 2x XP sudah aktif untuk pelajaran berikutnya."))
        }
        if (profile.coins < cost) {
            return Result.failure(IllegalStateException("Koin tidak cukup. Butuh $cost Koin."))
        }
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins - cost,
                isXpBoostActive = true,
            )
        )
        return Result.success(Unit)
    }

    suspend fun grantBonusCoinsFromAd(amount: Int = 25) {
        val profile = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins + amount,
                adsWatchedCount = profile.adsWatchedCount + 1,
            )
        )
    }

    suspend fun resetLearningProgress() {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        val freshProfile = current.copy(
            xp = 0,
            streakDays = 0,
            todayMinutes = 0,
            adsWatchedCount = 0,
            lastActiveEpochDay = 0L,
            coins = 0,
            hearts = 5,
            streakFreezes = 0,
            isXpBoostActive = false,
        )
        val defaultLessons = CurriculumCatalog.lessons.map {
            LessonProgressEntity(lessonId = it.id, isUnlocked = it.isFreeByDefault)
        }
        val defaultStories = StoryCatalog.stories.map {
            StoryProgressEntity(storyId = it.id, isUnlocked = it.isFreeByDefault)
        }
        dao.replaceAllFromBackup(
            profile = freshProfile,
            lessons = defaultLessons,
            flashcards = emptyList(),
            stories = defaultStories,
            quizResults = emptyList(),
        )
        onBulkDatabaseWrite?.invoke()
    }

    suspend fun exportActivityToJson(): String {
        val profile = dao.getProfileOnce() ?: UserProfileEntity()
        val lessons = dao.getAllLessonProgressOnce()
        val flashcards = dao.getAllFlashcardProgressOnce()
        val stories = dao.getAllStoryProgressOnce()
        val quizResults = dao.getAllModuleQuizResultsOnce()

        val backup = LingoBloomBackup(
            schemaVersion = 3,
            exportedAtEpochMs = System.currentTimeMillis(),
            profile = BackupProfile(
                username = profile.username,
                hasCompletedUsernameSetup = profile.hasCompletedUsernameSetup,
                xp = profile.xp,
                streakDays = profile.streakDays,
                dailyGoalMinutes = profile.dailyGoalMinutes,
                todayMinutes = profile.todayMinutes,
                selectedCourseId = profile.selectedCourseId,
                adsWatchedCount = profile.adsWatchedCount,
                lastActiveEpochDay = profile.lastActiveEpochDay,
                coins = profile.coins,
                hearts = profile.hearts,
                streakFreezes = profile.streakFreezes,
                isXpBoostActive = profile.isXpBoostActive,
                ttsSpeedModeId = profile.ttsSpeedModeId,
                darkModeEnabled = profile.darkModeEnabled,
                soundEffectsEnabled = profile.soundEffectsEnabled,
                learningGoalNote = profile.learningGoalNote,
                certificateHolderName = profile.certificateHolderName,
                certificateNameChangesUsed = profile.certificateNameChangesUsed,
                certificateIssuedAtMs = profile.certificateIssuedAtMs,
                voicePitchStyleId = profile.voicePitchStyleId,
                celebrationChimeStyleId = profile.celebrationChimeStyleId,
                autoPlayCompletionVoice = profile.autoPlayCompletionVoice,
            ),
            lessonProgress = lessons.map {
                BackupLessonProgress(
                    lessonId = it.lessonId,
                    isUnlocked = it.isUnlocked,
                    isCompleted = it.isCompleted,
                    bestScorePercent = it.bestScorePercent,
                    starsEarned = it.starsEarned,
                    unlockedViaAd = it.unlockedViaAd,
                    lastPracticedAtMs = it.lastPracticedAtMs,
                )
            },
            flashcardProgress = flashcards.map {
                BackupFlashcardProgress(
                    cardId = it.cardId,
                    masteryLevel = it.masteryLevel,
                    correctStreak = it.correctStreak,
                    isBookmarked = it.isBookmarked,
                    lastReviewedAtMs = it.lastReviewedAtMs,
                )
            },
            storyProgress = stories.map {
                BackupStoryProgress(
                    storyId = it.storyId,
                    isUnlocked = it.isUnlocked,
                    isCompleted = it.isCompleted,
                    unlockedViaAd = it.unlockedViaAd,
                    isTranslationUnlocked = it.isTranslationUnlocked,
                    lastReadAtMs = it.lastReadAtMs,
                )
            },
            moduleQuizResults = quizResults.map {
                BackupModuleQuizResult(
                    quizId = it.quizId,
                    isPassed = it.isPassed,
                    bestScorePercent = it.bestScorePercent,
                    correctAnswers = it.correctAnswers,
                    totalQuestions = it.totalQuestions,
                    attemptsCount = it.attemptsCount,
                    lastTakenAtMs = it.lastTakenAtMs,
                )
            },
        )
        return json.encodeToString(backup)
    }

    suspend fun restoreActivityFromJson(rawJson: String): Result<BackupProfile> {
        return runCatching {
            val backup = json.decodeFromString<LingoBloomBackup>(rawJson.trim())
            val profile = UserProfileEntity(
                id = 1,
                username = backup.profile.username.trim().take(24).ifEmpty { "Pembelajar" },
                hasCompletedUsernameSetup = backup.profile.hasCompletedUsernameSetup,
                xp = backup.profile.xp.coerceAtLeast(0),
                streakDays = backup.profile.streakDays.coerceAtLeast(1),
                dailyGoalMinutes = backup.profile.dailyGoalMinutes.coerceIn(5, 60),
                todayMinutes = backup.profile.todayMinutes.coerceAtLeast(0),
                selectedCourseId = when (val rawId = backup.profile.selectedCourseId.ifBlank { "en" }) {
                    "es" -> "zh"
                    else -> rawId
                },
                adsWatchedCount = backup.profile.adsWatchedCount.coerceAtLeast(0),
                lastActiveEpochDay = backup.profile.lastActiveEpochDay,
                coins = backup.profile.coins.coerceAtLeast(0),
                hearts = backup.profile.hearts.coerceIn(1, 5),
                streakFreezes = backup.profile.streakFreezes.coerceIn(0, 2),
                isXpBoostActive = backup.profile.isXpBoostActive,
                ttsSpeedModeId = backup.profile.ttsSpeedModeId.ifBlank { "adaptive" },
                darkModeEnabled = backup.profile.darkModeEnabled,
                soundEffectsEnabled = backup.profile.soundEffectsEnabled,
                learningGoalNote = backup.profile.learningGoalNote.ifBlank { "Percakapan harian & komunikasi kerja" },
                certificateHolderName = backup.profile.certificateHolderName.trim().take(48),
                certificateNameChangesUsed = backup.profile.certificateNameChangesUsed.coerceIn(0, 1),
                certificateIssuedAtMs = backup.profile.certificateIssuedAtMs.coerceAtLeast(0L),
                voicePitchStyleId = backup.profile.voicePitchStyleId.ifBlank { "bright" },
                celebrationChimeStyleId = backup.profile.celebrationChimeStyleId.ifBlank { "crystal" },
                autoPlayCompletionVoice = backup.profile.autoPlayCompletionVoice,
            )

            val restoredLessonsMap = backup.lessonProgress.associateBy { it.lessonId }
            val mergedLessons = CurriculumCatalog.lessons.map { catalogLesson ->
                val item = restoredLessonsMap[catalogLesson.id]
                if (item != null) {
                    LessonProgressEntity(
                        lessonId = catalogLesson.id,
                        isUnlocked = item.isUnlocked || catalogLesson.isFreeByDefault,
                        isCompleted = item.isCompleted,
                        bestScorePercent = item.bestScorePercent.coerceIn(0, 100),
                        starsEarned = item.starsEarned.coerceIn(0, 3),
                        unlockedViaAd = item.unlockedViaAd,
                        lastPracticedAtMs = item.lastPracticedAtMs,
                    )
                } else {
                    LessonProgressEntity(
                        lessonId = catalogLesson.id,
                        isUnlocked = catalogLesson.isFreeByDefault,
                    )
                }
            }

            val restoredStoriesMap = backup.storyProgress.associateBy { it.storyId }
            val mergedStories = StoryCatalog.stories.map { catalogStory ->
                val item = restoredStoriesMap[catalogStory.id]
                if (item != null) {
                    StoryProgressEntity(
                        storyId = catalogStory.id,
                        isUnlocked = item.isUnlocked || catalogStory.isFreeByDefault,
                        isCompleted = item.isCompleted,
                        unlockedViaAd = item.unlockedViaAd,
                        isTranslationUnlocked = item.isTranslationUnlocked,
                        lastReadAtMs = item.lastReadAtMs,
                    )
                } else {
                    StoryProgressEntity(
                        storyId = catalogStory.id,
                        isUnlocked = catalogStory.isFreeByDefault,
                    )
                }
            }

            val flashcards = backup.flashcardProgress.map {
                FlashcardProgressEntity(
                    cardId = it.cardId,
                    masteryLevel = it.masteryLevel.coerceIn(0, 3),
                    correctStreak = it.correctStreak.coerceAtLeast(0),
                    isBookmarked = it.isBookmarked,
                    lastReviewedAtMs = it.lastReviewedAtMs,
                )
            }

            val quizResults = backup.moduleQuizResults.map {
                ModuleQuizResultEntity(
                    quizId = it.quizId,
                    isPassed = it.isPassed,
                    bestScorePercent = it.bestScorePercent.coerceIn(0, 100),
                    correctAnswers = it.correctAnswers.coerceAtLeast(0),
                    totalQuestions = it.totalQuestions.coerceAtLeast(0),
                    attemptsCount = it.attemptsCount.coerceAtLeast(0),
                    lastTakenAtMs = it.lastTakenAtMs,
                )
            }

            dao.replaceAllFromBackup(
                profile = profile,
                lessons = mergedLessons,
                flashcards = flashcards,
                stories = mergedStories,
                quizResults = quizResults,
            )
            onBulkDatabaseWrite?.invoke()
            backup.profile
        }
    }
}
