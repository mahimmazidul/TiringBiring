package com.mahimmazidul.tiringbiring.feature.tasks.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.time.TaskRecurrence
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.MonthGrid
import com.mahimmazidul.tiringbiring.core.ui.components.MonthStepper
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.tasks.R
import java.time.LocalDate
import java.time.YearMonth

/**
 * The month, the day you tapped, and the fortnight after today — the three answers to "what am I
 * doing, and when?". A task lands on a day either because it is due then or because its rule says
 * so, which is how a daily task fills a month without a hundred copies of it sitting in the
 * database.
 */
@Composable
fun CalendarPanel(
    tasks: List<Task>,
    onAddForDay: (LocalDate) -> Unit,
    onOpenTask: (String) -> Unit,
    onToggleTask: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = TiringTheme.spacing
    val today = remember { LocalDate.now() }
    var month by remember { mutableStateOf(YearMonth.from(today)) }
    var selected by remember { mutableStateOf(today) }
    val marks = remember(tasks, month) { marksFor(tasks, month) }
    val onDay = remember(tasks, selected) { tasksOn(tasks, selected) }
    val upcoming = remember(tasks, today) { upcomingDays(tasks, today) }

    // One list, the month at its head. The calendar used to sit above a scroller of its own, which
    // left the day and the fortnight below it stuck: on a phone the last rows were cut off.
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
        contentPadding = PaddingValues(bottom = LIST_BOTTOM),
    ) {
        item(key = KEY_MONTH) {
            PaperCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    MonthStepper(
                        month = month,
                        previousLabel = stringResource(R.string.tasks_calendar_previous),
                        nextLabel = stringResource(R.string.tasks_calendar_next),
                        onPrevious = { month = month.minusMonths(ONE_MONTH) },
                        onNext = { month = month.plusMonths(ONE_MONTH) },
                    )
                    MonthGrid(
                        month = month,
                        today = today,
                        selected = selected,
                        marks = marks,
                        onPick = { day ->
                            selected = day
                            month = YearMonth.from(day)
                        },
                    )
                }
            }
        }

        item(key = KEY_DAY_HEADER) {
            SelectedDayHeader(date = selected, count = onDay.size, onAdd = { onAddForDay(selected) })
        }

        calendarItems(onDay = onDay, upcoming = upcoming, onOpenTask = onOpenTask, onToggleTask = onToggleTask)
    }
}

/** The day's rows, then the fortnight's, with a heading for each day that holds something. */
private fun LazyListScope.calendarItems(
    onDay: List<Task>,
    upcoming: List<Pair<LocalDate, List<Task>>>,
    onOpenTask: (String) -> Unit,
    onToggleTask: (String) -> Unit,
) {
    if (onDay.isEmpty()) {
        item(key = KEY_DAY_EMPTY) {
            Text(
                text = stringResource(R.string.tasks_calendar_day_empty),
                style = TiringTheme.type.meta,
                color = TiringTheme.colors.faint,
            )
        }
    } else {
        items(items = onDay, key = { task -> "on-${task.id}" }) { task ->
            TaskRow(task = task, onToggle = { onToggleTask(task.id) }, onOpen = { onOpenTask(task.id) })
        }
    }

    item(key = KEY_UPCOMING) {
        Kicker(text = stringResource(R.string.tasks_calendar_upcoming))
    }

    if (upcoming.isEmpty()) {
        item(key = KEY_UPCOMING_EMPTY) {
            Text(
                text = stringResource(R.string.tasks_calendar_upcoming_empty),
                style = TiringTheme.type.meta,
                color = TiringTheme.colors.faint,
            )
        }
    }

    upcoming.forEach { (day, dayTasks) ->
        item(key = "up-head-${day.toEpochDay()}") {
            UpcomingDayHeader(day = day, count = dayTasks.size)
        }
        items(items = dayTasks, key = { task -> "up-${task.id}" }) { task ->
            TaskRow(task = task, onToggle = { onToggleTask(task.id) }, onOpen = { onOpenTask(task.id) })
        }
    }
}

@Composable
private fun SelectedDayHeader(date: LocalDate, count: Int, onAdd: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Kicker(text = stringResource(R.string.tasks_calendar_on_day, dayHeading(date), count))
        PillButton(onClick = onAdd, style = PillStyle.Outline, size = PillSize.Small) {
            Text(text = stringResource(R.string.tasks_calendar_add))
        }
    }
}

@Composable
private fun UpcomingDayHeader(day: LocalDate, count: Int) {
    val colors = TiringTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = ROW_GAP),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = dayHeading(day), style = TiringTheme.type.subtitle, color = colors.ink)
        Text(text = count.toString(), style = TiringTheme.type.mono, color = colors.faint)
    }
}

/** How much sits on each day of the month, so the grid can draw its dots. */
private fun marksFor(tasks: List<Task>, month: YearMonth): Map<LocalDate, Int> {
    val first = month.atDay(FIRST_DAY)
    val last = month.atEndOfMonth()
    val marks = mutableMapOf<LocalDate, Int>()

    tasks.forEach { task ->
        TaskRecurrence.dueDates(task = task, from = first, to = last).forEach { day ->
            marks[day] = (marks[day] ?: 0) + 1
        }
    }
    return marks
}

/** The tasks a single day holds, whether by their date or by their rule. */
private fun tasksOn(tasks: List<Task>, date: LocalDate): List<Task> =
    tasks.filter { task -> TaskRecurrence.occursOn(task = task, date = date) }

/** The next fortnight, day by day, skipping the days that hold nothing. */
private fun upcomingDays(tasks: List<Task>, today: LocalDate): List<Pair<LocalDate, List<Task>>> =
    (0 until UPCOMING_DAYS)
        .map { offset -> today.plusDays(offset.toLong()) }
        .mapNotNull { day ->
            val due = tasksOn(tasks, day)
            if (due.isEmpty()) null else day to due
        }

private const val KEY_MONTH = "cal-month"
private const val KEY_DAY_HEADER = "cal-day-header"
private const val ONE_MONTH = 1L
private const val FIRST_DAY = 1
private const val UPCOMING_DAYS = 14
private const val KEY_DAY_EMPTY = "day-empty"
private const val KEY_UPCOMING = "upcoming"
private const val KEY_UPCOMING_EMPTY = "upcoming-empty"
private val ROW_GAP = 10.dp
private val LIST_BOTTOM = 200.dp
