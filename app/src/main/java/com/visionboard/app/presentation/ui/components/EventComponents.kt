package com.visionboard.app.presentation.ui.components

import com.visionboard.app.presentation.ui.theme.BrandGreen
import com.visionboard.app.presentation.ui.theme.Ink
import com.visionboard.app.presentation.ui.theme.InkMuted
import com.visionboard.app.presentation.ui.theme.GreenLine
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

@Composable
fun CalendarDayChip(day: String, date: String, isSelected: Boolean = false) {
    Box(
        modifier = Modifier
            .width(44.dp)
            .background(
                color = if (isSelected) BrandGreen else Color.White,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                0.5.dp,
                if (isSelected) BrandGreen else GreenLine,
                RoundedCornerShape(12.dp)
            )
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = day,
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) Color.White else InkMuted,
                fontSize = androidx.compose.material3.Typography().labelSmall.fontSize * 0.9f
            )
            Text(
                text = date,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isSelected) Color.White else Ink,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}
