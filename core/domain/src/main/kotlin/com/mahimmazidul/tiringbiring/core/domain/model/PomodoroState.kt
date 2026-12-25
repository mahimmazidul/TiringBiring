package com.mahimmazidul.tiringbiring.core.domain.model

import java.time.Duration

data class PomodoroState(
    val phase: PomodoroPhase,
    val remaining: Duration,
    val completedFocusSessions: Int,
    val isRunning: Boolean,
) {
    val isFinished: Boolean get() = remaining.isZero || remaining.isNegative

    companion object {
        fun start(config: PomodoroConfig): PomodoroState = PomodoroState(
            phase = PomodoroPhase.FOCUS,
            remaining = Duration.ofMinutes(config.focusMinutes.toLong()),
            completedFocusSessions = 0,
            isRunning = false,
        )
    }
}
