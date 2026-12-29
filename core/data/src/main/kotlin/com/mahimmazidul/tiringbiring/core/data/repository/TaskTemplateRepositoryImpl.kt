package com.mahimmazidul.tiringbiring.core.data.repository

import com.mahimmazidul.tiringbiring.core.data.local.dao.TaskExtrasDao
import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskTemplateEntity
import com.mahimmazidul.tiringbiring.core.data.local.mapper.toPriority
import com.mahimmazidul.tiringbiring.core.domain.model.TaskTemplate
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskTemplateRepository
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class TaskTemplateRepositoryImpl @Inject constructor(
    private val dao: TaskExtrasDao,
) : TaskTemplateRepository {

    override fun observeTemplates(): Flow<List<TaskTemplate>> =
        dao.observeTemplates().map { entities -> entities.map { it.toDomain() } }

    override suspend fun upsert(template: TaskTemplate) = dao.upsertTemplate(template.toEntity())

    override suspend fun delete(templateId: String) = dao.deleteTemplate(templateId)
}

private fun TaskTemplateEntity.toDomain(): TaskTemplate = TaskTemplate(
    id = id,
    title = title,
    notes = notes,
    priority = priority.toPriority(),
    createdAt = Instant.ofEpochMilli(createdAt),
)

private fun TaskTemplate.toEntity(): TaskTemplateEntity = TaskTemplateEntity(
    id = id,
    title = title,
    notes = notes,
    priority = priority.rank,
    createdAt = createdAt.toEpochMilli(),
)
