package com.mahimmazidul.tiringbiring.feature.tasks.presentation.paste

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun PasteRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PasteViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PasteScreen(
        uiState = uiState,
        actions = PasteActions(
            onBack = onBack,
            onTextChange = viewModel::onTextChange,
            onToggleRow = viewModel::onToggleRow,
            onAdd = viewModel::onAdd,
        ),
        modifier = modifier,
    )
}
