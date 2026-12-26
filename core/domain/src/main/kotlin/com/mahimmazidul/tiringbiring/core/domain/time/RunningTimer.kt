package com.mahimmazidul.tiringbiring.core.domain.time

import com.mahimmazidul.tiringbiring.core.domain.model.TimerMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.Duration

/** What the shell needs to know about a session that is still running somewhere in the app. */
data class RunningTimerState(
    val remaining: Duration,
    val mode: TimerMode,
    val isRunning: Boolean,
)

/**
 * A single running session is app-wide state: the focus screen owns the engines, but the shell
 * shows the countdown and the logo blinks while it runs. A deliberately tiny holder keeps the
 * engine in one place instead of duplicating a ticker into the chrome.
 */
object RunningTimer {

    private val _state = MutableStateFlow<RunningTimerState?>(null)

    val state: StateFlow<RunningTimerState?> = _state.asStateFlow()

    fun publish(next: RunningTimerState?) {
        _state.value = next
    }
}
