package com.example.model

data class CuratedTopicEntry(
    val number: Int,
    val unitTopicTitle: String,
    val category: FlashcardCategory,
    val categoryTag: String,
    val phrase: String,
    val phonetic: String,
    val meaningId: String,
    val sentence: String,
    val sentencePhonetic: String,
    val sentenceId: String,
    val replyPhrase: String,
    val replyPhonetic: String,
    val replyId: String,
    val blankBefore: String,
    val blankAnswer: String,
    val blankAfter: String,
    val blankDistractors: List<String>,
    val grammarTip: String,
    val speakerA: String = "Kamu",
    val speakerB: String = "Rekan",
)
