package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.FlashcardProgressEntity
import com.example.model.FlashcardItem
import com.example.ui.theme.LocalBloomExtendedColors
import com.example.ui.theme.OutfitFontFamily

fun LazyListScope.vocabularyListItems(
    filteredItems: List<FlashcardItem>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    progressMap: Map<String, FlashcardProgressEntity>,
    activeUtteranceKey: String?,
    onSpeakPhrase: (text: String, slow: Boolean, utteranceKey: String) -> Unit,
    onToggleBookmark: (String) -> Unit,
) {
    item(key = "vocab_search_bar") {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = "Cari kata, pelafalan, atau arti...",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Cari kosakata",
                        modifier = Modifier.size(20.dp),
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Hapus pencarian",
                            )
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
                    .testTag("vocab_search_input"),
            )
        }
    }

    if (filteredItems.isEmpty()) {
        item(key = "vocab_empty_state") {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Kosakata tidak ditemukan untuk \"$searchQuery\".",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                )
            }
        }
    } else {
        items(filteredItems, key = { it.id }) { item ->
            VocabularyLexiconRow(
                item = item,
                progress = progressMap[item.id],
                activeUtteranceKey = activeUtteranceKey,
                onSpeakPhrase = onSpeakPhrase,
                onToggleBookmark = { onToggleBookmark(item.id) },
            )
        }
    }
}

@Composable
private fun VocabularyLexiconRow(
    item: FlashcardItem,
    progress: FlashcardProgressEntity?,
    activeUtteranceKey: String?,
    onSpeakPhrase: (text: String, slow: Boolean, utteranceKey: String) -> Unit,
    onToggleBookmark: () -> Unit,
) {
    val extended = LocalBloomExtendedColors.current
    val masteryLevel = progress?.masteryLevel ?: 0
    val isBookmarked = progress?.isBookmarked == true

    val wordNormalKey = "vocab_word_normal_${item.id}"
    val wordSlowKey = "vocab_word_slow_${item.id}"
    val exampleKey = "vocab_example_${item.id}"
    val isWordNormalSpeaking = activeUtteranceKey == wordNormalKey
    val isWordSlowSpeaking = activeUtteranceKey == wordSlowKey
    val isExampleSpeaking = activeUtteranceKey == exampleKey

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isWordNormalSpeaking || isWordSlowSpeaking || isExampleSpeaking) 1.5.dp else 1.dp,
            color = if (isWordNormalSpeaking || isWordSlowSpeaking || isExampleSpeaking) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline
            },
        ),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vocab_item_${item.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = item.category.label,
                            style = MaterialTheme.typography.labelMedium,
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
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }

                    Text(
                        text = item.frontWord,
                        fontFamily = OutfitFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = item.phonetic,
                        fontFamily = FontFamily.SansSerif,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = item.meaningIndonesia,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    FilledTonalIconButton(
                        onClick = { onSpeakPhrase(item.frontWord, false, wordNormalKey) },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = if (isWordNormalSpeaking) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                            contentColor = if (isWordNormalSpeaking) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("vocab_tts_normal_${item.id}"),
                    ) {
                        Icon(
                            imageVector = if (isWordNormalSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Putar pelafalan ${item.frontWord}",
                            modifier = Modifier.size(19.dp),
                        )
                    }

                    FilledTonalIconButton(
                        onClick = { onSpeakPhrase(item.frontWord, true, wordSlowKey) },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = if (isWordSlowSpeaking) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            contentColor = if (isWordSlowSpeaking) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("vocab_tts_slow_${item.id}"),
                    ) {
                        Icon(
                            imageVector = if (isWordSlowSpeaking) Icons.Rounded.Stop else Icons.Rounded.SlowMotionVideo,
                            contentDescription = "Putar pelafalan pelan ${item.frontWord}",
                            modifier = Modifier.size(19.dp),
                        )
                    }

                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("vocab_bookmark_${item.id}"),
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Simpan kosakata",
                            tint = if (isBookmarked) extended.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onSpeakPhrase(item.exampleTarget, false, exampleKey) }
                    .testTag("vocab_example_tts_${item.id}"),
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (isExampleSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Dengar contoh kalimat",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.exampleTarget,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = item.exampleIndonesia,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
