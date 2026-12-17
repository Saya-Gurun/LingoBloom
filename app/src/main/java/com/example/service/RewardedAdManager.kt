package com.example.service

import android.app.Activity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Abstraction layer for Rewarded Ads used to unlock locked lessons, stories, or bonus coins.
 */
data class RewardedAdConfig(
    val adUnitIdPlaceholder: String = "ca-app-pub-3940256099942544/5224354917", // Google AdMob Test ID
    val previewDurationSeconds: Int = 5,
    val isUsingAdMobSdk: Boolean = true,
)

interface RewardedAdController {
    val config: RewardedAdConfig
    val isSdkAdReady: StateFlow<Boolean>
    fun sponsorTitleForLesson(lessonTitle: String): String
    fun showRewardedAd(
        activity: Activity?,
        onRewardEarned: () -> Unit,
        onDismissedWithoutReward: () -> Unit,
        onUnavailableFallback: () -> Unit,
    )
}

class GoogleAdMobRewardedAdController(
    private val adMobManager: AdMobManager,
    override val config: RewardedAdConfig = RewardedAdConfig(
        adUnitIdPlaceholder = adMobManager.rewardedUnitId,
        previewDurationSeconds = 5,
        isUsingAdMobSdk = true,
    ),
) : RewardedAdController {
    override val isSdkAdReady: StateFlow<Boolean> = adMobManager.isRewardedReady

    override fun sponsorTitleForLesson(lessonTitle: String): String =
        "Tonton Iklan • \"$lessonTitle\""

    override fun showRewardedAd(
        activity: Activity?,
        onRewardEarned: () -> Unit,
        onDismissedWithoutReward: () -> Unit,
        onUnavailableFallback: () -> Unit,
    ) {
        adMobManager.showRewardedAd(
            activity = activity,
            onRewardEarned = onRewardEarned,
            onDismissedWithoutReward = onDismissedWithoutReward,
            onUnavailableFallback = onUnavailableFallback,
        )
    }
}

class AdMobReadyRewardedAdController(
    override val config: RewardedAdConfig = RewardedAdConfig(isUsingAdMobSdk = false),
) : RewardedAdController {
    override val isSdkAdReady: StateFlow<Boolean> = MutableStateFlow(false)

    override fun sponsorTitleForLesson(lessonTitle: String): String =
        "Sponsor Pendidikan • Buka \"$lessonTitle\""

    override fun showRewardedAd(
        activity: Activity?,
        onRewardEarned: () -> Unit,
        onDismissedWithoutReward: () -> Unit,
        onUnavailableFallback: () -> Unit,
    ) {
        onUnavailableFallback()
    }
}
