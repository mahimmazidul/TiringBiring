package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.repository.TagRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskAttachmentRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.VoiceNoteRepository
import javax.inject.Inject

/**
 * Undo. The task goes back row by row, and so does everything that hung off it: the attachments the
 * card shows, the tags the chips show, the recordings it can play. None of those copies were deleted
 * while the offer was up, so the task comes back whole.
 */
class RestoreTasksUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val attachmentRepository: TaskAttachmentRepository,
    private val tagRepository: TagRepository,
    private val voiceNoteRepository: VoiceNoteRepository,
) {
    suspend operator fun invoke(deleted: DeletedTasks) {
        deleted.tasks.forEach { task -> taskRepository.upsert(task) }
        deleted.attachments.forEach { attachment -> attachmentRepository.add(attachment) }
        deleted.tagIds.forEach { (taskId, tagIds) -> tagRepository.setTaskTags(taskId, tagIds) }
        deleted.voiceNotes.forEach { note -> voiceNoteRepository.add(note) }
    }
}
