@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.core.domain.time

import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import org.junit.jupiter.api.Test

class MissedTaskEngineTest {

    private val zone = ZoneId.of("Asia/Dhaka")
    private val today = LocalDate.of(2026, 12, 25)

    @Test
    fun `a task due yesterday is missed`() {
        val task = task(dueAt = instantOf(LocalDate.of(2026, 12, 24), 18))

        assertThat(MissedTaskEngine.isMissed(task, today, zone)).isTrue()
    }

    @Test
    fun `a task due later today is not missed`() {
        val task = task(dueAt = instantOf(today, 23))

        assertThat(MissedTaskEngine.isMissed(task, today, zone)).isFalse()
    }

    @Test
    fun `a completed task is never missed`() {
        val task = task(dueAt = instantOf(LocalDate.of(2026, 12, 1), 9), completed = true)

        assertThat(MissedTaskEngine.isMissed(task, today, zone)).isFalse()
    }

    @Test
    fun `a task without a due date is never missed`() {
        assertThat(MissedTaskEngine.isMissed(task(dueAt = null), today, zone)).isFalse()
    }

    @Test
    fun `missed tasks come back oldest first`() {
        val older = task(dueAt = instantOf(LocalDate.of(2026, 12, 20), 9), title = "Older")
        val newer = task(dueAt = instantOf(LocalDate.of(2026, 12, 23), 9), title = "Newer")
        val fine = task(dueAt = instantOf(today, 23), title = "Fine")

        val missed = MissedTaskEngine.missed(listOf(newer, fine, older), today, zone)

        assertThat(missed.map(Task::title)).containsExactly("Older", "Newer").inOrder()
        assertThat(MissedTaskEngine.count(listOf(newer, fine, older), today, zone)).isEqualTo(2)
    }

    private fun instantOf(date: LocalDate, hour: Int): Instant =
        date.atTime(hour, 0).atZone(zone).toInstant()

    private fun task(dueAt: Instant?, completed: Boolean = false, title: String = "Task"): Task = Task(
        id = title,
        title = title,
        dueAt = dueAt,
        isCompleted = completed,
        createdAt = instantOf(LocalDate.of(2026, 12, 1), 8),
        updatedAt = instantOf(LocalDate.of(2026, 12, 1), 8),
    )
}
