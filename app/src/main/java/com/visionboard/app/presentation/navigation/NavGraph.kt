package com.visionboard.app.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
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
import com.visionboard.app.presentation.ui.screens.LoginScreen
import com.visionboard.app.presentation.ui.screens.SignUpScreen
import com.visionboard.app.presentation.ui.screens.SettingsScreen
import com.visionboard.app.presentation.ui.screens.SplashScreen
import com.visionboard.app.presentation.viewmodel.HomeViewModel
import com.visionboard.app.presentation.viewmodel.VisionViewModel
import com.visionboard.app.presentation.viewmodel.EventsViewModel
import com.visionboard.app.presentation.viewmodel.NotesViewModel
import com.visionboard.app.presentation.viewmodel.AuthViewModel
import com.visionboard.app.models.AuthLoadingState

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Splash.route,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            // Splash Screen - shows during auth check with 5-second timeout
            composable(Screen.Splash.route) {
                val authViewModel: AuthViewModel = hiltViewModel()
                val loadingState = authViewModel.loadingState.observeAsState(AuthLoadingState.Idle)
                val isSignedIn = authViewModel.isSignedIn.observeAsState(initial = false)
                
                // Navigate away when auth check is done
                if (isSignedIn.value == true) {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                } else if (loadingState.value !is AuthLoadingState.CheckingAuth && loadingState.value !is AuthLoadingState.Idle) {
                    // Auth check failed or timed out, go to login
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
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
                HomeScreen(viewModel = viewModel)
            }
            
            composable(
                route = Screen.Vision.route,
                deepLinks = listOf(
                    navDeepLink {
                        uriPattern = "visionboard://open/vision"
                    }
                )
            ) {
                val viewModel: VisionViewModel = hiltViewModel()
                VisionScreen(viewModel = viewModel)
            }
            
            composable(
                route = Screen.Events.route,
                deepLinks = listOf(
                    navDeepLink {
                        uriPattern = "visionboard://open/events"
                    }
                )
            ) {
                val viewModel: EventsViewModel = hiltViewModel()
                EventsScreen(viewModel = viewModel)
            }
            
            composable(
                route = Screen.Notes.route,
                deepLinks = listOf(
                    navDeepLink {
                        uriPattern = "visionboard://open/notes"
                    }
                )
            ) {
                val viewModel: NotesViewModel = hiltViewModel()
                NotesScreen(viewModel = viewModel)
            }
            
            composable(
                route = Screen.Settings.route,
                deepLinks = listOf(
                    navDeepLink {
                        uriPattern = "visionboard://open/settings"
                    }
                )
            ) {
                val authViewModel: AuthViewModel = hiltViewModel()
                SettingsScreen(authViewModel = authViewModel)
            }
            
            composable(
                route = Screen.Login.route,
                deepLinks = listOf(
                    navDeepLink {
                        uriPattern = "visionboard://open/login"
                    }
                )
            ) {
                val authViewModel: AuthViewModel = hiltViewModel()
                LoginScreen(
                    viewModel = authViewModel,
                    onSignUpClick = {
                        navController.navigate(Screen.SignUp.route) {
                            // Don't add login to backstack for signup flow
                            popUpTo(Screen.Login.route) { inclusive = false }
                        }
                    }
                )
            }
            
            composable(
                route = Screen.SignUp.route,
                deepLinks = listOf(
                    navDeepLink {
                        uriPattern = "visionboard://open/signup"
                    }
                )
            ) {
                val authViewModel: AuthViewModel = hiltViewModel()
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

