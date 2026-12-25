package com.mahimmazidul.tiringbiring

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.navigation.AppScaffold
import com.mahimmazidul.tiringbiring.notification.NotificationPermissionEffect
import com.mahimmazidul.tiringbiring.presentation.RootViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val rootViewModel: RootViewModel = hiltViewModel()
            val rootUiState by rootViewModel.uiState.collectAsStateWithLifecycle()

            TiringBiringTheme(
                themeMode = rootUiState.themeMode,
                useDynamicColor = rootUiState.useDynamicColor,
            ) {
                NotificationPermissionEffect()
                AppScaffold()
            }
        }
    }
}
