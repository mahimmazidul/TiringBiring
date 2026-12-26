package com.mahimmazidul.tiringbiring.feature.dashboard.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.time.DayPhaseResolver
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveDailyQuoteUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTaskSummaryUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveUserSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class DashboardViewModel @Inject constructor(
    observeUserSettings: ObserveUserSettingsUseCase,
    observeTaskSummary: ObserveTaskSummaryUseCase,
    observeDailyQuote: ObserveDailyQuoteUseCase,
    clockProvider: ClockProvider,
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        observeUserSettings(),
        observeTaskSummary(),
        observeDailyQuote(),
    ) { settings, summary, quote ->
        DashboardUiState.Ready(
            displayName = settings.displayName,
            dayPhase = DayPhaseResolver.resolve(clockProvider.localTime()),
            taskSummary = summary,
            dailyQuote = quote,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = DashboardUiState.Loading,
    )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
