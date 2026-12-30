package com.visionboard.app.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.visionboard.app.data.local.BoardBackground
import com.visionboard.app.data.local.BoardBackgroundStore
import com.visionboard.app.presentation.ui.components.AddVisionItemDialog
import com.visionboard.app.presentation.ui.theme.DeepDark
import com.visionboard.app.presentation.ui.theme.Gold
import com.visionboard.app.presentation.ui.theme.TextPrimary
import com.visionboard.app.presentation.ui.vision.BackgroundPicker
import com.visionboard.app.presentation.ui.vision.BoardBackdrop
import com.visionboard.app.presentation.ui.vision.VisionCollage
import com.visionboard.app.presentation.ui.vision.VisionDetail
import com.visionboard.app.presentation.viewmodel.VisionViewModel

@Composable
fun VisionScreen(viewModel: VisionViewModel) {
    val visions by viewModel.allVisions.observeAsState(emptyList())
    var showAddDialog by remember { mutableStateOf(false) }
    var showBackgroundPicker by rememberSaveable { mutableStateOf(false) }
    var openItemId by rememberSaveable { mutableStateOf<Int?>(null) }

    val context = LocalContext.current
    val store = remember { BoardBackgroundStore(context) }
    var background by remember { mutableStateOf(store.load()) }

    // Keep the header readable on light colours; images are dimmed so light text works there.
    val topColor = (background as? BoardBackground.Colors)?.let { Color(it.top) }
    val headerColor = if (topColor != null && topColor.luminance() > 0.4f) DeepDark else TextPrimary

    Box(modifier = Modifier.fillMaxSize()) {
        BoardBackdrop(background, Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize().padding(bottom = 60.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Vision Board", style = MaterialTheme.typography.headlineSmall, color = headerColor)
                    Text(
                        text = "${visions.size} dreams · Tap to expand",
                        style = MaterialTheme.typography.labelSmall,
                        color = headerColor.copy(alpha = 0.75f)
                    )
                }
                IconButton(onClick = { showBackgroundPicker = true }) {
                    Icon(Icons.Default.Palette, contentDescription = "Change background", tint = headerColor)
                }
            }

            VisionCollage(
                items = visions,
                onItemClick = { openItemId = it.id },
                onAddClick = { showAddDialog = true }
            )
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 70.dp),
            containerColor = Gold,
            contentColor = MaterialTheme.colorScheme.background
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Vision")
        }
    }

    visions.firstOrNull { it.id == openItemId }?.let { item ->
        VisionDetail(item, onDismiss = { openItemId = null })
    }

    if (showBackgroundPicker) {
        BackgroundPicker(
            current = background,
            onChange = {
                background = it
                store.save(it)
            },
            onDismiss = { showBackgroundPicker = false }
        )
    }

    if (showAddDialog) {
        AddVisionItemDialog(
            onDismiss = { showAddDialog = false },
            onSave = { title, description, imagePath ->
                viewModel.addVision(title, description, imagePath)
                showAddDialog = false
            }
        )
    }
}
