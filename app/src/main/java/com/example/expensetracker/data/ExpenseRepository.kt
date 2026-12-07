package com.example.expensetracker.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.expensetracker.ui.model.ExpenseCategory
import com.example.expensetracker.ui.model.AppData
import com.example.expensetracker.ui.model.Transaction
import com.example.expensetracker.ui.model.TransactionType
import com.example.expensetracker.ui.model.UserProfile
import com.example.expensetracker.ui.theme.CategoryBills
import com.example.expensetracker.ui.theme.CategoryDining
import com.example.expensetracker.ui.theme.CategoryEntertainment
import com.example.expensetracker.ui.theme.CategoryHealth
import com.example.expensetracker.ui.theme.CategorySendMoney
import com.example.expensetracker.ui.theme.CategoryShopping
import com.example.expensetracker.ui.theme.CategoryTravel
import com.example.expensetracker.ui.theme.EmeraldMint
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ExpenseRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("expense_tracker_prefs", Context.MODE_PRIVATE)

    fun isSetupComplete(): Boolean {
        return prefs.getBoolean("key_setup_complete", false)
    }

    fun isWelcomeShown(): Boolean {
        return prefs.getBoolean("key_welcome_shown", false)
    }

    fun setWelcomeShown(shown: Boolean) {
        prefs.edit().putBoolean("key_welcome_shown", shown).apply()
    }

    fun deleteAllData() {
        prefs.edit().clear().apply()
    }

    fun saveSetup(
        name: String,
        age: Int,
        job: String,
        balance: Double,
        avatarId: String,
        currency: String,
        palette: String,
        isDark: Boolean
    ) {
        val jsonArray = JSONArray()
        if (balance > 0.0) {
            val initialObj = JSONObject().apply {
                put("id", "t_initial_${System.currentTimeMillis()}")
                put("title", "Initial Deposit")
                put("subtitle", "Income")
                put("amount", balance)
                put("type", TransactionType.INCOME.name)
                put("date", SimpleDateFormat("MMM dd, h:mm a", Locale.getDefault()).format(Date()))
                put("timestamp", System.currentTimeMillis())
                put("category", "Income")
            }
            jsonArray.put(initialObj)
        }

        prefs.edit()
            .putBoolean("key_setup_complete", true)
            .putString("key_user_name", name)
            .putInt("key_user_age", age)
            .putString("key_user_job", job)
            .putFloat("key_base_wealth", 0f)
            .putString("key_user_avatar", avatarId)
            .putString("key_currency", currency)
            .putString("key_user_palette", palette)
            .putBoolean("key_is_dark", isDark)
            .putString("key_transactions", jsonArray.toString())
            .apply()
    }

    fun saveTheme(palette: String, isDark: Boolean) {
        prefs.edit()
            .putString("key_user_palette", palette)
            .putBoolean("key_is_dark", isDark)
            .apply()
    }

    fun saveProfile(name: String, age: Int, job: String, avatarId: String) {
        prefs.edit()
            .putString("key_user_name", name)
            .putInt("key_user_age", age)
            .putString("key_user_job", job)
            .putString("key_user_avatar", avatarId)
            .apply()
    }

    fun getBaseWealth(): Double {
        return prefs.getFloat("key_base_wealth", 0f).toDouble()
    }

    fun getCurrencySymbol(): String {
        return prefs.getString("key_currency", "$") ?: "$"
    }

    fun getUserAvatarId(): String {
        return prefs.getString("key_user_avatar", "dog") ?: "dog"
    }

    fun getSelectedPalette(): String {
        return prefs.getString("key_user_palette", "dark_artistic") ?: "dark_artistic"
    }

    fun isDarkTheme(): Boolean {
        return prefs.getBoolean("key_is_dark", true)
    }

    fun getTransactions(): List<Transaction> {
        val jsonString = prefs.getString("key_transactions", null)
        if (jsonString.isNullOrEmpty()) {
            return emptyList()
        }

        return try {
            val jsonArray = JSONArray(jsonString)
            val list = mutableListOf<Transaction>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val typeStr = obj.optString("type", "EXPENSE")
                val type = try { TransactionType.valueOf(typeStr) } catch (e: Exception) { TransactionType.EXPENSE }
                val catName = obj.optString("category", "Shopping")
                val meta = getCategoryMeta(catName)

                list.add(
                    Transaction(
                        id = obj.optString("id", "t_$i"),
                        title = obj.optString("title", "Transaction"),
                        subtitle = obj.optString("subtitle", catName),
                        amount = obj.optDouble("amount", 0.0),
                        type = type,
                        date = obj.optString("date", "Today"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        category = catName,
                        categoryColor = meta.first,
                        icon = meta.second
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveTransactions(transactions: List<Transaction>) {
        val jsonArray = JSONArray()
        transactions.forEach { t ->
            val obj = JSONObject().apply {
                put("id", t.id)
                put("title", t.title)
                put("subtitle", t.subtitle)
                put("amount", t.amount)
                put("type", t.type.name)
                put("date", t.date)
                put("timestamp", t.timestamp)
                put("category", t.category)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString("key_transactions", jsonArray.toString()).apply()
    }

    fun getCategories(): List<ExpenseCategory> {
        return AppData.categories.map {
            it.copy(spentAmount = 0.0, transactionCount = 0)
        }
    }

    fun getUserProfile(): UserProfile {
        val name = prefs.getString("key_user_name", "") ?: ""
        val job = prefs.getString("key_user_job", "") ?: ""
        val age = prefs.getInt("key_user_age", 0)
        val initials = if (name.length >= 2) name.take(2).uppercase() else "--"

        return UserProfile(
            name = name,
            email = "Age $age • $job",
            avatarInitials = initials,
            totalSaved = 0.0,
            trackingStreakDays = 0,
            bio = job
        )
    }

    private fun getCategoryMeta(categoryName: String): Pair<Color, ImageVector> {
        return when (categoryName) {
            "Income" -> Pair(EmeraldMint, Icons.Default.Work)
            "Shopping" -> Pair(CategoryShopping, Icons.Default.ShoppingCart)
            "Commute & Travel" -> Pair(CategoryTravel, Icons.Default.DirectionsCar)
            "Bills & Utilities" -> Pair(CategoryBills, Icons.AutoMirrored.Filled.ReceiptLong)
            "Entertainment" -> Pair(CategoryEntertainment, Icons.Default.Movie)
            "Wellness" -> Pair(CategoryHealth, Icons.Default.FitnessCenter)
            "Send Money" -> Pair(CategorySendMoney, Icons.AutoMirrored.Filled.Send)
            else -> Pair(CategoryDining, Icons.Default.Fastfood)
        }
    }
}
