package com.mahimmazidul.tiringbiring.feature.tasks.presentation

import com.mahimmazidul.tiringbiring.core.domain.model.Project
import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import com.mahimmazidul.tiringbiring.core.domain.usecase.ManageBoardUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * The five things the manage drawer can do to the board itself — a word renamed, a word dropped, a
 * box renamed, a box dropped, a box invented. They live together so the view model stays about the
 * tasks rather than about every noun the board can hold.
 */
class TasksBoardAdmin(
    private val boardAdmin: ManageBoardUseCase,
    private val scope: CoroutineScope,
) {
    fun renameTag(tag: Tag, name: String) {
        scope.launch { boardAdmin.renameTag(tag, name) }
    }

    fun deleteTag(tagId: String) {
        scope.launch { boardAdmin.deleteTag(tagId) }
    }

    fun renameProject(project: Project, name: String) {
        scope.launch { boardAdmin.renameProject(project, name) }
    }

    fun deleteProject(projectId: String) {
        scope.launch { boardAdmin.deleteProject(projectId) }
    }

    fun createProject(name: String) {
        scope.launch { boardAdmin.createProject(name) }
    }
}
