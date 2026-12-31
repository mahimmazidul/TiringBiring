package com.mahimmazidul.tiringbiring.feature.dashboard.presentation

import com.mahimmazidul.tiringbiring.core.domain.model.HabitWeek
import com.mahimmazidul.tiringbiring.core.domain.model.Quote
import com.mahimmazidul.tiringbiring.core.domain.model.Reminder
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.model.TaskSummary
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingAnniversary
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingBirthday
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingMoment
import com.mahimmazidul.tiringbiring.core.domain.time.DayPhase
import java.time.LocalDate

sealed interface DashboardUiState {

    data object Loading : DashboardUiState

    data class Ready(
        val displayName: String,
        val dayPhase: DayPhase,
        val taskSummary: TaskSummary,
        val dailyQuote: Quote? = null,
        /** The calendar date the header prints; carried in the state so a render is reproducible. */
        val date: LocalDate = LocalDate.now(),
        /** Still open, in the order the day was arranged. The screen shows the first few. */
        val openTasks: List<Task> = emptyList(),
        /** Ticked off today, newest first. The screen prints the last couple, struck through. */
        val doneTasks: List<Task> = emptyList(),
        val nextReminder: Reminder? = null,
        /** Focused milliseconds booked against tasks today, from the timer's own history. */
        val focusMillisToday: Long = 0L,
        val focusSessionsToday: Int = 0,
        val nextBirthday: UpcomingBirthday? = null,
        /** The habits and their last seven days, newest last. Empty when nothing is kept yet. */
        val habits: List<HabitWeek> = emptyList(),
        val nextAnniversary: UpcomingAnniversary? = null,
        /** What is coming up for the people you keep: written on a person, dated ahead. */
        val upcomingMoments: List<UpcomingMoment> = emptyList(),
        /** The last line written today, so the card that opens Notes can show it. */
        val latestNote: NoteLineSummary? = null,
    ) : DashboardUiState
}

/** A note as the Today card draws it: the words, and the clock time they were written at. */
data class NoteLineSummary(
    val text: String,
    val time: String,
)
