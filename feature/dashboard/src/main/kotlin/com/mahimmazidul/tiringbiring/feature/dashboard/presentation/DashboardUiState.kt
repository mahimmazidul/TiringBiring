package com.mahimmazidul.tiringbiring.feature.dashboard.presentation

import com.mahimmazidul.tiringbiring.core.domain.model.TaskSummary
import com.mahimmazidul.tiringbiring.core.domain.time.DayPhase

sealed interface DashboardUiState {

    data object Loading : DashboardUiState

    data class Ready(
        val displayName: String,
        val dayPhase: DayPhase,
        val taskSummary: TaskSummary,
    ) : DashboardUiState
}
