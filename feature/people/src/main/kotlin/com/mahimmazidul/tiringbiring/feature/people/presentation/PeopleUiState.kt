package com.mahimmazidul.tiringbiring.feature.people.presentation

import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.PersonAccent
import com.mahimmazidul.tiringbiring.core.domain.model.PersonDraft
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingBirthday
import java.time.MonthDay

data class PeopleUiState(
    val cards: List<PersonCardUi> = emptyList(),
    val reachOut: List<PersonCardUi> = emptyList(),
    val birthdays: List<UpcomingBirthday> = emptyList(),
    /** People who were archived: still here, and one tap from coming back. */
    val archived: List<Person> = emptyList(),
    val isLoading: Boolean = true,
    val editor: PersonEditor? = null,
) {
    val isEmpty: Boolean get() = !isLoading && cards.isEmpty()

    val hasReachOut: Boolean get() = reachOut.isNotEmpty()

    val hasArchived: Boolean get() = archived.isNotEmpty()
}

/** One person as the grid needs them: the record, how long it has been, and how late that is. */
data class PersonCardUi(
    val person: Person,
    val sinceContact: SinceContact,
    val overdueDays: Long,
)

sealed interface SinceContact {
    data object Today : SinceContact

    data object Yesterday : SinceContact

    data class DaysAgo(val days: Long) : SinceContact

    data object Never : SinceContact
}

/** The add/edit sheet. Null means the sheet is closed. */
data class PersonEditor(
    val personId: String? = null,
    val name: String = "",
    val relationship: String = "",
    val birthdayText: String = "",
    /** The year inside a birthday. Kept out of [birthdayText] so a half-typed date is still a date. */
    val birthYearText: String = "",
    val anniversaryText: String = "",
    val anniversaryYearText: String = "",
    val cadenceDays: Int? = DEFAULT_CADENCE_DAYS,
    val accent: PersonAccent = PersonAccent.SAGE,
    /** Path in the app's own files directory, or null for the monogram. */
    val photoPath: String? = null,
    val notes: String = "",
) {
    val isEditing: Boolean get() = personId != null

    val canSave: Boolean get() = name.isNotBlank()

    /**
     * Accepts `M/D`, `MM/DD` or `MM-DD`. Anything else (including a half-typed date) is treated
     * as "no birthday", which is why the sheet never blocks on it.
     */
    fun parsedBirthday(): MonthDay? = parseMonthDay(birthdayText)

    fun isBirthdayUnreadable(): Boolean = birthdayText.isNotBlank() && parsedBirthday() == null

    /** The same lenient reading as the birthday: `12/3`, `12-03` or nothing at all. */
    fun parsedAnniversary(): MonthDay? = parseMonthDay(anniversaryText)

    fun isAnniversaryUnreadable(): Boolean =
        anniversaryText.isNotBlank() && parsedAnniversary() == null

    fun parsedAnniversaryYear(): Int? = anniversaryYearText.trim().toIntOrNull()

    /** A year is optional and four digits; anything else is treated as not given. */
    fun parsedBirthYear(): Int? = birthYearText.trim()
        .takeIf { text -> text.length == YEAR_DIGITS }
        ?.toIntOrNull()

    fun toDraft(): PersonDraft = PersonDraft(
        name = name,
        relationship = relationship,
        birthday = parsedBirthday(),
        birthYear = parsedBirthYear(),
        anniversary = parsedAnniversary(),
        anniversaryYear = parsedAnniversaryYear(),
        contactCadenceDays = cadenceDays,
        accent = accent,
        photoPath = photoPath,
        notes = notes,
    )

    companion object {
        const val DEFAULT_CADENCE_DAYS = 30

        private const val MONTH_DAY_PARTS = 2
        private const val YEAR_DIGITS = 4

        /** `M/D`, `MM/DD` or `MM-DD`; anything else, including a half-typed date, is nothing. */
        private fun parseMonthDay(text: String): MonthDay? {
            val parts = text.trim().split('/', '-').mapNotNull { it.trim().toIntOrNull() }
            if (parts.size != MONTH_DAY_PARTS) return null

            return runCatching { MonthDay.of(parts[0], parts[1]) }.getOrNull()
        }
    }
}

sealed interface PeopleIntent {
    data object AddPerson : PeopleIntent

    data class EditPerson(val personId: String) : PeopleIntent

    data object CloseEditor : PeopleIntent

    data class NameChanged(val value: String) : PeopleIntent

    data class RelationshipChanged(val value: String) : PeopleIntent

    data class BirthdayChanged(val value: String) : PeopleIntent

    data class BirthYearChanged(val value: String) : PeopleIntent

    data class NotesChanged(val value: String) : PeopleIntent

    data class AnniversaryChanged(val value: String) : PeopleIntent

    data class AnniversaryYearChanged(val value: String) : PeopleIntent

    data class CadenceChanged(val days: Int?) : PeopleIntent

    data class AccentChanged(val accent: PersonAccent) : PeopleIntent

    data class PhotoChanged(val photoPath: String?) : PeopleIntent

    data object Save : PeopleIntent

    data class MarkContacted(val personId: String) : PeopleIntent

    data class Archive(val personId: String) : PeopleIntent

    data class Restore(val personId: String) : PeopleIntent
}
