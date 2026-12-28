package com.mahimmazidul.tiringbiring.core.domain.model

import java.time.LocalDate

/** The next time a couple's day comes round, and how many years it will be. */
data class UpcomingAnniversary(
    val person: Person,
    val date: LocalDate,
    val daysAway: Long,
    val years: Int?,
)
