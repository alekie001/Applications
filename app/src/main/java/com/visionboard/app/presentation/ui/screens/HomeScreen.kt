package com.visionboard.app.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.visionboard.app.presentation.ui.components.*
import com.visionboard.app.presentation.ui.theme.Gold
import com.visionboard.app.presentation.ui.theme.TextMuted
import com.visionboard.app.presentation.ui.theme.TextPrimary
import com.visionboard.app.presentation.util.greeting
import com.visionboard.app.presentation.util.initials
import com.visionboard.app.presentation.viewmodel.HomeViewModel
import java.util.*

@Composable
fun HomeScreen(viewModel: HomeViewModel) {
    val visions by viewModel.visionItems.observeAsState(emptyList())
    val bibleVerse by viewModel.randomBibleVerse.observeAsState()
    val user by viewModel.user.observeAsState()
    val name = user?.name.orEmpty()
    
    val calendar = Calendar.getInstance()
    val dateFormat = java.text.SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault())
    val todayDate = dateFormat.format(calendar.time)
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 60.dp)
    ) {
        // Header with greeting
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${greeting(calendar.get(Calendar.HOUR_OF_DAY), name)} ✨",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = todayDate,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    if (name.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(Gold, shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(initials(name), color = MaterialTheme.colorScheme.background)
                        }
                    }
                }
            }
        }
        
        // Daily Quote
        item {
            SectionLabel("Today's motivation")
            QuoteCard(
                quote = viewModel.dailyQuote,
                author = viewModel.dailyQuoteAuthor,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        
        // Bible Verse
        item {
            SectionLabel("Daily Bible verse")
            if (bibleVerse != null) {
                BibleVerseCard(
                    reference = bibleVerse!!.reference,
                    text = bibleVerse!!.text,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
        
        // Vision Board Preview
        item {
            SectionLabel("Vision board")
            if (visions.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(visions.take(3)) { vision ->
                        VisionThumbnail(
                            title = vision.title,
                            icon = when {
                                vision.title.lowercase().contains("home") -> "🏠"
                                vision.title.lowercase().contains("travel") -> "✈️"
                                vision.title.lowercase().contains("business") -> "💼"
                                else -> "🎯"
                            }
                        )
                    }
                }
            }
        }
        
        // Spacer
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
