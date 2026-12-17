package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val username: String = "",
    val hasCompletedUsernameSetup: Boolean = false,
    val xp: Int = 0,
    val streakDays: Int = 0,
    val dailyGoalMinutes: Int = 15,
    val todayMinutes: Int = 0,
    val selectedCourseId: String = "en",
    val adsWatchedCount: Int = 0,
    val lastActiveEpochDay: Long = 0L,
    val coins: Int = 0,
    val hearts: Int = 5,
    val streakFreezes: Int = 0,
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

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val isUnlocked: Boolean,
    val isCompleted: Boolean = false,
    val bestScorePercent: Int = 0,
    val starsEarned: Int = 0,
    val unlockedViaAd: Boolean = false,
    val lastPracticedAtMs: Long = 0L,
)

@Entity(tableName = "flashcard_progress")
data class FlashcardProgressEntity(
    @PrimaryKey val cardId: String,
    val masteryLevel: Int = 0,
    val correctStreak: Int = 0,
    val isBookmarked: Boolean = false,
    val lastReviewedAtMs: Long = 0L,
)

@Entity(tableName = "story_progress")
data class StoryProgressEntity(
    @PrimaryKey val storyId: String,
    val isUnlocked: Boolean,
    val isCompleted: Boolean = false,
    val unlockedViaAd: Boolean = false,
    val isTranslationUnlocked: Boolean = false,
    val lastReadAtMs: Long = 0L,
)

@Entity(tableName = "module_quiz_results")
data class ModuleQuizResultEntity(
    @PrimaryKey val quizId: String,
    val isPassed: Boolean = false,
    val bestScorePercent: Int = 0,
    val correctAnswers: Int = 0,
    val totalQuestions: Int = 0,
    val attemptsCount: Int = 0,
    val lastTakenAtMs: Long = 0L,
)
