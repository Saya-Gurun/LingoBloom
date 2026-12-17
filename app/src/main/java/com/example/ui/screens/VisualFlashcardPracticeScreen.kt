package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import com.example.ui.components.rememberSampledImagePainter
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FlashcardProgressEntity
import com.example.model.CourseLanguage
import com.example.model.FlashcardCategory
import com.example.model.FlashcardItem
import com.example.ui.theme.LocalBloomExtendedColors
import com.example.ui.theme.OutfitFontFamily
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.launch

private const val VISUAL_BATCH_SIZE = 10

private enum class DeckFocusFilter(val id: String, val label: String) {
    NEW_WORDS("new", "Kosakata Baru"),
    BOOKMARKED("bookmarked", "Tersimpan"),
    ALL("all", "Semua"),
    MASTERED("mastered", "Sudah Hafal"),
}

private enum class VisualPracticeMode(val id: String, val label: String) {
    CARD_FLIP("flip", "Kartu Visual"),
    VISUAL_QUIZ("quiz", "Tebak Arti"),
}

@Composable
fun VisualFlashcardPracticeScreen(
    course: CourseLanguage,
    allCourseCards: List<FlashcardItem>,
    flashcardProgress: Map<String, FlashcardProgressEntity>,
    initialCategory: FlashcardCategory,
    activeUtteranceKey: String?,
    onSpeakPhrase: (text: String, slow: Boolean, utteranceKey: String) -> Unit,
    onReviewCard: (cardId: String, mastered: Boolean) -> Unit,
    onToggleBookmark: (cardId: String) -> Unit,
    onExit: () -> Unit,
    onFinishedExit: () -> Unit = onExit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalBloomExtendedColors.current
    val scope = rememberCoroutineScope()

    var selectedCategory by remember(course.id, initialCategory) {
        mutableStateOf(initialCategory)
    }

    val initialDeckFocus = remember(course.id) {
        val hasNew = allCourseCards.any { (flashcardProgress[it.id]?.masteryLevel ?: 0) == 0 }
        if (hasNew) DeckFocusFilter.NEW_WORDS else DeckFocusFilter.ALL
    }
    var deckFocus by remember(course.id) { mutableStateOf(initialDeckFocus) }
    var practiceMode by remember(course.id) { mutableStateOf(VisualPracticeMode.CARD_FLIP) }
    var autoAudioEnabled by remember { mutableStateOf(false) }

    // Batch sequencing & snapshot IDs so reviewing a "New" word does not remove it mid-round
    var batchOffset by remember(course.id, deckFocus, selectedCategory) { mutableIntStateOf(0) }
    var sessionResetCounter by remember(course.id, deckFocus, selectedCategory) { mutableIntStateOf(0) }

    val cardsByCategory = remember(allCourseCards, selectedCategory) {
        if (selectedCategory == FlashcardCategory.ALL) {
            allCourseCards
        } else {
            allCourseCards.filter { it.category == selectedCategory }
        }
    }

    val newCount = cardsByCategory.count { (flashcardProgress[it.id]?.masteryLevel ?: 0) == 0 }
    val bookmarkedCount = cardsByCategory.count { flashcardProgress[it.id]?.isBookmarked == true }
    val masteredCount = cardsByCategory.count { (flashcardProgress[it.id]?.masteryLevel ?: 0) >= 1 }

    val sessionCardIds = remember(course.id, deckFocus, selectedCategory, batchOffset, sessionResetCounter) {
        val matching = when (deckFocus) {
            DeckFocusFilter.NEW_WORDS -> cardsByCategory.filter {
                (flashcardProgress[it.id]?.masteryLevel ?: 0) == 0
            }
            DeckFocusFilter.BOOKMARKED -> cardsByCategory.filter {
                flashcardProgress[it.id]?.isBookmarked == true
            }
            DeckFocusFilter.MASTERED -> cardsByCategory.filter {
                (flashcardProgress[it.id]?.masteryLevel ?: 0) >= 1
            }
            DeckFocusFilter.ALL -> cardsByCategory
        }
        val safeStart = if (batchOffset < matching.size) batchOffset else 0
        matching.drop(safeStart).take(VISUAL_BATCH_SIZE).map { it.id }
    }

    val cardLookup = remember(allCourseCards) { allCourseCards.associateBy { it.id } }
    val sessionCards = remember(sessionCardIds, cardLookup) {
        sessionCardIds.mapNotNull { cardLookup[it] }
    }

    var currentIndex by remember(sessionCardIds) { mutableIntStateOf(0) }
    var isFlipped by remember(sessionCardIds, currentIndex) { mutableStateOf(false) }
    var reviewedMasteredIds by remember(sessionCardIds) { mutableStateOf(emptySet<String>()) }
    var reviewedPracticeIds by remember(sessionCardIds) { mutableStateOf(emptySet<String>()) }
    var sessionXpEarned by remember(sessionCardIds) { mutableIntStateOf(0) }
    var isBatchComplete by remember(sessionCardIds) { mutableStateOf(false) }

    // Quiz state for Visual Recall mode
    var selectedQuizOption by remember(sessionCardIds, currentIndex, practiceMode) {
        mutableStateOf<String?>(null)
    }

    val currentCard = sessionCards.getOrNull(currentIndex.coerceIn(0, (sessionCards.size - 1).coerceAtLeast(0)))

    LaunchedEffect(currentCard?.id, autoAudioEnabled, isBatchComplete) {
        if (autoAudioEnabled && currentCard != null && !isBatchComplete) {
            onSpeakPhrase(currentCard.frontWord, false, "visual_auto_${currentCard.id}")
        }
    }

    fun recordAndAdvance(card: FlashcardItem, mastered: Boolean) {
        onReviewCard(card.id, mastered)
        if (mastered) {
            if (card.id !in reviewedMasteredIds) {
                sessionXpEarned += 5
            }
            reviewedMasteredIds = reviewedMasteredIds + card.id
            reviewedPracticeIds = reviewedPracticeIds - card.id
        } else {
            reviewedPracticeIds = reviewedPracticeIds + card.id
        }
        isFlipped = false
        selectedQuizOption = null
        if (currentIndex + 1 >= sessionCards.size) {
            isBatchComplete = true
        } else {
            currentIndex += 1
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Top Study Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(
                        onClick = onExit,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("visual_fc_exit"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup latihan visual",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Latihan Flashcard Visual",
                            fontFamily = OutfitFontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${course.displayName} · ${selectedCategory.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = extended.goldContainer,
                    ) {
                        Text(
                            text = "+$sessionXpEarned XP",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = extended.onGoldContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }

                    IconButton(
                        onClick = { autoAudioEnabled = !autoAudioEnabled },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("visual_fc_auto_audio"),
                    ) {
                        Icon(
                            imageVector = if (autoAudioEnabled) {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            },
                            contentDescription = if (autoAudioEnabled) {
                                "Matikan audio otomatis"
                            } else {
                                "Nyalakan audio otomatis"
                            },
                            tint = if (autoAudioEnabled) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }

                val progressFraction = if (sessionCards.isEmpty()) {
                    0f
                } else if (isBatchComplete) {
                    1f
                } else {
                    (currentIndex + 1).toFloat() / sessionCards.size.toFloat()
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round,
                    )
                    Text(
                        text = if (sessionCards.isEmpty()) {
                            "0 / 0"
                        } else if (isBatchComplete) {
                            "${sessionCards.size} / ${sessionCards.size}"
                        } else {
                            "${currentIndex + 1} / ${sessionCards.size}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // Scrollable Body Centered for Mobile & Tablet
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Focus Deck Filter Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    val itemsWithCounts = listOf(
                        DeckFocusFilter.NEW_WORDS to newCount,
                        DeckFocusFilter.BOOKMARKED to bookmarkedCount,
                        DeckFocusFilter.ALL to cardsByCategory.size,
                        DeckFocusFilter.MASTERED to masteredCount,
                    )
                    items(itemsWithCounts, key = { it.first.id }) { (focus, count) ->
                        val selected = deckFocus == focus
                        FilterChip(
                            selected = selected,
                            onClick = {
                                deckFocus = focus
                                batchOffset = 0
                            },
                            label = {
                                Text(
                                    text = "${focus.label} ($count)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = MaterialTheme.colorScheme.primary,
                            ),
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .testTag("visual_focus_${focus.id}"),
                        )
                    }
                }

                // Category Chips + Interactive Mode Switch
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    items(FlashcardCategory.entries, key = { it.id }) { cat ->
                        val selected = selectedCategory == cat
                        Surface(
                            onClick = {
                                selectedCategory = cat
                                batchOffset = 0
                            },
                            shape = MaterialTheme.shapes.small,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            ),
                            modifier = Modifier.testTag("visual_cat_${cat.id}"),
                        ) {
                            Text(
                                text = cat.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }

                // Segmented Mode Toggle: Kartu Visual vs Tebak Arti Visual
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        VisualPracticeMode.entries.forEach { mode ->
                            val selected = practiceMode == mode
                            val icon = if (mode == VisualPracticeMode.CARD_FLIP) {
                                Icons.Rounded.Style
                            } else {
                                Icons.Rounded.Quiz
                            }
                            Surface(
                                onClick = {
                                    practiceMode = mode
                                    isFlipped = false
                                    selectedQuizOption = null
                                },
                                shape = MaterialTheme.shapes.small,
                                color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                                shadowElevation = if (selected) 1.dp else 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("visual_mode_${mode.id}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onSurface
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                // Main Content Stage
                if (sessionCards.isEmpty()) {
                    EmptyFocusStateCard(
                        deckFocus = deckFocus,
                        category = selectedCategory,
                        onShowAll = {
                            deckFocus = DeckFocusFilter.ALL
                            selectedCategory = FlashcardCategory.ALL
                            batchOffset = 0
                        },
                    )
                } else if (isBatchComplete) {
                    val remainingMatchingCount = when (deckFocus) {
                        DeckFocusFilter.NEW_WORDS -> cardsByCategory.count {
                            (flashcardProgress[it.id]?.masteryLevel ?: 0) == 0
                        }
                        DeckFocusFilter.BOOKMARKED -> cardsByCategory.count {
                            flashcardProgress[it.id]?.isBookmarked == true
                        }
                        DeckFocusFilter.MASTERED -> cardsByCategory.count {
                            (flashcardProgress[it.id]?.masteryLevel ?: 0) >= 1
                        }
                        DeckFocusFilter.ALL -> cardsByCategory.size
                    }
                    VisualSessionSummaryCard(
                        masteredInBatch = reviewedMasteredIds.size,
                        practiceAgainInBatch = reviewedPracticeIds.size,
                        xpEarned = sessionXpEarned,
                        totalMasteredCourse = allCourseCards.count {
                            (flashcardProgress[it.id]?.masteryLevel ?: 0) >= 1
                        },
                        totalCourseCards = allCourseCards.size,
                        hasMoreInDeck = remainingMatchingCount > 0,
                        isNewFocus = deckFocus == DeckFocusFilter.NEW_WORDS,
                        onContinueNextBatch = {
                            if (deckFocus == DeckFocusFilter.NEW_WORDS) {
                                // New cards already moved out of masteryLevel == 0, so offset 0 grabs the next unmastered set
                                batchOffset = 0
                            } else {
                                batchOffset = if (batchOffset + VISUAL_BATCH_SIZE < remainingMatchingCount) {
                                    batchOffset + VISUAL_BATCH_SIZE
                                } else {
                                    0
                                }
                            }
                            sessionResetCounter += 1
                        },
                        onSwitchToAll = {
                            deckFocus = DeckFocusFilter.ALL
                            batchOffset = 0
                            sessionResetCounter += 1
                        },
                        onBackToReview = onFinishedExit,
                    )
                } else if (currentCard != null) {
                    val progress = flashcardProgress[currentCard.id]
                    val masteryLevel = progress?.masteryLevel ?: 0
                    val isBookmarked = progress?.isBookmarked == true

                    if (practiceMode == VisualPracticeMode.CARD_FLIP) {
                        InteractiveVisualFlipStage(
                            card = currentCard,
                            masteryLevel = masteryLevel,
                            isBookmarked = isBookmarked,
                            isFlipped = isFlipped,
                            activeUtteranceKey = activeUtteranceKey,
                            onFlipToggle = { isFlipped = !isFlipped },
                            onToggleBookmark = { onToggleBookmark(currentCard.id) },
                            onSpeakPhrase = onSpeakPhrase,
                            onSwipeLeftPractice = { recordAndAdvance(currentCard, mastered = false) },
                            onSwipeRightMastered = { recordAndAdvance(currentCard, mastered = true) },
                        )

                        Text(
                            text = "Geser kanan jika hafal · Geser kiri untuk latih lagi · Ketuk kartu untuk membalik",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        // Accessible Action Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = { recordAndAdvance(currentCard, mastered = false) },
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, extended.goldAccent.copy(alpha = 0.7f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = extended.goldContainer.copy(alpha = 0.45f),
                                    contentColor = extended.onGoldContainer,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("visual_fc_need_practice"),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Latih Lagi", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            }

                            Button(
                                onClick = { recordAndAdvance(currentCard, mastered = true) },
                                shape = MaterialTheme.shapes.medium,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = extended.success,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("visual_fc_mastered"),
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Hafal (+5 XP)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    isFlipped = false
                                    currentIndex = if (currentIndex == 0) sessionCards.lastIndex else currentIndex - 1
                                },
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Sebelumnya")
                                Text("Sebelumnya", style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = {
                                    isFlipped = false
                                    currentIndex = (currentIndex + 1) % sessionCards.size
                                },
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                            ) {
                                Text("Lewati", style = MaterialTheme.typography.labelLarge)
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Lewati kartu")
                            }
                        }
                    } else {
                        // Visual Recall Quiz Mode
                        VisualRecallQuizStage(
                            card = currentCard,
                            allCourseCards = allCourseCards,
                            isBookmarked = isBookmarked,
                            selectedOption = selectedQuizOption,
                            activeUtteranceKey = activeUtteranceKey,
                            onToggleBookmark = { onToggleBookmark(currentCard.id) },
                            onSpeakPhrase = onSpeakPhrase,
                            onSelectOption = { chosen ->
                                if (selectedQuizOption == null) {
                                    selectedQuizOption = chosen
                                    val isCorrect = chosen == currentCard.meaningIndonesia
                                    onReviewCard(currentCard.id, isCorrect)
                                    if (isCorrect) {
                                        if (currentCard.id !in reviewedMasteredIds) {
                                            sessionXpEarned += 5
                                        }
                                        reviewedMasteredIds = reviewedMasteredIds + currentCard.id
                                    } else {
                                        reviewedPracticeIds = reviewedPracticeIds + currentCard.id
                                    }
                                }
                            },
                            onNextCard = {
                                selectedQuizOption = null
                                if (currentIndex + 1 >= sessionCards.size) {
                                    isBatchComplete = true
                                } else {
                                    currentIndex += 1
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InteractiveVisualFlipStage(
    card: FlashcardItem,
    masteryLevel: Int,
    isBookmarked: Boolean,
    isFlipped: Boolean,
    activeUtteranceKey: String?,
    onFlipToggle: () -> Unit,
    onToggleBookmark: () -> Unit,
    onSpeakPhrase: (text: String, slow: Boolean, utteranceKey: String) -> Unit,
    onSwipeLeftPractice: () -> Unit,
    onSwipeRightMastered: () -> Unit,
) {
    val extended = LocalBloomExtendedColors.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { 112.dp.toPx() }
    val dragOffsetX = remember(card.id) { Animatable(0f) }

    val flipRotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 360),
        label = "visual_card_flip",
    )

    val swipeProgress = (dragOffsetX.value / swipeThresholdPx).coerceIn(-1f, 1f)
    val tiltDegrees = (dragOffsetX.value / 28f).coerceIn(-10f, 10f)

    val frontNormalKey = "visual_front_normal_${card.id}"
    val frontSlowKey = "visual_front_slow_${card.id}"
    val backExampleKey = "visual_back_example_${card.id}"
    val isFrontNormalSpeaking = activeUtteranceKey == frontNormalKey
    val isFrontSlowSpeaking = activeUtteranceKey == frontSlowKey
    val isBackExampleSpeaking = activeUtteranceKey == backExampleKey

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val imageHeight = if (maxWidth >= 500.dp) 210.dp else 184.dp

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(dragOffsetX.value.roundToInt(), 0) }
                .graphicsLayer {
                    rotationZ = tiltDegrees
                    rotationY = flipRotation
                    cameraDistance = 14f * density.density
                }
                .pointerInput(card.id) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            scope.launch {
                                when {
                                    dragOffsetX.value > swipeThresholdPx -> {
                                        dragOffsetX.animateTo(
                                            targetValue = swipeThresholdPx * 2.5f,
                                            animationSpec = tween(160),
                                        )
                                        onSwipeRightMastered()
                                    }
                                    dragOffsetX.value < -swipeThresholdPx -> {
                                        dragOffsetX.animateTo(
                                            targetValue = -swipeThresholdPx * 2.5f,
                                            animationSpec = tween(160),
                                        )
                                        onSwipeLeftPractice()
                                    }
                                    else -> {
                                        dragOffsetX.animateTo(
                                            targetValue = 0f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMedium,
                                            ),
                                        )
                                    }
                                }
                            }
                        },
                        onDragCancel = {
                            scope.launch { dragOffsetX.animateTo(0f, tween(180)) }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                dragOffsetX.snapTo(dragOffsetX.value + dragAmount)
                            }
                        },
                    )
                },
        ) {
            val borderColor = when {
                swipeProgress > 0.25f -> extended.success
                swipeProgress < -0.25f -> extended.goldAccent
                flipRotation > 90f -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.outline
            }

            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = if (flipRotation <= 90f) {
                    MaterialTheme.colorScheme.surface
                } else {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                },
                border = BorderStroke(if (abs(swipeProgress) > 0.25f) 2.dp else 1.dp, borderColor),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.extraLarge)
                    .clickable(onClick = onFlipToggle)
                    .testTag("visual_fc_flip_surface"),
            ) {
                if (flipRotation <= 90f) {
                    // FRONT FACE: Visual Scene + Word + Phonetic + Audio
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(imageHeight)
                                .clip(MaterialTheme.shapes.large),
                        ) {
                            if (card.illustrationRes != null) {
                                Image(
                                    painter = rememberSampledImagePainter(
                                        resId = card.illustrationRes,
                                        targetWidthDp = 360.dp,
                                        targetHeightDp = imageHeight,
                                        preferRgb565 = true,
                                    ),
                                    contentDescription = "Ilustrasi kosakata ${card.meaningIndonesia}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                )
                            }

                            // Top overlay badges inside illustration
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                ) {
                                    Text(
                                        text = if (masteryLevel == 0) {
                                            "Baru · ${card.category.label}"
                                        } else {
                                            "Lv.$masteryLevel · ${card.category.label}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (masteryLevel == 0) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            extended.success
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }

                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                ) {
                                    IconButton(
                                        onClick = onToggleBookmark,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .testTag("visual_fc_bookmark"),
                                    ) {
                                        Icon(
                                            imageVector = if (isBookmarked) {
                                                Icons.Rounded.Bookmark
                                            } else {
                                                Icons.Rounded.BookmarkBorder
                                            },
                                            contentDescription = "Simpan kosakata favorit",
                                            tint = if (isBookmarked) {
                                                extended.goldAccent
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = card.frontWord,
                                fontFamily = OutfitFontFamily,
                                fontSize = 27.sp,
                                lineHeight = 33.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = card.phonetic,
                                fontFamily = FontFamily.SansSerif,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { onSpeakPhrase(card.frontWord, false, frontNormalKey) },
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                colors = if (isFrontNormalSpeaking) {
                                    ButtonDefaults.outlinedButtonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                    )
                                } else {
                                    ButtonDefaults.outlinedButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                            ) {
                                Icon(
                                    imageVector = if (isFrontNormalSpeaking) {
                                        Icons.Rounded.Stop
                                    } else {
                                        Icons.AutoMirrored.Rounded.VolumeUp
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isFrontNormalSpeaking) "Berhenti" else "Dengarkan",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }

                            OutlinedButton(
                                onClick = { onSpeakPhrase(card.frontWord, true, frontSlowKey) },
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                colors = if (isFrontSlowSpeaking) {
                                    ButtonDefaults.outlinedButtonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                    )
                                } else {
                                    ButtonDefaults.outlinedButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                modifier = Modifier.height(48.dp),
                            ) {
                                Icon(
                                    imageVector = if (isFrontSlowSpeaking) {
                                        Icons.Rounded.Stop
                                    } else {
                                        Icons.Rounded.SlowMotionVideo
                                    },
                                    contentDescription = "Pelafalan pelan",
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Pelan", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        Button(
                            onClick = onFlipToggle,
                            shape = MaterialTheme.shapes.medium,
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
                    // BACK FACE: Meaning, Visual Thumbnail Anchor, Example & Cultural Note
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { rotationY = 180f }
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (card.illustrationRes != null) {
                                Image(
                                    painter = rememberSampledImagePainter(
                                        resId = card.illustrationRes,
                                        targetWidthDp = 64.dp,
                                        targetHeightDp = 64.dp,
                                        preferRgb565 = true,
                                    ),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(MaterialTheme.shapes.medium),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = card.frontWord,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = card.phonetic,
                                    fontFamily = FontFamily.SansSerif,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(
                                onClick = onToggleBookmark,
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    imageVector = if (isBookmarked) {
                                        Icons.Rounded.Bookmark
                                    } else {
                                        Icons.Rounded.BookmarkBorder
                                    },
                                    contentDescription = "Simpan kosakata",
                                    tint = if (isBookmarked) {
                                        extended.goldAccent
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "ARTI BAHASA INDONESIA",
                                style = MaterialTheme.typography.labelSmall,
                                letterSpacing = 0.7.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = card.meaningIndonesia,
                                fontFamily = OutfitFontFamily,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "Contoh Kalimat",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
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
                            }
                        }

                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = extended.goldContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = extended.goldAccent,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = card.culturalNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { onSpeakPhrase(card.exampleTarget, false, backExampleKey) },
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                            ) {
                                Icon(
                                    imageVector = if (isBackExampleSpeaking) {
                                        Icons.Rounded.Stop
                                    } else {
                                        Icons.AutoMirrored.Rounded.VolumeUp
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isBackExampleSpeaking) "Berhenti" else "Putar Contoh",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }

                            OutlinedButton(
                                onClick = onFlipToggle,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.height(48.dp),
                            ) {
                                Text("Lihat Depan", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Directional Swipe Stamp Badges (visible only while actively dragging beyond 20%)
            if (swipeProgress > 0.2f) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = extended.success,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(24.dp)
                        .alpha(swipeProgress.coerceIn(0f, 1f)),
                ) {
                    Text(
                        text = "HAFAL +5 XP",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            } else if (swipeProgress < -0.2f) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = extended.goldAccent,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(24.dp)
                        .alpha((-swipeProgress).coerceIn(0f, 1f)),
                ) {
                    Text(
                        text = "LATIH LAGI",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun VisualRecallQuizStage(
    card: FlashcardItem,
    allCourseCards: List<FlashcardItem>,
    isBookmarked: Boolean,
    selectedOption: String?,
    activeUtteranceKey: String?,
    onToggleBookmark: () -> Unit,
    onSpeakPhrase: (text: String, slow: Boolean, utteranceKey: String) -> Unit,
    onSelectOption: (String) -> Unit,
    onNextCard: () -> Unit,
) {
    val extended = LocalBloomExtendedColors.current
    val options = remember(card.id, allCourseCards) {
        val distractors = allCourseCards
            .filter { it.id != card.id && it.meaningIndonesia != card.meaningIndonesia }
            .shuffled(Random(card.id.hashCode()))
            .distinctBy { it.meaningIndonesia }
            .take(3)
            .map { it.meaningIndonesia }
        (listOf(card.meaningIndonesia) + distractors).shuffled(Random(card.id.hashCode() * 31))
    }

    val quizSpeakKey = "visual_quiz_speak_${card.id}"
    val isSpeaking = activeUtteranceKey == quizSpeakKey

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(MaterialTheme.shapes.large),
            ) {
                if (card.illustrationRes != null) {
                    Image(
                        painter = rememberSampledImagePainter(
                            resId = card.illustrationRes,
                            targetWidthDp = 360.dp,
                            targetHeightDp = 200.dp,
                            preferRgb565 = true,
                        ),
                        contentDescription = "Petunjuk visual untuk ${card.frontWord}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.primaryContainer),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    ) {
                        Text(
                            text = "Tebak Arti Visual · ${card.category.label}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    ) {
                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier.size(40.dp),
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = "Simpan kartu",
                                tint = if (isBookmarked) extended.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = card.frontWord,
                        fontFamily = OutfitFontFamily,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = card.phonetic,
                        fontFamily = FontFamily.SansSerif,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedButton(
                    onClick = { onSpeakPhrase(card.frontWord, false, quizSpeakKey) },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.height(48.dp),
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Dengarkan kata",
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Audio", style = MaterialTheme.typography.labelMedium)
                }
            }

            Text(
                text = "Pilih arti Bahasa Indonesia yang paling tepat:",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            options.forEachIndexed { idx, option ->
                val isSelected = selectedOption == option
                val isCorrectOption = option == card.meaningIndonesia
                val showFeedback = selectedOption != null

                val bgColor = when {
                    showFeedback && isCorrectOption -> extended.successContainer
                    showFeedback && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.background
                }
                val borderColor = when {
                    showFeedback && isCorrectOption -> extended.success
                    showFeedback && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outline
                }
                val textColor = when {
                    showFeedback && isCorrectOption -> extended.onSuccessContainer
                    showFeedback && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.onErrorContainer
                    else -> MaterialTheme.colorScheme.onSurface
                }

                Surface(
                    onClick = { onSelectOption(option) },
                    enabled = selectedOption == null,
                    shape = MaterialTheme.shapes.medium,
                    color = bgColor,
                    border = BorderStroke(if (showFeedback && (isCorrectOption || isSelected)) 1.5.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("visual_quiz_option_$idx"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (showFeedback && isCorrectOption) FontWeight.Bold else FontWeight.Medium,
                            color = textColor,
                            modifier = Modifier.weight(1f),
                        )
                        if (showFeedback && isCorrectOption) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Jawaban benar",
                                tint = extended.success,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = selectedOption != null,
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                label = "visual_quiz_feedback",
            ) { answered ->
                if (answered) {
                    val isCorrect = selectedOption == card.meaningIndonesia
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = if (isCorrect) {
                                extended.successContainer.copy(alpha = 0.65f)
                            } else {
                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = if (isCorrect) {
                                        "Tepat sekali! +5 XP"
                                    } else {
                                        "Belum tepat — arti yang benar: \"${card.meaningIndonesia}\""
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCorrect) extended.onSuccessContainer else MaterialTheme.colorScheme.onErrorContainer,
                                )
                                Text(
                                    text = "${card.exampleTarget} (${card.exampleIndonesia})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }

                        Button(
                            onClick = onNextCard,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("visual_quiz_next"),
                        ) {
                            Text("Kartu Berikutnya", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyFocusStateCard(
    deckFocus: DeckFocusFilter,
    category: FlashcardCategory,
    onShowAll: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp),
            )
            Text(
                text = when (deckFocus) {
                    DeckFocusFilter.NEW_WORDS -> if (category == FlashcardCategory.ALL) {
                        "Semua kosakata baru sudah dilatih!"
                    } else {
                        "Semua kosakata baru di ${category.label} sudah dilatih!"
                    }
                    DeckFocusFilter.BOOKMARKED -> "Belum ada kosakata tersimpan"
                    DeckFocusFilter.MASTERED -> "Belum ada kosakata yang dihafal"
                    DeckFocusFilter.ALL -> "Tidak ada kartu di kategori ini"
                },
                fontFamily = OutfitFontFamily,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Kamu bisa beralih ke semua kosakata untuk mengulang kembali atau membuka kategori lainnya.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = onShowAll,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.height(48.dp),
            ) {
                Text("Tampilkan Semua Kosakata", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun VisualSessionSummaryCard(
    masteredInBatch: Int,
    practiceAgainInBatch: Int,
    xpEarned: Int,
    totalMasteredCourse: Int,
    totalCourseCards: Int,
    hasMoreInDeck: Boolean,
    isNewFocus: Boolean,
    onContinueNextBatch: () -> Unit,
    onSwitchToAll: () -> Unit,
    onBackToReview: () -> Unit,
) {
    val extended = LocalBloomExtendedColors.current
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("visual_fc_summary_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = extended.successContainer,
                modifier = Modifier.size(64.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = extended.success,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Sesi Latihan Selesai!",
                    fontFamily = OutfitFontFamily,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Penguasaan total: $totalMasteredCourse dari $totalCourseCards kosakata",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SummaryStatTile(
                    label = "Hafal",
                    value = "$masteredInBatch",
                    containerColor = extended.successContainer,
                    contentColor = extended.onSuccessContainer,
                    modifier = Modifier.weight(1f),
                )
                SummaryStatTile(
                    label = "Latih Lagi",
                    value = "$practiceAgainInBatch",
                    containerColor = extended.goldContainer,
                    contentColor = extended.onGoldContainer,
                    modifier = Modifier.weight(1f),
                )
                SummaryStatTile(
                    label = "XP Sesi",
                    value = "+$xpEarned",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
            }

            if (hasMoreInDeck) {
                Button(
                    onClick = onContinueNextBatch,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("visual_fc_next_batch"),
                ) {
                    Text(
                        text = if (isNewFocus) "Latih 10 Kosakata Baru Berikutnya" else "Lanjut Putaran Berikutnya",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            } else {
                Button(
                    onClick = onSwitchToAll,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Text(
                        text = "Ulangi Semua Kosakata",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            OutlinedButton(
                onClick = onBackToReview,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text("Kembali ke Ulasan", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun SummaryStatTile(
    label: String,
    value: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = containerColor.copy(alpha = 0.7f),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                fontFamily = OutfitFontFamily,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = contentColor,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
            )
        }
    }
}
