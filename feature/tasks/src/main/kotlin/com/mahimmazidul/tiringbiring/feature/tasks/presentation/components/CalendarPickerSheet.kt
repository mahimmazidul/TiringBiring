package com.mahimmazidul.tiringbiring.feature.tasks.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.MonthGrid
import com.mahimmazidul.tiringbiring.core.ui.components.MonthStepper
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.tasks.R
import java.time.LocalDate
import java.time.YearMonth

/**
 * A month you can walk through and tap a day on. It is the same grid the calendar page uses, so
 * choosing a day for a task and looking at the month ahead are the same act in two places.
 *
 * Nothing is picked until the button is pressed: tapping a day only lights it, which is what makes
 * it safe to wander a year forward and come back.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarPickerSheet(
    initial: LocalDate?,
    onDismiss: () -> Unit,
    onPick: (LocalDate?) -> Unit,
    modifier: Modifier = Modifier,
    marks: Map<LocalDate, Int> = emptyMap(),
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val today = remember { LocalDate.now() }
    var month by remember { mutableStateOf(YearMonth.from(initial ?: today)) }
    var picked by remember { mutableStateOf(initial) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.card,
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.screenGutter)
                .padding(bottom = spacing.xxl),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Kicker(text = stringResource(R.string.tasks_calendar_pick_title))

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
                selected = picked,
                marks = marks,
                onPick = { day ->
                    picked = day
                    month = YearMonth.from(day)
                },
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillButton(
                    onClick = { onPick(picked) },
                    style = PillStyle.Accent,
                    size = PillSize.Medium,
                    enabled = picked != null,
                ) {
                    Text(text = stringResource(R.string.tasks_calendar_use_day))
                }
                PillButton(
                    onClick = { onPick(null) },
                    style = PillStyle.Ghost,
                    size = PillSize.Medium,
                ) {
                    Text(text = stringResource(R.string.tasks_calendar_clear), color = colors.soft)
                }
            }
        }
    }
}

private const val ONE_MONTH = 1L
