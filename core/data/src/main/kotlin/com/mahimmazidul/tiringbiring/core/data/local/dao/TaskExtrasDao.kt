package com.mahimmazidul.tiringbiring.core.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskAttachmentEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskTemplateEntity
import kotlinx.coroutines.flow.Flow

/** The two things a task can carry or be copied from: its files, and the shapes worth keeping. */
@Dao
interface TaskExtrasDao {

    @Query("SELECT * FROM task_attachments WHERE task_id = :taskId ORDER BY created_at ASC")
    fun observeAttachments(taskId: String): Flow<List<TaskAttachmentEntity>>

    @Query("SELECT path FROM task_attachments WHERE task_id = :taskId")
    suspend fun pathsForTask(taskId: String): List<String>

    @Query("SELECT * FROM task_attachments WHERE task_id = :taskId ORDER BY created_at ASC")
    suspend fun attachmentsForTask(taskId: String): List<TaskAttachmentEntity>

    @Upsert
    suspend fun upsertAttachment(entity: TaskAttachmentEntity)

    @Query("DELETE FROM task_attachments WHERE id = :attachmentId")
    suspend fun deleteAttachment(attachmentId: String)

    @Query("SELECT * FROM task_templates ORDER BY created_at DESC")
    fun observeTemplates(): Flow<List<TaskTemplateEntity>>

    @Upsert
    suspend fun upsertTemplate(entity: TaskTemplateEntity)

    @Query("SELECT * FROM task_templates")
    suspend fun listTemplates(): List<TaskTemplateEntity>

    @Upsert
    suspend fun upsertAllTemplates(entities: List<TaskTemplateEntity>)

    @Query("DELETE FROM task_templates WHERE id = :templateId")
    suspend fun deleteTemplate(templateId: String)
}
