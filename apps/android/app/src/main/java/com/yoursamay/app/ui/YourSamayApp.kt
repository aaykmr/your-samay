package com.yoursamay.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.yoursamay.app.R
import com.yoursamay.app.ui.screens.AnalyticsScreen
import com.yoursamay.app.ui.screens.AppsScreen
import com.yoursamay.app.ui.screens.LimitsScreen
import com.yoursamay.app.ui.screens.SettingsScreen

sealed class Screen(val route: String, val titleRes: Int) {
    data object Apps : Screen("apps", R.string.tab_apps)
    data object Limits : Screen("limits", R.string.tab_limits)
    data object Analytics : Screen("analytics", R.string.tab_analytics)
    data object Settings : Screen("settings", R.string.tab_settings)
}

@Composable
fun YourSamayApp() {
    val navController = rememberNavController()
    val items = listOf(Screen.Apps, Screen.Limits, Screen.Analytics, Screen.Settings)

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                when (screen) {
                                    Screen.Apps -> Icons.Default.Apps
                                    Screen.Limits -> Icons.Default.Timer
                                    Screen.Analytics -> Icons.Default.Analytics
                                    Screen.Settings -> Icons.Default.Settings
                                },
                                contentDescription = null
                            )
                        },
                        label = { Text(stringResource(screen.titleRes)) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Apps.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Apps.route) { AppsScreen() }
            composable(Screen.Limits.route) { LimitsScreen() }
            composable(Screen.Analytics.route) { AnalyticsScreen() }
            composable(Screen.Settings.route) { SettingsScreen() }
        }
    }
}
