package com.visionboard.app.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
        val isLoading = authState?.isLoading ?: true
        
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: Screen.Home.route
        
        // Determine if we should show auth screens or main app
        LaunchedEffect(isSignedIn) {
            if (isSignedIn) {
                // Navigate to home if currently on auth screen
                if (navController.currentDestination?.route in listOf(Screen.Login.route, Screen.SignUp.route)) {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            }
        }
        
        if (isLoading) {
            // Show loading screen while checking auth status
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DeepDark),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Gold)
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                // Skip auth screens and launch home page directly
                NavGraph(
                    navController = navController,
                    startDestination = Screen.Home.route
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
        }
    }
}

