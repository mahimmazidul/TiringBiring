package com.mahimmazidul.tiringbiring.core.domain.time

import com.mahimmazidul.tiringbiring.core.domain.model.RepeatRule
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * When a task is due, in one place: the board, the calendar and the tick that rolls a repeating
 * task forward all ask this object rather than doing their own date arithmetic.
 *
 * A repeating task counts from the day it is due, or from the day it was made if it has no date.
 * That anchor is what keeps "every third day" on the same third day after the task has come back
 * a dozen times: each new copy carries the day it landed on, so the count never drifts.
 */
object TaskRecurrence {

    /** The day a task counts its repeats from. */
    fun anchor(task: Task, zone: ZoneId = ZoneId.systemDefault()): LocalDate =
        task.dueAt?.atZone(zone)?.toLocalDate() ?: task.createdAt.atZone(zone).toLocalDate()

    /**
     * Whether this task is due on that day. A one-off is due on its own day and no other, and a
     * task with no day at all is due on none — it lives on the board, not on a calendar.
     */
    fun occursOn(task: Task, date: LocalDate, zone: ZoneId = ZoneId.systemDefault()): Boolean {
        val rule = task.repeat
        if (rule == RepeatRule.Once) {
            return task.dueAt != null && date == anchor(task, zone)
        }
        return fallsOn(rule, date, anchor(task, zone))
    }

    /**
     * The instant this task is next due after now, or null when it does not come back. It keeps
     * the hour of the day the task already had, so an evening call stays an evening call.
     */
    fun nextDue(task: Task, now: Instant, zone: ZoneId = ZoneId.systemDefault()): Instant? {
        val rule = task.repeat
        if (rule == RepeatRule.Once) return null

        val today = now.atZone(zone).toLocalDate()
        val anchor = anchor(task, zone)
        val time = task.dueAt?.atZone(zone)?.toLocalTime() ?: DEFAULT_TIME
        var candidate = if (anchor.isAfter(today)) anchor else today

        repeat(LOOKAHEAD_DAYS) {
            candidate = candidate.plusDays(ONE_DAY)
            if (fallsOn(rule, candidate, anchor)) {
                return candidate.atTime(time).atZone(zone).toInstant()
            }
        }
        return null
    }

    /**
     * Every day in a window that this task is due on, in order — what a calendar marks. A window
     * wider than a couple of years is treated as a mistake and cut short rather than walked.
     */
    fun dueDates(
        task: Task,
        from: LocalDate,
        to: LocalDate,
        zone: ZoneId = ZoneId.systemDefault(),
    ): List<LocalDate> {
        val last = if (ChronoUnit.DAYS.between(from, to) > MAX_WINDOW_DAYS) {
            from.plusDays(MAX_WINDOW_DAYS)
        } else {
            to
        }

        val dates = mutableListOf<LocalDate>()
        var date = from
        while (!date.isAfter(last)) {
            if (occursOn(task, date, zone)) dates += date
            date = date.plusDays(ONE_DAY)
        }
        return dates
    }

    /**
     * The instant a day means for a task: the hour it already had, or nine in the morning when the
     * task has no hour yet. Every screen that turns a picked day into a due date comes through
     * here, so a task chosen on the calendar lands at the same hour as one typed into the sheet.
     */
    fun instantOn(
        task: Task?,
        date: LocalDate,
        zone: ZoneId = ZoneId.systemDefault(),
    ): Instant {
        val time = task?.dueAt?.atZone(zone)?.toLocalTime() ?: DEFAULT_TIME
        return date.atTime(time).atZone(zone).toInstant()
    }

    /** The shape of a rule on a day, counted from its anchor. */
    private fun fallsOn(rule: RepeatRule, date: LocalDate, anchor: LocalDate): Boolean {
        if (date.isBefore(anchor)) return false
        val elapsed = ChronoUnit.DAYS.between(anchor, date)

        return when (rule) {
            RepeatRule.Once -> elapsed == 0L
            is RepeatRule.Weekdays -> date.dayOfWeek in rule.days
            is RepeatRule.Every -> elapsed % rule.days == 0L
            is RepeatRule.Cycle -> elapsed % (rule.on + rule.off) < rule.on.toLong()
        }
    }

    private val DEFAULT_TIME: LocalTime = LocalTime.of(DEFAULT_HOUR, 0)
    private const val DEFAULT_HOUR = 9
    private const val ONE_DAY = 1L

    /** A rule can step at most [RepeatRule.MAX_STEP_DAYS], so this always finds the next one. */
    private const val LOOKAHEAD_DAYS = RepeatRule.MAX_STEP_DAYS + 8

    /** Two years of days: the widest window a calendar has any business asking about. */
    private const val MAX_WINDOW_DAYS = 730L
}
