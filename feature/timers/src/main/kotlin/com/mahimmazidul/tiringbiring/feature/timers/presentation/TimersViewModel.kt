package com.mahimmazidul.tiringbiring.feature.timers.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.model.FlowState
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroConfig
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroState
import com.mahimmazidul.tiringbiring.core.domain.model.TimerMode
import com.mahimmazidul.tiringbiring.core.domain.notification.TimerNotifier
import com.mahimmazidul.tiringbiring.core.domain.time.FlowEngine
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
    private val timerNotifier: TimerNotifier,
    observeHistory: ObserveTimerHistoryUseCase,
) : ViewModel() {

    private val config = PomodoroConfig.Default
    private val mode = MutableStateFlow(TimerMode.POMODORO)
    private val pomodoro = MutableStateFlow(PomodoroState.start(config))
    private val flow = MutableStateFlow(FlowState.Idle)
    private val flowBreak = MutableStateFlow<Duration?>(null)

    private var ticker: Job? = null
    private var flowBreakSpent: Duration = Duration.ZERO

    private val initialState = PomodoroState.start(config)

    val uiState: StateFlow<TimersUiState> = combine(
        mode,
        pomodoro,
        flow,
        flowBreak,
        observeHistory.recent(HISTORY_LIMIT),
    ) { currentMode, pomodoroState, flowState, breakLeft, history ->
        TimersUiState(
            mode = currentMode,
            phase = pomodoroState.phase,
            remaining = pomodoroState.remaining,
            total = PomodoroEngine.durationOf(pomodoroState.phase, config),
            isRunning = if (currentMode == TimerMode.FLOW) flowState.isRunning else pomodoroState.isRunning,
            completedFocusSessions = pomodoroState.completedFocusSessions,
            flowElapsed = flowState.elapsed,
            flowBudget = flowState.breakBudget,
            flowBreakRemaining = breakLeft,
            config = config,
            history = history,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = TimersUiState(
            remaining = initialState.remaining,
            total = PomodoroEngine.durationOf(initialState.phase, config),
            config = config,
        ),
    )

    fun onIntent(intent: TimersIntent) {
        when (intent) {
            TimersIntent.Start -> start()
            TimersIntent.Pause -> pause()
            TimersIntent.Skip -> skip()
            TimersIntent.Reset -> reset()
            TimersIntent.TakeBreak -> takeBreak()
            is TimersIntent.SwitchMode -> switchMode(intent.mode)
        }
    }

    private fun start() {
        if (mode.value == TimerMode.POMODORO) {
            if (pomodoro.value.isRunning) return
            pomodoro.value = pomodoro.value.copy(isRunning = true)
        } else {
            if (flow.value.isRunning) return
            flow.value = flow.value.copy(isRunning = true)
        }
        ensureTicking()
    }

    private fun pause() {
        pomodoro.value = pomodoro.value.copy(isRunning = false)
        flow.value = flow.value.copy(isRunning = false)
        ticker?.cancel()
    }

    private fun switchMode(next: TimerMode) {
        pause()
        mode.value = next
        pomodoro.value = PomodoroEngine.reset(config)
        flow.value = FlowEngine.reset()
        flowBreak.value = null
        flowBreakSpent = Duration.ZERO
    }

    private fun ensureTicking() {
        if (ticker?.isActive == true) return
        ticker = viewModelScope.launch { tick() }
    }

    private suspend fun tick() {
        var previous = System.nanoTime()
        while (viewModelScope.isActive) {
            delay(TICK_MILLIS)
            val now = System.nanoTime()
            val delta = Duration.ofNanos(now - previous)
            previous = now

            if (mode.value == TimerMode.POMODORO) {
                val ticked = PomodoroEngine.tick(pomodoro.value, delta)
                if (ticked.isFinished) {
                    finishPhase(ticked)
                    return
                }
                pomodoro.value = ticked
            } else {
                tickFlow(delta)
            }
        }
    }

    private suspend fun tickFlow(delta: Duration) {
        val breakLeft = flowBreak.value
        if (breakLeft == null) {
            flow.value = FlowEngine.tick(flow.value, delta)
            return
        }

        val remaining = breakLeft.minus(delta)
        if (remaining.isZero || remaining.isNegative) {
            flowBreak.value = null
            recordSession(
                phase = PomodoroPhase.SHORT_BREAK,
                planned = flowBreakSpent,
                actual = flowBreakSpent,
                wasCompleted = true,
            )
            timerNotifier.onPhaseFinished(PomodoroPhase.SHORT_BREAK, pomodoro.value.completedFocusSessions)
        } else {
            flowBreak.value = remaining
        }
    }

    private suspend fun finishPhase(finished: PomodoroState) {
        val planned = PomodoroEngine.durationOf(finished.phase, config)
        recordSession(phase = finished.phase, planned = planned, actual = planned, wasCompleted = true)
        timerNotifier.onPhaseFinished(finished.phase, finished.completedFocusSessions + 1)
        pomodoro.value = PomodoroEngine.advance(finished, config)
        ticker?.cancel()
    }

    private fun takeBreak() {
        val current = flow.value
        if (!current.canTakeBreak) return

        flowBreakSpent = current.breakBudget
        flow.value = FlowEngine.spendBreak(current, current.breakBudget)
        flowBreak.value = flowBreakSpent
        ensureTicking()
    }

    private fun skip() {
        if (mode.value == TimerMode.FLOW) {
            reset()
            return
        }

        val current = pomodoro.value
        val planned = PomodoroEngine.durationOf(current.phase, config)
        val actual = planned.minus(current.remaining)
        viewModelScope.launch {
            recordSession(phase = current.phase, planned = planned, actual = actual, wasCompleted = false)
            pomodoro.value = PomodoroEngine.advance(current, config)
            ticker?.cancel()
        }
    }

    private fun reset() {
        ticker?.cancel()
        pomodoro.value = PomodoroEngine.reset(config)
        flow.value = FlowEngine.reset()
        flowBreak.value = null
        flowBreakSpent = Duration.ZERO
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val TICK_MILLIS = 250L
        const val HISTORY_LIMIT = 6
    }
}
