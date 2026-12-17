package com.example.ui

import android.app.Activity
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.FlashcardProgressEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.ModuleQuizResultEntity
import com.example.data.local.StoryProgressEntity
import com.example.data.local.UserProfileEntity
import com.example.data.repository.LingoBloomRepository
import com.example.model.CelebrationChimeStyle
import com.example.model.CourseLanguage
import com.example.model.CurriculumCatalog
import com.example.model.FlashcardCategory
import com.example.model.FlashcardItem
import com.example.model.Lesson
import com.example.model.MiniStory
import com.example.model.ModuleQuiz
import com.example.model.StoryCatalog
import com.example.model.TtsSpeedMode
import com.example.model.VoicePitchStyle
import com.example.model.celebrationPhraseFor
import com.example.service.AdMobManager
import com.example.service.LaunchSessionPrefs
import com.example.service.RewardedAdController
import com.example.service.SoundEffectPlayer
import com.example.service.SpeechCoach
import com.example.service.StorageMaintenanceManager
import com.example.service.StorageUsageSnapshot
import com.example.ui.components.AdRewardTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class LingoBloomUiState(
    val profile: UserProfileEntity = UserProfileEntity(),
    val selectedCourse: CourseLanguage = CourseLanguage.ENGLISH,
    val lessons: List<Lesson> = emptyList(),
    val lessonProgress: Map<String, LessonProgressEntity> = emptyMap(),
    val flashcards: List<FlashcardItem> = emptyList(),
    val flashcardProgress: Map<String, FlashcardProgressEntity> = emptyMap(),
    val selectedFlashcardCategory: FlashcardCategory = FlashcardCategory.ALL,
    val stories: List<MiniStory> = emptyList(),
    val storyProgress: Map<String, StoryProgressEntity> = emptyMap(),
    val pendingAdRewardTarget: AdRewardTarget? = null,
    val isSessionReady: Boolean = false,
    val showEntryScreen: Boolean = false,
    val showUsernameWelcomeModal: Boolean = false,
    val statusMessage: String? = null,
    val lastExportedJsonPreview: String? = null,
    val isTtsReady: Boolean = false,
    val activeUtteranceKey: String? = null,
    val isCelebrationAudioPlaying: Boolean = false,
    val moduleQuizResults: Map<String, ModuleQuizResultEntity> = emptyMap(),
)

