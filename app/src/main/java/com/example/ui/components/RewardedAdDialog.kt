package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.Lesson
import com.example.model.MiniStory
import com.example.service.RewardedAdController
import com.example.service.findActivity
import com.example.ui.theme.LocalBloomExtendedColors
import kotlinx.coroutines.delay

sealed interface AdRewardTarget {
    val rewardKey: String
    val displayTitle: String
    val promptHeadline: String
    val promptDescription: String
    val highlightNote: String
    val claimButtonLabel: String

    data class LessonUnlock(val lesson: Lesson) : AdRewardTarget {
        override val rewardKey: String = "lesson_${lesson.id}"
        override val displayTitle: String = lesson.title
        override val promptHeadline: String = "Buka Pelajaran dengan Iklan"
        override val promptDescription: String =
            "\"${lesson.title}\" masih terkunci. Tonton 1 iklan video singkat untuk membukanya permanen."
        override val highlightNote: String =
            "+${lesson.xpReward} XP tersedia · ${lesson.durationMinutes} menit belajar"
        override val claimButtonLabel: String = "Buka Pelajaran Sekarang"
    }

    data class StoryUnlock(val story: MiniStory) : AdRewardTarget {
        override val rewardKey: String = "story_${story.id}"
        override val displayTitle: String = story.title
        override val promptHeadline: String = "Buka Cerita Gratis via Iklan"
        override val promptDescription: String =
            "Cerita \"${story.title}\" masih terkunci. Tonton 1 iklan video singkat untuk membukanya gratis."
        override val highlightNote: String =
            "+${story.xpReward} XP tersedia · ${story.dialogues.size} dialog interaktif"
        override val claimButtonLabel: String = "Buka Cerita Sekarang"
    }

    data class StoryTranslationUnlock(val story: MiniStory) : AdRewardTarget {
        override val rewardKey: String = "story_translation_${story.id}"
        override val displayTitle: String = "Terjemahan: ${story.title}"
        override val promptHeadline: String = "Lihat Terjemahan Cerita"
        override val promptDescription: String =
            "Tonton 1 iklan video singkat untuk membuka terjemahan Bahasa Indonesia pada cerita \"${story.title}\"."
        override val highlightNote: String =
            "Terjemahan akan terbuka permanen untuk seluruh ${story.dialogues.size} dialog cerita ini"
        override val claimButtonLabel: String = "Buka Terjemahan Sekarang"
    }

    data class BonusCoins(val amount: Int = 25) : AdRewardTarget {
        override val rewardKey: String = "bonus_coins_$amount"
        override val displayTitle: String = "+$amount Koin LingoBloom"
        override val promptHeadline: String = "Klaim +$amount Koin Gratis"
        override val promptDescription: String =
            "Tonton 1 iklan video singkat untuk langsung mendapatkan +$amount Koin ke saldo toko Anda."
        override val highlightNote: String =
            "Gunakan Koin untuk Streak Freeze, Isi Nyawa, atau 2x XP Boost"
        override val claimButtonLabel: String = "Klaim +$amount Koin"
    }
}

@Composable
fun RewardedAdUnlockDialog(
    target: AdRewardTarget,
    adController: RewardedAdController,
    onRewardEarned: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val hostActivity = remember(context) { context.findActivity() }
    var isWatchingAd by remember(target.rewardKey) { mutableStateOf(false) }
    val totalSeconds = adController.config.previewDurationSeconds
    var secondsLeft by remember(target.rewardKey) { mutableIntStateOf(totalSeconds) }
    val isRewardReady = isWatchingAd && secondsLeft == 0

    LaunchedEffect(isWatchingAd, target.rewardKey) {
        if (isWatchingAd) {
            secondsLeft = totalSeconds
            while (secondsLeft > 0) {
                delay(1000L)
                secondsLeft -= 1
            }
        }
    }

    Dialog(
        onDismissRequest = {
            if (!isWatchingAd || isRewardReady) onDismiss()
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = !isWatchingAd || isRewardReady,
            dismissOnClickOutside = !isWatchingAd,
        ),
    ) {
        if (!isWatchingAd) {
            Surface(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .widthIn(max = 420.dp)
                    .fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(LocalBloomExtendedColors.current.goldContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (target is AdRewardTarget.BonusCoins) {
                                Icons.Rounded.MonetizationOn
                            } else {
                                Icons.Rounded.PlayCircleFilled
                            },
                            contentDescription = target.promptHeadline,
                            tint = LocalBloomExtendedColors.current.goldAccent,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = target.promptHeadline,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = target.promptDescription,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = target.highlightNote,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = {
                            adController.showRewardedAd(
                                activity = hostActivity,
                                onRewardEarned = onRewardEarned,
                                onDismissedWithoutReward = onDismiss,
                                onUnavailableFallback = { isWatchingAd = true },
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("start_rewarded_ad_button"),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SlowMotionVideo,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Tonton Iklan",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("cancel_rewarded_ad_button"),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Text("Nanti Saja", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        } else {
            val progress by animateFloatAsState(
                targetValue = (totalSeconds - secondsLeft).toFloat() / totalSeconds.toFloat(),
                label = "ad_progress",
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.onBackground)
                    .padding(24.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.16f),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            text = "Iklan Berhadiah",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }

                    if (isRewardReady) {
                        IconButton(
                            onClick = onRewardEarned,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .testTag("close_completed_ad_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Tutup iklan dan klaim hadiah",
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(44.dp),
                        ) {
                            CircularProgressIndicator(
                                progress = { progress },
                                strokeWidth = 3.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                                trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.25f),
                                modifier = Modifier.size(40.dp),
                            )
                            Text(
                                text = "$secondsLeft",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .widthIn(max = 400.dp)
                        .fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = adController.sponsorTitleForLesson(target.displayTitle),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(12.dp))
                        Icon(
                            imageVector = if (isRewardReady) Icons.Rounded.CheckCircle else Icons.Rounded.LockOpen,
                            contentDescription = null,
                            tint = if (isRewardReady) {
                                LocalBloomExtendedColors.current.success
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(48.dp),
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (isRewardReady) {
                                "Hadiah Siap Diklaim!"
                            } else {
                                "Menayangkan Pratinjau Iklan..."
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (isRewardReady) {
                                "Terima kasih telah menonton. Ketuk tombol di bawah untuk mengklaim hadiah Anda."
                            } else {
                                "Tunggu ${secondsLeft} detik untuk klaim \"${target.displayTitle}\"."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = onRewardEarned,
                            enabled = isRewardReady,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LocalBloomExtendedColors.current.success,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("claim_ad_reward_button"),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Text(
                                text = if (isRewardReady) target.claimButtonLabel else "Tunggu ${secondsLeft} dtk...",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}
