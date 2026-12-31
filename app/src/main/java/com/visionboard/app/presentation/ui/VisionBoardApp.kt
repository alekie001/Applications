package com.visionboard.app.presentation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import com.visionboard.app.workers.requestSync
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.visionboard.app.presentation.share.SharedDesignDialog
import com.visionboard.app.presentation.navigation.openPage
import com.visionboard.app.presentation.navigation.BottomNavigation
import com.visionboard.app.presentation.navigation.NavGraph
import com.visionboard.app.presentation.navigation.Screen
import com.visionboard.app.presentation.navigation.openRoute
import com.visionboard.app.presentation.ui.theme.VisionBoardTheme
import com.visionboard.app.presentation.viewmodel.AuthViewModel
import com.visionboard.app.utils.PreferenceManager

@Composable
fun VisionBoardApp() {
    VisionBoardTheme {
        val authViewModel: AuthViewModel = hiltViewModel()
        val isSignedIn by authViewModel.isSignedIn.observeAsState(initial = false)

        // Lets a person use the app locally without an account. Saved, so they are asked only once.
        val context = LocalContext.current
        val preferences = remember { PreferenceManager(context) }
        var guestMode by remember { mutableStateOf(preferences.isGuestMode) }
        fun changeGuestMode(enabled: Boolean) {
            guestMode = enabled
            preferences.isGuestMode = enabled
        }
        val showMainApp = isSignedIn || guestMode

        // A fresh controller per graph, so one never restores the other's back stack.
        val navController = key(showMainApp) { rememberNavController() }
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: Screen.Home.route
        
        LaunchedEffect(isSignedIn) {
            if (isSignedIn) changeGuestMode(false)
        }

        // Sync when the app opens, to fetch, and when it closes, to send.
        LifecycleStartEffect(isSignedIn) {
            if (isSignedIn) requestSync(context)
            onStopOrDispose { if (isSignedIn) requestSync(context) }
        }

        if (showMainApp) {
            Column(modifier = Modifier.fillMaxSize()) {
                NavGraph(
                    navController = navController,
                    authViewModel = authViewModel,
                    startDestination = Screen.Home.route,
                    // Keeps lines a comfortable length on tablets.
                    modifier = Modifier
                        .weight(1f)
                        .align(Alignment.CenterHorizontally)
                        .widthIn(max = 840.dp)
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                        ),
                    onSignOutOfGuestMode = { changeGuestMode(false) }
                )
                BottomNavigation(currentRoute = currentRoute, onNavigate = navController::openRoute)
            }
            SharedDesignDialog(onAdded = { navController.openPage(Screen.Vision) })
        } else {
            NavGraph(
                navController = navController,
                authViewModel = authViewModel,
                startDestination = Screen.Login.route,
                modifier = Modifier.safeDrawingPadding(),
                onContinueAsGuest = { changeGuestMode(true) }
            )
        }
    }
}
