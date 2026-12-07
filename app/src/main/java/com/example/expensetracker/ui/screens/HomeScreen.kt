package com.example.expensetracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalTime
import com.example.expensetracker.ui.components.AnimalAvatar
import com.example.expensetracker.ui.components.CategoryBreakdownSection
import com.example.expensetracker.ui.components.HeroBalanceCard
import com.example.expensetracker.ui.components.SpendingChartCard
import com.example.expensetracker.ui.model.ExpenseCategory
import com.example.expensetracker.ui.model.TimeRange
import com.example.expensetracker.ui.model.TransactionType

@Composable
fun HomeScreen(
    userName: String,
    userAvatarId: String,
    currencySymbol: String,
    totalBalance: Double,
    totalIncome: Double,
    totalExpense: Double,
    selectedTimeRange: TimeRange,
    onTimeRangeSelected: (TimeRange) -> Unit,
    chartPoints: List<Float>,
    chartLabels: List<String>,
    selectedChartType: TransactionType = TransactionType.EXPENSE,
    onChartTypeSelected: (TransactionType) -> Unit = {},
    categoriesList: List<ExpenseCategory>,
    onCategoryClick: (ExpenseCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 100.dp)
    ) {
        // User Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Animal Avatar
                AnimalAvatar(avatarId = userAvatarId, size = 46.dp)

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = greetingForHour(LocalTime.now().hour),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = userName,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Hero Balance Card
        HeroBalanceCard(
            totalBalance = totalBalance,
            monthlyIncome = totalIncome,
            monthlyExpense = totalExpense,
            currencySymbol = currencySymbol,
            selectedTimeRange = selectedTimeRange,
            onTimeRangeSelected = onTimeRangeSelected
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Spending / Income Trend Chart Canvas Card
        SpendingChartCard(
            points = chartPoints,
            days = chartLabels,
            currencySymbol = currencySymbol,
            rangeLabel = selectedTimeRange.label,
            selectedType = selectedChartType,
            onTypeSelected = onChartTypeSelected
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Category Breakdown Section
        CategoryBreakdownSection(
            categories = categoriesList,
            currencySymbol = currencySymbol,
            onCategoryClick = onCategoryClick
        )

    }
}

private fun greetingForHour(hour: Int): String = when (hour) {
    in 5..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    in 17..21 -> "Good evening"
    else -> "Good night"
}
