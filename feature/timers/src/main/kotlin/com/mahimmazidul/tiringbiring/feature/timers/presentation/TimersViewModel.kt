package com.mahimmazidul.tiringbiring.feature.timers.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.model.FlowState
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroConfig
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroState
import com.mahimmazidul.tiringbiring.core.domain.model.TimerMode
import com.mahimmazidul.tiringbiring.core.domain.notification.TimerNotifier
import com.mahimmazidul.tiringbiring.core.domain.preferences.SettingsRepository
import com.mahimmazidul.tiringbiring.core.domain.time.FlowEngine
import com.mahimmazidul.tiringbiring.core.domain.time.PomodoroEngine
import com.mahimmazidul.tiringbiring.core.domain.time.RunningTimer
import com.mahimmazidul.tiringbiring.core.domain.time.RunningTimerState
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveOpenTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTimerHistoryUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveUserSettingsUseCase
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
    private val settingsRepository: SettingsRepository,
    observeHistory: ObserveTimerHistoryUseCase,
    observeUserSettings: ObserveUserSettingsUseCase,
    observeTasks: ObserveOpenTasksUseCase,
) : ViewModel() {

    private val config = MutableStateFlow(PomodoroConfig.Default)
    private val mode = MutableStateFlow(TimerMode.POMODORO)
    private val pomodoro = MutableStateFlow(PomodoroState.start(PomodoroConfig.Default))
    private val flow = MutableStateFlow(FlowState.Idle)
    private val flowBreak = MutableStateFlow<Duration?>(null)

    /** Which task the next focus block belongs to. Survives phase changes, not the process. */
    private val focusTaskId = MutableStateFlow<String?>(null)

    private var ticker: Job? = null
    private var flowBreakSpent: Duration = Duration.ZERO

    private val initialConfig = PomodoroConfig.Default

    private val snapshot = combine(mode, pomodoro, flow, flowBreak) { currentMode, state, flowState, breakLeft ->
        TimerSnapshot(currentMode, state, flowState, breakLeft)
    }

    val uiState: StateFlow<TimersUiState> = combine(
        snapshot,
        config,
        observeHistory.recent(HISTORY_LIMIT),
        observeTasks(),
        focusTaskId,
    ) { current, currentConfig, history, tasks, focusing ->
        val state = TimersUiState(
            mode = current.mode,
            phase = current.pomodoro.phase,
            remaining = current.pomodoro.remaining,
            total = PomodoroEngine.durationOf(current.pomodoro.phase, currentConfig),
            isRunning = if (current.mode == TimerMode.FLOW) current.flow.isRunning else current.pomodoro.isRunning,
            completedFocusSessions = current.pomodoro.completedFocusSessions,
            flowElapsed = current.flow.elapsed,
            flowBudget = current.flow.breakBudget,
            flowBreakRemaining = current.flowBreak,
            config = currentConfig,
            history = history,
            focusTaskId = focusing,
            focusTaskTitle = tasks.firstOrNull { task -> task.id == focusing }?.title,
            openTasks = tasks.filterNot(Task::isCompleted).take(FOCUS_TASK_CHOICES),
        )
        // The shell draws the same session in a small pill, so it is published from here rather
        // than ticked a second time somewhere else.
        RunningTimer.publish(state.toRunningTimer())
        state
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = TimersUiState(
            remaining = PomodoroState.start(initialConfig).remaining,
            total = PomodoroEngine.durationOf(PomodoroPhase.FOCUS, initialConfig),
            config = initialConfig,
        ),
    )

    init {
        viewModelScope.launch {
            observeUserSettings().collect { settings -> syncConfig(settings.pomodoroConfig) }
        }
    }

    /** A saved profile only reshapes the dial while nothing is running; mid-session it waits. */
    private fun syncConfig(next: PomodoroConfig) {
        if (next == config.value) return
        config.value = next
        if (!pomodoro.value.isRunning && mode.value == TimerMode.POMODORO) {
            pomodoro.value = PomodoroEngine.reset(next)
        }
    }

    private fun applyProfile(next: PomodoroConfig) {
        pause()
        config.value = next
        pomodoro.value = PomodoroEngine.reset(next)
        flow.value = FlowEngine.reset()
        flowBreak.value = null
        flowBreakSpent = Duration.ZERO
        viewModelScope.launch { settingsRepository.setTimerProfile(next) }
    }

    fun onIntent(intent: TimersIntent) {
        when (intent) {
            TimersIntent.Start -> start()
            TimersIntent.Pause -> pause()
            TimersIntent.Skip -> skip()
            TimersIntent.Reset -> reset()
            TimersIntent.TakeBreak -> takeBreak()
            is TimersIntent.SwitchMode -> switchMode(intent.mode)
            is TimersIntent.ApplyProfile -> applyProfile(intent.config)
            is TimersIntent.FocusOn -> focusTaskId.value = intent.taskId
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
        pomodoro.value = PomodoroEngine.reset(config.value)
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
        val planned = PomodoroEngine.durationOf(finished.phase, config.value)
        recordSession(
            phase = finished.phase,
            planned = planned,
            actual = planned,
            wasCompleted = true,
            taskId = focusTaskId.value,
        )
        timerNotifier.onPhaseFinished(finished.phase, finished.completedFocusSessions + 1)
        pomodoro.value = PomodoroEngine.advance(finished, config.value)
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
        val planned = PomodoroEngine.durationOf(current.phase, config.value)
        val actual = planned.minus(current.remaining)
        viewModelScope.launch {
            recordSession(
                phase = current.phase,
                planned = planned,
                actual = actual,
                wasCompleted = false,
                taskId = focusTaskId.value,
            )
            pomodoro.value = PomodoroEngine.advance(current, config.value)
            ticker?.cancel()
        }
    }

    private fun reset() {
        ticker?.cancel()
        pomodoro.value = PomodoroEngine.reset(config.value)
        flow.value = FlowEngine.reset()
        flowBreak.value = null
        flowBreakSpent = Duration.ZERO
    }

    private data class TimerSnapshot(
        val mode: TimerMode,
        val pomodoro: PomodoroState,
        val flow: FlowState,
        val flowBreak: Duration?,
    )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val TICK_MILLIS = 250L
        const val HISTORY_LIMIT = 6
        const val FOCUS_TASK_CHOICES = 3
    }

/** Only a session that is actually moving earns a pill in the shell. */
private fun TimersUiState.toRunningTimer(): RunningTimerState? = when {
    !isRunning -> null
    isFlow -> RunningTimerState(remaining = flowBreakRemaining ?: Duration.ZERO, mode = mode, isRunning = true)
    else -> RunningTimerState(remaining = remaining, mode = mode, isRunning = true)
}

}
