package com.example.expensetracker.ui.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class TransactionType {
    EXPENSE, INCOME
}

enum class TimeRange(val label: String) {
    WEEKLY("This Week"),
    MONTHLY("This Month"),
    YEARLY("This Year")
}

data class Transaction(
    val id: String,
    val title: String,
    val subtitle: String,
    val amount: Double,
    val type: TransactionType,
    val date: String,
    val timestamp: Long = System.currentTimeMillis(),
    val category: String,
    val categoryColor: Color,
    val icon: ImageVector
)

data class ExpenseCategory(
    val id: String,
    val name: String,
    val spentAmount: Double,
    val color: Color,
    val icon: ImageVector,
    val transactionCount: Int
)

data class UserProfile(
    val name: String,
    val email: String,
    val avatarInitials: String,
    val totalSaved: Double,
    val trackingStreakDays: Int,
    val bio: String
)
