package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AchievementItem
import com.example.model.CelebrationChimeStyle
import com.example.model.CurriculumCatalog
import com.example.model.ModuleQuizCatalog
import com.example.model.TtsSpeedMode
import com.example.model.VoicePitchStyle
import com.example.service.StorageMaintenanceManager
import com.example.service.StorageUsageSnapshot
import com.example.ui.LingoBloomUiState
import com.example.ui.components.AboutAppSheetContent
import com.example.ui.components.AchievementsSectionCard
import com.example.ui.components.BloomHeroCard
import com.example.ui.components.BloomHeroMascotAvatar
import com.example.ui.components.BloomHeroPillTag
import com.example.ui.components.GraduationCertificateCard
import com.example.ui.components.LingoBloomBrandBar
import com.example.ui.components.StreakCalendarSection
import com.example.ui.components.VocabularyMasteryStatsCard
import com.example.ui.theme.OutfitFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class ProfileSheetType {
    BACKUP,
    PREFERENCES,
    CERTIFICATE,
    ABOUT,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    state: LingoBloomUiState,
    storageUsage: StorageUsageSnapshot = StorageUsageSnapshot(),
    onRefreshStorageUsage: () -> Unit = {},
    onCleanTemporaryCache: () -> Unit = {},
    onQuickPracticeClick: () -> Unit,
    onEditUsername: () -> Unit,
    onSaveUsernameInline: (String) -> Unit,
    onSavePreferences: (
        username: String,
        learningGoalNote: String,
        dailyGoalMinutes: Int,
        ttsSpeedModeId: String,
        darkModeEnabled: Boolean,
        soundEffectsEnabled: Boolean,
        voicePitchStyleId: String,
        celebrationChimeStyleId: String,
        autoPlayCompletionVoice: Boolean,
    ) -> Unit,
    onPreviewCelebrationSound: (
        voicePitchStyleId: String,
        celebrationChimeStyleId: String,
        ttsSpeedModeId: String,
    ) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleSoundEffects: (Boolean) -> Unit,
    onResetProgress: () -> Unit,
    onPrepareExportJson: ((String) -> Unit) -> Unit,
    onRestoreFromJson: (String) -> Unit,
    onRefreshJsonPreview: () -> Unit,
    onSaveCertificateName: (String) -> Unit,
    onNotifyMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    var activeSheet by remember { mutableStateOf<ProfileSheetType?>(null) }
    var pendingJsonToSave by remember { mutableStateOf<String?>(null) }
    var showPasteRestoreDialog by remember { mutableStateOf(false) }
    var showJsonPreviewDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var pasteJsonText by remember { mutableStateOf("") }

    var usernameInput by remember(state.profile.username) { mutableStateOf(state.profile.username) }
    var goalNoteInput by remember(state.profile.learningGoalNote) { mutableStateOf(state.profile.learningGoalNote) }
    var selectedDailyGoal by remember(state.profile.dailyGoalMinutes) { mutableIntStateOf(state.profile.dailyGoalMinutes) }
    var selectedSpeedId by remember(state.profile.ttsSpeedModeId) { mutableStateOf(state.profile.ttsSpeedModeId) }
    var selectedPitchId by remember(state.profile.voicePitchStyleId) { mutableStateOf(state.profile.voicePitchStyleId) }
    var selectedChimeId by remember(state.profile.celebrationChimeStyleId) { mutableStateOf(state.profile.celebrationChimeStyleId) }
    var autoPlayVoice by remember(state.profile.autoPlayCompletionVoice) { mutableStateOf(state.profile.autoPlayCompletionVoice) }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        val jsonPayload = pendingJsonToSave
        pendingJsonToSave = null
        if (uri != null && jsonPayload != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(jsonPayload.toByteArray(Charsets.UTF_8))
                } ?: error("Tidak dapat membuka file tujuan")
            }.onSuccess {
                onNotifyMessage("Aktivitas berhasil diekspor ke file JSON!")
            }.onFailure {
                onNotifyMessage("Gagal menyimpan file JSON.")
            }
        }
    }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                    it.readText()
                } ?: error("Tidak dapat membaca file")
            }.onSuccess { raw ->
                onRestoreFromJson(raw)
            }.onFailure {
                onNotifyMessage("Gagal membaca file JSON yang dipilih.")
            }
        }
    }

    val courseLessonsCompleted = state.lessons.count { state.lessonProgress[it.id]?.isCompleted == true }
    val totalStoriesCompleted = state.stories.count { state.storyProgress[it.id]?.isCompleted == true }
    val allCourseCards = remember(state.selectedCourse.id) {
        CurriculumCatalog.flashcardsForCourse(state.selectedCourse.id)
    }
    val totalMasteredCards = allCourseCards.count { (state.flashcardProgress[it.id]?.masteryLevel ?: 0) >= 1 }
    val allCourseQuizzes = remember(state.selectedCourse.id) {
        ModuleQuizCatalog.quizzesForCourse(state.selectedCourse.id)
    }
    val passedQuizzes = allCourseQuizzes.count { state.moduleQuizResults[it.id]?.isPassed == true }
    val averageLessonScore = remember(state.lessons, state.lessonProgress) {
        val completedScores = state.lessons.mapNotNull { lesson ->
            state.lessonProgress[lesson.id]?.takeIf { it.isCompleted }?.bestScorePercent
        }
        if (completedScores.isNotEmpty()) completedScores.sum() / completedScores.size else 0
    }

    val achievements = remember(
        state.profile,
        courseLessonsCompleted,
        totalStoriesCompleted,
        totalMasteredCards,
        passedQuizzes,
    ) {
        listOf(
            AchievementItem(
                id = "ach_first_step",
                category = "Peta Belajar · Lencana 1",
                title = "Langkah Pertama",
                description = "Selesaikan 1 pelajaran pertama di peta jalur belajar.",
                current = courseLessonsCompleted,
                target = 1,
            ),
            AchievementItem(
                id = "ach_streak_3",
                category = "Streak & Kebiasaan",
                title = "Konsisten 3 Hari",
                description = "Pertahankan streak belajar harian selama 3 hari berturut-turut.",
                current = state.profile.streakDays,
                target = 3,
            ),
            AchievementItem(
                id = "ach_xp_250",
                category = "Pengalaman XP",
                title = "Percikan 250 XP",
                description = "Kumpulkan total 250 XP dari pelajaran, cerita, dan kuis.",
                current = state.profile.xp,
                target = 250,
            ),
            AchievementItem(
                id = "ach_story_reader",
                category = "Cerita Mini",
                title = "Pembaca Cerita Mini",
                description = "Tamatkan 2 cerita mini beserta kuis pemahamannya.",
                current = totalStoriesCompleted,
                target = 2,
            ),
            AchievementItem(
                id = "ach_vocab_master",
                category = "Kamus & Ulasan",
                title = "Penguasa Kosakata",
                description = "Tandai 5 kosakata sebagai sudah dikuasai.",
                current = totalMasteredCards,
                target = 5,
            ),
            AchievementItem(
                id = "ach_quiz_champ",
                category = "Kuis Akhir Modul",
                title = "Penakluk Kuis Modul",
                description = "Lulus minimal 1 kuis pilihan ganda akhir modul.",
                current = passedQuizzes,
                target = 1,
            ),
            AchievementItem(
                id = "ach_coins",
                category = "Ekonomi Virtual",
                title = "Tabungan Koin",
                description = "Kumpulkan saldo 50 Koin dari pelajaran dan bonus.",
                current = state.profile.coins,
                target = 50,
            ),
            AchievementItem(
                id = "ach_ad_unlock",
                category = "Eksplorasi Materi",
                title = "Pembuka Materi Lanjutan",
                description = "Buka minimal 1 pelajaran atau cerita lewat tontonan iklan.",
                current = state.profile.adsWatchedCount,
                target = 1,
            ),
        )
    }
    val unlockedAchievementsCount = achievements.count { it.isUnlocked }
    val userLevel = (state.profile.xp / 100) + 1
    val xpInLevel = state.profile.xp % 100

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LingoBloomBrandBar(
            onQuickPracticeClick = onQuickPracticeClick,
            profile = state.profile,
            onEditUsernameClick = onEditUsername,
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
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Profile Hero Card (matches Profil Versi Baru)
                item {
                    BloomHeroCard(
                        cornerRadius = 24.dp,
                        modifier = Modifier.testTag("profile_hero_card"),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val displayUsername = state.profile.username.ifBlank { "Pembelajar" }
                            BloomHeroMascotAvatar(
                                contentDescription = "Avatar $displayUsername",
                                size = 64.dp,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                BloomHeroPillTag(
                                    text = "LEVEL $userLevel · @${displayUsername.uppercase()}",
                                )
                                Text(
                                    text = displayUsername,
                                    fontFamily = OutfitFontFamily,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "Lv.$userLevel · ${state.profile.learningGoalNote}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${state.profile.xp} XP",
                                    fontFamily = OutfitFontFamily,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                                Text(
                                    text = "$xpInLevel/100 Lv.${userLevel + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            HeroTranslucentStatTile(
                                value = "$courseLessonsCompleted/${state.lessons.size}",
                                label = "Kursus",
                                modifier = Modifier.weight(1f),
                            )
                            HeroTranslucentStatTile(
                                value = "$totalStoriesCompleted/${state.stories.size}",
                                label = "Cerita",
                                modifier = Modifier.weight(1f),
                            )
                            HeroTranslucentStatTile(
                                value = "${state.profile.streakDays}h",
                                label = "Streak",
                                modifier = Modifier.weight(1f),
                            )
                            HeroTranslucentStatTile(
                                value = "$unlockedAchievementsCount/${achievements.size}",
                                label = "Lencana",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Streak Calendar Card
                item {
                    StreakCalendarSection(
                        streakDays = state.profile.streakDays,
                        completedLessons = courseLessonsCompleted,
                    )
                }

                // Vocabulary Mastery Summary Card
                item {
                    VocabularyMasteryStatsCard(
                        flashcards = allCourseCards,
                        flashcardProgress = state.flashcardProgress,
                    )
                }

                // Achievements & Lencana Card
                item {
                    AchievementsSectionCard(achievements = achievements)
                }

                // Dynamic Certificate Preview Card synced with lessons, stories & earned achievements
                item {
                    GraduationCertificateCard(
                        username = state.profile.username,
                        certificateHolderName = state.profile.certificateHolderName,
                        certificateNameChangesUsed = state.profile.certificateNameChangesUsed,
                        certificateIssuedAtMs = state.profile.certificateIssuedAtMs,
                        xp = state.profile.xp,
                        streakDays = state.profile.streakDays,
                        completedLessons = courseLessonsCompleted,
                        totalLessons = state.lessons.size,
                        completedStories = totalStoriesCompleted,
                        totalStories = state.stories.size,
                        masteredFlashcards = totalMasteredCards,
                        totalFlashcards = allCourseCards.size,
                        passedQuizzes = passedQuizzes,
                        totalQuizzes = allCourseQuizzes.size,
                        averageScorePercent = averageLessonScore,
                        courseName = state.selectedCourse.displayName,
                        allowNameEditing = false,
                        onOpenDetailsClick = { activeSheet = ProfileSheetType.CERTIFICATE },
                    )
                }

                // Akun & Sertifikat Action Rows Card
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Akun & Sertifikat",
                                fontFamily = OutfitFontFamily,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )

                            ProfileActionRow(
                                icon = Icons.Rounded.Backup,
                                title = "Backup, Restore & Cache Lokal",
                                onClick = {
                                    onRefreshStorageUsage()
                                    activeSheet = ProfileSheetType.BACKUP
                                },
                                testTag = "open_backup_sheet_btn",
                            )
                            ProfileActionRow(
                                icon = Icons.Rounded.Tune,
                                title = "Pengaturan Belajar & Tampilan",
                                onClick = { activeSheet = ProfileSheetType.PREFERENCES },
                                testTag = "open_preferences_sheet_btn",
                            )
                            ProfileActionRow(
                                icon = Icons.Rounded.Person,
                                title = "Ubah Username (@${state.profile.username})",
                                onClick = onEditUsername,
                                testTag = "profile_edit_username",
                            )
                            ProfileActionRow(
                                icon = Icons.Rounded.WorkspacePremium,
                                title = if (courseLessonsCompleted >= state.lessons.size && totalStoriesCompleted >= state.stories.size && state.lessons.isNotEmpty()) {
                                    "Sertifikat Kelulusan · Terbuka"
                                } else {
                                    "Sertifikat ($courseLessonsCompleted/${state.lessons.size} Belajar · $totalStoriesCompleted/${state.stories.size} Cerita)"
                                },
                                onClick = { activeSheet = ProfileSheetType.CERTIFICATE },
                                testTag = "open_certificate_sheet_btn",
                            )
                            ProfileActionRow(
                                icon = Icons.Rounded.Info,
                                title = "Tentang Aplikasi & Privasi Data",
                                onClick = { activeSheet = ProfileSheetType.ABOUT },
                                testTag = "open_about_sheet_btn",
                            )
                        }
                    }
                }
            }
        }
    }

    // Bottom Sheets for Backup/Restore, Preferences, and Graduation Certificate
    activeSheet?.let { sheet ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { activeSheet = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            when (sheet) {
                ProfileSheetType.BACKUP -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Data Backup & Restore (JSON)",
                            fontFamily = OutfitFontFamily,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Simpan seluruh progres pelajaran, cerita mini, koin, kosakata, kuis, dan pengaturan ke berkas JSON agar dapat dipulihkan kapan saja.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Button(
                            onClick = {
                                onPrepareExportJson { json ->
                                    pendingJsonToSave = json
                                    val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                                    createDocumentLauncher.launch("lingobloom_${state.profile.username}_$stamp.json")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("export_json_file_button"),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Unduh Berkas Backup (.json)", style = MaterialTheme.typography.labelLarge)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onPrepareExportJson { json ->
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("LingoBloom Backup", json))
                                        onNotifyMessage("JSON aktivitas disalin ke clipboard!")
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("copy_json_button"),
                                shape = MaterialTheme.shapes.medium,
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Salin JSON", style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = {
                                    onRefreshJsonPreview()
                                    showJsonPreviewDialog = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("preview_json_button"),
                                shape = MaterialTheme.shapes.medium,
                            ) {
                                Text("Lihat JSON", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    openDocumentLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("restore_json_file_button"),
                                shape = MaterialTheme.shapes.medium,
                            ) {
                                Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Impor Berkas", style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = {
                                    pasteJsonText = ""
                                    showPasteRestoreDialog = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("paste_restore_json_button"),
                                shape = MaterialTheme.shapes.medium,
                            ) {
                                Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Tempel JSON", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("storage_usage_card"),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "Penyimpanan & Cache Sementara",
                                    fontFamily = OutfitFontFamily,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "Database Belajar (Dilindungi)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = StorageMaintenanceManager.formatSizeReadable(storageUsage.userDatabaseBytes),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "Cache Iklan, WebView & Sementara",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = StorageMaintenanceManager.formatSizeReadable(storageUsage.cleanableCacheBytes),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                Text(
                                    text = "Cache dibersihkan otomatis secara berkala (batas 12 MB). Pembersihan tidak pernah menghapus progres belajar, koin, atau sertifikat Anda.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                OutlinedButton(
                                    onClick = onCleanTemporaryCache,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("clear_cache_now_btn"),
                                    shape = MaterialTheme.shapes.medium,
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Bersihkan Cache Sekarang", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }

                ProfileSheetType.PREFERENCES -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Preferensi Belajar & Tampilan",
                            fontFamily = OutfitFontFamily,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedTextField(
                                value = usernameInput,
                                onValueChange = { usernameInput = it.take(24) },
                                label = { Text("Username Aktif") },
                                singleLine = true,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.weight(1f),
                            )
                            Button(
                                onClick = { onSaveUsernameInline(usernameInput) },
                                enabled = usernameInput.isNotBlank(),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("save_username_inline_btn"),
                                shape = MaterialTheme.shapes.medium,
                            ) {
                                Text("Simpan", style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        OutlinedTextField(
                            value = goalNoteInput,
                            onValueChange = { goalNoteInput = it.take(80) },
                            label = { Text("Tujuan Belajar Utama") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Text("Target Belajar Harian", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(
                                Triple(10, "Santai", "10 mnt/hr"),
                                Triple(15, "Reguler", "15 mnt/hr"),
                                Triple(30, "Intensif", "30 mnt/hr"),
                            ).forEach { (mins, title, sub) ->
                                val selected = selectedDailyGoal == mins
                                Surface(
                                    onClick = { selectedDailyGoal = mins },
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
                                    shape = MaterialTheme.shapes.medium,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    ),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                        Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }

                        Text("Kecepatan Pelafalan (TTS)", style = MaterialTheme.typography.labelLarge)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            TtsSpeedMode.entries.chunked(2).forEach { rowModes ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    rowModes.forEach { mode ->
                                        val selected = selectedSpeedId == mode.id
                                        Surface(
                                            onClick = { selectedSpeedId = mode.id },
                                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
                                            shape = MaterialTheme.shapes.medium,
                                            border = BorderStroke(
                                                1.dp,
                                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("tts_speed_${mode.id}"),
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text(
                                                    text = mode.label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                                )
                                                Text(
                                                    text = mode.subtitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Pengaturan Suara & Animasi Perayaan",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        Text("Gaya Nada Suara Bahasa", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            VoicePitchStyle.entries.forEach { pitch ->
                                val selected = selectedPitchId == pitch.id
                                Surface(
                                    onClick = { selectedPitchId = pitch.id },
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
                                    shape = MaterialTheme.shapes.medium,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("voice_pitch_${pitch.id}"),
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = pitch.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = pitch.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }

                        Text("Efek Dentingan Perayaan (Cling)", style = MaterialTheme.typography.labelLarge)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            CelebrationChimeStyle.entries.chunked(2).forEach { rowStyles ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    rowStyles.forEach { chime ->
                                        val selected = selectedChimeId == chime.id
                                        Surface(
                                            onClick = { selectedChimeId = chime.id },
                                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
                                            shape = MaterialTheme.shapes.medium,
                                            border = BorderStroke(
                                                1.dp,
                                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("chime_style_${chime.id}"),
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text(
                                                    text = chime.label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                                )
                                                Text(
                                                    text = chime.subtitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Putar Suara Bahasa Saat Selesai", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    text = if (autoPlayVoice) {
                                        "Otomatis bunyi cling + ucapan ${state.selectedCourse.nativeName}"
                                    } else {
                                        "Hanya efek dentingan atau putar manual"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = autoPlayVoice,
                                onCheckedChange = { autoPlayVoice = it },
                                modifier = Modifier.testTag("autoplay_celebration_voice_switch"),
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                onPreviewCelebrationSound(
                                    selectedPitchId,
                                    selectedChimeId,
                                    selectedSpeedId,
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("preview_celebration_sound_btn"),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Tes Suara (${state.selectedCourse.flagEmoji} ${state.selectedCourse.displayName})",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }

                        Button(
                            onClick = {
                                onSavePreferences(
                                    usernameInput,
                                    goalNoteInput,
                                    selectedDailyGoal,
                                    selectedSpeedId,
                                    state.profile.darkModeEnabled,
                                    state.profile.soundEffectsEnabled,
                                    selectedPitchId,
                                    selectedChimeId,
                                    autoPlayVoice,
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_preferences_btn"),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Text("Simpan Pengaturan Profil & Suara", style = MaterialTheme.typography.labelLarge)
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Mode Gelap", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    text = if (state.profile.darkModeEnabled) "Aktif" else "Nonaktif",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = state.profile.darkModeEnabled,
                                onCheckedChange = onToggleDarkMode,
                                modifier = Modifier.testTag("dark_mode_switch"),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Efek Suara Latihan", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    text = if (state.profile.soundEffectsEnabled) "Aktif" else "Senyap",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = state.profile.soundEffectsEnabled,
                                onCheckedChange = onToggleSoundEffects,
                                modifier = Modifier.testTag("sound_effects_switch"),
                            )
                        }

                        OutlinedButton(
                            onClick = { showResetConfirmDialog = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("reset_progress_btn"),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Atur Ulang Progres Belajar", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                ProfileSheetType.CERTIFICATE -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        GraduationCertificateCard(
                            username = state.profile.username,
                            certificateHolderName = state.profile.certificateHolderName,
                            certificateNameChangesUsed = state.profile.certificateNameChangesUsed,
                            certificateIssuedAtMs = state.profile.certificateIssuedAtMs,
                            xp = state.profile.xp,
                            streakDays = state.profile.streakDays,
                            completedLessons = courseLessonsCompleted,
                            totalLessons = state.lessons.size,
                            completedStories = totalStoriesCompleted,
                            totalStories = state.stories.size,
                            masteredFlashcards = totalMasteredCards,
                            totalFlashcards = allCourseCards.size,
                            passedQuizzes = passedQuizzes,
                            totalQuizzes = allCourseQuizzes.size,
                            averageScorePercent = averageLessonScore,
                            courseName = state.selectedCourse.displayName,
                            allowNameEditing = true,
                            onSaveCertificateName = onSaveCertificateName,
                        )
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "KETENTUAN SERTIFIKAT",
                                    style = MaterialTheme.typography.labelSmall,
                                    letterSpacing = 0.7.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Sertifikat dapat dilihat langsung di aplikasi dengan nama Anda di kolom penerima (hanya lihat, tidak dapat diunduh). Penggantian nama kustom terbuka setelah menuntaskan ${state.lessons.size}/${state.lessons.size} pelajaran dan ${state.stories.size}/${state.stories.size} cerita, dengan batas 1 kali perubahan.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                ProfileSheetType.ABOUT -> {
                    AboutAppSheetContent(
                        onClose = { activeSheet = null },
                    )
                }
            }
        }
    }

    if (showPasteRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showPasteRestoreDialog = false },
            title = { Text("Tempel JSON Cadangan", style = MaterialTheme.typography.titleLarge) },
            text = {
                OutlinedTextField(
                    value = pasteJsonText,
                    onValueChange = { pasteJsonText = it },
                    placeholder = { Text("Tempel isi file JSON LingoBloom di sini...") },
                    minLines = 5,
                    maxLines = 9,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("paste_json_textfield"),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPasteRestoreDialog = false
                        onRestoreFromJson(pasteJsonText)
                    },
                    enabled = pasteJsonText.isNotBlank(),
                    modifier = Modifier.testTag("confirm_paste_restore_button"),
                ) {
                    Text("Restore")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasteRestoreDialog = false }) {
                    Text("Batal")
                }
            },
        )
    }

    if (showJsonPreviewDialog) {
        AlertDialog(
            onDismissRequest = { showJsonPreviewDialog = false },
            title = { Text("Pratinjau JSON Aktivitas", style = MaterialTheme.typography.titleLarge) },
            text = {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                ) {
                    LazyColumn(contentPadding = PaddingValues(12.dp)) {
                        item {
                            Text(
                                text = state.lastExportedJsonPreview ?: "Memuat...",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showJsonPreviewDialog = false }) {
                    Text("Tutup")
                }
            },
        )
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            icon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Atur Ulang Progres?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    text = "XP, streak, dan status pelajaran/cerita yang sudah selesai akan dikembalikan ke awal. Username Anda tetap tersimpan.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirmDialog = false
                        activeSheet = null
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_reset_progress_button"),
                ) {
                    Text("Atur Ulang")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text("Batal")
                }
            },
        )
    }
}

@Composable
private fun HeroTranslucentStatTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.Black.copy(alpha = 0.22f),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                fontFamily = OutfitFontFamily,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ProfileActionRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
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
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
