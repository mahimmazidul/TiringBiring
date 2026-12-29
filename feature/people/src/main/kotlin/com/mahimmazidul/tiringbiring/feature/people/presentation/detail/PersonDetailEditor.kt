package com.mahimmazidul.tiringbiring.feature.people.presentation.detail

import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import com.mahimmazidul.tiringbiring.core.domain.usecase.DeletePersonUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.UpsertPersonUseCase
import com.mahimmazidul.tiringbiring.feature.people.presentation.PeopleIntent
import com.mahimmazidul.tiringbiring.feature.people.presentation.PersonEditor
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * The edit sheet on somebody's own screen. It keeps the sheet's draft, writes it back through the
 * same use case the grid uses, and owns the two verbs that are about the record rather than about
 * the fields: opening it filled in, and forgetting the person outright.
 *
 * It sits apart from the view model because the screen's view model was carrying the person, the
 * moments, the composer, the reminder and the clock already.
 */
class PersonDetailEditor(
    private val personId: String,
    private val personRepository: PersonRepository,
    private val upsertPerson: UpsertPersonUseCase,
    private val deletePerson: DeletePersonUseCase,
    private val scope: CoroutineScope,
    private val onForgotten: () -> Unit,
) {

    private val mutableState = MutableStateFlow<PersonEditor?>(null)

    /** Null means the sheet is closed. */
    val state: StateFlow<PersonEditor?> = mutableState.asStateFlow()

    fun open() {
        scope.launch {
            val person = personRepository.findPerson(personId) ?: return@launch
            mutableState.value = person.toEditor()
        }
    }

    fun onIntent(intent: PeopleIntent) {
        when (intent) {
            is PeopleIntent.NameChanged -> change { it.copy(name = intent.value) }
            is PeopleIntent.RelationshipChanged -> change { it.copy(relationship = intent.value) }
            is PeopleIntent.BirthdayChanged -> change { it.copy(birthdayText = intent.value) }
            is PeopleIntent.BirthYearChanged -> change { it.copy(birthYearText = intent.value) }
            is PeopleIntent.NotesChanged -> change { it.copy(notes = intent.value) }
            is PeopleIntent.AnniversaryChanged -> change { it.copy(anniversaryText = intent.value) }
            is PeopleIntent.AnniversaryYearChanged ->
                change { it.copy(anniversaryYearText = intent.value) }
            is PeopleIntent.CadenceChanged -> change { it.copy(cadenceDays = intent.days) }
            is PeopleIntent.AccentChanged -> change { it.copy(accent = intent.accent) }
            is PeopleIntent.PhotoChanged -> change { it.copy(photoPath = intent.photoPath) }
            PeopleIntent.Save -> save()
            PeopleIntent.CloseEditor -> mutableState.value = null
            else -> Unit
        }
    }

    /** Forgetting a person takes their moments with them, and hands the screen back to the grid. */
    fun forget() {
        scope.launch {
            deletePerson(personId)
            mutableState.value = null
            onForgotten()
        }
    }

    private fun change(transform: (PersonEditor) -> PersonEditor) {
        val current = mutableState.value ?: return
        mutableState.value = transform(current)
    }

    private fun save() {
        val draftSource = mutableState.value ?: return
        if (!draftSource.canSave) return

        scope.launch {
            upsertPerson(draft = draftSource.toDraft(), personId = draftSource.personId)
            mutableState.value = null
        }
    }

    private fun Person.toEditor(): PersonEditor = PersonEditor(
        personId = id,
        name = name,
        relationship = relationship.orEmpty(),
        birthdayText = birthday?.let { "${it.monthValue}/${it.dayOfMonth}" }.orEmpty(),
        birthYearText = birthYear?.toString().orEmpty(),
        anniversaryText = anniversary?.let { "${it.monthValue}/${it.dayOfMonth}" }.orEmpty(),
        anniversaryYearText = anniversaryYear?.toString().orEmpty(),
        cadenceDays = contactCadenceDays,
        accent = accent,
        photoPath = photoPath,
        notes = notes.orEmpty(),
    )
}

/**
 * Builds an editor for one screen. It exists so the detail view model takes a single collaborator
 * where it used to take the upsert and delete use cases plus their own state.
 */
class PersonEditorFactory @Inject constructor(
    private val personRepository: PersonRepository,
    private val upsertPerson: UpsertPersonUseCase,
    private val deletePerson: DeletePersonUseCase,
) {

    fun create(personId: String, scope: CoroutineScope, onForgotten: () -> Unit): PersonDetailEditor =
        PersonDetailEditor(
            personId = personId,
            personRepository = personRepository,
            upsertPerson = upsertPerson,
            deletePerson = deletePerson,
            scope = scope,
            onForgotten = onForgotten,
        )
}
