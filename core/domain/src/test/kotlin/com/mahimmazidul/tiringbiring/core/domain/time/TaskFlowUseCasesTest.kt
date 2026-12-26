package com.mahimmazidul.tiringbiring.core.domain.time

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveMissedTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveOpenTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTaskSummaryUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTaskUseCase
import io.mockk.every
import io.mockk.mockk
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class TaskFlowUseCasesTest {

    private val zone = ZoneId.of("Asia/Dhaka")
    private val today = LocalDate.of(2026, 12, 25)
    private val fixedInstant = today.atTime(10, 0).atZone(zone).toInstant()
    private val clockProvider: ClockProvider =
        SystemClockProvider(Clock.fixed(fixedInstant, zone))
    private val taskRepository: TaskRepository = mockk(relaxed = true)

    @Test
    fun `open tasks drop the completed ones and keep the manual order`() = runTest {
        every { taskRepository.observeTasks() } returns flowOf(
            listOf(
                task(id = "c", sortIndex = 3.0),
                task(id = "a", sortIndex = 1.0),
                task(id = "done", sortIndex = 0.0, completed = true),
                task(id = "b", sortIndex = 2.0),
            ),
        )

        ObserveOpenTasksUseCase(taskRepository)().test {
            assertThat(awaitItem().map(Task::id)).containsExactly("a", "b", "c").inOrder()
            awaitComplete()
        }
    }

    @Test
    fun `the summary counts every task and how many are done`() = runTest {
        every { taskRepository.observeTasks() } returns flowOf(
            listOf(task(id = "a"), task(id = "b", completed = true), task(id = "c", completed = true)),
        )

        ObserveTaskSummaryUseCase(taskRepository)().test {
            val summary = awaitItem()
            assertThat(summary.total).isEqualTo(3)
            assertThat(summary.completed).isEqualTo(2)
            assertThat(summary.remaining).isEqualTo(1)
            awaitComplete()
        }
    }

    @Test
    fun `missed tasks are the open ones due before today`() = runTest {
        every { taskRepository.observeTasks() } returns flowOf(
            listOf(
                task(id = "yesterday", dueAt = today.minusDays(1)),
                task(id = "today", dueAt = today),
                task(id = "tomorrow", dueAt = today.plusDays(1)),
                task(id = "someday"),
            ),
        )

        ObserveMissedTasksUseCase(ObserveOpenTasksUseCase(taskRepository), clockProvider)().test {
            assertThat(awaitItem().map(Task::id)).containsExactly("yesterday")
            awaitComplete()
        }
    }

    @Test
    fun `observing one task passes the repository flow through`() = runTest {
        val single = task(id = "a")
        every { taskRepository.observeTask("a") } returns flowOf(single)

        ObserveTaskUseCase(taskRepository)("a").test {
            assertThat(awaitItem()).isEqualTo(single)
            awaitComplete()
        }
    }

    private fun task(
        id: String,
        sortIndex: Double = 0.0,
        completed: Boolean = false,
        dueAt: LocalDate? = null,
    ): Task = Task(
        id = id,
        title = "Task $id",
        dueAt = dueAt?.atTime(9, 0)?.atZone(zone)?.toInstant(),
        isCompleted = completed,
        completedAt = if (completed) fixedInstant else null,
        sortIndex = sortIndex,
        createdAt = fixedInstant,
        updatedAt = fixedInstant,
    )
}
