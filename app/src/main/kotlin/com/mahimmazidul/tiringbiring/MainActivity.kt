package com.mahimmazidul.tiringbiring

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mahimmazidul.tiringbiring.core.data.notification.NotificationDestinations
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.navigation.AppDestinations
import com.mahimmazidul.tiringbiring.navigation.AppScaffold
import com.mahimmazidul.tiringbiring.notification.NotificationPermissionEffect
import com.mahimmazidul.tiringbiring.onboarding.OnboardingRoute
import com.mahimmazidul.tiringbiring.presentation.RootViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        var contentReady by mutableStateOf(false)

        // The theme comes from DataStore, so the first frame would otherwise flash the default
        // palette before switching. Holding the splash until that read lands costs nothing.
        splashScreen.setKeepOnScreenCondition { !contentReady }

        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val rootViewModel: RootViewModel = hiltViewModel()
            val rootUiState by rootViewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(rootUiState.isReady) {
                if (rootUiState.isReady) contentReady = true
            }

            TiringBiringTheme(
                themeMode = rootUiState.themeMode,
                useDynamicColor = rootUiState.useDynamicColor,
                monochrome = rootUiState.monochrome,
            ) {
                // Compose looks for a result registry by walking up from the view it draws into,
                // which finds none inside a bottom sheet's dialog window — so dictation and the
                // microphone ask would quietly do nothing there. Provide the activity's own.
                CompositionLocalProvider(LocalActivityResultRegistryOwner provides this@MainActivity) {
                    NotificationPermissionEffect()

                    if (rootUiState.onboardingCompleted) {
                        AppScaffold(initialDestination = destination(intent))
                    } else {
                        OnboardingRoute()
                    }
                }
            }
        }
    }

    /** A tapped notification can wake a cold or a warm activity; both land on their screen. */
    private fun destination(source: Intent?): String? =
        source?.getStringExtra(NotificationDestinations.EXTRA_DESTINATION)
            ?.takeIf(AppDestinations.topLevel::contains)
}
