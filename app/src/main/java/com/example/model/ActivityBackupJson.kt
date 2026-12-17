package com.example.model

import kotlinx.serialization.Serializable

@Serializable
data class LingoBloomBackup(
    val schemaVersion: Int = 3,
    val exportedAtEpochMs: Long,
    val profile: BackupProfile,
    val lessonProgress: List<BackupLessonProgress>,
    val flashcardProgress: List<BackupFlashcardProgress>,
    val storyProgress: List<BackupStoryProgress> = emptyList(),
    val moduleQuizResults: List<BackupModuleQuizResult> = emptyList(),
)

@Serializable
data class BackupProfile(
    val username: String,
    val hasCompletedUsernameSetup: Boolean = true,
    val xp: Int = 0,
    val streakDays: Int = 1,
    val dailyGoalMinutes: Int = 15,
    val todayMinutes: Int = 0,
    val selectedCourseId: String = "en",
    val adsWatchedCount: Int = 0,
    val lastActiveEpochDay: Long = 0L,
    val coins: Int = 15,
    val hearts: Int = 5,
    val streakFreezes: Int = 1,
    val isXpBoostActive: Boolean = false,
    val ttsSpeedModeId: String = "adaptive",
    val darkModeEnabled: Boolean = false,
    val soundEffectsEnabled: Boolean = true,
    val learningGoalNote: String = "Percakapan harian & komunikasi kerja",
    val certificateHolderName: String = "",
    val certificateNameChangesUsed: Int = 0,
    val certificateIssuedAtMs: Long = 0L,
    val voicePitchStyleId: String = "bright",
    val celebrationChimeStyleId: String = "crystal",
    val autoPlayCompletionVoice: Boolean = true,
)

@Serializable
data class BackupLessonProgress(
    val lessonId: String,
    val isUnlocked: Boolean,
    val isCompleted: Boolean,
    val bestScorePercent: Int,
    val starsEarned: Int,
    val unlockedViaAd: Boolean = false,
    val lastPracticedAtMs: Long = 0L,
)

@Serializable
data class BackupFlashcardProgress(
    val cardId: String,
    val masteryLevel: Int,
    val correctStreak: Int,
    val isBookmarked: Boolean,
    val lastReviewedAtMs: Long = 0L,
)

@Serializable
data class BackupStoryProgress(
    val storyId: String,
    val isUnlocked: Boolean,
    val isCompleted: Boolean = false,
    val unlockedViaAd: Boolean = false,
    val isTranslationUnlocked: Boolean = false,
    val lastReadAtMs: Long = 0L,
)

@Serializable
data class BackupModuleQuizResult(
    val quizId: String,
    val isPassed: Boolean,
    val bestScorePercent: Int,
    val correctAnswers: Int,
    val totalQuestions: Int,
    val attemptsCount: Int = 1,
    val lastTakenAtMs: Long = 0L,
)
