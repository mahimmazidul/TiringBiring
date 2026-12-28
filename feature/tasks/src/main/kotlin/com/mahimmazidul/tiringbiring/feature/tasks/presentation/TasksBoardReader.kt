package com.mahimmazidul.tiringbiring.feature.tasks.presentation

import com.mahimmazidul.tiringbiring.core.domain.model.Project
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveOpenTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveProjectsUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveSubtasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTagsUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.TagsSnapshot
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Everything the board reads in one place: the open rows, the tasks hanging off them, the boxes
 * they can live in and the words they can wear. The view model is left with the writing.
 */
class TasksBoardReader @Inject constructor(
    observeOpenTasks: ObserveOpenTasksUseCase,
    observeSubtasks: ObserveSubtasksUseCase,
    observeProjects: ObserveProjectsUseCase,
    observeTags: ObserveTagsUseCase,
) {

    val board: Flow<Board> = combine(
        combine(
            observeOpenTasks(),
            observeSubtasks(),
            observeProjects(),
        ) { tasks, subtasks, projects -> Board(tasks, subtasks, projects, TagsSnapshot()) },
        observeTags(),
    ) { partial, tags -> partial.copy(tags = tags) }

    data class Board(
        val tasks: List<Task> = emptyList(),
        val subtasks: List<Task> = emptyList(),
        val projects: List<Project> = emptyList(),
        val tags: TagsSnapshot = TagsSnapshot(),
    )
}
