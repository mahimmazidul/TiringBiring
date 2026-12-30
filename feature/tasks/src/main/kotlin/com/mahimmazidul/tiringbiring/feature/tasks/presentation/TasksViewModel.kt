package com.mahimmazidul.tiringbiring.feature.tasks.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.usecase.CreateTagUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ManageBoardUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.CreateTaskUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ReorderTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.DeletedTasks
import com.mahimmazidul.tiringbiring.core.domain.usecase.RestoreTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ToggleTaskCompletionUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.UndoableDeleteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class TasksViewModel @Inject constructor(
    reader: TasksBoardReader,
    private val createTask: CreateTaskUseCase,
    private val createTag: CreateTagUseCase,
    private val toggleCompletion: ToggleTaskCompletionUseCase,
    private val undoableDelete: UndoableDeleteUseCase,
    private val restoreTasks: RestoreTasksUseCase,
    private val reorderTasks: ReorderTasksUseCase,
    private val boardAdmin: ManageBoardUseCase,
    private val shapes: TaskTemplatesHost,
) : ViewModel() {

    /** The drawer's own verbs, kept out of this class's fourteen. */
    val admin = TasksBoardAdmin(boardAdmin = boardAdmin, scope = viewModelScope)

    private val editorVisible = MutableStateFlow(false)

    /** What a delete took away and has not yet given up on. The undo bar reads its tasks. */
    private val heldDeletion = MutableStateFlow(DeletedTasks.EMPTY)
    private val pendingUndo = heldDeletion.map { held -> held.tasks }

    /** The clock behind the undo bar. Deleting again starts a fresh one; running out hides the bar. */
    private var undoExpiry: Job? = null
    private val tagFieldOpen = MutableStateFlow(false)
    private val activeTagId = MutableStateFlow<String?>(null)

    /** Rows picked for a bulk action, and whether picking is switched on at all. */
    private val selection = MutableStateFlow<Set<String>>(emptySet())
    private val selectionMode = MutableStateFlow(false)
    private val picking = combine(selection, selectionMode) { ids, mode -> ids to mode }

    val uiState: StateFlow<TasksUiState> = combine(
        combine(reader.board, shapes.templates()) { board, templates -> board to templates },
        combine(
            editorVisible,
            pendingUndo,
            tagFieldOpen,
            activeTagId,
            picking,
        ) { editor, undo, tagOpen, tagId, pickedRows ->
            Draft(
                isEditorVisible = editor,
                pendingUndo = undo,
                isTagFieldOpen = tagOpen,
                activeTagId = tagId,
                selection = pickedRows.first,
                selecting = pickedRows.second,
            )
        },
    ) { boardAndShapes, draft ->
        val board = boardAndShapes.first
        TasksUiState(
            isLoading = false,
            tasks = board.tasks,
            isEditorVisible = draft.isEditorVisible,
            pendingUndo = draft.pendingUndo,
            project = summariseProject(board),
            projects = board.projects,
            tags = board.tags.tags,
            tagsByTask = board.tags.byTask,
            subtasksByParent = board.subtasks.groupBy { subtask -> subtask.parentTaskId.orEmpty() },
            activeTagId = draft.activeTagId,
            selection = draft.selection,
            selecting = draft.selecting,
            isTagFieldOpen = draft.isTagFieldOpen,
            nextAnniversary = board.anniversary,
            done = board.done,
            templates = boardAndShapes.second,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = TasksUiState(),
    )

    fun onIntent(intent: TasksIntent) {
        when (intent) {
            is TasksIntent.ToggleCompletion ->
                viewModelScope.launch { toggleCompletion(intent.taskId) }
            is TasksIntent.Delete -> delete(intent.taskId)
            is TasksIntent.Create -> create(intent.draft)
            is TasksIntent.CreateSubtask -> create(
                TaskDraft(title = intent.title, parentTaskId = intent.parentId),
            )
            is TasksIntent.Move -> move(intent)
            is TasksIntent.CompleteMany -> completeMany(intent.taskIds)
            is TasksIntent.DeleteMany -> deleteMany(intent.taskIds)
            else -> onScreenIntent(intent)
        }
    }

    /** The sheet, the drawer, the tag filter, the picking and the saved shapes. */
    private fun onScreenIntent(intent: TasksIntent) {
        when (intent) {
            TasksIntent.OpenEditor -> editorVisible.value = true
            TasksIntent.DismissEditor -> editorVisible.value = false
            TasksIntent.UndoDelete -> undo()
            TasksIntent.DismissUndo -> {
                undoExpiry?.cancel()
                dropHeldDeletion()
            }

            is TasksIntent.ToggleSelected, TasksIntent.StartSelection,
            TasksIntent.ClearSelection -> onPickIntent(intent)

            is TasksIntent.CreateTag, is TasksIntent.SelectTag,
            TasksIntent.OpenTagField, TasksIntent.DismissTagField -> onTagIntent(intent)

            is TasksIntent.SaveTemplate, is TasksIntent.DeleteTemplate -> onShapeIntent(intent)
            else -> Unit
        }
    }

    /** Marking rows, which is what the pill under the tags switches on and off. */
    private fun onPickIntent(intent: TasksIntent) {
        when (intent) {
            is TasksIntent.ToggleSelected -> {
                selectionMode.value = true
                selection.value = selection.value.let { chosen ->
                    if (intent.taskId in chosen) chosen - intent.taskId else chosen + intent.taskId
                }
            }

            TasksIntent.StartSelection -> selectionMode.value = true
            TasksIntent.ClearSelection -> {
                selection.value = emptySet()
                selectionMode.value = false
            }

            else -> Unit
        }
    }

    private fun onTagIntent(intent: TasksIntent) {
        when (intent) {
            TasksIntent.OpenTagField -> tagFieldOpen.value = true
            TasksIntent.DismissTagField -> tagFieldOpen.value = false
            is TasksIntent.CreateTag -> makeTag(intent.name)
            is TasksIntent.SelectTag -> activeTagId.value = intent.tagId
            else -> Unit
        }
    }

    private fun onShapeIntent(intent: TasksIntent) {
        when (intent) {
            is TasksIntent.SaveTemplate -> shapes.save(
                scope = viewModelScope,
                title = intent.title,
                priority = intent.priority,
            )

            is TasksIntent.DeleteTemplate -> {
                val template = uiState.value.templates
                    .firstOrNull { candidate -> candidate.id == intent.templateId }
                    ?: return
                shapes.remove(scope = viewModelScope, template = template)
            }

            else -> Unit
        }
    }

    /**
     * A handful is finished together, read from the board once: doing it one intent at a time could
     * read a board that had already lost the first row.
     */
    private fun completeMany(taskIds: Set<String>) {
        viewModelScope.launch {
            taskIds.forEach { taskId -> toggleCompletion(taskId) }
        }
        onPickIntent(TasksIntent.ClearSelection)
    }

    /** Deleting a handful leaves every one of them behind the same undo bar. */
    private fun deleteMany(taskIds: Set<String>) {
        val picked = uiState.value.tasks.filter { task -> task.id in taskIds }
        if (picked.isEmpty()) return

        // A task's steps are rows nobody can delete by hand: they go with it, and come back with it.
        val family = picked.flatMap { task ->
            listOf(task) + uiState.value.subtasksByParent[task.id].orEmpty()
        }
        viewModelScope.launch {
            heldDeletion.value = heldDeletion.value + undoableDelete.hold(family)
        }
        offerUndoForAWhile()
        onPickIntent(TasksIntent.ClearSelection)
    }

    private fun delete(taskId: String) {
        val task = uiState.value.tasks.firstOrNull { it.id == taskId } ?: return

        val family = listOf(task) + uiState.value.subtasksByParent[task.id].orEmpty()
        viewModelScope.launch {
            heldDeletion.value = heldDeletion.value + undoableDelete.hold(family)
        }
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
            dropHeldDeletion()
        }
    }

    /** The offer has lapsed: the tasks stay gone and so, now, do their copies. */
    private fun dropHeldDeletion() {
        val dropped = heldDeletion.value
        heldDeletion.value = DeletedTasks.EMPTY
        if (dropped.isEmpty) return
        viewModelScope.launch { undoableDelete.discard(dropped) }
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
        val restorable = heldDeletion.value
        heldDeletion.value = DeletedTasks.EMPTY
        if (restorable.isEmpty) return
        viewModelScope.launch { restoreTasks(restorable) }
    }

    private fun makeTag(name: String) {
        viewModelScope.launch {
            // A blank name is not a tag, so the field stays open and the button does nothing.
            if (createTag(name) != null) tagFieldOpen.value = false
        }
    }


    /** The things the screen holds without touching a task. */
    private data class Draft(
        val isEditorVisible: Boolean,
        val pendingUndo: List<Task>,
        val isTagFieldOpen: Boolean,
        val activeTagId: String?,
        val selection: Set<String>,
        val selecting: Boolean,
    )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val UNDO_WINDOW_MILLIS = 6_000L
    }
}

/** The card speaks for the project with the most work left in it; a bare count is no card. */
private fun summariseProject(board: TasksBoardReader.Board): ProjectSummary? {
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

/** The word most of a project's tasks wear, or none if they wear none. */
private fun commonTag(tasks: List<Task>, byTask: Map<String, List<Tag>>): Tag? = tasks
    .flatMap { task -> byTask[task.id].orEmpty() }
    .groupingBy { tag -> tag }
    .eachCount()
    .maxByOrNull { entry -> entry.value }
    ?.key
