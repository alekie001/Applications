package com.visionboard.app.presentation.ui.vision

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.visionboard.app.models.VisionItem
import com.visionboard.app.presentation.ui.theme.*

@Composable
fun VisionDetail(
    item: VisionItem,
    onEdit: () -> Unit,
    onAchieved: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = Popup) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!item.imagePath.isNullOrEmpty()) {
                    AsyncImage(
                        model = item.imagePath,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp).clip(RoundedCornerShape(16.dp))
                    )
                }
                Text(item.title.orEmpty(), style = MaterialTheme.typography.titleLarge, color = Ink)
                val facts = listOfNotNull(item.category?.takeIf { it.isNotEmpty() }, "Achieved".takeIf { item.achieved })
                if (facts.isNotEmpty()) {
                    Text(facts.joinToString(" · "), style = MaterialTheme.typography.labelLarge, color = Accent)
                }
                if (!item.description.isNullOrEmpty()) {
                    Text(item.description, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
                }
                Button(onClick = { onAchieved(!item.achieved) }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (item.achieved) "Not achieved yet" else "I achieved this")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit vision", tint = Accent)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete vision", tint = ErrorRed)
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Ink)
                    }
                }
            }
        }
    }
}
