package com.mahimmazidul.tiringbiring.navigation

object AppDestinations {
    const val DASHBOARD = "dashboard"
    const val TASKS = "tasks"
    const val TIMERS = "timers"

    val topLevel = listOf(DASHBOARD, TASKS, TIMERS)

    fun indexOf(route: String?): Int = when {
        route == null -> DASHBOARD_INDEX
        route == DASHBOARD -> DASHBOARD_INDEX
        route == TASKS || route.startsWith("$TASKS/") -> TASKS_INDEX
        route == TIMERS || route.startsWith("$TIMERS/") -> TIMERS_INDEX
        else -> DASHBOARD_INDEX
    }

    private const val DASHBOARD_INDEX = 0
    private const val TASKS_INDEX = 1
    private const val TIMERS_INDEX = 2
}
