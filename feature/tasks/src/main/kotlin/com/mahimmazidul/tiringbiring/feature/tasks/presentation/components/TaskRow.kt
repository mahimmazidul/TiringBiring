package com.mahimmazidul.tiringbiring.feature.tasks.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.ui.components.AnimatedCheckbox
import com.mahimmazidul.tiringbiring.core.ui.components.ParticleBurst
import com.mahimmazidul.tiringbiring.core.ui.theme.Radii
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.tasks.R
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TaskRow(
    task: Task,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    var burstTrigger by remember(task.id) { mutableIntStateOf(0) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radii.md))
            .background(colors.surface)
            .padding(horizontal = spacing.md, vertical = spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(contentAlignment = Alignment.Center) {
            AnimatedCheckbox(
                checked = false,
                onCheckedChange = { checked ->
                    if (checked) {
                        burstTrigger += 1
                        onToggle()
                    }
                },
                contentDescription = stringResource(R.string.tasks_complete_description, task.title),
            )

            ParticleBurst(trigger = burstTrigger, modifier = Modifier.size(BurstSize))
        }

        Spacer(modifier = Modifier.width(spacing.md))

        Column(modifier = Modifier.weight(WEIGHT_FILL)) {
            Text(
                text = task.title,
                style = TiringTheme.typography.titleSmall,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            TaskMeta(task = task)
        }

        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.tasks_delete_description, task.title),
                tint = colors.mist,
            )
        }
    }
}

@Composable
private fun TaskMeta(task: Task) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(PriorityDotSize)
                .clip(CircleShape)
                .background(priorityColor(task.priority)),
        )

        Spacer(modifier = Modifier.width(spacing.xs))

        Text(
            text = priorityLabel(task.priority),
            style = TiringTheme.typography.labelSmall,
            color = colors.mist,
        )

        task.dueAt?.let { dueAt ->
            Text(
                text = DueFormatter.format(dueAt),
                style = TiringTheme.typography.labelSmall,
                color = colors.mist,
                modifier = Modifier.padding(start = spacing.sm),
            )
        }
    }
}

@Composable
private fun priorityColor(priority: Priority) = when (priority) {
    Priority.P1 -> TiringTheme.colors.ember
    Priority.P2 -> TiringTheme.colors.amber
    Priority.P3 -> TiringTheme.colors.sage
    Priority.P4 -> TiringTheme.colors.mist
}

@Composable
private fun priorityLabel(priority: Priority): String = stringResource(
    when (priority) {
        Priority.P1 -> R.string.tasks_priority_p1
        Priority.P2 -> R.string.tasks_priority_p2
        Priority.P3 -> R.string.tasks_priority_p3
        Priority.P4 -> R.string.tasks_priority_p4
    },
)

private object DueFormatter {
    private val pattern = DateTimeFormatter.ofPattern("d MMM · HH:mm", Locale.getDefault())

    fun format(dueAt: Instant): String = pattern.format(dueAt.atZone(ZoneId.systemDefault()))
}

private val BurstSize = 96.dp
private val PriorityDotSize: Dp = 7.dp
private const val WEIGHT_FILL = 1f

@Preview(name = "Task row", showBackground = true)
@Composable
private fun TaskRowPreview() {
    TiringBiringTheme {
        TaskRow(
            task = Task(
                id = "preview",
                title = "Call the dentist about the crown",
                priority = Priority.P2,
                dueAt = Instant.now(),
                createdAt = Instant.now(),
                updatedAt = Instant.now(),
            ),
            onToggle = {},
            onDelete = {},
        )
    }
}
