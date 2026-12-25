package com.mahimmazidul.tiringbiring.feature.timers.presentation

import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroConfig
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase
import com.mahimmazidul.tiringbiring.core.domain.model.TimerSession
import java.time.Duration

data class TimersUiState(
    val phase: PomodoroPhase = PomodoroPhase.FOCUS,
    val remaining: Duration = Duration.ZERO,
    val total: Duration = Duration.ZERO,
    val isRunning: Boolean = false,
    val completedFocusSessions: Int = 0,
    val config: PomodoroConfig = PomodoroConfig.Default,
    val history: List<TimerSession> = emptyList(),
) {
    val progress: Float
        get() {
            val totalMillis = total.toMillis().toFloat()
            if (totalMillis <= EMPTY_PROGRESS) return EMPTY_PROGRESS
            val elapsed = totalMillis - remaining.toMillis().toFloat()
            return (elapsed / totalMillis).coerceIn(EMPTY_PROGRESS, FULL_PROGRESS)
        }

    private companion object {
        const val EMPTY_PROGRESS = 0f
        const val FULL_PROGRESS = 1f
    }
}

sealed interface TimersIntent {
    data object Start : TimersIntent
    data object Pause : TimersIntent
    data object Skip : TimersIntent
    data object Reset : TimersIntent
}
