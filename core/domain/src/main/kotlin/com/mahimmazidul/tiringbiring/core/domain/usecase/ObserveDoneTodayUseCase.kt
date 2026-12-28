package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * What has already been ticked off today, newest first. Today prints the last couple under the
 * open rows so a crossed-out line is proof of work rather than a number in a ring, and so a row
 * ticked by mistake can be unticked from the same place it was ticked.
 */
class ObserveDoneTodayUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val clockProvider: ClockProvider,
) {
    operator fun invoke(): Flow<List<Task>> = taskRepository.observeTasks()
        .map { tasks ->
            val today = clockProvider.today()
            tasks.asSequence()
                .filter { task -> task.isCompleted && completedOn(task, today) }
                .sortedByDescending(Task::completedAt)
                .toList()
        }

    private fun completedOn(task: Task, today: java.time.LocalDate): Boolean =
        task.completedAt
            ?.atZone(clockProvider.zone())
            ?.toLocalDate() == today
}
