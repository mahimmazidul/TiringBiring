package com.mahimmazidul.tiringbiring.core.domain.model

import java.time.MonthDay

/**
 * The editable fields of a person, as they arrive from a form. Keeping this separate from
 * [Person] means a create and an update carry the same shape, and the use case stays a single
 * argument.
 */
data class PersonDraft(
    val name: String,
    val relationship: String? = null,
    val birthday: MonthDay? = null,
    val birthYear: Int? = null,
    val anniversary: MonthDay? = null,
    val anniversaryYear: Int? = null,
    val contactCadenceDays: Int? = null,
    val accent: PersonAccent = PersonAccent.SAGE,
    val photoPath: String? = null,
    val notes: String? = null,
)
