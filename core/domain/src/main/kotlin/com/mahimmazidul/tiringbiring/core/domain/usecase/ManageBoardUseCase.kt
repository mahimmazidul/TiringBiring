package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Habit
import com.mahimmazidul.tiringbiring.core.domain.model.Project
import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import com.mahimmazidul.tiringbiring.core.domain.repository.HabitRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.ProjectRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TagRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.time.DayOfWeek
import java.util.UUID
import javax.inject.Inject

/**
 * The things the board lets you shape after it has been drawn: a habit you mean to keep, a word you
 * want to stop using, a box that has been renamed. Each one is a single row, written whole.
 */
class ManageBoardUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val tagRepository: TagRepository,
    private val projectRepository: ProjectRepository,
    private val clockProvider: ClockProvider,
) {

    /** A blank name is not a habit; the sheet gets null back and stays open. */
    suspend fun createHabit(name: String, days: Set<DayOfWeek> = emptySet()): String? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return null

        val now = clockProvider.now()
        val habit = Habit(
            id = UUID.randomUUID().toString(),
            name = trimmed,
            days = days,
            createdAt = now,
            updatedAt = now,
        )
        habitRepository.upsert(habit)
        return habit.id
    }

    suspend fun deleteHabit(habitId: String) = habitRepository.delete(habitId)

    suspend fun renameHabit(habit: Habit, name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return

        habitRepository.upsert(habit.copy(name = trimmed, updatedAt = clockProvider.now()))
    }

    /** Putting a habit away keeps its ticks; it only stops appearing in the week. */
    suspend fun archiveHabit(habit: Habit) {
        habitRepository.upsert(habit.copy(isArchived = true, updatedAt = clockProvider.now()))
    }

    /** The order the week is drawn in is the order the habits are written, one row each. */
    suspend fun reorderHabits(ordered: List<Habit>) {
        val now = clockProvider.now()
        ordered.forEachIndexed { index, habit ->
            if (habit.sortIndex == index.toDouble()) return@forEachIndexed
            habitRepository.upsert(habit.copy(sortIndex = index.toDouble(), updatedAt = now))
        }
    }

    suspend fun renameTag(tag: Tag, name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return

        tagRepository.upsert(tag.copy(name = trimmed, updatedAt = clockProvider.now()))
    }

    suspend fun deleteTag(tagId: String) = tagRepository.delete(tagId)

    /** A blank name is not a box either. */
    suspend fun createProject(name: String): String? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return null

        val now = clockProvider.now()
        val project = Project(
            id = UUID.randomUUID().toString(),
            name = trimmed,
            createdAt = now,
            updatedAt = now,
        )
        projectRepository.upsert(project)
        return project.id
    }

    suspend fun renameProject(project: Project, name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return

        projectRepository.upsert(project.copy(name = trimmed, updatedAt = clockProvider.now()))
    }

    /** Deleting a project leaves its tasks alone: they simply stop being in a box. */
    suspend fun deleteProject(projectId: String) = projectRepository.delete(projectId)
}
