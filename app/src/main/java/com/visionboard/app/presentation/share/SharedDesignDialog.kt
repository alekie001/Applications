package com.visionboard.app.presentation.share

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.visionboard.app.presentation.lock.LocalAppLocked
import com.visionboard.app.presentation.ui.theme.Ink
import com.visionboard.app.presentation.ui.theme.White
import com.visionboard.app.presentation.viewmodel.VisionViewModel
import com.visionboard.app.utils.PreferenceManager
import java.io.File

/** Asks for a title for a picture shared into the app, then posts it to the vision board. */
@Composable
fun SharedDesignDialog(onAdded: () -> Unit, viewModel: VisionViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val preferences = remember { PreferenceManager(context) }
    val owner = LocalLifecycleOwner.current
    var path by remember { mutableStateOf<String?>(null) }

    // A share arrives while the app is in the background, so look each time it comes forward.
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                path = preferences.pendingDesign?.takeIf { File(it).exists() }
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }

    // A dialog opened while locked would sit on top of the lock screen.
    val pending = path?.takeUnless { LocalAppLocked.current } ?: return
    var title by remember(pending) { mutableStateOf("") }

    fun close() {
        preferences.pendingDesign = null
        path = null
    }

    AlertDialog(
        // Only the buttons close it, so a stray tap doesn't throw the design away.
        onDismissRequest = {},
        containerColor = White,
        title = { Text("Add to your Vision Board", color = Ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AsyncImage(
                    model = Uri.fromFile(File(pending)),
                    contentDescription = "Shared picture",
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentScale = ContentScale.Fit
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = {
                    viewModel.addVision(title.trim(), "", Uri.fromFile(File(pending)).toString())
                    close()
                    onAdded()
                }
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = { File(pending).delete(); close() }) { Text("Discard") }
        }
    )
}
