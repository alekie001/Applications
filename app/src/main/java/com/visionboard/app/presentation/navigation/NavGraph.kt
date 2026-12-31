package com.visionboard.app.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import com.visionboard.app.presentation.ui.screens.HomeScreen
import com.visionboard.app.presentation.ui.screens.VisionScreen
import com.visionboard.app.presentation.ui.screens.EventsScreen
import com.visionboard.app.presentation.ui.screens.NotesScreen
import com.visionboard.app.presentation.ui.screens.SettingsScreen
import com.visionboard.app.presentation.ui.screens.UpdatesScreen
import com.visionboard.app.presentation.viewmodel.UpdatesViewModel
import com.visionboard.app.presentation.ui.screens.LoginScreen
import com.visionboard.app.presentation.ui.screens.SignUpScreen
import com.visionboard.app.presentation.viewmodel.HomeViewModel
import com.visionboard.app.presentation.viewmodel.VisionViewModel
import com.visionboard.app.presentation.viewmodel.EventsViewModel
import com.visionboard.app.presentation.viewmodel.NotesViewModel
import com.visionboard.app.presentation.viewmodel.AuthViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    startDestination: String,
    modifier: Modifier = Modifier,
    onContinueAsGuest: () -> Unit = {},
    onSignOutOfGuestMode: () -> Unit = {}
) {
    Box(modifier = modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            composable(Screen.Home.route) {
                val viewModel: HomeViewModel = hiltViewModel()
                HomeScreen(viewModel = viewModel, onOpen = navController::openPage)
            }

            composable(Screen.Updates.route) {
                val viewModel: UpdatesViewModel = hiltViewModel()
                UpdatesScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }

            composable(
                route = Screen.Vision.route,
                deepLinks = listOf(
                    navDeepLink { uriPattern = "visionboard://open/vision" }
                )
            ) {
                val viewModel: VisionViewModel = hiltViewModel()
                VisionScreen(viewModel = viewModel)
            }

            composable(
                route = Screen.Events.route,
                deepLinks = listOf(
                    navDeepLink { uriPattern = "visionboard://open/events" }
                )
            ) {
                val viewModel: EventsViewModel = hiltViewModel()
                EventsScreen(viewModel = viewModel)
            }

            composable(
                route = Screen.Notes.route,
                deepLinks = listOf(
                    navDeepLink { uriPattern = "visionboard://open/notes" }
                )
            ) {
                val viewModel: NotesViewModel = hiltViewModel()
                NotesScreen(viewModel = viewModel, onSettingsClick = { navController.openPage(Screen.Settings) })
            }

            composable(
                route = Screen.Settings.route,
                deepLinks = listOf(
                    navDeepLink { uriPattern = "visionboard://open/settings" }
                )
            ) {
                SettingsScreen(
                    authViewModel = authViewModel,
                    onSignInClick = onSignOutOfGuestMode
                )
            }

            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = authViewModel,
                    onSignUpClick = {
                        authViewModel.clearMessages()
                        navController.navigate(Screen.SignUp.route) { launchSingleTop = true }
                    },
                    onGuestClick = onContinueAsGuest
                )
            }

            composable(Screen.SignUp.route) {
                SignUpScreen(
                    viewModel = authViewModel,
                    onSignInClick = {
                        authViewModel.clearMessages()
                        navController.popBackStack(Screen.Login.route, inclusive = false)
                    }
                )
            }
        }
    }
}

/** Switches pages the way the bottom bar does, so Back returns to Home. */
fun NavHostController.openPage(screen: Screen) = openRoute(screen.route)

fun NavHostController.openRoute(route: String) {
    // Home is where the stack starts, so go back to it. Navigating to it with restoreState
    // would bring back whatever had been opened on top, such as Updates.
    if (route == Screen.Home.route && popBackStack(route, inclusive = false)) return
    navigate(route) {
        popUpTo(graph.startDestinationId) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
