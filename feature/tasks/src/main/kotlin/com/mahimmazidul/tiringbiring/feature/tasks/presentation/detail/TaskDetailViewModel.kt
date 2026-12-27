package com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.model.VoiceNote
import com.mahimmazidul.tiringbiring.core.domain.repository.VoiceNoteRepository
import com.mahimmazidul.tiringbiring.core.domain.usecase.DeleteTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTaskUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ToggleTaskCompletionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class TaskDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeTask: ObserveTaskUseCase,
    private val toggleCompletion: ToggleTaskCompletionUseCase,
    private val deleteTasks: DeleteTasksUseCase,
    private val voiceNotes: VoiceNoteRepository,
    private val clock: com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider,
) : ViewModel() {

    private val taskId: String = checkNotNull(savedStateHandle[TaskDetailArgs.TASK_ID])

    private val events = Channel<TaskDetailEvent>(Channel.BUFFERED)
    val eventFlow: Flow<TaskDetailEvent> = events.receiveAsFlow()

    val uiState: StateFlow<TaskDetailUiState> = combine(
        observeTask(taskId),
        voiceNotes.observeForTask(taskId),
    ) { task, notes ->
        task?.let { ready -> TaskDetailUiState.Ready(task = ready, voiceNotes = notes) }
            ?: TaskDetailUiState.Loading
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = TaskDetailUiState.Loading,
        )

    fun onToggleCompletion() {
        viewModelScope.launch { toggleCompletion(taskId) }
    }

    /** A finished recording becomes a row; the file itself is already on disk. */
    fun onVoiceNoteRecorded(filePath: String, durationMillis: Long) {
        val note = VoiceNote(
            id = java.util.UUID.randomUUID().toString(),
            taskId = taskId,
            filePath = filePath,
            durationMillis = durationMillis,
            createdAt = clock.now(),
        )
        viewModelScope.launch { voiceNotes.add(note) }
    }

    fun onVoiceNoteDeleted(note: VoiceNote) {
        viewModelScope.launch {
            voiceNotes.delete(note.id)
            // The row is the only pointer to the file, so the file goes with it.
            java.io.File(note.filePath).delete()
        }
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
