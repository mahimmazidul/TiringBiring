package com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail

import com.mahimmazidul.tiringbiring.core.domain.model.Project
import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.model.TaskAttachment
import com.mahimmazidul.tiringbiring.core.domain.model.VoiceNote

sealed interface TaskDetailUiState {

    data object Loading : TaskDetailUiState

    data class Ready(
        val task: Task,
        val voiceNotes: List<VoiceNote> = emptyList(),
        /** Files that belong to this task, newest last. */
        val attachments: List<TaskAttachment> = emptyList(),
        /** Every box a task could live in, and every word it could wear. */
        val projects: List<Project> = emptyList(),
        val tags: List<Tag> = emptyList(),
        /** The tags this task actually wears. */
        val tagIds: Set<String> = emptySet(),
        /** The rename/edit sheet; null means it is closed. */
        val editor: TaskEditDraft? = null,
    ) : TaskDetailUiState
}

sealed interface TaskDetailEvent {

    data object Deleted : TaskDetailEvent
}

object TaskDetailArgs {
    const val TASK_ID = "taskId"
    const val ROUTE = "tasks/detail/{$TASK_ID}"

    fun route(taskId: String): String = "tasks/detail/$taskId"
}
