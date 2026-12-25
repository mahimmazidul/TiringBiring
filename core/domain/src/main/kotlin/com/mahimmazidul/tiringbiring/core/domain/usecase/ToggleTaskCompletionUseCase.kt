package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import javax.inject.Inject

class ToggleTaskCompletionUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(taskId: String) {
        val task = taskRepository.findTask(taskId) ?: return
        val completedAt = if (task.isCompleted) null else clockProvider.now()
        taskRepository.setCompleted(taskId = taskId, completedAt = completedAt)
    }
}
