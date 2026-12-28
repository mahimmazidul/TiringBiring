package com.mahimmazidul.tiringbiring.feature.tasks.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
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

/**
 * The dot beside a task, drawn the way the mock draws it: ember when it is loud, a hollow ring when
 * it is medium, a pale slate when it is low, and a hairline when it has no priority at all.
 */
@Composable
internal fun PriorityDot(priority: Priority, modifier: Modifier = Modifier) {
    val colors = TiringTheme.colors
    val hollow = priority == Priority.P2
    val fill = when (priority) {
        Priority.P1 -> colors.ember
        Priority.P2 -> colors.sunk
        Priority.P3 -> colors.tintSlate
        Priority.P4 -> colors.line
    }

    Box(
        modifier = modifier
            .size(PRIORITY_DOT_SIZE)
            .background(fill, CircleShape)
            .then(
                if (hollow) Modifier.border(Edges.hairline, colors.lineStrong, CircleShape) else Modifier,
            ),
    )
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

private val PRIORITY_DOT_SIZE = 6.dp
