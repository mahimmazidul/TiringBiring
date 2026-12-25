package com.mahimmazidul.tiringbiring.feature.tasks.presentation

import com.mahimmazidul.tiringbiring.core.domain.model.Task

data class TasksUiState(
    val isLoading: Boolean = true,
    val tasks: List<Task> = emptyList(),
    val isEditorVisible: Boolean = false,
    val pendingUndo: List<Task> = emptyList(),
) {
    val isEmpty: Boolean get() = !isLoading && tasks.isEmpty()
}
