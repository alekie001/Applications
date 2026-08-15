package com.visionboard.app.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.visionboard.app.presentation.ui.components.CalendarDayChip
import com.visionboard.app.presentation.ui.components.EventCard
import com.visionboard.app.presentation.ui.components.SectionLabel
import com.visionboard.app.presentation.ui.theme.Gold
import com.visionboard.app.presentation.ui.theme.TextMuted
import com.visionboard.app.presentation.ui.theme.TextPrimary
import com.visionboard.app.presentation.viewmodel.EventsViewModel
import java.util.*

@Composable
fun EventsScreen(viewModel: EventsViewModel, onFabClick: () -> Unit = {}) {
    val events by viewModel.allEvents.observeAsState(emptyList())
    
    val calendar = Calendar.getInstance()
    val monthFormat = java.text.SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    val monthYear = monthFormat.format(calendar.time)
    
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 60.dp)
        ) {
            // Header
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "My Events",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = monthYear,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            
            // Calendar Strip
            item {
                LazyRow(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(6) { dayOffset ->
                        val date = Calendar.getInstance().apply {
                            add(Calendar.DAY_OF_MONTH, dayOffset - 2)
                        }
                        val dayFormat = java.text.SimpleDateFormat("EEE", Locale.getDefault())
                        val dateFormat = java.text.SimpleDateFormat("dd", Locale.getDefault())
                        
                        CalendarDayChip(
                            day = dayFormat.format(date.time),
                            date = dateFormat.format(date.time),
                            isSelected = dayOffset == 2
                        )
                    }
                }
            }
            
            // Events List
            item {
                SectionLabel("Scheduled")
            }
            items(events) { event ->
                EventCard(
                    event = event,
                    onToggle = { viewModel.markEventAsCompleted(event) },
                    onDelete = { viewModel.deleteEvent(event) }
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
        
        // FAB
        FloatingActionButton(
            onClick = onFabClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 70.dp),
            containerColor = Gold,
            contentColor = MaterialTheme.colorScheme.background
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Event")
        }
    }
}
