package com.mahimmazidul.tiringbiring.feature.tasks.presentation

import com.mahimmazidul.tiringbiring.core.domain.model.Project
import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.model.TaskTemplate
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingAnniversary
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId

data class TasksUiState(
    val isLoading: Boolean = true,
    val tasks: List<Task> = emptyList(),
    val isEditorVisible: Boolean = false,
    val pendingUndo: List<Task> = emptyList(),
    /** The project the card at the top speaks for: the one with the most work still open. */
    val project: ProjectSummary? = null,
    val projects: List<Project> = emptyList(),
    val tags: List<Tag> = emptyList(),
    /** Which tags each task wears, so a row can show them without a second read. */
    val tagsByTask: Map<String, List<Tag>> = emptyMap(),
    /** The tasks that hang off each task, by parent id. */
    val subtasksByParent: Map<String, List<Task>> = emptyMap(),
    /** Null means every task; a tag id means only the rows wearing it. */
    val activeTagId: String? = null,
    /** True while the little "+ tag" field is open. */
    val isTagFieldOpen: Boolean = false,
    val nextAnniversary: UpcomingAnniversary? = null,
    /** Everything that has been ticked off, newest first — the page that looks backwards. */
    val done: List<Task> = emptyList(),
    /** Task shapes worth writing again, newest first. */
    val templates: List<TaskTemplate> = emptyList(),
    /** The rows picked for a bulk action. */
    val selection: Set<String> = emptySet(),
    /** True while rows can be picked, which the pill under the tags turns on and off. */
    val selecting: Boolean = false,
) {
    val isEmpty: Boolean get() = !isLoading && tasks.isEmpty()

    val isSelecting: Boolean get() = selecting || selection.isNotEmpty()

    /** What the list actually draws: everything, or one tag's rows. */
    val visibleTasks: List<Task>
        get() {
            val tagId = activeTagId ?: return tasks
            return tasks.filter { task ->
                tagsByTask[task.id].orEmpty().any { tag -> tag.id == tagId }
            }
        }

    fun tagsOf(task: Task): List<Tag> = tagsByTask[task.id].orEmpty()

    fun subtasksOf(task: Task): List<Task> = subtasksByParent[task.id].orEmpty()

    /**
     * Every open row the calendar can put on a day, subtasks included: a subtask with a date is as
     * real as its parent, and hiding it would make the month lie by omission.
     */
    val datedTasks: List<Task>
        get() {
            val children = subtasksByParent.values.flatten()
            return (tasks + children).filterNot { task -> task.isCompleted }
        }

    /** How much was finished today, which is the number the board's ring is allowed to claim. */
    val doneToday: Int
        get() {
            val zone = ZoneId.systemDefault()
            val today = LocalDate.now(zone)
            return done.count { task ->
                task.completedAt?.atZone(zone)?.toLocalDate() == today
            }
        }

    /** How much was finished since Monday, for the page that keeps the record. */
    val doneThisWeek: Int
        get() {
            val zone = ZoneId.systemDefault()
            val monday = LocalDate.now(zone).with(DayOfWeek.MONDAY)
            return done.count { task ->
                val stamp = task.completedAt ?: return@count false
                !stamp.atZone(zone).toLocalDate().isBefore(monday)
            }
        }
}

/** A project and its arithmetic, as the card at the top of the list prints it. */
data class ProjectSummary(
    val project: Project,
    val done: Int,
    val total: Int,
    val subtasksLeft: Int,
    /** The word the project's tasks wear most often, shown beside the kicker. */
    val label: Tag? = null,
) {
    val progress: Float get() = if (total == 0) 0f else done.toFloat() / total
}
