package com.visionboard.app.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.visionboard.app.models.Event
import com.visionboard.app.presentation.ui.components.CalendarDayChip
import com.visionboard.app.presentation.ui.components.ChoiceChips
import com.visionboard.app.presentation.ui.components.ConfirmDelete
import com.visionboard.app.presentation.ui.components.EventEditor
import com.visionboard.app.presentation.ui.components.suggestedEventTime
import com.visionboard.app.presentation.ui.events.EventStairs
import com.visionboard.app.presentation.ui.events.timesBefore
import com.visionboard.app.presentation.ui.events.timesFrom
import com.visionboard.app.presentation.viewmodel.EventsViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import com.visionboard.app.presentation.ui.theme.Accent
import com.visionboard.app.presentation.ui.theme.GreenWash
import com.visionboard.app.presentation.ui.theme.Ink
import com.visionboard.app.presentation.ui.theme.InkMuted
import com.visionboard.app.presentation.ui.theme.OnAccent
import com.visionboard.app.presentation.ui.theme.Popup

private const val DAYS_SHOWN = 14

private fun startOfDay(daysFromToday: Int): Long = Calendar.getInstance().apply {
    add(Calendar.DAY_OF_MONTH, daysFromToday)
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

@Composable
fun EventsScreen(viewModel: EventsViewModel) {
    val events by viewModel.allEvents.observeAsState(emptyList())
    var adding by rememberSaveable { mutableStateOf(false) }
    var openId by rememberSaveable { mutableStateOf<Int?>(null) }
    var editing by rememberSaveable { mutableStateOf(false) }
    var deleting by rememberSaveable { mutableStateOf(false) }
    var showPast by rememberSaveable { mutableStateOf(false) }
    var chosenDay by rememberSaveable { mutableIntStateOf(0) }

    val dayStart = startOfDay(chosenDay)
    val shown = if (showPast) timesBefore(events, startOfDay(0)) { it.eventTime }
    else timesFrom(events, dayStart) { it.eventTime }

    Box(modifier = Modifier.fillMaxSize().background(GreenWash)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text("My Events", style = MaterialTheme.typography.headlineSmall, color = Ink)
                val month = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(dayStart)
                Text(
                    if (showPast) "Before today" else "$month · from the chosen day",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkMuted
                )
                ChoiceChips(listOf(false to "Upcoming", true to "Past"), showPast, { showPast = it })
            }

            if (!showPast) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(DAYS_SHOWN) { day ->
                        val date = startOfDay(day)
                        CalendarDayChip(
                            day = SimpleDateFormat("EEE", Locale.getDefault()).format(date),
                            date = SimpleDateFormat("dd", Locale.getDefault()).format(date),
                            isSelected = day == chosenDay,
                            onClick = { chosenDay = day }
                        )
                    }
                }
            }

            if (showPast && shown.isEmpty()) {
                Text("No past events.", color = InkMuted, modifier = Modifier.padding(20.dp))
            } else {
                EventStairs(
                    events = shown,
                    onEventClick = { openId = it.id },
                    onAddClick = { adding = true },
                    fillWithEmptySteps = !showPast
                )
            }
        }

        FloatingActionButton(
            onClick = { adding = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            containerColor = Accent,
            contentColor = OnAccent
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add an event")
        }
    }

    events.firstOrNull { it.id == openId }?.let { event ->
        fun close() {
            openId = null
            editing = false
            deleting = false
        }
        when {
            editing -> EventEditor(event, event.eventTime, onDismiss = { editing = false }) { title, text, time, reminder ->
                viewModel.updateEvent(event, title, text, time, reminder)
                editing = false
            }
            deleting -> ConfirmDelete(
                what = "“${event.title.orEmpty()}”",
                onDelete = {
                    viewModel.deleteEvent(event)
                    close()
                },
                onDismiss = { deleting = false }
            )
            else -> EventDetail(
                event = event,
                onCompleted = {
                    viewModel.setCompleted(event, it)
                    close()
                },
                onEdit = { editing = true },
                onDelete = { deleting = true },
                onDismiss = ::close
            )
        }
    }

    if (adding) {
        val suggested = remember { suggestedEventTime(dayStart, System.currentTimeMillis()) }
        EventEditor(event = null, suggestedTime = suggested, onDismiss = { adding = false }) { title, text, time, reminder ->
            viewModel.addEvent(title, text, time, reminder)
            adding = false
        }
    }
}

@Composable
private fun EventDetail(
    event: Event,
    onCompleted: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val time = SimpleDateFormat("EEEE d MMMM yyyy, h:mm a", Locale.getDefault()).format(event.eventTime)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Popup,
        title = { Text(event.title.orEmpty(), color = Ink) },
        text = { Text(listOf(time, event.description.orEmpty()).filter { it.isNotBlank() }.joinToString("\n\n")) },
        confirmButton = {
            TextButton(onClick = { onCompleted(!event.isCompleted) }) {
                Text(if (event.isCompleted) "Not done" else "Mark done", color = Accent)
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDelete) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onEdit) { Text("Edit", color = Accent) }
            }
        }
    )
}
