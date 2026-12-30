package com.visionboard.app.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.visionboard.app.presentation.ui.components.AddEventDialog
import com.visionboard.app.presentation.ui.components.CalendarDayChip
import com.visionboard.app.models.Event
import com.visionboard.app.presentation.ui.events.EventStairs
import com.visionboard.app.presentation.ui.events.StairBackground
import com.visionboard.app.presentation.ui.events.StairGrey
import com.visionboard.app.presentation.ui.events.StairInk
import com.visionboard.app.presentation.ui.events.timesFrom
import com.visionboard.app.presentation.ui.theme.Gold
import com.visionboard.app.presentation.viewmodel.EventsViewModel
import java.util.*

@Composable
fun EventsScreen(viewModel: EventsViewModel) {
    val events by viewModel.allEvents.observeAsState(emptyList())
    var showAddDialog by remember { mutableStateOf(false) }
    var openEventId by remember { mutableStateOf<Int?>(null) }

    // Which of the 6 visible calendar-strip days is selected (index 2 = today)
    var selectedDayOffset by remember { mutableStateOf(2) }

    val monthYear = java.text.SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date())
    val dayStart = remember(selectedDayOffset) {
        Calendar.getInstance().apply {
            add(Calendar.DAY_OF_MONTH, selectedDayOffset - 2)
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val shown = timesFrom(events, dayStart) { it.eventTime }

    Box(modifier = Modifier.fillMaxSize().background(StairBackground)) {
        Column(modifier = Modifier.fillMaxSize().padding(bottom = 60.dp)) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text("My Events", style = MaterialTheme.typography.headlineSmall, color = StairInk)
                Text("$monthYear · from the chosen day", style = MaterialTheme.typography.labelSmall, color = StairGrey)
            }

            LazyRow(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(6) { dayOffset ->
                    val date = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, dayOffset - 2) }
                    Box(modifier = Modifier.clickable { selectedDayOffset = dayOffset }) {
                        CalendarDayChip(
                            day = java.text.SimpleDateFormat("EEE", Locale.getDefault()).format(date.time),
                            date = java.text.SimpleDateFormat("dd", Locale.getDefault()).format(date.time),
                            isSelected = dayOffset == selectedDayOffset
                        )
                    }
                }
            }

            EventStairs(
                events = shown,
                onEventClick = { openEventId = it.id },
                onAddClick = { showAddDialog = true }
            )
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 70.dp),
            containerColor = Gold,
            contentColor = MaterialTheme.colorScheme.background
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Event")
        }
    }

    events.firstOrNull { it.id == openEventId }?.let { event ->
        EventActions(
            event = event,
            onDone = {
                viewModel.markEventAsCompleted(event)
                openEventId = null
            },
            onDelete = {
                viewModel.deleteEvent(event)
                openEventId = null
            },
            onDismiss = { openEventId = null }
        )
    }

    if (showAddDialog) {
        AddEventDialog(
            onDismiss = { showAddDialog = false },
            onSave = { title, description, eventTimeMillis, reminderMinutes ->
                viewModel.addEvent(title, description, eventTimeMillis, reminderMinutes)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun EventActions(event: Event, onDone: () -> Unit, onDelete: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(event.title) },
        text = { Text(event.description.orEmpty().ifBlank { "No description" }) },
        confirmButton = {
            if (!event.isCompleted) TextButton(onClick = onDone) { Text("Mark done") }
        },
        dismissButton = {
            TextButton(onClick = onDelete) { Text("Delete", color = MaterialTheme.colorScheme.error) }
        }
    )
}
