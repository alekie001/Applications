package com.visionboard.app.presentation.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.visionboard.app.presentation.util.openSite
import com.visionboard.app.data.remote.Quote
import com.visionboard.app.presentation.navigation.Screen
import com.visionboard.app.presentation.ui.components.*
import com.visionboard.app.presentation.ui.home.eventSummary
import com.visionboard.app.presentation.ui.home.noteSummary
import com.visionboard.app.presentation.ui.home.visionSummary
import com.visionboard.app.presentation.ui.notes.Sprout
import com.visionboard.app.presentation.ui.notes.noteTitle
import com.visionboard.app.presentation.ui.theme.*
import com.visionboard.app.presentation.util.greeting
import com.visionboard.app.presentation.util.initials
import com.visionboard.app.presentation.viewmodel.HomeViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** One preview of another page, in its own colours. */
private class Preview(
    val screen: Screen,
    val title: String,
    val summary: String,
    val button: String,
    val icon: ImageVector,
    val background: Color,
    val content: Color
)

@Composable
fun HomeScreen(viewModel: HomeViewModel, onOpen: (Screen) -> Unit = {}) {
    val visions by viewModel.visionItems.observeAsState(emptyList())
    val events by viewModel.events.observeAsState(emptyList())
    val notes by viewModel.notes.observeAsState(emptyList())
    val bibleVerse by viewModel.randomBibleVerse.observeAsState()
    val user by viewModel.user.observeAsState()
    val name = user?.name.orEmpty()
    val context = LocalContext.current

    // The app can stay open past midnight.
    LaunchedEffect(Unit) { viewModel.refreshQuote() }

    val now = System.currentTimeMillis()
    val next = events.filter { !it.isCompleted && it.eventTime >= now }.minByOrNull { it.eventTime }
    val previews = listOf(
        Preview(Screen.Vision, "Vision Board", visionSummary(visions.map { it.title.orEmpty() }),
            "Open board", Icons.Default.GridView, BrandGreen, White),
        Preview(Screen.Events, "Events",
            eventSummary(next?.title, next?.let { SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(it.eventTime) }),
            "See events", Icons.Default.DateRange, GreenTint, Ink),
        Preview(Screen.Notes, "Notes",
            noteSummary(notes.filterNot { it.archived }.map { noteTitle(it.content.orEmpty()) }),
            "Read notes", Icons.Default.Notes, GreenDeep, White)
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(White)) {
        val columns = if (maxWidth >= 600.dp) 2 else 1
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(bottom = 60.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item { Hero(name, viewModel.quote) { openSite(context, "https://www.canva.com", "com.canva.editor") } }

            item {
                SectionLabel("Daily Bible verse")
                bibleVerse?.let {
                    BibleVerseCard(reference = it.reference, text = it.text, modifier = Modifier.fillMaxWidth())
                }
            }

            item { SectionLabel("Explore") }

            items(previews.chunked(columns)) { row ->
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    row.forEach { preview ->
                        // Events shares its place with Updates, half each.
                        if (preview.screen == Screen.Events) {
                            Row(
                                modifier = Modifier.weight(1f).height(IntrinsicSize.Max),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                val half = Modifier.weight(1f).fillMaxHeight()
                                HalfCard(Preview(Screen.Events, "My events", preview.summary, "Open",
                                    Icons.Default.DateRange, GreenTint, Ink), half) { onOpen(Screen.Events) }
                                HalfCard(Preview(Screen.Updates, "Updates", "Tech news and events near you.", "Open",
                                    Icons.Default.Newspaper, GreenWash, Ink), half) { onOpen(Screen.Updates) }
                            }
                        } else PreviewCard(preview, Modifier.weight(1f), onOpen = { onOpen(preview.screen) }) {
                            if (preview.screen == Screen.Vision && visions.isNotEmpty()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(visions.take(3)) { vision ->
                                        VisionThumbnail(
                                            title = vision.title.orEmpty(),
                                            imagePath = vision.imagePath.orEmpty()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Hero(name: String, quote: Quote, onStart: () -> Unit) {
    val calendar = Calendar.getInstance()
    // The sprout bobs gently.
    val bob by rememberInfiniteTransition(label = "sprout").animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
        label = "bob"
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(Brush.linearGradient(listOf(GreenDeep, GreenDark, BrandGreen)))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${greeting(calendar.get(Calendar.HOUR_OF_DAY), name)} ✨",
                    style = MaterialTheme.typography.headlineSmall,
                    color = White
                )
                Text(
                    SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault()).format(calendar.time),
                    style = MaterialTheme.typography.labelSmall,
                    color = White
                )
            }
            if (name.isNotBlank()) {
                Box(Modifier.size(38.dp).background(White, CircleShape), contentAlignment = Alignment.Center) {
                    Text(initials(name), color = GreenDeep)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("TODAY'S MOTIVATION", style = MaterialTheme.typography.labelSmall, color = GreenTint)
                Text(quote.text, style = MaterialTheme.typography.titleMedium, color = White)
                val source = if (quote.fromWeb) " · via ZenQuotes.io" else ""
                Text("— ${quote.author}$source", style = MaterialTheme.typography.labelSmall, color = GreenTint)
            }
            // A white disc keeps the green mascot visible on the green hero.
            Box(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .size(88.dp)
                    .graphicsLayer { translationY = bob.dp.toPx() }
                    .background(White, CircleShape),
                contentAlignment = Alignment.Center
            ) { Sprout(Modifier.size(64.dp)) }
        }
        BouncyButton("Build your vision", background = White, content = GreenDeep, onClick = onStart)
    }
}

@Composable
private fun PreviewCard(preview: Preview, modifier: Modifier, onOpen: () -> Unit, extra: @Composable () -> Unit) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(preview.background)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).background(White, CircleShape), contentAlignment = Alignment.Center) {
                Icon(preview.icon, contentDescription = null, tint = GreenDark)
            }
            Spacer(Modifier.width(12.dp))
            Text(preview.title, style = MaterialTheme.typography.titleLarge, color = preview.content)
        }
        Text(
            preview.summary,
            style = MaterialTheme.typography.bodyMedium,
            // Small white text needs the darkest greens behind it; on bright green use ink.
            color = if (preview.background == BrandGreen) Ink else preview.content
        )
        extra()
        val onDark = preview.background == GreenDeep
        BouncyButton(
            preview.button,
            background = if (onDark) White else GreenDeep,
            content = if (onDark) GreenDeep else White,
            onClick = onOpen
        )
    }
}

