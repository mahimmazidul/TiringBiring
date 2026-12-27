package com.mahimmazidul.tiringbiring.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mahimmazidul.tiringbiring.R
import com.mahimmazidul.tiringbiring.core.domain.time.RunningTimer
import com.mahimmazidul.tiringbiring.core.ui.adaptive.AdaptiveScaffold
import com.mahimmazidul.tiringbiring.core.ui.components.BottomBarItem
import com.mahimmazidul.tiringbiring.core.ui.components.MiniTimer
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringSection
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringSectionTheme
import com.mahimmazidul.tiringbiring.core.ui.transition.SharedTransitionShell

@Composable
fun AppScaffold(
    modifier: Modifier = Modifier,
    initialDestination: String? = null,
    navController: NavHostController = rememberNavController(),
) {
    LaunchedEffect(initialDestination) {
        if (initialDestination != null && initialDestination != navController.currentDestination?.route) {
            navController.navigate(initialDestination) { launchSingleTop = true }
        }
    }

    val items = navItems()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val selectedIndex = AppDestinations.indexOf(currentRoute)
    val section = sectionOf(currentRoute)

    val running by RunningTimer.state.collectAsStateWithLifecycle()
    val miniTimerLabel = stringResource(R.string.mini_timer_focus)

    TiringSectionTheme(section = section) {
        AdaptiveScaffold(
            items = items,
            selectedIndex = selectedIndex,
            onSelect = { index ->
                val route = AppDestinations.topLevel[index]
                if (route != currentRoute) {
                    navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            modifier = modifier,
            miniTimer = running?.let { timer ->
                {
                    MiniTimer(
                        remaining = timer.remaining,
                        isRunning = timer.isRunning,
                        label = miniTimerLabel,
                        onClick = {
                            if (currentRoute != AppDestinations.TIMERS) {
                                navController.navigate(AppDestinations.TIMERS) { launchSingleTop = true }
                            }
                        },
                    )
                }
            },
        ) {
            SharedTransitionShell {
                TiringBiringNavHost(navController = navController)
            }
        }
    }
}

/** The six dots: sage for the two daily rooms, then one hue each for the collections. */
@Composable
private fun navItems(): List<BottomBarItem> {
    val colors = TiringTheme.colors
    return listOf(
        BottomBarItem(
            label = stringResource(R.string.nav_today),
            icon = Icons.Rounded.WbSunny,
            color = colors.sage,
        ),
        BottomBarItem(
            label = stringResource(R.string.nav_tasks),
            icon = Icons.Rounded.CheckCircle,
            color = colors.sage,
        ),
        BottomBarItem(
            label = stringResource(R.string.nav_focus),
            icon = Icons.Rounded.Timer,
            color = colors.sun,
        ),
        BottomBarItem(
            label = stringResource(R.string.nav_people),
            icon = Icons.Rounded.People,
            color = colors.rose,
        ),
        BottomBarItem(
            label = stringResource(R.string.nav_quotes),
            icon = Icons.Rounded.FormatQuote,
            color = colors.lake,
        ),
        BottomBarItem(
            label = stringResource(R.string.nav_reminders),
            icon = Icons.Rounded.NotificationsActive,
            color = colors.leaf,
        ),
    )
}

/** Route to accent: the two task-ish screens share the tomato, the rest own one each. */
internal fun sectionOf(route: String?): TiringSection = when {
    route == null -> TiringSection.TODAY
    route == AppDestinations.DASHBOARD -> TiringSection.TODAY
    route.startsWith(AppDestinations.TASKS) -> TiringSection.TASKS
    route.startsWith(AppDestinations.TIMERS) -> TiringSection.TIMERS
    route.startsWith(AppDestinations.PEOPLE) -> TiringSection.PEOPLE
    route == AppDestinations.QUOTES -> TiringSection.QUOTES
    route == AppDestinations.REMINDERS -> TiringSection.REMINDERS
    else -> TiringSection.TODAY
}
