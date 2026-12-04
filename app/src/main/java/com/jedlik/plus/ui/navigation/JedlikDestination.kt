package com.jedlik.plus.ui.navigation

sealed class JedlikDestination(val route: String) {
    data object Home : JedlikDestination("home")
    data object Timetable : JedlikDestination("timetable")
    data object LunchPass : JedlikDestination("lunchpass")
    data object Settings : JedlikDestination("settings")
    data object LunchFullscreen : JedlikDestination("lunch_fullscreen")
}
