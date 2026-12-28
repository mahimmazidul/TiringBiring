package com.mahimmazidul.tiringbiring.feature.tasks.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.model.Project
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.usecase.CreateTagUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.CreateTaskUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.DeleteTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveOpenTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveProjectsUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveSubtasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTagsUseCase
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
    observeSubtasks: ObserveSubtasksUseCase,
    observeProjects: ObserveProjectsUseCase,
    observeTags: ObserveTagsUseCase,
    private val createTask: CreateTaskUseCase,
    private val createTag: CreateTagUseCase,
    private val toggleCompletion: ToggleTaskCompletionUseCase,
    private val deleteTasks: DeleteTasksUseCase,
    private val restoreTasks: RestoreTasksUseCase,
    private val reorderTasks: ReorderTasksUseCase,
) : ViewModel() {

    private val editorVisible = MutableStateFlow(false)
    private val pendingUndo = MutableStateFlow<List<Task>>(emptyList())
    private val tagFieldOpen = MutableStateFlow(false)
    private val activeTagId = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TasksUiState> = combine(
        combine(
            observeOpenTasks(),
            observeSubtasks(),
            observeProjects(),
        ) { tasks, subtasks, projects -> Board(tasks, subtasks, projects) },
        observeTags(),
        combine(editorVisible, pendingUndo, tagFieldOpen, activeTagId) { editor, undo, tagOpen, tagId ->
            Draft(
                isEditorVisible = editor,
                pendingUndo = undo,
                isTagFieldOpen = tagOpen,
                activeTagId = tagId,
            )
        },
    ) { board, tags, draft ->
        TasksUiState(
            isLoading = false,
            tasks = board.tasks,
            isEditorVisible = draft.isEditorVisible,
            pendingUndo = draft.pendingUndo,
            project = summaryOf(board),
            tags = tags.tags,
            tagsByTask = tags.byTask,
            subtasksByParent = board.subtasks.groupBy { subtask -> subtask.parentTaskId.orEmpty() },
            activeTagId = draft.activeTagId,
            isTagFieldOpen = draft.isTagFieldOpen,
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
            TasksIntent.OpenTagField -> tagFieldOpen.value = true
            TasksIntent.DismissTagField -> tagFieldOpen.value = false
            is TasksIntent.CreateTag -> makeTag(intent.name)
            is TasksIntent.SelectTag -> activeTagId.value = intent.tagId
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

    private fun makeTag(name: String) {
        viewModelScope.launch {
            // A blank name is not a tag, so the field stays open and the button does nothing.
            if (createTag(name) != null) tagFieldOpen.value = false
        }
    }

    /** The card speaks for the project with the most work left in it; a bare count is no card. */
    private fun summaryOf(board: Board): ProjectSummary? {
        val open = board.tasks.filterNot { it.isCompleted }
        val subtasksLeft = board.subtasks.count { subtask -> !subtask.isCompleted }
        return board.projects
            .map { project ->
                val inProject = open.filter { task -> task.projectId == project.id }
                val doneInProject = board.tasks.count { task ->
                    task.projectId == project.id && task.isCompleted
                }
                ProjectSummary(
                    project = project,
                    done = doneInProject,
                    total = inProject.size + doneInProject,
                    subtasksLeft = subtasksLeft,
                )
            }
            .filter { summary -> summary.total > 0 }
            .maxByOrNull { summary -> summary.total - summary.done }
    }

    /** The three reads that make a board, before the tags and the transient state join. */
    private data class Board(
        val tasks: List<Task>,
        val subtasks: List<Task>,
        val projects: List<Project>,
    )

    /** The four things the reader can change without touching a task. */
    private data class Draft(
        val isEditorVisible: Boolean,
        val pendingUndo: List<Task>,
        val isTagFieldOpen: Boolean,
        val activeTagId: String?,
    )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
