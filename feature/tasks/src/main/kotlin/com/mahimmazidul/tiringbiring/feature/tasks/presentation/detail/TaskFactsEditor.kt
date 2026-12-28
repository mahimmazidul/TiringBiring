package com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail

import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.repository.TagRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.usecase.CreateProjectUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.CreateTaskUseCase
import java.time.DayOfWeek
import javax.inject.Inject

/**
 * The four things a task's own screen can change about it, in one place: its words, its box, the
 * days it comes back, and a box invented on the spot. Each write is one row, never a rewrite.
 */
class TaskFactsEditor @Inject constructor(
    private val tagRepository: TagRepository,
    private val taskRepository: TaskRepository,
    private val createProject: CreateProjectUseCase,
    private val createTask: CreateTaskUseCase,
) {

    /** Ticking the tag it already wears takes it off. */
    suspend fun toggleTag(task: Task, tagIds: Set<String>, tagId: String) {
        val next = if (tagId in tagIds) tagIds - tagId else tagIds + tagId
        tagRepository.setTaskTags(task.id, next.toList())
    }

    /** Choosing the box it is already in takes it out of every box. */
    suspend fun setProject(task: Task, projectId: String) {
        val next = if (task.projectId == projectId) null else projectId
        taskRepository.upsert(task.copy(projectId = next))
    }

    suspend fun toggleRepeatDay(task: Task, day: DayOfWeek) {
        val current = task.repeatDays
        val next = if (day in current) current - day else current + day
        taskRepository.upsert(task.copy(repeatDays = next))
    }

    /** A subtask written here hangs off this task, with nothing else asked of it. */
    suspend fun addSubtask(task: Task, title: String) {
        createTask(title = title, parentTaskId = task.id)
    }

    /** A project invented here is a project this task is in. */
    suspend fun createProjectFor(task: Task, name: String) {
        val projectId = createProject(name) ?: return
        taskRepository.upsert(task.copy(projectId = projectId))
    }
}
