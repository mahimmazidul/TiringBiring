package com.mahimmazidul.tiringbiring.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveUserSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class RootViewModel @Inject constructor(
    observeUserSettings: ObserveUserSettingsUseCase,
) : ViewModel() {

    val uiState: StateFlow<RootUiState> = observeUserSettings()
        .map { settings ->
            RootUiState(
                themeMode = settings.themeMode,
                useDynamicColor = settings.useDynamicColor,
                monochrome = settings.monochrome,
                onboardingCompleted = settings.onboardingCompleted,
                isReady = true,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = RootUiState(),
        )
}
