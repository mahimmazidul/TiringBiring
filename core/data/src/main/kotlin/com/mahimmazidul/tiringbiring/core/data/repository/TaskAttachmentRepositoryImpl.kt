package com.mahimmazidul.tiringbiring.core.data.repository

import com.mahimmazidul.tiringbiring.core.data.local.dao.TaskExtrasDao
import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskAttachmentEntity
import com.mahimmazidul.tiringbiring.core.domain.model.TaskAttachment
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskAttachmentRepository
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class TaskAttachmentRepositoryImpl @Inject constructor(
    private val dao: TaskExtrasDao,
) : TaskAttachmentRepository {

    override fun observeForTask(taskId: String): Flow<List<TaskAttachment>> =
        dao.observeAttachments(taskId).map { entities -> entities.map { it.toDomain() } }

    override suspend fun pathsForTask(taskId: String): List<String> = dao.pathsForTask(taskId)

    override suspend fun attachmentsForTask(taskId: String): List<TaskAttachment> =
        dao.attachmentsForTask(taskId).map { entity -> entity.toDomain() }

    override suspend fun add(attachment: TaskAttachment) = dao.upsertAttachment(attachment.toEntity())

    override suspend fun delete(attachmentId: String) = dao.deleteAttachment(attachmentId)
}

private fun TaskAttachmentEntity.toDomain(): TaskAttachment = TaskAttachment(
    id = id,
    taskId = taskId,
    label = label,
    path = path,
    sizeBytes = sizeBytes,
    createdAt = Instant.ofEpochMilli(createdAt),
)

private fun TaskAttachment.toEntity(): TaskAttachmentEntity = TaskAttachmentEntity(
    id = id,
    taskId = taskId,
    label = label,
    path = path,
    sizeBytes = sizeBytes,
    createdAt = createdAt.toEpochMilli(),
)
