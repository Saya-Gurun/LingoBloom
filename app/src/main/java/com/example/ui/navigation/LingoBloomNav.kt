package com.example.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.model.CurriculumCatalog
import com.example.model.FlashcardCategory
import com.example.model.ModuleQuizCatalog
import com.example.service.findActivity
import com.example.ui.LingoBloomViewModel
import com.example.ui.components.RewardedAdUnlockDialog
import com.example.ui.components.UsernamePromptDialog
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.screens.LeagueScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LessonPlayerScreen
import com.example.ui.screens.ModuleQuizScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StoriesScreen
import com.example.ui.screens.VisualFlashcardPracticeScreen
import com.example.ui.screens.WelcomeEntryScreen
import kotlinx.serialization.Serializable

@Serializable
object LearnRoute

@Serializable
object StoriesRoute

@Serializable
object FlashcardsRoute

@Serializable
object LeagueRoute

@Serializable
object ProfileRoute

@Serializable
data class LessonPlayerRoute(val lessonId: String)

@Serializable
data class ModuleQuizRoute(val quizId: String)

@Serializable
data class VisualFlashcardRoute(val categoryId: String = "all")

private data class TopLevelDestination<T : Any>(
    val route: T,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

@Composable
fun LingoBloomAppShell(viewModel: LingoBloomViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val storageUsage by viewModel.storageUsage.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val hostActivity = remember(context) { context.findActivity() }
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    var showEditUsernameDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeStatusMessage()
        }
    }

    val destinations = remember {
        listOf(
            TopLevelDestination(
                route = LearnRoute,
                label = "Belajar",
                selectedIcon = Icons.Rounded.Map,
                unselectedIcon = Icons.Outlined.Map,
                testTag = "nav_learn",
            ),
            TopLevelDestination(
                route = StoriesRoute,
                label = "Cerita",
                selectedIcon = Icons.AutoMirrored.Rounded.MenuBook,
                unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
                testTag = "nav_stories",
            ),
            TopLevelDestination(
                route = FlashcardsRoute,
                label = "Ulasan",
                selectedIcon = Icons.Rounded.Layers,
                unselectedIcon = Icons.Outlined.Layers,
                testTag = "nav_flashcards",
            ),
            TopLevelDestination(
                route = LeagueRoute,
                label = "Liga",
                selectedIcon = Icons.Rounded.EmojiEvents,
                unselectedIcon = Icons.Outlined.EmojiEvents,
                testTag = "nav_league",
            ),
            TopLevelDestination(
                route = ProfileRoute,
                label = "Profil",
                selectedIcon = Icons.Rounded.Person,
                unselectedIcon = Icons.Outlined.Person,
                testTag = "nav_profile",
            ),
        )
    }

    val openQuickPractice: () -> Unit = {
        val nextLesson = state.lessons.firstOrNull { lesson ->
            val progress = state.lessonProgress[lesson.id]
            val unlocked = progress?.isUnlocked ?: lesson.isFreeByDefault
            val completed = progress?.isCompleted == true
            unlocked && !completed
        } ?: state.lessons.firstOrNull()
        if (nextLesson != null) {
            navController.navigate(LessonPlayerRoute(nextLesson.id))
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isInFullScreenStudy =
        currentDestination?.hasRoute<LessonPlayerRoute>() == true ||
            currentDestination?.hasRoute<ModuleQuizRoute>() == true ||
            currentDestination?.hasRoute<VisualFlashcardRoute>() == true

    if (!state.isSessionReady) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        )
        return
    }

    AnimatedContent(
        targetState = state.showEntryScreen,
        transitionSpec = {
            (fadeIn(tween(340)) + scaleIn(initialScale = 0.97f, animationSpec = tween(340)))
                .togetherWith(
                    fadeOut(tween(240)) + slideOutVertically(animationSpec = tween(240)) { -it / 12 },
                )
        },
        label = "app_entry_transition",
    ) { showEntry ->
        if (showEntry) {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            ) { entryPadding ->
                WelcomeEntryScreen(
                    state = state,
                    onEnterWithUsername = viewModel::enterWithUsername,
                    onRestoreFromJsonAndEnter = viewModel::restoreFromJsonAndEnter,
                    onNotifyMessage = viewModel::notifyMessage,
                    modifier = Modifier.padding(entryPadding),
                )
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail && !isInFullScreenStudy) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(30.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                            ),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .widthIn(max = 560.dp)
                                .fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                destinations.forEach { dest ->
                                    val selected = currentDestination?.hasRoute(dest.route::class) == true
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(20.dp))
                                            .clickable {
                                                navController.navigate(dest.route) {
                                                    popUpTo(navController.graph.findStartDestination().id) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                            .padding(vertical = 4.dp)
                                            .testTag(dest.testTag),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .width(50.dp)
                                                .height(30.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (selected) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else {
                                                        Color.Transparent
                                                    },
                                                ),
                                        ) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label,
                                                tint = if (selected) {
                                                    MaterialTheme.colorScheme.onPrimary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                        Text(
                                            text = dest.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavRail && !isInFullScreenStudy) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentDestination?.hasRoute(dest.route::class) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outline)
                }

                NavHost(
                    navController = navController,
                    startDestination = LearnRoute,
                    modifier = Modifier.weight(1f),
                ) {
                    composable<LearnRoute> {
                        LearnScreen(
                            state = state,
                            onSelectCourse = viewModel::selectCourse,
                            onOpenLesson = { lesson ->
                                navController.navigate(LessonPlayerRoute(lesson.id))
                            },
                            onOpenModuleQuiz = { quiz ->
                                navController.navigate(ModuleQuizRoute(quiz.id))
                            },
                            onRequestAdUnlock = viewModel::requestUnlockLessonWithAd,
                            onSpeakPhrase = { phrase, key ->
                                viewModel.speakTargetPhrase(phrase, slow = false, utteranceKey = key)
                            },
                            onEditUsernameClick = { showEditUsernameDialog = true },
                            onOpenCertificateClick = {
                                navController.navigate(ProfileRoute) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                        )
                    }
                    composable<StoriesRoute> {
                        StoriesScreen(
                            state = state,
                            onQuickPracticeClick = openQuickPractice,
                            onEditUsernameClick = { showEditUsernameDialog = true },
                            onRequestAdUnlockStory = viewModel::requestUnlockStoryWithAd,
                            onRequestAdUnlockStoryTranslation = viewModel::requestUnlockStoryTranslationWithAd,
                            onUnlockStoryWithCoins = viewModel::unlockStoryWithCoins,
                            onSpeakPhrase = { phrase, key ->
                                viewModel.speakTargetPhrase(phrase, slow = false, utteranceKey = key)
                            },
                            onStoryCompleted = { completedStory ->
                                viewModel.recordStoryCompletion(completedStory)
                            },
                        )
                    }
                    composable<FlashcardsRoute> {
                        FlashcardsScreen(
                            state = state,
                            onQuickPracticeClick = openQuickPractice,
                            onEditUsernameClick = { showEditUsernameDialog = true },
                            onSelectCategory = viewModel::selectFlashcardCategory,
                            onSpeakPhrase = viewModel::speakTargetPhrase,
                            onReviewCard = viewModel::reviewFlashcard,
                            onToggleBookmark = viewModel::toggleFlashcardBookmark,
                            onOpenVisualPractice = {
                                navController.navigate(
                                    VisualFlashcardRoute(state.selectedFlashcardCategory.id),
                                )
                            },
                        )
                    }
                    composable<LeagueRoute> {
                        LeagueScreen(
                            state = state,
                            onQuickPracticeClick = openQuickPractice,
                            onEditUsernameClick = { showEditUsernameDialog = true },
                            onBuyStreakFreeze = viewModel::buyStreakFreeze,
                            onRefillHearts = viewModel::refillHearts,
                            onBuyXpBoost = viewModel::buyXpBoost,
                            onClaimFreeCoins = viewModel::requestBonusCoinsWithAd,
                        )
                    }
                    composable<ProfileRoute> {
                        LaunchedEffect(Unit) {
                            viewModel.refreshStorageUsage(context)
                        }
                        ProfileScreen(
                            state = state,
                            storageUsage = storageUsage,
                            onRefreshStorageUsage = { viewModel.refreshStorageUsage(context) },
                            onCleanTemporaryCache = { viewModel.cleanTemporaryCacheNow(context) },
                            onQuickPracticeClick = openQuickPractice,
                            onEditUsername = { showEditUsernameDialog = true },
                            onSaveUsernameInline = viewModel::saveUsername,
                            onSavePreferences = viewModel::updateProfilePreferences,
                            onPreviewCelebrationSound = { pitchId, chimeId, speedId ->
                                viewModel.previewCelebrationSound(
                                    course = state.selectedCourse,
                                    voicePitchStyleId = pitchId,
                                    celebrationChimeStyleId = chimeId,
                                    ttsSpeedModeId = speedId,
                                )
                            },
                            onToggleDarkMode = viewModel::toggleDarkMode,
                            onToggleSoundEffects = viewModel::toggleSoundEffects,
                            onResetProgress = viewModel::resetLearningProgress,
                            onPrepareExportJson = viewModel::prepareExportJson,
                            onRestoreFromJson = viewModel::restoreFromJson,
                            onRefreshJsonPreview = viewModel::refreshJsonPreview,
                            onSaveCertificateName = viewModel::saveCertificateHolderName,
                            onNotifyMessage = viewModel::notifyMessage,
                        )
                    }
                    composable<LessonPlayerRoute> { backStackEntry ->
                        val args = backStackEntry.toRoute<LessonPlayerRoute>()
                        val lesson = CurriculumCatalog.lessonById(args.lessonId)
                        if (lesson != null) {
                            DisposableEffect(lesson.id) {
                                onDispose {
                                    viewModel.stopActiveAudio()
                                }
                            }
                            val unitLessons = remember(lesson.courseId, lesson.unitTitle) {
                                CurriculumCatalog.lessonsForCourse(lesson.courseId)
                                    .filter { it.unitTitle == lesson.unitTitle }
                            }
                            var shouldShowUnitAdOnExit by remember(lesson.id) { mutableStateOf(false) }

                            LessonPlayerScreen(
                                lesson = lesson,
                                onSpeakPhrase = { phrase, slow ->
                                    viewModel.speakTargetPhrase(phrase, slow)
                                },
                                onLessonFinished = { score ->
                                    val wasLessonIncomplete =
                                        state.lessonProgress[lesson.id]?.isCompleted != true
                                    val otherUnitLessonsComplete = unitLessons
                                        .filter { it.id != lesson.id }
                                        .all { state.lessonProgress[it.id]?.isCompleted == true }
                                    shouldShowUnitAdOnExit =
                                        wasLessonIncomplete && otherUnitLessonsComplete
                                    viewModel.recordLessonCompletion(lesson, score)
                                },
                                onExit = { navController.popBackStack() },
                                onFinishedExit = {
                                    if (shouldShowUnitAdOnExit) {
                                        viewModel.showInterstitialIfReady(hostActivity) {
                                            navController.popBackStack()
                                        }
                                    } else {
                                        navController.popBackStack()
                                    }
                                },
                                voicePitchStyleId = state.profile.voicePitchStyleId,
                                celebrationChimeStyleId = state.profile.celebrationChimeStyleId,
                                isSoundEffectsEnabled = state.profile.soundEffectsEnabled,
                                isCelebrationAudioPlaying = state.isCelebrationAudioPlaying,
                                onPlayCelebrationAudio = viewModel::playLessonCelebrationAudio,
                                savedPhraseProgressIds = state.flashcardProgress
                                    .filterValues { it.isBookmarked }
                                    .keys,
                                onToggleSavePhrase = viewModel::toggleFlashcardBookmark,
                            )
                        } else {
                            LaunchedEffect(Unit) { navController.popBackStack() }
                        }
                    }
                    composable<ModuleQuizRoute> { backStackEntry ->
                        val args = backStackEntry.toRoute<ModuleQuizRoute>()
                        val quiz = ModuleQuizCatalog.quizById(args.quizId)
                        if (quiz != null) {
                            DisposableEffect(quiz.id) {
                                onDispose {
                                    viewModel.stopActiveAudio()
                                }
                            }
                            ModuleQuizScreen(
                                quiz = quiz,
                                previousBestScore = state.moduleQuizResults[quiz.id]?.bestScorePercent,
                                onSpeakPhrase = { phrase ->
                                    viewModel.speakTargetPhrase(phrase, slow = false)
                                },
                                onQuizCompleted = { correct, total ->
                                    viewModel.recordModuleQuizCompletion(quiz, correct, total)
                                },
                                onExit = { navController.popBackStack() },
                                onFinishedExit = {
                                    viewModel.showInterstitialIfReady(hostActivity) {
                                        navController.popBackStack()
                                    }
                                },
                            )
                        } else {
                            LaunchedEffect(Unit) { navController.popBackStack() }
                        }
                    }
                    composable<VisualFlashcardRoute> { backStackEntry ->
                        val args = backStackEntry.toRoute<VisualFlashcardRoute>()
                        val initialCategory = FlashcardCategory.entries.firstOrNull {
                            it.id == args.categoryId
                        } ?: FlashcardCategory.ALL
                        DisposableEffect(initialCategory.id) {
                            onDispose {
                                viewModel.stopActiveAudio()
                            }
                        }
                        VisualFlashcardPracticeScreen(
                            course = state.selectedCourse,
                            allCourseCards = CurriculumCatalog.flashcardsForCourse(state.selectedCourse.id),
                            flashcardProgress = state.flashcardProgress,
                            initialCategory = initialCategory,
                            activeUtteranceKey = state.activeUtteranceKey,
                            onSpeakPhrase = viewModel::speakTargetPhrase,
                            onReviewCard = viewModel::reviewFlashcard,
                            onToggleBookmark = viewModel::toggleFlashcardBookmark,
                            onExit = { navController.popBackStack() },
                            onFinishedExit = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }
    }
    }

    // Rewarded Ad Unlock Modal (Lessons, Free Stories, or +25 Bonus Coins)
    state.pendingAdRewardTarget?.let { target ->
        RewardedAdUnlockDialog(
            target = target,
            adController = viewModel.rewardedAdController,
            onRewardEarned = viewModel::completeAdReward,
            onDismiss = viewModel::cancelAdUnlock,
        )
    }

    // Manual username edit dialog (initial entry is handled by WelcomeEntryScreen)
    if (showEditUsernameDialog) {
        UsernamePromptDialog(
            initialUsername = state.profile.username,
            isFirstTime = false,
            onSave = { newName ->
                showEditUsernameDialog = false
                viewModel.saveUsername(newName)
            },
            onDismiss = {
                showEditUsernameDialog = false
                viewModel.dismissWelcomeUsernameModal()
            },
        )
    }
}
