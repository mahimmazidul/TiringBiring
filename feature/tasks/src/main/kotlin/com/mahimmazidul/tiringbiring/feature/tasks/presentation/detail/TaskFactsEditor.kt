package com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail

import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.RepeatRule
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.repository.TagRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.time.TaskRecurrence
import com.mahimmazidul.tiringbiring.core.domain.usecase.CreateProjectUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.CreateTaskUseCase
import java.time.LocalDate
import javax.inject.Inject

/**
 * The things a task's own screen can change about it, in one place: its words, its box, the day it
 * is for, the way it comes back, and a box invented on the spot. Each write is one row, never a
 * rewrite.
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

    /** The rule replaces the one before it; there is nothing to toggle, only to choose. */
    suspend fun setRepeat(task: Task, rule: RepeatRule) {
        taskRepository.upsert(task.copy(repeat = rule))
    }

    /**
     * A day picked on the calendar keeps the hour the task already had, so moving an evening call
     * to another week does not silently move it to nine in the morning.
     */
    suspend fun setDueDate(task: Task, date: LocalDate?) {
        val dueAt = date?.let { day -> TaskRecurrence.instantOn(task = task, date = day) }
        taskRepository.upsert(task.copy(dueAt = dueAt))
    }

    /** The words, the notes under them, and how loudly it asks — one write, all three. */
    suspend fun rewrite(task: Task, title: String, notes: String, priority: Priority) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return

        taskRepository.upsert(
            task.copy(
                title = trimmed,
                description = notes.trim().takeIf(String::isNotEmpty),
                priority = priority,
            ),
        )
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
