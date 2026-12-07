package com.example.expensetracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetracker.ui.model.TransactionType
import kotlin.math.roundToInt

@Composable
fun SpendingChartCard(
    points: List<Float>,
    days: List<String>,
    currencySymbol: String = "$",
    rangeLabel: String = "This Week",
    selectedType: TransactionType = TransactionType.EXPENSE,
    onTypeSelected: (TransactionType) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedPointIndex by remember(points.size) {
        mutableIntStateOf(points.lastIndex.coerceAtLeast(0))
    }
    val maxVal = points.maxOrNull()?.coerceAtLeast(1f) ?: 1f
    val selectedVal = points.getOrElse(selectedPointIndex) { 0f }
    val selectedDay = days.getOrElse(selectedPointIndex) { "" }

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val chartColor = if (selectedType == TransactionType.EXPENSE) primaryColor else secondaryColor

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(20.dp)
    ) {
        Column {
            // Chart Header: Title, Type Switcher & Selected Day Amount Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (selectedType == TransactionType.EXPENSE) "Spending Trend" else "Income Trend",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = rangeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Type Switcher Pill (Spent vs Income)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(2.dp)
                    ) {
                        listOf(TransactionType.EXPENSE to "Spent", TransactionType.INCOME to "Income").forEach { (type, label) ->
                            val isSelected = selectedType == type
                            val activeBg = if (type == TransactionType.EXPENSE) primaryColor else secondaryColor
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isSelected) activeBg else Color.Transparent)
                                    .clickable { onTypeSelected(type) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Selected Day Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(chartColor.copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (points.isEmpty()) {
                                "No data"
                            } else {
                                "$selectedDay: $currencySymbol${selectedVal.toInt()}"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = chartColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Artistic Curve Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .pointerInput(points.size) {
                            detectTapGestures { offset ->
                                if (points.isEmpty()) return@detectTapGestures
                                val step = size.width / points.size.toFloat()
                                selectedPointIndex = (offset.x / step)
                                    .roundToInt()
                                    .coerceIn(0, points.lastIndex)
                            }
                        }
                ) {
                    if (points.isEmpty()) return@Canvas

                    val width = size.width
                    val height = size.height
                    val stepX = width / points.size.toFloat()

                    val strokePath = Path()
                    val fillPath = Path()

                    val coordinates = points.mapIndexed { i, valPoint ->
                        val x = (i + 0.5f) * stepX
                        val normalizedY = (valPoint / maxVal)
                        val y = height - (normalizedY * (height - 30.dp.toPx())) - 15.dp.toPx()
                        Pair(x, y)
                    }

                    if (coordinates.isNotEmpty()) {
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
                    }

                    // Draw Gradient Fill using Theme chartColor
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                chartColor.copy(alpha = 0.35f),
                                chartColor.copy(alpha = 0.05f),
                                Color.Transparent
                            )
                        )
                    )

                    // Draw Glowing Smooth Line
                    drawPath(
                        path = strokePath,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                chartColor.copy(alpha = 0.7f),
                                chartColor,
                                chartColor
                            )
                        ),
                        style = Stroke(
                            width = 4.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    )

                    // Draw Active Selection Indicator Dot
                    if (selectedPointIndex in coordinates.indices) {
                        val activeCoord = coordinates[selectedPointIndex]
                        drawCircle(
                            color = chartColor.copy(alpha = 0.3f),
                            radius = 12.dp.toPx(),
                            center = Offset(activeCoord.first, activeCoord.second)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 6.dp.toPx(),
                            center = Offset(activeCoord.first, activeCoord.second)
                        )
                        drawCircle(
                            color = chartColor,
                            radius = 4.dp.toPx(),
                            center = Offset(activeCoord.first, activeCoord.second)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Day Selectors Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                days.forEachIndexed { index, day ->
                    val isSelected = index == selectedPointIndex
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { selectedPointIndex = index }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = day,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) chartColor else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isSelected) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(chartColor)
                            )
                        }
                    }
                }
            }
        }
    }
}
