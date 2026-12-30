package com.visionboard.app.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.visionboard.app.presentation.ui.events.StairGrey
import com.visionboard.app.presentation.ui.events.StairInk

@Composable
fun CalendarDayChip(day: String, date: String, isSelected: Boolean = false) {
    Box(
        modifier = Modifier
            .width(44.dp)
            .background(
                color = if (isSelected) StairInk else Color.White,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                0.5.dp,
                if (isSelected) StairInk else Color(0xFFC3CDDA),
                RoundedCornerShape(12.dp)
            )
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = day,
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) Color.White else StairGrey,
                fontSize = androidx.compose.material3.Typography().labelSmall.fontSize * 0.9f
            )
            Text(
                text = date,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isSelected) Color.White else StairInk,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}
