package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.CelebrationChimeStyle
import com.example.model.CelebrationVoicePhrase
import com.example.model.CourseLanguage
import com.example.model.Lesson
import com.example.model.QuestionType
import com.example.model.SavedReviewBuilder
import com.example.model.VoicePitchStyle
import com.example.model.celebrationPhraseFor
import com.example.ui.components.CelebrationConfettiOverlay
import com.example.ui.theme.LocalBloomExtendedColors
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonPlayerScreen(
    lesson: Lesson,
    onSpeakPhrase: (String, Boolean) -> Unit,
    onLessonFinished: (scorePercent: Int) -> Unit,
    onExit: () -> Unit,
    onFinishedExit: () -> Unit = onExit,
    voicePitchStyleId: String = "bright",
    celebrationChimeStyleId: String = "crystal",
    isSoundEffectsEnabled: Boolean = true,
    isCelebrationAudioPlaying: Boolean = false,
    onPlayCelebrationAudio: (CourseLanguage, Boolean) -> Unit = { _, _ -> },
    savedPhraseProgressIds: Set<String> = emptySet(),
    onToggleSavePhrase: (String) -> Unit = {},
) {
    val questions = lesson.questions
    var currentIndex by remember(lesson.id) { mutableIntStateOf(0) }
    var correctCount by remember(lesson.id) { mutableIntStateOf(0) }
    var selectedOption by remember(lesson.id, currentIndex) { mutableStateOf<String?>(null) }
    val selectedWordIndices = remember(lesson.id, currentIndex) { mutableStateListOf<Int>() }
    var isChecked by remember(lesson.id, currentIndex) { mutableStateOf(false) }
    var isCurrentCorrect by remember(lesson.id, currentIndex) { mutableStateOf(false) }
    var isFinished by remember(lesson.id) { mutableStateOf(false) }

    val extended = LocalBloomExtendedColors.current

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (isFinished) {
                val course = remember(lesson.courseId) { CourseLanguage.fromId(lesson.courseId) }
                val celebrationPhrase = remember(course) { celebrationPhraseFor(course) }
                val chimeStyle = remember(celebrationChimeStyleId) { CelebrationChimeStyle.fromId(celebrationChimeStyleId) }
                val pitchStyle = remember(voicePitchStyleId) { VoicePitchStyle.fromId(voicePitchStyleId) }
                var burstCounter by remember(lesson.id) { mutableIntStateOf(1) }
                var isBurstActive by remember(lesson.id) { mutableStateOf(true) }

                LaunchedEffect(lesson.id) {
                    onPlayCelebrationAudio(course, false)
                }
                LaunchedEffect(burstCounter) {
                    isBurstActive = true
                    delay(3400L)
                    isBurstActive = false
                }

                val isPerfectScore = questions.isNotEmpty() && correctCount == questions.size
                val scorePercent = if (questions.isNotEmpty()) {
                    (correctCount * 100) / questions.size
                } else 100
                val stars = when {
                    scorePercent >= 90 -> 3
                    scorePercent >= 70 -> 2
                    else -> 1
                }
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(extended.successContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "Pelajaran selesai",
                                tint = extended.success,
                                modifier = Modifier.size(38.dp),
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = if (isPerfectScore) "Sempurna! Pelajaran Selesai!" else "Pelajaran Selesai!",
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(3) { idx ->
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = if (idx < stars) extended.goldAccent else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                        }
                        if (isPerfectScore) {
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                color = extended.goldContainer,
                                shape = MaterialTheme.shapes.small,
                                border = BorderStroke(1.dp, extended.goldAccent.copy(alpha = 0.55f)),
                                modifier = Modifier.testTag("perfect_score_badge"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = extended.goldAccent,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "Semua Soal Benar (${questions.size}/${questions.size})",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = extended.onGoldContainer,
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(16.dp))

                        CelebrationSoundAnimationCard(
                            phrase = celebrationPhrase,
                            chimeStyle = chimeStyle,
                            pitchStyle = pitchStyle,
                            isSoundEffectsEnabled = isSoundEffectsEnabled,
                            isAnimating = isBurstActive || isCelebrationAudioPlaying,
                            replayButtonLabel = if (isPerfectScore) {
                                "Putar Ulang Konfeti & Efek Cling"
                            } else {
                                "Putar Ulang Suara & Efek Cling"
                            },
                            onReplayClick = {
                                burstCounter += 1
                                onPlayCelebrationAudio(course, true)
                            },
                        )

                        Spacer(Modifier.height(14.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.large,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Akurasi", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("$scorePercent%", style = MaterialTheme.typography.titleLarge, color = extended.success)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("XP Diraih", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    val xp = if (scorePercent >= 80) lesson.xpReward else (lesson.xpReward * 0.7).toInt()
                                    Text("+$xp XP", style = MaterialTheme.typography.titleLarge, color = extended.goldAccent)
                                }
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                        Button(
                            onClick = onFinishedExit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("lesson_done_button"),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Text("Kembali ke Beranda", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    if (isPerfectScore) {
                        CelebrationConfettiOverlay(
                            triggerKey = burstCounter,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("lesson_confetti_overlay"),
                        )
                    }
                }
            } else if (questions.isNotEmpty()) {
                val question = questions[currentIndex]
                val assembledSentence = selectedWordIndices
                    .mapNotNull { idx -> question.wordBank.getOrNull(idx) }
                    .joinToString(" ")
                val canCheck = when (question.type) {
                    QuestionType.WORD_BUILDER -> selectedWordIndices.isNotEmpty()
                    else -> selectedOption != null
                }

                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    // Header Progress Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onExit,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("lesson_exit_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Keluar dari pelajaran",
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (currentIndex + if (isChecked) 1 else 0).toFloat() / questions.size.toFloat() },
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeCap = StrokeCap.Butt,
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "${currentIndex + 1}/${questions.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 12.dp),
                    ) {
                        Text(
                            text = question.promptIndonesia,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(Modifier.height(12.dp))

                        // Target Phrase Strip with Left Rule & TTS audio
                        if (question.type != QuestionType.WORD_BUILDER) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.small)
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(40.dp)
                                        .background(MaterialTheme.colorScheme.primary),
                                )
                                Spacer(Modifier.width(12.dp))
                                FilledTonalIconButton(
                                    onClick = { onSpeakPhrase(question.targetPhrase, false) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("lesson_tts_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = "Dengar pelafalan",
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(MaterialTheme.shapes.small)
                                        .clickable { onSpeakPhrase(question.targetPhrase, false) }
                                        .padding(vertical = 8.dp, horizontal = 4.dp)
                                        .testTag("lesson_audio_prompt_label"),
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = "Ketuk untuk mendengarkan",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                val phraseProgressId = SavedReviewBuilder.lessonPhraseProgressId(question.id)
                                val isPhraseSaved = phraseProgressId in savedPhraseProgressIds
                                IconButton(
                                    onClick = { onToggleSavePhrase(phraseProgressId) },
                                    modifier = Modifier.testTag("lesson_save_phrase_button"),
                                ) {
                                    Icon(
                                        imageVector = if (isPhraseSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = if (isPhraseSaved) "Hapus dari kata tersimpan" else "Simpan frasa ke flashcard",
                                        tint = if (isPhraseSaved) extended.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                        }

                        // Question Body
                        if (question.type == QuestionType.WORD_BUILDER) {
                            // Answer Drop Zone
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp),
                            ) {
                                if (selectedWordIndices.isEmpty()) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "Ketuk kata-kata di bawah untuk menyusun kalimat",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                } else {
                                    FlowRow(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        selectedWordIndices.forEachIndexed { pos, bankIdx ->
                                            val word = question.wordBank[bankIdx]
                                            Surface(
                                                onClick = {
                                                    if (!isChecked) selectedWordIndices.removeAt(pos)
                                                },
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = MaterialTheme.shapes.small,
                                            ) {
                                                Text(
                                                    text = word,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                question.wordBank.forEachIndexed { idx, word ->
                                    val used = selectedWordIndices.contains(idx)
                                    OutlinedButton(
                                        onClick = {
                                            if (!isChecked && !used) {
                                                selectedWordIndices.add(idx)
                                            }
                                        },
                                        enabled = !used && !isChecked,
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.testTag("word_tile_$idx"),
                                    ) {
                                        Text(word, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                question.options.forEachIndexed { idx, option ->
                                    val isSelected = selectedOption == option
                                    val isCorrectOption = option == question.correctAnswer
                                    val borderColor = when {
                                        isChecked && isCorrectOption -> extended.success
                                        isChecked && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.error
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.outline
                                    }
                                    val bgColor = when {
                                        isChecked && isCorrectOption -> extended.successContainer
                                        isChecked && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.errorContainer
                                        isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                        else -> MaterialTheme.colorScheme.surface
                                    }
                                    Surface(
                                        onClick = { if (!isChecked) selectedOption = option },
                                        shape = MaterialTheme.shapes.small,
                                        color = bgColor,
                                        border = BorderStroke(if (isSelected || (isChecked && isCorrectOption)) 1.5.dp else 1.dp, borderColor),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("quiz_option_$idx"),
                                    ) {
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Feedback Banner
                    AnimatedVisibility(visible = isChecked) {
                        Surface(
                            color = if (isCurrentCorrect) extended.successContainer else MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    imageVector = if (isCurrentCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (isCurrentCorrect) extended.success else MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (isCurrentCorrect) "Tepat sekali!" else "Jawaban benar: ${question.correctAnswer}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isCurrentCorrect) extended.onSuccessContainer else MaterialTheme.colorScheme.onErrorContainer,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = question.grammarTip,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }

                    // Bottom Action Button
                    Button(
                        onClick = {
                            if (!isChecked) {
                                val answer = if (question.type == QuestionType.WORD_BUILDER) {
                                    assembledSentence
                                } else {
                                    selectedOption.orEmpty()
                                }
                                val correct = answer.equals(question.correctAnswer, ignoreCase = true)
                                isCurrentCorrect = correct
                                if (correct) correctCount += 1
                                isChecked = true
                                onSpeakPhrase(question.targetPhrase, false)
                            } else {
                                if (currentIndex + 1 < questions.size) {
                                    currentIndex += 1
                                } else {
                                    val finalScore = (correctCount * 100) / questions.size
                                    onLessonFinished(finalScore)
                                    isFinished = true
                                }
                            }
                        },
                        enabled = canCheck,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isChecked && !isCurrentCorrect) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .windowInsetsPadding(WindowInsets(0, 0, 0, 0))
                            .testTag("lesson_primary_action_button"),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            text = when {
                                !isChecked -> "Periksa Jawaban"
                                currentIndex + 1 < questions.size -> "Soal Berikutnya"
                                else -> "Selesaikan Pelajaran"
                            },
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CelebrationSoundAnimationCard(
    phrase: CelebrationVoicePhrase,
    chimeStyle: CelebrationChimeStyle,
    pitchStyle: VoicePitchStyle,
    isSoundEffectsEnabled: Boolean,
    isAnimating: Boolean,
    replayButtonLabel: String = "Putar Ulang Suara & Efek Cling",
    onReplayClick: () -> Unit,
) {
    val extended = LocalBloomExtendedColors.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val goldColor = extended.goldAccent
    val successColor = extended.success

    val wavePhase: Float
    val barCycle: Float
    val sparklePulse: Float
    if (isAnimating) {
        val transition = rememberInfiniteTransition(label = "cling_celebration")
        wavePhase = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "wave_ring",
        ).value
        barCycle = transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "eq_cycle",
        ).value
        sparklePulse = transition.animateFloat(
            initialValue = 0.55f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "sparkle_pulse",
        ).value
    } else {
        wavePhase = 0f
        barCycle = 0f
        sparklePulse = 0.65f
    }

    Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("celebration_sound_animation_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(phrase.courseLanguage.flagEmoji, style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = phrase.badgeTitle,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryColor,
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.small,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = goldColor,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = if (!isSoundEffectsEnabled || chimeStyle == CelebrationChimeStyle.SILENT) {
                                "Mode Senyap"
                            } else {
                                "${chimeStyle.label} · ${pitchStyle.label}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Concentric sound wave + cling sparkle Canvas around central note badge
            Box(
                modifier = Modifier.size(104.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxRadius = size.minDimension * 0.48f

                    if (isAnimating) {
                        repeat(2) { ringIndex ->
                            val phase = (wavePhase + ringIndex * 0.5f) % 1f
                            val radius = maxRadius * (0.45f + phase * 0.55f)
                            val alpha = (1f - phase) * 0.45f
                            drawCircle(
                                color = primaryColor.copy(alpha = alpha),
                                radius = radius,
                                center = center,
                                style = Stroke(width = 3.dp.toPx()),
                            )
                        }
                    } else {
                        drawCircle(
                            color = primaryColor.copy(alpha = 0.16f),
                            radius = maxRadius * 0.78f,
                            center = center,
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    }

                    // Four twinkling sparkle stars ("cling" effect)
                    val sparkleAngles = listOf(0.55, 2.35, 3.85, 5.45)
                    sparkleAngles.forEachIndexed { idx, angle ->
                        val dist = maxRadius * if (idx % 2 == 0) 0.86f else 0.74f
                        val cx = center.x + (cos(angle) * dist).toFloat()
                        val cy = center.y + (sin(angle) * dist).toFloat()
                        val starR = (if (isAnimating) 5.5f * sparklePulse else 3.5f).dp.toPx()
                        val starColor = if (idx % 2 == 0) goldColor else successColor
                        drawSparkleStar(
                            center = Offset(cx, cy),
                            radius = starR,
                            color = starColor.copy(alpha = if (isAnimating) 0.92f else 0.55f),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(primaryColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isAnimating) Icons.Rounded.MusicNote else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Animasi suara perayaan",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }

            // Bouncing audio equalizer bars
            Row(
                modifier = Modifier.height(22.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val baseWeights = listOf(0.45f, 0.78f, 1.0f, 0.65f, 0.92f, 0.72f, 0.48f)
                baseWeights.forEachIndexed { idx, weight ->
                    val dynamicFraction = if (isAnimating) {
                        val wave = (sin(barCycle + idx * 0.85f) + 1f) / 2f
                        (0.28f + wave * 0.72f * weight).coerceIn(0.24f, 1f)
                    } else {
                        0.28f * weight + 0.14f
                    }
                    Box(
                        modifier = Modifier
                            .width(5.dp)
                            .height((20f * dynamicFraction).dp)
                            .clip(CircleShape)
                            .background(if (idx % 2 == 0) primaryColor else goldColor),
                    )
                }
            }

            Text(
                text = phrase.nativePhrase,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "${phrase.phonetic} • \"${phrase.translationIndonesia}\"",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            OutlinedButton(
                onClick = onReplayClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("replay_celebration_sound_button"),
                shape = MaterialTheme.shapes.medium,
            ) {
                Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(replayButtonLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSparkleStar(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val inner = radius * 0.34f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path = path, color = color)
}

