package com.mahimmazidul.tiringbiring.navigation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.mahimmazidul.tiringbiring.core.ui.transition.LocalNavAnimatedVisibilityScope
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.DashboardRoute
import com.mahimmazidul.tiringbiring.feature.notes.presentation.NotesRoute
import com.mahimmazidul.tiringbiring.feature.people.presentation.PeopleRoute
import com.mahimmazidul.tiringbiring.feature.people.presentation.detail.PersonDetailArgs
import com.mahimmazidul.tiringbiring.feature.people.presentation.detail.PersonDetailRoute
import com.mahimmazidul.tiringbiring.feature.quotes.presentation.QuotesRoute
import com.mahimmazidul.tiringbiring.feature.reminders.presentation.RemindersRoute
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.TasksRoute
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail.TaskDetailArgs
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail.TaskDetailRoute
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.paste.PasteRoute
import com.mahimmazidul.tiringbiring.feature.timers.presentation.TimersRoute
import com.mahimmazidul.tiringbiring.settings.LicencesScreen
import com.mahimmazidul.tiringbiring.settings.SettingsRoute

internal fun NavGraphBuilder.primaryDestinations(navController: NavHostController) {
    composable(AppDestinations.DASHBOARD) {
        AnimatedDestination(scope = this) {
            DashboardRoute(
                onOpenTasks = {
                    navController.navigate(AppDestinations.TASKS) { launchSingleTop = true }
                },
                onOpenSettings = {
                    navController.navigate(AppDestinations.SETTINGS) { launchSingleTop = true }
                },
                onOpenQuotes = {
                    navController.navigate(AppDestinations.QUOTES) { launchSingleTop = true }
                },
                onOpenPeople = {
                    navController.navigate(AppDestinations.PEOPLE) { launchSingleTop = true }
                },
                onOpenNotes = {
                    navController.navigate(AppDestinations.NOTES) { launchSingleTop = true }
                },
            )
        }
    }

    composable(AppDestinations.TASKS) {
        AnimatedDestination(scope = this) {
            TasksRoute(
                onOpenTask = { taskId -> navController.navigate(TaskDetailArgs.route(taskId)) },
                onOpenPaste = { navController.navigate(AppDestinations.TASKS_PASTE) },
            )
        }
    }

    composable(AppDestinations.TIMERS) {
        AnimatedDestination(scope = this) { TimersRoute() }
    }

    composable(AppDestinations.PEOPLE) {
        AnimatedDestination(scope = this) {
            PeopleRoute(
                onOpenPerson = { personId -> navController.navigate(PersonDetailArgs.route(personId)) },
            )
        }
    }

    composable(AppDestinations.QUOTES) {
        AnimatedDestination(scope = this) { QuotesRoute() }
    }

    composable(AppDestinations.REMINDERS) {
        AnimatedDestination(scope = this) { RemindersRoute() }
    }
}

internal fun NavGraphBuilder.notesDestination(navController: NavHostController) {
    composable(AppDestinations.NOTES) {
        AnimatedDestination(scope = this) {
            NotesRoute(onBack = { navController.popBackStack() })
        }
    }
}

internal fun NavGraphBuilder.pasteDestination(navController: NavHostController) {
    composable(AppDestinations.TASKS_PASTE) {
        AnimatedDestination(scope = this) {
            PasteRoute(onBack = { navController.popBackStack() })
        }
    }
}

internal fun NavGraphBuilder.taskDetailDestination(navController: NavHostController) {
    composable(
        route = TaskDetailArgs.ROUTE,
        arguments = listOf(navArgument(TaskDetailArgs.TASK_ID) { type = NavType.StringType }),
    ) {
        AnimatedDestination(scope = this) {
            TaskDetailRoute(onBack = { navController.popBackStack() })
        }
    }
}

internal fun NavGraphBuilder.personDetailDestination(navController: NavHostController) {
    composable(
        route = PersonDetailArgs.ROUTE,
        arguments = listOf(navArgument(PersonDetailArgs.PERSON_ID) { type = NavType.StringType }),
    ) {
        AnimatedDestination(scope = this) {
            PersonDetailRoute(onBack = { navController.popBackStack() })
        }
    }
}

internal fun NavGraphBuilder.settingsDestinations(navController: NavHostController) {
    composable(AppDestinations.SETTINGS) {
        AnimatedDestination(scope = this) {
            SettingsRoute(
                onBack = { navController.popBackStack() },
                onOpenLicences = { navController.navigate(AppDestinations.LICENCES) },
            )
        }
    }

    composable(AppDestinations.LICENCES) {
        AnimatedDestination(scope = this) {
            LicencesScreen(onBack = { navController.popBackStack() })
        }
    }
}

@Composable
private fun AnimatedDestination(
    scope: AnimatedVisibilityScope,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalNavAnimatedVisibilityScope provides scope,
        content = content,
    )
}
