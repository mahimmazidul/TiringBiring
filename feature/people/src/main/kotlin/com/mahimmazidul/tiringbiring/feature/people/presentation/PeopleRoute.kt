package com.mahimmazidul.tiringbiring.feature.people.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun PeopleRoute(
    onOpenPerson: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PeopleViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PeopleScreen(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        onOpenPerson = onOpenPerson,
        modifier = modifier,
    )
}
