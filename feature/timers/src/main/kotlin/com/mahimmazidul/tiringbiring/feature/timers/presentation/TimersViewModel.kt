package com.mahimmazidul.tiringbiring.feature.timers.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroConfig
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroState
import com.mahimmazidul.tiringbiring.core.domain.time.PomodoroEngine
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTimerHistoryUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.RecordTimerSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Duration
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@HiltViewModel
class TimersViewModel @Inject constructor(
    private val recordSession: RecordTimerSessionUseCase,
    observeHistory: ObserveTimerHistoryUseCase,
) : ViewModel() {

    private val config = PomodoroConfig.Default
    private val engineState = MutableStateFlow(PomodoroState.start(config))
    private var ticker: Job? = null

    val uiState: StateFlow<TimersUiState> = combine(
        engineState,
        observeHistory.recent(HISTORY_LIMIT),
    ) { state, history ->
        TimersUiState(
            phase = state.phase,
            remaining = state.remaining,
            total = PomodoroEngine.durationOf(state.phase, config),
            isRunning = state.isRunning,
            completedFocusSessions = state.completedFocusSessions,
            config = config,
            history = history,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = TimersUiState(
            total = PomodoroEngine.durationOf(PomodoroState.start(config).phase, config),
            remaining = PomodoroState.start(config).remaining,
            config = config,
        ),
    )

    fun onIntent(intent: TimersIntent) {
        when (intent) {
            TimersIntent.Start -> start()
            TimersIntent.Pause -> pause()
            TimersIntent.Skip -> skip()
            TimersIntent.Reset -> reset()
        }
    }

    private fun start() {
        if (engineState.value.isRunning) return
        engineState.value = engineState.value.copy(isRunning = true)
        ticker?.cancel()
        ticker = viewModelScope.launch { tick() }
    }

    private fun pause() {
        ticker?.cancel()
        engineState.value = engineState.value.copy(isRunning = false)
    }

    private suspend fun tick() {
        var previous = System.nanoTime()
        while (viewModelScope.isActive) {
            delay(TICK_MILLIS)
            val now = System.nanoTime()
            val elapsed = Duration.ofNanos(now - previous)
            previous = now
            val ticked = PomodoroEngine.tick(engineState.value, elapsed)
            if (ticked.isFinished) {
                finishPhase(ticked)
                return
            }
            engineState.value = ticked
        }
    }

    private suspend fun finishPhase(finished: PomodoroState) {
        val planned = PomodoroEngine.durationOf(finished.phase, config)
        recordSession(
            phase = finished.phase,
            planned = planned,
            actual = planned,
            wasCompleted = true,
        )
        engineState.value = PomodoroEngine.advance(finished, config)
        ticker?.cancel()
    }

    private fun skip() {
        val current = engineState.value
        val planned = PomodoroEngine.durationOf(current.phase, config)
        val actual = planned.minus(current.remaining)
        viewModelScope.launch {
            recordSession(phase = current.phase, planned = planned, actual = actual, wasCompleted = false)
            engineState.value = PomodoroEngine.advance(current, config)
            ticker?.cancel()
        }
    }

    private fun reset() {
        ticker?.cancel()
        engineState.value = PomodoroEngine.reset(config)
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val TICK_MILLIS = 250L
        const val HISTORY_LIMIT = 6
    }
}
