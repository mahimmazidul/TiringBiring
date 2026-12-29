package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.RepeatRule
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

class CreateTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(
        title: String,
        priority: Priority = Priority.P4,
        dueAt: Instant? = null,
        description: String? = null,
        parentTaskId: String? = null,
        repeat: RepeatRule = RepeatRule.Once,
    ): Result<String> {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return Result.failure(BlankTitleException())

        val now = clockProvider.now()
        val task = Task(
            id = UUID.randomUUID().toString(),
            title = trimmedTitle,
            description = description?.trim()?.takeIf(String::isNotEmpty),
            dueAt = dueAt,
            priority = priority,
            parentTaskId = parentTaskId,
            repeat = repeat,
            createdAt = now,
            updatedAt = now,
            sortIndex = taskRepository.countTasks().toDouble(),
        )

        taskRepository.upsert(task)
        return Result.success(task.id)
    }

    class BlankTitleException : IllegalArgumentException("A task needs a title")
}
