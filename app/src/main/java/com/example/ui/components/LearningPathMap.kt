package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LessonProgressEntity
import com.example.data.local.ModuleQuizResultEntity
import com.example.model.Lesson
import com.example.model.ModuleQuiz
import com.example.ui.theme.LocalBloomExtendedColors
import com.example.ui.theme.OutfitFontFamily

private enum class PathNodeColumn {
    LEFT,
    RIGHT,
}

private sealed interface PathEntry {
    data class LessonStep(
        val lesson: Lesson,
        val progress: LessonProgressEntity?,
        val isUnlocked: Boolean,
        val isCompleted: Boolean,
        val isActive: Boolean,
    ) : PathEntry

    data class QuizCheckpoint(
        val quiz: ModuleQuiz,
        val passed: Boolean,
        val bestScore: Int?,
        val attemptsCount: Int,
    ) : PathEntry
}

@Composable
fun UnitLearningPathSection(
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
    isCollapsed: Boolean,
    showQuizCheckpoint: Boolean,
    dailyMinutesToday: Int = 0,
    dailyGoalMinutes: Int = 15,
    onToggleCollapse: () -> Unit,
    onOpenGrammarSheet: () -> Unit,
    onOpenLesson: (Lesson) -> Unit,
    onRequestAdUnlock: (Lesson) -> Unit,
    onSpeakSamplePhrase: (phrase: String, utteranceKey: String) -> Unit,
    onOpenModuleQuiz: (ModuleQuiz) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalBloomExtendedColors.current
    val completedInUnit = allUnitLessons.count { lessonProgress[it.id]?.isCompleted == true }
    val isUnitDone = allUnitLessons.isNotEmpty() && completedInUnit == allUnitLessons.size
    val cleanTitle = unitTitle.substringAfter("·").trim().ifEmpty { unitTitle }
    val unitCode = (unitIndex + 1).toString().padStart(2, '0')

    val pathEntries = buildList {
        visibleLessons.forEach { lesson ->
            val progress = lessonProgress[lesson.id]
            val isUnlocked = progress?.isUnlocked ?: lesson.isFreeByDefault
            val isCompleted = progress?.isCompleted == true
            add(
                PathEntry.LessonStep(
                    lesson = lesson,
                    progress = progress,
                    isUnlocked = isUnlocked,
                    isCompleted = isCompleted,
                    isActive = lesson.id == activeLessonId,
                )
            )
        }
        if (showQuizCheckpoint && moduleQuiz != null) {
            add(
                PathEntry.QuizCheckpoint(
                    quiz = moduleQuiz,
                    passed = moduleQuizResult?.isPassed == true,
                    bestScore = moduleQuizResult?.bestScorePercent,
                    attemptsCount = moduleQuizResult?.attemptsCount ?: 0,
                )
            )
        }
    }

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("path_unit_header_$unitIndex"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Card Header: Compass + Title + Progress Pill + Grammar/Collapse
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(30.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Explore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "Unit $unitCode · $cleanTitle",
                            fontFamily = OutfitFontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (unitSubtitle.isNotBlank()) {
                            Text(
                                text = unitSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    shape = CircleShape,
                    color = if (isUnitDone) extended.successContainer else MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Text(
                        text = "$completedInUnit/${allUnitLessons.size} Tuntas",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isUnitDone) extended.onSuccessContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            // Secondary Controls Row (Tata Bahasa & Collapse + Daily Target)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = onOpenGrammarSheet,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("unit_grammar_btn_$unitIndex"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "Tata Bahasa",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "Target: $dailyMinutesToday/$dailyGoalMinutes mnt",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    IconButton(
                        onClick = onToggleCollapse,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("unit_collapse_btn_$unitIndex"),
                    ) {
                        Icon(
                            imageVector = if (isCollapsed) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                            contentDescription = if (isCollapsed) "Buka unit" else "Ringkas unit",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Winding S-Curve Learning Path
            AnimatedVisibility(
                visible = !isCollapsed,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                if (pathEntries.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Tidak ada pelajaran di unit ini untuk filter yang dipilih.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(18.dp),
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 4.dp),
                    ) {
                        pathEntries.forEachIndexed { idx, entry ->
                            val col = if (idx % 2 == 0) PathNodeColumn.LEFT else PathNodeColumn.RIGHT
                            val hasPrev = idx > 0
                            val hasNext = idx < pathEntries.lastIndex

                            val currentHighlighted = when (entry) {
                                is PathEntry.LessonStep -> entry.isUnlocked || entry.isCompleted
                                is PathEntry.QuizCheckpoint -> entry.passed || isUnitDone
                            }
                            val prevHighlighted = if (hasPrev) {
                                when (val prev = pathEntries[idx - 1]) {
                                    is PathEntry.LessonStep -> prev.isUnlocked || prev.isCompleted
                                    is PathEntry.QuizCheckpoint -> prev.passed
                                }
                            } else {
                                false
                            }
                            val nextHighlighted = if (hasNext) {
                                when (val next = pathEntries[idx + 1]) {
                                    is PathEntry.LessonStep -> next.isUnlocked || next.isCompleted
                                    is PathEntry.QuizCheckpoint -> next.passed || isUnitDone
                                }
                            } else {
                                false
                            }

                            val topStemHighlighted = prevHighlighted && currentHighlighted
                            val bottomStemHighlighted = currentHighlighted && nextHighlighted

                            when (entry) {
                                is PathEntry.LessonStep -> {
                                    val samplePhrase = entry.lesson.questions.firstOrNull()?.targetPhrase.orEmpty()
                                    val utteranceKey = "path_lesson_${entry.lesson.id}"
                                    PathLessonNodeCardRow(
                                        lesson = entry.lesson,
                                        progress = entry.progress,
                                        isUnlocked = entry.isUnlocked,
                                        isCompleted = entry.isCompleted,
                                        isActive = entry.isActive,
                                        isSpeaking = activeUtteranceKey == utteranceKey,
                                        nodeColumn = col,
                                        hasPrev = hasPrev,
                                        hasNext = hasNext,
                                        topStemHighlighted = topStemHighlighted,
                                        bottomStemHighlighted = bottomStemHighlighted,
                                        onNodeClick = {
                                            if (entry.isUnlocked) onOpenLesson(entry.lesson) else onRequestAdUnlock(entry.lesson)
                                        },
                                        onSpeakClick = if (samplePhrase.isNotBlank()) {
                                            { onSpeakSamplePhrase(samplePhrase, utteranceKey) }
                                        } else {
                                            null
                                        },
                                    )
                                }

                                is PathEntry.QuizCheckpoint -> {
                                    PathQuizCheckpointCardRow(
                                        quiz = entry.quiz,
                                        unitCode = unitCode,
                                        passed = entry.passed,
                                        bestScore = entry.bestScore,
                                        attemptsCount = entry.attemptsCount,
                                        nodeColumn = col,
                                        hasPrev = hasPrev,
                                        topStemHighlighted = topStemHighlighted,
                                        onClick = { onOpenModuleQuiz(entry.quiz) },
                                    )
                                }
                            }

                            if (hasNext) {
                                PathConnectorSegment(
                                    fromColumn = col,
                                    toColumn = if ((idx + 1) % 2 == 0) PathNodeColumn.LEFT else PathNodeColumn.RIGHT,
                                    isHighlighted = bottomStemHighlighted,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun PathNodeColumn.xFraction(): Float = when (this) {
    PathNodeColumn.LEFT -> 0.14f
    PathNodeColumn.RIGHT -> 0.86f
}

private fun DrawScope.drawPathStroke(
    start: Offset,
    end: Offset,
    highlighted: Boolean,
    activeColor: Color,
    mutedColor: Color,
) {
    val path = Path().apply {
        moveTo(start.x, start.y)
        lineTo(end.x, end.y)
    }
    drawPath(
        path = path,
        color = if (highlighted) activeColor else mutedColor,
        style = Stroke(
            width = if (highlighted) 4.dp.toPx() else 2.5.dp.toPx(),
            cap = StrokeCap.Round,
            pathEffect = if (highlighted) null else PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
        ),
    )
}

@Composable
private fun PathConnectorSegment(
    fromColumn: PathNodeColumn,
    toColumn: PathNodeColumn,
    isHighlighted: Boolean,
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val mutedColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp),
    ) {
        val startX = size.width * fromColumn.xFraction()
        val endX = size.width * toColumn.xFraction()
        val path = Path().apply {
            moveTo(startX, 0f)
            cubicTo(
                startX,
                size.height * 0.62f,
                endX,
                size.height * 0.38f,
                endX,
                size.height,
            )
        }
        drawPath(
            path = path,
            color = if (isHighlighted) activeColor else mutedColor,
            style = Stroke(
                width = if (isHighlighted) 4.dp.toPx() else 2.5.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = if (isHighlighted) null else PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
            ),
        )
    }
}

@Composable
private fun PositionedNodeRow(
    nodeColumn: PathNodeColumn,
    hasPrev: Boolean,
    hasNext: Boolean,
    topStemHighlighted: Boolean,
    bottomStemHighlighted: Boolean,
    nodeContent: @Composable () -> Unit,
    cardContent: @Composable (Modifier) -> Unit,
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val mutedColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)

    val rowModifier = Modifier
        .fillMaxWidth()
        .drawBehind {
            val centerX = size.width * nodeColumn.xFraction()
            val midY = size.height * 0.5f
            if (hasPrev) {
                drawPathStroke(
                    start = Offset(centerX, 0f),
                    end = Offset(centerX, midY),
                    highlighted = topStemHighlighted,
                    activeColor = activeColor,
                    mutedColor = mutedColor,
                )
            }
            if (hasNext) {
                drawPathStroke(
                    start = Offset(centerX, midY),
                    end = Offset(centerX, size.height),
                    highlighted = bottomStemHighlighted,
                    activeColor = activeColor,
                    mutedColor = mutedColor,
                )
            }
        }

    when (nodeColumn) {
        PathNodeColumn.LEFT -> {
            Row(
                modifier = rowModifier,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.weight(0.28f), contentAlignment = Alignment.Center) { nodeContent() }
                Spacer(Modifier.width(6.dp))
                cardContent(Modifier.weight(0.72f))
            }
        }

        PathNodeColumn.RIGHT -> {
            Row(
                modifier = rowModifier,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                cardContent(Modifier.weight(0.72f))
                Spacer(Modifier.width(6.dp))
                Box(modifier = Modifier.weight(0.28f), contentAlignment = Alignment.Center) { nodeContent() }
            }
        }
    }
}

@Composable
private fun PathLessonNodeCardRow(
    lesson: Lesson,
    progress: LessonProgressEntity?,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    isActive: Boolean,
    isSpeaking: Boolean,
    nodeColumn: PathNodeColumn,
    hasPrev: Boolean,
    hasNext: Boolean,
    topStemHighlighted: Boolean,
    bottomStemHighlighted: Boolean,
    onNodeClick: () -> Unit,
    onSpeakClick: (() -> Unit)?,
) {
    val extended = LocalBloomExtendedColors.current

    val nodeBg = when {
        isCompleted -> extended.success
        isActive -> MaterialTheme.colorScheme.primary
        isUnlocked -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surface
    }
    val nodeBorder = when {
        isCompleted -> extended.success
        isActive -> MaterialTheme.colorScheme.primary
        isUnlocked -> MaterialTheme.colorScheme.primary
        else -> extended.goldAccent
    }
    val nodeIconColor = when {
        isCompleted || isActive -> Color.White
        isUnlocked -> MaterialTheme.colorScheme.primary
        else -> extended.goldAccent
    }

    PositionedNodeRow(
        nodeColumn = nodeColumn,
        hasPrev = hasPrev,
        hasNext = hasNext,
        topStemHighlighted = topStemHighlighted,
        bottomStemHighlighted = bottomStemHighlighted,
        nodeContent = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(vertical = 4.dp),
            ) {
                if (isActive && !isCompleted) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                    ) {
                        Text(
                            text = "MULAI DI SINI",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                }

                Box(contentAlignment = Alignment.Center) {
                    if (isActive && !isCompleted) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                                .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), CircleShape),
                        )
                    }

                    Surface(
                        onClick = onNodeClick,
                        shape = CircleShape,
                        color = nodeBg,
                        border = BorderStroke(
                            width = if (isUnlocked || isCompleted) 2.5.dp else 2.5.dp,
                            color = nodeBorder,
                        ),
                        shadowElevation = if (isActive && !isCompleted) 4.dp else 1.dp,
                        modifier = Modifier
                            .size(50.dp)
                            .testTag(if (isUnlocked) "lesson_card_${lesson.id}" else "lesson_locked_${lesson.id}"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = when {
                                    isCompleted -> Icons.Rounded.Check
                                    isActive -> Icons.Rounded.PlayArrow
                                    isUnlocked -> Icons.Rounded.Bolt
                                    else -> Icons.Rounded.PlayCircleOutline
                                },
                                contentDescription = if (isUnlocked) lesson.title else "Terkunci: ${lesson.title}",
                                tint = nodeIconColor,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }

                if (isCompleted && (progress?.starsEarned ?: 0) > 0) {
                    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                        repeat(progress?.starsEarned ?: 0) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = extended.goldAccent,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                    }
                }
            }
        },
        cardContent = { cardModifier ->
            if (isActive && !isCompleted) {
                // Highlighted Spotlight Card matching the screenshot
                Surface(
                    onClick = onNodeClick,
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                    shadowElevation = 3.dp,
                    modifier = cardModifier,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = "#${lesson.orderInCourse} · ${lesson.durationMinutes} menit · +${lesson.xpReward} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = lesson.title,
                                    fontFamily = OutfitFontFamily,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            if (onSpeakClick != null) {
                                InlineTtsButton(
                                    isSpeaking = isSpeaking,
                                    onClick = onSpeakClick,
                                    testTag = "path_tts_${lesson.id}",
                                )
                            }
                        }

                        Text(
                            text = lesson.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )

                        Button(
                            onClick = onNodeClick,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Mulai Belajar",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            } else {
                // Sleek Pill Card for Completed / Unlocked / Ad-Locked Nodes
                Surface(
                    onClick = onNodeClick,
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(
                        width = 1.dp,
                        color = when {
                            isCompleted -> extended.success.copy(alpha = 0.45f)
                            !isUnlocked -> extended.goldAccent.copy(alpha = 0.45f)
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                        },
                    ),
                    modifier = cardModifier,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = when {
                                    isCompleted -> "#${lesson.orderInCourse} · Selesai"
                                    isUnlocked -> "#${lesson.orderInCourse} · Akses Cepat"
                                    else -> "#${lesson.orderInCourse} · Tonton Iklan"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isCompleted -> extended.success
                                    isUnlocked -> MaterialTheme.colorScheme.primary
                                    else -> extended.goldAccent
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "+${lesson.xpReward} XP",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = extended.goldAccent,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = lesson.title,
                                fontFamily = OutfitFontFamily,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )

                            if (isUnlocked && onSpeakClick != null) {
                                Spacer(Modifier.width(6.dp))
                                InlineTtsButton(
                                    isSpeaking = isSpeaking,
                                    onClick = onSpeakClick,
                                    testTag = "path_tts_${lesson.id}",
                                )
                            }
                        }

                        if (!isUnlocked) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = extended.goldAccent,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "Ketuk untuk buka via iklan",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extended.onGoldContainer,
                                )
                            }
                        } else if (isCompleted) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Replay,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "Ulangi (${progress?.bestScorePercent ?: 100}%)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun InlineTtsButton(
    isSpeaking: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Box(
        modifier = Modifier.minimumInteractiveComponentSize(),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = if (isSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier
                .size(36.dp)
                .testTag(testTag),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Putar pengucapan contoh pelajaran",
                    tint = if (isSpeaking) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}

@Composable
private fun PathQuizCheckpointCardRow(
    quiz: ModuleQuiz,
    unitCode: String,
    passed: Boolean,
    bestScore: Int?,
    attemptsCount: Int,
    nodeColumn: PathNodeColumn,
    hasPrev: Boolean,
    topStemHighlighted: Boolean,
    onClick: () -> Unit,
) {
    val extended = LocalBloomExtendedColors.current

    PositionedNodeRow(
        nodeColumn = nodeColumn,
        hasPrev = hasPrev,
        hasNext = false,
        topStemHighlighted = topStemHighlighted,
        bottomStemHighlighted = false,
        nodeContent = {
            Surface(
                onClick = onClick,
                shape = CircleShape,
                color = if (passed) extended.success else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(
                    width = 2.dp,
                    color = if (passed) extended.success else MaterialTheme.colorScheme.outline,
                ),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .size(50.dp)
                    .testTag("module_quiz_card_${quiz.id}"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (passed) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                        contentDescription = quiz.title,
                        tint = if (passed) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
        },
        cardContent = { cardModifier ->
            Surface(
                onClick = onClick,
                shape = RoundedCornerShape(20.dp),
                color = if (passed) extended.successContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (passed) extended.success.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                ),
                modifier = cardModifier,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = extended.goldAccent,
                        modifier = Modifier.size(22.dp),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = if (passed) {
                                "Peti Unit $unitCode · Lulus ${bestScore ?: 100}%"
                            } else {
                                "Peti Unit $unitCode · +${quiz.xpBonus} XP"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (passed) extended.success else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = quiz.title,
                            fontFamily = OutfitFontFamily,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (attemptsCount > 0) "${quiz.questions.size} soal · Ketuk ulangi" else "${quiz.questions.size} soal evaluasi unit",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        },
    )
}
