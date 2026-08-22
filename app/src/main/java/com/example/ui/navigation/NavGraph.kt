package com.example.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ElectricMeter
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.AiAdvisorScreen
import com.example.ui.screens.AlertsScreen
import com.example.ui.screens.BlockchainScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ForecastScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.viewmodel.AiViewModel
import com.example.viewmodel.EnergyViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Grid Hub", Icons.Default.ElectricMeter)
    object Forecast : Screen("forecast", "ML Forecast", Icons.Default.AutoAwesome)
    object AiAdvisor : Screen("ai_advisor", "Copilot AI", Icons.Default.AutoAwesome)
    object Blockchain : Screen("blockchain", "P2P Ledger", Icons.Default.Link)
    object Alerts : Screen("alerts", "Diagnostics", Icons.Default.NotificationsActive)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

@Composable
fun MainAppScaffold(
    energyViewModel: EnergyViewModel,
    aiViewModel: AiViewModel
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Dashboard.route

    val navigationItems = listOf(
        Screen.Dashboard,
        Screen.Forecast,
        Screen.AiAdvisor,
        Screen.Blockchain,
        Screen.Alerts,
        Screen.Settings
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                navigationItems.forEach { screen ->
                    val selected = currentRoute == screen.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(imageVector = screen.icon, contentDescription = screen.title)
                        },
                        label = { Text(screen.title) },
                        modifier = Modifier.testTag("nav_item_${screen.route}")
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(viewModel = energyViewModel)
            }
            composable(Screen.Forecast.route) {
                ForecastScreen(viewModel = energyViewModel)
            }
            composable(Screen.AiAdvisor.route) {
                AiAdvisorScreen(
                    aiViewModel = aiViewModel,
                    energyViewModel = energyViewModel
                )
            }
            composable(Screen.Blockchain.route) {
                BlockchainScreen(viewModel = energyViewModel)
            }
            composable(Screen.Alerts.route) {
                AlertsScreen(viewModel = energyViewModel)
            }
            composable(Screen.Settings.route) {
                ProfileSettingsScreen(viewModel = energyViewModel)
            }
        }
    }
}
