package com.mahimmazidul.tiringbiring.feature.tasks.presentation.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.tasks.R
import java.time.LocalDate
import java.time.ZoneId

/**
 * The record of what you finished, newest first and grouped by the day it was finished. Nothing
 * here is a new table: a task that is ticked off keeps the stamp the tick put on it, so the
 * history is simply every task that has one — including every copy a repeating task has left
 * behind, which is what makes a daily task's month legible.
 *
 * Ticking a row here puts it back on the board, because a history you cannot correct is a rumour.
 */
@Composable
fun DonePanel(
    done: List<Task>,
    thisWeek: Int,
    onOpenTask: (String) -> Unit,
    onReopen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = TiringTheme.spacing
    val groups = remember(done) { groupsByDay(done) }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        DoneSummary(total = done.size, thisWeek = thisWeek)

        if (done.isEmpty()) {
            DoneEmpty(modifier = Modifier.fillMaxSize())
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(ROW_GAP),
                contentPadding = PaddingValues(bottom = LIST_BOTTOM),
            ) {
                groups.forEach { (day, tasks) ->
                    item(key = "head-${day.toEpochDay()}") {
                        DoneDayHeader(day = day, count = tasks.size)
                    }
                    items(items = tasks, key = { task -> "done-${task.id}" }) { task ->
                        TaskRow(
                            task = task,
                            onToggle = { onReopen(task.id) },
                            onOpen = { onOpenTask(task.id) },
                        )
                    }
                }
            }
        }
    }
}

/** The count that matters first, and the week's beside it: how much has been finished at all. */
@Composable
private fun DoneSummary(total: Int, thisWeek: Int) {
    val colors = TiringTheme.colors

    PaperCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(text = total.toString(), style = TiringTheme.type.number, color = colors.ink)
            Column {
                Text(
                    text = stringResource(R.string.tasks_done_total),
                    style = TiringTheme.type.subtitle,
                    color = colors.ink,
                )
                Text(
                    text = stringResource(R.string.tasks_done_this_week, thisWeek),
                    style = TiringTheme.type.meta,
                    color = colors.soft,
                )
            }
        }
    }
}

@Composable
private fun DoneDayHeader(day: LocalDate, count: Int) {
    val colors = TiringTheme.colors

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = dayHeading(day), style = TiringTheme.type.subtitle, color = colors.ink)
        Text(text = count.toString(), style = TiringTheme.type.mono, color = colors.faint)
    }
}

@Composable
private fun DoneEmpty(modifier: Modifier = Modifier) {
    val colors = TiringTheme.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(Edges.hairline, colors.line, TiringTheme.shapes.large)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.History,
            contentDescription = null,
            tint = colors.soft,
        )
        Text(
            text = stringResource(R.string.tasks_done_empty_title),
            style = TiringTheme.type.title,
            color = colors.ink,
        )
        Text(
            text = stringResource(R.string.tasks_done_empty_body),
            style = TiringTheme.type.meta,
            color = colors.soft,
        )
        Spacer(modifier = Modifier.height(6.dp))
    }
}

/** Newest day first, and within a day the order the list already arrived in. */
private fun groupsByDay(done: List<Task>): List<Pair<LocalDate, List<Task>>> {
    val zone = ZoneId.systemDefault()
    return done
        .groupBy { task -> (task.completedAt ?: task.updatedAt).atZone(zone).toLocalDate() }
        .entries
        .sortedByDescending { entry -> entry.key }
        .map { entry -> entry.key to entry.value }
}

private val ROW_GAP = 10.dp
private val LIST_BOTTOM = 200.dp
