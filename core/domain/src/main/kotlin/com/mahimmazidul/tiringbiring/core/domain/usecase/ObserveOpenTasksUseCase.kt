package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveOpenTasksUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    operator fun invoke(): Flow<List<Task>> = taskRepository.observeTasks()
        .map { tasks -> tasks.filterNot(Task::isCompleted).sortedWith(OpenTaskOrder) }

    private companion object {
        val OpenTaskOrder: Comparator<Task> = compareBy<Task> { it.priority.rank }
            .thenBy(nullsLast()) { it.dueAt }
            .thenBy { it.sortIndex }
    }
}
