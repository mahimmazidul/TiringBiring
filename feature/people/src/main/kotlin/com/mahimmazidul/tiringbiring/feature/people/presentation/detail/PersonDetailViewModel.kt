package com.mahimmazidul.tiringbiring.feature.people.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.model.MomentKind
import com.mahimmazidul.tiringbiring.core.domain.model.ParsedReminder
import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.ReminderRepeat
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingBirthday
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonMomentRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import com.mahimmazidul.tiringbiring.core.domain.time.BirthdayEngine
import com.mahimmazidul.tiringbiring.core.domain.time.CareEngine
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.usecase.AddPersonMomentUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.CreateReminderUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.MarkPersonContactedUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObservePersonMomentsUseCase
import com.mahimmazidul.tiringbiring.feature.people.presentation.SinceContact
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class PersonDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val personRepository: PersonRepository,
    private val momentRepository: PersonMomentRepository,
    private val markContacted: MarkPersonContactedUseCase,
    private val addMoment: AddPersonMomentUseCase,
    observeMoments: ObservePersonMomentsUseCase,
    private val createReminder: CreateReminderUseCase,
    editorFactory: PersonEditorFactory,
    private val clockProvider: ClockProvider,
) : ViewModel() {

    private val personId: String = checkNotNull(savedStateHandle[PersonDetailArgs.PERSON_ID])
    private val composer = MutableStateFlow(MomentComposer())
    private val reminderScheduled = MutableStateFlow(false)

    private val events = Channel<PersonDetailEvent>(Channel.BUFFERED)
    val eventFlow: Flow<PersonDetailEvent> = events.receiveAsFlow()

    /** The edit sheet for this person: opening it, changing fields, saving, forgetting. */
    val personEditor: PersonDetailEditor = editorFactory.create(
        personId = personId,
        scope = viewModelScope,
        onForgotten = { events.trySend(PersonDetailEvent.Deleted) },
    )

    val uiState: StateFlow<PersonDetailUiState> = combine(
        personRepository.observePerson(personId),
        observeMoments(personId),
        combine(composer, reminderScheduled, personEditor.state) { composerState, scheduled, openEditor ->
            Triple(composerState, scheduled, openEditor)
        },
    ) { person, moments, panel ->
        val today = clockProvider.today()
        val zone = clockProvider.zone()

        PersonDetailUiState(
            isLoading = false,
            person = person,
            sinceContact = person.toSinceContact(today, zone),
            overdueDays = person?.let { CareEngine.overdueDays(it, today, zone) } ?: 0,
            nextBirthday = person.toNextBirthday(today),
            moments = moments,
            composer = panel.first,
            reminderScheduled = panel.second,
            editor = panel.third,
            today = today,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = PersonDetailUiState(),
    )

    fun onMarkContacted() {
        viewModelScope.launch { markContacted(personId) }
    }

    fun onOpenComposer() {
        composer.value = composer.value.copy(isOpen = true)
    }

    fun onCloseComposer() {
        composer.value = MomentComposer()
    }

    fun onMomentKindChanged(kind: MomentKind) {
        composer.value = composer.value.copy(kind = kind)
    }

    /** The day the moment belongs to — behind today, or ahead of it. */
    fun onMomentDateChanged(date: LocalDate) {
        composer.value = composer.value.copy(date = date)
    }

    fun onMomentNoteChanged(note: String) {
        composer.value = composer.value.copy(note = note)
    }

    fun onSaveMoment() {
        val current = composer.value
        if (!current.canSave) return

        viewModelScope.launch {
            addMoment(personId = personId, kind = current.kind, note = current.note, on = current.date)
            composer.value = MomentComposer()
        }
    }

    fun onDeleteMoment(momentId: String) {
        viewModelScope.launch { momentRepository.deleteMoment(momentId) }
    }

    /** One reminder for tomorrow morning, so the nudge lives with the person, not in your head. */
    fun onRemindMe() {
        viewModelScope.launch {
            val person = personRepository.observePerson(personId).firstOrNull() ?: return@launch
            val remindAt = clockProvider.today()
                .plusDays(REMINDER_DAYS_AHEAD)
                .atTime(LocalTime.of(REMINDER_HOUR, REMINDER_MINUTE))
                .atZone(clockProvider.zone())
                .toInstant()

            createReminder(
                ParsedReminder(
                    title = REMIND_PREFIX + person.name,
                    remindAt = remindAt,
                    repeat = ReminderRepeat.NONE,
                    matchedTime = true,
                ),
            )
            reminderScheduled.value = true
        }
    }

    fun onArchive() {
        viewModelScope.launch {
            personRepository.setArchived(personId = personId, archived = true)
            events.send(PersonDetailEvent.Archived)
        }
    }

    private fun Person?.toSinceContact(today: LocalDate, zone: ZoneId): SinceContact {
        if (this == null) return SinceContact.Never

        return when (val label = CareEngine.lastContactedLabel(this, today, zone)) {
            CareEngine.ContactLabel.Today -> SinceContact.Today
            CareEngine.ContactLabel.Yesterday -> SinceContact.Yesterday
            is CareEngine.ContactLabel.DaysAgo -> SinceContact.DaysAgo(label.days)
            is CareEngine.ContactLabel.LongAgo -> SinceContact.DaysAgo(label.days)
            is CareEngine.ContactLabel.Never -> SinceContact.Never
        }
    }

    private fun Person?.toNextBirthday(today: LocalDate): UpcomingBirthday? {
        val birthday = this?.birthday ?: return null

        return UpcomingBirthday(
            person = this,
            date = BirthdayEngine.nextOccurrence(birthday, today),
            daysAway = BirthdayEngine.daysUntil(birthday, today),
            ageTurning = BirthdayEngine.ageTurning(birthday, this.birthYear, today),
        )
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val REMINDER_DAYS_AHEAD = 1L
        const val REMINDER_HOUR = 9
        const val REMINDER_MINUTE = 0
        const val REMIND_PREFIX = "Reach out to "
    }
}
