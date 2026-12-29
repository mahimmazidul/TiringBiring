package com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.model.RepeatRule
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveProjectsUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTagsUseCase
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
    observeProjects: ObserveProjectsUseCase,
    observeTags: ObserveTagsUseCase,
    private val facts: TaskFactsEditor,
    mediaFactory: TaskMediaHostFactory,
) : ViewModel() {

    private val taskId: String = checkNotNull(savedStateHandle[TaskDetailArgs.TASK_ID])

    private val events = Channel<TaskDetailEvent>(Channel.BUFFERED)
    val eventFlow: Flow<TaskDetailEvent> = events.receiveAsFlow()

    private val editor = MutableStateFlow<TaskEditDraft?>(null)

    /** Recordings and attached files, kept out of this class's own list of jobs. */
    val media: TaskMediaHost = mediaFactory.create(scope = viewModelScope, taskId = taskId)

    private val catalogue = combine(
        media.voiceNotes(),
        media.attachments(),
        editor,
    ) { notes, attachments, openEditor -> Triple(notes, attachments, openEditor) }

    val uiState: StateFlow<TaskDetailUiState> = combine(
        observeTask(taskId),
        observeProjects(),
        observeTags(),
        catalogue,
    ) { task, projects, tagLibrary, extras ->
        task?.let { ready ->
            TaskDetailUiState.Ready(
                task = ready,
                voiceNotes = extras.first,
                attachments = extras.second,
                projects = projects,
                tags = tagLibrary.tags,
                tagIds = tagLibrary.byTask[ready.id].orEmpty().map { tag -> tag.id }.toSet(),
                editor = extras.third,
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
