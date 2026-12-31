package com.mahimmazidul.tiringbiring.feature.tasks.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun TasksRoute(
    onOpenTask: (String) -> Unit,
    onOpenPaste: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TasksViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TasksScreen(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        onOpenTask = onOpenTask,
        onOpenPaste = onOpenPaste,
        modifier = modifier,
        onManage = TasksManageHandler(
            renameTag = viewModel.admin::renameTag,
            deleteTag = viewModel.admin::deleteTag,
            createTag = { name -> viewModel.onIntent(TasksIntent.CreateTag(name)) },
            renameProject = viewModel.admin::renameProject,
            deleteProject = viewModel.admin::deleteProject,
            createProject = viewModel.admin::createProject,
        ),
    )
}
