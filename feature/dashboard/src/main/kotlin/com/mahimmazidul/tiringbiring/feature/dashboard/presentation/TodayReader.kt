package com.mahimmazidul.tiringbiring.feature.dashboard.presentation

import com.mahimmazidul.tiringbiring.core.domain.model.Quote
import com.mahimmazidul.tiringbiring.core.domain.model.Reminder
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.model.TaskSummary
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingBirthday
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveDailyQuoteUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveOpenTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTaskSummaryUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTimerHistoryUseCase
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
    observeUpcomingReminders: ObserveUpcomingRemindersUseCase,
    observeTimerHistory: ObserveTimerHistoryUseCase,
    observeUpcomingBirthdays: ObserveUpcomingBirthdaysUseCase,
) {

    val day: Flow<TodaySnapshot> = combine(
        combine(
            observeUserSettings(),
            observeTaskSummary(),
            observeDailyQuote(),
            observeOpenTasks(),
            observeUpcomingReminders(),
        ) { settings, summary, quote, openTasks, reminders ->
            Plan(
                displayName = settings.displayName,
                summary = summary,
                quote = quote,
                openTasks = openTasks,
                nextReminder = reminders.firstOrNull(),
            )
        },
        observeTimerHistory.focusSessionsToday(),
        observeUpcomingBirthdays(),
    ) { plan, sessions, birthdays ->
        TodaySnapshot(
            displayName = plan.displayName,
            summary = plan.summary,
            quote = plan.quote,
            openTasks = plan.openTasks,
            nextReminder = plan.nextReminder,
            focusMillisToday = sessions.sumOf { session -> session.actual.toMillis() },
            focusSessionsToday = sessions.size,
            nextBirthday = birthdays.firstOrNull(),
        )
    }

    /** The five reads that describe the plan for the day, before the timer and the people join. */
    private data class Plan(
        val displayName: String,
        val summary: TaskSummary,
        val quote: Quote?,
        val openTasks: List<Task>,
        val nextReminder: Reminder?,
    )
}

/** One reading of the day, as the screen wants it. */
data class TodaySnapshot(
    val displayName: String,
    val summary: TaskSummary,
    val quote: Quote?,
    val openTasks: List<Task>,
    val nextReminder: Reminder?,
    val focusMillisToday: Long,
    val focusSessionsToday: Int,
    val nextBirthday: UpcomingBirthday?,
)
