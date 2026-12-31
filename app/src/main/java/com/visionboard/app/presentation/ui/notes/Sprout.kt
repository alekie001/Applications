package com.visionboard.app.presentation.ui.notes

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.visionboard.app.presentation.ui.theme.BrandGreen
import com.visionboard.app.presentation.ui.theme.GreenDeep
import com.visionboard.app.presentation.ui.theme.InkOnLight
import com.visionboard.app.presentation.ui.theme.White

/** The app's own little helper: a seed with two leaves, peeking over the search bar. */
@Composable
fun Sprout(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        fun leaf(tipX: Float, tipY: Float) = Path().apply {
            moveTo(w * 0.5f, h * 0.36f)
            quadraticBezierTo(w * 0.5f, h * tipY, w * tipX, h * tipY)
            quadraticBezierTo(w * tipX, h * 0.36f, w * 0.5f, h * 0.36f)
            close()
        }
        drawPath(leaf(0.2f, 0.04f), GreenDeep)
        drawPath(leaf(0.82f, 0.0f), BrandGreen)
        drawOval(BrandGreen, topLeft = Offset(w * 0.18f, h * 0.3f), size = Size(w * 0.64f, h * 0.9f))
        for (x in listOf(0.39f, 0.61f)) {
            drawCircle(White, radius = w * 0.095f, center = Offset(w * x, h * 0.6f))
            drawCircle(InkOnLight, radius = w * 0.045f, center = Offset(w * x, h * 0.62f))
        }
        drawArc(
            color = White, startAngle = 20f, sweepAngle = 140f, useCenter = false,
            topLeft = Offset(w * 0.42f, h * 0.66f), size = Size(w * 0.16f, h * 0.16f),
            style = Stroke(width = w * 0.035f, cap = StrokeCap.Round)
        )
    }
}
