package com.visionboard.app.presentation.ui.events

import com.visionboard.app.presentation.ui.theme.BrandGreen
import com.visionboard.app.presentation.ui.theme.GreenDark
import com.visionboard.app.presentation.ui.theme.GreenDeep
import com.visionboard.app.presentation.ui.theme.GreenForest
import com.visionboard.app.presentation.ui.theme.GreenLeaf
import com.visionboard.app.presentation.ui.theme.GreenLine
import com.visionboard.app.presentation.ui.theme.GreenSoft
import com.visionboard.app.presentation.ui.theme.LocalAppColors
import com.visionboard.app.presentation.ui.theme.Page
import com.visionboard.app.presentation.ui.theme.Ink
import com.visionboard.app.presentation.ui.theme.InkMuted
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.visionboard.app.models.Event
import java.text.SimpleDateFormat
import java.util.Locale

private val StepColors = listOf(BrandGreen, GreenDeep, GreenLeaf, GreenDark)
private val StepColorsOnDark = listOf(BrandGreen, GreenSoft, GreenLeaf, GreenForest)
private val StepIcons = listOf(Icons.Default.Settings, Icons.Default.Lightbulb, Icons.Default.TrackChanges, Icons.Default.Schedule)

private val RowHeight = 150.dp
private val Ring = 52.dp
private val Disc = 40.dp
private val DiscShift = 9.dp

/**
 * Events as numbered steps up a diagonal, the earliest at the bottom.
 * [events] must already be in time order.
 */
@Composable
fun EventStairs(
    events: List<Event>,
    onEventClick: (Event) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
    fillWithEmptySteps: Boolean = true
) {
    val scroll = rememberScrollState()
    val steps = if (fillWithEmptySteps) stairCount(events.size) else events.size
    // Step 01 is at the bottom, so start there.
    LaunchedEffect(scroll.maxValue) { scroll.scrollTo(scroll.maxValue) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val width = maxWidth
        val height = maxOf(RowHeight * steps + 80.dp, maxHeight)
        // Centre of a step, counted up from the bottom.
        fun centreY(index: Int) = height - 80.dp - RowHeight * index - RowHeight / 2

        Box(modifier = Modifier.fillMaxSize().verticalScroll(scroll)) {
            Box(modifier = Modifier.fillMaxWidth().height(height)) {
                val edge = GreenLine
                val middle = Page
                Canvas(modifier = Modifier.matchParentSize()) {
                    for (i in -1 until steps) {
                        val from = Offset(size.width * stairFraction(maxOf(i, 0)) - if (i < 0) 90.dp.toPx() else 0f,
                            centreY(i).toPx())
                        val to = Offset(size.width * stairFraction(i + 1), centreY(i + 1).toPx())
                        drawLine(edge, from, to, strokeWidth = 18.dp.toPx(), cap = StrokeCap.Round)
                        drawLine(middle, from, to, strokeWidth = 8.dp.toPx(), cap = StrokeCap.Round)
                    }
                }
                repeat(steps) { index ->
                    Step(
                        index = index,
                        event = events.getOrNull(index),
                        width = width,
                        centreX = width * stairFraction(index),
                        centreY = centreY(index),
                        onClick = { events.getOrNull(index)?.let(onEventClick) ?: onAddClick() }
                    )
                }
            }
        }
    }
}

@Composable
private fun Step(
    index: Int,
    event: Event?,
    width: androidx.compose.ui.unit.Dp,
    centreX: androidx.compose.ui.unit.Dp,
    centreY: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    val colors = if (LocalAppColors.current.isDark) StepColorsOnDark else StepColors
    val color = colors[index % colors.size]
    val textOnRight = stairFraction(index) < 0.5f

    // Line and dot from the circle towards the edge with more room.
    Canvas(modifier = Modifier.fillMaxSize()) {
        val y = centreY.toPx()
        val from = Offset(centreX.toPx(), y)
        val to = Offset(if (textOnRight) size.width - 16.dp.toPx() else 16.dp.toPx(), y)
        drawLine(color, from, to, strokeWidth = 2.dp.toPx())
        drawCircle(color, radius = 5.dp.toPx(), center = to)
    }

    val textStart = if (textOnRight) centreX + Ring + 6.dp else 14.dp
    val textWidth = if (textOnRight) width - textStart - 14.dp else centreX - Ring - 20.dp
    val align = if (textOnRight) TextAlign.Start else TextAlign.End

    Text(
        text = event?.title?.uppercase() ?: "ADD AN EVENT",
        style = MaterialTheme.typography.titleMedium,
        color = if (event == null) InkMuted else Ink,
        textAlign = align,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.offset(x = textStart, y = centreY - 30.dp).width(textWidth)
    )
    Text(
        text = event?.let { details(it) } ?: "Tap the circle to plan your next step.",
        style = MaterialTheme.typography.labelSmall,
        color = InkMuted,
        textAlign = align,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.offset(x = textStart, y = centreY + 8.dp).width(textWidth)
    )

    // The coloured half ring, cut along the diagonal.
    Canvas(modifier = Modifier.offset(x = centreX - Ring, y = centreY - Ring).size(Ring * 2)) {
        drawArc(color, startAngle = 135f, sweepAngle = 180f, useCenter = true, topLeft = Offset.Zero, size = Size(size.width, size.height))
    }
    Column(
        modifier = Modifier
            .offset(x = centreX - Disc + DiscShift, y = centreY - Disc + DiscShift)
            .size(Disc * 2)
            .shadow(8.dp, CircleShape)
            .clip(CircleShape)
            .background(Page)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("STEP", fontSize = 8.sp, color = Ink)
        Text("%02d".format(index + 1), fontSize = 20.sp, color = Ink)
        Icon(
            imageVector = when {
                event == null -> Icons.Default.Add
                event.isCompleted -> Icons.Default.Check
                else -> StepIcons[index % StepIcons.size]
            },
            contentDescription = event?.title ?: "Add an event",
            tint = color,
            modifier = Modifier.size(22.dp)
        )
    }
}

private fun details(event: Event): String {
    val time = SimpleDateFormat("EEE d MMM, h:mm a", Locale.getDefault()).format(event.eventTime)
    val done = if (event.isCompleted) " · Done" else ""
    return listOf(time + done, event.description.orEmpty()).filter { it.isNotBlank() }.joinToString("\n")
}
