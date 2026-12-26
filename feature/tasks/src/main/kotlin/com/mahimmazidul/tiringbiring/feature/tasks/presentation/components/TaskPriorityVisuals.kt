package com.mahimmazidul.tiringbiring.feature.tasks.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.tasks.R

/**
 * Priority is a colour ramp rather than a red-to-green judgement: quiet wants are faint, loud ones
 * are tomato. The order matches the web reference exactly, so the two apps read the same way.
 */
@Composable
internal fun priorityColor(priority: Priority): Color = when (priority) {
    Priority.P1 -> TiringTheme.colors.tomato
    Priority.P2 -> TiringTheme.colors.sun
    Priority.P3 -> TiringTheme.colors.lake
    Priority.P4 -> TiringTheme.colors.faint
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
