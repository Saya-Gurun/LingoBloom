package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.ModuleQuiz
import com.example.ui.theme.LocalBloomExtendedColors

@Composable
fun ModuleQuizScreen(
    quiz: ModuleQuiz,
    previousBestScore: Int?,
    onSpeakPhrase: (String) -> Unit,
    onQuizCompleted: (correctCount: Int, totalQuestions: Int) -> Unit,
    onExit: () -> Unit,
    onFinishedExit: () -> Unit = onExit,
) {
    val questions = quiz.questions
    var attemptNonce by remember(quiz.id) { mutableIntStateOf(0) }
    var currentIndex by remember(quiz.id, attemptNonce) { mutableIntStateOf(0) }
    var selectedOptionIndex by remember(quiz.id, attemptNonce, currentIndex) { mutableStateOf<Int?>(null) }
    var isAnswerChecked by remember(quiz.id, attemptNonce, currentIndex) { mutableStateOf(false) }
    var correctCount by remember(quiz.id, attemptNonce) { mutableIntStateOf(0) }
    var isFinished by remember(quiz.id, attemptNonce) { mutableStateOf(false) }
    val questionOutcomes = remember(quiz.id, attemptNonce) { mutableStateListOf<Boolean>() }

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
                val total = questions.size.coerceAtLeast(1)
                val scorePercent = (correctCount * 100) / total
                val passed = scorePercent >= quiz.passingScorePercent
                val xpEarned = when {
                    passed && (previousBestScore == null || previousBestScore < quiz.passingScorePercent) -> quiz.xpBonus
                    passed -> (quiz.xpBonus * 0.35).toInt().coerceAtLeast(10)
                    else -> 10
                }

                Column(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(if (passed) extended.successContainer else extended.goldContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Hasil kuis modul",
                            tint = if (passed) extended.success else extended.goldAccent,
                            modifier = Modifier.size(38.dp),
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = if (passed) "Selamat, Modul Lulus!" else "Kuis Selesai",
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = quiz.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(18.dp))

                    // Score Card
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Skor Akhir", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "$scorePercent%",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (passed) extended.success else extended.goldAccent,
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Jawaban Benar", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "$correctCount / $total",
                                    style = MaterialTheme.typography.headlineMedium,
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Bonus XP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "+$xpEarned XP",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Per-question breakdown
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Ringkasan Jawaban",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            questions.forEachIndexed { idx, q ->
                                val ok = questionOutcomes.getOrElse(idx) { false }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Icon(
                                        imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = if (ok) extended.success else MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "${idx + 1}. ${q.options.getOrElse(q.correctIndex) { "" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(22.dp))
                    Button(
                        onClick = onFinishedExit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("module_quiz_back_button"),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Text("Kembali ke Daftar Modul", style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { attemptNonce += 1 },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("module_quiz_retry_button"),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ulangi Kuis", style = MaterialTheme.typography.labelLarge)
                    }
                }
            } else if (questions.isNotEmpty()) {
                val question = questions[currentIndex]
                val optionLabels = listOf("A", "B", "C", "D")
                val isCurrentCorrect = selectedOptionIndex == question.correctIndex

                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onExit,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("module_quiz_exit_button"),
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Tutup kuis")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = quiz.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                            )
                            Text(
                                text = "Soal ${currentIndex + 1} dari ${questions.size} · Skor sementara: $correctCount benar",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (currentIndex + if (isAnswerChecked) 1 else 0).toFloat() / questions.size.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Butt,
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = question.promptIndonesia,
                            style = MaterialTheme.typography.titleMedium,
                        )

                        if (question.targetPhrase.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    FilledTonalIconButton(
                                        onClick = { onSpeakPhrase(question.targetPhrase) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("module_quiz_tts_button"),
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
                                            .clickable { onSpeakPhrase(question.targetPhrase) }
                                            .padding(vertical = 8.dp, horizontal = 4.dp)
                                            .testTag("module_quiz_audio_prompt_label"),
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Text(
                                            text = "Ketuk untuk mendengarkan",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }

                        // Multiple choice options A / B / C / D
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            question.options.forEachIndexed { idx, option ->
                                val isSelected = selectedOptionIndex == idx
                                val isCorrectOption = idx == question.correctIndex
                                val borderColor = when {
                                    isAnswerChecked && isCorrectOption -> extended.success
                                    isAnswerChecked && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.error
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.outline
                                }
                                val bgColor = when {
                                    isAnswerChecked && isCorrectOption -> extended.successContainer
                                    isAnswerChecked && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.errorContainer
                                    isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    else -> MaterialTheme.colorScheme.surface
                                }

                                Surface(
                                    onClick = { if (!isAnswerChecked) selectedOptionIndex = idx },
                                    shape = MaterialTheme.shapes.small,
                                    color = bgColor,
                                    border = BorderStroke(
                                        width = if (isSelected || (isAnswerChecked && isCorrectOption)) 1.5.dp else 1.dp,
                                        color = borderColor,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("module_quiz_option_$idx"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Surface(
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                            shape = MaterialTheme.shapes.small,
                                            modifier = Modifier.size(28.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = optionLabels.getOrElse(idx) { "${idx + 1}" },
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = isAnswerChecked) {
                        Surface(
                            color = if (isCurrentCorrect) extended.successContainer else MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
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
                                        text = if (isCurrentCorrect) {
                                            "Benar!"
                                        } else {
                                            "Jawaban tepat: ${question.options.getOrElse(question.correctIndex) { "" }}"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = question.explanationIndonesia,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (!isAnswerChecked) {
                                val correct = selectedOptionIndex == question.correctIndex
                                if (correct) correctCount += 1
                                questionOutcomes.add(correct)
                                isAnswerChecked = true
                                if (question.targetPhrase.isNotBlank()) {
                                    onSpeakPhrase(question.targetPhrase)
                                }
                            } else {
                                if (currentIndex + 1 < questions.size) {
                                    currentIndex += 1
                                } else {
                                    onQuizCompleted(correctCount, questions.size)
                                    isFinished = true
                                }
                            }
                        },
                        enabled = selectedOptionIndex != null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAnswerChecked && !isCurrentCorrect) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("module_quiz_action_button"),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            text = when {
                                !isAnswerChecked -> "Periksa Jawaban"
                                currentIndex + 1 < questions.size -> "Soal Berikutnya"
                                else -> "Lihat Skor Akhir"
                            },
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}
