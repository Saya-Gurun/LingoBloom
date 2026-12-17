package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.LessonProgressEntity
import com.example.data.local.ModuleQuizResultEntity
import com.example.model.Lesson
import com.example.model.ModuleQuiz
import com.example.ui.theme.LocalBloomExtendedColors
import com.example.ui.theme.OutfitFontFamily

private enum class ModuleLockStatus {
    COMPLETED,
    FULLY_OPEN,
    PARTIALLY_LOCKED,
    ALL_LOCKED,
}

@Composable
fun ModuleDirectorySummaryBanner(
    totalModules: Int,
    unlockedLessonsCount: Int,
    lockedLessonsCount: Int,
    totalLessonsCount: Int,
    nextLockedLesson: Lesson?,
    onUnlockNextLocked: (Lesson) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalBloomExtendedColors.current

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 1.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ModuleStatPill(
                    label = "Total Modul",
                    value = "$totalModules Unit",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                ModuleStatPill(
                    label = "Terbuka",
                    value = "$unlockedLessonsCount/$totalLessonsCount",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f),
                )
                ModuleStatPill(
                    label = "Terkunci",
                    value = "$lockedLessonsCount",
                    containerColor = extended.goldContainer,
                    contentColor = extended.onGoldContainer,
                    modifier = Modifier.weight(1f),
                )
            }

            if (nextLockedLesson != null) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = extended.goldContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, extended.goldAccent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = extended.goldAccent,
                            modifier = Modifier.size(36.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Status terkunci",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Buka Materi Terkunci #${nextLockedLesson.orderInCourse}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = extended.onGoldContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = nextLockedLesson.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = extended.onGoldContainer.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Button(
                            onClick = { onUnlockNextLocked(nextLockedLesson) },
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extended.goldAccent,
                                contentColor = Color.White,
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("quick_unlock_next_locked_btn"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayCircleOutline,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Tonton Iklan",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModuleStatPill(
    label: String,
    value: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                fontFamily = OutfitFontFamily,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.85f),
                maxLines = 1,
            )
        }
    }
}

