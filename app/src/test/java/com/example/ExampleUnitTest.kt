package com.example

import com.example.model.BackupFlashcardProgress
import com.example.model.BackupLessonProgress
import com.example.model.BackupModuleQuizResult
import com.example.model.BackupProfile
import com.example.model.BackupStoryProgress
import com.example.model.CourseLanguage
import com.example.model.CurriculumCatalog
import com.example.model.LingoBloomBackup
import com.example.model.ModuleQuizCatalog
import com.example.data.local.FlashcardProgressEntity
import com.example.data.local.LessonProgressEntity
import com.example.model.QuestionType
import com.example.model.SavedReviewBuilder
import com.example.model.SavedReviewSource
import com.example.model.StoryCatalog
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Test
    fun curriculum_has_100_units_and_100_flashcards_for_each_course() {
        CourseLanguage.entries.forEach { course ->
            val lessons = CurriculumCatalog.lessonsForCourse(course.id)
            val units = lessons.map { it.unitTitle }.distinct()
            val flashcards = CurriculumCatalog.flashcardsForCourse(course.id)

            assertEquals("Course ${course.id} must have exactly 100 units", 100, units.size)
            assertEquals("Course ${course.id} must have exactly 600 lessons (6 per unit)", 600, lessons.size)
            assertEquals("Course ${course.id} must have unique lesson IDs", lessons.size, lessons.map { it.id }.distinct().size)
            assertTrue("Course ${course.id} must have at least 1 free starter lesson", lessons.any { it.isFreeByDefault })
            assertTrue("Course ${course.id} must have ad-locked lessons", lessons.any { !it.isFreeByDefault })

            assertEquals("Course ${course.id} must have exactly 100 flashcards", 100, flashcards.size)
            assertEquals("Course ${course.id} flashcards must have unique IDs", 100, flashcards.map { it.id }.distinct().size)

            lessons.forEach { lesson ->
                assertEquals("Lesson ${lesson.id} must have exactly 5 questions", 5, lesson.questions.size)
                assertEquals(
                    "Lesson ${lesson.id} questions must have distinct prompts",
                    5,
                    lesson.questions.map { it.promptIndonesia }.distinct().size,
                )
                assertEquals(
                    "Lesson ${lesson.id} questions must have distinct IDs",
                    5,
                    lesson.questions.map { it.id }.distinct().size,
                )
                lesson.questions.forEach { q ->
                    if (q.type == QuestionType.WORD_BUILDER) {
                        val tokens = q.correctAnswer.split(Regex("\\s+")).filter { it.isNotBlank() }
                        tokens.forEach { token ->
                            assertTrue(
                                "WordBuilder ${q.id} missing token '$token' in wordBank ${q.wordBank}",
                                q.wordBank.any { it.equals(token, ignoreCase = true) },
                            )
                        }
                    } else {
                        assertTrue("Question ${q.id} must have >= 3 options", q.options.size >= 3)
                        assertEquals("Question ${q.id} options must be distinct", q.options.size, q.options.distinct().size)
                        assertTrue("Question ${q.id} correctAnswer '${q.correctAnswer}' must exist in ${q.options}", q.correctAnswer in q.options)
                    }
                }
            }
        }
    }

    @Test
    fun story_catalog_has_100_stories_with_valid_dialogues_and_quizzes_for_each_course() {
        CourseLanguage.entries.forEach { course ->
            val stories = StoryCatalog.storiesForCourse(course.id)
            assertEquals("Course ${course.id} must have exactly 100 stories", 100, stories.size)
            assertEquals("Course ${course.id} stories must have unique IDs", 100, stories.map { it.id }.distinct().size)
            assertTrue("Course ${course.id} must have free starter stories", stories.any { it.isFreeByDefault })
            assertTrue("Course ${course.id} must have locked stories", stories.any { !it.isFreeByDefault })

            stories.forEach { story ->
                assertTrue("Story ${story.id} must have dialogues", story.dialogues.isNotEmpty())
                assertTrue("Story ${story.id} quiz must have >= 3 options", story.quiz.options.size >= 3)
                assertEquals("Story ${story.id} quiz options must be distinct", story.quiz.options.size, story.quiz.options.distinct().size)
                assertTrue(
                    "Story ${story.id} quiz correctIndex out of range",
                    story.quiz.correctIndex in story.quiz.options.indices,
                )
            }
        }
    }

    @Test
    fun every_unit_of_100_modules_has_valid_multiple_choice_quiz() {
        CourseLanguage.entries.forEach { course ->
            val units = CurriculumCatalog.lessonsForCourse(course.id).map { it.unitTitle }.distinct()
            assertEquals(100, units.size)
            assertEquals(100, ModuleQuizCatalog.quizzesForCourse(course.id).size)

            units.forEach { unitTitle ->
                val quiz = ModuleQuizCatalog.quizForUnit(course.id, unitTitle)
                assertNotNull("Missing module quiz for ${course.id} / $unitTitle", quiz)
                assertEquals("Quiz ${quiz!!.id} must have 5 questions", 5, quiz.questions.size)
                assertEquals(
                    "Quiz ${quiz.id} questions must have distinct prompts",
                    5,
                    quiz.questions.map { it.promptIndonesia }.distinct().size,
                )
                quiz.questions.forEach { q ->
                    assertTrue("Quiz ${quiz.id} question ${q.id} should have >= 3 options", q.options.size >= 3)
                    assertEquals("Quiz ${quiz.id} question ${q.id} options must be distinct", q.options.size, q.options.distinct().size)
                    assertTrue("Quiz ${quiz.id} question ${q.id} correctIndex out of range", q.correctIndex in q.options.indices)
                }
            }
        }
    }

    @Test
    fun backup_json_roundtrip_preserves_username_progress_stories_and_quiz_scores() {
        val original = LingoBloomBackup(
            schemaVersion = 3,
            exportedAtEpochMs = 1765000000000L,
            profile = BackupProfile(
                username = "NadiaBelajar",
                hasCompletedUsernameSetup = true,
                xp = 195,
                streakDays = 4,
                dailyGoalMinutes = 20,
                todayMinutes = 15,
                selectedCourseId = "ja",
                adsWatchedCount = 2,
                coins = 42,
                hearts = 5,
                streakFreezes = 2,
                isXpBoostActive = true,
                ttsSpeedModeId = "slow",
                darkModeEnabled = true,
                soundEffectsEnabled = false,
                learningGoalNote = "Persiapan wisata ke Jepang",
            ),
            lessonProgress = listOf(
                BackupLessonProgress(
                    lessonId = "ja_u1_l2",
                    isUnlocked = true,
                    isCompleted = true,
                    bestScorePercent = 95,
                    starsEarned = 3,
                    unlockedViaAd = true,
                )
            ),
            flashcardProgress = listOf(
                BackupFlashcardProgress(
                    cardId = "fc_ja_1",
                    masteryLevel = 2,
                    correctStreak = 2,
                    isBookmarked = true,
                )
            ),
            storyProgress = listOf(
                BackupStoryProgress(
                    storyId = "story_ja_2",
                    isUnlocked = true,
                    isCompleted = true,
                    unlockedViaAd = true,
                    lastReadAtMs = 1765000000123L,
                )
            ),
            moduleQuizResults = listOf(
                BackupModuleQuizResult(
                    quizId = "quiz_ja_u1",
                    isPassed = true,
                    bestScorePercent = 100,
                    correctAnswers = 4,
                    totalQuestions = 4,
                    attemptsCount = 1,
                )
            ),
        )

        val encoded = json.encodeToString(original)
        val decoded = json.decodeFromString<LingoBloomBackup>(encoded)
        assertEquals(original, decoded)
    }

    @Test
    fun saved_review_builder_combines_bookmarked_cards_and_completed_lesson_phrases() {
        val enCards = CurriculumCatalog.flashcardsForCourse("en")
        val enLessons = CurriculumCatalog.lessonsForCourse("en")
        val firstCard = enCards.first()
        val firstLesson = enLessons.first()

        val lessonProgress = mapOf(
            firstLesson.id to LessonProgressEntity(
                lessonId = firstLesson.id,
                isUnlocked = true,
                isCompleted = true,
                bestScorePercent = 100,
                starsEarned = 3,
            )
        )
        val flashcardProgress = mapOf(
            firstCard.id to FlashcardProgressEntity(
                cardId = firstCard.id,
                isBookmarked = true,
            )
        )

        val deck = SavedReviewBuilder.buildReviewDeck(
            courseId = "en",
            courseFlashcards = enCards,
            courseLessons = enLessons,
            lessonProgress = lessonProgress,
            flashcardProgress = flashcardProgress,
        )

        assertTrue("Deck should contain bookmarked flashcard", deck.any { it.progressId == firstCard.id })
        assertTrue(
            "Deck should contain completed lesson phrases",
            deck.any { it.source == SavedReviewSource.COMPLETED_LESSON || it.source == SavedReviewSource.BOTH },
        )
        assertTrue(
            "Every card in saved review deck must have non-empty Indonesian meaning",
            deck.all { it.frontWord.isNotBlank() && it.meaningIndonesia.isNotBlank() },
        )
    }
}
