package com.jedlik.plus

import android.os.Bundle
import android.view.WindowManager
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
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.jedlik.plus.ui.JedlikViewModel
import com.jedlik.plus.ui.components.LiquidGlassBottomBar
import com.jedlik.plus.ui.components.LiquidGlassSurface
import com.jedlik.plus.ui.navigation.JedlikDestination
import com.jedlik.plus.ui.screens.HomeScreen
import com.jedlik.plus.ui.screens.LunchFullscreenScreen
import com.jedlik.plus.ui.screens.LunchPassScreen
import com.jedlik.plus.ui.screens.SettingsScreen
import com.jedlik.plus.ui.screens.TimetableScreen
import com.jedlik.plus.ui.theme.JedlikPlusTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val app = application as JedlikPlusApp
        setContent {
            JedlikPlusTheme {
                val viewModel: JedlikViewModel = viewModel(
                    factory = JedlikViewModel.Factory(app.repository)
                )
                JedlikApp(viewModel = viewModel, activity = this)
            }
        }
    }
}

@Composable
fun JedlikApp(viewModel: JedlikViewModel, activity: ComponentActivity) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: JedlikDestination.Home.route
    val showBottomBar = currentRoute in listOf(
        JedlikDestination.Home.route,
        JedlikDestination.Timetable.route,
        JedlikDestination.LunchPass.route
    )
    val isFullscreen = currentRoute == JedlikDestination.LunchFullscreen.route
    if (isFullscreen) {
        activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val params = activity.window.attributes
        params.screenBrightness = 1f
        activity.window.attributes = params
    } else {
        activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val params = activity.window.attributes
        params.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        activity.window.attributes = params
    }
    LiquidGlassSurface(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            bottomBar = {
                if (showBottomBar) {
                    LiquidGlassBottomBar(
                        currentRoute = currentRoute,
                        onNavigate = { dest ->
                            navController.navigate(dest.route) {
                                popUpTo(JedlikDestination.Home.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                NavHost(
                    navController = navController,
                    startDestination = JedlikDestination.Home.route
                ) {
                    composable(JedlikDestination.Home.route) {
                        HomeScreen(
                            viewModel = viewModel,
                            onOpenSettings = { navController.navigate(JedlikDestination.Settings.route) },
                            onOpenTimetable = {
                                navController.navigate(JedlikDestination.Timetable.route) {
                                    popUpTo(JedlikDestination.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onShowLunch = {
                                navController.navigate(JedlikDestination.LunchPass.route) {
                                    popUpTo(JedlikDestination.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                    composable(JedlikDestination.Timetable.route) {
                        TimetableScreen(viewModel = viewModel)
                    }
                    composable(JedlikDestination.LunchPass.route) {
                        LunchPassScreen(
                            viewModel = viewModel,
                            onOpenFullscreen = {
                                navController.navigate(JedlikDestination.LunchFullscreen.route)
                            },
                            onOpenSettings = {
                                navController.navigate(JedlikDestination.Settings.route)
                            }
                        )
                    }
                    composable(JedlikDestination.Settings.route) {
                        SettingsScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(JedlikDestination.LunchFullscreen.route) {
                        LunchFullscreenScreen(
                            viewModel = viewModel,
                            onClose = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
