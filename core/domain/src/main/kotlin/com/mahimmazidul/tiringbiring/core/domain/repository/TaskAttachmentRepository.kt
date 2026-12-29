package com.mahimmazidul.tiringbiring.core.domain.repository

import com.mahimmazidul.tiringbiring.core.domain.model.TaskAttachment
import kotlinx.coroutines.flow.Flow

interface TaskAttachmentRepository {
    fun observeForTask(taskId: String): Flow<List<TaskAttachment>>

    /** Where the copies live, so deleting the task can take them with it. */
    suspend fun pathsForTask(taskId: String): List<String>

    suspend fun add(attachment: TaskAttachment)

    suspend fun delete(attachmentId: String)
}
