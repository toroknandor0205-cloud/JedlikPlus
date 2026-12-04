package com.jedlik.plus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.jedlik.plus.ui.JedlikViewModel
import com.jedlik.plus.ui.components.LiquidGlassBottomBar
import com.jedlik.plus.ui.components.LiquidGlassSurface
import com.jedlik.plus.ui.navigation.JedlikDestination
import com.jedlik.plus.ui.screens.HomeScreen
import com.jedlik.plus.ui.screens.LoginScreen
import com.jedlik.plus.ui.screens.LunchFullscreenScreen
import com.jedlik.plus.ui.screens.LunchPassScreen
import com.jedlik.plus.ui.screens.SettingsScreen
import com.jedlik.plus.ui.screens.TimetableScreen
import com.jedlik.plus.ui.theme.JedlikPlusTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JedlikPlusTheme {
                val vm: JedlikViewModel = viewModel()
                JedlikApp(vm)
            }
        }
    }
}

@Composable
fun JedlikApp(viewModel: JedlikViewModel) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val hideBar = route == JedlikDestination.Login.route ||
        route == JedlikDestination.LunchFullscreen.route ||
        route == JedlikDestination.Settings.route

    LiquidGlassSurface(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                if (!hideBar) {
                    LiquidGlassBottomBar(
                        currentRoute = route ?: JedlikDestination.Home.route,
                        onNavigate = { dest ->
                            nav.navigate(dest.route) {
                                popUpTo(nav.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                NavHost(navController = nav, startDestination = JedlikDestination.Home.route) {
                    composable(JedlikDestination.Home.route) {
                        HomeScreen(
                            viewModel = viewModel,
                            onOpenSettings = { nav.navigate(JedlikDestination.Settings.route) },
                            onOpenTimetable = {
                                nav.navigate(JedlikDestination.Timetable.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onShowLunch = {
                                nav.navigate(JedlikDestination.LunchPass.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onLogin = { nav.navigate(JedlikDestination.Login.route) }
                        )
                    }
                    composable(JedlikDestination.Timetable.route) {
                        TimetableScreen(viewModel)
                    }
                    composable(JedlikDestination.LunchPass.route) {
                        LunchPassScreen(
                            viewModel = viewModel,
                            onOpenFullscreen = { nav.navigate(JedlikDestination.LunchFullscreen.route) },
                            onLogin = { nav.navigate(JedlikDestination.Login.route) }
                        )
                    }
                    composable(JedlikDestination.Settings.route) {
                        SettingsScreen(
                            viewModel = viewModel,
                            onBack = { nav.popBackStack() },
                            onLogin = { nav.navigate(JedlikDestination.Login.route) }
                        )
                    }
                    composable(JedlikDestination.Login.route) {
                        LoginScreen(
                            viewModel = viewModel,
                            onSkip = { nav.popBackStack() },
                            onSuccess = {
                                nav.popBackStack()
                                nav.navigate(JedlikDestination.LunchPass.route) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                    composable(JedlikDestination.LunchFullscreen.route) {
                        LunchFullscreenScreen(viewModel) { nav.popBackStack() }
                    }
                }
            }
        }
    }
}
