package com.mahimmazidul.tiringbiring.feature.dashboard.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.model.Quote
import com.mahimmazidul.tiringbiring.core.domain.model.Reminder
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.model.TaskSummary
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.time.DayPhaseResolver
import com.mahimmazidul.tiringbiring.core.domain.usecase.CreateTaskUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveDailyQuoteUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveOpenTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTaskSummaryUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTimerHistoryUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveUpcomingBirthdaysUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveUpcomingRemindersUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveUserSettingsUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ToggleTaskCompletionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Today reads from four places at once — the tasks, the timer's history, the reminders and the
 * people — because the point of the screen is to answer "what is left, how long did I sit with it,
 * and who is about to have a birthday" without opening a single other room.
 */
@HiltViewModel
class DashboardViewModel @Inject constructor(
    observeUserSettings: ObserveUserSettingsUseCase,
    observeTaskSummary: ObserveTaskSummaryUseCase,
    observeDailyQuote: ObserveDailyQuoteUseCase,
    observeOpenTasks: ObserveOpenTasksUseCase,
    observeUpcomingReminders: ObserveUpcomingRemindersUseCase,
    observeTimerHistory: ObserveTimerHistoryUseCase,
    observeUpcomingBirthdays: ObserveUpcomingBirthdaysUseCase,
    private val createTask: CreateTaskUseCase,
    private val toggleTask: ToggleTaskCompletionUseCase,
    private val clockProvider: ClockProvider,
) : ViewModel() {

    private val day: Flow<DaySnapshot> = combine(
        observeUserSettings(),
        observeTaskSummary(),
        observeDailyQuote(),
        observeOpenTasks(),
        observeUpcomingReminders(),
    ) { settings, summary, quote, tasks, reminders ->
        DaySnapshot(
            displayName = settings.displayName,
            summary = summary,
            quote = quote,
            openTasks = tasks,
            nextReminder = reminders.firstOrNull(),
        )
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        day,
        observeTimerHistory.focusSessionsToday(),
        observeUpcomingBirthdays(),
    ) { snapshot, sessions, birthdays ->
        DashboardUiState.Ready(
            displayName = snapshot.displayName,
            dayPhase = DayPhaseResolver.resolve(clockProvider.localTime()),
            taskSummary = snapshot.summary,
            dailyQuote = snapshot.quote,
            date = clockProvider.today(),
            openTasks = snapshot.openTasks,
            nextReminder = snapshot.nextReminder,
            focusMillisToday = sessions.sumOf { it.actual.toMillis() },
            focusSessionsToday = sessions.size,
            nextBirthday = birthdays.firstOrNull(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = DashboardUiState.Loading,
    )

    /** The quick-add line writes a task straight into the list it sits above. */
    fun onCreateTask(title: String) {
        viewModelScope.launch { createTask(title) }
    }

    fun onToggleTask(taskId: String) {
        viewModelScope.launch { toggleTask(taskId) }
    }

    private data class DaySnapshot(
        val displayName: String,
        val summary: TaskSummary,
        val quote: Quote?,
        val openTasks: List<Task>,
        val nextReminder: Reminder?,
    )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
