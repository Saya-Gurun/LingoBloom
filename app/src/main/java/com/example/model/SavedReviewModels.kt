package com.example.model

import com.example.data.local.FlashcardProgressEntity
import com.example.data.local.LessonProgressEntity

enum class SavedReviewSource(val label: String) {
    SAVED_WORD("Kata Tersimpan"),
    COMPLETED_LESSON("Pelajaran Selesai"),
    BOTH("Tersimpan & Selesai"),
}

data class SavedReviewCard(
    val progressId: String,
    val courseId: String,
    val frontWord: String,
    val phonetic: String,
    val meaningIndonesia: String,
    val contextTitle: String,
    val exampleTarget: String,
    val exampleIndonesia: String,
    val noteIndonesia: String,
    val source: SavedReviewSource,
    val isBookmarked: Boolean,
)

object SavedReviewBuilder {

    fun lessonPhraseProgressId(questionId: String): String = "lp_$questionId"

    private val quotedSegmentRegex = Regex("\"([^\"]+)\"")

    private fun normalizePhraseKey(raw: String): String =
        raw.trim()
            .lowercase()
            .replace(Regex("[.!?,¡¿。、？！:;\"'()]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()

    fun extractIndonesianMeaning(question: QuizQuestion): String {
        if (question.type == QuestionType.MULTIPLE_CHOICE &&
            question.correctAnswer.isNotBlank() &&
            !question.correctAnswer.equals(question.targetPhrase, ignoreCase = true) &&
            !question.correctAnswer.equals(question.phoneticHint, ignoreCase = true)
        ) {
            return question.correctAnswer.trim()
        }

        val quotedMatches = quotedSegmentRegex.findAll(question.promptIndonesia)
            .map { it.groupValues[1].trim() }
            .filter { candidate ->
                candidate.isNotBlank() &&
                    !candidate.contains("___") &&
                    !candidate.equals(question.targetPhrase, ignoreCase = true) &&
                    !candidate.equals(question.phoneticHint, ignoreCase = true)
            }
            .toList()

        if (quotedMatches.isNotEmpty()) {
            return quotedMatches.first()
        }

        return question.grammarTip.trim()
    }

    private fun meaningQualityScore(question: QuizQuestion): Int = when {
        question.type == QuestionType.MULTIPLE_CHOICE &&
            !question.correctAnswer.equals(question.targetPhrase, ignoreCase = true) &&
            !question.correctAnswer.equals(question.phoneticHint, ignoreCase = true) -> 3
        quotedSegmentRegex.containsMatchIn(question.promptIndonesia) &&
            question.type != QuestionType.FILL_BLANK -> 2
        else -> 1
    }

    fun buildReviewDeck(
        courseId: String,
        courseFlashcards: List<FlashcardItem>,
        courseLessons: List<Lesson>,
        lessonProgress: Map<String, LessonProgressEntity>,
        flashcardProgress: Map<String, FlashcardProgressEntity>,
    ): List<SavedReviewCard> {
        val mergedByKey = linkedMapOf<String, SavedReviewCard>()

        // 1. Add user-bookmarked flashcards
        courseFlashcards.forEach { card ->
            val progress = flashcardProgress[card.id]
            if (progress?.isBookmarked == true) {
                val key = normalizePhraseKey(card.frontWord)
                mergedByKey[key] = SavedReviewCard(
                    progressId = card.id,
                    courseId = courseId,
                    frontWord = card.frontWord,
                    phonetic = card.phonetic,
                    meaningIndonesia = card.meaningIndonesia,
                    contextTitle = "Kata Tersimpan · ${card.category.label}",
                    exampleTarget = card.exampleTarget,
                    exampleIndonesia = card.exampleIndonesia,
                    noteIndonesia = card.culturalNote,
                    source = SavedReviewSource.SAVED_WORD,
                    isBookmarked = true,
                )
            }
        }

        // 2. Collect phrases from completed lessons + any lesson phrase explicitly bookmarked mid-lesson
        val candidateLessonPairs = mutableListOf<Triple<Lesson, QuizQuestion, Boolean>>()
        courseLessons.forEach { lesson ->
            val isLessonCompleted = lessonProgress[lesson.id]?.isCompleted == true
            lesson.questions
                .sortedByDescending { meaningQualityScore(it) }
                .forEach { q ->
                    val lpId = lessonPhraseProgressId(q.id)
                    val isExplicitlySaved = flashcardProgress[lpId]?.isBookmarked == true
                    if (isLessonCompleted || isExplicitlySaved) {
                        candidateLessonPairs += Triple(lesson, q, isLessonCompleted)
                    }
                }
        }

        // Deduplicate lesson phrases while preserving explicit saved state and completed lesson attribution
        val seenLessonKeys = mutableSetOf<String>()
        candidateLessonPairs.forEach { (lesson, question, isLessonCompleted) ->
            val phrase = question.targetPhrase.trim()
            if (phrase.isBlank()) return@forEach
            val key = normalizePhraseKey(phrase)
            val lpId = lessonPhraseProgressId(question.id)
            val isExplicitlySaved = flashcardProgress[lpId]?.isBookmarked == true

            val existing = mergedByKey[key]
            if (existing != null) {
                val nextSource = when {
                    existing.source == SavedReviewSource.SAVED_WORD && isLessonCompleted -> SavedReviewSource.BOTH
                    existing.source == SavedReviewSource.COMPLETED_LESSON && isExplicitlySaved -> SavedReviewSource.BOTH
                    else -> existing.source
                }
                mergedByKey[key] = existing.copy(
                    source = nextSource,
                    isBookmarked = existing.isBookmarked || isExplicitlySaved,
                )
                seenLessonKeys += key
                return@forEach
            }

            if (!seenLessonKeys.add(key)) return@forEach

            val source = when {
                isExplicitlySaved && isLessonCompleted -> SavedReviewSource.BOTH
                isExplicitlySaved -> SavedReviewSource.SAVED_WORD
                else -> SavedReviewSource.COMPLETED_LESSON
            }
            val meaning = extractIndonesianMeaning(question)
            mergedByKey[key] = SavedReviewCard(
                progressId = lpId,
                courseId = courseId,
                frontWord = phrase,
                phonetic = question.phoneticHint,
                meaningIndonesia = meaning,
                contextTitle = "${lesson.unitTitle} · ${lesson.title}",
                exampleTarget = phrase,
                exampleIndonesia = meaning,
                noteIndonesia = question.grammarTip,
                source = source,
                isBookmarked = isExplicitlySaved,
            )
        }

        // Order items needing review first (masteryLevel == 0), then ascending masteryLevel
        return mergedByKey.values.sortedWith(
            compareBy<SavedReviewCard> { flashcardProgress[it.progressId]?.masteryLevel ?: 0 }
                .thenByDescending { it.isBookmarked }
        )
    }
}
