package com.mahimmazidul.tiringbiring.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mahimmazidul.tiringbiring.R
import com.mahimmazidul.tiringbiring.core.ui.adaptive.AdaptiveScaffold
import com.mahimmazidul.tiringbiring.core.ui.components.BottomBarItem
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

    val items = listOf(
        BottomBarItem(label = stringResource(R.string.nav_today), icon = Icons.Rounded.WbSunny),
        BottomBarItem(label = stringResource(R.string.nav_tasks), icon = Icons.Rounded.CheckCircle),
        BottomBarItem(label = stringResource(R.string.nav_focus), icon = Icons.Rounded.Timer),
        BottomBarItem(label = stringResource(R.string.nav_people), icon = Icons.Rounded.People),
        BottomBarItem(label = stringResource(R.string.nav_quotes), icon = Icons.Rounded.FormatQuote),
        BottomBarItem(
            label = stringResource(R.string.nav_reminders),
            icon = Icons.Rounded.NotificationsActive,
        ),
    )

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val selectedIndex = AppDestinations.indexOf(currentRoute)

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
    ) {
        SharedTransitionShell {
            TiringBiringNavHost(navController = navController)
        }
    }
}
