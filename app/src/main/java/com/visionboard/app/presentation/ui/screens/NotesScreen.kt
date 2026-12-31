package com.visionboard.app.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.visionboard.app.models.StickyNote
import com.visionboard.app.presentation.ui.components.ConfirmDelete
import com.visionboard.app.presentation.ui.components.NoteEditor
import com.visionboard.app.presentation.ui.notes.Sprout
import com.visionboard.app.presentation.ui.notes.matches
import com.visionboard.app.presentation.ui.notes.noteDate
import com.visionboard.app.presentation.ui.notes.noteLines
import com.visionboard.app.presentation.ui.notes.noteTitle
import com.visionboard.app.presentation.ui.theme.*
import com.visionboard.app.presentation.viewmodel.NotesViewModel

@Composable
fun NotesScreen(viewModel: NotesViewModel, onSettingsClick: () -> Unit = {}) {
    val notes by viewModel.allNotes.observeAsState(emptyList())
    var query by rememberSaveable { mutableStateOf("") }
    var showArchived by rememberSaveable { mutableStateOf(false) }
    var oldestFirst by rememberSaveable { mutableStateOf(false) }
    var deleting by rememberSaveable { mutableStateOf(false) }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var openNoteId by rememberSaveable { mutableStateOf<Int?>(null) }

    val newestFirst = notes.filter { it.archived == showArchived && matches(it.content.orEmpty(), query) }
    val featured = newestFirst.firstOrNull()
    val rest = newestFirst.drop(1).let { if (oldestFirst) it.asReversed() else it }

    Box(modifier = Modifier.fillMaxSize().background(Page)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Header(onSettingsClick, onNewClick = { showAddDialog = true }) }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search your notes...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = GreenWash,
                        focusedContainerColor = GreenWash,
                        unfocusedBorderColor = GreenTint
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Tab("Notes", selected = !showArchived) { showArchived = false }
                    Tab("Archived", selected = showArchived) { showArchived = true }
                }
            }

            if (featured == null) {
                item {
                    Text(
                        text = when {
                            query.isNotBlank() -> "No notes match your search."
                            showArchived -> "Nothing archived."
                            else -> "No notes yet. Tap + to add one!"
                        },
                        color = InkMuted,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }
            } else {
                item { FeaturedNote(featured) { openNoteId = featured.id } }
            }

            if (rest.isNotEmpty()) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (oldestFirst) "Older notes first" else "More notes",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkMuted,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { oldestFirst = !oldestFirst }) {
                            Icon(Icons.Default.FilterList, contentDescription = "Change order", tint = Accent)
                        }
                    }
                }
                items(rest.chunked(2), key = { row -> row.first().id }) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { note ->
                            NoteCard(note, Modifier.weight(1f)) { openNoteId = note.id }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        Button(
            onClick = { showAddDialog = true },
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
                .width(160.dp)
                .height(56.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Note", modifier = Modifier.size(28.dp))
        }
    }

    if (showAddDialog) {
        NoteEditor(note = null, onDismiss = { showAddDialog = false }, onSave = { content, color ->
            viewModel.addNote(content, color)
            showAddDialog = false
        })
    }

    notes.firstOrNull { it.id == openNoteId }?.let { note ->
        if (deleting) {
            ConfirmDelete(
                what = "“${noteTitle(note.content.orEmpty())}”",
                onDelete = {
                    viewModel.deleteNote(note)
                    deleting = false
                    openNoteId = null
                },
                onDismiss = { deleting = false }
            )
        } else {
            NoteEditor(
                note = note,
                onDismiss = { openNoteId = null },
                onSave = { content, color ->
                    note.content = content
                    note.color = color
                    viewModel.updateNote(note)
                    openNoteId = null
                },
                onArchive = {
                    note.archived = !note.archived
                    viewModel.updateNote(note)
                    openNoteId = null
                },
                onDelete = { deleting = true }
            )
        }
    }
}

@Composable
private fun Header(onSettingsClick: () -> Unit, onNewClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().height(72.dp)) {
        Sprout(Modifier.align(Alignment.BottomCenter).size(76.dp, 64.dp).offset(y = 14.dp))
        Text(
            text = "Your notes",
            style = MaterialTheme.typography.headlineSmall,
            color = Ink,
            modifier = Modifier.align(Alignment.CenterStart)
        )
        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SquareButton(onSettingsClick) {
                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Ink)
            }
            SquareButton(onNewClick) {
                Icon(Icons.Default.AutoAwesome, contentDescription = "New note", tint = BrandGreen)
            }
        }
    }
}

@Composable
private fun SquareButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(GreenWash)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun Tab(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) OnAccent else InkMuted,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) Accent else GreenWash)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp)
    )
}

@Composable
private fun FeaturedNote(note: StickyNote, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(GreenWash)
            .border(1.dp, GreenTint, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BrandGreen)
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    noteTitle(note.content.orEmpty()),
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    noteDate(note.createdAt, System.currentTimeMillis()),
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
            }
            Icon(Icons.Default.Edit, contentDescription = "Edit note", tint = InkMuted)
        }
        noteLines(note.content.orEmpty()).take(5).forEach { line ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).background(BrandGreen, CircleShape))
                Spacer(Modifier.width(10.dp))
                Text(line, style = MaterialTheme.typography.bodyMedium, color = Ink)
            }
        }
    }
}

@Composable
private fun NoteCard(note: StickyNote, modifier: Modifier, onClick: () -> Unit) {
    // The colour chosen for the note tints its title tab. Older colours fall back to the light green.
    val tab = when (note.color?.uppercase()) {
        "#8FD17C" -> GreenSoft
        "#43B02A" -> BrandGreen
        "#FFFFFF" -> White
        else -> GreenPale
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, GreenTint, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().background(tab).padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                noteTitle(note.content.orEmpty()),
                style = MaterialTheme.typography.labelMedium,
                color = InkOnLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
        Text(
            text = noteLines(note.content.orEmpty()).joinToString("\n"),
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = FontFamily.Cursive,
            color = Ink,
            textAlign = TextAlign.Center,
            minLines = 3,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth().padding(10.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth().background(GreenWash).padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                noteDate(note.createdAt, System.currentTimeMillis()),
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.Default.Edit, contentDescription = null, tint = InkMuted, modifier = Modifier.size(16.dp))
        }
    }
}
