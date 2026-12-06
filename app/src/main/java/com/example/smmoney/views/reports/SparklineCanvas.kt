package com.example.smmoney.views.reports

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun SparklineCanvas(
    values: List<Double>,
    lineColor: Color,
    modifier: Modifier = Modifier,
    fillColor: Color = lineColor.copy(alpha = 0.12f)
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        if (values.size < 2) return@Canvas

        val maxVal = values.maxOrNull() ?: 1.0
        val minVal = values.minOrNull() ?: 0.0
        val range = if (maxVal - minVal == 0.0) 1.0 else maxVal - minVal

        val w = size.width
        val h = size.height
        val stepX = w / (values.size - 1)
        val paddingY = 4.dp.toPx()
        val usableH = h - (paddingY * 2)

        val points = values.mapIndexed { index, v ->
            val x = index * stepX
            val normalizedY = ((v - minVal) / range).toFloat()
            val y = (h - paddingY) - (normalizedY * usableH)
            Offset(x, y)
        }

        val strokePath = Path().apply {
            moveTo(points[0].x, points[0].y)
            for (i in 1 until points.size) {
                lineTo(points[i].x, points[i].y)
            }
        }

        val fillPath = Path().apply {
            moveTo(points[0].x, points[0].y)
            for (i in 1 until points.size) {
                lineTo(points[i].x, points[i].y)
            }
            lineTo(points.last().x, h)
            lineTo(points.first().x, h)
            close()
        }

        drawPath(
            path = fillPath,
            color = fillColor
        )

        drawPath(
            path = strokePath,
            color = lineColor,
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Draw dot at the last point
        val lastPoint = points.last()
        drawCircle(
            color = lineColor,
            radius = 3.dp.toPx(),
            center = lastPoint
        )
    }
}
