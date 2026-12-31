package com.mahimmazidul.tiringbiring.navigation

object AppDestinations {
    const val DASHBOARD = "dashboard"
    const val TASKS = "tasks"
    const val TIMERS = "timers"
    const val PEOPLE = "people"
    const val QUOTES = "quotes"
    const val REMINDERS = "reminders"

    /** Reached from Today, not from the bar: the six slots stay as they are. */
    const val NOTES = "notes"

    /** The paste importer, a pushed screen inside the tasks section. */
    const val TASKS_PASTE = "tasks/paste"

    const val SETTINGS = "settings"
    const val LICENCES = "licences"

    val topLevel = listOf(DASHBOARD, TASKS, TIMERS, PEOPLE, QUOTES, REMINDERS)

    fun indexOf(route: String?): Int = when {
        route == null -> DASHBOARD_INDEX
        route == DASHBOARD -> DASHBOARD_INDEX
        route == TASKS || route.startsWith("$TASKS/") -> TASKS_INDEX
        route == TIMERS || route.startsWith("$TIMERS/") -> TIMERS_INDEX
        route == PEOPLE || route.startsWith("$PEOPLE/") -> PEOPLE_INDEX
        route == QUOTES -> QUOTES_INDEX
        route == REMINDERS -> REMINDERS_INDEX
        else -> DASHBOARD_INDEX
    }

    private const val DASHBOARD_INDEX = 0
    private const val TASKS_INDEX = 1
    private const val TIMERS_INDEX = 2
    private const val PEOPLE_INDEX = 3
    private const val QUOTES_INDEX = 4
    private const val REMINDERS_INDEX = 5
}
