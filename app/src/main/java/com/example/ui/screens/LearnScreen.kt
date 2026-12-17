package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed as lazyRowItemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CourseLanguage
import com.example.model.Lesson
import com.example.model.ModuleQuiz
import com.example.model.ModuleQuizCatalog
import com.example.ui.LingoBloomUiState
import com.example.ui.components.BloomHeroCard
import com.example.ui.components.BloomHeroMascotAvatar
import com.example.ui.components.BloomHeroPillTag
import com.example.ui.components.CompactUserStatusStrip
import com.example.ui.components.LingoBloomBrandBar
import com.example.ui.components.ModuleDirectorySummaryBanner
import com.example.ui.components.StructuredModuleDirectoryCard
import com.example.ui.components.UnitLearningPathSection
import com.example.ui.theme.LocalBloomExtendedColors
import com.example.ui.theme.OutfitFontFamily
import kotlinx.coroutines.launch

private enum class PathFilter(val label: String) {
    ALL("Semua"),
    UNLOCKED("Terbuka"),
    COMPLETED("Selesai"),
    LOCKED("Terkunci"),
}

private enum class LearnDisplayMode(val id: String, val label: String) {
    LEARNING_PATH("path", "Peta Jalur"),
    MODULE_DIRECTORY("directory", "Daftar Modul"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnScreen(
    state: LingoBloomUiState,
    onSelectCourse: (CourseLanguage) -> Unit,
    onOpenLesson: (Lesson) -> Unit,
    onOpenModuleQuiz: (ModuleQuiz) -> Unit,
    onRequestAdUnlock: (Lesson) -> Unit,
    onSpeakPhrase: (phrase: String, utteranceKey: String) -> Unit,
    onEditUsernameClick: () -> Unit,
    onOpenCertificateClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val unitJumpRowState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val extended = LocalBloomExtendedColors.current

    var displayMode by remember { mutableStateOf(LearnDisplayMode.LEARNING_PATH) }
    var activeFilter by remember(state.selectedCourse) { mutableStateOf(PathFilter.ALL) }
    var collapsedUnits by remember(state.selectedCourse) { mutableStateOf(emptySet<String>()) }
    var moduleSearchQuery by remember(state.selectedCourse) { mutableStateOf("") }
    var selectedChapterIndex by remember(state.selectedCourse) { mutableIntStateOf(-1) }
    var selectedUnitForGrammar by remember { mutableStateOf<Pair<String, List<Lesson>>?>(null) }

    val groupedUnits = remember(state.lessons) {
        state.lessons.groupBy { it.unitTitle }
    }
    val unitEntries = remember(groupedUnits) { groupedUnits.entries.toList() }

    val completedCount = remember(state.lessons, state.lessonProgress) {
        state.lessons.count { state.lessonProgress[it.id]?.isCompleted == true }
    }
    val unlockedCount = remember(state.lessons, state.lessonProgress) {
        state.lessons.count { lesson ->
            state.lessonProgress[lesson.id]?.isUnlocked ?: lesson.isFreeByDefault
        }
    }
    val lockedCount = (state.lessons.size - unlockedCount).coerceAtLeast(0)

    val nextUnlockedLesson = remember(state.lessons, state.lessonProgress) {
        state.lessons.firstOrNull { lesson ->
            val progress = state.lessonProgress[lesson.id]
            val unlocked = progress?.isUnlocked ?: lesson.isFreeByDefault
            val completed = progress?.isCompleted == true
            unlocked && !completed
        } ?: state.lessons.firstOrNull()
    }
    val nextLockedLesson = remember(state.lessons, state.lessonProgress) {
        state.lessons.firstOrNull { lesson ->
            !(state.lessonProgress[lesson.id]?.isUnlocked ?: lesson.isFreeByDefault)
        }
    }

    val defaultActiveUnitIdx = remember(unitEntries, nextUnlockedLesson) {
        val found = unitEntries.indexOfFirst { it.key == nextUnlockedLesson?.unitTitle }
        if (found >= 0) found else 0
    }
    var focusedUnitIndex by remember(state.selectedCourse, defaultActiveUnitIdx) {
        mutableIntStateOf(defaultActiveUnitIdx)
    }

    var expandedDirectoryUnits by remember(state.selectedCourse) {
        mutableStateOf(setOfNotNull(nextUnlockedLesson?.unitTitle ?: unitEntries.firstOrNull()?.key))
    }

    val totalLessons = state.lessons.size.coerceAtLeast(1)
    val overallFraction = (completedCount.toFloat() / totalLessons).coerceIn(0f, 1f)
    val remainingLessons = (state.lessons.size - completedCount).coerceAtLeast(0)
    val userLevel = (state.profile.xp / 100) + 1

    val unitHeaderStartIndex = if (displayMode == LearnDisplayMode.MODULE_DIRECTORY) 6 else 4

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LingoBloomBrandBar(
            onQuickPracticeClick = nextUnlockedLesson?.let { lesson ->
                { onOpenLesson(lesson) }
            },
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
                state = listState,
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Item 0: Sleek Status Pill Strip
                item(key = "learn_status_strip") {
                    CompactUserStatusStrip(
                        profile = state.profile,
                        onEditUsernameClick = onEditUsernameClick,
                    )
                }

                // Item 1: Language Switcher + Purple Unit Hero Card
                item(key = "learn_hero_unit_card") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Compact Language Switcher Strip
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                CourseLanguage.entries.forEach { course ->
                                    val selected = course == state.selectedCourse
                                    Surface(
                                        onClick = { onSelectCourse(course) },
                                        shape = CircleShape,
                                        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("course_chip_${course.id}"),
                                    ) {
                                        Text(
                                            text = "${course.shortCode} · ${course.displayName.removePrefix("Bahasa ")}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                        )
                                    }
                                }
                            }
                        }

                        val safeUnitIdx = focusedUnitIndex.coerceIn(0, (unitEntries.size - 1).coerceAtLeast(0))
                        val focusedEntry = unitEntries.getOrNull(safeUnitIdx)
                        val focusedTitle = focusedEntry?.key.orEmpty()
                        val cleanFocusedTitle = focusedTitle.substringAfter("·").trim().ifEmpty {
                            focusedTitle.ifEmpty { state.selectedCourse.displayName }
                        }
                        val focusedLessons = focusedEntry?.value.orEmpty()
                        val doneInFocused = focusedLessons.count { state.lessonProgress[it.id]?.isCompleted == true }
                        val unitCode = (safeUnitIdx + 1).toString().padStart(2, '0')

                        BloomHeroCard(cornerRadius = 24.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        BloomHeroPillTag(
                                            text = "UNIT $unitCode · ${state.selectedCourse.shortCode}",
                                        )
                                        Text(
                                            text = "$doneInFocused / ${focusedLessons.size.coerceAtLeast(1)} Tuntas",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White.copy(alpha = 0.92f),
                                        )
                                    }

                                    Text(
                                        text = cleanFocusedTitle,
                                        fontFamily = OutfitFontFamily,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )

                                    Text(
                                        text = "Progres keseluruhan $completedCount/${state.lessons.size} pelajaran · @${state.profile.username} Lv.$userLevel",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.88f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                Spacer(Modifier.width(12.dp))

                                BloomHeroMascotAvatar(size = 66.dp)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                LinearProgressIndicator(
                                    progress = { overallFraction.coerceAtLeast(0.03f) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .clip(CircleShape),
                                    color = Color(0xFFA7F3D0),
                                    trackColor = Color.Black.copy(alpha = 0.25f),
                                    strokeCap = StrokeCap.Round,
                                )

                                Surface(
                                    onClick = {
                                        if (focusedEntry != null) {
                                            selectedUnitForGrammar = focusedEntry.key to focusedEntry.value
                                        }
                                    },
                                    shape = CircleShape,
                                    color = Color.White,
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                            contentDescription = null,
                                            tint = Color(0xFF6D28D9),
                                            modifier = Modifier.size(15.dp),
                                        )
                                        Text(
                                            text = "Tata Bahasa",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF6D28D9),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Item 2: Horizontal Scrollable Unit Pills (U1 · Topic (done/total))
                item(key = "learn_unit_jump_pills") {
                    LazyRow(
                        state = unitJumpRowState,
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        lazyRowItemsIndexed(
                            items = unitEntries,
                            key = { _, entry -> "jump_${state.selectedCourse.id}_${entry.key}" },
                        ) { idx, (unitTitle, unitLessons) ->
                            val doneInUnit = unitLessons.count { state.lessonProgress[it.id]?.isCompleted == true }
                            val unitCompleted = doneInUnit == unitLessons.size && unitLessons.isNotEmpty()
                            val isFocused = focusedUnitIndex == idx
                            val shortTopic = unitTitle
                                .substringAfter("·")
                                .trim()
                                .split(",", "&")
                                .firstOrNull()
                                ?.trim()
                                ?.take(14)
                                .orEmpty()
                            val chipLabel = if (shortTopic.isNotBlank()) {
                                "U${idx + 1} · $shortTopic ($doneInUnit/${unitLessons.size})"
                            } else {
                                "U${idx + 1} ($doneInUnit/${unitLessons.size})"
                            }

                            Surface(
                                onClick = {
                                    focusedUnitIndex = idx
                                    activeFilter = PathFilter.ALL
                                    selectedChapterIndex = -1
                                    moduleSearchQuery = ""
                                    collapsedUnits = collapsedUnits - unitTitle
                                    expandedDirectoryUnits = expandedDirectoryUnits + unitTitle
                                    coroutineScope.launch {
                                        listState.animateScrollToItem(unitHeaderStartIndex + idx)
                                    }
                                },
                                shape = CircleShape,
                                color = when {
                                    isFocused -> MaterialTheme.colorScheme.primary
                                    unitCompleted -> extended.successContainer
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                border = if (isFocused || unitCompleted) {
                                    null
                                } else {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f))
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("unit_jump_chip_$idx"),
                            ) {
                                Text(
                                    text = chipLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isFocused || unitCompleted) FontWeight.Bold else FontWeight.SemiBold,
                                    color = when {
                                        isFocused -> MaterialTheme.colorScheme.onPrimary
                                        unitCompleted -> extended.onSuccessContainer
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }

                // Item 3: Mode Switcher, Status Filter, Bab Jump & Certificate Progress Banner
                item(key = "learn_controls_card") {
                    val completedStoriesCount = remember(state.stories, state.storyProgress) {
                        state.stories.count { state.storyProgress[it.id]?.isCompleted == true }
                    }
                    val remainingStories = (state.stories.size - completedStoriesCount).coerceAtLeast(0)
                    val certificatePercent = remember(completedCount, state.lessons.size, completedStoriesCount, state.stories.size) {
                        val totalReq = (state.lessons.size + state.stories.size).coerceAtLeast(1)
                        (((completedCount + completedStoriesCount) * 100) / totalReq).coerceIn(0, 100)
                    }
                    val isCertReady = state.lessons.isNotEmpty() && state.stories.isNotEmpty() &&
                        remainingLessons == 0 && remainingStories == 0

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            // Display Mode Switcher: Peta Jalur vs Daftar Modul
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    LearnDisplayMode.entries.forEach { mode ->
                                        val selected = displayMode == mode
                                        val icon = if (mode == LearnDisplayMode.MODULE_DIRECTORY) {
                                            Icons.AutoMirrored.Rounded.FormatListBulleted
                                        } else {
                                            Icons.Rounded.Map
                                        }
                                        val label = if (mode == LearnDisplayMode.MODULE_DIRECTORY) {
                                            "${mode.label} (${unitEntries.size})"
                                        } else {
                                            mode.label
                                        }
                                        Surface(
                                            onClick = { displayMode = mode },
                                            shape = CircleShape,
                                            color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                                            shadowElevation = if (selected) 1.dp else 0.dp,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("learn_mode_${mode.id}"),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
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
                                                    text = label,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (selected) {
                                                        MaterialTheme.colorScheme.onSurface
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

                            // Status Filter Pills + Quick Actions
                            val allCollapsed = collapsedUnits.size == unitEntries.size && unitEntries.isNotEmpty()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                PathFilter.entries.forEach { filter ->
                                    val count = when (filter) {
                                        PathFilter.ALL -> state.lessons.size
                                        PathFilter.UNLOCKED -> unlockedCount
                                        PathFilter.COMPLETED -> completedCount
                                        PathFilter.LOCKED -> lockedCount
                                    }
                                    val selected = activeFilter == filter
                                    Surface(
                                        onClick = { activeFilter = filter },
                                        shape = CircleShape,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                                        modifier = Modifier.testTag("path_filter_${filter.name.lowercase()}"),
                                    ) {
                                        Text(
                                            text = "${filter.label} ($count)",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        )
                                    }
                                }

                                if (nextUnlockedLesson != null) {
                                    Surface(
                                        onClick = {
                                            activeFilter = PathFilter.ALL
                                            selectedChapterIndex = -1
                                            moduleSearchQuery = ""
                                            collapsedUnits = collapsedUnits - nextUnlockedLesson.unitTitle
                                            expandedDirectoryUnits = expandedDirectoryUnits + nextUnlockedLesson.unitTitle
                                            val unitIdx = unitEntries.indexOfFirst { it.key == nextUnlockedLesson.unitTitle }
                                            if (unitIdx >= 0) {
                                                focusedUnitIndex = unitIdx
                                                coroutineScope.launch {
                                                    unitJumpRowState.animateScrollToItem(unitIdx)
                                                    listState.animateScrollToItem(unitHeaderStartIndex + unitIdx)
                                                }
                                            }
                                        },
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.testTag("jump_active_lesson_btn"),
                                    ) {
                                        Text(
                                            text = "Lompat #${nextUnlockedLesson.orderInCourse}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        )
                                    }
                                }

                                val isCurrentlyAllCollapsed = if (displayMode == LearnDisplayMode.MODULE_DIRECTORY) {
                                    expandedDirectoryUnits.isEmpty()
                                } else {
                                    allCollapsed
                                }
                                Surface(
                                    onClick = {
                                        if (displayMode == LearnDisplayMode.MODULE_DIRECTORY) {
                                            expandedDirectoryUnits = if (expandedDirectoryUnits.isEmpty()) {
                                                unitEntries.map { it.key }.toSet()
                                            } else {
                                                emptySet()
                                            }
                                        } else {
                                            collapsedUnits = if (allCollapsed) {
                                                emptySet()
                                            } else {
                                                unitEntries.map { it.key }.toSet()
                                            }
                                        }
                                    },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                                    modifier = Modifier.testTag("toggle_collapse_all_btn"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = if (isCurrentlyAllCollapsed) Icons.Rounded.UnfoldMore else Icons.Rounded.UnfoldLess,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = if (isCurrentlyAllCollapsed) "Buka" else "Ringkas",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.Medium,
                                        )
                                    }
                                }
                            }

                            // Bab Quick-Jump Row
                            val chapterRanges = remember(unitEntries.size) {
                                val ranges = mutableListOf<Pair<String, Int>>()
                                var start = 0
                                while (start < unitEntries.size) {
                                    val end = (start + 20).coerceAtMost(unitEntries.size)
                                    ranges.add("${start + 1}–$end" to start)
                                    start += 20
                                }
                                ranges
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
                                chapterRanges.forEachIndexed { rIdx, (label, targetUnitIdx) ->
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable {
                                                focusedUnitIndex = targetUnitIdx
                                                activeFilter = PathFilter.ALL
                                                selectedChapterIndex = -1
                                                moduleSearchQuery = ""
                                                val targetTitle = unitEntries.getOrNull(targetUnitIdx)?.key
                                                if (targetTitle != null) {
                                                    collapsedUnits = collapsedUnits - targetTitle
                                                    expandedDirectoryUnits = expandedDirectoryUnits + targetTitle
                                                }
                                                coroutineScope.launch {
                                                    unitJumpRowState.animateScrollToItem(targetUnitIdx)
                                                    listState.animateScrollToItem(unitHeaderStartIndex + targetUnitIdx)
                                                }
                                            }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                            .testTag("unit_range_jump_$rIdx"),
                                    )
                                }
                            }

                            // Certificate Banner
                            Surface(
                                onClick = onOpenCertificateClick,
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("learn_certificate_banner"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.WorkspacePremium,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(19.dp),
                                        )
                                        Text(
                                            text = when {
                                                isCertReady && state.profile.certificateHolderName.isBlank() ->
                                                    "Sertifikat Kelulusan siap! Atur nama sertifikat di Profil."
                                                isCertReady ->
                                                    "Sertifikat Kelulusan (${state.profile.certificateHolderName}) siap!"
                                                else ->
                                                    "Sertifikat: $remainingLessons belajar & $remainingStories cerita lagi"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "$certificatePercent%",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                        }
                    }
                }

                // Items 4+: Either Structured Module Directory or S-Curve Learning Path
                if (displayMode == LearnDisplayMode.MODULE_DIRECTORY) {
                    item(key = "module_directory_summary") {
                        ModuleDirectorySummaryBanner(
                            totalModules = unitEntries.size,
                            unlockedLessonsCount = unlockedCount,
                            lockedLessonsCount = lockedCount,
                            totalLessonsCount = state.lessons.size,
                            nextLockedLesson = nextLockedLesson,
                            onUnlockNextLocked = onRequestAdUnlock,
                        )
                    }

                    item(key = "module_directory_search_and_chapters") {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedTextField(
                                    value = moduleSearchQuery,
                                    onValueChange = { moduleSearchQuery = it },
                                    singleLine = true,
                                    placeholder = {
                                        Text(
                                            text = "Cari modul atau topik pelajaran...",
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = "Cari modul",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    },
                                    shape = CircleShape,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                        focusedContainerColor = MaterialTheme.colorScheme.background,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("module_search_input"),
                                )

                                val chapterPills = listOf(
                                    -1 to "Semua Bab",
                                    0 to "Bab 1 (1–20)",
                                    1 to "Bab 2 (21–40)",
                                    2 to "Bab 3 (41–60)",
                                    3 to "Bab 4 (61–80)",
                                    4 to "Bab 5 (81–100)",
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    chapterPills.forEach { (chapIdx, label) ->
                                        val selected = selectedChapterIndex == chapIdx
                                        Surface(
                                            onClick = { selectedChapterIndex = chapIdx },
                                            shape = CircleShape,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant
                                            },
                                            border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                                            modifier = Modifier.testTag("module_chapter_pill_$chapIdx"),
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) {
                                                    MaterialTheme.colorScheme.onPrimary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    val q = moduleSearchQuery.trim().lowercase()
                    val filteredDirectoryUnits = unitEntries.mapIndexedNotNull { unitIdx, (unitTitle, unitLessons) ->
                        val chapterMatch = selectedChapterIndex < 0 || (unitIdx / 20) == selectedChapterIndex
                        if (!chapterMatch) return@mapIndexedNotNull null

                        val moduleQuiz = ModuleQuizCatalog.quizForUnit(state.selectedCourse.id, unitTitle)
                        val visibleLessons = unitLessons.filter { lesson ->
                            val progress = state.lessonProgress[lesson.id]
                            val unlocked = progress?.isUnlocked ?: lesson.isFreeByDefault
                            val completed = progress?.isCompleted == true
                            val passesStatus = when (activeFilter) {
                                PathFilter.ALL -> true
                                PathFilter.UNLOCKED -> unlocked
                                PathFilter.COMPLETED -> completed
                                PathFilter.LOCKED -> !unlocked
                            }
                            val passesSearch = q.isEmpty() ||
                                unitTitle.lowercase().contains(q) ||
                                lesson.title.lowercase().contains(q) ||
                                lesson.subtitle.lowercase().contains(q) ||
                                "modul ${(unitIdx + 1).toString().padStart(2, '0')}".contains(q)
                            passesStatus && passesSearch
                        }

                        if (visibleLessons.isEmpty() && (q.isNotEmpty() || activeFilter != PathFilter.ALL)) {
                            null
                        } else {
                            Triple(unitIdx, unitTitle, visibleLessons to Pair(unitLessons, moduleQuiz))
                        }
                    }

                    if (filteredDirectoryUnits.isEmpty()) {
                        item(key = "dir_empty_state") {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "Tidak ada modul yang cocok",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Coba ubah kata kunci pencarian atau reset filter status pelajaran.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                    )
                                    Surface(
                                        onClick = {
                                            activeFilter = PathFilter.ALL
                                            selectedChapterIndex = -1
                                            moduleSearchQuery = ""
                                        },
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                    ) {
                                        Text(
                                            text = "Reset Filter",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        filteredDirectoryUnits.forEach { (unitIdx, unitTitle, pair) ->
                            val (visibleLessons, pairMeta) = pair
                            val (unitLessons, moduleQuiz) = pairMeta
                            item(key = "dir_unit_$unitTitle") {
                                StructuredModuleDirectoryCard(
                                    unitIndex = unitIdx,
                                    unitTitle = unitTitle,
                                    unitSubtitle = moduleQuiz?.subtitle ?: unitLessons.firstOrNull()?.subtitle.orEmpty(),
                                    allUnitLessons = unitLessons,
                                    visibleLessons = visibleLessons,
                                    lessonProgress = state.lessonProgress,
                                    activeLessonId = nextUnlockedLesson?.id,
                                    activeUtteranceKey = state.activeUtteranceKey,
                                    moduleQuiz = moduleQuiz,
                                    moduleQuizResult = moduleQuiz?.let { state.moduleQuizResults[it.id] },
                                    isExpanded = unitTitle in expandedDirectoryUnits || q.isNotEmpty() || activeFilter == PathFilter.LOCKED,
                                    onToggleExpand = {
                                        expandedDirectoryUnits = if (unitTitle in expandedDirectoryUnits) {
                                            expandedDirectoryUnits - unitTitle
                                        } else {
                                            expandedDirectoryUnits + unitTitle
                                        }
                                    },
                                    onOpenGrammarSheet = {
                                        selectedUnitForGrammar = unitTitle to unitLessons
                                    },
                                    onOpenLesson = onOpenLesson,
                                    onRequestAdUnlock = onRequestAdUnlock,
                                    onSpeakSamplePhrase = onSpeakPhrase,
                                    onOpenModuleQuiz = onOpenModuleQuiz,
                                )
                            }
                        }
                    }
                } else {
                    unitEntries.forEachIndexed { unitIdx, (unitTitle, unitLessons) ->
                        val moduleQuiz = ModuleQuizCatalog.quizForUnit(state.selectedCourse.id, unitTitle)
                        val visibleLessons = unitLessons.filter { lesson ->
                            val progress = state.lessonProgress[lesson.id]
                            val unlocked = progress?.isUnlocked ?: lesson.isFreeByDefault
                            val completed = progress?.isCompleted == true
                            when (activeFilter) {
                                PathFilter.ALL -> true
                                PathFilter.UNLOCKED -> unlocked
                                PathFilter.COMPLETED -> completed
                                PathFilter.LOCKED -> !unlocked
                            }
                        }

                        item(key = "path_unit_$unitTitle") {
                            UnitLearningPathSection(
                                unitIndex = unitIdx,
                                unitTitle = unitTitle,
                                unitSubtitle = moduleQuiz?.subtitle ?: unitLessons.firstOrNull()?.subtitle.orEmpty(),
                                allUnitLessons = unitLessons,
                                visibleLessons = visibleLessons,
                                lessonProgress = state.lessonProgress,
                                activeLessonId = nextUnlockedLesson?.id,
                                activeUtteranceKey = state.activeUtteranceKey,
                                moduleQuiz = moduleQuiz,
                                moduleQuizResult = moduleQuiz?.let { state.moduleQuizResults[it.id] },
                                isCollapsed = unitTitle in collapsedUnits,
                                showQuizCheckpoint = activeFilter == PathFilter.ALL || visibleLessons.isNotEmpty(),
                                dailyMinutesToday = state.profile.todayMinutes,
                                dailyGoalMinutes = state.profile.dailyGoalMinutes,
                                onToggleCollapse = {
                                    collapsedUnits = if (unitTitle in collapsedUnits) {
                                        collapsedUnits - unitTitle
                                    } else {
                                        collapsedUnits + unitTitle
                                    }
                                },
                                onOpenGrammarSheet = {
                                    selectedUnitForGrammar = unitTitle to unitLessons
                                },
                                onOpenLesson = onOpenLesson,
                                onRequestAdUnlock = onRequestAdUnlock,
                                onSpeakSamplePhrase = onSpeakPhrase,
                                onOpenModuleQuiz = onOpenModuleQuiz,
                            )
                        }
                    }
                }
            }
        }
    }

    // Grammar Notes Modal Bottom Sheet ("Tata Bahasa" button per Unit)
    selectedUnitForGrammar?.let { (unitTitle, unitLessons) ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedUnitForGrammar = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Catatan Tata Bahasa · $unitTitle",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                unitLessons.forEach { lesson ->
                    val sampleQ = lesson.questions.firstOrNull()
                    if (sampleQ != null) {
                        val key = "grammar_${lesson.id}"
                        val speaking = state.activeUtteranceKey == key
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "#${lesson.orderInCourse} ${lesson.title}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(
                                    onClick = { onSpeakPhrase(sampleQ.targetPhrase, key) },
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = "Putar pengucapan contoh",
                                        tint = if (speaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Text(
                                text = sampleQ.targetPhrase,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = sampleQ.grammarTip,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    }
                }
            }
        }
    }
}
