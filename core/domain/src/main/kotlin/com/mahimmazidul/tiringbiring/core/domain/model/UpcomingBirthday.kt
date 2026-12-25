package com.mahimmazidul.tiringbiring.core.domain.model

import java.time.LocalDate

data class UpcomingBirthday(
    val person: Person,
    val date: LocalDate,
    val daysAway: Long,
    val ageTurning: Int?,
)
