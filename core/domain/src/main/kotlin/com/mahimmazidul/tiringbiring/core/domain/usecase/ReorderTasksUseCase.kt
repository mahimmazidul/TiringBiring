package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import javax.inject.Inject
import kotlin.math.abs

class ReorderTasksUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(visibleTasks: List<Task>, fromIndex: Int, toIndex: Int) {
        if (fromIndex == toIndex) return
        if (fromIndex !in visibleTasks.indices || toIndex !in visibleTasks.indices) return

        val reordered = visibleTasks.toMutableList().apply { add(toIndex, removeAt(fromIndex)) }
        val moved = reordered[toIndex]
        val previous = reordered.getOrNull(toIndex - 1)?.sortIndex
        val next = reordered.getOrNull(toIndex + 1)?.sortIndex

        if (hasConverged(previous, next)) {
            renormalise(reordered)
            return
        }

        taskRepository.updateSortIndex(moved.id, sortIndexFor(previous, next))
    }

    private suspend fun renormalise(ordered: List<Task>) {
        val now = clockProvider.now()
        val respaced = ordered.mapIndexed { position, task ->
            task.copy(sortIndex = position * STEP, updatedAt = now)
        }
        taskRepository.upsertAll(respaced)
    }

    private fun hasConverged(previous: Double?, next: Double?): Boolean {
        if (previous == null || next == null) return false
        return abs(next - previous) < MIN_GAP
    }

    private fun sortIndexFor(previous: Double?, next: Double?): Double = when {
        previous == null && next == null -> START_SORT_INDEX
        previous == null -> requireNotNull(next) - STEP
        next == null -> previous + STEP
        else -> (previous + next) / HALF_DIVISOR
    }

    private companion object {
        const val START_SORT_INDEX = 0.0
        const val STEP = 1.0
        const val HALF_DIVISOR = 2.0
        const val MIN_GAP = 0.000001
    }
}
