package com.example.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LingoBloomDao {

    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Upsert
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM lesson_progress")
    fun observeAllLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress")
    suspend fun getAllLessonProgressOnce(): List<LessonProgressEntity>

    @Query("SELECT COUNT(*) FROM lesson_progress")
    suspend fun countLessonProgress(): Int

    @Query("SELECT lessonId FROM lesson_progress")
    suspend fun getExistingLessonIds(): List<String>

    @Query("SELECT lessonId FROM lesson_progress WHERE isCompleted = 1")
    suspend fun getCompletedLessonIds(): List<String>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    suspend fun getLessonProgress(lessonId: String): LessonProgressEntity?

    @Upsert
    suspend fun upsertLessonProgress(progress: LessonProgressEntity)

    @Upsert
    suspend fun upsertAllLessonProgress(items: List<LessonProgressEntity>)

    @Query("SELECT * FROM flashcard_progress")
    fun observeAllFlashcardProgress(): Flow<List<FlashcardProgressEntity>>

    @Query("SELECT * FROM flashcard_progress")
    suspend fun getAllFlashcardProgressOnce(): List<FlashcardProgressEntity>

    @Query("SELECT * FROM flashcard_progress WHERE cardId = :cardId")
    suspend fun getFlashcardProgress(cardId: String): FlashcardProgressEntity?

    @Upsert
    suspend fun upsertFlashcardProgress(progress: FlashcardProgressEntity)

    @Upsert
    suspend fun upsertAllFlashcardProgress(items: List<FlashcardProgressEntity>)

    @Query("SELECT * FROM story_progress")
    fun observeAllStoryProgress(): Flow<List<StoryProgressEntity>>

    @Query("SELECT * FROM story_progress")
    suspend fun getAllStoryProgressOnce(): List<StoryProgressEntity>

    @Query("SELECT COUNT(*) FROM story_progress")
    suspend fun countStoryProgress(): Int

    @Query("SELECT storyId FROM story_progress")
    suspend fun getExistingStoryIds(): List<String>

    @Query("SELECT storyId FROM story_progress WHERE isCompleted = 1")
    suspend fun getCompletedStoryIds(): List<String>

    @Query("SELECT * FROM story_progress WHERE storyId = :storyId")
    suspend fun getStoryProgress(storyId: String): StoryProgressEntity?

    @Upsert
    suspend fun upsertStoryProgress(progress: StoryProgressEntity)

    @Upsert
    suspend fun upsertAllStoryProgress(items: List<StoryProgressEntity>)

    @Query("SELECT * FROM module_quiz_results")
    fun observeAllModuleQuizResults(): Flow<List<ModuleQuizResultEntity>>

    @Query("SELECT * FROM module_quiz_results")
    suspend fun getAllModuleQuizResultsOnce(): List<ModuleQuizResultEntity>

    @Query("SELECT * FROM module_quiz_results WHERE quizId = :quizId")
    suspend fun getModuleQuizResult(quizId: String): ModuleQuizResultEntity?

    @Upsert
    suspend fun upsertModuleQuizResult(result: ModuleQuizResultEntity)

    @Upsert
    suspend fun upsertAllModuleQuizResults(results: List<ModuleQuizResultEntity>)

    @Query("DELETE FROM lesson_progress")
    suspend fun clearAllLessonProgress()

    @Query("DELETE FROM flashcard_progress")
    suspend fun clearAllFlashcardProgress()

    @Query("DELETE FROM story_progress")
    suspend fun clearAllStoryProgress()

    @Query("DELETE FROM module_quiz_results")
    suspend fun clearAllModuleQuizResults()

    @Transaction
    suspend fun replaceAllFromBackup(
        profile: UserProfileEntity,
        lessons: List<LessonProgressEntity>,
        flashcards: List<FlashcardProgressEntity>,
        stories: List<StoryProgressEntity>,
        quizResults: List<ModuleQuizResultEntity>,
    ) {
        upsertProfile(profile)
        clearAllLessonProgress()
        upsertAllLessonProgress(lessons)
        clearAllFlashcardProgress()
        upsertAllFlashcardProgress(flashcards)
        clearAllStoryProgress()
        upsertAllStoryProgress(stories)
        clearAllModuleQuizResults()
        upsertAllModuleQuizResults(quizResults)
    }
}
