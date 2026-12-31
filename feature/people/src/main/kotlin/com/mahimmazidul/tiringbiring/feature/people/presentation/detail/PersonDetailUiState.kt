package com.mahimmazidul.tiringbiring.feature.people.presentation.detail

import com.mahimmazidul.tiringbiring.core.domain.model.MomentKind
import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.PersonMoment
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingBirthday
import com.mahimmazidul.tiringbiring.feature.people.presentation.PersonEditor
import com.mahimmazidul.tiringbiring.feature.people.presentation.SinceContact
import java.time.LocalDate

object PersonDetailArgs {
    const val PERSON_ID = "personId"
    const val ROUTE = "people/detail/{$PERSON_ID}"

    fun route(personId: String): String = "people/detail/$personId"
}

data class PersonDetailUiState(
    val isLoading: Boolean = true,
    val person: Person? = null,
    val sinceContact: SinceContact = SinceContact.Never,
    val overdueDays: Long = 0,
    val nextBirthday: UpcomingBirthday? = null,
    val moments: List<PersonMoment> = emptyList(),
    val composer: MomentComposer = MomentComposer(),
    val reminderScheduled: Boolean = false,
    /** The edit sheet, open on this person. Null means it is closed. */
    val editor: PersonEditor? = null,
    /** Today, from the app's clock, so the composer and the timeline agree on what "today" is. */
    val today: LocalDate = LocalDate.now(),
) {
    val daysSinceContact: Long? get() = (sinceContact as? SinceContact.DaysAgo)?.days

    val isOverdue: Boolean get() = overdueDays > 0
}

/** The little "add a moment" form under the timeline. */
data class MomentComposer(
    val isOpen: Boolean = false,
    val kind: MomentKind = MomentKind.NOTE,
    val note: String = "",
    /** The day it happened, or the day it will. Null means today, which is most of them. */
    val date: LocalDate? = null,
) {
    val canSave: Boolean get() = note.isNotBlank()
}

sealed interface PersonDetailEvent {
    data object Archived : PersonDetailEvent

    /** The person is gone, moments and all, so the screen has nothing left to show. */
    data object Deleted : PersonDetailEvent
}
