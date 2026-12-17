package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.FlashcardProgressEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.repository.LingoBloomRepository
import com.example.model.CourseLanguage
import com.example.model.CurriculumCatalog
import com.example.model.Lesson
import com.example.model.QuestionType
import com.example.model.QuizQuestion
import com.example.ui.LingoBloomUiState
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.screens.LessonPlayerScreen
import com.example.ui.theme.LingoBloomTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: AppDatabase
    private lateinit var repo: LingoBloomRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = LingoBloomRepository(db.lingoBloomDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app name matches LingoBloom`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("LingoBloom", appName)
    }

    @Test
    fun `username ad unlock and json export restore roundtrip`() = runTest {
        repo.ensureInitialized()
        repo.updateUsername("Nadia")
        repo.unlockLessonViaAd("en_u1_l2")
        repo.recordLessonCompletion("en_u1_l1", scorePercent = 100, xpEarned = 30, minutesSpent = 4)
        repo.recordFlashcardReview("fc_en_1", mastered = true)

        val exportedJson = repo.exportActivityToJson()
        assertTrue(exportedJson.contains("Nadia"))
        assertTrue(exportedJson.contains("en_u1_l2"))

        // Mutate state to different user and wipe progress
        repo.updateUsername("Sementara")
        val initialLessons = repo.lessonProgressFlow.first()
        assertTrue(initialLessons["en_u1_l2"]?.isUnlocked == true)

        // Restore from backup JSON
        val result = repo.restoreActivityFromJson(exportedJson)
        assertTrue(result.isSuccess)

        val restoredProfile = repo.profileFlow.first()
        val restoredLessons = repo.lessonProgressFlow.first()
        assertEquals("Nadia", restoredProfile.username)
        assertEquals(1, restoredProfile.adsWatchedCount)
        assertEquals(35, restoredProfile.xp) // 0 initial + 30 lesson + 5 flashcard
        assertTrue(restoredLessons["en_u1_l2"]?.isUnlocked == true)
        assertTrue(restoredLessons["en_u1_l2"]?.unlockedViaAd == true)
        assertFalse(restoredLessons["en_u2_l1"]?.isUnlocked == true)
    }

    @Test
    fun `fresh initialization starts completely empty and welcome screen requires new setup`() = runTest {
        repo.ensureInitialized()
        val initialProfile = repo.profileFlow.first()
        val initialLessons = repo.lessonProgressFlow.first()
        val initialStories = repo.storyProgressFlow.first()

        assertEquals("", initialProfile.username)
        assertFalse(initialProfile.hasCompletedUsernameSetup)
        assertEquals(0, initialProfile.xp)
        assertEquals(0, initialProfile.streakDays)
        assertEquals(0, initialProfile.coins)
        assertEquals(0, initialProfile.streakFreezes)
        assertEquals(0, initialLessons.values.count { it.isCompleted })
        assertEquals(0, initialStories.values.count { it.isCompleted })

        composeRule.setContent {
            LingoBloomTheme {
                com.example.ui.screens.WelcomeEntryScreen(
                    state = LingoBloomUiState(profile = initialProfile),
                    onEnterWithUsername = {},
                    onRestoreFromJsonAndEnter = {},
                    onNotifyMessage = {},
                )
            }
        }

        composeRule.mainClock.advanceTimeBy(400)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("entry_username_input")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("entry_continue_saved_button").assertDoesNotExist()
    }

    @Test
    fun `certificate card renders view-only canvas with user name and no download button`() {
        composeRule.setContent {
            LingoBloomTheme {
                com.example.ui.components.GraduationCertificateCard(
                    username = "RinaWijaya",
                    certificateHolderName = "",
                    certificateNameChangesUsed = 0,
                    certificateIssuedAtMs = 0L,
                    xp = 0,
                    streakDays = 0,
                    completedLessons = 0,
                    totalLessons = 100,
                    completedStories = 0,
                    totalStories = 100,
                    masteredFlashcards = 0,
                    totalFlashcards = 100,
                    passedQuizzes = 0,
                    totalQuizzes = 20,
                    averageScorePercent = 0,
                    courseName = "Inggris",
                )
            }
        }

        composeRule.onNodeWithTag("certificate_visual_preview").assertIsDisplayed()
        composeRule.onNodeWithTag("certificate_recipient_name_overlay", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals("RinaWijaya")
        composeRule.onNodeWithTag("view_certificate_fullscreen_btn").performClick()
        composeRule.onNodeWithTag("certificate_fullscreen_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("Unduh", substring = true).assertDoesNotExist()
    }

    @Test
    fun `every unit across all courses has 6 lessons with 5 distinct sub questions totaling 30 per unit`() {
        listOf("en", "ja", "zh").forEach { courseId ->
            val lessons = CurriculumCatalog.lessonsForCourse(courseId)
            assertEquals("Expected 600 lessons for $courseId", 600, lessons.size)
            assertEquals((1..600).toList(), lessons.map { it.orderInCourse })

            val byUnit = lessons.groupBy { it.unitTitle }
            assertEquals("Expected 100 units for $courseId", 100, byUnit.size)

            byUnit.forEach { (unitTitle, unitLessons) ->
                assertEquals("$courseId $unitTitle should have 6 lessons", 6, unitLessons.size)
                val unitQuestions = unitLessons.flatMap { it.questions }
                assertEquals("$courseId $unitTitle should have 30 sub-questions", 30, unitQuestions.size)

                unitLessons.forEach { lesson ->
                    assertEquals("${lesson.id} should have 5 sub-questions", 5, lesson.questions.size)
                    lesson.questions.forEach { q ->
                        assertTrue("${q.id} blank answer", q.correctAnswer.isNotBlank())
                        if (q.type == QuestionType.WORD_BUILDER) {
                            val expectedTokens = q.correctAnswer.split(Regex("\\s+")).filter { it.isNotBlank() }
                            assertTrue("${q.id} wordBank missing tokens", expectedTokens.all { it in q.wordBank })
                        } else {
                            assertTrue("${q.id} options should contain answer", q.correctAnswer in q.options)
                            assertEquals("${q.id} should have 4 distinct options", 4, q.options.distinct().size)
                        }
                    }
                }

                val uniqueSignatures = unitQuestions.map { q ->
                    listOf(q.type.name, q.promptIndonesia, q.targetPhrase, q.correctAnswer)
                }.toSet()
                assertEquals(
                    "$courseId $unitTitle has duplicate sub-questions",
                    30,
                    uniqueSignatures.size,
                )
            }
        }
    }

    @Test
    fun `admob configuration declares app open interstitial and rewarded test ids`() {
        val app = ApplicationProvider.getApplicationContext<LingoBloomApp>()
        val appId = app.getString(R.string.admob_app_id)
        assertTrue(appId.startsWith("ca-app-pub-") && appId.contains("~"))
        assertEquals(app.getString(R.string.admob_app_open_unit_id), app.container.adMobManager.appOpenUnitId)
        assertEquals(app.getString(R.string.admob_interstitial_unit_id), app.container.adMobManager.interstitialUnitId)
        assertEquals(app.getString(R.string.admob_rewarded_unit_id), app.container.adMobManager.rewardedUnitId)
        assertTrue(app.container.adMobManager.appOpenUnitId.startsWith("ca-app-pub-"))
        assertTrue(app.container.adMobManager.interstitialUnitId.startsWith("ca-app-pub-"))
        assertTrue(app.container.adMobManager.rewardedUnitId.startsWith("ca-app-pub-"))

        var interstitialDone = false
        app.container.adMobManager.showInterstitialIfReady(activity = null) {
            interstitialDone = true
        }
        assertTrue(interstitialDone)

        var fallbackTriggered = false
        app.container.rewardedAdController.showRewardedAd(
            activity = null,
            onRewardEarned = {},
            onDismissedWithoutReward = {},
            onUnavailableFallback = { fallbackTriggered = true },
        )
        assertTrue(fallbackTriggered)
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    @Test
    fun `returning user skips username entry screen on next launch`() = kotlinx.coroutines.runBlocking {
        val testDispatcher = kotlinx.coroutines.test.UnconfinedTestDispatcher()
        kotlinx.coroutines.Dispatchers.setMain(testDispatcher)
        val context = ApplicationProvider.getApplicationContext<Context>()
        val speechCoach = com.example.service.SpeechCoach(context)
        val adController = com.example.service.AdMobReadyRewardedAdController()
        val factory = com.example.ui.LingoBloomViewModel.Factory(
            repository = repo,
            speechCoach = speechCoach,
            rewardedAdController = adController,
        )

        try {
            val firstStore = androidx.lifecycle.ViewModelStore()
            try {
                // First launch: user has not completed username setup -> showEntryScreen = true
                val firstLaunchVm = androidx.lifecycle.ViewModelProvider(
                    firstStore,
                    factory,
                )[com.example.ui.LingoBloomViewModel::class.java]

                val firstState = kotlinx.coroutines.withTimeout(5_000L) {
                    firstLaunchVm.uiState.first { it.isSessionReady }
                }
                assertTrue(firstState.showEntryScreen)

                // User creates a username and enters the app
                firstLaunchVm.enterWithUsername("Khazara")
                val enteredState = kotlinx.coroutines.withTimeout(5_000L) {
                    firstLaunchVm.uiState.first { !it.showEntryScreen && it.profile.username == "Khazara" }
                }
                assertTrue(enteredState.profile.hasCompletedUsernameSetup)
            } finally {
                firstStore.clear()
            }

            val secondStore = androidx.lifecycle.ViewModelStore()
            try {
                // Simulated next-day relaunch with a fresh ViewModel instance reading from same Room DB
                val secondLaunchVm = androidx.lifecycle.ViewModelProvider(
                    secondStore,
                    factory,
                )[com.example.ui.LingoBloomViewModel::class.java]

                val returningState = kotlinx.coroutines.withTimeout(5_000L) {
                    secondLaunchVm.uiState.first { it.isSessionReady }
                }
                assertFalse(returningState.showEntryScreen)
                assertEquals("Khazara", returningState.profile.username)
            } finally {
                secondStore.clear()
            }
        } finally {
            speechCoach.release()
            kotlinx.coroutines.Dispatchers.resetMain()
        }
    }

    @Test
    fun `certificate requires all lessons and stories and allows one rename`() = runTest {
        repo.ensureInitialized()
        repo.updateUsername("budi_akun")

        // Before completing lessons & stories, setting certificate name must fail
        val earlyResult = repo.saveCertificateHolderName("Budi Santoso")
        assertTrue(earlyResult.isFailure)

        // Complete all 100 English lessons, but 0 stories -> still locked
        val enLessons = com.example.model.CurriculumCatalog.lessonsForCourse("en")
        enLessons.forEach { lesson ->
            db.lingoBloomDao().upsertLessonProgress(
                com.example.data.local.LessonProgressEntity(
                    lessonId = lesson.id,
                    isUnlocked = true,
                    isCompleted = true,
                    bestScorePercent = 95,
                    starsEarned = 3,
                )
            )
        }
        assertFalse(repo.isCourseCertificateUnlocked("en"))
        assertTrue(repo.saveCertificateHolderName("Budi Santoso").isFailure)

        // Complete all 100 English stories -> certificate unlocks!
        val enStories = com.example.model.StoryCatalog.storiesForCourse("en")
        enStories.forEach { story ->
            db.lingoBloomDao().upsertStoryProgress(
                com.example.data.local.StoryProgressEntity(
                    storyId = story.id,
                    isUnlocked = true,
                    isCompleted = true,
                )
            )
        }
        assertTrue(repo.isCourseCertificateUnlocked("en"))

        // Initial custom certificate name (separate from username "budi_akun")
        val initialSave = repo.saveCertificateHolderName("Budi Santoso")
        assertTrue(initialSave.isSuccess)
        var profile = repo.profileFlow.first()
        assertEquals("budi_akun", profile.username)
        assertEquals("Budi Santoso", profile.certificateHolderName)
        assertEquals(0, profile.certificateNameChangesUsed)

        // 1st rename allowed
        val firstRename = repo.saveCertificateHolderName("Budi Santoso, S.Kom")
        assertTrue(firstRename.isSuccess)
        profile = repo.profileFlow.first()
        assertEquals("Budi Santoso, S.Kom", profile.certificateHolderName)
        assertEquals(1, profile.certificateNameChangesUsed)

        // 2nd rename must be rejected (locked permanently after 1 change)
        val secondRename = repo.saveCertificateHolderName("Nama Lain")
        assertTrue(secondRename.isFailure)
        profile = repo.profileFlow.first()
        assertEquals("Budi Santoso, S.Kom", profile.certificateHolderName)
        assertEquals(1, profile.certificateNameChangesUsed)
    }

    @Test
    fun `sound preferences persist and legacy spanish selection migrates to mandarin`() = runTest {
        repo.ensureInitialized()
        repo.updatePreferences(
            username = "MeiLin",
            learningGoalNote = "Belajar Mandarin harian",
            dailyGoalMinutes = 30,
            ttsSpeedModeId = "standard",
            darkModeEnabled = true,
            soundEffectsEnabled = true,
            voicePitchStyleId = "calm",
            celebrationChimeStyleId = "sakura",
            autoPlayCompletionVoice = false,
        )
        repo.selectCourse("es")
        repo.ensureInitialized()

        val migrated = repo.profileFlow.first()
        assertEquals("zh", migrated.selectedCourseId)
        assertEquals(com.example.model.CourseLanguage.MANDARIN, com.example.model.CourseLanguage.fromId(migrated.selectedCourseId))
        assertEquals("calm", migrated.voicePitchStyleId)
        assertEquals("sakura", migrated.celebrationChimeStyleId)
        assertFalse(migrated.autoPlayCompletionVoice)

        val exported = repo.exportActivityToJson()
        repo.updatePreferences(
            username = "ResetTemp",
            learningGoalNote = "Sementara",
            dailyGoalMinutes = 10,
            ttsSpeedModeId = "fast",
            darkModeEnabled = false,
            soundEffectsEnabled = false,
            voicePitchStyleId = "bright",
            celebrationChimeStyleId = "crystal",
            autoPlayCompletionVoice = true,
        )
        val restore = repo.restoreActivityFromJson(exported)
        assertTrue(restore.isSuccess)
        val restored = repo.profileFlow.first()
        assertEquals("calm", restored.voicePitchStyleId)
        assertEquals("sakura", restored.celebrationChimeStyleId)
        assertFalse(restored.autoPlayCompletionVoice)
    }

    @Test
    fun `lesson player shows celebratory confetti only when all questions are answered correctly`() {
        val sampleLesson = Lesson(
            id = "test_confetti_lesson",
            courseId = "en",
            unitTitle = "Unit Test",
            orderInCourse = 1,
            title = "Latihan Konfeti",
            subtitle = "Uji skor sempurna",
            durationMinutes = 2,
            xpReward = 25,
            isFreeByDefault = true,
            categoryTag = "Test",
            questions = listOf(
                QuizQuestion(
                    id = "q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti 'Hello'?",
                    targetPhrase = "Hello",
                    phoneticHint = "heh-loh",
                    options = listOf("Halo", "Selamat tinggal", "Terima kasih"),
                    correctAnswer = "Halo",
                    grammarTip = "Sapaan umum.",
                ),
                QuizQuestion(
                    id = "q2",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti 'Thank you'?",
                    targetPhrase = "Thank you",
                    phoneticHint = "thangk yoo",
                    options = listOf("Maaf", "Terima kasih", "Permisi"),
                    correctAnswer = "Terima kasih",
                    grammarTip = "Ucapan terima kasih.",
                ),
            ),
        )

        var lastScore = -1
        composeRule.setContent {
            LingoBloomTheme {
                LessonPlayerScreen(
                    lesson = sampleLesson,
                    onSpeakPhrase = { _, _ -> },
                    onLessonFinished = { lastScore = it },
                    onExit = {},
                )
            }
        }

        // Answer Q1 correctly
        composeRule.onNodeWithText("Halo").performClick()
        composeRule.onNodeWithTag("lesson_primary_action_button").performClick()
        composeRule.onNodeWithTag("lesson_primary_action_button").performClick()

        // Answer Q2 correctly
        composeRule.onNodeWithText("Terima kasih").performClick()
        composeRule.onNodeWithTag("lesson_primary_action_button").performClick()
        composeRule.onNodeWithTag("lesson_primary_action_button").performClick()

        assertEquals(100, lastScore)
        composeRule.onNodeWithTag("lesson_confetti_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("perfect_score_badge").assertIsDisplayed()
    }

    @Test
    fun `lesson player hides celebratory confetti when an answer is wrong`() {
        val sampleLesson = Lesson(
            id = "test_no_confetti_lesson",
            courseId = "en",
            unitTitle = "Unit Test",
            orderInCourse = 1,
            title = "Latihan Skor Parsial",
            subtitle = "Satu jawaban salah",
            durationMinutes = 2,
            xpReward = 25,
            isFreeByDefault = true,
            categoryTag = "Test",
            questions = listOf(
                QuizQuestion(
                    id = "q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti 'Hello'?",
                    targetPhrase = "Hello",
                    phoneticHint = "heh-loh",
                    options = listOf("Halo", "Selamat tinggal", "Terima kasih"),
                    correctAnswer = "Halo",
                    grammarTip = "Sapaan umum.",
                ),
                QuizQuestion(
                    id = "q2",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti 'Thank you'?",
                    targetPhrase = "Thank you",
                    phoneticHint = "thangk yoo",
                    options = listOf("Maaf", "Terima kasih", "Permisi"),
                    correctAnswer = "Terima kasih",
                    grammarTip = "Ucapan terima kasih.",
                ),
            ),
        )

        var lastScore = -1
        composeRule.setContent {
            LingoBloomTheme {
                LessonPlayerScreen(
                    lesson = sampleLesson,
                    onSpeakPhrase = { _, _ -> },
                    onLessonFinished = { lastScore = it },
                    onExit = {},
                )
            }
        }

        // Answer Q1 correctly
        composeRule.onNodeWithText("Halo").performClick()
        composeRule.onNodeWithTag("lesson_primary_action_button").performClick()
        composeRule.onNodeWithTag("lesson_primary_action_button").performClick()

        // Answer Q2 incorrectly
        composeRule.onNodeWithText("Maaf").performClick()
        composeRule.onNodeWithTag("lesson_primary_action_button").performClick()
        composeRule.onNodeWithTag("lesson_primary_action_button").performClick()

        assertEquals(50, lastScore)
        composeRule.onNodeWithTag("lesson_confetti_overlay").assertDoesNotExist()
        composeRule.onNodeWithTag("perfect_score_badge").assertDoesNotExist()
    }

    @Test
    fun `flashcards screen dedicated saved review section practices saved words and completed lesson phrases`() {
        val enCards = CurriculumCatalog.flashcardsForCourse("en")
        val enLessons = CurriculumCatalog.lessonsForCourse("en")
        val savedCard = enCards.first()
        val completedLesson = enLessons.first()
        val reviewedIds = mutableListOf<Pair<String, Boolean>>()

        val uiState = LingoBloomUiState(
            selectedCourse = CourseLanguage.ENGLISH,
            lessons = enLessons,
            lessonProgress = mapOf(
                completedLesson.id to LessonProgressEntity(
                    lessonId = completedLesson.id,
                    isUnlocked = true,
                    isCompleted = true,
                    bestScorePercent = 100,
                    starsEarned = 3,
                )
            ),
            flashcards = enCards,
            flashcardProgress = mapOf(
                savedCard.id to FlashcardProgressEntity(
                    cardId = savedCard.id,
                    isBookmarked = true,
                )
            ),
        )

        composeRule.setContent {
            LingoBloomTheme {
                FlashcardsScreen(
                    state = uiState,
                    onQuickPracticeClick = {},
                    onEditUsernameClick = {},
                    onSelectCategory = {},
                    onSpeakPhrase = { _, _, _ -> },
                    onReviewCard = { cardId, mastered -> reviewedIds.add(cardId to mastered) },
                    onToggleBookmark = {},
                )
            }
        }

        // Open dedicated saved & completed lessons review section
        composeRule.onNodeWithTag("flashcards_lazy_list")
            .performScrollToNode(hasTestTag("mode_saved_review"))
        composeRule.onNodeWithTag("mode_saved_review").performClick()

        composeRule.onNodeWithTag("flashcards_lazy_list")
            .performScrollToNode(hasTestTag("saved_review_section"))
        composeRule.onNodeWithTag("saved_review_section").assertIsDisplayed()

        // Filter specifically to completed lessons phrases and verify active deck works
        composeRule.onNodeWithTag("saved_filter_lessons").performClick()
        composeRule.onNodeWithTag("flashcards_lazy_list")
            .performScrollToNode(hasTestTag("saved_review_deck"))
        composeRule.onNodeWithTag("saved_review_deck").assertIsDisplayed()

        // Flip card to see Indonesian meaning, then mark mastered
        composeRule.onNodeWithTag("saved_review_flip_surface").performClick()
        composeRule.onNodeWithTag("saved_review_mastered").performClick()
        assertEquals(1, reviewedIds.size)
        assertTrue(reviewedIds.first().second)
    }

    @Test
    fun `storage maintenance evicts expired and LRU caches while preserving user database`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val diskDb = Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME,
        ).allowMainThreadQueries().build()
        try {
            val diskRepo = LingoBloomRepository(diskDb.lingoBloomDao())
            diskRepo.ensureInitialized()
            diskRepo.updateUsername("AuditUser")
            diskRepo.recordLessonCompletion("en_u1_l1", scorePercent = 100, xpEarned = 25, minutesSpent = 3)

            val now = System.currentTimeMillis()
            val expiredCacheFile = java.io.File(context.cacheDir, "expired_ad_asset.tmp").apply {
                writeBytes(ByteArray(2048) { 1 })
                setLastModified(now - 72L * 60L * 60L * 1000L)
            }
            val oldLruFile = java.io.File(context.cacheDir, "old_lru_chunk.bin").apply {
                writeBytes(ByteArray(2048) { 2 })
                setLastModified(now - 60_000L)
            }
            val freshFile = java.io.File(context.cacheDir, "fresh_chunk.bin").apply {
                writeBytes(ByteArray(512) { 3 })
                setLastModified(now - 1_000L)
            }
            val dataRoot = context.dataDir
            val webViewCacheDir = java.io.File(dataRoot, "app_webview/Cache").apply { mkdirs() }
            val webViewOldFile = java.io.File(webViewCacheDir, "wv_shader_01.bin").apply {
                writeBytes(ByteArray(4096) { 4 })
                setLastModified(now - 36L * 60L * 60L * 1000L) // > 24h WebView TTL
            }

            // Periodic TTL + LRU maintenance (budget 1024 bytes): keeps freshFile (512B), evicts expired + oldLruFile + webViewOldFile
            val periodicReport = com.example.service.StorageMaintenanceManager.runMaintenanceIfNeeded(
                context = context,
                database = diskDb,
                force = false,
                nowMs = now,
                maxCacheBytes = 1024L,
            )
            assertTrue(periodicReport.ranCleanup)
            assertTrue(periodicReport.freedBytes >= 8192L)
            assertFalse("Expired cache file should be deleted", expiredCacheFile.exists())
            assertFalse("LRU overflow file should be evicted", oldLruFile.exists())
            assertFalse("Expired WebView cache should be deleted", webViewOldFile.exists())
            assertTrue("Fresh file within LRU budget should remain", freshFile.exists())

            // Verify user Room database survived untouched
            val preservedProfile = diskRepo.profileFlow.first()
            assertEquals("AuditUser", preservedProfile.username)
            assertEquals(25, preservedProfile.xp)
            val preservedLesson = diskRepo.lessonProgressFlow.first()["en_u1_l1"]
            assertTrue(preservedLesson?.isCompleted == true)

            // Force cleanup wipes remaining cleanable cache while still keeping Room DB intact
            val forceReport = com.example.service.StorageMaintenanceManager.runMaintenanceIfNeeded(
                context = context,
                database = diskDb,
                force = true,
                nowMs = now,
            )
            assertTrue(forceReport.ranCleanup)
            assertFalse("Force cleanup removes remaining cache files", freshFile.exists())
            assertEquals(0L, forceReport.snapshotAfter.cleanableCacheBytes)
            assertEquals("AuditUser", diskRepo.profileFlow.first().username)
        } finally {
            diskDb.close()
        }
    }

    @Test
    fun `audio services and sampled bitmap cache release cleanly without crashing`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val soundPlayer = com.example.service.SoundEffectPlayer()
        soundPlayer.playCelebrationChime(com.example.model.CelebrationChimeStyle.CRYSTAL)
        soundPlayer.stop()
        soundPlayer.trimCache()
        soundPlayer.release()
        assertFalse(soundPlayer.isPlayingChime.value)

        val coach = com.example.service.SpeechCoach(context)
        coach.stop()
        coach.release()
        assertFalse(coach.isReady.value)

        val sampled = com.example.ui.components.SampledBitmapCache.decodeSampled(
            resources = context.resources,
            resId = R.drawable.img_tutor_avatar,
            reqWidthPx = 96,
            reqHeightPx = 96,
            preferRgb565 = true,
        )
        assertTrue(sampled == null || sampled.width <= 320)
        com.example.ui.components.SampledBitmapCache.trimMemory(android.content.ComponentCallbacks2.TRIM_MEMORY_BACKGROUND)
        com.example.ui.components.SampledBitmapCache.clear()
    }

    @Test
    fun `story translation ad unlock persists in room and json backup`() = runTest {
        repo.ensureInitialized()
        val firstStory = com.example.model.StoryCatalog.storiesForCourse("en").first()

        val initialProgress = repo.storyProgressFlow.first()[firstStory.id]
        assertFalse(initialProgress?.isTranslationUnlocked == true)

        repo.unlockStoryTranslationViaAd(firstStory.id)
        val unlockedProgress = repo.storyProgressFlow.first()[firstStory.id]
        assertTrue(unlockedProgress?.isTranslationUnlocked == true)
        assertEquals(1, repo.profileFlow.first().adsWatchedCount)

        val backupJson = repo.exportActivityToJson()
        repo.resetLearningProgress()
        assertFalse(repo.storyProgressFlow.first()[firstStory.id]?.isTranslationUnlocked == true)

        val restoreResult = repo.restoreActivityFromJson(backupJson)
        assertTrue(restoreResult.isSuccess)
        assertTrue(repo.storyProgressFlow.first()[firstStory.id]?.isTranslationUnlocked == true)
    }

    @Test
    fun `story reader hides indonesian translation until user watches rewarded ad`() {
        val enStories = com.example.model.StoryCatalog.storiesForCourse("en")
        val targetStory = enStories.first()
        var adRequestedForStoryId: String? = null
        val progressState = androidx.compose.runtime.mutableStateOf(
            mapOf(
                targetStory.id to com.example.data.local.StoryProgressEntity(
                    storyId = targetStory.id,
                    isUnlocked = true,
                    isTranslationUnlocked = false,
                )
            )
        )

        composeRule.setContent {
            LingoBloomTheme {
                com.example.ui.screens.StoriesScreen(
                    state = LingoBloomUiState(
                        selectedCourse = CourseLanguage.ENGLISH,
                        stories = enStories,
                        storyProgress = progressState.value,
                    ),
                    onQuickPracticeClick = {},
                    onEditUsernameClick = {},
                    onRequestAdUnlockStory = {},
                    onRequestAdUnlockStoryTranslation = { story ->
                        adRequestedForStoryId = story.id
                        progressState.value = mapOf(
                            story.id to com.example.data.local.StoryProgressEntity(
                                storyId = story.id,
                                isUnlocked = true,
                                isTranslationUnlocked = true,
                            )
                        )
                    },
                    onUnlockStoryWithCoins = {},
                    onSpeakPhrase = { _, _ -> },
                    onStoryCompleted = {},
                )
            }
        }

        // Scroll to the first story card and open the story reader
        composeRule.onNodeWithTag("stories_lazy_list")
            .performScrollToNode(hasTestTag("open_story_btn_${targetStory.id}"))
        composeRule.onNodeWithTag("open_story_btn_${targetStory.id}").performClick()
        composeRule.waitForIdle()

        // Target language dialogue and ad-unlock banner are shown, Indonesian translation is hidden
        composeRule.onNodeWithTag("story_line_target_0").assertIsDisplayed()
        composeRule.onNodeWithTag("unlock_story_translation_ad_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("story_line_translation_0").assertDoesNotExist()
        composeRule.onNodeWithText(targetStory.dialogues.first().translationIndonesia).assertDoesNotExist()

        // Trigger rewarded ad unlock
        composeRule.onNodeWithTag("unlock_story_translation_ad_btn").performClick()
        composeRule.waitForIdle()

        assertEquals(targetStory.id, adRequestedForStoryId)
        composeRule.onNodeWithTag("story_translation_unlocked_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("story_line_translation_0").assertIsDisplayed()

        // Toggle translation visibility off and back on without another ad
        composeRule.onNodeWithTag("toggle_story_translation_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("story_line_translation_0").assertDoesNotExist()

        composeRule.onNodeWithTag("toggle_story_translation_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("story_line_translation_0").assertIsDisplayed()
    }

    @Test
    fun `lesson player audio strip displays tap-to-listen label without phrase or phonetic text`() {
        val sampleLesson = Lesson(
            id = "test_audio_prompt_lesson",
            courseId = "en",
            unitTitle = "Unit Test",
            orderInCourse = 1,
            title = "Latihan Audio",
            subtitle = "Uji label audio",
            durationMinutes = 2,
            xpReward = 25,
            isFreeByDefault = true,
            categoryTag = "Test",
            questions = listOf(
                QuizQuestion(
                    id = "q_audio_1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti ungkapan \"Have a nice weekend!\"?",
                    targetPhrase = "Have a nice weekend!",
                    phoneticHint = "/hæv ə naɪs ˈwiːkend/",
                    options = listOf(
                        "Selamat menikmati akhir pekan!",
                        "Selamat ulang tahun!",
                        "Sampai jumpa tahun depan!",
                        "Jangan lupa sarapan pagi!",
                    ),
                    correctAnswer = "Selamat menikmati akhir pekan!",
                    grammarTip = "Ungkapan ramah menjelang akhir pekan.",
                ),
            ),
        )

        val spokenPhrases = mutableListOf<String>()
        composeRule.setContent {
            LingoBloomTheme {
                LessonPlayerScreen(
                    lesson = sampleLesson,
                    onSpeakPhrase = { phrase, _ -> spokenPhrases.add(phrase) },
                    onLessonFinished = {},
                    onExit = {},
                )
            }
        }

        composeRule.onNodeWithTag("lesson_audio_prompt_label").assertIsDisplayed()
        composeRule.onNodeWithText("Ketuk untuk mendengarkan").assertIsDisplayed()
        composeRule.onNodeWithText("Have a nice weekend!").assertDoesNotExist()
        composeRule.onNodeWithText("/hæv ə naɪs ˈwiːkend/").assertDoesNotExist()

        composeRule.onNodeWithTag("lesson_audio_prompt_label").performClick()
        assertEquals(listOf("Have a nice weekend!"), spokenPhrases)
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    @Test
    fun `first launch skips logo splash to account setup and returning user opens learn screen directly`() = kotlinx.coroutines.runBlocking {
        val testDispatcher = kotlinx.coroutines.test.UnconfinedTestDispatcher()
        kotlinx.coroutines.Dispatchers.setMain(testDispatcher)
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("lingobloom_launch_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        context.deleteDatabase(AppDatabase.DATABASE_NAME)

        val speechCoach = com.example.service.SpeechCoach(context)
        val adController = com.example.service.AdMobReadyRewardedAdController()
        val factory = com.example.ui.LingoBloomViewModel.Factory(
            repository = repo,
            speechCoach = speechCoach,
            rewardedAdController = adController,
            appContext = context,
        )

        try {
            val firstStore = androidx.lifecycle.ViewModelStore()
            try {
                val firstVm = androidx.lifecycle.ViewModelProvider(
                    firstStore,
                    factory,
                )[com.example.ui.LingoBloomViewModel::class.java]

                // Immediately ready on Frame 0 (no logo splash delay) and goes straight to account creation
                assertTrue(firstVm.uiState.value.isSessionReady)
                assertTrue(firstVm.uiState.value.showEntryScreen)

                firstVm.enterWithUsername("Khazara")
                kotlinx.coroutines.withTimeout(5_000L) {
                    firstVm.uiState.first { !it.showEntryScreen && it.profile.username == "Khazara" }
                }
            } finally {
                firstStore.clear()
            }

            val secondStore = androidx.lifecycle.ViewModelStore()
            try {
                val returningVm = androidx.lifecycle.ViewModelProvider(
                    secondStore,
                    factory,
                )[com.example.ui.LingoBloomViewModel::class.java]

                // Returning user is immediately ready on Frame 0 and opens Learn directly
                assertTrue(returningVm.uiState.value.isSessionReady)
                assertFalse(returningVm.uiState.value.showEntryScreen)
            } finally {
                secondStore.clear()
            }
        } finally {
            speechCoach.release()
            kotlinx.coroutines.Dispatchers.resetMain()
        }
    }
}
