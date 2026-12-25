package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import javax.inject.Inject

class RestoreTasksUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    suspend operator fun invoke(tasks: List<Task>) {
        tasks.forEach { task -> taskRepository.upsert(task) }
    }
}
