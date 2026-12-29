package com.visionboard.app.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.visionboard.app.presentation.navigation.BottomNavigation
import com.visionboard.app.presentation.navigation.NavGraph
import com.visionboard.app.presentation.navigation.Screen
import com.visionboard.app.presentation.ui.theme.VisionBoardTheme
import com.visionboard.app.presentation.ui.theme.DeepDark
import com.visionboard.app.presentation.ui.theme.Gold
import com.visionboard.app.presentation.viewmodel.AuthViewModel

@Composable
fun VisionBoardApp() {
    VisionBoardTheme {
        val authViewModel: AuthViewModel = hiltViewModel()
        val isSignedIn by authViewModel.isSignedIn.observeAsState(initial = false)
        val authState by authViewModel.authState.observeAsState()
        // Only the initial auth check replaces the screen; sign-in progress stays on the form.
        val isLoading = authState == null

        // Lets a person use the app locally without an account.
        var guestMode by rememberSaveable { mutableStateOf(false) }
        val showMainApp = isSignedIn || guestMode

        // A fresh controller per graph, so one never restores the other's back stack.
        val navController = key(showMainApp) { rememberNavController() }
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: Screen.Home.route
        
        LaunchedEffect(isSignedIn) {
            if (isSignedIn) guestMode = false
        }

        if (isLoading) {
            // Checking auth status
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DeepDark),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Gold)
            }
        } else if (showMainApp) {
            Box(modifier = Modifier.fillMaxSize()) {
                NavGraph(
                    navController = navController,
                    authViewModel = authViewModel,
                    startDestination = Screen.Home.route,
                    onSignOutOfGuestMode = { guestMode = false }
                )
                
                BottomNavigation(
                    currentRoute = currentRoute,
                    modifier = Modifier.align(Alignment.BottomCenter),
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        } else {
            NavGraph(
                navController = navController,
                authViewModel = authViewModel,
                startDestination = Screen.Login.route,
                onContinueAsGuest = { guestMode = true }
            )
        }
    }
}

