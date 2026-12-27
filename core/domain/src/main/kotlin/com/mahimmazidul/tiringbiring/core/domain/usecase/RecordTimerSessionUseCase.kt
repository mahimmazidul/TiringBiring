package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase
import com.mahimmazidul.tiringbiring.core.domain.model.TimerSession
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TimerRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.time.Duration
import java.util.UUID
import javax.inject.Inject

class RecordTimerSessionUseCase @Inject constructor(
    private val timerRepository: TimerRepository,
    private val taskRepository: TaskRepository,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(
        phase: PomodoroPhase,
        planned: Duration,
        actual: Duration,
        wasCompleted: Boolean,
        taskId: String? = null,
    ) {
        val endedAt = clockProvider.now()
        val session = TimerSession(
            id = UUID.randomUUID().toString(),
            phase = phase,
            startedAt = endedAt.minus(actual),
            endedAt = endedAt,
            planned = planned,
            actual = actual,
            wasCompleted = wasCompleted,
        )
        timerRepository.record(session)

        // Focus time is the point of a focus task: book it against whatever it was for, and only
        // ever on a focus phase — break time is not work.
        if (phase == PomodoroPhase.FOCUS && taskId != null) {
            taskRepository.addSpentTime(taskId = taskId, millis = actual.toMillis())
        }
    }
}
