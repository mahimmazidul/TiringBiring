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
import com.mahimmazidul.tiringbiring.core.ui.theme.MotionDefaults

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
        primaryDestinations(navController)
        notesDestination(navController)
        pasteDestination(navController)
        taskDetailDestination(navController)
        personDetailDestination(navController)
        settingsDestinations(navController)
    }
}

private const val FORWARD_OFFSET_DIVISOR = 12
