package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.UUID
import javax.inject.Inject

/**
 * Ticking a task off is the whole use of it — unless it comes back. A task with repeat days is
 * never really finished: completing it stamps the one you did and puts the next one on the board,
 * on the next day it is due, with the same title, priority, project and repeat.
 */
class ToggleTaskCompletionUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(taskId: String) {
        val task = taskRepository.findTask(taskId) ?: return

        if (task.isCompleted) {
            taskRepository.setCompleted(taskId = taskId, completedAt = null)
            return
        }

        val now = clockProvider.now()
        taskRepository.setCompleted(taskId = taskId, completedAt = now)

        if (task.repeatDays.isEmpty()) return
        val nextDue = nextDue(task = task, now = now) ?: return
        taskRepository.upsert(task.nextOccurrence(dueAt = nextDue, now = now))
    }
}

/** The day this task should come back on: the next repeat day after the one it was due. */
internal fun nextDue(task: Task, now: Instant): Instant? {
    val zone = ZoneId.systemDefault()
    val today = now.atZone(zone).toLocalDate()
    val anchor = task.dueAt?.atZone(zone)?.toLocalDate()?.takeIf { it.isAfter(today) } ?: today
    val time = task.dueAt?.atZone(zone)?.toLocalTime() ?: DEFAULT_TIME

    var candidate: LocalDate = anchor
    repeat(DAYS_IN_WEEK) {
        candidate = candidate.plusDays(ONE_DAY)
        if (candidate.dayOfWeek in task.repeatDays) {
            return candidate.atTime(time).atZone(zone).toInstant()
        }
    }
    return null
}

/** A fresh copy for the next round: nothing done, nothing booked, the same words. */
private fun Task.nextOccurrence(dueAt: Instant, now: Instant): Task = copy(
    id = UUID.randomUUID().toString(),
    dueAt = dueAt,
    parentTaskId = parentTaskId,
    isCompleted = false,
    completedAt = null,
    streakCount = 0,
    spentMillis = 0L,
    createdAt = now,
    updatedAt = now,
)

private val DEFAULT_TIME: LocalTime = LocalTime.of(DEFAULT_HOUR, 0)
private const val DEFAULT_HOUR = 9
private const val ONE_DAY = 1L
private const val DAYS_IN_WEEK = 7
