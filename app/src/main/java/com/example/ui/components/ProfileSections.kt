package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.local.FlashcardProgressEntity
import com.example.model.AchievementItem
import com.example.model.FlashcardCategory
import com.example.model.FlashcardItem
import com.example.ui.theme.LocalBloomExtendedColors
import com.example.ui.theme.OutfitFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun StreakCalendarSection(
    streakDays: Int,
    completedLessons: Int,
    modifier: Modifier = Modifier,
) {
    val extended = LocalBloomExtendedColors.current
    val cal = remember { Calendar.getInstance() }
    val monthLabel = remember(cal) {
        val idLocale = Locale.forLanguageTag("id-ID")
        SimpleDateFormat("MMMM yyyy", idLocale).format(cal.time)
            .replaceFirstChar { it.titlecase(idLocale) }
    }
    val todayLabel = remember(cal) {
        val idLocale = Locale.forLanguageTag("id-ID")
        SimpleDateFormat("EEEE, d MMM", idLocale).format(cal.time)
            .replaceFirstChar { it.titlecase(idLocale) }
    }
    val todayDayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOffset = remember(cal) {
        val first = (cal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, 1) }
        (first.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
    }

    val activeDaysInMonth = remember(todayDayOfMonth, streakDays) {
        if (streakDays <= 0) {
            emptySet()
        } else {
            val start = (todayDayOfMonth - (streakDays - 1)).coerceAtLeast(1)
            (start..todayDayOfMonth).toSet()
        }
    }
    val consistencyPercent = ((activeDaysInMonth.size * 100) / daysInMonth.coerceAtLeast(1)).coerceIn(0, 100)
    var showFullGrid by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Streak Calendar",
                    fontFamily = OutfitFontFamily,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Surface(
                    shape = CircleShape,
                    color = extended.goldContainer,
                ) {
                    Text(
                        text = "Aktif: $streakDays Hari",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = extended.onGoldContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CalendarStatBox("Hari Aktif", "${activeDaysInMonth.size} / $daysInMonth", Modifier.weight(1f))
                CalendarStatBox("Pelajaran", "$completedLessons", Modifier.weight(1f))
                CalendarStatBox("Konsistensi", "$consistencyPercent%", Modifier.weight(1f))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.small)
                    .clickable { showFullGrid = !showFullGrid }
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = monthLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "$todayLabel · $completedLessons selesai",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Icon(
                        imageVector = if (showFullGrid) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (showFullGrid) "Tutup kalender" else "Buka kalender",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            AnimatedVisibility(visible = showFullGrid) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val weekdays = listOf("MIN", "SEN", "SEL", "RAB", "KAM", "JUM", "SAB")
                    Row(modifier = Modifier.fillMaxWidth()) {
                        weekdays.forEach { day ->
                            Text(
                                text = day,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    val totalCells = firstDayOffset + daysInMonth
                    val rows = (totalCells + 6) / 7
                    for (r in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            for (c in 0 until 7) {
                                val cellIndex = r * 7 + c
                                val dayNum = cellIndex - firstDayOffset + 1
                                if (dayNum in 1..daysInMonth) {
                                    val isToday = dayNum == todayDayOfMonth
                                    val isActiveDay = dayNum in activeDaysInMonth
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(32.dp)
                                            .clip(MaterialTheme.shapes.small)
                                            .background(
                                                when {
                                                    isToday -> MaterialTheme.colorScheme.primary
                                                    isActiveDay -> extended.successContainer
                                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                                },
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "$dayNum",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isToday || isActiveDay) FontWeight.Bold else FontWeight.Normal,
                                            color = when {
                                                isToday -> MaterialTheme.colorScheme.onPrimary
                                                isActiveDay -> extended.onSuccessContainer
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f).height(32.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarStatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                fontFamily = OutfitFontFamily,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun VocabularyMasteryStatsCard(
    flashcards: List<FlashcardItem>,
    flashcardProgress: Map<String, FlashcardProgressEntity>,
    modifier: Modifier = Modifier,
) {
    val extended = LocalBloomExtendedColors.current
    val masteredCards = flashcards.count { (flashcardProgress[it.id]?.masteryLevel ?: 0) >= 1 }
    var showAllCategories by remember { mutableStateOf(false) }

    val categoriesWithCards = remember(flashcards) {
        FlashcardCategory.entries
            .filter { it != FlashcardCategory.ALL }
            .mapNotNull { cat ->
                val catCards = flashcards.filter { it.category == cat }
                if (catCards.isNotEmpty()) cat to catCards else null
            }
    }
    val displayedCategories = if (showAllCategories) categoriesWithCards else categoriesWithCards.take(3)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Penguasaan Kosakata",
                    fontFamily = OutfitFontFamily,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Surface(
                    shape = CircleShape,
                    color = extended.successContainer,
                ) {
                    Text(
                        text = "$masteredCards / ${flashcards.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = extended.onSuccessContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                displayedCategories.forEach { (cat, catCards) ->
                    val done = catCards.count { (flashcardProgress[it.id]?.masteryLevel ?: 0) >= 1 }
                    val frac = (done.toFloat() / catCards.size).coerceIn(0f, 1f)
                    val percent = (frac * 100).toInt()
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = cat.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "$done / ${catCards.size} ($percent%)",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (done > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { frac },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeCap = StrokeCap.Round,
                        )
                    }
                }
            }

            if (categoriesWithCards.size > 3) {
                TextButton(
                    onClick = { showAllCategories = !showAllCategories },
                    modifier = Modifier.align(Alignment.End),
                ) {
                    Text(
                        text = if (showAllCategories) "Tampilkan Ringkas" else "Lihat Semua (${categoriesWithCards.size} Kategori)",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
fun AchievementsSectionCard(
    achievements: List<AchievementItem>,
    modifier: Modifier = Modifier,
) {
    val extended = LocalBloomExtendedColors.current
    var filterMode by remember { mutableStateOf("all") }
    val unlockedCount = achievements.count { it.isUnlocked }
    val lockedCount = achievements.size - unlockedCount

    val filtered = remember(achievements, filterMode) {
        when (filterMode) {
            "unlocked" -> achievements.filter { it.isUnlocked }
            "locked" -> achievements.filter { !it.isUnlocked }
            else -> achievements
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Lencana Belajar",
                    fontFamily = OutfitFontFamily,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "$unlockedCount / ${achievements.size} Terbuka",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    "all" to "Semua (${achievements.size})",
                    "unlocked" to "Terbuka ($unlockedCount)",
                    "locked" to "Terkunci ($lockedCount)",
                ).forEach { (key, label) ->
                    val selected = filterMode == key
                    Surface(
                        onClick = { filterMode = key },
                        shape = CircleShape,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("achievement_filter_$key"),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filtered.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = when {
                                        item.id.contains("streak") -> extended.goldContainer
                                        item.isUnlocked -> extended.successContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    modifier = Modifier.size(42.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = when {
                                                item.id.contains("streak") -> Icons.Rounded.LocalFireDepartment
                                                item.isUnlocked -> Icons.Rounded.DirectionsWalk
                                                else -> Icons.Rounded.Lock
                                            },
                                            contentDescription = null,
                                            tint = when {
                                                item.id.contains("streak") -> extended.onGoldContainer
                                                item.isUnlocked -> extended.onSuccessContainer
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(21.dp),
                                        )
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = item.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            Spacer(Modifier.width(8.dp))

                            Surface(
                                shape = CircleShape,
                                color = if (item.isUnlocked) extended.successContainer else MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Text(
                                    text = if (item.isUnlocked) "Terbuka" else "${item.current.coerceAtMost(item.target)}/${item.target}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (item.isUnlocked) extended.onSuccessContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GraduationCertificateCard(
    username: String,
    certificateHolderName: String,
    certificateNameChangesUsed: Int,
    certificateIssuedAtMs: Long,
    xp: Int,
    streakDays: Int,
    completedLessons: Int,
    totalLessons: Int,
    completedStories: Int,
    totalStories: Int,
    masteredFlashcards: Int,
    totalFlashcards: Int,
    passedQuizzes: Int,
    totalQuizzes: Int,
    averageScorePercent: Int,
    courseName: String,
    modifier: Modifier = Modifier,
    allowNameEditing: Boolean = false,
    onSaveCertificateName: ((String) -> Unit)? = null,
    onOpenDetailsClick: (() -> Unit)? = null,
) {
    val extended = LocalBloomExtendedColors.current
    val level = (xp / 100) + 1
    val safeLessonsTotal = totalLessons.coerceAtLeast(1)
    val safeStoriesTotal = totalStories.coerceAtLeast(1)
    val lessonsDone = completedLessons.coerceIn(0, safeLessonsTotal)
    val storiesDone = completedStories.coerceIn(0, safeStoriesTotal)

    val lessonsFraction = (lessonsDone.toFloat() / safeLessonsTotal).coerceIn(0f, 1f)
    val storiesFraction = (storiesDone.toFloat() / safeStoriesTotal).coerceIn(0f, 1f)
    val overallFraction = ((lessonsDone + storiesDone).toFloat() / (safeLessonsTotal + safeStoriesTotal)).coerceIn(0f, 1f)
    val overallPercent = (overallFraction * 100).toInt()

    val remainingLessons = (safeLessonsTotal - lessonsDone).coerceAtLeast(0)
    val remainingStories = (safeStoriesTotal - storiesDone).coerceAtLeast(0)
    val isCertificateUnlocked = totalLessons > 0 && totalStories > 0 && remainingLessons == 0 && remainingStories == 0

    val predicateLabel = when {
        !isCertificateUnlocked -> "Dalam Progres ($overallPercent%)"
        averageScorePercent >= 90 && passedQuizzes >= (totalQuizzes / 2) -> "Lulus Dengan Pujian (Cum Laude)"
        averageScorePercent >= 80 -> "Lulus Sangat Memuaskan"
        else -> "Lulus Kompeten"
    }

    val issuedDateLabel = remember(certificateIssuedAtMs) {
        if (certificateIssuedAtMs > 0L) {
            val idLocale = Locale.forLanguageTag("id-ID")
            SimpleDateFormat("d MMM yyyy", idLocale).format(java.util.Date(certificateIssuedAtMs))
        } else {
            "Belum Terbit"
        }
    }

    var nameInput by remember(certificateHolderName) { mutableStateOf(certificateHolderName) }
    var isEditingExistingName by remember { mutableStateOf(false) }
    var showCertificateDialog by remember { mutableStateOf(false) }
    val resolvedCertificateRecipient = certificateHolderName.ifBlank {
        username.ifBlank { "Pembelajar" }
    }

    val cardBorderColor = if (isCertificateUnlocked) {
        extended.goldAccent
    } else {
        MaterialTheme.colorScheme.outline
    }
    val cardContainerColor = if (isCertificateUnlocked) {
        extended.goldContainer.copy(alpha = 0.28f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = cardContainerColor,
        border = BorderStroke(if (isCertificateUnlocked) 1.5.dp else 1.dp, cardBorderColor.copy(alpha = if (isCertificateUnlocked) 1f else 0.65f)),
        shadowElevation = if (isCertificateUnlocked) 2.dp else 1.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = if (isCertificateUnlocked) Icons.Rounded.Verified else Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = if (isCertificateUnlocked) extended.goldAccent else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Sertifikat Kelulusan ($courseName)",
                        fontFamily = OutfitFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = if (isCertificateUnlocked) extended.goldContainer else MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = if (isCertificateUnlocked) "Terbuka" else "$overallPercent%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isCertificateUnlocked) extended.onGoldContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            // View-only visual certificate with dynamic recipient name
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (isCertificateUnlocked) extended.goldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showCertificateDialog = true }
                    .testTag("certificate_visual_preview"),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    VisualCertificateCanvas(
                        recipientName = resolvedCertificateRecipient,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Hanya lihat di aplikasi (tanpa unduh)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "Ketuk perbesar",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = { showCertificateDialog = true },
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("view_certificate_fullscreen_btn"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Visibility,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Lihat Sertifikat Ukuran Penuh",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            // Certificate Holder & Predicate Box
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "NAMA PENERIMA SERTIFIKAT",
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 0.6.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (isCertificateUnlocked && certificateHolderName.isNotBlank()) {
                            Surface(
                                shape = CircleShape,
                                color = if (certificateNameChangesUsed >= 1) {
                                    MaterialTheme.colorScheme.surfaceVariant
                                } else {
                                    extended.successContainer
                                },
                            ) {
                                Text(
                                    text = if (certificateNameChangesUsed >= 1) "Final (1/1)" else "Sisa 1× Ganti",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (certificateNameChangesUsed >= 1) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        extended.onSuccessContainer
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }

                    val displayedName = when {
                        certificateHolderName.isNotBlank() -> certificateHolderName
                        isCertificateUnlocked -> "Belum Diatur — Masukkan Nama Anda"
                        username.isNotBlank() -> username
                        else -> "Pembelajar"
                    }
                    Text(
                        text = displayedName,
                        fontFamily = OutfitFontFamily,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isCertificateUnlocked && certificateHolderName.isBlank()) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (username.isNotBlank()) "Akun: @$username" else "Akun belum diatur",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = if (isCertificateUnlocked) "Terbit: $issuedDateLabel" else "Menunggu Syarat Selesai",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isCertificateUnlocked) extended.onGoldContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            // Name Input / 1-Time Rename Controls (unlocked only after 100 lessons + all stories)
            if (allowNameEditing && onSaveCertificateName != null) {
                if (!isCertificateUnlocked) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Selesaikan $remainingLessons pelajaran dan $remainingStories cerita lagi untuk membuka kolom pengisian nama sertifikat (dapat diganti maksimal 1×).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else if (certificateHolderName.isBlank()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Masukkan Nama Lengkap untuk Sertifikat",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Nama sertifikat boleh berbeda dari username (@$username). Setelah disimpan, nama hanya dapat diganti 1 kali lagi.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it.take(48) },
                            label = { Text("Nama Penerima di Sertifikat") },
                            placeholder = { Text("Contoh: Budi Pratama, S.Kom") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("certificate_name_input"),
                        )
                        Button(
                            onClick = { onSaveCertificateName(nameInput) },
                            enabled = nameInput.trim().isNotEmpty(),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_certificate_name_btn"),
                        ) {
                            Text("Simpan Nama Sertifikat", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                } else if (certificateNameChangesUsed < 1) {
                    if (!isEditingExistingName) {
                        OutlinedButton(
                            onClick = {
                                nameInput = certificateHolderName
                                isEditingExistingName = true
                            },
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("toggle_edit_certificate_name_btn"),
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Ubah Nama Sertifikat (Sisa 1× Kesempatan)")
                        }
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Perhatian: Ini adalah kesempatan pergantian nama terakhir (1/1). Setelah disimpan, nama sertifikat menjadi permanen.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Medium,
                            )
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it.take(48) },
                                label = { Text("Nama Baru Sertifikat") },
                                singleLine = true,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("certificate_name_input"),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        nameInput = certificateHolderName
                                        isEditingExistingName = false
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                ) {
                                    Text("Batal")
                                }
                                Button(
                                    onClick = {
                                        onSaveCertificateName(nameInput)
                                        isEditingExistingName = false
                                    },
                                    enabled = nameInput.trim().isNotEmpty() && nameInput.trim() != certificateHolderName,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("save_certificate_name_btn"),
                                ) {
                                    Text("Simpan Final")
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Nama sertifikat sudah permanen (batas 1× pergantian nama telah terpakai).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Dynamic Achievement Grid based on real user progress
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "CAPAIAN PEMBELAJARAN ($predicateLabel)",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 0.5.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CertificateMetricTile(
                        label = "Total XP",
                        value = "$xp XP (Lv.$level)",
                        modifier = Modifier.weight(1f),
                    )
                    CertificateMetricTile(
                        label = "Rata-rata Skor",
                        value = if (lessonsDone > 0) "$averageScorePercent%" else "—",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CertificateMetricTile(
                        label = "Kosakata Dikuasai",
                        value = "$masteredFlashcards/$totalFlashcards",
                        modifier = Modifier.weight(1f),
                    )
                    CertificateMetricTile(
                        label = "Kuis Modul & Streak",
                        value = "$passedQuizzes/$totalQuizzes · ${streakDays}h",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Dual Milestone Progress Bars (100 Lessons + 100 Stories)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (remainingLessons == 0 && totalLessons > 0) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = extended.success,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Text(
                            text = "Syarat 1: Selesaikan Belajar ($lessonsDone/$safeLessonsTotal)",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Text(
                        text = "${(lessonsFraction * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (remainingLessons == 0) extended.success else MaterialTheme.colorScheme.primary,
                    )
                }
                LinearProgressIndicator(
                    progress = { lessonsFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape),
                    color = if (remainingLessons == 0) extended.success else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round,
                )

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (remainingStories == 0 && totalStories > 0) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = extended.success,
                                modifier = Modifier.size(16.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Text(
                            text = "Syarat 2: Tugas Cerita ($storiesDone/$safeStoriesTotal)",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Text(
                        text = "${(storiesFraction * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (remainingStories == 0) extended.success else MaterialTheme.colorScheme.primary,
                    )
                }
                LinearProgressIndicator(
                    progress = { storiesFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape),
                    color = if (remainingStories == 0) extended.success else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round,
                )
            }

            if (onOpenDetailsClick != null) {
                Button(
                    onClick = onOpenDetailsClick,
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCertificateUnlocked) extended.goldAccent else MaterialTheme.colorScheme.primary,
                        contentColor = if (isCertificateUnlocked) Color.White else MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("certificate_card_action_btn"),
                ) {
                    Text(
                        text = when {
                            isCertificateUnlocked && certificateHolderName.isBlank() -> "Atur Nama Sertifikat Sekarang"
                            isCertificateUnlocked && certificateNameChangesUsed < 1 -> "Lihat & Ubah Nama Sertifikat"
                            else -> "Lihat Detail Sertifikat"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }

    if (showCertificateDialog) {
        Dialog(
            onDismissRequest = { showCertificateDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .widthIn(max = 720.dp)
                    .testTag("certificate_fullscreen_dialog"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sertifikat LingoBloom ($courseName)",
                                fontFamily = OutfitFontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Penerima: $resolvedCertificateRecipient",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = { showCertificateDialog = false },
                            modifier = Modifier.testTag("close_certificate_dialog_btn"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Tutup sertifikat",
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isCertificateUnlocked) extended.goldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        VisualCertificateCanvas(
                            recipientName = resolvedCertificateRecipient,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    Text(
                        text = if (isCertificateUnlocked) {
                            "Sertifikat resmi terverifikasi di dalam aplikasi (tampilan hanya-baca, tanpa fitur unduh)."
                        } else {
                            "Pratinjau sertifikat Anda (tampilan hanya-baca, tanpa fitur unduh). Selesaikan $safeLessonsTotal/$safeLessonsTotal pelajaran dan $safeStoriesTotal/$safeStoriesTotal cerita untuk membuka status resmi."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Button(
                        onClick = { showCertificateDialog = false },
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Text("Tutup Pratinjau", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun VisualCertificateCanvas(
    recipientName: String,
    modifier: Modifier = Modifier,
) {
    val cleanName = recipientName.ifBlank { "Pembelajar" }
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1264f / 848f),
    ) {
        Image(
            painter = rememberSampledImagePainter(
                resId = R.drawable.cert_lingobloom_template,
                targetWidthDp = maxWidth,
                targetHeightDp = maxHeight,
                preferRgb565 = true,
            ),
            contentDescription = "Sertifikat LingoBloom atas nama $cleanName",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        val nameFontSizeSp = (maxWidth.value * 0.046f).coerceIn(13f, 32f).sp
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = maxWidth * 0.21f)
                .padding(top = maxHeight * 0.486f)
                .height(maxHeight * 0.088f),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Text(
                text = cleanName,
                color = Color(0xFF260F57),
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.SemiBold,
                fontSize = nameFontSizeSp,
                lineHeight = nameFontSizeSp * 1.05f,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("certificate_recipient_name_overlay"),
            )
        }
    }
}

@Composable
private fun CertificateMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                fontFamily = OutfitFontFamily,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

