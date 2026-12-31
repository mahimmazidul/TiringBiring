package com.mahimmazidul.tiringbiring.feature.dashboard.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun DashboardRoute(
    onOpenTasks: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenQuotes: () -> Unit,
    onOpenPeople: () -> Unit,
    onOpenNotes: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DashboardScreen(
        uiState = uiState,
        onOpenTasks = onOpenTasks,
        onOpenSettings = onOpenSettings,
        onOpenQuotes = onOpenQuotes,
        modifier = modifier,
        onOpenPeople = onOpenPeople,
        onOpenNotes = onOpenNotes,
        onCreateTask = viewModel::onCreateTask,
        onToggleTask = viewModel::onToggleTask,
        onToggleHabit = viewModel::onToggleHabit,
        onAddHabit = viewModel::onAddHabit,
        onRemoveHabit = viewModel::onRemoveHabit,
        onRenameHabit = viewModel::onRenameHabit,
        onArchiveHabit = viewModel::onArchiveHabit,
        onMoveHabit = viewModel::onMoveHabit,
    )
}
