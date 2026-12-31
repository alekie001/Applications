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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.visionboard.app.presentation.ui.theme.Accent
import com.visionboard.app.presentation.ui.theme.GreenLine
import com.visionboard.app.presentation.ui.theme.Ink
import com.visionboard.app.presentation.ui.theme.InkMuted
import com.visionboard.app.presentation.ui.theme.OnAccent
import com.visionboard.app.presentation.ui.theme.Page

@Composable
fun CalendarDayChip(day: String, date: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .selectable(isSelected, role = Role.RadioButton, onClick = onClick)
            .background(
                color = if (isSelected) Accent else Page,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                0.5.dp,
                if (isSelected) Accent else GreenLine,
                RoundedCornerShape(12.dp)
            )
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = day,
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) OnAccent else InkMuted,
                fontSize = androidx.compose.material3.Typography().labelSmall.fontSize * 0.9f
            )
            Text(
                text = date,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isSelected) OnAccent else Ink,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}
