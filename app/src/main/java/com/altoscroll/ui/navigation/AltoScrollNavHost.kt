package com.altoscroll.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.altoscroll.ui.screens.AppSelectionScreen
import com.altoscroll.ui.screens.DiagnosticsScreen
import com.altoscroll.ui.screens.HistoryScreen
import com.altoscroll.ui.screens.HomeScreen
import com.altoscroll.ui.screens.LimitsScreen
import com.altoscroll.ui.screens.ProtectedSettingsScreen
import com.altoscroll.ui.screens.RestScheduleScreen
import com.altoscroll.ui.viewmodel.AltoScrollViewModel

data class PermissionState(
    val usage: Boolean,
    val overlay: Boolean,
    val accessibility: Boolean
) {
    val allGranted: Boolean get() = usage && overlay && accessibility
}

private data class NavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AltoScrollNavHost(
    viewModel: AltoScrollViewModel,
    permissions: PermissionState
) {
    val navController = rememberNavController()
    val items = listOf(
        NavItem("home", "Inicio", Icons.Filled.Home),
        NavItem("apps", "Apps", Icons.Filled.Apps),
        NavItem("limits", "Límites", Icons.Filled.Timer),
        NavItem("rest", "Descanso", Icons.Filled.Bedtime),
        NavItem("history", "Historial", Icons.Filled.History)
    )

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AltoScroll") },
                actions = {
                    IconButton(onClick = { navController.navigate("protected") }) {
                        Icon(Icons.Filled.Settings, contentDescription = "Configuración protegida")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                items.forEach { item ->
                    NavigationBarItem(
                        selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(viewModel, permissions, onOpenDiagnostics = { navController.navigate("diagnostics") })
            }
            composable("apps") { AppSelectionScreen(viewModel) }
            composable("limits") { LimitsScreen(viewModel) }
            composable("rest") { RestScheduleScreen(viewModel) }
            composable("history") { HistoryScreen(viewModel) }
            composable("diagnostics") { DiagnosticsScreen(viewModel, permissions) }
            composable("protected") { ProtectedSettingsScreen(viewModel) }
        }
    }
}
