package com.mahimmazidul.tiringbiring.core.domain.time

import java.time.LocalDate
import java.time.MonthDay
import java.time.temporal.ChronoUnit

/**
 * Pure birthday arithmetic. A birthday is stored as a [MonthDay] without a year, so every
 * question is really "when does this happen next, relative to [from]".
 */
object BirthdayEngine {

    /**
     * The next time [birthday] comes around on or after [from]. February 29th resolves to the
     * last day of February in years without one, which is what `MonthDay.atYear` already does.
     */
    fun nextOccurrence(birthday: MonthDay, from: LocalDate): LocalDate {
        val thisYear = birthday.atYear(from.year)
        return if (thisYear.isBefore(from)) birthday.atYear(from.year + 1) else thisYear
    }

    fun daysUntil(birthday: MonthDay, from: LocalDate): Long =
        ChronoUnit.DAYS.between(from, nextOccurrence(birthday, from))

    fun isToday(birthday: MonthDay, from: LocalDate): Boolean = daysUntil(birthday, from) == 0L

    /** The age the person turns on the next occurrence, or null when the birth year is unknown. */
    fun ageTurning(birthday: MonthDay, birthYear: Int?, from: LocalDate): Int? {
        if (birthYear == null) return null
        val age = nextOccurrence(birthday, from).year - birthYear
        return age.takeIf { it > 0 }
    }
}
