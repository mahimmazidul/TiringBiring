package com.mahimmazidul.tiringbiring.feature.tasks.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.ui.components.AnimatedCheckbox
import com.mahimmazidul.tiringbiring.core.ui.components.IconAction
import com.mahimmazidul.tiringbiring.core.ui.components.PillChip
import com.mahimmazidul.tiringbiring.core.ui.format.formatTrackedTime
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.RowShape
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.core.ui.transition.sharedElementBounds
import com.mahimmazidul.tiringbiring.feature.tasks.R
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.taskTitleKey
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TaskRow(
    task: Task,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    tags: List<Tag> = emptyList(),
    subtasksLeft: Int = 0,
) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type
    val done = task.isCompleted

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(if (done) colors.sunk else colors.card, RowShape)
            .border(Edges.hairline, if (done) colors.line else colors.line, RowShape)
            .clickable(onClick = onOpen)
            .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AnimatedCheckbox(
            checked = done,
            onCheckedChange = { onToggle() },
            contentDescription = stringResource(R.string.tasks_complete_description, task.title),
            color = priorityColor(task.priority),
        )

        Column(
            modifier = Modifier.weight(WEIGHT_FILL),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = task.title,
                style = type.subtitle,
                color = if (done) colors.faint else colors.ink,
                textDecoration = if (done) TextDecoration.LineThrough else null,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.sharedElementBounds(taskTitleKey(task.id)),
            )

            TaskMeta(task = task, tags = tags, subtasksLeft = subtasksLeft)
        }

        IconAction(
            icon = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.tasks_delete_description, task.title),
            onClick = onDelete,
            tint = colors.faint,
            size = 34.dp,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TaskMeta(task: Task, tags: List<Tag>, subtasksLeft: Int) {
    val colors = TiringTheme.colors
    val due = task.dueAt

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        PriorityChip(priority = task.priority)

        due?.let { instant ->
            val overdue = !task.isCompleted && instant.isBefore(Instant.now())
            val today = isToday(instant)
            val fill = when {
                overdue -> colors.tomato.copy(alpha = OVERDUE_ALPHA)
                today -> colors.sun.copy(alpha = TODAY_ALPHA)
                else -> colors.ink.copy(alpha = CHIP_ALPHA)
            }
            PillChip(
                text = DueFormatter.format(instant),
                fill = fill,
                textColor = if (overdue || today) colors.ink else colors.soft,
            )
        }

        val tracked = formatTrackedTime(task.spentMillis)
        if (tracked.isNotEmpty()) {
            PillChip(
                text = tracked,
                fill = colors.sun.copy(alpha = TODAY_ALPHA),
                textColor = colors.ink,
            )
        }

        if (task.streakCount > 0) {
            PillChip(text = "${task.streakCount}× done", fill = colors.leaf.copy(alpha = TODAY_ALPHA))
        }

        tags.forEach { tag ->
            PillChip(text = tag.name, fill = colors.tintSage, textColor = colors.soft)
        }

        if (task.repeatDays.isNotEmpty()) {
            PillChip(
                text = stringResource(R.string.tasks_repeat, repeatLabel(task.repeatDays)),
                fill = colors.ink.copy(alpha = CHIP_ALPHA),
                textColor = colors.soft,
                leading = { RepeatGlyph() },
            )
        }

        if (subtasksLeft > 0) {
            PillChip(
                text = stringResource(R.string.tasks_subtasks_left, subtasksLeft),
                fill = colors.ink.copy(alpha = CHIP_ALPHA),
                textColor = colors.faint,
            )
        }
    }
}

@Composable
private fun PriorityChip(priority: Priority) {
    PillChip(
        text = priorityLabel(priority),
        textColor = TiringTheme.colors.soft,
        leading = {
            Box(
                modifier = Modifier
                    .size(PRIORITY_DOT)
                    .background(priorityColor(priority), CircleShape),
            )
        },
    )
}

private fun isToday(instant: Instant): Boolean =
    instant.atZone(ZoneId.systemDefault()).toLocalDate() == LocalDate.now()

private object DueFormatter {
    private val sameDay = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
    private val otherDay = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
    private val otherYear = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())

    fun format(dueAt: Instant): String {
        val zoned = dueAt.atZone(ZoneId.systemDefault())
        val today = LocalDate.now()
        val day = zoned.toLocalDate()
        return when {
            day == today -> zoned.format(sameDay)
            day == today.plusDays(DAYS_TOMORROW) -> "Tomorrow"
            day == today.minusDays(DAYS_TOMORROW) -> "Yesterday"
            // A date from another year is not "4 Jan"; it is "4 Jan 2022", or the row lies.
            day.year != today.year -> zoned.format(otherYear)
            else -> zoned.format(otherDay)
        }
    }
}

private val PRIORITY_DOT = 7.dp
private const val WEIGHT_FILL = 1f
private const val CHIP_ALPHA = 0.07f
private const val OVERDUE_ALPHA = 0.24f
private const val TODAY_ALPHA = 0.35f
private const val DAYS_TOMORROW = 1L

@Preview(name = "Task row", showBackground = true)
@Composable
private fun TaskRowPreview() {
    TiringBiringTheme(themeMode = com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode.LIGHT) {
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
            onOpen = {},
        )
    }
}
