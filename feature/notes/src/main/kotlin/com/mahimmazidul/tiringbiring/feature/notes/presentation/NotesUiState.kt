package com.mahimmazidul.tiringbiring.feature.notes.presentation

import com.mahimmazidul.tiringbiring.core.domain.usecase.ClearScope
import java.time.LocalDate
import java.time.LocalTime

/**
 * What the notes screen is holding.
 *
 * [draft] and [editing] are two different things on purpose: the field at the top writes a new line,
 * and a line already written is edited where it sits. Keeping them apart is why saving an edit never
 * loses a draft that was half typed.
 */
data class NotesUiState(
    val isLoading: Boolean = true,
    val days: List<NoteDay> = emptyList(),
    val today: LocalDate = LocalDate.now(),
    val draft: String = "",
    val editing: EditingNote? = null,
    /** Set when a clear action is waiting for a yes, with the count it would take. */
    val confirmClear: PendingClear? = null,
    val message: String? = null,
) {
    val isEmpty: Boolean get() = !isLoading && days.isEmpty()
    val totalCount: Int get() = days.sumOf { it.notes.size }
    val canAdd: Boolean get() = draft.isNotBlank()
}

/** A day and the lines written on it, newest line first. */
data class NoteDay(
    val day: LocalDate,
    val notes: List<NoteLine>,
    val isToday: Boolean,
)

/** A line, ready to draw: the time it was written and the words themselves. */
data class NoteLine(
    val id: String,
    val text: String,
    val time: LocalTime,
)

data class EditingNote(
    val id: String,
    val text: String,
)

/** Which clear action is being asked about, and how many notes it would take. */
data class PendingClear(
    val scope: ClearScope,
    val count: Int,
)
