package com.example.service

import android.app.Activity
import android.app.Application
import android.content.ComponentCallbacks2
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.os.Bundle
import android.util.Log
import com.example.R
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "LingoBloomAdMob"
private const val APP_OPEN_EXPIRY_MS = 4L * 60L * 60L * 1000L
private const val AD_CACHE_EXPIRY_MS = 60L * 60L * 1000L
private const val AD_FAILED_RETRY_COOLDOWN_MS = 120_000L
private const val INTERSTITIAL_COOLDOWN_MS = 45_000L
private const val COLD_START_OPEN_AD_WINDOW_MS = 8_000L

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Pusat manajemen iklan Google AdMob untuk tiga format utama:
 * 1. App Open Ads (`AppOpenAd`) - tampil saat membuka aplikasi atau kembali dari latar belakang.
 * 2. Interstitial Ads (`InterstitialAd`) - tampil pada jeda alami setelah selesai unit/kuis.
 * 3. Rewarded Ads (`RewardedAd`) - tampil ketika pengguna memilih menonton iklan demi membuka materi/koin.
 *
 * Dioptimalkan untuk mencegah penumpukan cache WebView/AdMob berlebih:
 * - Tidak memuat ulang agresif secara bersamaan saat gagal (retry cooldown).
 * - Kedaluwarsa otomatis referensi iklan lama + trim saat memori rendah/latar belakang.
 */
