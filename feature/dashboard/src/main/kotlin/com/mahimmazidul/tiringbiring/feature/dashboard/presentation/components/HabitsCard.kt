package com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.HabitWeek
import com.mahimmazidul.tiringbiring.core.ui.components.IconAction
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.dashboard.R
import java.time.LocalDate

/**
 * The long arcs, seven days wide. Each habit is a row of dots — filled where it was kept — and a
 * streak. There is no badge, no percentage and no leaderboard: the dots are the whole report.
 */
@Composable
fun HabitsCard(
    habits: List<HabitWeek>,
    onToggle: (String, Boolean) -> Unit,
    onManage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Kicker(text = stringResource(R.string.dashboard_habits_title))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.dashboard_habits_week),
                    style = type.meta,
                    color = colors.faint,
                )
                IconAction(
                    icon = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.dashboard_habits_manage),
                    onClick = onManage,
                    tint = colors.faint,
                    size = 28.dp,
                )
            }
        }

        PaperCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 4.dp)) {
            if (habits.isEmpty()) {
                Text(
                    text = stringResource(R.string.dashboard_habits_empty),
                    style = type.meta,
                    color = colors.faint,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onManage)
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                )
            }
            habits.forEachIndexed { index, habit ->
                if (index > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(Edges.hairline)
                            .background(colors.line),
                    )
                }
                HabitRow(week = habit, onToggle = onToggle)
            }
        }
    }
}

@Composable
private fun HabitRow(week: HabitWeek, onToggle: (String, Boolean) -> Unit) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type
    val today = week.days.lastOrNull()
    val ticked = week.isCheckedToday()
    val description = stringResource(R.string.dashboard_habit_tick, week.habit.name)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(week.habit.id, ticked) }
            .semantics { contentDescription = description }
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = week.habit.name,
            style = type.body,
            color = colors.ink,
            modifier = Modifier.weight(WEIGHT_FILL),
        )

        WeekDots(week = week, today = today)

        Text(
            // A habit that is not asking for today says so, rather than looking like a miss.
            text = if (week.isRestingToday()) {
                stringResource(R.string.dashboard_habit_resting)
            } else {
                pluralStringResource(R.plurals.dashboard_habit_streak, week.streak, week.streak)
            },
            style = type.meta,
            color = colors.faint,
        )
    }
}

/**
 * Seven dots, oldest on the left, today on the right. Filled is kept, a ring is missed, and a day
 * the habit never asked for is a small pale bead: nothing was expected of it, so it is not a ring.
 */
@Composable
private fun WeekDots(week: HabitWeek, today: LocalDate?) {
    val colors = TiringTheme.colors

    Row(horizontalArrangement = Arrangement.spacedBy(DOT_GAP)) {
        week.days.forEach { day ->
            val on = week.isOn(day)
            val rest = week.isRestDay(day)
            if (rest && !on) {
                Box(
                    modifier = Modifier
                        .size(DOT)
                        .padding(REST_BEAD)
                        .background(colors.lineStrong.copy(alpha = REST_ALPHA), CircleShape),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(DOT)
                        .background(if (on) colors.accent else colors.sunk, CircleShape)
                        .border(Edges.hairline, if (on) colors.accent else colors.lineStrong, CircleShape)
                        .then(
                            if (day == today) {
                                Modifier.border(DOT_TODAY, colors.ink.copy(alpha = TODAY_ALPHA), CircleShape)
                            } else {
                                Modifier
                            },
                        ),
                )
            }
        }
    }
}

private val DOT = 8.dp
private val DOT_GAP = 4.dp
private val DOT_TODAY = 1.dp
private const val TODAY_ALPHA = 0.35f
private const val REST_ALPHA = 0.6f
private val REST_BEAD = 2.dp
private const val WEIGHT_FILL = 1f
