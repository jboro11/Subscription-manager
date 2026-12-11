package com.utb.subscriptionmanager.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.utb.subscriptionmanager.R
import com.utb.subscriptionmanager.ui.detail.DetailScreen
import com.utb.subscriptionmanager.ui.overview.OverviewScreen
import com.utb.subscriptionmanager.ui.stats.StatsScreen

@Composable
fun SubscriptionNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val isOverview = currentDestination?.hasRoute<OverviewRoute>() == true
    val isStats = currentDestination?.hasRoute<StatsRoute>() == true
    val showBottomBar = isOverview || isStats || currentDestination == null

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = isOverview || currentDestination == null,
                        onClick = {
                            navController.navigate(OverviewRoute) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = stringResource(R.string.nav_overview)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_overview)) }
                    )
                    NavigationBarItem(
                        selected = isStats,
                        onClick = {
                            navController.navigate(StatsRoute) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.BarChart,
                                contentDescription = stringResource(R.string.nav_stats)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_stats)) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = OverviewRoute,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable<OverviewRoute> {
                OverviewScreen(
                    onAddClick = { navController.navigate(DetailRoute()) },
                    onSubscriptionClick = { id -> navController.navigate(DetailRoute(id)) }
                )
            }
            composable<StatsRoute> {
                StatsScreen()
            }
            composable<DetailRoute> { entry ->
                val route = entry.toRoute<DetailRoute>()
                DetailScreen(
                    subscriptionId = route.subscriptionId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
