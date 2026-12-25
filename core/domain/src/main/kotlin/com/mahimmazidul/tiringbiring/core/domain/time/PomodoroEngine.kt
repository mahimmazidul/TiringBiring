package com.mahimmazidul.tiringbiring.core.domain.time

import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroConfig
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroState
import java.time.Duration

object PomodoroEngine {

    fun durationOf(phase: PomodoroPhase, config: PomodoroConfig): Duration = when (phase) {
        PomodoroPhase.FOCUS -> Duration.ofMinutes(config.focusMinutes.toLong())
        PomodoroPhase.SHORT_BREAK -> Duration.ofMinutes(config.shortBreakMinutes.toLong())
        PomodoroPhase.LONG_BREAK -> Duration.ofMinutes(config.longBreakMinutes.toLong())
    }

    fun nextPhase(
        current: PomodoroPhase,
        completedFocusSessions: Int,
        config: PomodoroConfig,
    ): PomodoroPhase = when (current) {
        PomodoroPhase.FOCUS -> {
            if (completedFocusSessions % config.longBreakInterval == 0) {
                PomodoroPhase.LONG_BREAK
            } else {
                PomodoroPhase.SHORT_BREAK
            }
        }

        PomodoroPhase.SHORT_BREAK, PomodoroPhase.LONG_BREAK -> PomodoroPhase.FOCUS
    }

    fun tick(state: PomodoroState, elapsed: Duration): PomodoroState {
        if (!state.isRunning) return state
        val remaining = state.remaining.minus(elapsed)
        return state.copy(remaining = if (remaining.isNegative) Duration.ZERO else remaining)
    }

    fun advance(state: PomodoroState, config: PomodoroConfig): PomodoroState {
        val completedFocus = if (state.phase == PomodoroPhase.FOCUS) {
            state.completedFocusSessions + 1
        } else {
            state.completedFocusSessions
        }
        val nextPhase = nextPhase(state.phase, completedFocus, config)

        return PomodoroState(
            phase = nextPhase,
            remaining = durationOf(nextPhase, config),
            completedFocusSessions = completedFocus,
            isRunning = false,
        )
    }

    fun reset(config: PomodoroConfig): PomodoroState = PomodoroState.start(config)
}
