package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.repository.TagRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskAttachmentRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.VoiceNoteRepository
import java.io.File
import javax.inject.Inject

/**
 * Deleting from the board, where an undo is offered.
 *
 * [hold] takes the rows away and hands back everything they carried — attachments, tags, voice
 * notes. The database drops the children on its own; the files stay where they are, because an undo
 * has to be able to bring back a task that can still open and play what was kept with it.
 *
 * [discard] is the other end of that window: the offer has lapsed, nobody is coming back, so the
 * copies are removed. A path that is already gone is not an error — gone is what we wanted.
 *
 * If the app dies between the two, the copies are left behind: a few kilobytes nobody can see,
 * which is the cheap side of that trade.
 */
class UndoableDeleteUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val attachmentRepository: TaskAttachmentRepository,
    private val tagRepository: TagRepository,
    private val voiceNoteRepository: VoiceNoteRepository,
) {
    suspend fun hold(tasks: List<Task>): DeletedTasks {
        if (tasks.isEmpty()) return DeletedTasks.EMPTY

        val attachments = tasks.flatMap { task -> attachmentRepository.attachmentsForTask(task.id) }
        val tagIds = tasks.associate { task -> task.id to tagRepository.tagIdsForTask(task.id) }
        val voiceNotes = tasks.flatMap { task -> voiceNoteRepository.notesForTask(task.id) }

        taskRepository.delete(tasks)

        return DeletedTasks(
            tasks = tasks,
            attachments = attachments,
            tagIds = tagIds,
            voiceNotes = voiceNotes,
        )
    }

    fun discard(deleted: DeletedTasks) {
        deleted.attachments.forEach { attachment -> File(attachment.path).delete() }
        deleted.voiceNotes.forEach { note -> File(note.filePath).delete() }
    }
}
