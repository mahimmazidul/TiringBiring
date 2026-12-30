package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.model.TaskAttachment
import com.mahimmazidul.tiringbiring.core.domain.model.VoiceNote

/**
 * What a delete took away, held for as long as the undo bar is on screen.
 *
 * A task is not just its row: tags, attachments and voice notes hang off it, and the database drops
 * them the moment the task goes. The rows are cheap to carry, so they are carried; the copies of
 * the files stay on disk until the offer expires. Undo puts the task and everything it carried back
 * together, and letting the offer lapse is what finally deletes the copies.
 */
data class DeletedTasks(
    val tasks: List<Task>,
    val attachments: List<TaskAttachment> = emptyList(),
    val tagIds: Map<String, List<String>> = emptyMap(),
    val voiceNotes: List<VoiceNote> = emptyList(),
) {
    val isEmpty: Boolean get() = tasks.isEmpty()

    operator fun plus(other: DeletedTasks): DeletedTasks = DeletedTasks(
        tasks = tasks + other.tasks,
        attachments = attachments + other.attachments,
        tagIds = tagIds + other.tagIds,
        voiceNotes = voiceNotes + other.voiceNotes,
    )

    companion object {
        val EMPTY = DeletedTasks(emptyList())
    }
}
