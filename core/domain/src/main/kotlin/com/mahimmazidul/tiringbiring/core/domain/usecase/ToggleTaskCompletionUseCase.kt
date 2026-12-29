package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.time.TaskRecurrence
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

/**
 * Ticking a task off is the whole use of it — unless it comes back. A task with a repeat rule is
 * never really finished: completing it stamps the one you did and puts the next one on the board,
 * on the next day it is due, with the same title, priority, project and rule.
 *
 * The finished one stays in the database with its stamp on it, which is what the Done page reads:
 * a repeating task leaves one row behind every time you do it, so the history is the record.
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

        val nextDue = TaskRecurrence.nextDue(task = task, now = now) ?: return
        taskRepository.upsert(task.nextOccurrence(dueAt = nextDue, now = now))
    }
}

/** A fresh copy for the next round: nothing done, nothing booked, the same words and the same rule. */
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
