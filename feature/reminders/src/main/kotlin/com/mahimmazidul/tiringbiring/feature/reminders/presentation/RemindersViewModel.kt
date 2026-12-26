package com.mahimmazidul.tiringbiring.feature.reminders.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.model.ReminderRepeat
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.time.SmartReminderParser
import com.mahimmazidul.tiringbiring.core.domain.usecase.CompleteReminderUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.CreateReminderUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.DeleteReminderUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveMissedTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveUpcomingRemindersUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.SnoozeReminderUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class RemindersViewModel @Inject constructor(
    private val createReminder: CreateReminderUseCase,
    private val completeReminder: CompleteReminderUseCase,
    private val snoozeReminder: SnoozeReminderUseCase,
    private val deleteReminder: DeleteReminderUseCase,
    private val clockProvider: ClockProvider,
    observeUpcoming: ObserveUpcomingRemindersUseCase,
    observeMissedTasks: ObserveMissedTasksUseCase,
) : ViewModel() {

    private val input = MutableStateFlow("")

    val uiState: StateFlow<RemindersUiState> = combine(
        observeUpcoming(),
        observeMissedTasks(),
        input,
    ) { upcoming, missed, text ->
        RemindersUiState(
            input = text,
            preview = text.toPreview(),
            upcoming = upcoming,
            missed = missed,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = RemindersUiState(),
    )

    fun onIntent(intent: RemindersIntent) {
        when (intent) {
            is RemindersIntent.InputChanged -> input.value = intent.value
            RemindersIntent.Save -> save()
            is RemindersIntent.Complete -> launchAction { completeReminder(intent.reminderId) }
            is RemindersIntent.Snooze -> launchAction { snoozeReminder(intent.reminderId) }
            is RemindersIntent.Delete -> launchAction { deleteReminder(intent.reminderId) }
        }
    }

    private fun save() {
        val text = input.value
        val parsed = SmartReminderParser.parse(text, now()) ?: return

        viewModelScope.launch {
            createReminder(parsed)
            input.value = ""
        }
    }

    private fun launchAction(action: suspend () -> Unit) {
        viewModelScope.launch { action() }
    }

    private fun String.toPreview(): ReminderPreview? {
        val parsed = SmartReminderParser.parse(this, now()) ?: return null
        val whenLabel = Instant.ofEpochMilli(parsed.remindAt.toEpochMilli())
            .atZone(clockProvider.zone())
            .format(whenFormat)

        return ReminderPreview(
            title = parsed.title,
            whenLabel = whenLabel,
            repeatLabel = parsed.repeat.label(),
            matchedTime = parsed.matchedTime,
        )
    }

    private fun ReminderRepeat.label(): String? = when (this) {
        ReminderRepeat.NONE -> null
        ReminderRepeat.DAILY -> "every day"
        ReminderRepeat.WEEKLY -> "every week"
        ReminderRepeat.MONTHLY -> "every month"
    }

    private fun now(): ZonedDateTime = clockProvider.now().atZone(clockProvider.zone())

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        val whenFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE d MMM · HH:mm", Locale.UK)
    }
}
