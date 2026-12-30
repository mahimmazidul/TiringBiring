package com.mahimmazidul.tiringbiring.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.mahimmazidul.tiringbiring.notification.rememberNotificationPermission

@Composable
fun OnboardingRoute(
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val notification = rememberNotificationPermission()

    OnboardingScreen(
        onFinish = { name -> viewModel.complete(name) },
        notificationAccess = notification.access,
        onRequestNotifications = notification.ask,
        modifier = modifier,
    )
}
