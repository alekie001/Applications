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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.visionboard.app.presentation.ui.theme.CardBackground
import com.visionboard.app.presentation.ui.theme.Gold
import com.visionboard.app.presentation.ui.theme.TextMuted
import com.visionboard.app.presentation.ui.theme.TextPrimary

@Composable
fun VisionBoardCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .border(0.5.dp, Gold.copy(alpha = 0.3f), MaterialTheme.shapes.medium)
            .background(CardBackground)
            .padding(14.dp),
        content = content
    )
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = Gold,
        letterSpacing = 1.5.sp,
        modifier = modifier.padding(start = 20.dp, top = 16.dp, bottom = 8.dp)
    )
}

@Composable
fun QuoteCard(quote: String, author: String, modifier: Modifier = Modifier) {
    VisionBoardCard(modifier = modifier.padding(horizontal = 16.dp)) {
        Text(
            text = quote,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "— $author",
            style = MaterialTheme.typography.labelSmall,
            color = Gold
        )
    }
}

@Composable
fun BibleVerseCard(reference: String, text: String, modifier: Modifier = Modifier) {
    VisionBoardCard(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .background(
                color = Color(0x14000000),
                shape = MaterialTheme.shapes.medium
            )
    ) {
        Text(
            text = "📖 $reference",
            style = MaterialTheme.typography.labelSmall,
            color = Gold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            fontFamily = androidx.compose.material3.Typography().headlineSmall.fontFamily
        )
    }
}
