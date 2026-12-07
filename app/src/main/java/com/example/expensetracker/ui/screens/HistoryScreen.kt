package com.example.expensetracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Canvas
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetracker.ui.model.ExpenseCategory
import com.example.expensetracker.ui.model.Transaction
import com.example.expensetracker.ui.model.TransactionType
import com.example.expensetracker.ui.theme.EmeraldMint
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun HistoryScreen(
    categories: List<ExpenseCategory>,
    transactions: List<Transaction>,
    currencySymbol: String,
    totalExpense: Double,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val sortedCategories = categories.sortedByDescending { it.spentAmount }
    val topCategory = sortedCategories.firstOrNull()
    val topAmount = topCategory?.spentAmount ?: 0.0
    val hasSpending = topAmount > 0.0

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 100.dp)
    ) {
        Text(
            text = "History",
            style = MaterialTheme.typography.displayMedium.copy(fontSize = 24.sp),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Review and filter every transaction",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Most-spent category highlight
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                    RoundedCornerShape(24.dp)
                )
                .padding(20.dp)
        ) {
            if (topCategory != null && hasSpending) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(topCategory.color.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = topCategory.icon,
                                contentDescription = topCategory.name,
                                tint = topCategory.color,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Top spending category",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = topCategory.name,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "$currencySymbol${String.format("%,.2f", topAmount)}",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = topCategory.color
                            )
                            Text(
                                text = "${(topAmount / totalExpense.coerceAtLeast(1.0) * 100).toInt()}% of total expenses" +
                                        " • ${topCategory.transactionCount} transactions",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = "Most spent",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = topCategory.color
                        )
                    }
                }
            } else {
                Text(
                    text = "No expenses recorded yet. Add a transaction to see your top category.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Per-category trend cards with mini line charts
        Text(
            text = "By Category",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Tap a category to open its expense history",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // All Transactions card
            val allPoints = allTransactionsTrend(transactions)
            val allIncome = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
            val allExpense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            HistoryTrendCard(
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                iconColor = MaterialTheme.colorScheme.primary,
                title = "All Transactions",
                subtitle = "${transactions.size} transactions",
                amount = allExpense,
                currencySymbol = currencySymbol,
                trendPoints = allPoints,
                badge = null,
                onClick = { onCategorySelected("__ALL__") }
            )

            // Income card
            val incomeTransactions = transactions.filter { it.type == TransactionType.INCOME }
            val incomePoints = incomeTrend(transactions)
            HistoryTrendCard(
                icon = Icons.Default.Work,
                iconColor = EmeraldMint,
                title = "Income",
                subtitle = "${incomeTransactions.size} transactions",
                amount = allIncome,
                currencySymbol = currencySymbol,
                trendPoints = incomePoints,
                badge = null,
                onClick = { onCategorySelected("__INCOME__") }
            )

            sortedCategories.forEach { category ->
                val trendPoints = categoryDailyTrend(transactions, category.name)
                val isMostSpent = category.name == topCategory?.name && hasSpending

                HistoryTrendCard(
                    icon = category.icon,
                    iconColor = category.color,
                    title = category.name,
                    subtitle = "${category.transactionCount} transactions",
                    amount = category.spentAmount,
                    currencySymbol = currencySymbol,
                    trendPoints = trendPoints,
                    badge = if (isMostSpent) "Most spent" else null,
                    highlighted = isMostSpent,
                    onClick = { onCategorySelected(category.name) }
                )
            }
        }

    }
}

/**
 * Unified card used for all History entries: All, Income, and each category.
 * Shows a mini line-chart diagram of the last 7 days of activity.
 */
@Composable
fun HistoryTrendCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    title: String,
    subtitle: String,
    amount: Double,
    currencySymbol: String,
    trendPoints: List<Float>,
    badge: String? = null,
    highlighted: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                1.dp,
                if (highlighted) iconColor.copy(alpha = 0.5f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                RoundedCornerShape(24.dp)
            )
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(iconColor.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = iconColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$currencySymbol${String.format("%,.2f", amount)}",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 20.sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (badge != null) {
                        Text(
                            text = badge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = iconColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            MiniSparklineChart(
                points = trendPoints,
                lineColor = iconColor,
                modifier = Modifier.fillMaxWidth().height(70.dp)
            )
        }
    }
}

/**
 * Draws a smooth mini sparkline chart.
 */
@Composable
fun MiniSparklineChart(
    points: List<Float>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
    ) {
        if (points.size < 2) return@Canvas

        val maxVal = points.maxOrNull()?.coerceAtLeast(1f) ?: 1f
        val width = size.width
        val height = size.height
        val stepX = width / (points.size - 1).coerceAtLeast(1)

        val strokePath = Path()
        val coordinates = points.mapIndexed { i, valPoint ->
            val x = i * stepX
            val normalizedY = (valPoint / maxVal)
            val y = height - (normalizedY * (height - 10.dp.toPx())) - 5.dp.toPx()
            Pair(x, y)
        }

        if (coordinates.isNotEmpty()) {
            strokePath.moveTo(coordinates[0].first, coordinates[0].second)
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
            }
        }

        drawPath(
            path = strokePath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    lineColor.copy(alpha = 0.3f),
                    lineColor,
                    lineColor.copy(alpha = 0.3f)
                )
            ),
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )

        // Draw dots at each point
        coordinates.forEachIndexed { index, coord ->
            val isLast = index == coordinates.lastIndex
            drawCircle(
                color = if (isLast) lineColor else lineColor.copy(alpha = 0.15f),
                radius = if (isLast) 5.dp.toPx() else 3.dp.toPx(),
                center = Offset(coord.first, coord.second)
            )
        }
    }
}

private fun allTransactionsTrend(
    transactions: List<Transaction>,
    days: Int = 7
): List<Float> {
    val today = LocalDate.now()
    return (days - 1 downTo 0).map { daysAgo ->
        val date = today.minusDays(daysAgo.toLong())
        transactions
            .filter { transactionDate(it) == date }
            .sumOf { it.amount }
            .toFloat()
    }
}

private fun incomeTrend(
    transactions: List<Transaction>,
    days: Int = 7
): List<Float> {
    val today = LocalDate.now()
    return (days - 1 downTo 0).map { daysAgo ->
        val date = today.minusDays(daysAgo.toLong())
        transactions
            .filter {
                it.type == TransactionType.INCOME && transactionDate(it) == date
            }
            .sumOf { it.amount }
            .toFloat()
    }
}

private fun categoryDailyTrend(
    transactions: List<Transaction>,
    categoryName: String,
    days: Int = 7
): List<Float> {
    val today = LocalDate.now()
    return (days - 1 downTo 0).map { daysAgo ->
        val date = today.minusDays(daysAgo.toLong())
        transactions
            .filter {
                it.category == categoryName &&
                        it.type == TransactionType.EXPENSE &&
                        transactionDate(it) == date
            }
            .sumOf { it.amount }
            .toFloat()
    }
}

private fun transactionDate(transaction: Transaction): LocalDate =
    Instant.ofEpochMilli(transaction.timestamp)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
