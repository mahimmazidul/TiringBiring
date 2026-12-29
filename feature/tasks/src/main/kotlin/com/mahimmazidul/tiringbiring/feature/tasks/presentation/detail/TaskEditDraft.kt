package com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail

import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.Task

/**
 * The three things about a task that could not be changed once it existed: its words, what it says
 * underneath the words, and how loudly it asks. Everything else on the task's own screen was
 * already editable, which made a typo permanent and left the notes block permanently empty.
 */
data class TaskEditDraft(
    val title: String = "",
    /** Null means the sheet is closed. */
    val taskId: String? = null,
    val notes: String = "",
    val priority: Priority = Priority.P4,
) {
    val isOpen: Boolean get() = taskId != null

    val canSave: Boolean get() = title.isNotBlank()

    companion object {
        /** Fills the sheet from the task it is about to rewrite. */
        fun of(task: Task): TaskEditDraft =
            TaskEditDraft(
                taskId = task.id,
                title = task.title,
                notes = task.description.orEmpty(),
                priority = task.priority,
            )
    }
}

sealed interface TaskEditIntent {
    data class TitleChanged(val value: String) : TaskEditIntent

    data class NotesChanged(val value: String) : TaskEditIntent

    data class PriorityChanged(val value: Priority) : TaskEditIntent

    data object Save : TaskEditIntent

    data object Close : TaskEditIntent
}
