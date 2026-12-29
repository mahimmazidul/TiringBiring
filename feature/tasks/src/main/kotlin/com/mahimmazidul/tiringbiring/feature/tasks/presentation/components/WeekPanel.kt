package com.mahimmazidul.tiringbiring.feature.tasks.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.time.TaskRecurrence
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.tasks.R
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle

/**
 * One week at a time, Monday to Sunday, with the days that hold nothing still on the page. The month
 * answers "when is this due"; a week answers "what does this week actually look like", which is the
 * question people ask on a Sunday evening with a pen in their hand.
 *
 * Days come from [TaskRecurrence], so a task that repeats on Fridays appears on the Friday without a
 * copy per week existing anywhere.
 */
@Composable
fun WeekPanel(
    tasks: List<Task>,
    onAddForDay: (LocalDate) -> Unit,
    onOpenTask: (String) -> Unit,
    onToggleTask: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = TiringTheme.spacing
    val today = remember { LocalDate.now() }
    var weekStart by remember { mutableStateOf(today.with(DayOfWeek.MONDAY)) }

    val days = remember(weekStart) {
        (0 until DAYS_IN_WEEK).map { offset -> weekStart.plusDays(offset.toLong()) }
    }
    val byDay = remember(tasks, weekStart) {
        days.associateWith { day ->
            tasks.filter { task -> TaskRecurrence.occursOn(task = task, date = day) }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
        contentPadding = PaddingValues(bottom = LIST_BOTTOM),
    ) {
        item(key = "week-header") {
            WeekHeader(
                days = days,
                onPrevious = { weekStart = weekStart.minusWeeks(ONE_WEEK) },
                onNext = { weekStart = weekStart.plusWeeks(ONE_WEEK) },
                onThisWeek = { weekStart = today.with(DayOfWeek.MONDAY) },
            )
        }

        items(items = days, key = { day -> day.toString() }) { day ->
            DayBlock(
                day = day,
                today = today,
                tasks = byDay[day].orEmpty(),
                onAdd = { onAddForDay(day) },
                onOpenTask = onOpenTask,
                onToggleTask = onToggleTask,
            )
        }
    }
}

@Composable
private fun WeekHeader(
    days: List<LocalDate>,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onThisWeek: () -> Unit,
) {
    val colors = TiringTheme.colors
    val first = days.first()
    val last = days.last()
    val formatter = remember { DateTimeFormatter.ofPattern("d MMMM") }

    PaperCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Kicker(text = stringResource(R.string.tasks_week_kicker))

            Text(
                text = "${first.format(formatter)} – ${last.format(formatter)}",
                style = TiringTheme.type.title,
                color = colors.ink,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillButton(onClick = onPrevious, style = PillStyle.Outline, size = PillSize.Small) {
                    Text(text = stringResource(R.string.tasks_week_previous))
                }
                PillButton(onClick = onThisWeek, style = PillStyle.Ghost, size = PillSize.Small) {
                    Text(
                        text = stringResource(R.string.tasks_week_today),
                        color = colors.soft,
                    )
                }
                PillButton(onClick = onNext, style = PillStyle.Outline, size = PillSize.Small) {
                    Text(text = stringResource(R.string.tasks_week_next))
                }
            }
        }
    }
}

@Composable
private fun DayBlock(
    day: LocalDate,
    today: LocalDate,
    tasks: List<Task>,
    onAdd: () -> Unit,
    onOpenTask: (String) -> Unit,
    onToggleTask: (String) -> Unit,
) {
    val colors = TiringTheme.colors
    val isToday = day == today
    val locale = LocalConfiguration.current.locales[0]
    val name = day.dayOfWeek.getDisplayName(TextStyle.FULL, locale)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Kicker(
                text = name,
                color = if (isToday) colors.accent else colors.faint,
            )
            Text(
                text = "${day.dayOfMonth}",
                style = TiringTheme.type.meta,
                color = if (isToday) colors.accent else colors.faint,
            )
            Row(
                modifier = Modifier.weight(FILL_WEIGHT),
                horizontalArrangement = Arrangement.End,
            ) {
                PillButton(onClick = onAdd, style = PillStyle.Ghost, size = PillSize.Small) {
                    Text(text = stringResource(R.string.tasks_week_add_on, name), color = colors.faint)
                }
            }
        }

        if (tasks.isEmpty()) {
            Text(
                text = stringResource(R.string.tasks_week_nothing),
                style = TiringTheme.type.meta,
                color = colors.faint,
                modifier = Modifier.padding(start = 2.dp, bottom = 4.dp),
            )
        } else {
            tasks.forEach { task ->
                TaskRow(
                    task = task,
                    onToggle = { onToggleTask(task.id) },
                    onOpen = { onOpenTask(task.id) },
                    grouped = true,
                )
            }
        }
    }
}

private const val DAYS_IN_WEEK = 7
private const val ONE_WEEK = 1L
private const val FILL_WEIGHT = 1f
private val LIST_BOTTOM = 200.dp