class AdMobManager(
    private val application: Application,
    private val onAppEnteredBackground: (() -> Unit)? = null,
) : Application.ActivityLifecycleCallbacks {

    val appOpenUnitId: String = application.getString(R.string.admob_app_open_unit_id).trim()
    val interstitialUnitId: String = application.getString(R.string.admob_interstitial_unit_id).trim()
    val rewardedUnitId: String = application.getString(R.string.admob_rewarded_unit_id).trim()

    private val isRobolectricTest: Boolean =
        Build.FINGERPRINT.equals("robolectric", ignoreCase = true)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var isInitialized: Boolean = false

    private var appOpenAd: AppOpenAd? = null
    private var appOpenLoadTimeMs: Long = 0L
    private var isLoadingAppOpen: Boolean = false
    private var lastAppOpenFailureMs: Long = 0L

    private var interstitialAd: InterstitialAd? = null
    private var interstitialLoadTimeMs: Long = 0L
    private var isLoadingInterstitial: Boolean = false
    private var lastInterstitialFailureMs: Long = 0L
    private var lastInterstitialShownMs: Long = 0L

    private var rewardedAd: RewardedAd? = null
    private var rewardedLoadTimeMs: Long = 0L
    private var isLoadingRewarded: Boolean = false
    private var lastRewardedFailureMs: Long = 0L

    private var currentActivity: Activity? = null
    private var startedActivityCount: Int = 0
    private var isChangingConfigurations: Boolean = false
    private var isShowingAd: Boolean = false
    private var hasShownColdStartOpenAd: Boolean = false
    private val appCreatedAtMs: Long = System.currentTimeMillis()

    private val _isAppOpenReady = MutableStateFlow(false)
    val isAppOpenReady: StateFlow<Boolean> = _isAppOpenReady.asStateFlow()

    private val _isInterstitialReady = MutableStateFlow(false)
    val isInterstitialReady: StateFlow<Boolean> = _isInterstitialReady.asStateFlow()

    private val _isRewardedReady = MutableStateFlow(false)
    val isRewardedReady: StateFlow<Boolean> = _isRewardedReady.asStateFlow()

    fun initialize() {
        application.registerActivityLifecycleCallbacks(this)
        if (isRobolectricTest || isInitialized) {
            return
        }
        isInitialized = true
        scope.launch {
            runCatching {
                MobileAds.initialize(application) {
                    scope.launch(Dispatchers.Main) {
                        preloadAppOpenAd()
                        // Stagger secondary ad format preloads to avoid heavy parallel WebView cache spikes on cold start
                        delay(2_500L)
                        if (startedActivityCount > 0) {
                            preloadInterstitialAd()
                        }
                    }
                }
            }.onFailure { err ->
                Log.w(TAG, "MobileAds initialization skipped/failed: ${err.message}")
            }
        }
    }

    fun trimMemory(level: Int) {
        if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN && !isShowingAd) {
            rewardedAd = null
            rewardedLoadTimeMs = 0L
            _isRewardedReady.value = false
            if (level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND) {
                interstitialAd = null
                interstitialLoadTimeMs = 0L
                _isInterstitialReady.value = false
                appOpenAd = null
                appOpenLoadTimeMs = 0L
                _isAppOpenReady.value = false
            }
        }
    }

    fun release() {
        application.unregisterActivityLifecycleCallbacks(this)
        appOpenAd = null
        interstitialAd = null
        rewardedAd = null
        _isAppOpenReady.value = false
        _isInterstitialReady.value = false
        _isRewardedReady.value = false
        scope.cancel()
    }

    private fun isAppOpenAdValid(): Boolean {
        appOpenAd ?: return false
        return (System.currentTimeMillis() - appOpenLoadTimeMs) < APP_OPEN_EXPIRY_MS
    }

    private fun isInterstitialAdValid(): Boolean {
        interstitialAd ?: return false
        return (System.currentTimeMillis() - interstitialLoadTimeMs) < AD_CACHE_EXPIRY_MS
    }

    private fun isRewardedAdValid(): Boolean {
        rewardedAd ?: return false
        return (System.currentTimeMillis() - rewardedLoadTimeMs) < AD_CACHE_EXPIRY_MS
    }

    // -------------------------------------------------------------------------
    // App Open Ad
    // -------------------------------------------------------------------------

    fun preloadAppOpenAd() {
        val now = System.currentTimeMillis()
        if (isRobolectricTest || isLoadingAppOpen || isAppOpenAdValid() || appOpenUnitId.isBlank()) return
        if (now - lastAppOpenFailureMs < AD_FAILED_RETRY_COOLDOWN_MS) return

        isLoadingAppOpen = true
        runCatching {
            AppOpenAd.load(
                application,
                appOpenUnitId,
                AdRequest.Builder().build(),
                object : AppOpenAd.AppOpenAdLoadCallback() {
                    override fun onAdLoaded(ad: AppOpenAd) {
                        appOpenAd = ad
                        appOpenLoadTimeMs = System.currentTimeMillis()
                        isLoadingAppOpen = false
                        _isAppOpenReady.value = true

                        val withinColdStartWindow =
                            System.currentTimeMillis() - appCreatedAtMs <= COLD_START_OPEN_AD_WINDOW_MS
                        val active = currentActivity
                        if (!hasShownColdStartOpenAd && withinColdStartWindow && active != null && !isShowingAd) {
                            hasShownColdStartOpenAd = true
                            showAppOpenAdIfAvailable(active)
                        }
                    }

                    override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                        isLoadingAppOpen = false
                        lastAppOpenFailureMs = System.currentTimeMillis()
                        _isAppOpenReady.value = false
                        Log.d(TAG, "AppOpen failed to load: ${loadAdError.message}")
                    }
                },
            )
        }.onFailure {
            isLoadingAppOpen = false
            lastAppOpenFailureMs = System.currentTimeMillis()
            _isAppOpenReady.value = false
        }
    }

    fun showAppOpenAdIfAvailable(
        activity: Activity? = currentActivity,
        onComplete: () -> Unit = {},
    ) {
        if (isRobolectricTest || isShowingAd || activity == null || activity.isFinishing || activity.isDestroyed) {
            onComplete()
            return
        }
        if (!isAppOpenAdValid()) {
            appOpenAd = null
            _isAppOpenReady.value = false
            preloadAppOpenAd()
            onComplete()
            return
        }

        val ad = appOpenAd ?: run {
            onComplete()
            return
        }

        isShowingAd = true
        hasShownColdStartOpenAd = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                appOpenAd = null
                _isAppOpenReady.value = false
                isShowingAd = false
                onComplete()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                appOpenAd = null
                _isAppOpenReady.value = false
                isShowingAd = false
                onComplete()
            }

            override fun onAdShowedFullScreenContent() {
                isShowingAd = true
            }
        }
        runCatching {
            ad.show(activity)
        }.onFailure { err ->
            Log.w(TAG, "Failed to show AppOpenAd: ${err.message}")
            appOpenAd = null
            _isAppOpenReady.value = false
            isShowingAd = false
            onComplete()
        }
    }

    // -------------------------------------------------------------------------
    // Interstitial Ad
    // -------------------------------------------------------------------------

    fun preloadInterstitialAd() {
        val now = System.currentTimeMillis()
        if (isRobolectricTest || isLoadingInterstitial || isInterstitialAdValid() || interstitialUnitId.isBlank()) return
        if (now - lastInterstitialFailureMs < AD_FAILED_RETRY_COOLDOWN_MS) return

        interstitialAd = null
        isLoadingInterstitial = true
        runCatching {
            InterstitialAd.load(
                application,
                interstitialUnitId,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                        interstitialLoadTimeMs = System.currentTimeMillis()
                        isLoadingInterstitial = false
                        _isInterstitialReady.value = true
                    }

                    override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                        interstitialAd = null
                        isLoadingInterstitial = false
                        lastInterstitialFailureMs = System.currentTimeMillis()
                        _isInterstitialReady.value = false
                        Log.d(TAG, "Interstitial failed to load: ${loadAdError.message}")
                    }
                },
            )
        }.onFailure {
            isLoadingInterstitial = false
            lastInterstitialFailureMs = System.currentTimeMillis()
            _isInterstitialReady.value = false
        }
    }

    fun showInterstitialIfReady(
        activity: Activity? = currentActivity,
        bypassCooldown: Boolean = false,
        onComplete: () -> Unit = {},
    ) {
        if (isRobolectricTest || isShowingAd || activity == null || activity.isFinishing || activity.isDestroyed) {
            onComplete()
            return
        }
        val now = System.currentTimeMillis()
        val cooldownSatisfied = bypassCooldown || (now - lastInterstitialShownMs >= INTERSTITIAL_COOLDOWN_MS)
        if (!isInterstitialAdValid()) {
            interstitialAd = null
            _isInterstitialReady.value = false
        }
        val ad = interstitialAd
        if (!cooldownSatisfied || ad == null) {
            if (ad == null) preloadInterstitialAd()
            onComplete()
            return
        }

        isShowingAd = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                _isInterstitialReady.value = false
                isShowingAd = false
                lastInterstitialShownMs = System.currentTimeMillis()
                preloadInterstitialAd()
                onComplete()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                _isInterstitialReady.value = false
                isShowingAd = false
                onComplete()
            }

            override fun onAdShowedFullScreenContent() {
                isShowingAd = true
            }
        }
        runCatching {
            ad.show(activity)
        }.onFailure { err ->
            Log.w(TAG, "Failed to show InterstitialAd: ${err.message}")
            interstitialAd = null
            _isInterstitialReady.value = false
            isShowingAd = false
            onComplete()
        }
    }

    // -------------------------------------------------------------------------
    // Rewarded Ad
    // -------------------------------------------------------------------------

    fun preloadRewardedAd() {
        val now = System.currentTimeMillis()
        if (isRobolectricTest || isLoadingRewarded || isRewardedAdValid() || rewardedUnitId.isBlank()) return
        if (now - lastRewardedFailureMs < AD_FAILED_RETRY_COOLDOWN_MS) return

        rewardedAd = null
        isLoadingRewarded = true
        runCatching {
            RewardedAd.load(
                application,
                rewardedUnitId,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                        rewardedLoadTimeMs = System.currentTimeMillis()
                        isLoadingRewarded = false
                        _isRewardedReady.value = true
                    }

                    override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                        rewardedAd = null
                        isLoadingRewarded = false
                        lastRewardedFailureMs = System.currentTimeMillis()
                        _isRewardedReady.value = false
                        Log.d(TAG, "Rewarded failed to load: ${loadAdError.message}")
                    }
                },
            )
        }.onFailure {
            isLoadingRewarded = false
            lastRewardedFailureMs = System.currentTimeMillis()
            _isRewardedReady.value = false
        }
    }

    fun showRewardedAd(
        activity: Activity? = currentActivity,
        onRewardEarned: () -> Unit,
        onDismissedWithoutReward: () -> Unit,
        onUnavailableFallback: () -> Unit,
    ) {
        if (!isRewardedAdValid()) {
            rewardedAd = null
            _isRewardedReady.value = false
        }
        val ad = rewardedAd
        if (isRobolectricTest || isShowingAd || activity == null || activity.isFinishing || activity.isDestroyed || ad == null) {
            if (!isRobolectricTest && ad == null) {
                preloadRewardedAd()
            }
            onUnavailableFallback()
            return
        }

        var earnedReward = false
        isShowingAd = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _isRewardedReady.value = false
                isShowingAd = false
                preloadRewardedAd()
                if (earnedReward) {
                    onRewardEarned()
                } else {
                    onDismissedWithoutReward()
                }
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                rewardedAd = null
                _isRewardedReady.value = false
                isShowingAd = false
                onUnavailableFallback()
            }

            override fun onAdShowedFullScreenContent() {
                isShowingAd = true
            }
        }
        runCatching {
            ad.show(activity) {
                earnedReward = true
            }
        }.onFailure { err ->
            Log.w(TAG, "Failed to show RewardedAd: ${err.message}")
            rewardedAd = null
            _isRewardedReady.value = false
            isShowingAd = false
            onUnavailableFallback()
        }
    }

    // -------------------------------------------------------------------------
    // Application.ActivityLifecycleCallbacks
    // -------------------------------------------------------------------------

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        currentActivity = activity
    }

    override fun onActivityStarted(activity: Activity) {
        val wasInBackground = startedActivityCount == 0 && !isChangingConfigurations
        startedActivityCount += 1
        currentActivity = activity
        if (wasInBackground && !isShowingAd) {
            showAppOpenAdIfAvailable(activity)
        }
    }

    override fun onActivityResumed(activity: Activity) {
        currentActivity = activity
    }

    override fun onActivityPaused(activity: Activity) = Unit

    override fun onActivityStopped(activity: Activity) {
        isChangingConfigurations = activity.isChangingConfigurations
        startedActivityCount = (startedActivityCount - 1).coerceAtLeast(0)
        if (startedActivityCount == 0 && !isChangingConfigurations && !isShowingAd) {
            onAppEnteredBackground?.invoke()
        }
    }

    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

    override fun onActivityDestroyed(activity: Activity) {
        if (currentActivity === activity) {
            currentActivity = null
        }
    }
}
