package com.example.model

import androidx.annotation.DrawableRes

enum class CourseLanguage(
    val id: String,
    val displayName: String,
    val nativeName: String,
    val flagEmoji: String,
    val shortCode: String,
    val ttsLocaleTag: String,
) {
    ENGLISH("en", "Bahasa Inggris", "English", "🇬🇧", "EN", "en-US"),
    JAPANESE("ja", "Bahasa Jepang", "日本語", "🇯🇵", "JA", "ja-JP"),
    MANDARIN("zh", "Bahasa Mandarin", "中文", "🇨🇳", "ZH", "zh-CN");

    companion object {
        fun fromId(id: String): CourseLanguage = when (id) {
            "zh", "es" -> MANDARIN
            else -> entries.firstOrNull { it.id == id } ?: ENGLISH
        }
    }
}

enum class QuestionType {
    MULTIPLE_CHOICE,
    WORD_BUILDER,
    FILL_BLANK,
}

data class QuizQuestion(
    val id: String,
    val type: QuestionType,
    val promptIndonesia: String,
    val targetPhrase: String,
    val phoneticHint: String,
    val options: List<String>,
    val correctAnswer: String,
    val wordBank: List<String> = emptyList(),
    val grammarTip: String,
)

data class Lesson(
    val id: String,
    val courseId: String,
    val unitTitle: String,
    val orderInCourse: Int,
    val title: String,
    val subtitle: String,
    val durationMinutes: Int,
    val xpReward: Int,
    val isFreeByDefault: Boolean,
    val categoryTag: String,
    val questions: List<QuizQuestion>,
)

enum class FlashcardCategory(val id: String, val label: String) {
    ALL("all", "Semua"),
    GREETINGS("greetings", "Salam & Dasar"),
    CAFE("cafe", "Kafe & Kuliner"),
    TRAVEL("travel", "Perjalanan"),
    CONVERSATION("conversation", "Percakapan"),
}

data class FlashcardItem(
    val id: String,
    val courseId: String,
    val category: FlashcardCategory,
    val frontWord: String,
    val phonetic: String,
    val meaningIndonesia: String,
    val exampleTarget: String,
    val exampleIndonesia: String,
    val culturalNote: String,
    @param:DrawableRes val illustrationRes: Int? = null,
)

data class StoryDialogueLine(
    val speaker: String,
    val targetText: String,
    val phoneticHint: String,
    val translationIndonesia: String,
)

data class StoryQuestion(
    val promptIndonesia: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationIndonesia: String,
)

data class MiniStory(
    val id: String,
    val courseId: String,
    val orderInCourse: Int,
    val theme: String,
    val title: String,
    val summary: String,
    val durationMinutes: Int,
    val xpReward: Int,
    val isFreeByDefault: Boolean,
    val unlockCoinCost: Int,
    val dialogues: List<StoryDialogueLine>,
    val quiz: StoryQuestion,
)

enum class TtsSpeedMode(val id: String, val label: String, val subtitle: String, val rate: Float) {
    ADAPTIVE("adaptive", "Adaptif", "Ikuti level materi", 0.94f),
    SLOW("slow", "Pelan (0.72x)", "Lebih jelas", 0.72f),
    STANDARD("standard", "Standar (0.92x)", "Percakapan wajar", 0.92f),
    FAST("fast", "Cepat (1.08x)", "Tempo penutur asli", 1.08f);

    companion object {
        fun fromId(id: String): TtsSpeedMode =
            entries.firstOrNull { it.id == id } ?: ADAPTIVE
    }
}

enum class VoicePitchStyle(
    val id: String,
    val label: String,
    val subtitle: String,
    val pitch: Float,
) {
    BRIGHT("bright", "Ceria & Clingi", "Nada cerah ekspresif", 1.22f),
    NATURAL("natural", "Natural", "Nada seimbang jernih", 1.00f),
    CALM("calm", "Tenang", "Nada hangat lembut", 0.86f);

    companion object {
        fun fromId(id: String): VoicePitchStyle =
            entries.firstOrNull { it.id == id } ?: BRIGHT
    }
}

enum class CelebrationChimeStyle(
    val id: String,
    val label: String,
    val subtitle: String,
) {
    CRYSTAL("crystal", "Kristal Cling", "Dentingan kristal ceria"),
    SAKURA("sakura", "Lonceng Harmoni", "Melodi lonceng lembut"),
    VOICE_ONLY("voice_only", "Suara Bahasa Saja", "Tanpa efek dentingan"),
    SILENT("silent", "Senyap", "Animasi visual saja");

    companion object {
        fun fromId(id: String): CelebrationChimeStyle =
            entries.firstOrNull { it.id == id } ?: CRYSTAL
    }
}

data class CelebrationVoicePhrase(
    val courseLanguage: CourseLanguage,
    val badgeTitle: String,
    val nativePhrase: String,
    val phonetic: String,
    val translationIndonesia: String,
)

fun celebrationPhraseFor(course: CourseLanguage): CelebrationVoicePhrase = when (course) {
    CourseLanguage.ENGLISH -> CelebrationVoicePhrase(
        courseLanguage = course,
        badgeTitle = "Suara Perayaan English",
        nativePhrase = "Awesome! Well done!",
        phonetic = "Aw-sum! Wel dun!",
        translationIndonesia = "Keren sekali! Kerja bagus!",
    )
    CourseLanguage.JAPANESE -> CelebrationVoicePhrase(
        courseLanguage = course,
        badgeTitle = "Suara Perayaan 日本語",
        nativePhrase = "すごい！よくできました！",
        phonetic = "Sugoi! Yoku dekimashita!",
        translationIndonesia = "Hebat! Kamu melakukannya dengan sangat baik!",
    )
    CourseLanguage.MANDARIN -> CelebrationVoicePhrase(
        courseLanguage = course,
        badgeTitle = "Suara Perayaan 中文",
        nativePhrase = "太棒了！干得漂亮！",
        phonetic = "Tài bàng le! Gàn de piàoliang!",
        translationIndonesia = "Hebat sekali! Penampilan yang luar biasa!",
    )
}

data class LeaguePeer(
    val username: String,
    val displayName: String,
    val streakDays: Int,
    val xp: Int,
    val isCurrentUser: Boolean = false,
)

data class AchievementItem(
    val id: String,
    val category: String,
    val title: String,
    val description: String,
    val current: Int,
    val target: Int,
) {
    val isUnlocked: Boolean get() = current >= target
    val progressFraction: Float get() = (current.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)
}

data class ModuleQuizQuestion(
    val id: String,
    val promptIndonesia: String,
    val targetPhrase: String = "",
    val phoneticHint: String = "",
    val options: List<String>,
    val correctIndex: Int,
    val explanationIndonesia: String,
)

data class ModuleQuiz(
    val id: String,
    val courseId: String,
    val unitTitle: String,
    val title: String,
    val subtitle: String,
    val xpBonus: Int,
    val passingScorePercent: Int = 70,
    val questions: List<ModuleQuizQuestion>,
)
