package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import com.example.ui.components.rememberSampledImagePainter
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CurriculumCatalog
import com.example.model.FlashcardCategory
import com.example.model.SavedReviewBuilder
import com.example.model.SavedReviewSource
import com.example.ui.LingoBloomUiState
import com.example.ui.components.BloomHeroCard
import com.example.ui.components.BloomHeroMascotAvatar
import com.example.ui.components.BloomHeroStandardHeader
import com.example.ui.components.CompactUserStatusStrip
import com.example.ui.components.LingoBloomBrandBar
import com.example.ui.theme.LocalBloomExtendedColors
import com.example.ui.theme.OutfitFontFamily

private enum class StudyCardsMode {
    FLASHCARD,
    SAVED_REVIEW,
    VOCAB_LIST,
}

@Composable
fun FlashcardsScreen(
    state: LingoBloomUiState,
    onQuickPracticeClick: () -> Unit,
    onEditUsernameClick: () -> Unit,
    onSelectCategory: (FlashcardCategory) -> Unit,
    onSpeakPhrase: (text: String, slow: Boolean, utteranceKey: String) -> Unit,
    onReviewCard: (String, Boolean) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenVisualPractice: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val cards = state.flashcards
    var studyMode by remember { mutableStateOf(StudyCardsMode.FLASHCARD) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    var currentIndex by remember(state.selectedCourse.id, state.selectedFlashcardCategory) {
        mutableIntStateOf(0)
    }
    var isFlipped by remember(state.selectedCourse.id, state.selectedFlashcardCategory, currentIndex) {
        mutableStateOf(false)
    }

    val allCourseCards = remember(state.selectedCourse.id) {
        CurriculumCatalog.flashcardsForCourse(state.selectedCourse.id)
    }
    val savedReviewCards = remember(
        state.selectedCourse.id,
        allCourseCards,
        state.lessons,
        state.lessonProgress,
        state.flashcardProgress,
    ) {
        SavedReviewBuilder.buildReviewDeck(
            courseId = state.selectedCourse.id,
            courseFlashcards = allCourseCards,
            courseLessons = state.lessons,
            lessonProgress = state.lessonProgress,
            flashcardProgress = state.flashcardProgress,
        )
    }

    var savedReviewFilter by remember(state.selectedCourse.id) {
        mutableStateOf(SavedReviewFilter.ALL)
    }
    val filteredSavedReviewCards = remember(savedReviewCards, savedReviewFilter) {
        when (savedReviewFilter) {
            SavedReviewFilter.ALL -> savedReviewCards
            SavedReviewFilter.SAVED_WORDS -> savedReviewCards.filter {
                it.source == SavedReviewSource.SAVED_WORD || it.source == SavedReviewSource.BOTH
            }
            SavedReviewFilter.COMPLETED_LESSONS -> savedReviewCards.filter {
                it.source == SavedReviewSource.COMPLETED_LESSON || it.source == SavedReviewSource.BOTH
            }
        }
    }
    var savedReviewIndex by remember(state.selectedCourse.id, savedReviewFilter) {
        mutableIntStateOf(0)
    }
    var isSavedCardFlipped by remember(state.selectedCourse.id, savedReviewFilter, savedReviewIndex) {
        mutableStateOf(false)
    }

    var vocabSearchQuery by remember(state.selectedCourse.id) { mutableStateOf("") }
    val filteredVocabCards = remember(cards, vocabSearchQuery) {
        val q = vocabSearchQuery.trim().lowercase()
        if (q.isEmpty()) {
            cards
        } else {
            cards.filter {
                it.frontWord.lowercase().contains(q) ||
                    it.phonetic.lowercase().contains(q) ||
                    it.meaningIndonesia.lowercase().contains(q)
            }
        }
    }

    LaunchedEffect(cards.size) {
        if (currentIndex >= cards.size) {
            currentIndex = 0
        }
    }
    LaunchedEffect(filteredSavedReviewCards.size) {
        if (savedReviewIndex >= filteredSavedReviewCards.size) {
            savedReviewIndex = 0
        }
    }

    val extended = LocalBloomExtendedColors.current
    val masteredCount = cards.count { (state.flashcardProgress[it.id]?.masteryLevel ?: 0) >= 1 }
    val newWordsCount = cards.count { (state.flashcardProgress[it.id]?.masteryLevel ?: 0) == 0 }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LingoBloomBrandBar(
            onQuickPracticeClick = onQuickPracticeClick,
            profile = state.profile,
            onEditUsernameClick = onEditUsernameClick,
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .testTag("flashcards_lazy_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Sleek Status Pill Strip
                item(key = "fc_compact_status") {
                    CompactUserStatusStrip(
                        profile = state.profile,
                        onEditUsernameClick = onEditUsernameClick,
                    )
                }

                // Purple Hero Card with Embedded Mode Segmented Switcher (Semua | Tersimpan | Kamus)
                item(key = "fc_header_card") {
                    BloomHeroCard(cornerRadius = 24.dp) {
                        BloomHeroStandardHeader(
                            badgeText = "${cards.size} KARTU KOSAKATA",
                            title = "Ulasan & Flashcard",
                            subtitle = "Dikuasai: $masteredCount / ${cards.size} kartu · Pengulangan berjarak",
                            rightAccessory = { BloomHeroMascotAvatar(size = 66.dp) },
                        )

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.Black.copy(alpha = 0.22f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                StudyCardsMode.entries.forEach { mode ->
                                    val selected = studyMode == mode
                                    val label = when (mode) {
                                        StudyCardsMode.FLASHCARD -> "Semua (${cards.size})"
                                        StudyCardsMode.SAVED_REVIEW -> "Tersimpan (${savedReviewCards.size})"
                                        StudyCardsMode.VOCAB_LIST -> "Kamus (${cards.size})"
                                    }
                                    Surface(
                                        onClick = { studyMode = mode },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) Color.White else Color.Transparent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("mode_${mode.name.lowercase()}"),
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                            color = if (selected) Color(0xFF6D28D9) else Color.White.copy(alpha = 0.9f),
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick Visual Practice CTA + Category Filter Row
                item(key = "fc_controls_strip") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = onOpenVisualPractice,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("open_visual_flashcard_practice"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (newWordsCount > 0) "Latihan Visual ($newWordsCount)" else "Latihan Visual",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Box {
                            val categoryLabel = if (state.selectedFlashcardCategory == FlashcardCategory.ALL) {
                                "Semua Kategori"
                            } else {
                                state.selectedFlashcardCategory.label
                            }
                            Surface(
                                onClick = { categoryMenuExpanded = true },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("flashcard_category_dropdown"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = categoryLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "Pilih kategori kosakata",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(17.dp),
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = categoryMenuExpanded,
                                onDismissRequest = { categoryMenuExpanded = false },
                            ) {
                                FlashcardCategory.entries.forEach { category ->
                                    val selected = state.selectedFlashcardCategory == category
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = category.label,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            )
                                        },
                                        onClick = {
                                            categoryMenuExpanded = false
                                            onSelectCategory(category)
                                        },
                                        modifier = Modifier.testTag("flashcard_cat_${category.id}"),
                                    )
                                }
                            }
                        }
                    }
                }

                if (studyMode == StudyCardsMode.SAVED_REVIEW) {
                    savedReviewSectionItems(
                        allSavedReviewCards = savedReviewCards,
                        filteredCards = filteredSavedReviewCards,
                        activeFilter = savedReviewFilter,
                        onSelectFilter = {
                            savedReviewFilter = it
                            savedReviewIndex = 0
                            isSavedCardFlipped = false
                        },
                        currentIndex = savedReviewIndex,
                        onSelectIndex = { savedReviewIndex = it },
                        isFlipped = isSavedCardFlipped,
                        onFlipChange = { isSavedCardFlipped = it },
                        progressMap = state.flashcardProgress,
                        activeUtteranceKey = state.activeUtteranceKey,
                        onSpeakPhrase = onSpeakPhrase,
                        onReviewCard = onReviewCard,
                        onToggleBookmark = onToggleBookmark,
                        onExploreAllCards = { studyMode = StudyCardsMode.FLASHCARD },
                    )
                } else if (cards.isEmpty()) {
                    item(key = "fc_empty_cat") {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 36.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Translate,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(34.dp),
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "Belum ada kosakata di kategori ini",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Pilih kategori \"Semua\" untuk melihat semua kartu kosakata.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                } else if (studyMode == StudyCardsMode.VOCAB_LIST) {
                    vocabularyListItems(
                        filteredItems = filteredVocabCards,
                        searchQuery = vocabSearchQuery,
                        onSearchQueryChange = { vocabSearchQuery = it },
                        progressMap = state.flashcardProgress,
                        activeUtteranceKey = state.activeUtteranceKey,
                        onSpeakPhrase = onSpeakPhrase,
                        onToggleBookmark = onToggleBookmark,
                    )
                } else {
                    item(key = "fc_active_deck") {
                        val card = cards[currentIndex.coerceIn(0, cards.lastIndex)]
                        val cardProgress = state.flashcardProgress[card.id]
                        val isBookmarked = cardProgress?.isBookmarked == true
                        val masteryLevel = cardProgress?.masteryLevel ?: 0

                        val frontNormalKey = "fc_front_normal_${card.id}"
                        val frontSlowKey = "fc_front_slow_${card.id}"
                        val backExampleKey = "fc_example_${card.id}"
                        val isFrontNormalSpeaking = state.activeUtteranceKey == frontNormalKey
                        val isFrontSlowSpeaking = state.activeUtteranceKey == frontSlowKey
                        val isBackExampleSpeaking = state.activeUtteranceKey == backExampleKey

                        val rotation by animateFloatAsState(
                            targetValue = if (isFlipped) 180f else 0f,
                            animationSpec = tween(durationMillis = 360),
                            label = "card_flip",
                        )

                        // Soft Lavender Outer Flashcard Stage Card matching Ulasan screenshot
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                // Top Header Row: Category Pill + Card Counter + Bookmark
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                                    ) {
                                        Text(
                                            text = card.category.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Kartu ${currentIndex + 1} / ${cards.size}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        IconButton(
                                            onClick = { onToggleBookmark(card.id) },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("flashcard_bookmark_button"),
                                        ) {
                                            Icon(
                                                imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                contentDescription = "Simpan kartu",
                                                tint = if (isBookmarked) extended.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }

                                // Inner Flippable Flashcard with crisp Purple Border
                                Surface(
                                    color = if (rotation <= 90f) {
                                        MaterialTheme.colorScheme.surface
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                    },
                                    shape = RoundedCornerShape(22.dp),
                                    border = BorderStroke(
                                        width = 1.5.dp,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
                                    ),
                                    shadowElevation = 2.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 240.dp)
                                        .graphicsLayer {
                                            rotationY = rotation
                                            cameraDistance = 12f * density
                                        }
                                        .clip(RoundedCornerShape(22.dp))
                                        .clickable { isFlipped = !isFlipped }
                                        .testTag("flashcard_flip_surface"),
                                ) {
                                    if (rotation <= 90f) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 20.dp, vertical = 22.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = if (masteryLevel >= 1) extended.successContainer else extended.goldContainer,
                                            ) {
                                                Text(
                                                    text = if (masteryLevel >= 1) "Hafal Lv.$masteryLevel" else "Perlu Diulang",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (masteryLevel >= 1) extended.onSuccessContainer else extended.onGoldContainer,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                                )
                                            }

                                            if (card.illustrationRes != null) {
                                                Image(
                                                    painter = rememberSampledImagePainter(
                                                        resId = card.illustrationRes,
                                                        targetWidthDp = 320.dp,
                                                        targetHeightDp = 110.dp,
                                                        preferRgb565 = true,
                                                    ),
                                                    contentDescription = card.meaningIndonesia,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(110.dp)
                                                        .clip(RoundedCornerShape(14.dp)),
                                                )
                                            }
                                            Text(
                                                text = card.phonetic,
                                                fontFamily = FontFamily.SansSerif,
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center,
                                            )
                                            Text(
                                                text = card.frontWord,
                                                fontFamily = OutfitFontFamily,
                                                fontSize = 27.sp,
                                                lineHeight = 33.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
                                            )

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                OutlinedButton(
                                                    onClick = { onSpeakPhrase(card.frontWord, false, frontNormalKey) },
                                                    shape = RoundedCornerShape(14.dp),
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                                    colors = if (isFrontNormalSpeaking) {
                                                        ButtonDefaults.outlinedButtonColors(
                                                            containerColor = MaterialTheme.colorScheme.primary,
                                                            contentColor = MaterialTheme.colorScheme.onPrimary,
                                                        )
                                                    } else {
                                                        ButtonDefaults.outlinedButtonColors(
                                                            containerColor = MaterialTheme.colorScheme.surface,
                                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                                        )
                                                    },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp)
                                                        .testTag("flashcard_speak_normal"),
                                                ) {
                                                    Icon(
                                                        imageVector = if (isFrontNormalSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                                        contentDescription = null,
                                                        tint = if (isFrontNormalSpeaking) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(18.dp),
                                                    )
                                                    Spacer(Modifier.width(6.dp))
                                                    Text(
                                                        text = if (isFrontNormalSpeaking) "Berhenti" else "Dengarkan Pelafalan",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                    )
                                                }
                                                OutlinedButton(
                                                    onClick = { onSpeakPhrase(card.frontWord, true, frontSlowKey) },
                                                    shape = RoundedCornerShape(14.dp),
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                                    colors = if (isFrontSlowSpeaking) {
                                                        ButtonDefaults.outlinedButtonColors(
                                                            containerColor = MaterialTheme.colorScheme.primary,
                                                            contentColor = MaterialTheme.colorScheme.onPrimary,
                                                        )
                                                    } else {
                                                        ButtonDefaults.outlinedButtonColors(
                                                            containerColor = MaterialTheme.colorScheme.surface,
                                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        )
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                                    modifier = Modifier
                                                        .height(48.dp)
                                                        .testTag("flashcard_speak_slow"),
                                                ) {
                                                    Icon(
                                                        imageVector = if (isFrontSlowSpeaking) Icons.Rounded.Stop else Icons.Rounded.SlowMotionVideo,
                                                        contentDescription = "Pelafalan pelan",
                                                        modifier = Modifier.size(18.dp),
                                                    )
                                                }
                                            }

                                            Button(
                                                onClick = { isFlipped = true },
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(48.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.FlipCameraAndroid,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = "Balik Kartu untuk Lihat Arti",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            }
                                        }
                                    } else {
                                        // Back Face
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .graphicsLayer { rotationY = 180f }
                                                .padding(20.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Text(
                                                text = "ARTI BAHASA INDONESIA",
                                                style = MaterialTheme.typography.labelSmall,
                                                letterSpacing = 0.7.sp,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            Text(
                                                text = card.meaningIndonesia,
                                                fontFamily = OutfitFontFamily,
                                                style = MaterialTheme.typography.headlineSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                                            Text(
                                                text = card.exampleTarget,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            Text(
                                                text = card.exampleIndonesia,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Text(
                                                text = "Catatan: ${card.culturalNote}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                OutlinedButton(
                                                    onClick = { onSpeakPhrase(card.exampleTarget, false, backExampleKey) },
                                                    shape = RoundedCornerShape(14.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp),
                                                ) {
                                                    Icon(
                                                        imageVector = if (isBackExampleSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(17.dp),
                                                    )
                                                    Spacer(Modifier.width(5.dp))
                                                    Text(
                                                        text = if (isBackExampleSpeaking) "Berhenti" else "Putar Contoh",
                                                        style = MaterialTheme.typography.labelMedium,
                                                    )
                                                }
                                                OutlinedButton(
                                                    onClick = { isFlipped = false },
                                                    shape = RoundedCornerShape(14.dp),
                                                    modifier = Modifier.height(48.dp),
                                                ) {
                                                    Text("Kembali", style = MaterialTheme.typography.labelMedium)
                                                }
                                            }
                                        }
                                    }
                                }

                                // Mastery Actions
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            onReviewCard(card.id, false)
                                            isFlipped = false
                                            currentIndex = (currentIndex + 1) % cards.size
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("flashcard_need_practice"),
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Latih Lagi", style = MaterialTheme.typography.labelLarge)
                                    }
                                    Button(
                                        onClick = {
                                            onReviewCard(card.id, true)
                                            isFlipped = false
                                            currentIndex = (currentIndex + 1) % cards.size
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = extended.success,
                                            contentColor = Color.White,
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("flashcard_mastered"),
                                    ) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(17.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Hafal (+5 XP)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Previous / Next Navigation Buttons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            isFlipped = false
                                            currentIndex = if (currentIndex == 0) cards.lastIndex else currentIndex - 1
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Kartu sebelumnya")
                                        Text("Sebelumnya", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            isFlipped = false
                                            currentIndex = (currentIndex + 1) % cards.size
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                    ) {
                                        Text("Berikutnya", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Kartu berikutnya")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
