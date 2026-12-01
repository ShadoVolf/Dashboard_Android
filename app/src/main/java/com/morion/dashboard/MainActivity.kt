package com.morion.dashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.morion.dashboard.core.common.SessionHolder
import com.morion.dashboard.core.ui.DashboardTheme
import com.morion.dashboard.feature.archive.ArchiveScreen
import com.morion.dashboard.feature.auth.LoginScreen
import com.morion.dashboard.feature.protocol.ProtocolScreen
import com.morion.dashboard.feature.specification.SpecificationScreen
import com.morion.dashboard.feature.temperature.TemperatureScreen
import com.morion.dashboard.feature.tempprofile.TempProfileScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DashboardTheme {
                var loggedIn by remember { mutableStateOf(SessionHolder.current.isLoggedIn) }
                if (!loggedIn) {
                    LoginScreen(onLoggedIn = { loggedIn = true })
                } else {
                    MainScaffold()
                }
            }
        }
    }
}

private data class Tab(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val tabs = listOf(
    Tab("archive", "Архив", Icons.Default.Archive),
    Tab("protocol", "Протоколы", Icons.Default.Description),
    Tab("temperature", "Температура", Icons.Default.Thermostat),
    Tab("spec", "Спецификации", Icons.Default.Home),
    Tab("tempprofile", "Профили", Icons.Default.Timeline),
)

@Composable
private fun MainScaffold() {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = current == tab.route,
                        onClick = {
                            nav.navigate(tab.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = "archive",
            modifier = Modifier.padding(padding),
        ) {
            composable("archive") { ArchiveScreen() }
            composable("protocol") { ProtocolScreen() }
            composable("temperature") { TemperatureScreen() }
            composable("spec") { SpecificationScreen() }
            composable("tempprofile") { TempProfileScreen() }
        }
    }
}
