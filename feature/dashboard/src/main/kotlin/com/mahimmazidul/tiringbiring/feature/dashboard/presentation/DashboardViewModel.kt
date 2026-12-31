package com.mahimmazidul.tiringbiring.feature.dashboard.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.model.Habit
import java.time.DayOfWeek
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.time.DayPhaseResolver
import com.mahimmazidul.tiringbiring.core.domain.usecase.CreateTaskUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveNotesUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ManageBoardUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ToggleHabitCheckUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ToggleTaskCompletionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Today reads four rooms at once — tasks, timers, reminders, people — because the point of the
 * screen is to answer "what is left, how long did I sit with it, and who is about to have a
 * birthday" without opening another tab. The reading itself lives in [TodayReader]; this class
 * only stamps it with the clock and writes the two things the screen can change.
 */
@HiltViewModel
class DashboardViewModel @Inject constructor(
    reader: TodayReader,
    private val createTask: CreateTaskUseCase,
    private val toggleTask: ToggleTaskCompletionUseCase,
    private val toggleHabit: ToggleHabitCheckUseCase,
    private val board: ManageBoardUseCase,
    private val notes: ObserveNotesUseCase,
    private val clockProvider: ClockProvider,
) : ViewModel() {

    private val zone = clockProvider.zone()

    val uiState: StateFlow<DashboardUiState> = combine(reader.day, notes()) { day, written ->
        DashboardUiState.Ready(
            displayName = day.displayName,
            dayPhase = DayPhaseResolver.resolve(clockProvider.localTime()),
            taskSummary = day.summary,
            dailyQuote = day.quote,
            date = clockProvider.today(),
            openTasks = day.openTasks,
            doneTasks = day.doneTasks,
            nextReminder = day.nextReminder,
            focusMillisToday = day.focusMillisToday,
            focusSessionsToday = day.focusSessionsToday,
            nextBirthday = day.nextBirthday,
            habits = day.habits,
            nextAnniversary = day.nextAnniversary,
            upcomingMoments = day.upcomingMoments,
            // Today's newest line, if there is one: the card is a door with something behind it.
            latestNote = written.firstOrNull { note -> note.day == clockProvider.today() }
                ?.let { note ->
                    NoteLineSummary(
                        text = note.text,
                        time = note.createdAt.atZone(zone).toLocalTime()
                            .format(DateTimeFormatter.ofPattern("HH:mm")),
                    )
                },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = DashboardUiState.Loading,
    )

    /** A habit is made on this screen, because this is the screen that draws the week. */
    fun onAddHabit(name: String, days: Set<DayOfWeek>) {
        viewModelScope.launch { board.createHabit(name = name, days = days) }
    }

    fun onRemoveHabit(habitId: String) {
        viewModelScope.launch { board.deleteHabit(habitId) }
    }

    fun onRenameHabit(habit: Habit, name: String) {
        viewModelScope.launch { board.renameHabit(habit = habit, name = name) }
    }

    /** Put away, not erased: the ticks stay, the row leaves the week. */
    fun onArchiveHabit(habit: Habit) {
        viewModelScope.launch { board.archiveHabit(habit) }
    }

    /** The drawer's arrows rewrite the order once, from the list as it is on screen. */
    fun onMoveHabit(habit: Habit, delta: Int) {
        val weeks = (uiState.value as? DashboardUiState.Ready)?.habits ?: return
        val habits = weeks.map { week -> week.habit }
        val from = habits.indexOfFirst { candidate -> candidate.id == habit.id }
        if (from < 0) return

        val to = from + delta
        if (to !in habits.indices) return

        val reordered = habits.toMutableList().apply { add(to, removeAt(from)) }
        viewModelScope.launch { board.reorderHabits(reordered) }
    }

    /** The quick-add line writes a task straight into the list it sits above. */
    fun onCreateTask(title: String) {
        viewModelScope.launch { createTask(title) }
    }

    fun onToggleTask(taskId: String) {
        viewModelScope.launch { toggleTask(taskId) }
    }

    /** Ticking a habit's dot for today is the smallest write in the app. */
    fun onToggleHabit(habitId: String, checkedToday: Boolean) {
        viewModelScope.launch { toggleHabit(habitId = habitId, checkedToday = checkedToday) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
