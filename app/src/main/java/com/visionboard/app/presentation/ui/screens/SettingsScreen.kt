package com.visionboard.app.presentation.ui.screens

import android.content.Intent
import android.provider.Settings
import android.text.format.DateUtils
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.semantics.Role
import com.visionboard.app.presentation.ui.home.EsvCredit
import com.visionboard.app.presentation.util.openPage
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import com.visionboard.app.presentation.lock.AppLock
import com.visionboard.app.presentation.lock.authenticate
import com.visionboard.app.presentation.lock.canAuthenticate
import com.visionboard.app.presentation.lock.hideInRecents
import com.visionboard.app.utils.PreferenceManager
import com.visionboard.app.presentation.ui.components.SectionLabel
import com.visionboard.app.presentation.ui.theme.*
import com.visionboard.app.presentation.viewmodel.AuthViewModel
import com.visionboard.app.presentation.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    authViewModel: AuthViewModel,
    onSignInClick: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val isSignedIn by authViewModel.isSignedIn.observeAsState(false)
    val authState by authViewModel.authState.observeAsState()
    var confirmDelete by remember { mutableStateOf(false) }
    var showBackupInfo by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val user by viewModel.user.observeAsState()
    val message by viewModel.message.observeAsState()
    var showProfile by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    val version = remember {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }

    val name = viewModel.typedName ?: user?.name.orEmpty()
    var choosingAppearance by remember { mutableStateOf(false) }

    if (choosingAppearance) AppearanceDialog(onDismiss = { choosingAppearance = false })

    if (showProfile) {
        NameDialog(
            currentName = name,
            email = user?.email.orEmpty(),
            onSave = {
                showProfile = false
                viewModel.saveName(it)
            },
            onDismiss = { showProfile = false }
        )
    }

    if (showAbout) {
        AboutDialog(version, onDismiss = { showAbout = false })
    }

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

    if (viewModel.askToMerge) {
        AlertDialog(
            onDismissRequest = { viewModel.answerMerge(false) },
            title = { Text("Add this phone's items to your account?") },
            text = {
                Text(
                    "The visions, events and notes on this phone were last synced with a different " +
                        "account. If they are someone else's, choose Don't add."
                )
            },
            confirmButton = { TextButton(onClick = { viewModel.answerMerge(true) }) { Text("Add them") } },
            dismissButton = { TextButton(onClick = { viewModel.answerMerge(false) }) { Text("Don't add") } }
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
                }) { Text("Delete", color = ErrorRed) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            }
        )
    }
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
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
                    color = Ink
                )
                Text(
                    text = "Preferences & Account",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted,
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
                    description = "You're using VisionBoard+ as a guest. Sign in to keep your items on all your phones",
                    onClick = onSignInClick
                )
            }
        } else {
            item {
                SettingsItem(
                    icon = Icons.Default.CloudUpload,
                    title = "Sync Data",
                    description = when {
                        viewModel.syncNeedsPermission -> "Not syncing: this phone has another account's items. Tap to choose"
                        viewModel.lastSync == 0L -> "Not synced yet. Photos stay on this phone"
                        else -> "Last synced ${DateUtils.getRelativeTimeSpanString(viewModel.lastSync)}. Photos stay on this phone"
                    },
                    onClick = { viewModel.syncNow() }
                )
            }
            
            item {
                SettingsItem(
                    icon = Icons.Default.Lock,
                    title = "Change password",
                    description = "Get a password reset email",
                    onClick = { viewModel.sendPasswordReset() }
                )
            }
        }
        
        item {
            SettingsItem(
                icon = Icons.Default.Badge,
                title = "Your name",
                description = name.ifBlank { "Add a name for the greeting on Home" },
                onClick = { showProfile = true }
            )
        }

        message?.let { text ->
            item {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ink,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
        }

        // App Section
        item {
            SectionLabel("App")
        }
        
        item {
            SettingsItem(
                icon = Icons.Default.Palette,
                title = "Appearance",
                description = CurrentAppearance.value.label,
                onClick = { choosingAppearance = true }
            )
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
            AppLockRow()
        }

        // Daily notifications
        item {
            SwitchItem(
                icon = Icons.Default.MenuBook,
                title = "Daily Bible verse",
                description = "A notification each morning",
                on = viewModel.verseOn,
                onToggle = viewModel::toggleVerse
            )
        }

        item {
            SwitchItem(
                icon = Icons.Default.WbSunny,
                title = "Daily motivation",
                description = "A notification around midday",
                on = viewModel.motivationOn,
                onToggle = viewModel::toggleMotivation
            )
        }

        item {
            SettingsItem(
                title = "About VisionBoard+",
                description = "Version $version",
                onClick = { showAbout = true }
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
                    color = ErrorRed,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/** Switching the lock either way takes a fingerprint, so only the phone's owner can. */
@Composable
private fun AppLockRow() {
    val activity = LocalActivity.current as FragmentActivity
    val preferences = remember { PreferenceManager(activity) }
    var on by remember { mutableStateOf(preferences.isAppLockOn) }
    val available = canAuthenticate(activity)

    fun toggle() {
        if (!available) return
        authenticate(activity, if (on) "Turn off unlock" else "Turn on unlock") {
            on = !on
            preferences.isAppLockOn = on
            // They just proved who they are, so don't ask again straight away.
            AppLock.instance.unlock()
            hideInRecents(activity, on)
        }
    }

    SettingsItem(
        icon = Icons.Default.Fingerprint,
        title = "Unlock with fingerprint",
        description = if (available) "Ask for it, or your phone PIN, when the app opens"
        else "Set up a screen lock on this phone first",
        onClick = ::toggle,
        trailing = { Switch(checked = on && available, onCheckedChange = { toggle() }, enabled = available) }
    )
}

/** A row with a switch. The whole row can be tapped. */
@Composable
private fun SwitchItem(icon: ImageVector, title: String, description: String, on: Boolean, onToggle: () -> Unit) {
    SettingsItem(
        icon = icon,
        title = title,
        description = description,
        onClick = onToggle,
        trailing = { Switch(checked = on, onCheckedChange = { onToggle() }) }
    )
}

@Composable
private fun NameDialog(
    currentName: String,
    email: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember(currentName) { mutableStateOf(currentName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Your name") },
        text = {
            Column {
                if (email.isNotBlank()) Text(email, color = InkMuted)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    supportingText = { Text("Leave empty for a greeting without a name") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AppearanceDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Appearance") },
        text = {
            Column {
                Appearance.entries.forEach { option ->
                    val chosen = option == CurrentAppearance.value
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .selectable(chosen, role = Role.RadioButton) { CurrentAppearance.change(context, option) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = chosen, onClick = null)
                        Text(option.label, color = Ink, modifier = Modifier.padding(start = 12.dp))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}

@Composable
private fun AboutDialog(version: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("VisionBoard+") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Version $version\n\nKeep your visions, events and notes in one place.")
                TextButton(
                    onClick = { openPage(context, "https://www.flaticon.com/free-icons/bible") },
                    contentPadding = PaddingValues(0.dp)
                ) { Text("Bible icons created by Magnific - Flaticon") }
                Text("Verses marked WEB are from the World English Bible, which is in the public domain.")
                EsvCredit(Modifier.padding(top = 12.dp))
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
fun SettingsItem(
    title: String,
    description: String,
    icon: ImageVector? = null,
    isDanger: Boolean = false,
    onClick: () -> Unit = {},
    trailing: (@Composable () -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .background(GreenWash, RoundedCornerShape(12.dp))
            .border(0.5.dp, BrandGreen.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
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
                        tint = if (isDanger) ErrorRed else BrandGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDanger) ErrorRed else Ink
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
            
            if (trailing != null) {
                trailing()
            } else {
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = InkMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
