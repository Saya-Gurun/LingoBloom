package com.example.model

import com.example.R

object CatalogExpansionBuilders {

    private fun cleanBuilderTokens(raw: String): List<String> =
        raw.replace(Regex("[.!?,¡¿。、？！:;\"'()]"), " ")
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }

    private fun deterministicShuffle(tokens: List<String>, seed: Int): List<String> {
        if (tokens.size <= 1) return tokens
        val mutable = tokens.toMutableList()
        for (i in mutable.indices.reversed()) {
            val swapIdx = ((seed * 31 + i * 17) and 0x7fffffff) % (i + 1)
            val tmp = mutable[i]
            mutable[i] = mutable[swapIdx]
            mutable[swapIdx] = tmp
        }
        if (mutable == tokens && mutable.size >= 2) {
            val first = mutable[0]
            mutable[0] = mutable[1]
            mutable[1] = first
        }
        return mutable
    }

    private fun distinctChoices(
        correct: String,
        candidates: List<String>,
        seed: Int,
        totalOptions: Int = 4,
    ): Pair<List<String>, Int> {
        val pool = linkedSetOf(correct)
        candidates.filter { it.isNotBlank() && it != correct }.forEach {
            if (pool.size < totalOptions) pool.add(it)
        }
        val list = deterministicShuffle(pool.toList(), seed)
        val idx = list.indexOf(correct).coerceAtLeast(0)
        return list to idx
    }

    private fun buildWordBuilderSetup(
        phraseSource: String,
        phoneticSource: String,
        usePhoneticTokens: Boolean,
        distractorPhrases: List<String>,
        seed: Int,
    ): Pair<String, List<String>> {
        val primary = if (usePhoneticTokens) phoneticSource else phraseSource
        val tokens = cleanBuilderTokens(primary).take(6)
            .ifEmpty { cleanBuilderTokens(phoneticSource).take(6) }
        val answer = tokens.joinToString(" ")
        val extraWords = distractorPhrases
            .flatMap { cleanBuilderTokens(it) }
            .filter { it.isNotBlank() && it !in tokens }
            .distinct()
            .take(2)
            .ifEmpty { listOf("desu", "please").take(2) }
        val bank = deterministicShuffle(tokens + extraWords, seed)
        return answer to bank
    }

    private fun buildExtraLessons3To6ForEntry(
        courseId: String,
        entry: CuratedTopicEntry,
        entries: List<CuratedTopicEntry>,
        startingOrder: Int,
    ): List<Lesson> {
        val usePhoneticTokens = courseId == "ja" || courseId == "zh"
        val courseLabel = when (courseId) {
            "en" -> "Bahasa Inggris"
            "ja" -> "Bahasa Jepang"
            "zh" -> "Bahasa Mandarin"
            else -> "target"
        }
        val unitTitle = "Unit ${entry.number} · ${entry.unitTopicTitle}"
        val xpBase = 40 + ((entry.number - 1) % 6) * 5

        val sameCat = entries.filter { it.number != entry.number && it.category == entry.category }
        val comp1 = sameCat.getOrElse((entry.number * 3) % sameCat.size.coerceAtLeast(1)) {
            entries[(entry.number + 5) % entries.size]
        }
        val comp2 = sameCat.filter { it.number != comp1.number }.let { pool ->
            pool.getOrElse((entry.number * 7 + 1) % pool.size.coerceAtLeast(1)) {
                entries[(entry.number + 13) % entries.size]
            }
        }
        val distractorsPool = listOf(11, 27, 43, 61, 79)
            .map { offset -> entries[(entry.number + offset) % entries.size] }
            .filter { it.number != entry.number && it.number != comp1.number && it.number != comp2.number }
            .ifEmpty { listOf(entries[(entry.number + 17) % entries.size], entries[(entry.number + 31) % entries.size]) }
        val d1 = distractorsPool[0]
        val d2 = distractorsPool.getOrElse(1) { entries[(entry.number + 37) % entries.size] }
        val d3 = distractorsPool.getOrElse(2) { entries[(entry.number + 53) % entries.size] }
        val d4 = distractorsPool.getOrElse(3) { entries[(entry.number + 71) % entries.size] }

        // Lesson 3: Struktur Kalimat & Pelafalan Lengkap (5 distinct sub-questions)
        val l3Id = "${courseId}_u${entry.number}_l3"
        val (builderAnswer3, bank3) = buildWordBuilderSetup(
            phraseSource = entry.sentence,
            phoneticSource = entry.sentencePhonetic,
            usePhoneticTokens = usePhoneticTokens,
            distractorPhrases = listOf(
                if (usePhoneticTokens) d1.phonetic else d1.phrase,
                if (usePhoneticTokens) d2.phonetic else d2.phrase,
            ),
            seed = entry.number * 37,
        )
        val mcSentencePhonetic = distinctChoices(
            correct = entry.sentencePhonetic,
            candidates = listOf(d1.sentencePhonetic, d2.sentencePhonetic, d3.sentencePhonetic, d4.sentencePhonetic),
            seed = entry.number * 41,
        )
        val mcReplyPhonetic = distinctChoices(
            correct = entry.replyPhonetic,
            candidates = listOf(d1.replyPhonetic, d2.replyPhonetic, d3.replyPhonetic, d4.replyPhonetic),
            seed = entry.number * 43,
        )
        val mcGrammar = distinctChoices(
            correct = entry.grammarTip,
            candidates = listOf(d1.grammarTip, d2.grammarTip, d3.grammarTip, d4.grammarTip),
            seed = entry.number * 47,
        )
        val replySource = if (usePhoneticTokens) entry.replyPhonetic else entry.replyPhrase
        val replyTokens = cleanBuilderTokens(replySource)
        val longestReplyToken = replyTokens.maxByOrNull { it.length }.orEmpty()
        val canMaskReply = replyTokens.size >= 2 && longestReplyToken.isNotBlank() && replySource.contains(longestReplyToken)
        val l3BlankTarget = if (canMaskReply) longestReplyToken else entry.blankAnswer
        val l3BlankPrompt = if (canMaskReply) {
            "Lengkapi respons berikut: \"${replySource.replaceFirst(longestReplyToken, "___")}\" (${entry.replyId})"
        } else {
            "Pilih kata tepat pada konteks \"${entry.sentenceId}\": ${entry.blankBefore}${entry.blankAfter}"
        }
        val l3FillOpts = distinctChoices(
            correct = l3BlankTarget,
            candidates = (cleanBuilderTokens(if (usePhoneticTokens) d1.replyPhonetic else d1.replyPhrase) +
                cleanBuilderTokens(if (usePhoneticTokens) d2.replyPhonetic else d2.replyPhrase) +
                cleanBuilderTokens(if (usePhoneticTokens) d3.replyPhonetic else d3.replyPhrase) +
                entry.blankDistractors)
                .filter { it.length >= 2 },
            seed = entry.number * 53,
        )

        val l3 = Lesson(
            id = l3Id,
            courseId = courseId,
            unitTitle = unitTitle,
            orderInCourse = startingOrder,
            title = "Struktur & Pelafalan: ${entry.unitTopicTitle}",
            subtitle = "Merangkai kalimat utuh dan memahami aturan penggunaan",
            durationMinutes = 5,
            xpReward = xpBase + 5,
            isFreeByDefault = false,
            categoryTag = entry.categoryTag,
            questions = listOf(
                QuizQuestion(
                    id = "${l3Id}_q1",
                    type = QuestionType.WORD_BUILDER,
                    promptIndonesia = "Susun kalimat utuh: \"${entry.sentenceId}\"",
                    targetPhrase = entry.sentence,
                    phoneticHint = entry.sentencePhonetic,
                    options = emptyList(),
                    correctAnswer = builderAnswer3,
                    wordBank = bank3,
                    grammarTip = entry.grammarTip,
                ),
                QuizQuestion(
                    id = "${l3Id}_q2",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Pilih cara baca yang akurat untuk kalimat \"${entry.sentence}\":",
                    targetPhrase = entry.sentence,
                    phoneticHint = "Arti: ${entry.sentenceId}",
                    options = mcSentencePhonetic.first,
                    correctAnswer = entry.sentencePhonetic,
                    grammarTip = "Baca per suku kata: ${entry.sentencePhonetic}.",
                ),
                QuizQuestion(
                    id = "${l3Id}_q3",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Pilih pelafalan yang tepat untuk respons \"${entry.replyPhrase}\":",
                    targetPhrase = entry.replyPhrase,
                    phoneticHint = "Arti: ${entry.replyId}",
                    options = mcReplyPhonetic.first,
                    correctAnswer = entry.replyPhonetic,
                    grammarTip = "Latih respons \"${entry.replyPhrase}\" dengan ritme natural.",
                ),
                QuizQuestion(
                    id = "${l3Id}_q4",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Manakah catatan penggunaan yang paling sesuai untuk \"${entry.phrase}\"?",
                    targetPhrase = entry.phrase,
                    phoneticHint = entry.phonetic,
                    options = mcGrammar.first,
                    correctAnswer = entry.grammarTip,
                    grammarTip = entry.grammarTip,
                ),
                QuizQuestion(
                    id = "${l3Id}_q5",
                    type = QuestionType.FILL_BLANK,
                    promptIndonesia = l3BlankPrompt,
                    targetPhrase = entry.replyPhrase,
                    phoneticHint = entry.replyPhonetic,
                    options = l3FillOpts.first,
                    correctAnswer = l3BlankTarget,
                    grammarTip = "Respons lengkap: \"${entry.replyPhrase}\" (${entry.replyId}).",
                ),
            ),
        )

        // Lesson 4: Ekspresi Pendukung Tema (5 distinct sub-questions from companion 1)
        val l4Id = "${courseId}_u${entry.number}_l4"
        val (builderAnswer4, bank4) = buildWordBuilderSetup(
            phraseSource = comp1.phrase,
            phoneticSource = comp1.phonetic,
            usePhoneticTokens = usePhoneticTokens,
            distractorPhrases = listOf(
                if (usePhoneticTokens) d1.phonetic else d1.phrase,
                if (usePhoneticTokens) d2.phonetic else d2.phrase,
            ),
            seed = entry.number * 59,
        )
        val mc4Meaning = distinctChoices(
            correct = comp1.meaningId,
            candidates = listOf(d1.meaningId, d2.meaningId, d3.meaningId, d4.meaningId),
            seed = entry.number * 61,
        )
        val mc4Fill = distinctChoices(
            correct = comp1.blankAnswer,
            candidates = comp1.blankDistractors + listOf(d1.blankAnswer, d2.blankAnswer),
            seed = entry.number * 67,
        )
        val mc4Phrase = distinctChoices(
            correct = comp1.phrase,
            candidates = listOf(d1.phrase, d2.phrase, d3.phrase, d4.phrase),
            seed = entry.number * 71,
        )
        val mc4Phonetic = distinctChoices(
            correct = comp1.phonetic,
            candidates = listOf(d1.phonetic, d2.phonetic, d3.phonetic, d4.phonetic),
            seed = entry.number * 73,
        )
        val l4 = Lesson(
            id = l4Id,
            courseId = courseId,
            unitTitle = unitTitle,
            orderInCourse = startingOrder + 1,
            title = "Ekspresi Terkait: ${comp1.unitTopicTitle}",
            subtitle = "Memperluas kosakata pendamping tema Unit ${entry.number}",
            durationMinutes = 4,
            xpReward = xpBase + 5,
            isFreeByDefault = false,
            categoryTag = entry.categoryTag,
            questions = listOf(
                QuizQuestion(
                    id = "${l4Id}_q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti ungkapan pendukung berikut dalam Bahasa Indonesia?",
                    targetPhrase = comp1.phrase,
                    phoneticHint = comp1.phonetic,
                    options = mc4Meaning.first,
                    correctAnswer = comp1.meaningId,
                    grammarTip = comp1.grammarTip,
                ),
                QuizQuestion(
                    id = "${l4Id}_q2",
                    type = QuestionType.WORD_BUILDER,
                    promptIndonesia = "Susun ungkapan pendukung: \"${comp1.meaningId}\"",
                    targetPhrase = comp1.phrase,
                    phoneticHint = comp1.phonetic,
                    options = emptyList(),
                    correctAnswer = builderAnswer4,
                    wordBank = bank4,
                    grammarTip = comp1.grammarTip,
                ),
                QuizQuestion(
                    id = "${l4Id}_q3",
                    type = QuestionType.FILL_BLANK,
                    promptIndonesia = "${comp1.blankBefore}${comp1.blankAfter}",
                    targetPhrase = comp1.sentence,
                    phoneticHint = comp1.sentencePhonetic,
                    options = mc4Fill.first,
                    correctAnswer = comp1.blankAnswer,
                    grammarTip = comp1.grammarTip,
                ),
                QuizQuestion(
                    id = "${l4Id}_q4",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Ungkapan $courseLabel manakah yang berarti \"${comp1.meaningId}\"?",
                    targetPhrase = comp1.phrase,
                    phoneticHint = comp1.phonetic,
                    options = mc4Phrase.first,
                    correctAnswer = comp1.phrase,
                    grammarTip = "Frasa yang tepat adalah \"${comp1.phrase}\" (${comp1.phonetic}).",
                ),
                QuizQuestion(
                    id = "${l4Id}_q5",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Pilih pelafalan yang tepat untuk \"${comp1.phrase}\":",
                    targetPhrase = comp1.phrase,
                    phoneticHint = "Arti: ${comp1.meaningId}",
                    options = mc4Phonetic.first,
                    correctAnswer = comp1.phonetic,
                    grammarTip = "Ikuti pelafalan: ${comp1.phonetic}.",
                ),
            ),
        )

        // Lesson 5: Simulasi Percakapan Lanjutan (5 distinct sub-questions from companion 2)
        val l5Id = "${courseId}_u${entry.number}_l5"
        val (builderAnswer5, bank5) = buildWordBuilderSetup(
            phraseSource = comp2.replyPhrase,
            phoneticSource = comp2.replyPhonetic,
            usePhoneticTokens = usePhoneticTokens,
            distractorPhrases = listOf(
                if (usePhoneticTokens) d2.phonetic else d2.phrase,
                if (usePhoneticTokens) d3.phonetic else d3.phrase,
            ),
            seed = entry.number * 79,
        )
        val mc5Sentence = distinctChoices(
            correct = comp2.sentenceId,
            candidates = listOf(d1.sentenceId, d2.sentenceId, d3.sentenceId, d4.sentenceId),
            seed = entry.number * 83,
        )
        val mc5Reply = distinctChoices(
            correct = comp2.replyPhrase,
            candidates = listOf(d1.replyPhrase, d2.replyPhrase, d3.replyPhrase, d4.replyPhrase),
            seed = entry.number * 89,
        )
        val mc5ReplyId = distinctChoices(
            correct = comp2.replyId,
            candidates = listOf(d1.replyId, d2.replyId, d3.replyId, d4.replyId),
            seed = entry.number * 97,
        )
        val mc5Fill = distinctChoices(
            correct = comp2.blankAnswer,
            candidates = comp2.blankDistractors + listOf(d2.blankAnswer, d3.blankAnswer),
            seed = entry.number * 101,
        )
        val l5 = Lesson(
            id = l5Id,
            courseId = courseId,
            unitTitle = unitTitle,
            orderInCourse = startingOrder + 2,
            title = "Simulasi Situasi: ${comp2.unitTopicTitle}",
            subtitle = "Melatih kelancaran dialog dalam situasi pelengkap",
            durationMinutes = 5,
            xpReward = xpBase + 10,
            isFreeByDefault = false,
            categoryTag = entry.categoryTag,
            questions = listOf(
                QuizQuestion(
                    id = "${l5Id}_q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Terjemahkan kalimat percakapan lanjutan berikut:",
                    targetPhrase = comp2.sentence,
                    phoneticHint = comp2.sentencePhonetic,
                    options = mc5Sentence.first,
                    correctAnswer = comp2.sentenceId,
                    grammarTip = comp2.grammarTip,
                ),
                QuizQuestion(
                    id = "${l5Id}_q2",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Pilih respons yang paling pas untuk: \"${comp2.sentenceId}\"",
                    targetPhrase = comp2.replyPhrase,
                    phoneticHint = comp2.replyPhonetic,
                    options = mc5Reply.first,
                    correctAnswer = comp2.replyPhrase,
                    grammarTip = "Arti respons: \"${comp2.replyId}\".",
                ),
                QuizQuestion(
                    id = "${l5Id}_q3",
                    type = QuestionType.WORD_BUILDER,
                    promptIndonesia = "Susun balasan alami: \"${comp2.replyId}\"",
                    targetPhrase = comp2.replyPhrase,
                    phoneticHint = comp2.replyPhonetic,
                    options = emptyList(),
                    correctAnswer = builderAnswer5,
                    wordBank = bank5,
                    grammarTip = comp2.grammarTip,
                ),
                QuizQuestion(
                    id = "${l5Id}_q4",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Jika lawan bicara menjawab \"${comp2.replyPhrase}\", apa artinya?",
                    targetPhrase = comp2.replyPhrase,
                    phoneticHint = comp2.replyPhonetic,
                    options = mc5ReplyId.first,
                    correctAnswer = comp2.replyId,
                    grammarTip = "\"${comp2.replyPhrase}\" bermakna \"${comp2.replyId}\".",
                ),
                QuizQuestion(
                    id = "${l5Id}_q5",
                    type = QuestionType.FILL_BLANK,
                    promptIndonesia = "${comp2.blankBefore}${comp2.blankAfter}",
                    targetPhrase = comp2.sentence,
                    phoneticHint = comp2.sentencePhonetic,
                    options = mc5Fill.first,
                    correctAnswer = comp2.blankAnswer,
                    grammarTip = comp2.grammarTip,
                ),
            ),
        )

        // Lesson 6: Ulasan & Tantangan Unit (5 distinct synthesis sub-questions)
        val l6Id = "${courseId}_u${entry.number}_l6"
        val (builderAnswer6, bank6) = buildWordBuilderSetup(
            phraseSource = comp2.sentence,
            phoneticSource = comp2.sentencePhonetic,
            usePhoneticTokens = usePhoneticTokens,
            distractorPhrases = listOf(
                if (usePhoneticTokens) d3.phonetic else d3.phrase,
                if (usePhoneticTokens) d4.phonetic else d4.phrase,
            ),
            seed = entry.number * 103,
        )
        val mc6Comp1SentPhon = distinctChoices(
            correct = comp1.sentencePhonetic,
            candidates = listOf(d1.sentencePhonetic, d2.sentencePhonetic, d3.sentencePhonetic, d4.sentencePhonetic),
            seed = entry.number * 107,
        )
        val mc6Comp1SentId = distinctChoices(
            correct = comp1.sentenceId,
            candidates = listOf(d1.sentenceId, d2.sentenceId, d3.sentenceId, d4.sentenceId),
            seed = entry.number * 109,
        )
        val mc6Comp1Reply = distinctChoices(
            correct = comp1.replyPhrase,
            candidates = listOf(d1.replyPhrase, d2.replyPhrase, d3.replyPhrase, d4.replyPhrase),
            seed = entry.number * 113,
        )
        val mc6Comp2Phrase = distinctChoices(
            correct = comp2.phrase,
            candidates = listOf(d1.phrase, d2.phrase, d3.phrase, d4.phrase),
            seed = entry.number * 127,
        )
        val l6 = Lesson(
            id = l6Id,
            courseId = courseId,
            unitTitle = unitTitle,
            orderInCourse = startingOrder + 3,
            title = "Tantangan Unit ${entry.number}: ${entry.unitTopicTitle}",
            subtitle = "Evaluasi menyeluruh sebelum membuka Unit berikutnya",
            durationMinutes = 5,
            xpReward = xpBase + 15,
            isFreeByDefault = false,
            categoryTag = entry.categoryTag,
            questions = listOf(
                QuizQuestion(
                    id = "${l6Id}_q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Pilih cara membaca kalimat \"${comp1.sentence}\" secara tepat:",
                    targetPhrase = comp1.sentence,
                    phoneticHint = "Arti: ${comp1.sentenceId}",
                    options = mc6Comp1SentPhon.first,
                    correctAnswer = comp1.sentencePhonetic,
                    grammarTip = "Latih intonasi sesuai panduan: ${comp1.sentencePhonetic}.",
                ),
                QuizQuestion(
                    id = "${l6Id}_q2",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa makna kalimat lengkap \"${comp1.sentence}\"?",
                    targetPhrase = comp1.sentence,
                    phoneticHint = comp1.sentencePhonetic,
                    options = mc6Comp1SentId.first,
                    correctAnswer = comp1.sentenceId,
                    grammarTip = comp1.grammarTip,
                ),
                QuizQuestion(
                    id = "${l6Id}_q3",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Bagaimana Anda membalas setelah mendengar \"${comp1.sentence}\"?",
                    targetPhrase = comp1.replyPhrase,
                    phoneticHint = comp1.replyPhonetic,
                    options = mc6Comp1Reply.first,
                    correctAnswer = comp1.replyPhrase,
                    grammarTip = "Balasan tersebut berarti \"${comp1.replyId}\".",
                ),
                QuizQuestion(
                    id = "${l6Id}_q4",
                    type = QuestionType.WORD_BUILDER,
                    promptIndonesia = "Rangkai kalimat tantangan Unit ${entry.number}: \"${comp2.sentenceId}\"",
                    targetPhrase = comp2.sentence,
                    phoneticHint = comp2.sentencePhonetic,
                    options = emptyList(),
                    correctAnswer = builderAnswer6,
                    wordBank = bank6,
                    grammarTip = comp2.grammarTip,
                ),
                QuizQuestion(
                    id = "${l6Id}_q5",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Pilih ungkapan $courseLabel yang tepat untuk \"${comp2.meaningId}\":",
                    targetPhrase = comp2.phrase,
                    phoneticHint = comp2.phonetic,
                    options = mc6Comp2Phrase.first,
                    correctAnswer = comp2.phrase,
                    grammarTip = "Ungkapan kunci: \"${comp2.phrase}\" (${comp2.phonetic}).",
                ),
            ),
        )

        return listOf(l3, l4, l5, l6)
    }

    fun buildStarterUnitExtraLessons(
        courseId: String,
        entries: List<CuratedTopicEntry>,
        unitNumber: Int,
        startingOrder: Int,
    ): List<Lesson> {
        val entry = entries.firstOrNull { it.number == unitNumber } ?: return emptyList()
        return buildExtraLessons3To6ForEntry(
            courseId = courseId,
            entry = entry,
            entries = entries,
            startingOrder = startingOrder,
        )
    }

    fun buildExpansionLessons(
        courseId: String,
        entries: List<CuratedTopicEntry>,
        startingOrder: Int,
    ): List<Lesson> {
        val result = mutableListOf<Lesson>()
        var orderCounter = startingOrder
        val usePhoneticTokens = courseId == "ja" || courseId == "zh"
        val courseLabel = when (courseId) {
            "en" -> "Bahasa Inggris"
            "ja" -> "Bahasa Jepang"
            "zh" -> "Bahasa Mandarin"
            else -> "target"
        }

        entries.filter { it.number >= 4 }.forEach { entry ->
            val prev1 = entries[(entry.number + 11) % entries.size]
            val prev2 = entries[(entry.number + 27) % entries.size]
            val prev3 = entries[(entry.number + 43) % entries.size]
            val prev4 = entries[(entry.number + 61) % entries.size]
            val unitTitle = "Unit ${entry.number} · ${entry.unitTopicTitle}"
            val xpBase = 40 + ((entry.number - 1) % 6) * 5

            // Lesson 1: Kosakata & Pola Kalimat (5 distinct questions)
            val l1Id = "${courseId}_u${entry.number}_l1"
            val (builderAnswer1, bank1) = buildWordBuilderSetup(
                phraseSource = entry.phrase,
                phoneticSource = entry.phonetic,
                usePhoneticTokens = usePhoneticTokens,
                distractorPhrases = listOf(if (usePhoneticTokens) prev1.phonetic else prev1.phrase),
                seed = entry.number * 7,
            )

            val mc1 = distinctChoices(
                correct = entry.meaningId,
                candidates = listOf(prev1.meaningId, prev2.meaningId, prev3.meaningId, prev4.meaningId),
                seed = entry.number * 3,
            )
            val mcFill = distinctChoices(
                correct = entry.blankAnswer,
                candidates = entry.blankDistractors + listOf(prev1.blankAnswer, prev2.blankAnswer),
                seed = entry.number * 5,
            )
            val mcReversePhrase = distinctChoices(
                correct = entry.phrase,
                candidates = listOf(prev1.phrase, prev2.phrase, prev3.phrase, prev4.phrase),
                seed = entry.number * 17,
            )
            val mcPhonetic = distinctChoices(
                correct = entry.phonetic,
                candidates = listOf(prev1.phonetic, prev2.phonetic, prev3.phonetic, prev4.phonetic),
                seed = entry.number * 23,
            )

            result.add(
                Lesson(
                    id = l1Id,
                    courseId = courseId,
                    unitTitle = unitTitle,
                    orderInCourse = orderCounter++,
                    title = "Kosakata Inti: ${entry.unitTopicTitle}",
                    subtitle = "Menguasai frasa \"${entry.meaningId}\"",
                    durationMinutes = 4 + (entry.number % 2),
                    xpReward = xpBase,
                    isFreeByDefault = false,
                    categoryTag = entry.categoryTag,
                    questions = listOf(
                        QuizQuestion(
                            id = "${l1Id}_q1",
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptIndonesia = "Apa arti ungkapan berikut dalam Bahasa Indonesia?",
                            targetPhrase = entry.phrase,
                            phoneticHint = entry.phonetic,
                            options = mc1.first,
                            correctAnswer = entry.meaningId,
                            grammarTip = entry.grammarTip,
                        ),
                        QuizQuestion(
                            id = "${l1Id}_q2",
                            type = QuestionType.WORD_BUILDER,
                            promptIndonesia = "Susun ungkapan: \"${entry.meaningId}\"",
                            targetPhrase = entry.phrase,
                            phoneticHint = entry.phonetic,
                            options = emptyList(),
                            correctAnswer = builderAnswer1,
                            wordBank = bank1,
                            grammarTip = entry.grammarTip,
                        ),
                        QuizQuestion(
                            id = "${l1Id}_q3",
                            type = QuestionType.FILL_BLANK,
                            promptIndonesia = "${entry.blankBefore}${entry.blankAfter}",
                            targetPhrase = entry.sentence,
                            phoneticHint = entry.sentencePhonetic,
                            options = mcFill.first,
                            correctAnswer = entry.blankAnswer,
                            grammarTip = entry.grammarTip,
                        ),
                        QuizQuestion(
                            id = "${l1Id}_q4",
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptIndonesia = "Ungkapan $courseLabel manakah yang berarti \"${entry.meaningId}\"?",
                            targetPhrase = entry.phrase,
                            phoneticHint = entry.phonetic,
                            options = mcReversePhrase.first,
                            correctAnswer = entry.phrase,
                            grammarTip = "Frasa yang tepat adalah \"${entry.phrase}\" (${entry.phonetic}).",
                        ),
                        QuizQuestion(
                            id = "${l1Id}_q5",
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptIndonesia = "Pilih cara baca / pelafalan yang tepat untuk \"${entry.phrase}\":",
                            targetPhrase = entry.phrase,
                            phoneticHint = "Arti: ${entry.meaningId}",
                            options = mcPhonetic.first,
                            correctAnswer = entry.phonetic,
                            grammarTip = "Ucapkan perlahan mengikuti panduan: ${entry.phonetic}.",
                        ),
                    ),
                )
            )

            // Lesson 2: Praktik Dialog & Situasi Nyata (5 distinct questions)
            val l2Id = "${courseId}_u${entry.number}_l2"
            val (builderAnswer2, bank2) = buildWordBuilderSetup(
                phraseSource = entry.replyPhrase,
                phoneticSource = entry.replyPhonetic,
                usePhoneticTokens = usePhoneticTokens,
                distractorPhrases = listOf(if (usePhoneticTokens) prev2.phonetic else prev2.phrase),
                seed = entry.number * 11,
            )

            val mcSentence = distinctChoices(
                correct = entry.sentenceId,
                candidates = listOf(prev1.sentenceId, prev2.sentenceId, prev3.sentenceId, prev4.sentenceId),
                seed = entry.number * 13,
            )
            val mcReply = distinctChoices(
                correct = entry.replyPhrase,
                candidates = listOf(prev1.replyPhrase, prev2.replyPhrase, prev3.replyPhrase, prev4.replyPhrase),
                seed = entry.number * 19,
            )
            val mcReplyMeaning = distinctChoices(
                correct = entry.replyId,
                candidates = listOf(prev1.replyId, prev2.replyId, prev3.replyId, prev4.replyId),
                seed = entry.number * 29,
            )
            val mcSentenceTarget = distinctChoices(
                correct = entry.sentence,
                candidates = listOf(prev1.sentence, prev2.sentence, prev3.sentence, prev4.sentence),
                seed = entry.number * 31,
            )

            result.add(
                Lesson(
                    id = l2Id,
                    courseId = courseId,
                    unitTitle = unitTitle,
                    orderInCourse = orderCounter++,
                    title = "Dialog Praktis: ${entry.unitTopicTitle}",
                    subtitle = "Merespons percakapan nyata secara natural",
                    durationMinutes = 5,
                    xpReward = xpBase + 5,
                    isFreeByDefault = false,
                    categoryTag = entry.categoryTag,
                    questions = listOf(
                        QuizQuestion(
                            id = "${l2Id}_q1",
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptIndonesia = "Pahami kalimat percakapan berikut:",
                            targetPhrase = entry.sentence,
                            phoneticHint = entry.sentencePhonetic,
                            options = mcSentence.first,
                            correctAnswer = entry.sentenceId,
                            grammarTip = entry.grammarTip,
                        ),
                        QuizQuestion(
                            id = "${l2Id}_q2",
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptIndonesia = "Pilih balasan yang tepat untuk: \"${entry.sentenceId}\"",
                            targetPhrase = entry.replyPhrase,
                            phoneticHint = entry.replyPhonetic,
                            options = mcReply.first,
                            correctAnswer = entry.replyPhrase,
                            grammarTip = "Arti balasan: \"${entry.replyId}\"",
                        ),
                        QuizQuestion(
                            id = "${l2Id}_q3",
                            type = QuestionType.WORD_BUILDER,
                            promptIndonesia = "Susun balasan sopan: \"${entry.replyId}\"",
                            targetPhrase = entry.replyPhrase,
                            phoneticHint = entry.replyPhonetic,
                            options = emptyList(),
                            correctAnswer = builderAnswer2,
                            wordBank = bank2,
                            grammarTip = entry.grammarTip,
                        ),
                        QuizQuestion(
                            id = "${l2Id}_q4",
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptIndonesia = "Jika lawan bicara menjawab \"${entry.replyPhrase}\", apa artinya?",
                            targetPhrase = entry.replyPhrase,
                            phoneticHint = entry.replyPhonetic,
                            options = mcReplyMeaning.first,
                            correctAnswer = entry.replyId,
                            grammarTip = "Respons \"${entry.replyPhrase}\" berarti \"${entry.replyId}\".",
                        ),
                        QuizQuestion(
                            id = "${l2Id}_q5",
                            type = QuestionType.MULTIPLE_CHOICE,
                            promptIndonesia = "Bagaimana mengatakan \"${entry.sentenceId}\" dalam $courseLabel?",
                            targetPhrase = entry.sentence,
                            phoneticHint = entry.sentencePhonetic,
                            options = mcSentenceTarget.first,
                            correctAnswer = entry.sentence,
                            grammarTip = "Kalimat lengkap: \"${entry.sentence}\" (${entry.sentencePhonetic}).",
                        ),
                    ),
                )
            )

            // Lessons 3..6 for full 6 lessons x 5 sub-questions = 30 sub-questions per unit
            val extraLessons = buildExtraLessons3To6ForEntry(
                courseId = courseId,
                entry = entry,
                entries = entries,
                startingOrder = orderCounter,
            )
            result.addAll(extraLessons)
            orderCounter += extraLessons.size
        }
        return result
    }

    fun buildExpansionModuleQuizzes(
        courseId: String,
        entries: List<CuratedTopicEntry>,
    ): List<ModuleQuiz> {
        return entries.filter { it.number >= 4 }.map { entry ->
            val prev1 = entries[(entry.number + 9) % entries.size]
            val prev2 = entries[(entry.number + 23) % entries.size]
            val prev3 = entries[(entry.number + 41) % entries.size]
            val quizId = "quiz_${courseId}_u${entry.number}"
            val unitTitle = "Unit ${entry.number} · ${entry.unitTopicTitle}"

            val q1Opts = distinctChoices(
                correct = entry.meaningId,
                candidates = listOf(prev1.meaningId, prev2.meaningId, prev3.meaningId),
                seed = entry.number * 29,
            )
            val q2Opts = distinctChoices(
                correct = entry.phrase,
                candidates = listOf(prev1.phrase, prev2.phrase, prev3.phrase),
                seed = entry.number * 31,
            )
            val q3Opts = distinctChoices(
                correct = entry.replyId,
                candidates = listOf(prev1.replyId, prev2.replyId, prev3.replyId),
                seed = entry.number * 37,
            )
            val q4Opts = distinctChoices(
                correct = entry.blankAnswer,
                candidates = entry.blankDistractors,
                seed = entry.number * 41,
            )
            val q5Opts = distinctChoices(
                correct = entry.sentenceId,
                candidates = listOf(prev1.sentenceId, prev2.sentenceId, prev3.sentenceId),
                seed = entry.number * 47,
            )

            ModuleQuiz(
                id = quizId,
                courseId = courseId,
                unitTitle = unitTitle,
                title = "Kuis Akhir Modul ${entry.number}: ${entry.unitTopicTitle}",
                subtitle = "Evaluasi kosakata, tata kalimat, dan dialog Unit ${entry.number}",
                xpBonus = 50 + ((entry.number - 1) % 6) * 5,
                questions = listOf(
                    ModuleQuizQuestion(
                        id = "${quizId}_q1",
                        promptIndonesia = "Apa arti ungkapan \"${entry.phrase}\"?",
                        targetPhrase = entry.phrase,
                        phoneticHint = entry.phonetic,
                        options = q1Opts.first,
                        correctIndex = q1Opts.second,
                        explanationIndonesia = entry.grammarTip,
                    ),
                    ModuleQuizQuestion(
                        id = "${quizId}_q2",
                        promptIndonesia = "Ungkapan manakah yang paling tepat untuk menyatakan \"${entry.meaningId}\"?",
                        targetPhrase = entry.phrase,
                        phoneticHint = entry.phonetic,
                        options = q2Opts.first,
                        correctIndex = q2Opts.second,
                        explanationIndonesia = "Gunakan \"${entry.phrase}\" (${entry.phonetic}).",
                    ),
                    ModuleQuizQuestion(
                        id = "${quizId}_q3",
                        promptIndonesia = "Jika lawan bicara merespons \"${entry.replyPhrase}\", apa maksudnya?",
                        targetPhrase = entry.replyPhrase,
                        phoneticHint = entry.replyPhonetic,
                        options = q3Opts.first,
                        correctIndex = q3Opts.second,
                        explanationIndonesia = "\"${entry.replyPhrase}\" berarti \"${entry.replyId}\".",
                    ),
                    ModuleQuizQuestion(
                        id = "${quizId}_q4",
                        promptIndonesia = entry.blankBefore,
                        targetPhrase = entry.sentence,
                        phoneticHint = entry.sentencePhonetic,
                        options = q4Opts.first,
                        correctIndex = q4Opts.second,
                        explanationIndonesia = entry.grammarTip,
                    ),
                    ModuleQuizQuestion(
                        id = "${quizId}_q5",
                        promptIndonesia = "Apa terjemahan kalimat dialog \"${entry.sentence}\"?",
                        targetPhrase = entry.sentence,
                        phoneticHint = entry.sentencePhonetic,
                        options = q5Opts.first,
                        correctIndex = q5Opts.second,
                        explanationIndonesia = "Artinya adalah: \"${entry.sentenceId}\".",
                    ),
                ),
            )
        }
    }

    fun buildExpansionStories(
        courseId: String,
        entries: List<CuratedTopicEntry>,
        starterCount: Int,
    ): List<MiniStory> {
        val storyEntries = entries.drop(starterCount)
        return storyEntries.mapIndexed { idx, entry ->
            val orderNum = starterCount + idx + 1
            val prev = entries[(orderNum + 15) % entries.size]
            val next = entries[(orderNum + 33) % entries.size]
            val alt = entries[(orderNum + 51) % entries.size]

            val (speaker1, speaker2) = when (orderNum % 4) {
                0 -> "Kamu" to "Staf"
                1 -> "Rekan" to "Kamu"
                2 -> "Kamu" to "Pemandu"
                else -> "Tuan Rumah" to "Kamu"
            }

            val dialogues = listOf(
                StoryDialogueLine(
                    speaker = speaker1,
                    targetText = entry.sentence,
                    phoneticHint = entry.sentencePhonetic,
                    translationIndonesia = entry.sentenceId,
                ),
                StoryDialogueLine(
                    speaker = speaker2,
                    targetText = entry.replyPhrase,
                    phoneticHint = entry.replyPhonetic,
                    translationIndonesia = entry.replyId,
                ),
                StoryDialogueLine(
                    speaker = speaker1,
                    targetText = entry.phrase,
                    phoneticHint = entry.phonetic,
                    translationIndonesia = entry.meaningId,
                ),
            )

            val quizOpts = distinctChoices(
                correct = entry.replyId,
                candidates = listOf(prev.replyId, next.replyId, alt.replyId),
                seed = orderNum * 43,
            )

            MiniStory(
                id = "story_${courseId}_$orderNum",
                courseId = courseId,
                orderInCourse = orderNum,
                theme = entry.unitTopicTitle,
                title = "Cerita $orderNum: ${entry.unitTopicTitle}",
                summary = "${entry.sentenceId} Fokus frasa: \"${entry.meaningId}\".",
                durationMinutes = 3 + (orderNum % 3),
                xpReward = 35 + (orderNum % 4) * 5,
                isFreeByDefault = orderNum <= 3,
                unlockCoinCost = if (orderNum <= 3) 0 else 15 + ((orderNum % 4) * 5),
                dialogues = dialogues,
                quiz = StoryQuestion(
                    promptIndonesia = "Berdasarkan dialog di atas, bagaimana respons $speaker2 setelah mendengar \"${entry.sentenceId}\"?",
                    options = quizOpts.first,
                    correctIndex = quizOpts.second,
                    explanationIndonesia = "$speaker2 menjawab: \"${entry.replyPhrase}\" yang berarti \"${entry.replyId}\". ${entry.grammarTip}",
                ),
            )
        }
    }

    private fun illustrationForCategory(category: FlashcardCategory, index: Int): Int {
        return when (category) {
            FlashcardCategory.GREETINGS -> if (index % 2 == 0) R.drawable.img_flashcard_greetings else R.drawable.img_hero_garden
            FlashcardCategory.CAFE -> R.drawable.img_flashcard_cafe
            FlashcardCategory.TRAVEL -> R.drawable.img_flashcard_travel
            FlashcardCategory.CONVERSATION -> R.drawable.img_flashcard_conversation
            FlashcardCategory.ALL -> R.drawable.img_flashcard_greetings
        }
    }

    fun buildFull100Flashcards(
        courseId: String,
        starterCards: List<FlashcardItem>,
        entries: List<CuratedTopicEntry>,
    ): List<FlashcardItem> {
        val result = starterCards.toMutableList()
        val seenWords = starterCards.map { it.frontWord.lowercase() }.toMutableSet()
        var cardNumber = starterCards.size + 1

        for (entry in entries) {
            if (result.size >= 100) break
            if (seenWords.add(entry.phrase.lowercase())) {
                val assignedNumber = cardNumber++
                result.add(
                    FlashcardItem(
                        id = "fc_${courseId}_$assignedNumber",
                        courseId = courseId,
                        category = entry.category,
                        frontWord = entry.phrase,
                        phonetic = entry.phonetic,
                        meaningIndonesia = entry.meaningId,
                        exampleTarget = entry.sentence,
                        exampleIndonesia = entry.sentenceId,
                        culturalNote = entry.grammarTip,
                        illustrationRes = illustrationForCategory(entry.category, assignedNumber),
                    )
                )
            }
        }

        // Fill up to exact 100 if any starter phrase overlapped by using unique replyPhrase items
        for (entry in entries) {
            if (result.size >= 100) break
            if (seenWords.add(entry.replyPhrase.lowercase())) {
                val assignedNumber = cardNumber++
                result.add(
                    FlashcardItem(
                        id = "fc_${courseId}_$assignedNumber",
                        courseId = courseId,
                        category = entry.category,
                        frontWord = entry.replyPhrase,
                        phonetic = entry.replyPhonetic,
                        meaningIndonesia = entry.replyId,
                        exampleTarget = entry.sentence,
                        exampleIndonesia = entry.sentenceId,
                        culturalNote = entry.grammarTip,
                        illustrationRes = illustrationForCategory(entry.category, assignedNumber),
                    )
                )
            }
        }

        return result
    }
}
