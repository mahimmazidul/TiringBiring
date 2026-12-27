package com.mahimmazidul.tiringbiring.presentation

import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode

data class RootUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColor: Boolean = false,
    val monochrome: Boolean = false,
    val onboardingCompleted: Boolean = true,
    /** False until DataStore has answered once; the splash screen waits for it. */
    val isReady: Boolean = false,
)
