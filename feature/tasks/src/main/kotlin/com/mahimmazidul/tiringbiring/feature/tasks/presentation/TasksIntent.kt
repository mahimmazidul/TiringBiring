package com.mahimmazidul.tiringbiring.feature.tasks.presentation

import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import java.time.Instant

sealed interface TasksIntent {

    data class ToggleCompletion(val taskId: String) : TasksIntent

    data class Delete(val taskId: String) : TasksIntent

    data class Create(
        val title: String,
        val priority: Priority,
        val dueAt: Instant?,
    ) : TasksIntent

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
}
