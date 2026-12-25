package com.mahimmazidul.tiringbiring.feature.tasks.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.usecase.CreateTaskUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.DeleteTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveOpenTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ReorderTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.RestoreTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ToggleTaskCompletionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class TasksViewModel @Inject constructor(
    observeOpenTasks: ObserveOpenTasksUseCase,
    private val createTask: CreateTaskUseCase,
    private val toggleCompletion: ToggleTaskCompletionUseCase,
    private val deleteTasks: DeleteTasksUseCase,
    private val restoreTasks: RestoreTasksUseCase,
    private val reorderTasks: ReorderTasksUseCase,
) : ViewModel() {

    private val editorVisible = MutableStateFlow(false)
    private val pendingUndo = MutableStateFlow<List<Task>>(emptyList())

    val uiState: StateFlow<TasksUiState> = combine(
        observeOpenTasks(),
        editorVisible,
        pendingUndo,
    ) { tasks, isEditorVisible, undoable ->
        TasksUiState(
            isLoading = false,
            tasks = tasks,
            isEditorVisible = isEditorVisible,
            pendingUndo = undoable,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = TasksUiState(),
    )

    fun onIntent(intent: TasksIntent) {
        when (intent) {
            is TasksIntent.ToggleCompletion -> toggle(intent.taskId)
            is TasksIntent.Delete -> delete(intent.taskId)
            is TasksIntent.Create -> create(intent)
            is TasksIntent.Move -> move(intent)
            TasksIntent.OpenEditor -> editorVisible.value = true
            TasksIntent.DismissEditor -> editorVisible.value = false
            TasksIntent.UndoDelete -> undo()
            TasksIntent.DismissUndo -> pendingUndo.value = emptyList()
        }
    }

    private fun toggle(taskId: String) {
        viewModelScope.launch { toggleCompletion(taskId) }
    }

    private fun delete(taskId: String) {
        val task = uiState.value.tasks.firstOrNull { it.id == taskId } ?: return
        pendingUndo.value = pendingUndo.value + task
        viewModelScope.launch { deleteTasks(listOf(task)) }
    }

    private fun create(intent: TasksIntent.Create) {
        viewModelScope.launch {
            createTask(
                title = intent.title,
                priority = intent.priority,
                dueAt = intent.dueAt,
            ).onSuccess { editorVisible.value = false }
        }
    }

    private fun move(intent: TasksIntent.Move) {
        val visible = uiState.value.tasks
        viewModelScope.launch { reorderTasks(visible, intent.fromIndex, intent.toIndex) }
    }

    private fun undo() {
        val restorable = pendingUndo.value
        pendingUndo.value = emptyList()
        if (restorable.isEmpty()) return
        viewModelScope.launch { restoreTasks(restorable) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
