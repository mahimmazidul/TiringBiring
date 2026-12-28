package com.mahimmazidul.tiringbiring.core.domain.model

import java.time.Instant
import java.time.MonthDay

/**
 * Someone worth remembering: a friend, a sibling, a mentor. The [contactCadenceDays] field is
 * the promise you made to yourself ("we talk every two weeks"); the care engine turns it into
 * the "haven't talked in a while" list.
 */
data class Person(
    val id: String,
    val name: String,
    val relationship: String? = null,
    val birthday: MonthDay? = null,
    val birthYear: Int? = null,
    /** The day they married you, or met you — a second date worth a row on the calendar. */
    val anniversary: MonthDay? = null,
    val anniversaryYear: Int? = null,
    /** What the anniversary is called: "married", "met", "started". */
    val anniversaryLabel: String? = null,
    val lastContactedAt: Instant? = null,
    val contactCadenceDays: Int? = null,
    val accent: PersonAccent = PersonAccent.SAGE,
    /** A square JPEG-ish crop in the app's own files directory; null means use the monogram. */
    val photoPath: String? = null,
    val notes: String? = null,
    val isArchived: Boolean = false,
    val createdAt: Instant,
    val updatedAt: Instant,
)
