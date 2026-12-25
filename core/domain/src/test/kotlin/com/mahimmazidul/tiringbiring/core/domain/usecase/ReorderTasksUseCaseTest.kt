package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import io.mockk.coVerify
import io.mockk.mockk
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class ReorderTasksUseCaseTest {

    private val taskRepository: TaskRepository = mockk(relaxed = true)
    private val useCase = ReorderTasksUseCase(taskRepository)

    @Test
    fun `dragging into the middle lands between the new neighbours`() = runTest {
        val tasks = listOf(
            task(id = "a", sortIndex = FIRST_INDEX),
            task(id = "b", sortIndex = SECOND_INDEX),
            task(id = "c", sortIndex = THIRD_INDEX),
        )

        useCase(tasks, fromIndex = 0, toIndex = 1)

        coVerify(exactly = 1) { taskRepository.updateSortIndex("a", MIDPOINT_INDEX) }
    }

    @Test
    fun `dragging to the top moves above the first task`() = runTest {
        val tasks = listOf(
            task(id = "a", sortIndex = FIRST_INDEX),
            task(id = "b", sortIndex = SECOND_INDEX),
        )

        useCase(tasks, fromIndex = 1, toIndex = 0)

        coVerify(exactly = 1) { taskRepository.updateSortIndex("b", BEFORE_FIRST_INDEX) }
    }

    @Test
    fun `a move that changes nothing writes nothing`() = runTest {
        val tasks = listOf(task(id = "a", sortIndex = FIRST_INDEX))

        useCase(tasks, fromIndex = 0, toIndex = 0)

        coVerify(exactly = 0) { taskRepository.updateSortIndex(any(), any()) }
    }

    @Test
    fun `an out of range move is ignored`() = runTest {
        val tasks = listOf(task(id = "a", sortIndex = FIRST_INDEX))

        useCase(tasks, fromIndex = 0, toIndex = BEYOND_END_INDEX)

        coVerify(exactly = 0) { taskRepository.updateSortIndex(any(), any()) }
    }

    private fun task(id: String, sortIndex: Double) = Task(
        id = id,
        title = id,
        priority = Priority.P4,
        sortIndex = sortIndex,
        createdAt = Instant.EPOCH,
        updatedAt = Instant.EPOCH,
    )

    private companion object {
        const val FIRST_INDEX = 0.0
        const val SECOND_INDEX = 1.0
        const val THIRD_INDEX = 2.0
        const val MIDPOINT_INDEX = 1.5
        const val BEFORE_FIRST_INDEX = -1.0
        const val BEYOND_END_INDEX = 5
    }
}
