package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import javax.inject.Inject

class DeleteTasksUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    suspend operator fun invoke(tasks: List<Task>) {
        if (tasks.isEmpty()) return
        taskRepository.delete(tasks)
    }
}
