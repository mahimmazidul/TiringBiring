package com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun TaskDetailRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TaskDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.eventFlow.collect { onBack() }
    }

    TaskDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onToggleCompletion = viewModel::onToggleCompletion,
        onDelete = viewModel::onDelete,
        onVoiceNoteRecorded = viewModel.media::recordVoiceNote,
        onVoiceNoteDeleted = viewModel.media::forgetVoiceNote,
        onAttach = viewModel.media::attach,
        onAttachmentRemoved = viewModel.media::detach,
        onTag = viewModel::onTag,
        onProject = viewModel::onProject,
        onRepeat = viewModel::onRepeat,
        onDueDate = viewModel::onDueDate,
        onCreateProject = viewModel::onCreateProject,
        onAddSubtask = viewModel::onAddSubtask,
        onEdit = viewModel::onEdit,
        onEditIntent = viewModel::onEditIntent,
        modifier = modifier,
    )
}
