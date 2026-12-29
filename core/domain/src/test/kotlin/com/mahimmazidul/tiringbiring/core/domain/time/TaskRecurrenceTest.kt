package com.mahimmazidul.tiringbiring.core.domain.time

import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.domain.model.RepeatRule
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import org.junit.jupiter.api.Test

/**
 * The rules a task can come back by, and the arithmetic behind them. These are the cases that are
 * easy to get subtly wrong — a count that drifts, a cycle that rests on the wrong day, a task that
 * lands on a day before it existed — so they are written out one by one.
 */
class TaskRecurrenceTest {

    private val zone: ZoneId = ZoneId.of("Asia/Dhaka")

    /** A Friday at six in the evening: the anchor every case below counts from. */
    private val anchorDay: LocalDate = LocalDate.of(2026, 12, 25)
    private val anchor: Instant = anchorDay.atTime(EVENING_HOUR, 0).atZone(zone).toInstant()

    private fun task(rule: RepeatRule, dueAt: Instant? = anchor) = Task(
        id = "task",
        title = "Water the plants",
        dueAt = dueAt,
        repeat = rule,
        createdAt = anchor,
        updatedAt = anchor,
    )

    @Test
    fun `a one-off is due on its own day and never comes back`() {
        val once = task(RepeatRule.Once)

        assertThat(TaskRecurrence.occursOn(once, anchorDay, zone)).isTrue()
        assertThat(TaskRecurrence.occursOn(once, anchorDay.plusDays(ONE_DAY), zone)).isFalse()
        assertThat(TaskRecurrence.nextDue(once, anchor, zone)).isNull()
    }

    @Test
    fun `a task with no day at all is due on no day`() {
        val undated = task(RepeatRule.Once, dueAt = null)

        assertThat(TaskRecurrence.occursOn(undated, anchorDay, zone)).isFalse()
        assertThat(TaskRecurrence.dueDates(undated, anchorDay, anchorDay.plusDays(WEEK), zone)).isEmpty()
    }

    @Test
    fun `every day fills the whole window`() {
        val daily = task(RepeatRule.Every(DAILY))

        val window = TaskRecurrence.dueDates(daily, anchorDay, anchorDay.plusDays(WEEK), zone)

        assertThat(window).hasSize(DAYS_IN_WINDOW)
    }

    @Test
    fun `every third day keeps its count from the day it is due`() {
        val everyThird = task(RepeatRule.Every(THIRD_DAY))

        assertThat(TaskRecurrence.occursOn(everyThird, anchorDay, zone)).isTrue()
        assertThat(TaskRecurrence.occursOn(everyThird, anchorDay.plusDays(ONE_DAY), zone)).isFalse()
        assertThat(TaskRecurrence.occursOn(everyThird, anchorDay.plusDays(2), zone)).isFalse()
        assertThat(TaskRecurrence.occursOn(everyThird, anchorDay.plusDays(THIRD_DAY.toLong()), zone)).isTrue()
        assertThat(TaskRecurrence.occursOn(everyThird, anchorDay.plusDays(6), zone)).isTrue()
    }

    @Test
    fun `a run of three days and a rest of two fills a week that way`() {
        val cycle = task(RepeatRule.Cycle(on = RUN, off = REST))

        val marks = (0L..WEEK).map { offset ->
            TaskRecurrence.occursOn(cycle, anchorDay.plusDays(offset), zone)
        }

        assertThat(marks).containsExactly(true, true, true, false, false, true, true).inOrder()
    }

    @Test
    fun `weekdays come back on those weekdays and on no others`() {
        val mondays = task(RepeatRule.Weekdays(setOf(DayOfWeek.MONDAY)))

        assertThat(TaskRecurrence.occursOn(mondays, anchorDay, zone)).isFalse()
        assertThat(TaskRecurrence.occursOn(mondays, anchorDay.plusDays(MONDAY_OFFSET), zone)).isTrue()
    }

    @Test
    fun `the next due keeps the hour the task already had`() {
        val next = TaskRecurrence.nextDue(task(RepeatRule.Every(THIRD_DAY)), anchor, zone)

        assertThat(next?.atZone(zone)?.toLocalDate()).isEqualTo(anchorDay.plusDays(THIRD_DAY.toLong()))
        assertThat(next?.atZone(zone)?.toLocalTime()).isEqualTo(LocalTime.of(EVENING_HOUR, 0))
    }

    @Test
    fun `a daily task finished late at night still lands on tomorrow`() {
        val late = anchorDay.atTime(LATE_HOUR, HALF_PAST).atZone(zone).toInstant()

        val next = TaskRecurrence.nextDue(task(RepeatRule.Every(DAILY)), late, zone)

        assertThat(next?.atZone(zone)?.toLocalDate()).isEqualTo(anchorDay.plusDays(ONE_DAY))
    }

    @Test
    fun `nothing is due before the day the rule started counting`() {
        val daily = task(RepeatRule.Every(DAILY))

        assertThat(TaskRecurrence.occursOn(daily, anchorDay.minusDays(ONE_DAY), zone)).isFalse()
        assertThat(TaskRecurrence.dueDates(daily, anchorDay.minusDays(WEEK), anchorDay, zone))
            .containsExactly(anchorDay)
    }

    @Test
    fun `an undated repeating task counts from the day it was made`() {
        val undated = task(RepeatRule.Every(2), dueAt = null)

        assertThat(TaskRecurrence.anchor(undated, zone)).isEqualTo(anchorDay)
        assertThat(TaskRecurrence.occursOn(undated, anchorDay.plusDays(2), zone)).isTrue()
        assertThat(TaskRecurrence.occursOn(undated, anchorDay.plusDays(ONE_DAY), zone)).isFalse()
    }

    @Test
    fun `a day turned into an instant keeps an evening call in the evening`() {
        val evening = task(RepeatRule.Weekdays(setOf(DayOfWeek.MONDAY)))

        val moved = TaskRecurrence.instantOn(evening, anchorDay.plusDays(MONDAY_OFFSET), zone)

        assertThat(moved.atZone(zone).toLocalTime()).isEqualTo(LocalTime.of(EVENING_HOUR, 0))
    }

    @Test
    fun `a day with no task behind it lands in the morning`() {
        val morning = TaskRecurrence.instantOn(task = null, date = anchorDay, zone = zone)

        assertThat(morning.atZone(zone).toLocalTime()).isEqualTo(LocalTime.of(DEFAULT_HOUR, 0))
    }

    private companion object {
        const val ONE_DAY = 1L
        const val WEEK = 6L
        const val DAYS_IN_WINDOW = 7
        const val DAILY = 1
        const val THIRD_DAY = 3
        const val RUN = 3
        const val REST = 2
        const val MONDAY_OFFSET = 3L
        const val EVENING_HOUR = 18
        const val LATE_HOUR = 23
        const val HALF_PAST = 30
        const val DEFAULT_HOUR = 9
    }
}
