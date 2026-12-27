package com.mahimmazidul.tiringbiring.core.domain.usecase

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase
import com.mahimmazidul.tiringbiring.core.domain.model.TimerSession
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TimerRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.time.SystemClockProvider
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class TimerUseCasesTest {

    private val fixedInstant = Instant.parse("2026-12-25T04:30:00Z")
    private val clockProvider: ClockProvider =
        SystemClockProvider(Clock.fixed(fixedInstant, ZoneId.of("Asia/Dhaka")))
    private val timerRepository: TimerRepository = mockk(relaxed = true)
    private val taskRepository: TaskRepository = mockk(relaxed = true)

    @Test
    fun `a session is stamped backwards from the clock by what actually elapsed`() = runTest {
        val stored = slot<TimerSession>()
        coEvery { timerRepository.record(capture(stored)) } returns Unit
        val actual = Duration.ofMinutes(25)

        RecordTimerSessionUseCase(timerRepository, taskRepository, clockProvider)(
            phase = PomodoroPhase.FOCUS,
            planned = actual,
            actual = actual,
            wasCompleted = true,
        )

        assertThat(stored.captured.endedAt).isEqualTo(fixedInstant)
        assertThat(stored.captured.startedAt).isEqualTo(fixedInstant.minus(actual))
        assertThat(stored.captured.planned).isEqualTo(actual)
        assertThat(stored.captured.actual).isEqualTo(actual)
        assertThat(stored.captured.wasCompleted).isTrue()
    }

    @Test
    fun `the history asks for the limit it was given`() = runTest {
        every { timerRepository.observeRecentSessions(6) } returns flowOf(emptyList())

        ObserveTimerHistoryUseCase(timerRepository).recent(limit = 6).test {
            assertThat(awaitItem()).isEmpty()
            awaitComplete()
        }
    }

    @Test
    fun `today's focus count ignores the breaks`() = runTest {
        val now = fixedInstant
        every { timerRepository.observeFocusSessionsToday() } returns flowOf(
            listOf(
                TimerSession(
                    id = "focus",
                    phase = PomodoroPhase.FOCUS,
                    startedAt = now.minusSeconds(1500),
                    endedAt = now,
                    planned = Duration.ofMinutes(25),
                    actual = Duration.ofMinutes(25),
                    wasCompleted = true,
                ),
                TimerSession(
                    id = "break",
                    phase = PomodoroPhase.SHORT_BREAK,
                    startedAt = now.minusSeconds(300),
                    endedAt = now,
                    planned = Duration.ofMinutes(5),
                    actual = Duration.ofMinutes(5),
                    wasCompleted = true,
                ),
            ),
        )

        ObserveTimerHistoryUseCase(timerRepository).focusSessionsToday().test {
            assertThat(awaitItem().map(TimerSession::id)).containsExactly("focus")
            awaitComplete()
        }
    }

    @Test
    fun `a focus session books its minutes against the task it was for`() = runTest {
        val booked = slot<Long>()
        coEvery { taskRepository.addSpentTime(any(), capture(booked)) } returns Unit

        RecordTimerSessionUseCase(timerRepository, taskRepository, clockProvider)(
            phase = PomodoroPhase.FOCUS,
            planned = Duration.ofMinutes(25),
            actual = Duration.ofMinutes(25),
            wasCompleted = true,
            taskId = "task-1",
        )

        assertThat(booked.captured).isEqualTo(Duration.ofMinutes(25).toMillis())
    }

    @Test
    fun `a break is not work and books nothing`() = runTest {
        RecordTimerSessionUseCase(timerRepository, taskRepository, clockProvider)(
            phase = PomodoroPhase.SHORT_BREAK,
            planned = Duration.ofMinutes(5),
            actual = Duration.ofMinutes(5),
            wasCompleted = true,
            taskId = "task-1",
        )

        io.mockk.coVerify(exactly = 0) { taskRepository.addSpentTime(any(), any()) }
    }

    @Test
    fun `a session with no task still records itself`() = runTest {
        RecordTimerSessionUseCase(timerRepository, taskRepository, clockProvider)(
            phase = PomodoroPhase.FOCUS,
            planned = Duration.ofMinutes(25),
            actual = Duration.ofMinutes(10),
            wasCompleted = false,
        )

        io.mockk.coVerify(exactly = 1) { timerRepository.record(any()) }
        io.mockk.coVerify(exactly = 0) { taskRepository.addSpentTime(any(), any()) }
    }
}
