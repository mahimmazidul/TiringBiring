package com.mahimmazidul.tiringbiring.feature.tasks.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.tasks.R

@Composable
internal fun priorityColor(priority: Priority): Color = when (priority) {
    Priority.P1 -> TiringTheme.colors.danger
    Priority.P2 -> TiringTheme.colors.accent
    Priority.P3 -> TiringTheme.colors.sage
    Priority.P4 -> TiringTheme.colors.mist
}

@Composable
internal fun priorityLabel(priority: Priority): String = stringResource(
    when (priority) {
        Priority.P1 -> R.string.tasks_priority_p1
        Priority.P2 -> R.string.tasks_priority_p2
        Priority.P3 -> R.string.tasks_priority_p3
        Priority.P4 -> R.string.tasks_priority_p4
    },
)
