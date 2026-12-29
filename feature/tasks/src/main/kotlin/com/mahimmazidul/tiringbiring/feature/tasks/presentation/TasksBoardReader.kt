package com.mahimmazidul.tiringbiring.feature.tasks.presentation

import com.mahimmazidul.tiringbiring.core.domain.model.Project
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingAnniversary
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveOpenTasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveProjectsUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveSubtasksUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTaskHistoryUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTagsUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveUpcomingAnniversaryUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.TagsSnapshot
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Everything this page reads in one place: the open rows, the tasks hanging off them, the boxes
 * they can live in, the words they can wear and the record of what has been finished. The view
 * model is left with the writing.
 */
class TasksBoardReader @Inject constructor(
    observeOpenTasks: ObserveOpenTasksUseCase,
    observeSubtasks: ObserveSubtasksUseCase,
    observeProjects: ObserveProjectsUseCase,
    observeTags: ObserveTagsUseCase,
    observeUpcomingAnniversary: ObserveUpcomingAnniversaryUseCase,
    observeHistory: ObserveTaskHistoryUseCase,
) {

    val board: Flow<Board> = combine(
        combine(
            observeOpenTasks(),
            observeSubtasks(),
            observeProjects(),
        ) { tasks, subtasks, projects -> Board(tasks, subtasks, projects, TagsSnapshot()) },
        combine(observeTags(), observeUpcomingAnniversary()) { tags, anniversary ->
            Board(tags = tags, anniversary = anniversary)
        },
        observeHistory(),
    ) { partial, extra, done ->
        partial.copy(tags = extra.tags, anniversary = extra.anniversary, done = done)
    }

    data class Board(
        val tasks: List<Task> = emptyList(),
        val subtasks: List<Task> = emptyList(),
        val projects: List<Project> = emptyList(),
        val tags: TagsSnapshot = TagsSnapshot(),
        /** The next marriage worth marking, so the board can count it without asking Today. */
        val anniversary: UpcomingAnniversary? = null,
        /** Everything ticked off, newest first: the record the Done page reads. */
        val done: List<Task> = emptyList(),
    )
}
