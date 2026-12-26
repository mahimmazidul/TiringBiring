package com.mahimmazidul.tiringbiring.core.domain.model

import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** How a reminder comes back around. [NONE] fires once and is done. */
enum class ReminderRepeat {
    NONE,
    DAILY,
    WEEKLY,
    MONTHLY,
    ;

    val isRepeating: Boolean get() = this != NONE

    /** The next firing after [instant], or null when the reminder does not repeat. */
    fun nextAfter(instant: Instant, zone: ZoneId): Instant? = when (this) {
        NONE -> null
        DAILY -> instant.plus(DAYS_PER_STEP, ChronoUnit.DAYS)
        WEEKLY -> instant.plus(DAYS_PER_WEEK, ChronoUnit.DAYS)
        MONTHLY -> instant.atZone(zone).plusMonths(MONTHS_PER_STEP).toInstant()
    }

    private companion object {
        const val DAYS_PER_STEP = 1L
        const val DAYS_PER_WEEK = 7L
        const val MONTHS_PER_STEP = 1L
    }
}
