package com.mahimmazidul.tiringbiring.feature.tasks.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.components.ChoicePill
import com.mahimmazidul.tiringbiring.feature.tasks.R
import java.time.LocalDate

/**
 * The day a task is for, as four chips: no day, today, tomorrow, and the calendar for everything
 * else. Three of the four answers to "when?" are one tap away, and the fourth is a month grid
 * rather than a text field, because nobody wants to type a date on a phone.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DueDateField(
    due: LocalDate?,
    onChange: (LocalDate?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = remember { LocalDate.now() }
    val tomorrow = today.plusDays(ONE_DAY)
    var picking by remember { mutableStateOf(false) }
    val isQuickDay = due == today || due == tomorrow

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(CHIP_GAP),
        verticalArrangement = Arrangement.spacedBy(CHIP_GAP),
    ) {
        ChoicePill(
            text = stringResource(R.string.tasks_due_never),
            active = due == null,
            onClick = { onChange(null) },
        )
        ChoicePill(
            text = stringResource(R.string.tasks_day_today),
            active = due == today,
            onClick = { onChange(today) },
        )
        ChoicePill(
            text = stringResource(R.string.tasks_day_tomorrow),
            active = due == tomorrow,
            onClick = { onChange(tomorrow) },
        )
        ChoicePill(
            text = if (due != null && !isQuickDay) dayWords(due, today) else stringResource(R.string.tasks_due_pick),
            active = due != null && !isQuickDay,
            onClick = { picking = true },
        )
    }

    if (picking) {
        CalendarPickerSheet(
            initial = due,
            onDismiss = { picking = false },
            onPick = { day ->
                onChange(day)
                picking = false
            },
        )
    }
}

private const val ONE_DAY = 1L
private val CHIP_GAP = 8.dp
