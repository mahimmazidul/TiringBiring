package com.mahimmazidul.tiringbiring.feature.notes.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun NotesRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NotesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NotesScreen(
        uiState = uiState,
        actions = NotesActions(
            onBack = onBack,
            onDraftChange = viewModel::onDraftChange,
            onAdd = viewModel::onAdd,
            onStartEditing = viewModel::onStartEditing,
            onEditingChange = viewModel::onEditingChange,
            onSaveEditing = viewModel::onSaveEditing,
            onCancelEditing = viewModel::onCancelEditing,
            onDelete = viewModel::onDelete,
            onAskClear = viewModel::onAskClear,
            onCancelClear = viewModel::onCancelClear,
            onConfirmClear = viewModel::onConfirmClear,
            onDismissMessage = viewModel::onDismissMessage,
        ),
        modifier = modifier,
    )
}
