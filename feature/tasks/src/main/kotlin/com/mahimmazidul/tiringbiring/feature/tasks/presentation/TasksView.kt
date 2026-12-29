package com.mahimmazidul.tiringbiring.feature.tasks.presentation

/**
 * The four ways to look at the same pile of tasks. The board is what is open, the calendar is what
 * is due when, the week is what the next seven days actually look like, and Done is the record of
 * what was finished, which is the only page in the app that looks backwards.
 */
enum class TasksView {
    BOARD,
    CALENDAR,
    WEEK,
    DONE,
}
