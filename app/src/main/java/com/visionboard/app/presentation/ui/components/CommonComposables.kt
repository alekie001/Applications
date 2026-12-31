package com.visionboard.app.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.visionboard.app.presentation.ui.theme.Accent
import com.visionboard.app.presentation.ui.theme.BrandGreen
import com.visionboard.app.presentation.ui.theme.GreenWash

@Composable
fun VisionBoardCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .border(0.5.dp, BrandGreen.copy(alpha = 0.3f), MaterialTheme.shapes.medium)
            .background(GreenWash)
            .padding(14.dp),
        content = content
    )
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = Accent,
        letterSpacing = 1.5.sp,
        modifier = modifier.padding(start = 20.dp, top = 16.dp, bottom = 8.dp)
    )
}
