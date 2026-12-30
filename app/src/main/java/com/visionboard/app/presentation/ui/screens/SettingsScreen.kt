package com.visionboard.app.presentation.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.visionboard.app.presentation.ui.components.SectionLabel
import com.visionboard.app.presentation.ui.theme.*
import com.visionboard.app.presentation.viewmodel.AuthViewModel

@Composable
fun SettingsScreen(
    authViewModel: AuthViewModel,
    onSignInClick: () -> Unit = {}
) {
    val isSignedIn by authViewModel.isSignedIn.observeAsState(false)
    val authState by authViewModel.authState.observeAsState()
    var confirmDelete by remember { mutableStateOf(false) }
    var showBackupInfo by remember { mutableStateOf(false) }
    val context = LocalContext.current

    if (showBackupInfo) {
        AlertDialog(
            onDismissRequest = { showBackupInfo = false },
            title = { Text("Google backup") },
            text = {
                Text(
                    "When backup is on for this phone, Android saves your visions, events, notes " +
                        "and photos to your Google account and restores them when you reinstall. " +
                        "To check it, open Settings and search for Backup.\n\n" +
                        "Google keeps at most 25 MB per app. Above that, nothing new is backed up."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showBackupInfo = false
                    context.startActivity(Intent(Settings.ACTION_SETTINGS))
                }) { Text("Open settings") }
            },
            dismissButton = {
                TextButton(onClick = { showBackupInfo = false }) { Text("Close") }
            }
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete account?") },
            text = { Text("This permanently deletes your account and its cloud data. Items saved on this device stay.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    authViewModel.deleteAccount()
                }) { Text("Delete", color = Color(0xFFFF6B6B)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            }
        )
    }
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 60.dp)
    ) {
        // Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Text(
                    text = "Preferences & Account",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
        
        // Account Section
        item {
            SectionLabel("Account")
        }
        
        if (!isSignedIn) {
            item {
                SettingsItem(
                    icon = Icons.Default.Person,
                    title = "Sign In",
                    description = "You're using VisionBoard+ as a guest — sign in to back up and sync your data",
                    onClick = onSignInClick
                )
            }
        } else {
            item {
                SettingsItem(
                    icon = Icons.Default.Person,
                    title = "Profile",
                    description = "View and edit your profile",
                    onClick = { /* Navigate to profile */ }
                )
            }
            
            item {
                SettingsItem(
                    icon = Icons.Default.CloudUpload,
                    title = "Sync Data",
                    description = "Sync your data to the cloud",
                    onClick = { /* Trigger cloud sync */ }
                )
            }
            
            item {
                SettingsItem(
                    icon = Icons.Default.Lock,
                    title = "Security",
                    description = "Change password & security settings",
                    onClick = { /* Navigate to security */ }
                )
            }
        }
        
        // App Section
        item {
            SectionLabel("App")
        }
        
        item {
            SettingsItem(
                icon = Icons.Default.CloudUpload,
                title = "Backup & Restore",
                description = "Back up to your Google account",
                onClick = { showBackupInfo = true }
            )
        }
        
        item {
            SettingsItem(
                title = "About VisionBoard+",
                description = "Version 2.0 · Build 001",
                onClick = { /* Show about dialog */ }
            )
        }
        
        item {
            SettingsItem(
                title = "Privacy Policy",
                description = "Read our privacy terms",
                onClick = { /* Open web page */ }
            )
        }
        
        item {
            SettingsItem(
                title = "Terms of Service",
                description = "Read our terms",
                onClick = { /* Open web page */ }
            )
        }
        
        // Danger Zone
        if (isSignedIn) {
            item {
                SectionLabel("Danger Zone")
            }
            
            item {
                SettingsItem(
                    icon = Icons.Default.Logout,
                    title = "Sign Out",
                    description = "Sign out from your account",
                    onClick = { authViewModel.signOut() },
                    isDanger = true
                )
            }
            
            item {
                SettingsItem(
                    title = "Delete Account",
                    description = "Permanently delete your account",
                    onClick = { confirmDelete = true },
                    isDanger = true
                )
            }
        }
        
        authState?.errorMessage?.let { message ->
            item {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFFF6B6B),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun SettingsItem(
    title: String,
    description: String,
    icon: ImageVector? = null,
    isDanger: Boolean = false,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .background(CardBackground, RoundedCornerShape(12.dp))
            .border(0.5.dp, Gold.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isDanger) Color(0xFFFF6B6B) else Gold,
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDanger) Color(0xFFFF6B6B) else TextPrimary
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
            
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
