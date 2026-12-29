package com.visionboard.app.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.visionboard.app.presentation.ui.components.AddVisionItemDialog
import com.visionboard.app.presentation.ui.components.SectionLabel
import com.visionboard.app.presentation.ui.components.VisionCard
import com.visionboard.app.presentation.ui.theme.Gold
import com.visionboard.app.presentation.ui.theme.TextMuted
import com.visionboard.app.presentation.ui.theme.TextPrimary
import com.visionboard.app.presentation.viewmodel.VisionViewModel

@Composable
fun VisionScreen(viewModel: VisionViewModel) {
    val visions by viewModel.allVisions.observeAsState(emptyList())
    var showAddDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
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
                        text = "Vision Board",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = "${visions.size} dreams · Tap to expand",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            if (visions.isEmpty()) {
                item {
                    Text(
                        text = "No vision items yet. Tap + to add your first dream!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)
                    )
                }
            }

            // Vision Cards
            items(visions) { vision ->
                VisionCard(
                    visionItem = vision,
                    onClick = {}
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // FAB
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
