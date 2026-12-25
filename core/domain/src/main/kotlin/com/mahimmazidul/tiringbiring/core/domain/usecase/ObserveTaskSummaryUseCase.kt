package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.TaskSummary
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveTaskSummaryUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    operator fun invoke(): Flow<TaskSummary> = taskRepository.observeTasks()
        .map { tasks ->
            TaskSummary(
                total = tasks.size,
                completed = tasks.count { it.isCompleted },
            )
        }
}
