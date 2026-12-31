package com.mahimmazidul.tiringbiring.core.domain.model

import java.time.LocalDate

/**
 * A moment somebody wrote down that has not happened yet — a trip, an exam, a wedding in March —
 * with the person it belongs to and how many days of waiting are left.
 */
data class UpcomingMoment(
    val person: Person,
    val moment: PersonMoment,
    val date: LocalDate,
    val daysAway: Long,
)
