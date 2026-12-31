package com.visionboard.app.presentation.ui.screens

import com.visionboard.app.presentation.ui.theme.White
import com.visionboard.app.presentation.ui.theme.GreenDark
import com.visionboard.app.presentation.ui.theme.Ink
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Splash screen shown while checking authentication status.
 *
 * Features:
 * - 5-second timeout (if auth check takes longer, proceeds to login)
 * - Animated loading indicator
 * - "Checking credentials..." message
 * - Color scheme matching app theme
 *
 * @param onTimeout Called if auth check takes longer than 5 seconds
 * @param isLoading Whether auth check is still in progress
 */
@Composable
fun SplashScreen(
    onTimeout: () -> Unit = {},
    isLoading: Boolean = true
) {
    val splashTimeoutMs = 5000L
    val startTime = remember { System.currentTimeMillis() }
    
    // Track timeout
    LaunchedEffect(isLoading) {
        while (isLoading) {
            delay(100)
            val elapsedTime = System.currentTimeMillis() - startTime
            if (elapsedTime > splashTimeoutMs) {
                onTimeout()
                break
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = White),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo or Icon
            Icon(
                imageVector = Icons.Default.Visibility,
                contentDescription = "VisionBoard Logo",
                modifier = Modifier
                    .size(80.dp)
                    .padding(bottom = 24.dp),
                tint = GreenDark // BrandGreen accent color
            )

            // App Name
            Text(
                text = "VisionBoard+",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Loading Indicator
            CircularProgressIndicator(
                modifier = Modifier
                    .size(48.dp)
                    .padding(bottom = 24.dp),
                color = GreenDark, // BrandGreen spinner
                strokeWidth = 4.dp
            )

            // Status Message
            Text(
                text = "Checking credentials...",
                fontSize = 14.sp,
                color = GreenDark, // BrandGreen text
                modifier = Modifier.padding(top = 16.dp)
            )

            // Timeout Warning (shows after 4.5 seconds)
            val showTimeoutWarning = remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay(4500L)
                showTimeoutWarning.value = true
            }

            if (showTimeoutWarning.value) {
                Text(
                    text = "If this takes too long, we'll redirect you to login",
                    fontSize = 12.sp,
                    color = GreenDark,
                    modifier = Modifier
                        .padding(top = 24.dp)
                        .width(300.dp),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

/**
 * Preview for SplashScreen in Android Studio.
 */
@Composable
fun SplashScreenPreview() {
    SplashScreen(isLoading = true)
}
