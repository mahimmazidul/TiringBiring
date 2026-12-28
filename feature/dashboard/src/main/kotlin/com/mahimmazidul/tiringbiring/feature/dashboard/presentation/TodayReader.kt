package com.mahimmazidul.tiringbiring.feature.dashboard.presentation

import com.mahimmazidul.tiringbiring.core.domain.model.HabitWeek
import com.mahimmazidul.tiringbiring.core.domain.model.Quote
import com.mahimmazidul.tiringbiring.core.domain.model.Reminder
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.model.TaskSummary
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingAnniversary
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingBirthday
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveDailyQuoteUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveDoneTodayUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveHabitWeekUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveOpenTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTaskSummaryUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTimerHistoryUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveUpcomingAnniversaryUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveUpcomingBirthdaysUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveUpcomingRemindersUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveUserSettingsUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Everything Today is allowed to know, read in one place: what is left, what you have focused on,
 * who is about to have a birthday, the quote and the name. It exists so the view model stays a
 * view model — the reading is this class's job, the writing is the view model's.
 */
class TodayReader @Inject constructor(
    observeUserSettings: ObserveUserSettingsUseCase,
    observeTaskSummary: ObserveTaskSummaryUseCase,
    observeDailyQuote: ObserveDailyQuoteUseCase,
    observeOpenTasks: ObserveOpenTasksUseCase,
    observeDoneToday: ObserveDoneTodayUseCase,
    observeUpcomingReminders: ObserveUpcomingRemindersUseCase,
    observeTimerHistory: ObserveTimerHistoryUseCase,
    observeUpcomingBirthdays: ObserveUpcomingBirthdaysUseCase,
    observeHabitWeeks: ObserveHabitWeekUseCase,
    observeUpcomingAnniversary: ObserveUpcomingAnniversaryUseCase,
) {

    val day: Flow<TodaySnapshot> = combine(
        combine(
            observeUserSettings(),
            observeTaskSummary(),
            observeDailyQuote(),
            combine(observeOpenTasks(), observeDoneToday(), ::Queue),
            observeUpcomingReminders(),
        ) { settings, summary, quote, queue, reminders ->
            Plan(
                displayName = settings.displayName,
                summary = summary,
                quote = quote,
                openTasks = queue.open,
                doneTasks = queue.done,
                nextReminder = reminders.firstOrNull(),
            )
        },
        observeTimerHistory.focusSessionsToday(),
        observeUpcomingBirthdays(),
        observeHabitWeeks(),
        observeUpcomingAnniversary(),
    ) { plan, sessions, birthdays, habits, anniversary ->
        TodaySnapshot(
            displayName = plan.displayName,
            summary = plan.summary,
            quote = plan.quote,
            openTasks = plan.openTasks,
            doneTasks = plan.doneTasks,
            nextReminder = plan.nextReminder,
            focusMillisToday = sessions.sumOf { session -> session.actual.toMillis() },
            focusSessionsToday = sessions.size,
            nextBirthday = birthdays.firstOrNull(),
            habits = habits,
            nextAnniversary = anniversary,
        )
    }

    /** The five reads that describe the plan for the day, before the timer and the people join. */
    private data class Plan(
        val displayName: String,
        val summary: TaskSummary,
        val quote: Quote?,
        val openTasks: List<Task>,
        val doneTasks: List<Task>,
        val nextReminder: Reminder?,
    )

    /** The two halves of the same list: still to do, and already ticked off today. */
    private data class Queue(
        val open: List<Task>,
        val done: List<Task>,
    )
}

/** One reading of the day, as the screen wants it. */
data class TodaySnapshot(
    val displayName: String,
    val summary: TaskSummary,
    val quote: Quote?,
    val openTasks: List<Task>,
    val doneTasks: List<Task>,
    val nextReminder: Reminder?,
    val focusMillisToday: Long,
    val focusSessionsToday: Int,
    val nextBirthday: UpcomingBirthday?,
    val habits: List<HabitWeek>,
    val nextAnniversary: UpcomingAnniversary? = null,
)
