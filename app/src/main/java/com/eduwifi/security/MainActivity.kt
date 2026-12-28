package com.eduwifi.security

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.eduwifi.security.ui.screens.LearnScreen
import com.eduwifi.security.ui.screens.LogsScreen
import com.eduwifi.security.ui.screens.MoreScreen
import com.eduwifi.security.ui.screens.PasswordStrengthScreen
import com.eduwifi.security.ui.screens.ResourcesScreen
import com.eduwifi.security.ui.screens.ScannerScreen
import com.eduwifi.security.ui.screens.SettingsScreen
import com.eduwifi.security.ui.screens.WpsCheckScreen
import com.eduwifi.security.ui.theme.WifiSecEduTheme

// Rotas "folha" (telas de verdade)
private const val ROUTE_SCANNER = "scanner"
private const val ROUTE_WPS = "wps"
private const val ROUTE_PASSWORD = "password"
private const val ROUTE_LEARN = "learn"
private const val ROUTE_MORE_HOME = "more"
private const val ROUTE_LOGS = "logs"
private const val ROUTE_RESOURCES = "resources"
private const val ROUTE_SETTINGS = "settings"

// Rota do grafo aninhado "Mais" (agrupa more/logs/resources/settings para
// que a aba "Mais" continue destacada na barra inferior mesmo quando o
// usuário navega para uma das sub-telas)
private const val GRAPH_MORE = "more_graph"

private sealed class Dest(val route: String, val label: String) {
    object Scanner : Dest(ROUTE_SCANNER, "Scanner")
    object Wps : Dest(ROUTE_WPS, "WPS")
    object Password : Dest(ROUTE_PASSWORD, "Senha")
    object Learn : Dest(ROUTE_LEARN, "Aprenda")
    object More : Dest(GRAPH_MORE, "Mais")
}

private val bottomDestinations =
    listOf(Dest.Scanner, Dest.Wps, Dest.Password, Dest.Learn, Dest.More)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WifiSecEduTheme {
                AppRoot()
            }
        }
    }
}

@Composable
private fun AppRoot() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = backStackEntry?.destination

                bottomDestinations.forEach { dest ->
                    val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(dest.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(iconFor(dest), contentDescription = dest.label) },
                        label = { Text(dest.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Dest.Scanner.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(ROUTE_SCANNER) { ScannerScreen() }
            composable(ROUTE_WPS) { WpsCheckScreen() }
            composable(ROUTE_PASSWORD) { PasswordStrengthScreen() }
            composable(ROUTE_LEARN) { LearnScreen() }

            navigation(startDestination = ROUTE_MORE_HOME, route = GRAPH_MORE) {
                composable(ROUTE_MORE_HOME) {
                    MoreScreen(
                        onOpenLogs = { navController.navigate(ROUTE_LOGS) },
                        onOpenResources = { navController.navigate(ROUTE_RESOURCES) },
                        onOpenSettings = { navController.navigate(ROUTE_SETTINGS) }
                    )
                }
                composable(ROUTE_LOGS) { LogsScreen(onBack = { navController.popBackStack() }) }
                composable(ROUTE_RESOURCES) { ResourcesScreen(onBack = { navController.popBackStack() }) }
                composable(ROUTE_SETTINGS) { SettingsScreen(onBack = { navController.popBackStack() }) }
            }
        }
    }
}

private fun iconFor(dest: Dest) = when (dest) {
    Dest.Scanner -> Icons.Filled.Wifi
    Dest.Wps -> Icons.Filled.VpnKey
    Dest.Password -> Icons.Filled.Lock
    Dest.Learn -> Icons.Filled.MenuBook
    Dest.More -> Icons.Filled.MoreHoriz
}
