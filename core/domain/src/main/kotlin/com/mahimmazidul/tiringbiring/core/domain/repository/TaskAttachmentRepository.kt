package com.mahimmazidul.tiringbiring.core.domain.repository

import com.mahimmazidul.tiringbiring.core.domain.model.TaskAttachment
import kotlinx.coroutines.flow.Flow

interface TaskAttachmentRepository {
    fun observeForTask(taskId: String): Flow<List<TaskAttachment>>

    /** Where the copies live, so deleting the task can take them with it. */
    suspend fun pathsForTask(taskId: String): List<String>

    /** The attachments themselves, so a delete can hold them long enough to put them back. */
    suspend fun attachmentsForTask(taskId: String): List<TaskAttachment>

    suspend fun add(attachment: TaskAttachment)

    suspend fun delete(attachmentId: String)
}
