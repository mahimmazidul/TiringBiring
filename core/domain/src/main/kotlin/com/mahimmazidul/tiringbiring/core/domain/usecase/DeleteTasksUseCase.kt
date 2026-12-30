package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskAttachmentRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.VoiceNoteRepository
import java.io.File
import javax.inject.Inject

/**
 * Deleting a task deletes the rows that hang off it, which the database does on its own. The files
 * those rows pointed at — a copied file, a recording — are not in the database, so they are collected
 * first and removed afterwards: a task that is gone should not leave a receipt sitting in the app's
 * directory forever.
 */
class DeleteTasksUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val attachmentRepository: TaskAttachmentRepository,
    private val voiceNoteRepository: VoiceNoteRepository,
) {
    suspend operator fun invoke(tasks: List<Task>) {
        if (tasks.isEmpty()) return

        val files = tasks.flatMap { task -> attachmentRepository.pathsForTask(task.id) } +
            tasks.flatMap { task -> voiceNoteRepository.notesForTask(task.id).map { it.filePath } }
        taskRepository.delete(tasks)
        files.forEach { path -> File(path).delete() }
    }
}
