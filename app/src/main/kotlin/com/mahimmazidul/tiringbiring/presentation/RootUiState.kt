package com.mahimmazidul.tiringbiring.presentation

import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode

data class RootUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColor: Boolean = false,
    val onboardingCompleted: Boolean = true,
)
