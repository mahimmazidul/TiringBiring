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

    /** The next firing strictly after [instant], or null when the reminder does not repeat. */
    fun nextAfter(instant: Instant, zone: ZoneId): Instant? = when (this) {
        NONE -> null
        DAILY -> instant.plus(1, ChronoUnit.DAYS)
        WEEKLY -> instant.plus(7, ChronoUnit.DAYS)
        MONTHLY -> instant.atZone(zone).plusMonths(1).toInstant()
    }
}
