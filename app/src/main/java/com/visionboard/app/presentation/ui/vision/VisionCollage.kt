package com.visionboard.app.presentation.ui.vision

import com.visionboard.app.presentation.ui.theme.InkOnLight
import com.visionboard.app.presentation.ui.theme.White
import com.visionboard.app.presentation.ui.theme.BrandGreen
import com.visionboard.app.presentation.ui.theme.GreenDark
import com.visionboard.app.presentation.ui.theme.GreenDeep
import com.visionboard.app.presentation.ui.theme.GreenForest
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.visionboard.app.models.VisionItem
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlin.math.roundToInt

private val RibbonColors = listOf(GreenDeep, GreenDark, InkOnLight)
private val TileColors = listOf(GreenDark, BrandGreen, GreenDeep, GreenForest)

/** A square stood on its corner, with rounded points. */
private val DiamondShape = GenericShape { size, _ ->
    val corners = listOf(
        Offset(size.width / 2, 0f),
        Offset(size.width, size.height / 2),
        Offset(size.width / 2, size.height),
        Offset(0f, size.height / 2)
    )
    val round = 0.2f
    corners.forEachIndexed { index, corner ->
        val previous = corners[(index + 3) % 4]
        val next = corners[(index + 1) % 4]
        val start = corner + (previous - corner) * round
        val end = corner + (next - corner) * round
        if (index == 0) moveTo(start.x, start.y) else lineTo(start.x, start.y)
        quadraticBezierTo(corner.x, corner.y, end.x, end.y)
    }
    close()
}

@Composable
fun VisionCollage(
    items: List<VisionItem>,
    onItemClick: (VisionItem) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
    emptyColor: Color = White
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val width = maxWidth
        val height = maxHeight
        val narrow = if (width >= 600.dp) 2 else 1
        val size = diamondSize(width.value, height.value, narrow).dp
        val rowStep = size / 2
        val slots = collageSlots(items.size, narrow)
        val rows = slots.last().row + 1
        val topPadding = 8.dp
        val contentHeight = topPadding + size + rowStep * (rows - 1) + 96.dp

        val scroll = rememberScrollState()
        val view = LocalView.current
        val density = LocalDensity.current
        val stepPx = with(density) { rowStep.toPx() }
        val heightPx = with(density) { height.toPx() }

        // Settle on a row once the finger lets go, like a clock hand landing on a mark.
        LaunchedEffect(scroll, stepPx) {
            snapshotFlow { scroll.isScrollInProgress }.collectLatest { moving ->
                if (!moving) {
                    val target = snapTarget(scroll.value, stepPx, scroll.maxValue)
                    if (target != scroll.value) scroll.animateScrollTo(target)
                }
            }
        }
        // One tick for every row that passes.
        LaunchedEffect(scroll, stepPx) {
            snapshotFlow { (scroll.value / stepPx).roundToInt() }
                .distinctUntilChanged()
                .drop(1)
                .collect { view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) }
        }

        Box(modifier = Modifier.fillMaxSize().verticalScroll(scroll)) {
            Box(modifier = Modifier.fillMaxWidth().height(contentHeight)) {
                Arrows(rows, size, topPadding, emptyColor, Modifier.matchParentSize())

                slots.forEachIndexed { index, slot ->
                    val item = items.getOrNull(index)
                    val left = width / 2 + size * slot.column - size / 2
                    val top = topPadding + rowStep * slot.row
                    val centrePx = with(density) { (top + size / 2).toPx() }

                    key(item?.id ?: -index - 1) {
                        Box(
                            modifier = Modifier
                                .offset(x = left, y = top)
                                .size(size)
                                .graphicsLayer {
                                    // Read the scroll here so tilting redraws without recomposing.
                                    rotationZ = tiltDegrees(centrePx - scroll.value - heightPx / 2, heightPx / 2)
                                }
                        ) {
                            Diamond(
                                item = item,
                                tileColor = TileColors[index % TileColors.size],
                                emptyColor = emptyColor,
                                onClick = { if (item != null) onItemClick(item) else onAddClick() }
                            )
                            if (item != null) {
                                Ribbon(if (item.achieved) "✓ ${item.title}" else item.title.orEmpty(), RibbonColors[index % RibbonColors.size], size)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Diamond(item: VisionItem?, tileColor: Color, emptyColor: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(5.dp)
            .clip(DiamondShape)
            .background(if (item != null) tileColor else emptyColor.copy(alpha = 0.14f))
            .border(3.dp, if (item != null) Color.White else emptyColor.copy(alpha = 0.6f), DiamondShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (item == null) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add a vision",
                tint = emptyColor,
                modifier = Modifier.size(32.dp)
            )
        } else if (!item.imagePath.isNullOrEmpty()) {
            AsyncImage(
                model = item.imagePath,
                contentDescription = null, // The ribbon says the title.
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().padding(3.dp).clip(DiamondShape)
            )
        }
    }
}

@Composable
private fun BoxScope.Ribbon(title: String, color: Color, diamond: Dp) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = Color.White,
        maxLines = 2,
        textAlign = TextAlign.Center,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = diamond * 0.27f)
            .widthIn(max = diamond * 0.56f)
            .background(color, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp)
    )
}

/** Dotted curves in the gaps beside the narrow rows, alternating sides. */
@Composable
private fun Arrows(rows: Int, diamond: Dp, topPadding: Dp, tint: Color, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val d = diamond.toPx()
        val stroke = Stroke(
            width = 1.5.dp.toPx(),
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 5.dp.toPx()))
        )
        val color = tint.copy(alpha = 0.7f)
        for (row in 2 until rows step 2) {
            val onLeft = (row / 2) % 2 == 1
            val direction = if (onLeft) 1f else -1f
            val edge = if (onLeft) 0f else size.width
            val centre = topPadding.toPx() + d / 2 + row * d / 2
            val start = Offset(edge + direction * d * 0.04f, centre - d * 0.14f)
            val end = Offset(edge + direction * d * 0.22f, centre + d * 0.1f)
            val curve = Path().apply {
                moveTo(start.x, start.y)
                quadraticBezierTo(start.x, end.y, end.x, end.y)
            }
            drawPath(curve, color, style = stroke)
            val head = 6.dp.toPx()
            drawLine(color, end, end + Offset(-direction * head, -head * 0.7f), strokeWidth = 1.5.dp.toPx())
            drawLine(color, end, end + Offset(-direction * head, head * 0.7f), strokeWidth = 1.5.dp.toPx())
        }
    }
}
