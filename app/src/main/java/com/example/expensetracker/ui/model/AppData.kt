package com.example.expensetracker.ui.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.ShoppingCart
import com.example.expensetracker.ui.theme.CategoryBills
import com.example.expensetracker.ui.theme.CategoryDining
import com.example.expensetracker.ui.theme.CategoryEntertainment
import com.example.expensetracker.ui.theme.CategoryHealth
import com.example.expensetracker.ui.theme.CategorySendMoney
import com.example.expensetracker.ui.theme.CategoryShopping
import com.example.expensetracker.ui.theme.CategoryTravel

/**
 * Category definitions only. All spending starts at zero and is derived from
 * the user's saved transactions; nothing here is seeded sample data.
 */
object AppData {
    val categories = listOf(
        ExpenseCategory(
            id = "cat_1",
            name = "Dining & Food",
            spentAmount = 0.0,
            color = CategoryDining,
            icon = Icons.Default.Fastfood,
            transactionCount = 0
        ),
        ExpenseCategory(
            id = "cat_2",
            name = "Shopping",
            spentAmount = 0.0,
            color = CategoryShopping,
            icon = Icons.Default.ShoppingCart,
            transactionCount = 0
        ),
        ExpenseCategory(
            id = "cat_3",
            name = "Commute & Travel",
            spentAmount = 0.0,
            color = CategoryTravel,
            icon = Icons.Default.DirectionsCar,
            transactionCount = 0
        ),
        ExpenseCategory(
            id = "cat_4",
            name = "Bills & Utilities",
            spentAmount = 0.0,
            color = CategoryBills,
            icon = Icons.AutoMirrored.Filled.ReceiptLong,
            transactionCount = 0
        ),
        ExpenseCategory(
            id = "cat_5",
            name = "Entertainment",
            spentAmount = 0.0,
            color = CategoryEntertainment,
            icon = Icons.Default.Movie,
            transactionCount = 0
        ),
        ExpenseCategory(
            id = "cat_6",
            name = "Wellness",
            spentAmount = 0.0,
            color = CategoryHealth,
            icon = Icons.Default.FitnessCenter,
            transactionCount = 0
        ),
        ExpenseCategory(
            id = "cat_7",
            name = "Send Money",
            spentAmount = 0.0,
            color = CategorySendMoney,
            icon = Icons.AutoMirrored.Filled.Send,
            transactionCount = 0
        )
    )
}
