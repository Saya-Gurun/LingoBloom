package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.LingoBloomViewModel
import com.example.ui.navigation.LingoBloomAppShell
import com.example.ui.theme.LingoBloomTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as LingoBloomApp).container
        setContent {
            val vm: LingoBloomViewModel = viewModel(
                factory = LingoBloomViewModel.Factory(
                    repository = appContainer.repository,
                    speechCoach = appContainer.speechCoach,
                    rewardedAdController = appContainer.rewardedAdController,
                    adMobManager = appContainer.adMobManager,
                    soundEffectPlayer = appContainer.soundEffectPlayer,
                    appContext = applicationContext,
                    database = appContainer.database,
                )
            )
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            LingoBloomTheme(darkTheme = uiState.profile.darkModeEnabled) {
                LingoBloomAppShell(viewModel = vm)
            }
        }
    }
}
