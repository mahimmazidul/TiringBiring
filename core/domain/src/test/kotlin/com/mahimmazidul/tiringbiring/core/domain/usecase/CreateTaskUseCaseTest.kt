package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.time.SystemClockProvider
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class CreateTaskUseCaseTest {

    private val fixedInstant = Instant.parse("2026-12-25T04:30:00Z")
    private val clockProvider: ClockProvider =
        SystemClockProvider(Clock.fixed(fixedInstant, ZoneId.of("Asia/Dhaka")))
    private val taskRepository: TaskRepository = mockk(relaxed = true)

    @Test
    fun `rejects a blank title without touching storage`() = runTest {
        val useCase = CreateTaskUseCase(taskRepository, clockProvider)

        val result = useCase("   ")

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(CreateTaskUseCase.BlankTitleException::class.java)
        coVerify(exactly = 0) { taskRepository.upsert(any()) }
    }

    @Test
    fun `trims the title and stamps the task from the clock`() = runTest {
        coEvery { taskRepository.countTasks() } returns EXISTING_TASK_COUNT
        val useCase = CreateTaskUseCase(taskRepository, clockProvider)

        val result = useCase(title = "  Call the dentist  ", priority = Priority.P1)

        assertThat(result.isSuccess).isTrue()

        coVerify {
            taskRepository.upsert(
                match<Task> { task ->
                    task.title == "Call the dentist" &&
                        task.priority == Priority.P1 &&
                        task.createdAt == fixedInstant &&
                        task.updatedAt == fixedInstant &&
                        task.sortIndex == EXISTING_TASK_COUNT.toDouble() &&
                        !task.isCompleted
                },
            )
        }
    }

    private companion object {
        const val EXISTING_TASK_COUNT = 4
    }
}
