package com.mahimmazidul.tiringbiring.feature.tasks.presentation.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.RepeatRule
import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.ui.components.AnimatedCheckbox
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

/** [onLongPress] is how a row is picked for a bulk action, and [selected] is how it says so. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TaskRow(
    task: Task,
    onToggle: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    tags: List<Tag> = emptyList(),
    grouped: Boolean = false,
    selected: Boolean = false,
    onLongPress: (() -> Unit)? = null,
) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type
    val done = task.isCompleted

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (grouped) {
                    Modifier
                } else {
                    Modifier
                        .background(if (done) colors.sunk else colors.card, RowShape)
                        .border(Edges.hairline, colors.line, RowShape)
                },
            )
            .then(
                if (selected) {
                    Modifier
                        .border(SELECTED_EDGE, colors.accent, RowShape)
                        .background(colors.card, RowShape)
                } else {
                    Modifier
                },
            )
            .combinedClickable(onClick = onOpen, onLongClick = onLongPress)
            .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AnimatedCheckbox(
            checked = done,
            onCheckedChange = { onToggle() },
            contentDescription = stringResource(R.string.tasks_complete_description, task.title),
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

            TaskMeta(task = task, tags = tags)
        }

        if (task.repeat != RepeatRule.Once) {
            RepeatGlyph()
        }
    }
}

/**
 * One line of quiet facts under the title, the way the mock writes them: the priority as a dot,
 * the tag it belongs to, and then whatever makes this row different from the one above — a due
 * time, a repeat, a count of what is left. Pills stay for tags; everything else is words.
 */
@Composable
private fun TaskMeta(task: Task, tags: List<Tag>) {
    val colors = TiringTheme.colors
    val facts = metaFacts(task = task)
    val overdue = task.dueAt?.let { !task.isCompleted && it.isBefore(Instant.now()) } ?: false

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(META_GAP),
    ) {
        if (task.isCompleted) {
            Text(
                text = doneText(task),
                style = TiringTheme.type.meta,
                color = colors.faint,
            )
        } else {
            PriorityDot(priority = task.priority)
        }

        tags.firstOrNull()?.let { tag ->
            PillChip(text = tag.name, fill = tagFill(tag.tint), textColor = colors.soft)
        }

        if (!task.isCompleted && facts.isNotEmpty()) {
            Text(
                text = facts.joinToString(separator = META_SEPARATOR),
                style = TiringTheme.type.meta,
                color = if (overdue) colors.ember else colors.faint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * The facts the drawing puts on a row, in its order: when it is due, how long was tracked on it,
 * and when it repeats. The subtask count is deliberately absent — the subtasks are inside this
 * surface now, and the project card above already counts what is left.
 */
@Composable
private fun metaFacts(task: Task): List<String> = buildList {
    task.dueAt?.let { instant -> add(DueFormatter.format(instant)) }
    val tracked = formatTrackedTime(task.spentMillis)
    if (tracked.isNotEmpty()) add(tracked)
    if (task.repeat != RepeatRule.Once) {
        add(stringResource(R.string.tasks_repeat, repeatWords(task.repeat)))
    }
}

/** "done 11:20" — a finished row keeps only the hour it was finished. */
@Composable
private fun doneText(task: Task): String {
    val at = task.completedAt ?: return stringResource(R.string.tasks_done)
    val clock = at.atZone(ZoneId.systemDefault()).format(ClockFormatter.sameDay)
    return stringResource(R.string.tasks_done_at, clock)
}

/** The five chip tints, in the order the mock defines them, so a tag looks the same everywhere. */
@Composable
private fun tagFill(tint: Int): Color = when (tint) {
    TINT_SAND -> TiringTheme.colors.tintSand
    TINT_CLAY -> TiringTheme.colors.tintClay
    TINT_SLATE -> TiringTheme.colors.tintSlate
    TINT_MOSS -> TiringTheme.colors.tintMoss
    else -> TiringTheme.colors.tintSage
}

private object ClockFormatter {
    val sameDay: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
}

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

private const val WEIGHT_FILL = 1f
private const val DAYS_TOMORROW = 1L
private const val TINT_SAND = 1
private const val TINT_CLAY = 2
private const val TINT_SLATE = 3
private const val TINT_MOSS = 4
private const val META_SEPARATOR = " · "
private val META_GAP = 6.dp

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
            onOpen = {},
        )
    }
}

private val SELECTED_EDGE = 2.dp
