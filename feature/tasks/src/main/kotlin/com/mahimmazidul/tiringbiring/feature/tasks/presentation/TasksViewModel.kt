package com.mahimmazidul.tiringbiring.feature.tasks.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.model.Project
import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.usecase.CreateTagUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ManageBoardUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.CreateTaskUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.DeleteTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ReorderTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.RestoreTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ToggleTaskCompletionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class TasksViewModel @Inject constructor(
    reader: TasksBoardReader,
    private val createTask: CreateTaskUseCase,
    private val createTag: CreateTagUseCase,
    private val toggleCompletion: ToggleTaskCompletionUseCase,
    private val deleteTasks: DeleteTasksUseCase,
    private val restoreTasks: RestoreTasksUseCase,
    private val reorderTasks: ReorderTasksUseCase,
    private val boardAdmin: ManageBoardUseCase,
) : ViewModel() {

    private val editorVisible = MutableStateFlow(false)
    private val pendingUndo = MutableStateFlow<List<Task>>(emptyList())

    /** The clock behind the undo bar. Deleting again starts a fresh one; running out hides the bar. */
    private var undoExpiry: Job? = null
    private val tagFieldOpen = MutableStateFlow(false)
    private val activeTagId = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TasksUiState> = combine(
        reader.board,
        combine(editorVisible, pendingUndo, tagFieldOpen, activeTagId) { editor, undo, tagOpen, tagId ->
            Draft(
                isEditorVisible = editor,
                pendingUndo = undo,
                isTagFieldOpen = tagOpen,
                activeTagId = tagId,
            )
        },
    ) { board, draft ->
        TasksUiState(
            isLoading = false,
            tasks = board.tasks,
            isEditorVisible = draft.isEditorVisible,
            pendingUndo = draft.pendingUndo,
            project = summaryOf(board),
            projects = board.projects,
            tags = board.tags.tags,
            tagsByTask = board.tags.byTask,
            subtasksByParent = board.subtasks.groupBy { subtask -> subtask.parentTaskId.orEmpty() },
            activeTagId = draft.activeTagId,
            isTagFieldOpen = draft.isTagFieldOpen,
            nextAnniversary = board.anniversary,
            done = board.done,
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
            is TasksIntent.Create -> create(intent.draft)
            is TasksIntent.CreateSubtask -> create(
                TaskDraft(title = intent.title, parentTaskId = intent.parentId),
            )
            is TasksIntent.Move -> move(intent)
            TasksIntent.OpenEditor -> editorVisible.value = true
            TasksIntent.DismissEditor -> editorVisible.value = false
            TasksIntent.UndoDelete -> undo()
            TasksIntent.DismissUndo -> {
                undoExpiry?.cancel()
                pendingUndo.value = emptyList()
            }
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
        offerUndoForAWhile()
    }

    /**
     * The bar is an offer, not a fixture: it stays for as long as an undo is usually wanted and
     * then leaves by itself, so a deleted task cannot park a button at the bottom of the board.
     */
    private fun offerUndoForAWhile() {
        undoExpiry?.cancel()
        undoExpiry = viewModelScope.launch {
            delay(UNDO_WINDOW_MILLIS)
            pendingUndo.value = emptyList()
        }
    }

    /** One draft in, one task out; the sheet closes only when the task was really written. */
    private fun create(draft: TaskDraft) {
        viewModelScope.launch {
            createTask(
                title = draft.title,
                priority = draft.priority,
                dueAt = draft.dueAt,
                parentTaskId = draft.parentTaskId,
                repeat = draft.repeat,
            ).onSuccess { editorVisible.value = false }
        }
    }

    private fun move(intent: TasksIntent.Move) {
        val visible = uiState.value.tasks
        viewModelScope.launch { reorderTasks(visible, intent.fromIndex, intent.toIndex) }
    }

    private fun undo() {
        undoExpiry?.cancel()
        val restorable = pendingUndo.value
        pendingUndo.value = emptyList()
        if (restorable.isEmpty()) return
        viewModelScope.launch { restoreTasks(restorable) }
    }

    fun onRenameTag(tag: Tag, name: String) {
        viewModelScope.launch { boardAdmin.renameTag(tag, name) }
    }

    fun onDeleteTag(tagId: String) {
        viewModelScope.launch { boardAdmin.deleteTag(tagId) }
    }

    fun onRenameProject(project: Project, name: String) {
        viewModelScope.launch { boardAdmin.renameProject(project, name) }
    }

    fun onDeleteProject(projectId: String) {
        viewModelScope.launch { boardAdmin.deleteProject(projectId) }
    }

    fun onCreateProject(name: String) {
        viewModelScope.launch { boardAdmin.createProject(name) }
    }

    private fun makeTag(name: String) {
        viewModelScope.launch {
            // A blank name is not a tag, so the field stays open and the button does nothing.
            if (createTag(name) != null) tagFieldOpen.value = false
        }
    }

    /** The card speaks for the project with the most work left in it; a bare count is no card. */
    /** The word most of a project's tasks wear, or none if they wear none. */
    private fun commonTag(tasks: List<Task>, byTask: Map<String, List<Tag>>): Tag? = tasks
        .flatMap { task -> byTask[task.id].orEmpty() }
        .groupingBy { tag -> tag }
        .eachCount()
        .maxByOrNull { entry -> entry.value }
        ?.key

    private fun summaryOf(board: TasksBoardReader.Board): ProjectSummary? {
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
                    label = commonTag(inProject, board.tags.byTask),
                )
            }
            .filter { summary -> summary.total > 0 }
            .maxByOrNull { summary -> summary.total - summary.done }
    }

    /** The four things the reader can change without touching a task. */
    private data class Draft(
        val isEditorVisible: Boolean,
        val pendingUndo: List<Task>,
        val isTagFieldOpen: Boolean,
        val activeTagId: String?,
    )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val UNDO_WINDOW_MILLIS = 6_000L
    }
}
