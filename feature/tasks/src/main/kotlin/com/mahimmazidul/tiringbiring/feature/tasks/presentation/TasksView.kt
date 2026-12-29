package com.mahimmazidul.tiringbiring.feature.tasks.presentation

/**
 * The three ways to look at the same pile of tasks. The board is what is open, the calendar is
 * what is due when — including the days that have not arrived yet — and Done is the record of
 * what was finished, which is the only page in the app that looks backwards.
 */
enum class TasksView {
    BOARD,
    CALENDAR,
    DONE,
}
