package com.visionboard.app.presentation.ui.auth

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import kotlin.math.ceil
import kotlin.math.min

/** Where a leaf sits: position and length as fractions of one tile, and the way it points. */
private class Leaf(val x: Float, val y: Float, val angle: Float, val length: Float, val light: Boolean = false)

private val leaves = listOf(
    Leaf(0.05f, 0.05f, 75f, 0.62f), Leaf(0.55f, -0.10f, 100f, 0.55f, light = true),
    Leaf(1.02f, 0.02f, 135f, 0.60f), Leaf(-0.08f, 0.48f, 5f, 0.58f, light = true),
    Leaf(0.62f, 0.34f, 200f, 0.56f), Leaf(0.38f, 0.30f, 40f, 0.50f),
    Leaf(1.05f, 0.55f, 170f, 0.62f, light = true), Leaf(0.18f, 0.95f, -35f, 0.60f),
    Leaf(0.55f, 0.70f, -10f, 0.52f, light = true), Leaf(0.62f, 1.02f, -80f, 0.55f),
    Leaf(0.02f, 0.82f, -5f, 0.45f)
)

private fun leafPath(length: Float) = Path().apply {
    moveTo(0f, 0f)
    cubicTo(length * 0.18f, -length * 0.46f, length * 0.78f, -length * 0.40f, length, 0f)
    cubicTo(length * 0.78f, length * 0.40f, length * 0.18f, length * 0.46f, 0f, 0f)
    close()
}

private fun DrawScope.stripedLeaf(length: Float, light: Boolean) {
    val path = leafPath(length)
    val colors = if (light) listOf(Color(0xFF2F6B47), Color(0xFF14402A)) else listOf(Color(0xFF1F5236), Color(0xFF0B2A1B))
    drawPath(path, Brush.linearGradient(colors, Offset.Zero, Offset(length, length * 0.4f)))
    clipPath(path) {
        val stripe = Color(0xFFBFE0C8).copy(alpha = if (light) 0.42f else 0.26f)
        for (i in 1..9) {
            val start = length * i / 11f
            for (side in listOf(-1f, 1f)) {
                val vein = Path().apply {
                    moveTo(start, 0f)
                    quadraticBezierTo(start + length * 0.14f, side * length * 0.16f, start + length * 0.30f, side * length * 0.38f)
                }
                drawPath(vein, stripe, style = Stroke(width = length * 0.018f, cap = StrokeCap.Round))
            }
        }
        drawLine(stripe, Offset.Zero, Offset(length, 0f), strokeWidth = length * 0.012f)
    }
}

/** Striped tropical leaves with a wavy lower edge, lower on the left than on the right. */
@Composable
fun LeafHeader(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val wave = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            lineTo(w, h * 0.74f)
            cubicTo(w * 0.68f, h * 0.72f, w * 0.40f, h * 1.04f, 0f, h * 0.98f)
            close()
        }
        clipPath(wave) {
            drawRect(Color(0xFF07170E))
            // Repeats across wide screens so leaves keep their size.
            val tile = min(w, 420.dp.toPx())
            for (column in 0 until ceil(w / tile).toInt()) {
                for (leaf in leaves) {
                    withTransform({
                        translate(column * tile + leaf.x * tile, leaf.y * h)
                        rotate(leaf.angle, Offset.Zero)
                    }) {
                        withTransform({ translate(tile * 0.02f, tile * 0.03f) }) {
                            drawPath(leafPath(leaf.length * tile), Color.Black.copy(alpha = 0.35f))
                        }
                        stripedLeaf(leaf.length * tile, leaf.light)
                    }
                }
            }
        }
    }
}

/** The small two-leaf sprig beside a title, growing in from the right edge. */
@Composable
fun LeafSprig(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val joint = Offset(w * 0.78f, h * 0.68f)
        drawLine(Color(0xFF55702C), joint, Offset(w, h * 0.80f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        for ((angle, length, color) in listOf(
            Triple(-118f, h * 0.66f, Color(0xFF4E6F2A)),
            Triple(162f, w * 0.74f, Color(0xFF648134))
        )) {
            withTransform({
                translate(joint.x, joint.y)
                rotate(angle, Offset.Zero)
            }) {
                drawPath(leafPath(length), color)
                drawLine(Color(0xFFB9CC8E), Offset.Zero, Offset(length * 0.85f, 0f), strokeWidth = 1.dp.toPx())
            }
        }
    }
}
