package com.mahimmazidul.tiringbiring.feature.tasks.presentation.paste

import java.time.LocalDate
import java.time.LocalTime

/**
 * What the paste screen is holding.
 *
 * The pasted text is the source of truth and the rows are derived from it, so a line the parser read
 * wrongly is fixed by editing the text and letting it read again — there is no second copy of the
 * routine to fall out of step with the first.
 */
data class PasteUiState(
    val text: String = "",
    val rows: List<PasteRow> = emptyList(),
    val isSaving: Boolean = false,
    val addedTasks: Int? = null,
    val addedReminders: Int = 0,
) {
    val included: List<PasteRow> get() = rows.filter { it.isIncluded }
    val canAdd: Boolean get() = !isSaving && addedTasks == null && included.isNotEmpty()
    val isEmptyText: Boolean get() = text.isBlank()
    val foundNothing: Boolean get() = text.isNotBlank() && rows.isEmpty()
}

/** One line of the routine, as the preview shows it. */
data class PasteRow(
    val id: Int,
    val subject: String,
    val day: LocalDate,
    val time: LocalTime?,
    val isIncluded: Boolean = true,
    val raw: String = "",
) {
    val hasTime: Boolean get() = time != null
}
