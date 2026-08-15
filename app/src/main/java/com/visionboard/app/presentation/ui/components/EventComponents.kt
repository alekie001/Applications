package com.visionboard.app.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.visionboard.app.models.Event
import com.visionboard.app.presentation.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun EventCard(event: Event, onDelete: () -> Unit = {}, onToggle: () -> Unit = {}) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp, 12.dp, 14.dp, 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Time column
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(40.dp)
            ) {
                val calendar = Calendar.getInstance().apply { timeInMillis = event.eventTime }
                val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                val ampmFormat = SimpleDateFormat("a", Locale.getDefault())
                
                Text(
                    text = timeFormat.format(event.eventTime),
                    style = MaterialTheme.typography.labelSmall,
                    color = Gold
                )
                Text(
                    text = ampmFormat.format(event.eventTime),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    fontSize = androidx.compose.material3.Typography().labelSmall.fontSize * 0.8f
                )
            }
            
            // Divider
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(40.dp)
                    .background(Gold.copy(alpha = 0.3f))
                    .padding(horizontal = 10.dp)
            )
            
            // Event details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                Text(
                    text = event.description,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            
            // Badge
            val badgeColor = if (event.isCompleted) Success else Gold
            val badgeText = if (event.isCompleted) "Done ✓" else "Soon"
            
            Box(
                modifier = Modifier
                    .background(badgeColor.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                    .border(0.5.dp, badgeColor.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
                    .clickable { onToggle() }
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeColor,
                    fontSize = androidx.compose.material3.Typography().labelSmall.fontSize * 0.8f
                )
            }
        }
    }
}

@Composable
fun CalendarDayChip(day: String, date: String, isSelected: Boolean = false) {
    Box(
        modifier = Modifier
            .width(44.dp)
            .background(
                color = if (isSelected) Gold else CardBackground,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                0.5.dp,
                if (isSelected) Gold else Gold.copy(alpha = 0.15f),
                RoundedCornerShape(12.dp)
            )
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = day,
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) DeepDark else TextMuted,
                fontSize = androidx.compose.material3.Typography().labelSmall.fontSize * 0.9f
            )
            Text(
                text = date,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isSelected) DeepDark else TextPrimary,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}
