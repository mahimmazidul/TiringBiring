package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringColors
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/**
 * A month, Monday first, with dots under the days that hold something. It is the same grid
 * wherever the app asks for a day — choosing one for a task, or reading a month of work — so a
 * day looks the same in both places.
 *
 * [marks] says how much sits on a day. The grid draws one dot for something, two for a fuller day
 * and three for a full one, because a calendar that prints a number in every cell stops being a
 * calendar and starts being a spreadsheet.
 */
@Composable
fun MonthGrid(
    month: YearMonth,
    today: LocalDate,
    selected: LocalDate?,
    marks: Map<LocalDate, Int>,
    onPick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val leadingBlanks = month.atDay(FIRST_DAY).dayOfWeek.value - DayOfWeek.MONDAY.value
    val days: List<LocalDate?> = (FIRST_DAY..month.lengthOfMonth()).map { day -> month.atDay(day) }
    val cells = List<LocalDate?>(leadingBlanks) { null } + days
    val padded = cells + List<LocalDate?>(paddingToFullWeeks(cells.size)) { null }

    Column(modifier = modifier.fillMaxWidth()) {
        WeekdayHeader()

        padded.chunked(DAYS_IN_WEEK).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { date ->
                    if (date == null) {
                        Box(modifier = Modifier.weight(CELL_WEIGHT).height(CELL_HEIGHT))
                    } else {
                        DayCell(
                            date = date,
                            isToday = date == today,
                            isSelected = date == selected,
                            marks = marks[date] ?: 0,
                            isPast = date.isBefore(today),
                            onPick = onPick,
                            modifier = Modifier.weight(CELL_WEIGHT),
                        )
                    }
                }
            }
        }
    }
}

/** The month's name with a way back and a way on, which is all a calendar needs to travel. */
@Composable
fun MonthStepper(
    month: YearMonth,
    previousLabel: String,
    nextLabel: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconAction(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = previousLabel,
            onClick = onPrevious,
            tint = colors.soft,
            size = 36.dp,
        )
        Text(
            text = monthLabel(month),
            style = TiringTheme.type.title,
            color = colors.ink,
        )
        IconAction(
            icon = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = nextLabel,
            onClick = onNext,
            tint = colors.soft,
            size = 36.dp,
        )
    }
}

/** "March 2026", in the phone's own words for the month. */
fun monthLabel(month: YearMonth): String =
    month.format(DateTimeFormatter.ofPattern(MONTH_PATTERN, Locale.getDefault()))

@Composable
private fun DayCell(
    date: LocalDate,
    isToday: Boolean,
    isSelected: Boolean,
    marks: Int,
    isPast: Boolean,
    onPick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors

    Column(
        modifier = modifier
            .height(CELL_HEIGHT)
            .clip(CircleShape)
            .background(cellFill(colors, isSelected, isToday))
            .then(todayRing(colors, isToday, isSelected))
            .clickable(role = Role.Button) { onPick(date) },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = TiringTheme.type.meta,
            color = cellInk(colors, isSelected, isPast),
        )
        Dots(count = marks, tint = dotTint(colors, isSelected, isPast))
    }
}

@Composable
private fun WeekdayHeader() {
    // Read through the configuration so a language change recomposes the grid, not a stale locale.
    val locale = LocalConfiguration.current.locales[0]

    Row(modifier = Modifier.fillMaxWidth()) {
        DayOfWeek.entries.forEach { day ->
            Text(
                text = day.getDisplayName(TextStyle.NARROW, locale),
                style = TiringTheme.type.kicker,
                color = TiringTheme.colors.faint,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(CELL_WEIGHT)
                    .height(HEADER_HEIGHT),
            )
        }
    }
}

/** Up to three dots: something on the day, a fuller day, a full one. */
@Composable
private fun Dots(count: Int, tint: Color) {
    if (count <= 0) return

    Row(
        horizontalArrangement = Arrangement.spacedBy(DOT_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(minOf(count, MOST_DOTS)) {
            Box(
                modifier = Modifier
                    .size(DOT)
                    .background(tint, CircleShape),
            )
        }
    }
}

private fun todayRing(colors: TiringColors, isToday: Boolean, isSelected: Boolean): Modifier =
    if (isToday && !isSelected) Modifier.border(Edges.hairline, colors.lineStrong, CircleShape) else Modifier

private fun cellFill(colors: TiringColors, selected: Boolean, today: Boolean): Color = when {
    selected -> colors.ink
    today -> colors.sunk
    else -> Color.Transparent
}

private fun cellInk(colors: TiringColors, selected: Boolean, past: Boolean): Color = when {
    selected -> colors.paper
    past -> colors.faint
    else -> colors.ink
}

private fun dotTint(colors: TiringColors, selected: Boolean, past: Boolean): Color = when {
    selected -> colors.paper
    past -> colors.faint
    else -> colors.accent
}

private fun paddingToFullWeeks(cells: Int): Int {
    val remainder = cells % DAYS_IN_WEEK
    return if (remainder == 0) 0 else DAYS_IN_WEEK - remainder
}

private const val FIRST_DAY = 1
private const val DAYS_IN_WEEK = 7
private const val CELL_WEIGHT = 1f
private const val MOST_DOTS = 3
private const val MONTH_PATTERN = "MMMM yyyy"
private val CELL_HEIGHT = 44.dp
private val HEADER_HEIGHT = 20.dp
private val DOT = 4.dp
private val DOT_GAP = 2.dp
