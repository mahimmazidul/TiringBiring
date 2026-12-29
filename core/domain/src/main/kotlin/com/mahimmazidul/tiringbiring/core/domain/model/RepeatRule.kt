package com.mahimmazidul.tiringbiring.core.domain.model

import java.time.DayOfWeek

/**
 * How a task comes back. Most tasks come back never, and the three ways one can are the three
 * shapes a life actually repeats in: certain days of the week (the Friday call), a count of days
 * (every third day, which is every day when the count is one), and a run followed by a rest
 * (three days on and two off, which is how a training week is written).
 */
sealed interface RepeatRule {

    /** It happens once and it is finished. */
    data object Once : RepeatRule

    /** The same days every week. An empty set is not a rule, so [of] never builds one. */
    data class Weekdays(val days: Set<DayOfWeek>) : RepeatRule

    /** Every n-th day, counted from the day the task is due. One is every day. */
    data class Every(val days: Int) : RepeatRule

    /** A run of days and then a rest, counted from the day the task is due. */
    data class Cycle(val on: Int, val off: Int) : RepeatRule

    companion object {

        /** The widest run this app will look ahead for, so a rule can never loop forever. */
        const val MAX_STEP_DAYS = 90

        /**
         * One rule out of the three numbers and the weekday set a row stores, ignoring whatever
         * is not a rule: no days and no counts is [Once], and a run of zero days is nothing.
         */
        fun of(
            days: Set<DayOfWeek> = emptySet(),
            every: Int = 0,
            on: Int = 0,
            off: Int = 0,
        ): RepeatRule = when {
            days.isNotEmpty() -> Weekdays(days)
            every in 1..MAX_STEP_DAYS -> Every(every)
            on > 0 && off > 0 && on + off <= MAX_STEP_DAYS -> Cycle(on, off)
            else -> Once
        }
    }
}

/** True when finishing this task should put another one on the board. */
val RepeatRule.repeats: Boolean get() = this != RepeatRule.Once
