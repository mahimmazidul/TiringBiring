package com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.usecase.DeleteTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTaskUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ToggleTaskCompletionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class TaskDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeTask: ObserveTaskUseCase,
    private val toggleCompletion: ToggleTaskCompletionUseCase,
    private val deleteTasks: DeleteTasksUseCase,
) : ViewModel() {

    private val taskId: String = checkNotNull(savedStateHandle[TaskDetailArgs.TASK_ID])

    private val events = Channel<TaskDetailEvent>(Channel.BUFFERED)
    val eventFlow: Flow<TaskDetailEvent> = events.receiveAsFlow()

    val uiState: StateFlow<TaskDetailUiState> = observeTask(taskId)
        .map { task -> task?.let(TaskDetailUiState::Ready) ?: TaskDetailUiState.Loading }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = TaskDetailUiState.Loading,
        )

    fun onToggleCompletion() {
        viewModelScope.launch { toggleCompletion(taskId) }
    }

    fun onDelete() {
        val current = uiState.value as? TaskDetailUiState.Ready ?: return
        viewModelScope.launch {
            deleteTasks(listOf(current.task))
            events.send(TaskDetailEvent.Deleted)
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