class LingoBloomViewModel(
    private val repository: LingoBloomRepository,
    val speechCoach: SpeechCoach,
    val rewardedAdController: RewardedAdController,
    private val adMobManager: AdMobManager? = null,
    private val soundEffectPlayer: SoundEffectPlayer? = null,
    private val appContext: Context? = null,
    private val database: AppDatabase? = null,
) : ViewModel() {

    private var celebrationJob: Job? = null

    private val _storageUsage = MutableStateFlow(StorageUsageSnapshot())
    val storageUsage: StateFlow<StorageUsageSnapshot> = _storageUsage

    private val initialDecision = LaunchSessionPrefs.resolveInitialDecision(appContext)
    private val initialHasAccount =
        initialDecision == LaunchSessionPrefs.InitialRouteDecision.MAIN_LEARN
    private val initialSessionReady =
        initialDecision != LaunchSessionPrefs.InitialRouteDecision.UNKNOWN_CHECK_DB
    private val initialDarkMode = LaunchSessionPrefs.isDarkModeEnabled(appContext)
    private val initialCourse = CourseLanguage.fromId(LaunchSessionPrefs.getSelectedCourseId(appContext))

    private val selectedCategory = MutableStateFlow(FlashcardCategory.ALL)
    private val pendingAdTarget = MutableStateFlow<AdRewardTarget?>(null)
    private val statusMessage = MutableStateFlow<String?>(null)
    private val dismissedWelcomePrompt = MutableStateFlow(initialHasAccount)
    private val hasEnteredApp = MutableStateFlow(initialHasAccount)
    private val isProfileInitialized = MutableStateFlow(initialSessionReady)
    private val lastJsonPreview = MutableStateFlow<String?>(null)

    private val entryFlow = combine(
        dismissedWelcomePrompt,
        hasEnteredApp,
        isProfileInitialized,
    ) { dismissedWelcome, enteredApp, initialized ->
        Triple(dismissedWelcome, enteredApp, initialized)
    }

    private val transientFlow = combine(
        selectedCategory,
        pendingAdTarget,
        statusMessage,
        entryFlow,
    ) { category, adTarget, status, entry ->
        TransientFlags(
            category = category,
            pendingAdTarget = adTarget,
            statusMessage = status,
            dismissedWelcome = entry.first,
            enteredApp = entry.second,
            isProfileInitialized = entry.third,
        )
    }

    private val chimePlayingFlow: StateFlow<Boolean> =
        soundEffectPlayer?.isPlayingChime ?: MutableStateFlow(false)

    private val ttsFlow = combine(
        speechCoach.isReady,
        speechCoach.activeUtteranceKey,
        chimePlayingFlow,
    ) { ready, key, chimePlaying ->
        Triple(ready, key, chimePlaying)
    }

    private val repoExtrasFlow = combine(
        repository.storyProgressFlow,
        repository.moduleQuizResultsFlow,
        lastJsonPreview,
        ttsFlow,
    ) { storyMap, quizMap, jsonPreview, tts ->
        RepoExtras(storyMap, quizMap, jsonPreview, tts)
    }

    val uiState: StateFlow<LingoBloomUiState> = combine(
        repository.profileFlow,
        repository.lessonProgressFlow,
        repository.flashcardProgressFlow,
        transientFlow,
        repoExtrasFlow,
    ) { profile, lessonMap, flashcardMap, flags, extras ->
        val course = CourseLanguage.fromId(profile.selectedCourseId)
        val courseLessons = CurriculumCatalog.lessonsForCourse(course.id)
        val courseCards = CurriculumCatalog.flashcardsForCourse(course.id)
        val courseStories = StoryCatalog.storiesForCourse(course.id)
        val filteredCards = if (flags.category == FlashcardCategory.ALL) {
            courseCards
        } else {
            courseCards.filter { it.category == flags.category }
        }
        val activeKey = extras.tts.second
        val chimePlaying = extras.tts.third
        LingoBloomUiState(
            profile = profile,
            selectedCourse = course,
            lessons = courseLessons,
            lessonProgress = lessonMap,
            flashcards = filteredCards,
            flashcardProgress = flashcardMap,
            selectedFlashcardCategory = flags.category,
            stories = courseStories,
            storyProgress = extras.storyMap,
            pendingAdRewardTarget = flags.pendingAdTarget,
            isSessionReady = flags.isProfileInitialized,
            showEntryScreen = flags.isProfileInitialized && !flags.enteredApp && !profile.hasCompletedUsernameSetup,
            showUsernameWelcomeModal = !profile.hasCompletedUsernameSetup && !flags.dismissedWelcome,
            statusMessage = flags.statusMessage,
            lastExportedJsonPreview = extras.jsonPreview,
            isTtsReady = extras.tts.first,
            activeUtteranceKey = activeKey,
            isCelebrationAudioPlaying = chimePlaying || (activeKey?.startsWith("celebration_") == true),
            moduleQuizResults = extras.quizMap,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LingoBloomUiState(
            profile = UserProfileEntity(
                hasCompletedUsernameSetup = initialHasAccount,
                selectedCourseId = initialCourse.id,
                darkModeEnabled = initialDarkMode,
            ),
            selectedCourse = initialCourse,
            isSessionReady = initialSessionReady,
            showEntryScreen = initialSessionReady && !initialHasAccount,
            isTtsReady = speechCoach.isReady.value,
        ),
    )

    init {
        viewModelScope.launch {
            if (appContext != null) {
                val savedProfile = withContext(Dispatchers.IO) {
                    repository.ensureInitialized()
                    repository.getProfileOnce()
                }
                val hasAccount = savedProfile?.hasCompletedUsernameSetup == true
                LaunchSessionPrefs.updateAccountCreated(appContext, hasAccount)
                if (savedProfile != null) {
                    LaunchSessionPrefs.updateDarkMode(appContext, savedProfile.darkModeEnabled)
                    LaunchSessionPrefs.updateSelectedCourseId(appContext, savedProfile.selectedCourseId)
                }
                if (hasAccount) {
                    hasEnteredApp.value = true
                    dismissedWelcomePrompt.value = true
                }
                isProfileInitialized.value = true
            } else {
                repository.ensureInitialized()
                val savedProfile = repository.getProfileOnce()
                if (savedProfile?.hasCompletedUsernameSetup == true) {
                    hasEnteredApp.value = true
                    dismissedWelcomePrompt.value = true
                }
                isProfileInitialized.value = true
            }
        }
        viewModelScope.launch {
            speechCoach.ttsNotice.collect { notice ->
                if (notice != null) {
                    statusMessage.value = notice
                    speechCoach.clearNotice()
                }
            }
        }
    }

    fun saveUsername(username: String) {
        viewModelScope.launch {
            repository.updateUsername(username)
            LaunchSessionPrefs.updateAccountCreated(appContext, true)
            dismissedWelcomePrompt.value = true
            statusMessage.value = "Username disimpan: ${username.trim().ifEmpty { "Pembelajar" }}"
        }
    }

    fun enterWithUsername(username: String) {
        val clean = username.trim().take(24).ifEmpty { "Pembelajar" }
        viewModelScope.launch {
            repository.updateUsername(clean)
            LaunchSessionPrefs.updateAccountCreated(appContext, true)
            dismissedWelcomePrompt.value = true
            hasEnteredApp.value = true
            statusMessage.value = "Selamat datang, @$clean!"
        }
    }

    fun dismissWelcomeUsernameModal() {
        dismissedWelcomePrompt.value = true
    }

    fun selectCourse(course: CourseLanguage) {
        viewModelScope.launch {
            repository.selectCourse(course.id)
            LaunchSessionPrefs.updateSelectedCourseId(appContext, course.id)
            selectedCategory.value = FlashcardCategory.ALL
        }
    }

    fun selectFlashcardCategory(category: FlashcardCategory) {
        selectedCategory.value = category
    }

    fun updateDailyGoal(minutes: Int) {
        viewModelScope.launch {
            repository.updateDailyGoal(minutes)
        }
    }

    fun updateProfilePreferences(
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
        viewModelScope.launch {
            repository.updatePreferences(
                username = username,
                learningGoalNote = learningGoalNote,
                dailyGoalMinutes = dailyGoalMinutes,
                ttsSpeedModeId = ttsSpeedModeId,
                darkModeEnabled = darkModeEnabled,
                soundEffectsEnabled = soundEffectsEnabled,
                voicePitchStyleId = voicePitchStyleId,
                celebrationChimeStyleId = celebrationChimeStyleId,
                autoPlayCompletionVoice = autoPlayCompletionVoice,
            )
            LaunchSessionPrefs.updateDarkMode(appContext, darkModeEnabled)
            statusMessage.value = "Pengaturan profil & suara berhasil disimpan!"
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDarkMode(enabled)
            LaunchSessionPrefs.updateDarkMode(appContext, enabled)
        }
    }

    fun toggleSoundEffects(enabled: Boolean) {
        viewModelScope.launch {
            repository.setSoundEffects(enabled)
        }
    }

    fun saveCertificateHolderName(name: String) {
        viewModelScope.launch {
            repository.saveCertificateHolderName(name)
                .onSuccess { msg -> statusMessage.value = msg }
                .onFailure { err -> statusMessage.value = err.message ?: "Gagal menyimpan nama sertifikat." }
        }
    }

    fun requestUnlockLessonWithAd(lesson: Lesson) {
        pendingAdTarget.value = AdRewardTarget.LessonUnlock(lesson)
    }

    fun requestUnlockStoryWithAd(story: MiniStory) {
        pendingAdTarget.value = AdRewardTarget.StoryUnlock(story)
    }

    fun requestUnlockStoryTranslationWithAd(story: MiniStory) {
        pendingAdTarget.value = AdRewardTarget.StoryTranslationUnlock(story)
    }

    fun requestBonusCoinsWithAd() {
        pendingAdTarget.value = AdRewardTarget.BonusCoins(25)
    }

    fun cancelAdUnlock() {
        pendingAdTarget.value = null
    }

    fun completeAdReward() {
        val target = pendingAdTarget.value ?: return
        pendingAdTarget.value = null
        viewModelScope.launch {
            when (target) {
                is AdRewardTarget.LessonUnlock -> {
                    repository.unlockLessonViaAd(target.lesson.id)
                    statusMessage.value = "Pelajaran \"${target.lesson.title}\" berhasil dibuka!"
                }
                is AdRewardTarget.StoryUnlock -> {
                    repository.unlockStoryViaAd(target.story.id)
                    statusMessage.value = "Cerita \"${target.story.title}\" terbuka gratis!"
                }
                is AdRewardTarget.StoryTranslationUnlock -> {
                    repository.unlockStoryTranslationViaAd(target.story.id)
                    statusMessage.value = "Terjemahan cerita \"${target.story.title}\" berhasil dibuka!"
                }
                is AdRewardTarget.BonusCoins -> {
                    repository.grantBonusCoinsFromAd(target.amount)
                    statusMessage.value = "+${target.amount} Koin berhasil ditambahkan ke saldo Anda!"
                }
            }
        }
    }

    fun unlockStoryWithCoins(story: MiniStory) {
        viewModelScope.launch {
            val success = repository.unlockStoryWithCoins(story.id, story.unlockCoinCost)
            statusMessage.value = if (success) {
                "Cerita \"${story.title}\" dibuka dengan ${story.unlockCoinCost} Koin!"
            } else {
                "Koin belum cukup (butuh ${story.unlockCoinCost} Koin). Tonton iklan untuk buka gratis atau klaim bonus koin di menu Liga!"
            }
        }
    }

    fun recordStoryCompletion(story: MiniStory) {
        viewModelScope.launch {
            val earnedXp = repository.recordStoryCompletion(
                storyId = story.id,
                baseXp = story.xpReward,
                minutesSpent = story.durationMinutes,
            )
            statusMessage.value = "Cerita tamat! +$earnedXp XP & +5 Koin diperoleh."
        }
    }

    fun recordLessonCompletion(lesson: Lesson, scorePercent: Int) {
        viewModelScope.launch {
            val bonusXp = if (scorePercent >= 80) lesson.xpReward else (lesson.xpReward * 0.7).toInt()
            repository.recordLessonCompletion(
                lessonId = lesson.id,
                scorePercent = scorePercent,
                xpEarned = bonusXp,
                minutesSpent = lesson.durationMinutes,
            )
        }
    }

    fun reviewFlashcard(cardId: String, mastered: Boolean) {
        viewModelScope.launch {
            repository.recordFlashcardReview(cardId, mastered)
        }
    }

    fun toggleFlashcardBookmark(cardId: String) {
        viewModelScope.launch {
            repository.toggleFlashcardBookmark(cardId)
        }
    }

    fun recordModuleQuizCompletion(quiz: ModuleQuiz, correctAnswers: Int, totalQuestions: Int) {
        viewModelScope.launch {
            repository.recordModuleQuizCompletion(
                quizId = quiz.id,
                correctAnswers = correctAnswers,
                totalQuestions = totalQuestions,
                passingScorePercent = quiz.passingScorePercent,
                xpBonus = quiz.xpBonus,
            )
        }
    }

    fun buyStreakFreeze() {
        viewModelScope.launch {
            repository.buyStreakFreeze()
                .onSuccess { statusMessage.value = "Streak Freeze berhasil dibeli!" }
                .onFailure { statusMessage.value = it.message }
        }
    }

    fun refillHearts() {
        viewModelScope.launch {
            repository.refillHearts()
                .onSuccess { statusMessage.value = "Nyawa belajar berhasil diisi penuh (5/5)!" }
                .onFailure { statusMessage.value = it.message }
        }
    }

    fun buyXpBoost() {
        viewModelScope.launch {
            repository.buyXpBoost()
                .onSuccess { statusMessage.value = "Boost 2x XP aktif untuk pelajaran atau cerita berikutnya!" }
                .onFailure { statusMessage.value = it.message }
        }
    }

    fun resetLearningProgress() {
        viewModelScope.launch {
            repository.resetLearningProgress()
            lastJsonPreview.value = repository.exportActivityToJson()
            statusMessage.value = "Progres belajar berhasil diatur ulang."
        }
    }

    fun speakTargetPhrase(
        text: String,
        slow: Boolean = false,
        utteranceKey: String = "tts_${text.hashCode()}",
    ) {
        val currentState = uiState.value
        val localeTag = currentState.selectedCourse.ttsLocaleTag
        val speedMode = TtsSpeedMode.fromId(currentState.profile.ttsSpeedModeId)
        val pitchStyle = VoicePitchStyle.fromId(currentState.profile.voicePitchStyleId)
        speechCoach.speak(
            text = text,
            localeTag = localeTag,
            slow = slow,
            utteranceKey = utteranceKey,
            baseRate = speedMode.rate,
            pitch = pitchStyle.pitch,
        )
    }

    fun playLessonCelebrationAudio(
        course: CourseLanguage = uiState.value.selectedCourse,
        forceReplay: Boolean = false,
    ) {
        val profile = uiState.value.profile
        val chimeStyle = CelebrationChimeStyle.fromId(profile.celebrationChimeStyleId)
        val pitchStyle = VoicePitchStyle.fromId(profile.voicePitchStyleId)
        val speedMode = TtsSpeedMode.fromId(profile.ttsSpeedModeId)

        if (!profile.soundEffectsEnabled) {
            if (forceReplay) {
                statusMessage.value = "Efek suara latihan sedang senyap. Aktifkan di Profil → Pengaturan."
            }
            return
        }
        if (chimeStyle == CelebrationChimeStyle.SILENT) {
            if (forceReplay) {
                statusMessage.value = "Mode suara perayaan sedang Senyap. Ubah di Profil → Pengaturan."
            }
            return
        }

        celebrationJob?.cancel()
        celebrationJob = viewModelScope.launch {
            if (chimeStyle != CelebrationChimeStyle.VOICE_ONLY) {
                soundEffectPlayer?.playCelebrationChime(chimeStyle)
                delay(460L)
            }
            if (profile.autoPlayCompletionVoice || forceReplay) {
                val phrase = celebrationPhraseFor(course)
                speechCoach.stop()
                speechCoach.speak(
                    text = phrase.nativePhrase,
                    localeTag = course.ttsLocaleTag,
                    slow = false,
                    utteranceKey = "celebration_${course.id}_${System.currentTimeMillis()}",
                    baseRate = speedMode.rate,
                    pitch = pitchStyle.pitch,
                )
            }
        }
    }

    fun previewCelebrationSound(
        course: CourseLanguage = uiState.value.selectedCourse,
        voicePitchStyleId: String,
        celebrationChimeStyleId: String,
        ttsSpeedModeId: String,
    ) {
        val chimeStyle = CelebrationChimeStyle.fromId(celebrationChimeStyleId)
        val pitchStyle = VoicePitchStyle.fromId(voicePitchStyleId)
        val speedMode = TtsSpeedMode.fromId(ttsSpeedModeId)

        if (chimeStyle == CelebrationChimeStyle.SILENT) {
            statusMessage.value = "Mode Senyap dipilih: hanya animasi visual yang aktif."
            return
        }

        celebrationJob?.cancel()
        celebrationJob = viewModelScope.launch {
            if (chimeStyle != CelebrationChimeStyle.VOICE_ONLY) {
                soundEffectPlayer?.playCelebrationChime(chimeStyle)
                delay(460L)
            }
            val phrase = celebrationPhraseFor(course)
            speechCoach.stop()
            speechCoach.speak(
                text = phrase.nativePhrase,
                localeTag = course.ttsLocaleTag,
                slow = false,
                utteranceKey = "celebration_preview_${course.id}_${System.currentTimeMillis()}",
                baseRate = speedMode.rate,
                pitch = pitchStyle.pitch,
            )
        }
    }

    fun prepareExportJson(onReady: (String) -> Unit) {
        viewModelScope.launch {
            val json = repository.exportActivityToJson()
            lastJsonPreview.value = json
            onReady(json)
        }
    }

    fun refreshJsonPreview() {
        viewModelScope.launch {
            lastJsonPreview.value = repository.exportActivityToJson()
        }
    }

    fun restoreFromJson(rawJson: String) {
        viewModelScope.launch {
            val result = repository.restoreActivityFromJson(rawJson)
            result.onSuccess { restoredProfile ->
                LaunchSessionPrefs.updateAccountCreated(appContext, restoredProfile.hasCompletedUsernameSetup)
                LaunchSessionPrefs.updateDarkMode(appContext, restoredProfile.darkModeEnabled)
                LaunchSessionPrefs.updateSelectedCourseId(appContext, restoredProfile.selectedCourseId)
                lastJsonPreview.value = repository.exportActivityToJson()
                statusMessage.value =
                    "Data aktivitas \"${restoredProfile.username}\" (${restoredProfile.xp} XP) berhasil di-restore!"
            }.onFailure {
                statusMessage.value =
                    "File JSON tidak valid atau format tidak sesuai backup LingoBloom."
            }
        }
    }

    fun restoreFromJsonAndEnter(rawJson: String) {
        viewModelScope.launch {
            val result = repository.restoreActivityFromJson(rawJson)
            result.onSuccess { restoredProfile ->
                repository.markUsernameSetupCompleted()
                LaunchSessionPrefs.updateAccountCreated(appContext, true)
                LaunchSessionPrefs.updateDarkMode(appContext, restoredProfile.darkModeEnabled)
                LaunchSessionPrefs.updateSelectedCourseId(appContext, restoredProfile.selectedCourseId)
                lastJsonPreview.value = repository.exportActivityToJson()
                dismissedWelcomePrompt.value = true
                hasEnteredApp.value = true
                statusMessage.value =
                    "Data \"@${restoredProfile.username}\" (${restoredProfile.xp} XP) berhasil dipulihkan!"
            }.onFailure {
                statusMessage.value =
                    "File JSON tidak valid atau format tidak sesuai backup LingoBloom."
            }
        }
    }

    fun showInterstitialIfReady(
        activity: Activity?,
        onComplete: () -> Unit,
    ) {
        val manager = adMobManager
        if (manager != null) {
            manager.showInterstitialIfReady(activity = activity, onComplete = onComplete)
        } else {
            onComplete()
        }
    }

    fun showAppOpenIfReady(
        activity: Activity?,
        onComplete: () -> Unit = {},
    ) {
        val manager = adMobManager
        if (manager != null) {
            manager.showAppOpenAdIfAvailable(activity = activity, onComplete = onComplete)
        } else {
            onComplete()
        }
    }

    fun stopActiveAudio() {
        celebrationJob?.cancel()
        celebrationJob = null
        speechCoach.stop()
        soundEffectPlayer?.stop()
    }

    fun refreshStorageUsage(context: Context? = appContext) {
        val ctx = context?.applicationContext ?: return
        viewModelScope.launch {
            _storageUsage.value = StorageMaintenanceManager.inspectStorageUsage(ctx)
        }
    }

    fun cleanTemporaryCacheNow(context: Context? = appContext) {
        val ctx = context?.applicationContext ?: return
        viewModelScope.launch {
            val report = StorageMaintenanceManager.runMaintenanceIfNeeded(
                context = ctx,
                database = database,
                force = true,
            )
            _storageUsage.value = report.snapshotAfter
            val freedReadable = StorageMaintenanceManager.formatSizeReadable(report.freedBytes)
            statusMessage.value = if (report.freedBytes > 0L) {
                "Cache dibersihkan ($freedReadable dibebaskan). Progres & database belajar tetap aman."
            } else {
                "Cache sudah bersih & database teroptimasi. Progres belajar tetap aman."
            }
        }
    }

    fun notifyMessage(msg: String) {
        statusMessage.value = msg
    }

    fun consumeStatusMessage() {
        statusMessage.value = null
    }

    private data class RepoExtras(
        val storyMap: Map<String, StoryProgressEntity>,
        val quizMap: Map<String, ModuleQuizResultEntity>,
        val jsonPreview: String?,
        val tts: Triple<Boolean, String?, Boolean>,
    )

    private data class TransientFlags(
        val category: FlashcardCategory,
        val pendingAdTarget: AdRewardTarget?,
        val statusMessage: String?,
        val dismissedWelcome: Boolean,
        val enteredApp: Boolean,
        val isProfileInitialized: Boolean,
    )

    class Factory(
        private val repository: LingoBloomRepository,
        private val speechCoach: SpeechCoach,
        private val rewardedAdController: RewardedAdController,
        private val adMobManager: AdMobManager? = null,
        private val soundEffectPlayer: SoundEffectPlayer? = null,
        private val appContext: Context? = null,
        private val database: AppDatabase? = null,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LingoBloomViewModel(
                repository = repository,
                speechCoach = speechCoach,
                rewardedAdController = rewardedAdController,
                adMobManager = adMobManager,
                soundEffectPlayer = soundEffectPlayer,
                appContext = appContext,
                database = database,
            ) as T
        }
    }
}
