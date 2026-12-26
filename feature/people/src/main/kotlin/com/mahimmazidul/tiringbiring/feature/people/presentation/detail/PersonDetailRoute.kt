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
        viewModel.eventFlow.collect { onBack() }
    }

    PersonDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onMarkContacted = viewModel::onMarkContacted,
        onOpenComposer = viewModel::onOpenComposer,
        onCloseComposer = viewModel::onCloseComposer,
        onKindChanged = viewModel::onMomentKindChanged,
        onNoteChanged = viewModel::onMomentNoteChanged,
        onSaveMoment = viewModel::onSaveMoment,
        onDeleteMoment = viewModel::onDeleteMoment,
        onArchive = viewModel::onArchive,
        modifier = modifier,
    )
}
