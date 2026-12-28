package com.mahimmazidul.tiringbiring.core.domain.model

import java.time.Instant
import java.time.LocalDate

/**
 * A thing done most days, which is a different animal from a task: it is never finished, it is
 * only kept. [checked] is how many of the last seven days were ticked and [streak] how many days
 * in a row up to today (or yesterday, so a day is not lost before it has ended).
 */
data class Habit(
    val id: String,
    val name: String,
    val sortIndex: Double = 0.0,
    /** A habit you stopped keeping is put away, not erased: its week stays readable. */
    val isArchived: Boolean = false,
    val createdAt: Instant,
    val updatedAt: Instant,
)

/** One habit as a week of dots, which is how the drawing shows it. */
data class HabitWeek(
    val habit: Habit,
    val days: List<LocalDate>,
    val checked: Set<LocalDate>,
    val streak: Int,
) {
    fun isOn(day: LocalDate): Boolean = day in checked

    fun isCheckedToday(): Boolean = days.lastOrNull()?.let(::isOn) == true
}
