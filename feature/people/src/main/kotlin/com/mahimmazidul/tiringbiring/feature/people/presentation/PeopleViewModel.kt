package com.mahimmazidul.tiringbiring.feature.people.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import com.mahimmazidul.tiringbiring.core.domain.time.CareEngine
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.usecase.MarkPersonContactedUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveArchivedPeopleUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObservePeopleToReachUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObservePeopleUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveUpcomingBirthdaysUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.UpsertPersonUseCase
import java.time.LocalDate
import java.time.ZoneId
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class PeopleViewModel @Inject constructor(
    private val personRepository: PersonRepository,
    private val upsertPerson: UpsertPersonUseCase,
    private val markContacted: MarkPersonContactedUseCase,
    private val clockProvider: ClockProvider,
    observePeople: ObservePeopleUseCase,
    observeArchived: ObserveArchivedPeopleUseCase,
    observeReachOut: ObservePeopleToReachUseCase,
    observeBirthdays: ObserveUpcomingBirthdaysUseCase,
) : ViewModel() {

    private val editor = MutableStateFlow<PersonEditor?>(null)

    val uiState: StateFlow<PeopleUiState> = combine(
        observePeople(),
        observeReachOut(),
        observeBirthdays(),
        observeArchived(),
        editor,
    ) { people, reachOut, birthdays, archived, openEditor ->
        val today = clockProvider.today()
        val zone = clockProvider.zone()

        PeopleUiState(
            cards = people.map { person -> person.toCard(today, zone) },
            reachOut = reachOut.map { person -> person.toCard(today, zone) },
            birthdays = birthdays,
            archived = archived,
            isLoading = false,
            editor = openEditor,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = PeopleUiState(),
    )

    fun onIntent(intent: PeopleIntent) {
        when (intent) {
            PeopleIntent.AddPerson -> editor.value = PersonEditor()
            is PeopleIntent.EditPerson -> editPerson(intent.personId)
            PeopleIntent.CloseEditor -> editor.value = null
            PeopleIntent.Save -> save()
            is PeopleIntent.MarkContacted -> contact(intent.personId)
            is PeopleIntent.Archive -> archive(intent.personId)
            is PeopleIntent.Restore -> restore(intent.personId)
            else -> onFieldIntent(intent)
        }
    }

    /** Everything the editor's own fields can say. */
    private fun onFieldIntent(intent: PeopleIntent) {
        when (intent) {
            is PeopleIntent.NameChanged -> updateEditor { it.copy(name = intent.value) }
            is PeopleIntent.RelationshipChanged ->
                updateEditor { it.copy(relationship = intent.value) }
            is PeopleIntent.BirthdayChanged -> updateEditor { it.copy(birthdayText = intent.value) }
            is PeopleIntent.BirthYearChanged -> updateEditor { it.copy(birthYearText = intent.value) }
            is PeopleIntent.NotesChanged -> updateEditor { it.copy(notes = intent.value) }
            is PeopleIntent.AnniversaryChanged ->
                updateEditor { it.copy(anniversaryText = intent.value) }
            is PeopleIntent.AnniversaryYearChanged ->
                updateEditor { it.copy(anniversaryYearText = intent.value) }
            is PeopleIntent.CadenceChanged -> updateEditor { it.copy(cadenceDays = intent.days) }
            is PeopleIntent.AccentChanged -> updateEditor { it.copy(accent = intent.accent) }
            is PeopleIntent.PhotoChanged -> updateEditor { it.copy(photoPath = intent.photoPath) }
            else -> Unit
        }
    }

    private fun updateEditor(transform: (PersonEditor) -> PersonEditor) {
        val current = editor.value ?: return
        editor.value = transform(current)
    }

    private fun editPerson(personId: String) {
        viewModelScope.launch {
            val person = personRepository.findPerson(personId) ?: return@launch

            editor.value = PersonEditor(
                personId = person.id,
                name = person.name,
                relationship = person.relationship.orEmpty(),
                birthdayText = person.birthday?.let { "${it.monthValue}/${it.dayOfMonth}" }.orEmpty(),
                birthYearText = person.birthYear?.toString().orEmpty(),
                anniversaryText = person.anniversary
                    ?.let { "${it.monthValue}/${it.dayOfMonth}" }
                    .orEmpty(),
                anniversaryYearText = person.anniversaryYear?.toString().orEmpty(),
                cadenceDays = person.contactCadenceDays,
                accent = person.accent,
                photoPath = person.photoPath,
                notes = person.notes.orEmpty(),
            )
        }
    }

    private fun save() {
        val draftSource = editor.value ?: return
        if (!draftSource.canSave) return

        viewModelScope.launch {
            upsertPerson(draft = draftSource.toDraft(), personId = draftSource.personId)
            editor.value = null
        }
    }

    private fun contact(personId: String) {
        viewModelScope.launch { markContacted(personId) }
    }

    private fun archive(personId: String) {
        viewModelScope.launch { personRepository.setArchived(personId = personId, archived = true) }
    }

    /** Out of the drawer and back onto the grid, with everything else they had. */
    private fun restore(personId: String) {
        viewModelScope.launch { personRepository.setArchived(personId = personId, archived = false) }
    }

    private fun Person.toCard(today: LocalDate, zone: ZoneId): PersonCardUi {
        val label = CareEngine.lastContactedLabel(this, today, zone)
        val since = when (label) {
            CareEngine.ContactLabel.Today -> SinceContact.Today
            CareEngine.ContactLabel.Yesterday -> SinceContact.Yesterday
            is CareEngine.ContactLabel.DaysAgo -> SinceContact.DaysAgo(label.days)
            is CareEngine.ContactLabel.LongAgo -> SinceContact.DaysAgo(label.days)
            is CareEngine.ContactLabel.Never -> SinceContact.Never
        }

        return PersonCardUi(
            person = this,
            sinceContact = since,
            overdueDays = CareEngine.overdueDays(this, today, zone).coerceAtLeast(0L),
        )
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
