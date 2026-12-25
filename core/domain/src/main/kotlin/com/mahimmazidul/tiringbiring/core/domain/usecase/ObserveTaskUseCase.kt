package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    operator fun invoke(taskId: String): Flow<Task?> = taskRepository.observeTask(taskId)
}
