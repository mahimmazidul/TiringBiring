package com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.model.VoiceNote
import com.mahimmazidul.tiringbiring.core.domain.repository.ProjectRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TagRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.usecase.CreateProjectUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveProjectsUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTagsUseCase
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
    observeProjects: ObserveProjectsUseCase,
    observeTags: ObserveTagsUseCase,
    private val tagRepository: TagRepository,
    private val projectRepository: ProjectRepository,
    private val taskRepository: TaskRepository,
    private val createProject: CreateProjectUseCase,
    private val clock: com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider,
) : ViewModel() {

    private val taskId: String = checkNotNull(savedStateHandle[TaskDetailArgs.TASK_ID])

    private val events = Channel<TaskDetailEvent>(Channel.BUFFERED)
    val eventFlow: Flow<TaskDetailEvent> = events.receiveAsFlow()

    val uiState: StateFlow<TaskDetailUiState> = combine(
        observeTask(taskId),
        voiceNotes.observeForTask(taskId),
        observeProjects(),
        observeTags(),
    ) { task, notes, projects, tagLibrary ->
        task?.let { ready ->
            TaskDetailUiState.Ready(
                task = ready,
                voiceNotes = notes,
                projects = projects,
                tags = tagLibrary.tags,
                tagIds = tagLibrary.byTask[ready.id].orEmpty().map { tag -> tag.id }.toSet(),
            )
        } ?: TaskDetailUiState.Loading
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

    fun onTag(tagId: String) {
        val ready = uiState.value as? TaskDetailUiState.Ready ?: return
        val next = if (tagId in ready.tagIds) ready.tagIds - tagId else ready.tagIds + tagId
        viewModelScope.launch { tagRepository.setTaskTags(taskId, next.toList()) }
    }

    fun onProject(projectId: String) {
        val ready = uiState.value as? TaskDetailUiState.Ready ?: return
        // Choosing the box it is already in takes it out again.
        val next = if (ready.task.projectId == projectId) null else projectId
        viewModelScope.launch { taskRepository.upsert(ready.task.copy(projectId = next)) }
    }

    fun onRepeatDay(day: java.time.DayOfWeek) {
        val ready = uiState.value as? TaskDetailUiState.Ready ?: return
        val current = ready.task.repeatDays
        val next = if (day in current) current - day else current + day
        viewModelScope.launch { taskRepository.upsert(ready.task.copy(repeatDays = next)) }
    }

    /** A new project made from the task's own screen is a project this task is in. */
    fun onCreateProject(name: String) {
        val ready = uiState.value as? TaskDetailUiState.Ready ?: return
        viewModelScope.launch {
            createProject(name)?.let { projectId ->
                taskRepository.upsert(ready.task.copy(projectId = projectId))
            }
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
