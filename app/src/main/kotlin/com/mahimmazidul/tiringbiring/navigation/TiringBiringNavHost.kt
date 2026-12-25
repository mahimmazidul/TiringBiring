package com.mahimmazidul.tiringbiring.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.mahimmazidul.tiringbiring.core.ui.theme.MotionDefaults
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.DashboardRoute
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.TasksRoute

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
            DashboardRoute(
                onOpenTasks = {
                    navController.navigate(AppDestinations.TASKS) { launchSingleTop = true }
                },
            )
        }

        composable(route = AppDestinations.TASKS) {
            TasksRoute()
        }
    }
}

private const val FORWARD_OFFSET_DIVISOR = 12
