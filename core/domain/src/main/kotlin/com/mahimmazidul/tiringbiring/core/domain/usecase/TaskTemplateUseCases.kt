package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.TaskTemplate
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskTemplateRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class ObserveTaskTemplatesUseCase @Inject constructor(
    private val repository: TaskTemplateRepository,
) {
    operator fun invoke(): Flow<List<TaskTemplate>> = repository.observeTemplates()
}

/** Saves a shape, or the same shape with the same words twice, which is just the same shape. */
class SaveTaskTemplateUseCase @Inject constructor(
    private val repository: TaskTemplateRepository,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(
        title: String,
        notes: String? = null,
        priority: Priority = Priority.P4,
    ): Result<String> {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return Result.failure(BlankTitleException())

        // Saving the same words twice is saving them once: a list of duplicates helps nobody.
        val existing = repository.observeTemplates().first()
            .firstOrNull { template -> template.title.equals(trimmed, ignoreCase = true) }

        val template = TaskTemplate(
            id = existing?.id ?: UUID.randomUUID().toString(),
            title = trimmed,
            notes = notes?.trim()?.takeIf(String::isNotEmpty),
            priority = priority,
            createdAt = clockProvider.now(),
        )

        repository.upsert(template)
        return Result.success(template.id)
    }

    class BlankTitleException : IllegalArgumentException("A template needs a title")
}

class DeleteTaskTemplateUseCase @Inject constructor(
    private val repository: TaskTemplateRepository,
) {
    suspend operator fun invoke(templateId: String) = repository.delete(templateId)
}
