package com.mahimmazidul.tiringbiring.feature.tasks.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.mahimmazidul.tiringbiring.feature.tasks.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * The words for a day. Today, tomorrow and yesterday are the three days anyone actually means when
 * they say them, and every other day is the phone's own short date — "Fri 3 Apr" — because a
 * calendar that spells out "Friday, 3 April 2026" in a list stops being a list.
 */
@Composable
fun dayHeading(date: LocalDate, today: LocalDate = LocalDate.now()): String = when (date) {
    today -> stringResource(R.string.tasks_day_today)
    today.plusDays(ONE_DAY) -> stringResource(R.string.tasks_day_tomorrow)
    today.minusDays(ONE_DAY) -> stringResource(R.string.tasks_day_yesterday)
    else -> dayWords(date)
}

/** "Fri 3 Apr", with the year added when the day belongs to another one. */
fun dayWords(date: LocalDate, today: LocalDate = LocalDate.now()): String {
    val pattern = if (date.year == today.year) DAY_PATTERN else DAY_AND_YEAR_PATTERN
    return date.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
}

private const val ONE_DAY = 1L
private const val DAY_PATTERN = "EEE d MMM"
private const val DAY_AND_YEAR_PATTERN = "EEE d MMM yyyy"
