package com.mahimmazidul.tiringbiring.feature.reminders.presentation

import com.mahimmazidul.tiringbiring.core.domain.model.Reminder
import com.mahimmazidul.tiringbiring.core.domain.model.Task

data class RemindersUiState(
    val input: String = "",
    val preview: ReminderPreview? = null,
    val upcoming: List<Reminder> = emptyList(),
    val missed: List<Task> = emptyList(),
    val isLoading: Boolean = true,
) {
    val canSave: Boolean get() = preview != null

    val hasMissed: Boolean get() = missed.isNotEmpty()

    val isEmpty: Boolean get() = !isLoading && upcoming.isEmpty() && !hasMissed
}

/** What the smart input understood, ready to show back to the person typing. */
data class ReminderPreview(
    val title: String,
    val whenLabel: String,
    val repeatLabel: String?,
    val matchedTime: Boolean,
)

sealed interface RemindersIntent {
    data class InputChanged(val value: String) : RemindersIntent

    data object Save : RemindersIntent

    data class Complete(val reminderId: String) : RemindersIntent

    data class Snooze(val reminderId: String) : RemindersIntent

    data class Delete(val reminderId: String) : RemindersIntent
}
