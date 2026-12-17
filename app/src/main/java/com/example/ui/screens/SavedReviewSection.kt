package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FlashcardProgressEntity
import com.example.model.SavedReviewCard
import com.example.model.SavedReviewSource
import com.example.ui.theme.LocalBloomExtendedColors
import com.example.ui.theme.OutfitFontFamily

enum class SavedReviewFilter(val id: String, val label: String) {
    ALL("all", "Semua"),
    SAVED_WORDS("saved", "Kata Tersimpan"),
    COMPLETED_LESSONS("lessons", "Pelajaran Selesai"),
}

fun LazyListScope.savedReviewSectionItems(
    allSavedReviewCards: List<SavedReviewCard>,
    filteredCards: List<SavedReviewCard>,
    activeFilter: SavedReviewFilter,
    onSelectFilter: (SavedReviewFilter) -> Unit,
    currentIndex: Int,
    onSelectIndex: (Int) -> Unit,
    isFlipped: Boolean,
    onFlipChange: (Boolean) -> Unit,
    progressMap: Map<String, FlashcardProgressEntity>,
    activeUtteranceKey: String?,
    onSpeakPhrase: (text: String, slow: Boolean, utteranceKey: String) -> Unit,
    onReviewCard: (String, Boolean) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onExploreAllCards: () -> Unit,
) {
    val savedWordsCount = allSavedReviewCards.count {
        it.source == SavedReviewSource.SAVED_WORD || it.source == SavedReviewSource.BOTH
    }
    val completedLessonCount = allSavedReviewCards.count {
        it.source == SavedReviewSource.COMPLETED_LESSON || it.source == SavedReviewSource.BOTH
    }

    // Sub-filter Header Card
    item(key = "saved_review_filter_card") {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shadowElevation = 1.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("saved_review_section"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ulasan Pribadi",
                            fontFamily = OutfitFontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Latih ulang kata tersimpan & frasa dari pelajaran yang telah diselesaikan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    val options = listOf(
                        Triple(SavedReviewFilter.ALL, allSavedReviewCards.size, "saved_filter_all"),
                        Triple(SavedReviewFilter.SAVED_WORDS, savedWordsCount, "saved_filter_saved"),
                        Triple(SavedReviewFilter.COMPLETED_LESSONS, completedLessonCount, "saved_filter_lessons"),
                    )
                    items(options, key = { it.first.id }) { (filter, count, tag) ->
                        val selected = activeFilter == filter
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectFilter(filter) },
                            label = {
                                Text(
                                    text = "${filter.label} ($count)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = MaterialTheme.colorScheme.primary,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag(tag),
                        )
                    }
                }
            }
        }
    }

    if (filteredCards.isEmpty()) {
        item(key = "saved_review_empty_state") {
            SavedReviewEmptyCard(
                activeFilter = activeFilter,
                hasAnyItems = allSavedReviewCards.isNotEmpty(),
                onShowAllSavedItems = { onSelectFilter(SavedReviewFilter.ALL) },
                onExploreAllCards = onExploreAllCards,
            )
        }
    } else {
        val safeIdx = currentIndex.coerceIn(0, filteredCards.lastIndex)
        val activeCard = filteredCards[safeIdx]
        val cardProgress = progressMap[activeCard.progressId]
        val masteryLevel = cardProgress?.masteryLevel ?: 0

        item(key = "saved_review_active_deck") {
            SavedReviewActiveCard(
                card = activeCard,
                cardPosition = safeIdx + 1,
                totalCards = filteredCards.size,
                masteryLevel = masteryLevel,
                isFlipped = isFlipped,
                activeUtteranceKey = activeUtteranceKey,
                onFlipToggle = { onFlipChange(!isFlipped) },
                onSpeakPhrase = onSpeakPhrase,
                onToggleBookmark = { onToggleBookmark(activeCard.progressId) },
                onReviewCard = { mastered ->
                    onReviewCard(activeCard.progressId, mastered)
                    onFlipChange(false)
                    onSelectIndex((safeIdx + 1) % filteredCards.size)
                },
                onPrevious = {
                    onFlipChange(false)
                    onSelectIndex(if (safeIdx == 0) filteredCards.lastIndex else safeIdx - 1)
                },
                onNext = {
                    onFlipChange(false)
                    onSelectIndex((safeIdx + 1) % filteredCards.size)
                },
            )
        }

        item(key = "saved_review_list_heading") {
            Text(
                text = "Daftar Kata & Frasa (${filteredCards.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }

        itemsIndexed(
            items = filteredCards,
            key = { _, item -> "sr_row_${item.progressId}" },
        ) { idx, item ->
            val rowProgress = progressMap[item.progressId]
            SavedReviewQueueRow(
                item = item,
                isActive = idx == safeIdx,
                masteryLevel = rowProgress?.masteryLevel ?: 0,
                activeUtteranceKey = activeUtteranceKey,
                onSelectCard = {
                    onFlipChange(false)
                    onSelectIndex(idx)
                },
                onSpeakPhrase = {
                    onSpeakPhrase(item.frontWord, false, "sr_row_tts_${item.progressId}")
                },
                onToggleBookmark = { onToggleBookmark(item.progressId) },
            )
        }
    }
}

@Composable
private fun SavedReviewEmptyCard(
    activeFilter: SavedReviewFilter,
    hasAnyItems: Boolean,
    onShowAllSavedItems: () -> Unit,
    onExploreAllCards: () -> Unit,
) {
    val extended = LocalBloomExtendedColors.current
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("saved_review_empty"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(extended.goldContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (activeFilter == SavedReviewFilter.COMPLETED_LESSONS) {
                        Icons.Rounded.School
                    } else {
                        Icons.Rounded.Bookmark
                    },
                    contentDescription = null,
                    tint = extended.goldAccent,
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                text = when (activeFilter) {
                    SavedReviewFilter.SAVED_WORDS -> "Belum ada kata tersimpan"
                    SavedReviewFilter.COMPLETED_LESSONS -> "Belum ada frasa pelajaran selesai"
                    SavedReviewFilter.ALL -> "Dek ulasan pribadi masih kosong"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = when (activeFilter) {
                    SavedReviewFilter.SAVED_WORDS ->
                        "Ketuk ikon bookmark di Flashcard, Kamus, atau saat mengerjakan pelajaran untuk menyimpannya di sini."
                    SavedReviewFilter.COMPLETED_LESSONS ->
                        "Selesaikan minimal 1 pelajaran di menu Belajar, maka semua frasa pentingnya akan otomatis masuk ke dek latihan ini."
                    SavedReviewFilter.ALL ->
                        "Simpan kata favorit dengan ikon bookmark atau selesaikan pelajaran pertama untuk berlatih di sini."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = if (hasAnyItems) onShowAllSavedItems else onExploreAllCards,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text(
                    text = if (hasAnyItems) "Tampilkan Semua Item Pribadi" else "Jelajahi Semua Kartu",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun SavedReviewActiveCard(
    card: SavedReviewCard,
    cardPosition: Int,
    totalCards: Int,
    masteryLevel: Int,
    isFlipped: Boolean,
    activeUtteranceKey: String?,
    onFlipToggle: () -> Unit,
    onSpeakPhrase: (text: String, slow: Boolean, utteranceKey: String) -> Unit,
    onToggleBookmark: () -> Unit,
    onReviewCard: (Boolean) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    val extended = LocalBloomExtendedColors.current
    val frontNormalKey = "sr_front_normal_${card.progressId}"
    val frontSlowKey = "sr_front_slow_${card.progressId}"
    val exampleKey = "sr_example_${card.progressId}"
    val isFrontNormalSpeaking = activeUtteranceKey == frontNormalKey
    val isFrontSlowSpeaking = activeUtteranceKey == frontSlowKey
    val isExampleSpeaking = activeUtteranceKey == exampleKey

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 360),
        label = "saved_review_flip",
    )

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("saved_review_deck"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Source badge + counter + bookmark toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = when (card.source) {
                            SavedReviewSource.SAVED_WORD -> extended.goldContainer
                            SavedReviewSource.COMPLETED_LESSON -> extended.successContainer
                            SavedReviewSource.BOTH -> MaterialTheme.colorScheme.primaryContainer
                        },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = if (card.source == SavedReviewSource.COMPLETED_LESSON) {
                                    Icons.Rounded.CheckCircle
                                } else {
                                    Icons.Rounded.Bookmark
                                },
                                contentDescription = null,
                                tint = when (card.source) {
                                    SavedReviewSource.SAVED_WORD -> extended.goldAccent
                                    SavedReviewSource.COMPLETED_LESSON -> extended.success
                                    SavedReviewSource.BOTH -> MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = card.source.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = when (card.source) {
                                    SavedReviewSource.SAVED_WORD -> extended.onGoldContainer
                                    SavedReviewSource.COMPLETED_LESSON -> extended.onSuccessContainer
                                    SavedReviewSource.BOTH -> MaterialTheme.colorScheme.onPrimaryContainer
                                },
                            )
                        }
                    }

                    Text(
                        text = if (masteryLevel >= 1) "Hafal Lv.$masteryLevel" else "Perlu Diulang",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (masteryLevel >= 1) extended.success else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$cardPosition / $totalCards",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("saved_review_bookmark"),
                    ) {
                        Icon(
                            imageVector = if (card.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (card.isBookmarked) "Hapus dari kata tersimpan" else "Simpan ke favorit",
                            tint = if (card.isBookmarked) extended.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Text(
                text = card.contextTitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            // Flippable card body
            Surface(
                color = if (rotation <= 90f) {
                    MaterialTheme.colorScheme.background
                } else {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                },
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (rotation > 90f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 220.dp)
                    .graphicsLayer {
                        rotationY = rotation
                        cameraDistance = 12f * density
                    }
                    .clip(MaterialTheme.shapes.large)
                    .clickable(onClick = onFlipToggle)
                    .testTag("saved_review_flip_surface"),
            ) {
                if (rotation <= 90f) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (card.phonetic.isNotBlank()) {
                            Text(
                                text = card.phonetic,
                                fontFamily = FontFamily.SansSerif,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                        Text(
                            text = card.frontWord,
                            fontFamily = OutfitFontFamily,
                            fontSize = 24.sp,
                            lineHeight = 30.sp,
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
                                shape = MaterialTheme.shapes.medium,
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
                                    .testTag("saved_review_speak_normal"),
                            ) {
                                Icon(
                                    imageVector = if (isFrontNormalSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isFrontNormalSpeaking) "Berhenti" else "Dengarkan",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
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
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("saved_review_speak_slow"),
                            ) {
                                Icon(
                                    imageVector = if (isFrontSlowSpeaking) Icons.Rounded.Stop else Icons.Rounded.SlowMotionVideo,
                                    contentDescription = "Pelafalan pelan",
                                    modifier = Modifier.size(18.dp),
                                )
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
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { rotationY = 180f }
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "ARTI & KONTEKS",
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
                        if (card.exampleTarget.isNotBlank() && card.exampleTarget != card.frontWord) {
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
                        if (card.noteIndonesia.isNotBlank()) {
                            Text(
                                text = "Catatan: ${card.noteIndonesia}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val phraseToSpeak = card.exampleTarget.ifBlank { card.frontWord }
                                    onSpeakPhrase(phraseToSpeak, false, exampleKey)
                                },
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                            ) {
                                Icon(
                                    imageVector = if (isExampleSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp),
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (isExampleSpeaking) "Berhenti" else "Putar Suara",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                            OutlinedButton(
                                onClick = onFlipToggle,
                                shape = MaterialTheme.shapes.medium,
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
                    onClick = { onReviewCard(false) },
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("saved_review_need_practice"),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Latih Lagi", style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = { onReviewCard(true) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extended.success,
                        contentColor = Color.White,
                    ),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("saved_review_mastered"),
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Hafal (+5 XP)", style = MaterialTheme.typography.labelLarge)
                }
            }

            // Previous / Next Navigation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onPrevious,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Kartu sebelumnya")
                    Text("Sebelumnya", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onNext,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Text("Berikutnya", style = MaterialTheme.typography.labelLarge)
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Kartu berikutnya")
                }
            }
        }
    }
}

@Composable
private fun SavedReviewQueueRow(
    item: SavedReviewCard,
    isActive: Boolean,
    masteryLevel: Int,
    activeUtteranceKey: String?,
    onSelectCard: () -> Unit,
    onSpeakPhrase: () -> Unit,
    onToggleBookmark: () -> Unit,
) {
    val extended = LocalBloomExtendedColors.current
    val ttsKey = "sr_row_tts_${item.progressId}"
    val isSpeaking = activeUtteranceKey == ttsKey

    Surface(
        onClick = onSelectCard,
        shape = MaterialTheme.shapes.large,
        color = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("saved_review_row_${item.progressId}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = item.source.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    if (masteryLevel >= 1) {
                        Surface(
                            shape = CircleShape,
                            color = extended.successContainer,
                        ) {
                            Text(
                                text = "Hafal Lv.$masteryLevel",
                                style = MaterialTheme.typography.labelSmall,
                                color = extended.onSuccessContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                            )
                        }
                    }
                }
                Text(
                    text = item.frontWord,
                    fontFamily = OutfitFontFamily,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = item.meaningIndonesia,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(
                onClick = onSpeakPhrase,
                modifier = Modifier.testTag("saved_review_row_tts_${item.progressId}"),
            ) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Putar pelafalan ${item.frontWord}",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }

            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.testTag("saved_review_row_bookmark_${item.progressId}"),
            ) {
                Icon(
                    imageVector = if (item.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = if (item.isBookmarked) "Hapus dari tersimpan" else "Simpan kata",
                    tint = if (item.isBookmarked) extended.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
