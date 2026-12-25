package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import javax.inject.Inject

class ReorderTasksUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    suspend operator fun invoke(visibleTasks: List<Task>, fromIndex: Int, toIndex: Int) {
        if (fromIndex == toIndex) return
        if (fromIndex !in visibleTasks.indices || toIndex !in visibleTasks.indices) return

        val reordered = visibleTasks.toMutableList().apply { add(toIndex, removeAt(fromIndex)) }
        val moved = reordered[toIndex]
        val newIndex = sortIndexFor(reordered, toIndex)

        taskRepository.updateSortIndex(moved.id, newIndex)
    }

    private fun sortIndexFor(reordered: List<Task>, position: Int): Double {
        val previous = reordered.getOrNull(position - 1)?.sortIndex
        val next = reordered.getOrNull(position + 1)?.sortIndex

        return when {
            previous == null && next == null -> START_SORT_INDEX
            previous == null -> next!! - STEP
            next == null -> previous + STEP
            else -> (previous + next) / HALF_DIVISOR
        }
    }

    private companion object {
        const val START_SORT_INDEX = 0.0
        const val STEP = 1.0
        const val HALF_DIVISOR = 2.0
    }
}
