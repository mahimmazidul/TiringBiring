package com.mahimmazidul.tiringbiring.feature.people.presentation.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun PersonDetailRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PersonDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        // Scheduling a reminder keeps the user here; only an archive closes the screen.
        viewModel.eventFlow.collect { event ->
            when (event) {
                PersonDetailEvent.Archived, PersonDetailEvent.Deleted -> onBack()
            }
        }
    }

    PersonDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onMarkContacted = viewModel::onMarkContacted,
        onRemindMe = viewModel::onRemindMe,
        onOpenComposer = viewModel::onOpenComposer,
        onCloseComposer = viewModel::onCloseComposer,
        onKindChanged = viewModel::onMomentKindChanged,
        onNoteChanged = viewModel::onMomentNoteChanged,
        onDateChanged = viewModel::onMomentDateChanged,
        onSaveMoment = viewModel::onSaveMoment,
        onDeleteMoment = viewModel::onDeleteMoment,
        onArchive = viewModel::onArchive,
        onEdit = viewModel.personEditor::open,
        onEditorIntent = viewModel.personEditor::onIntent,
        onForget = viewModel.personEditor::forget,
        modifier = modifier,
    )
}
