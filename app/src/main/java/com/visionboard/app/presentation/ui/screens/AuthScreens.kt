package com.visionboard.app.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.visionboard.app.presentation.ui.theme.Gold
import com.visionboard.app.presentation.ui.theme.TextMuted
import com.visionboard.app.presentation.ui.theme.TextPrimary
import com.visionboard.app.presentation.ui.theme.DeepDark
import com.visionboard.app.presentation.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onSignUpClick: () -> Unit = {},
    onGuestClick: () -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    
    val authState by viewModel.authState.observeAsState()
    val isLoading = authState?.isLoading ?: false
    val errorMessage = authState?.errorMessage
    
    LaunchedEffect(authState) {
        if (authState?.isAuthenticated == true) {
            // Navigate to home (actual navigation handled by VisionBoardApp/NavGraph
            // observing AuthViewModel.isSignedIn)
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
        ) {
            // Header
            Text(
                text = "VisionBoard+",
                style = MaterialTheme.typography.headlineMedium,
                color = Gold
            )
            Text(
                text = "Manifest Your Dreams",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Email Input
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isLoading
            )
            
            // Password Input
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isLoading
            )
            
            // Error message
            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    color = Color(0xFFFF6B6B),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            
            // Sign In Button
            Button(
                onClick = { viewModel.signInWithEmail(email, password) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = email.isNotEmpty() && password.isNotEmpty() && !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = Gold)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = DeepDark, modifier = Modifier.size(20.dp))
                } else {
                    Text("Sign In")
                }
            }
            
            // Google Sign In Button
            OutlinedButton(
                onClick = { /* Implement Google Sign-In */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !isLoading
            ) {
                Text("Sign in with Google")
            }
            
            // Sign Up Link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Don't have an account? ", color = TextMuted)
                TextButton(onClick = onSignUpClick, enabled = !isLoading) {
                    Text("Sign Up", color = Gold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Guest / local-only entry point — no Firebase project required.
            TextButton(
                onClick = onGuestClick,
                enabled = !isLoading
            ) {
                Text("Continue without an account", color = TextMuted)
            }
        }
    }
}

@Composable
fun SignUpScreen(viewModel: AuthViewModel, onSignInClick: () -> Unit = {}) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    
    val authState by viewModel.authState.observeAsState()
    val isLoading = authState?.isLoading ?: false
    val errorMessage = authState?.errorMessage
    
    LaunchedEffect(authState) {
        if (authState?.isAuthenticated == true) {
            // Navigate to home (actual navigation handled by VisionBoardApp/NavGraph
            // observing AuthViewModel.isSignedIn)
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            // Header
            Text(
                text = "Create Account",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )
            Text(
                text = "Start manifesting your dreams",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Name Input
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isLoading
            )
            
            // Email Input
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isLoading
            )
            
            // Password Input
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isLoading
            )
            
            // Confirm Password
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("Confirm Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isLoading
            )
            
            // Error message
            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    color = Color(0xFFFF6B6B),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            
            // Sign Up Button
            Button(
                onClick = { viewModel.signUpWithEmail(email, password) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = email.isNotEmpty() && password.isNotEmpty() && 
                         confirmPassword.isNotEmpty() && password == confirmPassword && !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = Gold)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = DeepDark, modifier = Modifier.size(20.dp))
                } else {
                    Text("Create Account")
                }
            }
            
            // Sign In Link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Already have an account? ", color = TextMuted)
                TextButton(onClick = onSignInClick, enabled = !isLoading) {
                    Text("Sign In", color = Gold)
                }
            }
        }
    }
}
