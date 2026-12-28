package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.time.SystemClockProvider
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.time.Clock
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class TaskToggleAndBulkUseCasesTest {

    private val fixedInstant = Instant.parse("2026-12-25T04:30:00Z")
    private val clockProvider: ClockProvider =
        SystemClockProvider(Clock.fixed(fixedInstant, ZoneId.of("Asia/Dhaka")))
    private val taskRepository: TaskRepository = mockk(relaxed = true)

    @Test
    fun `completing an open task stamps the clock`() = runTest {
        coEvery { taskRepository.findTask(TASK_ID) } returns openTask()
        val useCase = ToggleTaskCompletionUseCase(taskRepository, clockProvider)

        useCase(TASK_ID)

        coVerify { taskRepository.setCompleted(taskId = TASK_ID, completedAt = fixedInstant) }
    }

    @Test
    fun `toggling a completed task clears the completion stamp`() = runTest {
        coEvery { taskRepository.findTask(TASK_ID) } returns openTask().copy(
            isCompleted = true,
            completedAt = fixedInstant.minusSeconds(60),
        )
        val useCase = ToggleTaskCompletionUseCase(taskRepository, clockProvider)

        useCase(TASK_ID)

        coVerify { taskRepository.setCompleted(taskId = TASK_ID, completedAt = null) }
    }

    @Test
    fun `toggling a task that no longer exists writes nothing`() = runTest {
        coEvery { taskRepository.findTask(TASK_ID) } returns null
        val useCase = ToggleTaskCompletionUseCase(taskRepository, clockProvider)

        useCase(TASK_ID)

        coVerify(exactly = 0) { taskRepository.setCompleted(any(), any()) }
    }

    @Test
    fun `completing a one-off task puts nothing back on the board`() = runTest {
        coEvery { taskRepository.findTask(TASK_ID) } returns openTask()
        val useCase = ToggleTaskCompletionUseCase(taskRepository, clockProvider)

        useCase(TASK_ID)

        coVerify(exactly = 0) { taskRepository.upsert(any()) }
    }

    @Test
    fun `completing a repeating task rolls the next one onto its own day`() = runTest {
        // The fixture's clock reads Friday 25 December 2026, 10:30 in Dhaka.
        val friday = LocalDate.of(2026, 12, 25)
        val repeating = openTask().copy(
            dueAt = friday.atTime(18, 0).atZone(ZONE).toInstant(),
            repeatDays = setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY),
        )
        coEvery { taskRepository.findTask(TASK_ID) } returns repeating
        val useCase = ToggleTaskCompletionUseCase(taskRepository, clockProvider)

        useCase(TASK_ID)

        coVerify {
            taskRepository.upsert(
                match<Task> { rolled ->
                    val due = rolled.dueAt?.atZone(ZONE)
                    rolled.id != TASK_ID &&
                        !rolled.isCompleted &&
                        rolled.completedAt == null &&
                        rolled.spentMillis == 0L &&
                        rolled.repeatDays == repeating.repeatDays &&
                        due?.dayOfWeek == DayOfWeek.MONDAY &&
                        due?.toLocalDate() == LocalDate.of(2026, 12, 28) &&
                        due?.toLocalTime() == LocalTime.of(18, 0)
                },
            )
        }
    }

    @Test
    fun `deleting an empty list never reaches storage`() = runTest {
        DeleteTasksUseCase(taskRepository)(emptyList())

        coVerify(exactly = 0) { taskRepository.delete(any()) }
    }

    @Test
    fun `deleting a selection hands the whole list over once`() = runTest {
        val tasks = listOf(openTask(), openTask(id = "task-2"))

        DeleteTasksUseCase(taskRepository)(tasks)

        coVerify(exactly = 1) { taskRepository.delete(tasks) }
    }

    @Test
    fun `restoring an undo writes every task back individually`() = runTest {
        val tasks = listOf(openTask(), openTask(id = "task-2"))

        RestoreTasksUseCase(taskRepository)(tasks)

        coVerify(exactly = 1) { taskRepository.upsert(tasks[0]) }
        coVerify(exactly = 1) { taskRepository.upsert(tasks[1]) }
    }

    private fun openTask(id: String = TASK_ID): Task = Task(
        id = id,
        title = "Water the plants",
        createdAt = fixedInstant,
        updatedAt = fixedInstant,
    )

    private companion object {
        const val TASK_ID = "task-1"
        val ZONE: ZoneId = ZoneId.of("Asia/Dhaka")
    }
}