/** A narrow preview, for two side by side. */
@Composable
private fun HalfCard(preview: Preview, modifier: Modifier, onOpen: () -> Unit) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(preview.background)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.size(44.dp).background(White, CircleShape), contentAlignment = Alignment.Center) {
            Icon(preview.icon, contentDescription = null, tint = GreenDark)
        }
        Text(preview.title, style = MaterialTheme.typography.titleMedium, color = preview.content)
        Text(preview.summary, style = MaterialTheme.typography.bodyMedium, color = preview.content)
        // Pushes both buttons to the bottom so they line up.
        Spacer(Modifier.weight(1f))
        BouncyButton(preview.button, background = GreenDeep, content = White, onClick = onOpen)
    }
}

/** A button that shrinks when pressed and grows under a mouse pointer. */
@Composable
private fun BouncyButton(label: String, background: Color, content: Color, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val hovered by interaction.collectIsHoveredAsState()
    val scale by animateFloatAsState(if (pressed) 0.94f else if (hovered) 1.05f else 1f, label = "button")
    Button(
        onClick = onClick,
        interactionSource = interaction,
        colors = ButtonDefaults.buttonColors(containerColor = background, contentColor = content),
        modifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale }
    ) {
        Text(label)
        Spacer(Modifier.width(8.dp))
        Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
    }
}
