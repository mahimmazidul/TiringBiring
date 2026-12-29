package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * The record of what you finished, newest first, subtasks included. Nothing here is invented: a
 * completed task keeps the stamp the tick put on it, so the history is simply every task that has
 * one. A task ticked off before the stamp existed sorts last rather than floating to the top.
 */
class ObserveTaskHistoryUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    operator fun invoke(): Flow<List<Task>> = taskRepository.observeCompleted()
        .map { tasks -> tasks.sortedByDescending { task -> task.completedAt ?: Instant.EPOCH } }
}
