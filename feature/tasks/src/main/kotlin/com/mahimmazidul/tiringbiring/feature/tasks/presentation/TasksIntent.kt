package com.mahimmazidul.tiringbiring.feature.tasks.presentation

import com.mahimmazidul.tiringbiring.core.domain.model.Priority

sealed interface TasksIntent {

    data class ToggleCompletion(val taskId: String) : TasksIntent

    data class Delete(val taskId: String) : TasksIntent

    /** A task the sheet has finished asking about: its words, its urgency, its day and its rule. */
    data class Create(val draft: TaskDraft) : TasksIntent

    /** A subtask is a task with a parent, so it is created through the same door. */
    data class CreateSubtask(val parentId: String, val title: String) : TasksIntent

    data class Move(val fromIndex: Int, val toIndex: Int) : TasksIntent

    data object OpenEditor : TasksIntent

    data object DismissEditor : TasksIntent

    data object UndoDelete : TasksIntent

    data object DismissUndo : TasksIntent

    /** Opens and closes the inline "+ tag" field. */
    data object OpenTagField : TasksIntent

    data object DismissTagField : TasksIntent

    data class CreateTag(val name: String) : TasksIntent

    /** Null clears the filter and shows every task again. */
    data class SelectTag(val tagId: String?) : TasksIntent

    /** Keeps the words the sheet is holding, so next Monday they are one tap away. */
    data class SaveTemplate(val title: String, val priority: Priority) : TasksIntent

    data class DeleteTemplate(val templateId: String) : TasksIntent

    /** Picks a row for a bulk action, or unpicks it. */
    data class ToggleSelected(val taskId: String) : TasksIntent

    /** Switches picking on without picking anything yet. */
    data object StartSelection : TasksIntent

    /** A handful at once: one read of the board, one write, one undo bar holding all of them. */
    data class CompleteMany(val taskIds: Set<String>) : TasksIntent

    data class DeleteMany(val taskIds: Set<String>) : TasksIntent

    data object ClearSelection : TasksIntent
}
