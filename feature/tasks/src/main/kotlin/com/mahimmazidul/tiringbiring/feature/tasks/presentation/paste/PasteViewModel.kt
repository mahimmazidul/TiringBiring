package com.mahimmazidul.tiringbiring.feature.tasks.presentation.paste

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.model.ParsedReminder
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.ReminderRepeat
import com.mahimmazidul.tiringbiring.core.domain.routine.ExamRoutineParser
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.usecase.CreateReminderUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.CreateTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Pasted routine in, tasks out.
 *
 * Each row becomes a task due at the time written on the line, with a reminder an hour before it —
 * skipped when that hour has already passed, because a reminder for yesterday is a notification that
 * fires the moment it is created. A line with no clock is due at nine in the morning and says so.
 */
@HiltViewModel
class PasteViewModel @Inject constructor(
    private val parser: ExamRoutineParser,
    private val createTask: CreateTaskUseCase,
    private val createReminder: CreateReminderUseCase,
    private val clockProvider: ClockProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PasteUiState())
    val uiState: StateFlow<PasteUiState> = _uiState.asStateFlow()

    fun onTextChange(text: String) {
        val rows = parser.parse(text, clockProvider.today()).mapIndexed { index, row ->
            PasteRow(
                id = index,
                subject = row.subject,
                day = row.day,
                time = row.time,
                raw = row.raw,
            )
        }
        _uiState.update { state -> state.copy(text = text, rows = rows, addedTasks = null) }
    }

    fun onToggleRow(id: Int) {
        _uiState.update { state ->
            state.copy(
                rows = state.rows.map { row ->
                    if (row.id == id) row.copy(isIncluded = !row.isIncluded) else row
                },
            )
        }
    }

    fun onAdd() {
        val state = _uiState.value
        if (!state.canAdd) return
        _uiState.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            var tasks = 0
            var reminders = 0
            val zone = clockProvider.zone()
            val now = clockProvider.now()

            state.included.forEach { row ->
                val time = row.time ?: LocalTime.of(DEFAULT_HOUR, 0)
                val dueAt = row.day.atTime(time).atZone(zone).toInstant()
                val created = createTask(
                    title = row.subject,
                    priority = Priority.P2,
                    dueAt = dueAt,
                )
                if (created.isSuccess) {
                    tasks++
                    val remindAt = dueAt.minusSeconds(SECONDS_BEFORE)
                    if (remindAt.isAfter(now)) {
                        createReminder(
                            ParsedReminder(
                                title = row.subject,
                                remindAt = remindAt,
                                repeat = ReminderRepeat.NONE,
                                matchedTime = row.hasTime,
                            ),
                        )
                        reminders++
                    }
                }
            }

            _uiState.update { current ->
                current.copy(isSaving = false, addedTasks = tasks, addedReminders = reminders)
            }
        }
    }

    private companion object {
        /** Nine in the morning, for a line that carried a date and no clock. */
        const val DEFAULT_HOUR = 9

        /** The reminder sits an hour before the paper, which is roughly when a person leaves. */
        const val SECONDS_BEFORE = 60L * 60L
    }
}
