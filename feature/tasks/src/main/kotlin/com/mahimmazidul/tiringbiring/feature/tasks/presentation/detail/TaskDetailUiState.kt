package com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail

import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.model.VoiceNote

sealed interface TaskDetailUiState {

    data object Loading : TaskDetailUiState

    data class Ready(
        val task: Task,
        val voiceNotes: List<VoiceNote> = emptyList(),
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
