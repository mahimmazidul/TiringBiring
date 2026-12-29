package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskAttachmentRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import java.io.File
import javax.inject.Inject

/**
 * Deleting a task deletes the rows that hang off it, which the database does on its own. The files
 * those rows pointed at are not in the database, so they are collected first and removed afterwards:
 * a task that is gone should not leave a receipt sitting in the app's directory forever.
 */
class DeleteTasksUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val attachmentRepository: TaskAttachmentRepository,
) {
    suspend operator fun invoke(tasks: List<Task>) {
        if (tasks.isEmpty()) return

        val files = tasks.flatMap { task -> attachmentRepository.pathsForTask(task.id) }
        taskRepository.delete(tasks)
        files.forEach { path -> File(path).delete() }
    }
}
