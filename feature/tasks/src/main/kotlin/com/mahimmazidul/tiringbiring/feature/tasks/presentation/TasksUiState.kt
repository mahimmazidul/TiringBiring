package com.mahimmazidul.tiringbiring.feature.tasks.presentation

import com.mahimmazidul.tiringbiring.core.domain.model.Project
import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingAnniversary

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
) {
    val isEmpty: Boolean get() = !isLoading && tasks.isEmpty()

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
