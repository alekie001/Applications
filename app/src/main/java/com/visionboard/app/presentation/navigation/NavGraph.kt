package com.visionboard.app.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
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
import com.visionboard.app.presentation.ui.screens.SplashScreen
import com.visionboard.app.presentation.ui.screens.UpdatesScreen
import com.visionboard.app.presentation.viewmodel.UpdatesViewModel
import com.visionboard.app.presentation.ui.screens.LoginScreen
import com.visionboard.app.presentation.ui.screens.SignUpScreen
import com.visionboard.app.presentation.viewmodel.HomeViewModel
import com.visionboard.app.presentation.viewmodel.VisionViewModel
import com.visionboard.app.presentation.viewmodel.EventsViewModel
import com.visionboard.app.presentation.viewmodel.NotesViewModel
import com.visionboard.app.presentation.viewmodel.AuthViewModel
import com.visionboard.app.models.AuthLoadingState

@Composable
fun NavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    startDestination: String = Screen.Splash.route,
    modifier: Modifier = Modifier,
    onContinueAsGuest: () -> Unit = {},
    onSignOutOfGuestMode: () -> Unit = {}
) {
    Box(modifier = modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            // Splash Screen — only reached via direct/deep-link navigation to "splash".
            // Normal app startup is gated earlier in VisionBoardApp (which decides
            // Home vs Login before NavGraph is even composed), so this is a fallback
            // path rather than the primary flow.
            composable(Screen.Splash.route) {
                val loadingState = authViewModel.loadingState.observeAsState(AuthLoadingState.Idle)
                val isSignedIn by authViewModel.isSignedIn.observeAsState(initial = false)
                val authState by authViewModel.authState.observeAsState()
                val isCheckingAuth = authState?.isLoading ?: true

                LaunchedEffect(isCheckingAuth, isSignedIn) {
                    if (!isCheckingAuth) {
                        val destination = if (isSignedIn) Screen.Home.route else Screen.Login.route
                        navController.navigate(destination) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                }

                SplashScreen(
                    onTimeout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    },
                    isLoading = loadingState.value is AuthLoadingState.CheckingAuth
                )
            }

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

            composable(
                route = Screen.Login.route,
                deepLinks = listOf(
                    navDeepLink { uriPattern = "visionboard://open/login" }
                )
            ) {
                LoginScreen(
                    viewModel = authViewModel,
                    onSignUpClick = {
                        navController.navigate(Screen.SignUp.route) {
                            // Don't add login to backstack for signup flow
                            popUpTo(Screen.Login.route) { inclusive = false }
                        }
                    },
                    onGuestClick = onContinueAsGuest
                )
            }

            composable(
                route = Screen.SignUp.route,
                deepLinks = listOf(
                    navDeepLink { uriPattern = "visionboard://open/signup" }
                )
            ) {
                SignUpScreen(
                    viewModel = authViewModel,
                    onSignInClick = {
                        navController.navigate(Screen.Login.route) {
                            // Remove SignUp from backstack when going back to Login
                            popUpTo(Screen.SignUp.route) { inclusive = true }
                        }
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
