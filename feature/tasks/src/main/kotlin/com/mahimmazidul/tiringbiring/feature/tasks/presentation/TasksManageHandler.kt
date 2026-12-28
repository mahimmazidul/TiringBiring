package com.mahimmazidul.tiringbiring.feature.tasks.presentation

import com.mahimmazidul.tiringbiring.core.domain.model.Project
import com.mahimmazidul.tiringbiring.core.domain.model.Tag

/**
 * The six writes the Manage drawer can make. Passed as one value so the screen keeps a screen's
 * number of arguments and every callback still has a name at the call site.
 */
data class TasksManageHandler(
    val renameTag: (Tag, String) -> Unit = { _, _ -> },
    val deleteTag: (String) -> Unit = {},
    val createTag: (String) -> Unit = {},
    val renameProject: (Project, String) -> Unit = { _, _ -> },
    val deleteProject: (String) -> Unit = {},
    val createProject: (String) -> Unit = {},
) {
    companion object {
        /** What the previews and the gallery pass: nothing happens. */
        val Empty = TasksManageHandler()
    }
}
