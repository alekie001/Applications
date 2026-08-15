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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.visionboard.app.models.StickyNote
import com.visionboard.app.presentation.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun NoteBubble(note: StickyNote, isLeft: Boolean = true) {
    val noteColor = when (note.color.lowercase()) {
        "#f5e870", "yellow" -> NoteYellow
        "#85e8c0", "mint" -> NoteMint
        "#f5a0c0", "pink" -> NotePink
        "#85c8f5", "blue" -> NoteBlue
        else -> NoteYellow
    }
    
    Box(
        modifier = Modifier
            .fillMaxWidth(0.8f)
            .clip(
                RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isLeft) 4.dp else 16.dp,
                    bottomEnd = if (isLeft) 16.dp else 4.dp
                )
            )
            .background(noteColor)
            .padding(12.dp)
    ) {
        Column {
            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyMedium,
                color = DeepDark
            )
            Text(
                text = SimpleDateFormat("MMM dd", Locale.getDefault()).format(note.createdAt),
                style = MaterialTheme.typography.labelSmall,
                color = DeepDark.copy(alpha = 0.7f),
                modifier = Modifier.padding(top = 5.dp)
            )
        }
    }
}

@Composable
fun NotesColumn(notes: List<StickyNote>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        notes.forEachIndexed { index, note ->
            val isLeft = index % 2 == 0
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = if (isLeft) Alignment.CenterStart else Alignment.CenterEnd
            ) {
                NoteBubble(note, isLeft)
            }
        }
    }
}
