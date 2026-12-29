package com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.model.RepeatRule
import com.mahimmazidul.tiringbiring.core.domain.model.VoiceNote
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveProjectsUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTagsUseCase
import com.mahimmazidul.tiringbiring.core.domain.repository.VoiceNoteRepository
import com.mahimmazidul.tiringbiring.core.domain.usecase.DeleteTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTaskUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ToggleTaskCompletionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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
    private val facts: TaskFactsEditor,
    private val clock: com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider,
) : ViewModel() {

    private val taskId: String = checkNotNull(savedStateHandle[TaskDetailArgs.TASK_ID])

    private val events = Channel<TaskDetailEvent>(Channel.BUFFERED)
    val eventFlow: Flow<TaskDetailEvent> = events.receiveAsFlow()

    private val editor = MutableStateFlow<TaskEditDraft?>(null)

    val uiState: StateFlow<TaskDetailUiState> = combine(
        observeTask(taskId),
        voiceNotes.observeForTask(taskId),
        observeProjects(),
        observeTags(),
        editor,
    ) { task, notes, projects, tagLibrary, openEditor ->
        task?.let { ready ->
            TaskDetailUiState.Ready(
                task = ready,
                voiceNotes = notes,
                projects = projects,
                tags = tagLibrary.tags,
                tagIds = tagLibrary.byTask[ready.id].orEmpty().map { tag -> tag.id }.toSet(),
                editor = openEditor,
            )
        } ?: TaskDetailUiState.Loading
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = TaskDetailUiState.Loading,
        )

    /** Opens the sheet that can change the words, the notes under them, and the priority. */
    fun onEdit() {
        val ready = ready() ?: return
        editor.value = TaskEditDraft.of(ready.task)
    }

    fun onEditIntent(intent: TaskEditIntent) {
        val current = editor.value
        when (intent) {
            is TaskEditIntent.TitleChanged -> editor.value = current?.copy(title = intent.value)
            is TaskEditIntent.NotesChanged -> editor.value = current?.copy(notes = intent.value)
            is TaskEditIntent.PriorityChanged ->
                editor.value = current?.copy(priority = intent.value)
            TaskEditIntent.Close -> editor.value = null
            TaskEditIntent.Save -> saveEdit()
        }
    }

    private fun saveEdit() {
        val draft = editor.value ?: return
        val task = ready()?.task ?: return
        if (!draft.canSave) return

        viewModelScope.launch {
            facts.rewrite(
                task = task,
                title = draft.title,
                notes = draft.notes,
                priority = draft.priority,
            )
            editor.value = null
        }
    }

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
        val ready = ready() ?: return
        viewModelScope.launch { facts.toggleTag(ready.task, ready.tagIds, tagId) }
    }

    fun onProject(projectId: String) {
        val ready = ready() ?: return
        viewModelScope.launch { facts.setProject(ready.task, projectId) }
    }

    /** The rule replaces the one before it, so a task can be moved from Mondays to every third day. */
    fun onRepeat(rule: RepeatRule) {
        val ready = ready() ?: return
        viewModelScope.launch { facts.setRepeat(ready.task, rule) }
    }

    /** A day from the calendar, keeping the hour the task already had. */
    fun onDueDate(date: LocalDate?) {
        val ready = ready() ?: return
        viewModelScope.launch { facts.setDueDate(ready.task, date) }
    }

    fun onCreateProject(name: String) {
        val ready = ready() ?: return
        viewModelScope.launch { facts.createProjectFor(ready.task, name) }
    }

    private fun ready(): TaskDetailUiState.Ready? = uiState.value as? TaskDetailUiState.Ready

    fun onAddSubtask(title: String) {
        val task = ready()?.task ?: return
        viewModelScope.launch { facts.addSubtask(task = task, title = title) }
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