@Composable
fun StructuredModuleDirectoryCard(
    unitIndex: Int,
    unitTitle: String,
    unitSubtitle: String,
    allUnitLessons: List<Lesson>,
    visibleLessons: List<Lesson>,
    lessonProgress: Map<String, LessonProgressEntity>,
    activeLessonId: String?,
    activeUtteranceKey: String?,
    moduleQuiz: ModuleQuiz?,
    moduleQuizResult: ModuleQuizResultEntity?,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenGrammarSheet: () -> Unit,
    onOpenLesson: (Lesson) -> Unit,
    onRequestAdUnlock: (Lesson) -> Unit,
    onSpeakSamplePhrase: (phrase: String, utteranceKey: String) -> Unit,
    onOpenModuleQuiz: (ModuleQuiz) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalBloomExtendedColors.current
    val unitCode = (unitIndex + 1).toString().padStart(2, '0')
    val cleanTitle = unitTitle.substringAfter("·").trim().ifEmpty { unitTitle }

    val completedInUnit = allUnitLessons.count { lessonProgress[it.id]?.isCompleted == true }
    val unlockedInUnit = allUnitLessons.count { lesson ->
        lessonProgress[lesson.id]?.isUnlocked ?: lesson.isFreeByDefault
    }
    val lockedLessonsInUnit = allUnitLessons.filter { lesson ->
        !(lessonProgress[lesson.id]?.isUnlocked ?: lesson.isFreeByDefault)
    }
    val lockedCount = lockedLessonsInUnit.size
    val totalInUnit = allUnitLessons.size.coerceAtLeast(1)
    val completionFraction = (completedInUnit.toFloat() / totalInUnit.toFloat()).coerceIn(0f, 1f)

    val moduleStatus = when {
        completedInUnit == allUnitLessons.size && allUnitLessons.isNotEmpty() -> ModuleLockStatus.COMPLETED
        lockedCount == 0 -> ModuleLockStatus.FULLY_OPEN
        unlockedInUnit > 0 -> ModuleLockStatus.PARTIALLY_LOCKED
        else -> ModuleLockStatus.ALL_LOCKED
    }

    val badgeContainer = when (moduleStatus) {
        ModuleLockStatus.COMPLETED -> extended.successContainer
        ModuleLockStatus.FULLY_OPEN -> MaterialTheme.colorScheme.primaryContainer
        ModuleLockStatus.PARTIALLY_LOCKED -> MaterialTheme.colorScheme.secondaryContainer
        ModuleLockStatus.ALL_LOCKED -> extended.goldContainer
    }
    val badgeContent = when (moduleStatus) {
        ModuleLockStatus.COMPLETED -> extended.onSuccessContainer
        ModuleLockStatus.FULLY_OPEN -> MaterialTheme.colorScheme.onPrimaryContainer
        ModuleLockStatus.PARTIALLY_LOCKED -> MaterialTheme.colorScheme.onSecondaryContainer
        ModuleLockStatus.ALL_LOCKED -> extended.onGoldContainer
    }
    val badgeLabel = when (moduleStatus) {
        ModuleLockStatus.COMPLETED -> "Tuntas"
        ModuleLockStatus.FULLY_OPEN -> "Terbuka"
        ModuleLockStatus.PARTIALLY_LOCKED -> "$unlockedInUnit Terbuka · $lockedCount Terkunci"
        ModuleLockStatus.ALL_LOCKED -> "Terkunci · Buka via Iklan"
    }

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isExpanded) 1.5.dp else 1.dp,
            color = when {
                isExpanded -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                moduleStatus == ModuleLockStatus.COMPLETED -> extended.success.copy(alpha = 0.45f)
                else -> MaterialTheme.colorScheme.outline
            },
        ),
        shadowElevation = if (isExpanded) 2.dp else 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("module_dir_card_$unitIndex"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Clickable Module Header
            Surface(
                onClick = onToggleExpand,
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("module_dir_header_$unitIndex"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // Module Number + Lock/Check Overlay Badge
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .background(
                                    when (moduleStatus) {
                                        ModuleLockStatus.COMPLETED -> extended.successContainer
                                        ModuleLockStatus.ALL_LOCKED -> extended.lockedSurface
                                        else -> MaterialTheme.colorScheme.primaryContainer
                                    }
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (moduleStatus == ModuleLockStatus.ALL_LOCKED) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Modul terkunci",
                                        tint = extended.goldAccent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = unitCode,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            } else {
                                Text(
                                    text = unitCode,
                                    fontFamily = OutfitFontFamily,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = when (moduleStatus) {
                                        ModuleLockStatus.COMPLETED -> extended.onSuccessContainer
                                        else -> MaterialTheme.colorScheme.onPrimaryContainer
                                    },
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "MODUL $unitCode",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = badgeContainer,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = when (moduleStatus) {
                                                ModuleLockStatus.COMPLETED -> Icons.Rounded.Check
                                                ModuleLockStatus.FULLY_OPEN -> Icons.Rounded.LockOpen
                                                ModuleLockStatus.PARTIALLY_LOCKED, ModuleLockStatus.ALL_LOCKED -> Icons.Rounded.Lock
                                            },
                                            contentDescription = null,
                                            tint = badgeContent,
                                            modifier = Modifier.size(11.dp),
                                        )
                                        Text(
                                            text = badgeLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = badgeContent,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }

                            Text(
                                text = cleanTitle,
                                fontFamily = OutfitFontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )

                            if (unitSubtitle.isNotBlank()) {
                                Text(
                                    text = unitSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Icon(
                            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (isExpanded) "Tutup daftar pelajaran" else "Lihat daftar pelajaran",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        LinearProgressIndicator(
                            progress = { completionFraction },
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape),
                            color = if (moduleStatus == ModuleLockStatus.COMPLETED) {
                                extended.success
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeCap = StrokeCap.Round,
                        )
                        Text(
                            text = "$completedInUnit/${allUnitLessons.size} selesai",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    // Direct ad unlock CTA when collapsed and module has locked items
                    val firstLockedLesson = lockedLessonsInUnit.firstOrNull()
                    if (!isExpanded && moduleStatus == ModuleLockStatus.ALL_LOCKED && firstLockedLesson != null) {
                        Surface(
                            onClick = { onRequestAdUnlock(firstLockedLesson) },
                            shape = MaterialTheme.shapes.medium,
                            color = extended.goldContainer,
                            border = BorderStroke(1.dp, extended.goldAccent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("module_unlock_collapsed_$unitIndex"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayCircleOutline,
                                    contentDescription = null,
                                    tint = extended.onGoldContainer,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Tonton Iklan untuk Buka Modul Ini",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = extended.onGoldContainer,
                                )
                            }
                        }
                    }
                }
            }

            // Expanded Structured Lesson Directory Rows
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Daftar Pelajaran (${visibleLessons.size})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Surface(
                            onClick = onOpenGrammarSheet,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "Tata Bahasa",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }

                    visibleLessons.forEachIndexed { idx, lesson ->
                        val progress = lessonProgress[lesson.id]
                        val isUnlocked = progress?.isUnlocked ?: lesson.isFreeByDefault
                        val isCompleted = progress?.isCompleted == true
                        val isActive = lesson.id == activeLessonId
                        val samplePhrase = lesson.questions.firstOrNull()?.targetPhrase.orEmpty()
                        val utteranceKey = "dir_lesson_${lesson.id}"

                        StructuredLessonRow(
                            indexInModule = idx + 1,
                            lesson = lesson,
                            progress = progress,
                            isUnlocked = isUnlocked,
                            isCompleted = isCompleted,
                            isActive = isActive,
                            isSpeaking = activeUtteranceKey == utteranceKey,
                            onLessonActionClick = {
                                if (isUnlocked) onOpenLesson(lesson) else onRequestAdUnlock(lesson)
                            },
                            onSpeakClick = if (samplePhrase.isNotBlank()) {
                                { onSpeakSamplePhrase(samplePhrase, utteranceKey) }
                            } else {
                                null
                            },
                        )
                    }

                    if (moduleQuiz != null) {
                        StructuredModuleQuizRow(
                            quiz = moduleQuiz,
                            result = moduleQuizResult,
                            onClick = { onOpenModuleQuiz(moduleQuiz) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StructuredLessonRow(
    indexInModule: Int,
    lesson: Lesson,
    progress: LessonProgressEntity?,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    isActive: Boolean,
    isSpeaking: Boolean,
    onLessonActionClick: () -> Unit,
    onSpeakClick: (() -> Unit)?,
) {
    val extended = LocalBloomExtendedColors.current

    val rowBorder = when {
        isActive && !isCompleted -> MaterialTheme.colorScheme.primary
        !isUnlocked -> extended.goldAccent.copy(alpha = 0.45f)
        isCompleted -> extended.success.copy(alpha = 0.4f)
        else -> MaterialTheme.colorScheme.outline
    }
    val rowBg = when {
        !isUnlocked -> extended.goldContainer.copy(alpha = 0.22f)
        isActive && !isCompleted -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
        else -> MaterialTheme.colorScheme.background
    }

    Surface(
        onClick = onLessonActionClick,
        shape = MaterialTheme.shapes.large,
        color = rowBg,
        border = BorderStroke(if (isActive && !isCompleted) 1.5.dp else 1.dp, rowBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(if (isUnlocked) "lesson_card_${lesson.id}" else "lesson_locked_${lesson.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Status Icon Circle
                Surface(
                    shape = CircleShape,
                    color = when {
                        isCompleted -> extended.success
                        isUnlocked -> MaterialTheme.colorScheme.primary
                        else -> extended.goldContainer
                    },
                    border = if (!isUnlocked) BorderStroke(1.dp, extended.goldAccent) else null,
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when {
                                isCompleted -> Icons.Rounded.Check
                                isUnlocked -> Icons.Rounded.PlayArrow
                                else -> Icons.Rounded.Lock
                            },
                            contentDescription = if (isUnlocked) lesson.title else "Terkunci: ${lesson.title}",
                            tint = when {
                                isCompleted || isUnlocked -> Color.White
                                else -> extended.onGoldContainer
                            },
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "#${lesson.orderInCourse} · Bag. $indexInModule · ${lesson.durationMinutes} mnt · +${lesson.xpReward} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = lesson.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (onSpeakClick != null) {
                    IconButton(
                        onClick = onSpeakClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("dir_tts_${lesson.id}"),
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Putar contoh suara",
                            tint = if (isSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Status Indicator & Action Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = when {
                            isCompleted -> extended.successContainer
                            isUnlocked -> MaterialTheme.colorScheme.primaryContainer
                            else -> extended.goldContainer
                        },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = when {
                                    isCompleted -> Icons.Rounded.Check
                                    isUnlocked -> Icons.Rounded.LockOpen
                                    else -> Icons.Rounded.Lock
                                },
                                contentDescription = null,
                                tint = when {
                                    isCompleted -> extended.onSuccessContainer
                                    isUnlocked -> MaterialTheme.colorScheme.onPrimaryContainer
                                    else -> extended.onGoldContainer
                                },
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = when {
                                    isCompleted -> "Selesai (${progress?.bestScorePercent ?: 100}%)"
                                    isUnlocked -> "Terbuka"
                                    else -> "Terkunci · Buka via Iklan"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isCompleted -> extended.onSuccessContainer
                                    isUnlocked -> MaterialTheme.colorScheme.onPrimaryContainer
                                    else -> extended.onGoldContainer
                                },
                            )
                        }
                    }

                    if (isCompleted && (progress?.starsEarned ?: 0) > 0) {
                        Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                            repeat(progress?.starsEarned ?: 0) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = extended.goldAccent,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }

                when {
                    !isUnlocked -> {
                        Button(
                            onClick = onLessonActionClick,
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extended.goldAccent,
                                contentColor = Color.White,
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("dir_unlock_btn_${lesson.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayCircleOutline,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Tonton Iklan",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    isCompleted -> {
                        OutlinedButton(
                            onClick = onLessonActionClick,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Ulangi", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    else -> {
                        Button(
                            onClick = onLessonActionClick,
                            shape = MaterialTheme.shapes.medium,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Mulai", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StructuredModuleQuizRow(
    quiz: ModuleQuiz,
    result: ModuleQuizResultEntity?,
    onClick: () -> Unit,
) {
    val extended = LocalBloomExtendedColors.current
    val passed = result?.isPassed == true
    val bestScore = result?.bestScorePercent

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = if (passed) extended.successContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, if (passed) extended.success else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("module_quiz_card_${quiz.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = if (passed) extended.success else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Quiz,
                        contentDescription = quiz.title,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (passed) {
                        "Kuis Modul Lulus (${bestScore ?: 100}%)"
                    } else {
                        "Pos Kuis Evaluasi · +${quiz.xpBonus} XP"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (passed) extended.success else MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = quiz.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            OutlinedButton(
                onClick = onClick,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, if (passed) extended.success else MaterialTheme.colorScheme.primary),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(
                    text = if (passed) "Ulangi Kuis" else "Ikuti Kuis",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
