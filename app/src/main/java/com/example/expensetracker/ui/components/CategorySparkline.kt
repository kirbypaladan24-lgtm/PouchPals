package com.example.expensetracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.expensetracker.ui.model.Transaction

@Composable
fun CategorySparkline(
    transactions: List<Transaction>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val sortedTxs = transactions.sortedBy { it.timestamp }
    val points: List<Float> = when {
        sortedTxs.isEmpty() -> listOf(0f, 0f, 0f)
        sortedTxs.size == 1 -> listOf(0f, sortedTxs[0].amount.toFloat())
        else -> listOf(0f) + sortedTxs.map { it.amount.toFloat() }
    }

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            val minVal = 0f
            val maxVal = (points.maxOrNull() ?: 100f).coerceAtLeast(1f)

            val stepX = if (points.size > 1) width / (points.size - 1) else width

            val coordinates = points.mapIndexed { i, valPoint ->
                val x = i * stepX
                val normalizedY = (valPoint - minVal) / (maxVal - minVal)
                val y = height - (normalizedY * (height - 12.dp.toPx())) - 6.dp.toPx()
                Pair(x, y)
            }

            if (coordinates.isNotEmpty()) {
                val strokePath = Path()
                val fillPath = Path()

                strokePath.moveTo(coordinates[0].first, coordinates[0].second)
                fillPath.moveTo(coordinates[0].first, height)
                fillPath.lineTo(coordinates[0].first, coordinates[0].second)

                for (i in 0 until coordinates.size - 1) {
                    val p1 = coordinates[i]
                    val p2 = coordinates[i + 1]
                    val controlP1X = p1.first + (p2.first - p1.first) / 2f
                    val controlP1Y = p1.second
                    val controlP2X = p1.first + (p2.first - p1.first) / 2f
                    val controlP2Y = p2.second

                    strokePath.cubicTo(
                        controlP1X, controlP1Y,
                        controlP2X, controlP2Y,
                        p2.first, p2.second
                    )
                    fillPath.cubicTo(
                        controlP1X, controlP1Y,
                        controlP2X, controlP2Y,
                        p2.first, p2.second
                    )
                }

                fillPath.lineTo(coordinates.last().first, height)
                fillPath.close()

                // Draw Area Gradient Fill
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            lineColor.copy(alpha = 0.35f),
                            lineColor.copy(alpha = 0.05f),
                            Color.Transparent
                        )
                    )
                )

                // Draw Smooth Line (No Dots)
                drawPath(
                    path = strokePath,
                    color = lineColor,
                    style = Stroke(
                        width = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                )
            }
        }
    }
}
