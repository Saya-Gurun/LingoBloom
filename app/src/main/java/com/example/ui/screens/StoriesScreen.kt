package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items as lazyItems
import androidx.compose.foundation.lazy.items as lazyRowItems
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.StoryProgressEntity
import com.example.model.MiniStory
import com.example.ui.LingoBloomUiState
import com.example.ui.components.BloomHeroCard
import com.example.ui.components.BloomHeroMascotAvatar
import com.example.ui.components.BloomHeroStandardHeader
import com.example.ui.components.CompactUserStatusStrip
import com.example.ui.components.LingoBloomBrandBar
import com.example.ui.theme.LocalBloomExtendedColors
import com.example.ui.theme.OutfitFontFamily

private enum class StoryFilter(val label: String) {
    ALL("Semua"),
    UNLOCKED("Terbuka"),
    LOCKED("Terkunci"),
    COMPLETED("Tamat"),
}

private enum class StoryRange(val label: String, val start: Int, val end: Int) {
    ALL("Semua", 1, 100),
    PART_1("1–25", 1, 25),
    PART_2("26–50", 26, 50),
    PART_3("51–75", 51, 75),
    PART_4("76–100", 76, 100),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoriesScreen(
    state: LingoBloomUiState,
    onQuickPracticeClick: () -> Unit,
    onEditUsernameClick: () -> Unit,
    onRequestAdUnlockStory: (MiniStory) -> Unit,
    onRequestAdUnlockStoryTranslation: (MiniStory) -> Unit = {},
    onUnlockStoryWithCoins: (MiniStory) -> Unit,
    onSpeakPhrase: (text: String, utteranceKey: String) -> Unit,
    onStoryCompleted: (MiniStory) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeFilter by remember(state.selectedCourse.id) { mutableStateOf(StoryFilter.ALL) }
    var activeRange by remember(state.selectedCourse.id) { mutableStateOf(StoryRange.ALL) }
    var selectedTheme by remember(state.selectedCourse.id) { mutableStateOf("Semua Tema") }
    var searchQuery by remember(state.selectedCourse.id) { mutableStateOf("") }
    var activeStoryForReader by remember { mutableStateOf<MiniStory?>(null) }

    val stories = state.stories
    val completedCount = remember(stories, state.storyProgress) {
        stories.count { state.storyProgress[it.id]?.isCompleted == true }
    }

    val themes = remember(stories) {
        listOf("Semua Tema") + stories.map { it.theme }.distinct()
    }

    val filteredStories = remember(stories, state.storyProgress, activeFilter, activeRange, selectedTheme, searchQuery) {
        val q = searchQuery.trim().lowercase()
        stories.filter { story ->
            val progress = state.storyProgress[story.id]
            val unlocked = progress?.isUnlocked ?: story.isFreeByDefault
            val completed = progress?.isCompleted == true

            val passesStatus = when (activeFilter) {
                StoryFilter.ALL -> true
                StoryFilter.UNLOCKED -> unlocked
                StoryFilter.LOCKED -> !unlocked
                StoryFilter.COMPLETED -> completed
            }
            val passesRange = story.orderInCourse in activeRange.start..activeRange.end
            val passesTheme = selectedTheme == "Semua Tema" || story.theme == selectedTheme
            val passesQuery = q.isEmpty() ||
                story.title.lowercase().contains(q) ||
                story.summary.lowercase().contains(q) ||
                story.theme.lowercase().contains(q)

            passesStatus && passesRange && passesTheme && passesQuery
        }
    }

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
                    .testTag("stories_lazy_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Sleek Status Pill Strip
                item(key = "stories_status_strip") {
                    CompactUserStatusStrip(
                        profile = state.profile,
                        onEditUsernameClick = onEditUsernameClick,
                    )
                }

                // Purple Hero Card with Embedded White Search Bar
                item(key = "stories_hero_card") {
                    BloomHeroCard(cornerRadius = 24.dp) {
                        BloomHeroStandardHeader(
                            badgeText = "${stories.size} CERITA MINI",
                            trailingBadgeText = "$completedCount / ${stories.size} Tamat",
                            title = "Pustaka Cerita Interaktif",
                            subtitle = "Latih dialog nyata dengan audio penutur asli & kuis pemahaman.",
                            rightAccessory = { BloomHeroMascotAvatar(size = 68.dp) },
                        )

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    text = "Cari cerita atau tema...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF64748B),
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Cari cerita",
                                    tint = Color(0xFF475569),
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = "Hapus pencarian",
                                            tint = Color(0xFF475569),
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = CircleShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = Color.White,
                                unfocusedBorderColor = Color.White,
                                focusedTextColor = Color(0xFF0F172A),
                                unfocusedTextColor = Color(0xFF0F172A),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("story_search_input"),
                        )
                    }
                }

                // Status & Chapter/Theme Pill Filter Strip
                item(key = "stories_filters") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            StoryFilter.entries.forEach { filter ->
                                val selected = activeFilter == filter
                                val labelText = when (filter) {
                                    StoryFilter.ALL -> "${filter.label} (${stories.size})"
                                    StoryFilter.COMPLETED -> "${filter.label} ($completedCount)"
                                    else -> filter.label
                                }
                                Surface(
                                    onClick = { activeFilter = filter },
                                    shape = CircleShape,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("story_filter_${filter.name.lowercase()}"),
                                ) {
                                    Text(
                                        text = labelText,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp),
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Bab:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold,
                            )
                            StoryRange.entries.forEach { range ->
                                val selected = activeRange == range
                                Surface(
                                    onClick = { activeRange = range },
                                    shape = CircleShape,
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                                    ),
                                    modifier = Modifier.testTag("story_range_${range.name.lowercase()}"),
                                ) {
                                    Text(
                                        text = range.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }

                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            lazyRowItems(
                                items = themes,
                                key = { "theme_${state.selectedCourse.id}_$it" },
                            ) { theme ->
                                val selected = selectedTheme == theme
                                Surface(
                                    onClick = { selectedTheme = theme },
                                    shape = CircleShape,
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                                    ),
                                ) {
                                    Text(
                                        text = theme,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                if (filteredStories.isEmpty()) {
                    item(key = "stories_empty") {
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
                                    imageVector = Icons.Rounded.AutoStories,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(34.dp),
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "Cerita tidak ditemukan",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Ubah filter bab, tema, atau kata kunci pencarian untuk melihat cerita lainnya.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                } else {
                    lazyItems(filteredStories, key = { it.id }) { story ->
                        val progress = state.storyProgress[story.id]
                        val unlocked = progress?.isUnlocked ?: story.isFreeByDefault
                        val completed = progress?.isCompleted == true
                        StoryCardItem(
                            story = story,
                            isUnlocked = unlocked,
                            isCompleted = completed,
                            userCoins = state.profile.coins,
                            onOpenReader = { activeStoryForReader = story },
                            onRequestAdUnlock = { onRequestAdUnlockStory(story) },
                            onUnlockWithCoins = { onUnlockStoryWithCoins(story) },
                        )
                    }
                }
            }
        }
    }

    activeStoryForReader?.let { story ->
        StoryReaderModalSheet(
            story = story,
            courseName = state.selectedCourse.displayName,
            progress = state.storyProgress[story.id],
            activeUtteranceKey = state.activeUtteranceKey,
            onSpeakPhrase = onSpeakPhrase,
            onRequestAdUnlockTranslation = { onRequestAdUnlockStoryTranslation(story) },
            onFinishStory = {
                onStoryCompleted(story)
                activeStoryForReader = null
            },
            onDismiss = { activeStoryForReader = null },
        )
    }
}

@Composable
private fun StoryCardItem(
    story: MiniStory,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    userCoins: Int,
    onOpenReader: () -> Unit,
    onRequestAdUnlock: () -> Unit,
    onUnlockWithCoins: () -> Unit,
) {
    val extended = LocalBloomExtendedColors.current
    val isActiveReady = isUnlocked && !isCompleted

    val themeIcon = remember(story.theme) {
        val t = story.theme.lowercase()
        when {
            t.contains("kafe") || t.contains("kopi") -> Icons.Rounded.LocalCafe
            t.contains("transport") || t.contains("stasiun") || t.contains("bandara") -> Icons.Rounded.Train
            t.contains("kuliner") || t.contains("makan") || t.contains("restoran") -> Icons.Rounded.Restaurant
            else -> Icons.Rounded.AutoStories
        }
    }

    val iconBg = when {
        isCompleted -> extended.successContainer
        isUnlocked -> MaterialTheme.colorScheme.primaryContainer
        else -> extended.goldContainer
    }
    val iconFg = when {
        isCompleted -> extended.onSuccessContainer
        isUnlocked -> MaterialTheme.colorScheme.primary
        else -> extended.onGoldContainer
    }
    val metaColor = when {
        isCompleted -> extended.success
        isUnlocked -> MaterialTheme.colorScheme.primary
        else -> extended.goldAccent
    }
    val badgeBg = when {
        isCompleted -> extended.successContainer
        !isUnlocked -> extended.goldContainer
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    val badgeFg = when {
        isCompleted -> extended.onSuccessContainer
        !isUnlocked -> extended.onGoldContainer
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }
    val badgeLabel = when {
        isCompleted -> "Tamat"
        !isUnlocked -> "Terkunci"
        else -> "Baru"
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isActiveReady) 1.5.dp else 1.dp,
            color = if (isActiveReady) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
        ),
        shadowElevation = if (isActiveReady) 2.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("story_card_${story.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Surface(
                    shape = CircleShape,
                    color = iconBg,
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = themeIcon,
                            contentDescription = null,
                            tint = iconFg,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "${story.theme} · ${story.durationMinutes} mnt · +${story.xpReward} XP",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = metaColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${story.orderInCourse}. ${story.title}",
                        fontFamily = OutfitFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Surface(shape = CircleShape, color = badgeBg) {
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = "${story.dialogues.size} dialog percakapan dengan audio penutur asli dan 1 kuis pemahaman konteks. ${story.summary}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 19.sp,
            )

            if (isUnlocked) {
                Button(
                    onClick = onOpenReader,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("open_story_btn_${story.id}"),
                ) {
                    if (!isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = if (isCompleted) "Baca Ulang Cerita" else "Baca & Dengarkan Cerita",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onRequestAdUnlock,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = extended.success,
                            contentColor = Color.White,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("unlock_story_ad_btn_${story.id}"),
                    ) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Buka Cerita Gratis",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    OutlinedButton(
                        onClick = onUnlockWithCoins,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("unlock_story_coin_btn_${story.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = null,
                            tint = extended.goldAccent,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Buka dengan ${story.unlockCoinCost} Koin (Saldo: $userCoins)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StoryReaderModalSheet(
    story: MiniStory,
    courseName: String,
    progress: StoryProgressEntity?,
    activeUtteranceKey: String?,
    onSpeakPhrase: (text: String, utteranceKey: String) -> Unit,
    onRequestAdUnlockTranslation: () -> Unit,
    onFinishStory: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extended = LocalBloomExtendedColors.current
    var selectedAnswerIdx by remember(story.id) { mutableIntStateOf(-1) }
    var quizSubmitted by remember(story.id) { mutableStateOf(false) }
    val isTranslationUnlocked = progress?.isTranslationUnlocked == true
    var showTranslation by remember(story.id, isTranslationUnlocked) {
        mutableStateOf(isTranslationUnlocked)
    }

    val fullStoryText = remember(story.id) {
        story.dialogues.joinToString(" ") { it.targetText }
    }
    val fullUtteranceKey = "story_full_${story.id}"
    val isSpeakingFull = activeUtteranceKey == fullUtteranceKey

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("story_reader_lazy_list"),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${story.theme.uppercase()} · +${story.xpReward} XP",
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 0.6.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = story.title,
                            fontFamily = OutfitFontFamily,
                            style = MaterialTheme.typography.headlineSmall,
                        )
                    }
                    OutlinedButton(
                        onClick = { onSpeakPhrase(fullStoryText, fullUtteranceKey) },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.height(48.dp),
                    ) {
                        Icon(
                            imageVector = if (isSpeakingFull) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Putar semua dialog",
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(if (isSpeakingFull) "Berhenti" else "Dengar Semua", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            item { HorizontalDivider(color = MaterialTheme.colorScheme.outline) }

            item(key = "story_translation_gate") {
                if (!isTranslationUnlocked) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = extended.goldContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, extended.goldAccent.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("story_translation_locked_banner"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = extended.goldContainer,
                                    modifier = Modifier.size(38.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = extended.onGoldContainer,
                                            modifier = Modifier.size(19.dp),
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Terjemahan Bahasa Indonesia Terkunci",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Dialog ditampilkan dalam bahasa $courseName. Tonton 1 iklan singkat untuk membuka arti Bahasa Indonesia cerita ini.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Button(
                                onClick = onRequestAdUnlockTranslation,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = extended.success,
                                    contentColor = Color.White,
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("unlock_story_translation_ad_btn"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CardGiftcard,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Tonton Iklan untuk Lihat Terjemahan",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = extended.successContainer.copy(alpha = 0.4f),
                        border = BorderStroke(1.dp, extended.success.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("story_translation_unlocked_banner"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Translate,
                                    contentDescription = null,
                                    tint = extended.onSuccessContainer,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Terjemahan Bahasa Indonesia Terbuka",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = extended.onSuccessContainer,
                                )
                            }
                            OutlinedButton(
                                onClick = { showTranslation = !showTranslation },
                                shape = CircleShape,
                                border = BorderStroke(1.dp, extended.success.copy(alpha = 0.5f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("toggle_story_translation_btn"),
                            ) {
                                Icon(
                                    imageVector = if (showTranslation) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (showTranslation) "Sembunyikan terjemahan" else "Tampilkan terjemahan",
                                    tint = extended.onSuccessContainer,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (showTranslation) "Sembunyikan" else "Tampilkan",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = extended.onSuccessContainer,
                                )
                            }
                        }
                    }
                }
            }

            items(story.dialogues.size) { index ->
                val line = story.dialogues[index]
                val lineKey = "story_${story.id}_line_$index"
                val isSpeaking = activeUtteranceKey == lineKey
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = if (line.speaker == "Kamu") {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            } else {
                                MaterialTheme.colorScheme.background
                            },
                            shape = MaterialTheme.shapes.medium,
                        )
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(44.dp)
                            .background(
                                if (isSpeaking || line.speaker == "Kamu") {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline
                                },
                            ),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = line.speaker.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            letterSpacing = 0.6.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = line.targetText,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("story_line_target_$index"),
                        )
                        Text(
                            text = line.phoneticHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        AnimatedVisibility(visible = isTranslationUnlocked && showTranslation) {
                            Column {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = line.translationIndonesia,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.testTag("story_line_translation_$index"),
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = { onSpeakPhrase(line.targetText, lineKey) },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Dengar dialog ${line.speaker}",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Quiz,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Kuis Pemahaman Cerita",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        text = story.quiz.promptIndonesia,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )

                    story.quiz.options.forEachIndexed { idx, opt ->
                        val isSelected = selectedAnswerIdx == idx
                        val isCorrectOption = idx == story.quiz.correctIndex
                        val borderColor = when {
                            quizSubmitted && isCorrectOption -> extended.success
                            quizSubmitted && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.error
                            isSelected -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.outline
                        }
                        val bgColor = when {
                            quizSubmitted && isCorrectOption -> extended.successContainer
                            quizSubmitted && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.errorContainer
                            isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            else -> MaterialTheme.colorScheme.background
                        }
                        Surface(
                            onClick = { if (!quizSubmitted) selectedAnswerIdx = idx },
                            color = bgColor,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            )
                        }
                    }

                    if (quizSubmitted) {
                        val isCorrect = selectedAnswerIdx == story.quiz.correctIndex
                        Text(
                            text = if (isCorrect) {
                                "Tepat sekali! ${story.quiz.explanationIndonesia}"
                            } else {
                                "Jawaban yang benar: ${story.quiz.options[story.quiz.correctIndex]}. ${story.quiz.explanationIndonesia}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isCorrect) extended.onSuccessContainer else MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Medium,
                        )
                    }

                    Button(
                        onClick = {
                            if (!quizSubmitted) {
                                quizSubmitted = true
                            } else {
                                onFinishStory()
                            }
                        },
                        enabled = selectedAnswerIdx >= 0,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("story_quiz_submit_btn"),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            text = when {
                                !quizSubmitted -> "Periksa Jawaban"
                                progress?.isCompleted == true -> "Selesai Membaca"
                                else -> "Tamatkan Cerita (+${story.xpReward} XP)"
                            },
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}
