package com.mahimmazidul.tiringbiring.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.mahimmazidul.tiringbiring.core.ui.theme.MotionDefaults
import com.mahimmazidul.tiringbiring.core.ui.transition.LocalNavAnimatedVisibilityScope
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.DashboardRoute
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.TasksRoute
import com.mahimmazidul.tiringbiring.feature.people.presentation.PeopleRoute
import com.mahimmazidul.tiringbiring.feature.quotes.presentation.QuotesRoute
import com.mahimmazidul.tiringbiring.feature.reminders.presentation.RemindersRoute
import com.mahimmazidul.tiringbiring.feature.timers.presentation.TimersRoute
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail.TaskDetailArgs
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail.TaskDetailRoute

@Composable
fun TiringBiringNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = AppDestinations.DASHBOARD,
        modifier = modifier,
        enterTransition = {
            fadeIn(tween(MotionDefaults.BASE)) +
                slideInVertically(tween(MotionDefaults.BASE)) { height -> height / FORWARD_OFFSET_DIVISOR }
        },
        exitTransition = { fadeOut(tween(MotionDefaults.FAST)) },
        popEnterTransition = { fadeIn(tween(MotionDefaults.BASE)) },
        popExitTransition = {
            fadeOut(tween(MotionDefaults.FAST)) +
                slideOutVertically(tween(MotionDefaults.BASE)) { height -> height / FORWARD_OFFSET_DIVISOR }
        },
    ) {
        composable(route = AppDestinations.DASHBOARD) {
            CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                DashboardRoute(
                    onOpenTasks = {
                        navController.navigate(AppDestinations.TASKS) { launchSingleTop = true }
                    },
                )
            }
        }

        composable(route = AppDestinations.TASKS) {
            CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                TasksRoute(
                    onOpenTask = { taskId ->
                        navController.navigate(TaskDetailArgs.route(taskId))
                    },
                )
            }
        }

        composable(route = AppDestinations.TIMERS) {
            CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                TimersRoute()
            }
        }

        composable(route = AppDestinations.PEOPLE) {
            CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                PeopleRoute()
            }
        }

        composable(route = AppDestinations.QUOTES) {
            CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                QuotesRoute()
            }
        }

        composable(route = AppDestinations.REMINDERS) {
            CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                RemindersRoute()
            }
        }

        composable(
            route = TaskDetailArgs.ROUTE,
            arguments = listOf(
                navArgument(TaskDetailArgs.TASK_ID) { type = NavType.StringType },
            ),
        ) {
            CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                TaskDetailRoute(onBack = { navController.popBackStack() })
            }
        }
    }
}

private const val FORWARD_OFFSET_DIVISOR = 12
