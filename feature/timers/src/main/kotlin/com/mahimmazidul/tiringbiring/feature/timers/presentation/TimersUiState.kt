package com.mahimmazidul.tiringbiring.feature.timers.presentation

import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroConfig
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase
import com.mahimmazidul.tiringbiring.core.domain.model.TimerMode
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.model.TimerSession
import com.mahimmazidul.tiringbiring.core.domain.time.FlowEngine
import java.time.Duration

data class TimersUiState(
    val mode: TimerMode = TimerMode.POMODORO,
    val phase: PomodoroPhase = PomodoroPhase.FOCUS,
    val remaining: Duration = Duration.ZERO,
    val total: Duration = Duration.ZERO,
    val isRunning: Boolean = false,
    val completedFocusSessions: Int = 0,
    val flowElapsed: Duration = Duration.ZERO,
    val flowBudget: Duration = Duration.ZERO,
    val flowBreakRemaining: Duration? = null,
    val config: PomodoroConfig = PomodoroConfig.Default,
    val history: List<TimerSession> = emptyList(),
    /** The task the next focus block will be booked against, and a few to choose from. */
    val focusTaskId: String? = null,
    val focusTaskTitle: String? = null,
    val openTasks: List<Task> = emptyList(),
) {
    val isFlow: Boolean get() = mode == TimerMode.FLOW

    val canTakeBreak: Boolean get() = isFlow && flowBudget >= FlowEngine.MINIMUM_BREAK

    val clock: Duration get() = if (isFlow) flowElapsed else remaining

    val progress: Float
        get() = if (isFlow) budgetProgress() else pomodoroProgress()

    private fun budgetProgress(): Float {
        val ceiling = FlowEngine.MAXIMUM_BUDGET.toMillis().toFloat()
        if (ceiling <= EMPTY_PROGRESS) return EMPTY_PROGRESS
        return (flowBudget.toMillis().toFloat() / ceiling).coerceIn(EMPTY_PROGRESS, FULL_PROGRESS)
    }

    private fun pomodoroProgress(): Float {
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
    data object TakeBreak : TimersIntent
    data class SwitchMode(val mode: TimerMode) : TimersIntent
    data class FocusOn(val taskId: String?) : TimersIntent

    data class ApplyProfile(val config: PomodoroConfig) : TimersIntent
}
