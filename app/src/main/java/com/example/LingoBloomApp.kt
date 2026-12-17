package com.example

import android.app.Application
import android.content.ComponentCallbacks2
import android.os.Build
import com.example.data.local.AppDatabase
import com.example.data.repository.LingoBloomRepository
import com.example.service.AdMobManager
import com.example.service.GoogleAdMobRewardedAdController
import com.example.service.RewardedAdController
import com.example.service.SoundEffectPlayer
import com.example.service.SpeechCoach
import com.example.service.StorageMaintenanceManager
import com.example.ui.components.SampledBitmapCache
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AppContainer(private val application: Application) {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val isRobolectricTest: Boolean =
        Build.FINGERPRINT.equals("robolectric", ignoreCase = true)

    val database: AppDatabase = AppDatabase.getInstance(application)
    val repository: LingoBloomRepository = LingoBloomRepository(
        dao = database.lingoBloomDao(),
        onBulkDatabaseWrite = {
            StorageMaintenanceManager.checkpointDatabaseSafely(database)
        },
    )
    val speechCoach: SpeechCoach = SpeechCoach(application)
    val soundEffectPlayer: SoundEffectPlayer = SoundEffectPlayer()
    val adMobManager: AdMobManager = AdMobManager(
        application = application,
        onAppEnteredBackground = {
            speechCoach.stop()
            soundEffectPlayer.stop()
            scheduleBackgroundMaintenance(force = false)
        },
    ).apply { initialize() }
    val rewardedAdController: RewardedAdController = GoogleAdMobRewardedAdController(adMobManager)

    init {
        if (!isRobolectricTest) {
            appScope.launch {
                // Deferred post-startup storage & cache hygiene check (never blocks cold start UI)
                delay(3_500L)
                StorageMaintenanceManager.runMaintenanceIfNeeded(
                    context = application,
                    database = database,
                    force = false,
                )
            }
        }
    }

    fun scheduleBackgroundMaintenance(force: Boolean = false) {
        if (isRobolectricTest) return
        appScope.launch {
            StorageMaintenanceManager.runMaintenanceIfNeeded(
                context = application,
                database = database,
                force = force,
            )
        }
    }

    fun onTrimMemory(level: Int) {
        adMobManager.trimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
            soundEffectPlayer.trimCache()
            SampledBitmapCache.trimMemory(level)
        }
        if (level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND) {
            speechCoach.release()
        }
    }

    fun release() {
        appScope.cancel()
        speechCoach.release()
        soundEffectPlayer.release()
        adMobManager.release()
        SampledBitmapCache.clear()
    }
}

class LingoBloomApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (::container.isInitialized) {
            container.onTrimMemory(level)
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        if (::container.isInitialized) {
            container.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_BACKGROUND)
        }
    }

    override fun onTerminate() {
        super.onTerminate()
        if (::container.isInitialized) {
            container.release()
        }
    }
}
