package com.visionboard.app.presentation.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object SignUp : Screen("signup")
    data object Home : Screen("home")
    data object Vision : Screen("vision")
    data object Events : Screen("events")
    data object Notes : Screen("notes")
    data object Settings : Screen("settings")
    data object Updates : Screen("updates")
}
