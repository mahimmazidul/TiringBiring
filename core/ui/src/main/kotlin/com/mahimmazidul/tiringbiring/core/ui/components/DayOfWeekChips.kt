package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

/**
 * Seven chips, Monday first: the days a thing is meant to happen. Empty is every day, so nothing
 * is selected to say "always" — the caller decides what empty means.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DayOfWeekChips(
    selected: Set<DayOfWeek>,
    onToggle: (DayOfWeek) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(CHIP_GAP),
        verticalArrangement = Arrangement.spacedBy(CHIP_GAP),
    ) {
        DayOfWeek.entries.forEach { day ->
            val active = day in selected
            PillChip(
                text = shortDayName(day),
                fill = if (active) colors.tintSand else colors.sunk,
                textColor = if (active) colors.ink else colors.soft,
                onClick = { onToggle(day) },
            )
        }
    }
}

/** The phone's own three letters for a weekday. Asked outside composition, so it can be read. */
private fun shortDayName(day: DayOfWeek): String =
    day.getDisplayName(TextStyle.SHORT, Locale.getDefault())

private val CHIP_GAP = 8.dp
