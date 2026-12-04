package com.jedlik.plus.ui.navigation

sealed class JedlikDestination(val route: String) {
    data object Home : JedlikDestination("home")
    data object Timetable : JedlikDestination("timetable")
    data object LunchPass : JedlikDestination("lunch")
    data object Lunch : JedlikDestination("lunch")
    data object Settings : JedlikDestination("settings")
    data object Login : JedlikDestination("login")
    data object LunchFullscreen : JedlikDestination("lunch_fullscreen")
}
