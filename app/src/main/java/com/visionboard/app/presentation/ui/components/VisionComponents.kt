package com.visionboard.app.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.visionboard.app.models.VisionItem
import com.visionboard.app.presentation.ui.theme.*

@Composable
fun VisionCard(
    visionItem: VisionItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable(enabled = true, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .background(Color(0xFF2C3E6B)),
                contentAlignment = Alignment.Center,
            ) {
                if (visionItem.imagePath.isNotEmpty()) {
                    AsyncImage(
                        model = visionItem.imagePath,
                        contentDescription = visionItem.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    )
                } else {
                    Text("🖼", style = MaterialTheme.typography.headlineSmall)
                }
            }
            Column(
                modifier = Modifier.padding(12.dp, 12.dp, 12.dp, 12.dp),
            ) {
                Text(
                    text = visionItem.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                )
                if (visionItem.description.isNotEmpty()) {
                    Text(
                        text = visionItem.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                Text(
                    text = "Created: ${java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(visionItem.createdAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Gold.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}

@Composable
fun VisionThumbnail(title: String, icon: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(100.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF2C3E6B)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(8.dp)
                .fillMaxWidth(),
        ) {
            Text(icon, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}
