package com.mahimmazidul.tiringbiring.core.domain.model

import java.time.Instant
import java.time.LocalDate

/**
 * A single line about a day. Notes are not tasks and never become tasks: nothing is due, nothing is
 * overdue, and nothing is scored. That is the point of them.
 */
data class Note(
    val id: String,
    val text: String,
    /** The day the note belongs to, in the phone's own zone at the moment it was written. */
    val day: LocalDate,
    val createdAt: Instant,
    val updatedAt: Instant,
)
