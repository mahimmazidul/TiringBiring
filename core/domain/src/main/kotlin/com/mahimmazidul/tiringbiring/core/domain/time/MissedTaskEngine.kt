package com.mahimmazidul.tiringbiring.core.domain.time

import com.mahimmazidul.tiringbiring.core.domain.model.Task
import java.time.LocalDate
import java.time.ZoneId

/**
 * What "missed" means, in one place: still open, had a due date, and that date is now behind
 * us in the user's own timezone. A task due later today is not missed yet.
 */
object MissedTaskEngine {

    fun missed(tasks: List<Task>, today: LocalDate, zone: ZoneId): List<Task> = tasks.asSequence()
        .filter { task -> isMissed(task, today, zone) }
        .sortedBy { task -> task.dueAt }
        .toList()

    fun isMissed(task: Task, today: LocalDate, zone: ZoneId): Boolean {
        if (task.isCompleted) return false
        val dueDate = task.dueDate(zone) ?: return false
        return dueDate.isBefore(today)
    }

    fun count(tasks: List<Task>, today: LocalDate, zone: ZoneId): Int =
        tasks.count { task -> isMissed(task, today, zone) }

    private fun Task.dueDate(zone: ZoneId): LocalDate? =
        dueAt?.let { due -> LocalDate.ofInstant(due, zone) }
}
