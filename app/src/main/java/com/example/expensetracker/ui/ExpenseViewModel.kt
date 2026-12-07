package com.example.expensetracker.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.ExpenseRepository
import com.example.expensetracker.data.export.ExcelExportManager
import com.example.expensetracker.ui.components.NavTab
import com.example.expensetracker.ui.model.ExpenseCategory
import com.example.expensetracker.ui.model.TimeRange
import com.example.expensetracker.ui.model.Transaction
import com.example.expensetracker.ui.model.TransactionType
import com.example.expensetracker.ui.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Date
import java.util.Locale

data class ExpenseUiState(
    val transactions: List<Transaction> = emptyList(),
    val filteredTransactions: List<Transaction> = emptyList(),
    val categories: List<ExpenseCategory> = emptyList(),
    val userProfile: UserProfile? = null,
    val selectedTimeRange: TimeRange = TimeRange.WEEKLY,
    val selectedChartType: TransactionType = TransactionType.EXPENSE,
    val selectedTab: NavTab = NavTab.HOME,
    val selectedHistoryCategory: String? = null,
    val totalBalance: Double = 0.0,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val chartPoints: List<Float> = emptyList(),
    val chartLabels: List<String> = emptyList(),
    val dailyAverage: Double = 0.0,
    val isSetupComplete: Boolean = false,
    val isWelcomeShown: Boolean = false,
    val currencySymbol: String = "$",
    val userAvatarId: String = "dog",
    val isDarkTheme: Boolean = true,
    val selectedPalette: String = "dark_artistic",
    val isAddSheetOpen: Boolean = false,
    val isEditProfileOpen: Boolean = false,
    val isEditThemeOpen: Boolean = false,
    val isAboutOpen: Boolean = false,
    val selectedTransactionForDetail: Transaction? = null
)

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ExpenseRepository(application)

    private val _uiState = MutableStateFlow(ExpenseUiState())
    val uiState: StateFlow<ExpenseUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            val setupDone = repository.isSetupComplete()
            val welcomeShown = repository.isWelcomeShown()
            val currency = repository.getCurrencySymbol()
            val avatarId = repository.getUserAvatarId()
            val isDark = repository.isDarkTheme()
            val palette = repository.getSelectedPalette()
            val transactions = repository.getTransactions()
            val categories = repository.getCategories()
            val profile = repository.getUserProfile()

            _uiState.update {
                it.copy(
                    isSetupComplete = setupDone,
                    isWelcomeShown = welcomeShown,
                    currencySymbol = currency,
                    userAvatarId = avatarId,
                    isDarkTheme = isDark,
                    selectedPalette = palette
                )
            }
            updateCalculatedState(transactions, categories, profile)
        }
    }

    fun dismissWelcome() {
        repository.setWelcomeShown(true)
        _uiState.update { it.copy(isWelcomeShown = true) }
    }

    fun resetWelcome() {
        repository.setWelcomeShown(false)
        _uiState.update { it.copy(isWelcomeShown = false) }
    }

    fun completeSetup(
        name: String,
        age: Int,
        job: String,
        balance: Double,
        avatarId: String,
        currency: String,
        palette: String,
        isDark: Boolean
    ) {
        viewModelScope.launch {
            repository.saveSetup(name, age, job, balance, avatarId, currency, palette, isDark)
            loadData()
        }
    }

    fun updateTheme(palette: String, isDark: Boolean) {
        viewModelScope.launch {
            repository.saveTheme(palette, isDark)
            _uiState.update { it.copy(selectedPalette = palette, isDarkTheme = isDark, isEditThemeOpen = false) }
        }
    }

    fun updateProfile(name: String, age: Int, job: String, avatarId: String) {
        viewModelScope.launch {
            repository.saveProfile(name, age, job, avatarId)
            val profile = repository.getUserProfile()
            val streak = calculateStreak(_uiState.value.transactions)
            val updatedProfile = profile.copy(trackingStreakDays = streak)
            _uiState.update { it.copy(userProfile = updatedProfile, userAvatarId = avatarId, isEditProfileOpen = false) }
        }
    }

    fun deleteAllData() {
        viewModelScope.launch {
            repository.deleteAllData()
            loadData()
        }
    }

    fun setEditProfileOpen(isOpen: Boolean) {
        _uiState.update { it.copy(isEditProfileOpen = isOpen) }
    }

    fun setEditThemeOpen(isOpen: Boolean) {
        _uiState.update { it.copy(isEditThemeOpen = isOpen) }
    }

    fun setAboutOpen(isOpen: Boolean) {
        _uiState.update { it.copy(isAboutOpen = isOpen) }
    }

    fun setCategoryFilter(categoryName: String) {
        openHistoryCategory(categoryName)
    }

    fun addTransaction(title: String, amount: Double, type: TransactionType, category: ExpenseCategory) {
        val dateFormat = SimpleDateFormat("MMM dd, h:mm a", Locale.getDefault())
        val dateString = dateFormat.format(Date())

        val newTransaction = Transaction(
            id = "t_${System.currentTimeMillis()}",
            title = title,
            subtitle = category.name,
            amount = amount,
            type = type,
            date = dateString,
            timestamp = System.currentTimeMillis(),
            category = category.name,
            categoryColor = category.color,
            icon = category.icon
        )

        val updatedList = listOf(newTransaction) + _uiState.value.transactions
        repository.saveTransactions(updatedList)
        updateCalculatedState(updatedList, _uiState.value.categories, _uiState.value.userProfile)
        setAddSheetOpen(false)
    }

    fun deleteTransaction(transactionId: String) {
        val updatedList = _uiState.value.transactions.filterNot { it.id == transactionId }
        repository.saveTransactions(updatedList)
        updateCalculatedState(updatedList, _uiState.value.categories, _uiState.value.userProfile)
        dismissTransactionDetail()
    }

    fun exportToExcel(context: Context) {
        val state = _uiState.value
        ExcelExportManager.exportAndShareTransactions(
            context = context,
            transactions = state.transactions,
            totalIncome = state.totalIncome,
            totalExpense = state.totalExpense,
            netBalance = state.totalBalance,
            currencySymbol = state.currencySymbol,
            accountHolder = state.userProfile?.name ?: "Account Holder"
        )
    }

    fun openHistoryCategory(categoryName: String) {
        _uiState.update { it.copy(selectedHistoryCategory = categoryName) }
    }

    fun closeHistoryCategory() {
        _uiState.update { it.copy(selectedHistoryCategory = null) }
    }

    fun setTimeRange(timeRange: TimeRange) {
        val (points, labels) = buildChartData(_uiState.value.transactions, timeRange, _uiState.value.selectedChartType)
        _uiState.update {
            it.copy(
                selectedTimeRange = timeRange,
                chartPoints = points,
                chartLabels = labels
            )
        }
    }

    fun setChartType(type: TransactionType) {
        val (points, labels) = buildChartData(_uiState.value.transactions, _uiState.value.selectedTimeRange, type)
        _uiState.update {
            it.copy(
                selectedChartType = type,
                chartPoints = points,
                chartLabels = labels
            )
        }
    }

    fun setSelectedTab(tab: NavTab) {
        _uiState.update { it.copy(selectedTab = tab, selectedHistoryCategory = null) }
    }

    fun selectTransactionForDetail(transaction: Transaction?) {
        _uiState.update { it.copy(selectedTransactionForDetail = transaction) }
    }

    fun dismissTransactionDetail() {
        _uiState.update { it.copy(selectedTransactionForDetail = null) }
    }

    fun setAddSheetOpen(isOpen: Boolean) {
        _uiState.update { it.copy(isAddSheetOpen = isOpen) }
    }

    private fun transactionDate(transaction: Transaction): LocalDate =
        Instant.ofEpochMilli(transaction.timestamp)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()

    private fun calculateStreak(transactions: List<Transaction>): Int {
        if (transactions.isEmpty()) return 0
        val transactionDates = transactions.map { transactionDate(it) }.toSet()

        val today = LocalDate.now()
        val yesterday = today.minusDays(1)

        // If user didn't track anything today AND didn't track anything yesterday, streak is 0!
        if (!transactionDates.contains(today) && !transactionDates.contains(yesterday)) {
            return 0
        }

        var streak = 0
        var checkDate = if (transactionDates.contains(today)) today else yesterday

        while (transactionDates.contains(checkDate)) {
            streak++
            checkDate = checkDate.minusDays(1)
        }

        return streak
    }

    /**
     * Builds the trend points for either EXPENSE or INCOME transactions across the range.
     * WEEKLY = last 7 days, MONTHLY = last 4 weeks, YEARLY = months of this year.
     */
    private fun buildChartData(
        transactions: List<Transaction>,
        range: TimeRange,
        type: TransactionType
    ): Pair<List<Float>, List<String>> {
        val filteredTxs = transactions.filter { it.type == type }
        val today = LocalDate.now()

        return when (range) {
            TimeRange.WEEKLY -> {
                val labels = mutableListOf<String>()
                val points = mutableListOf<Float>()
                for (daysAgo in 6 downTo 0) {
                    val date = today.minusDays(daysAgo.toLong())
                    labels.add(date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()))
                    points.add(filteredTxs.filter { transactionDate(it) == date }.sumOf { it.amount }.toFloat())
                }
                points to labels
            }

            TimeRange.MONTHLY -> {
                val labels = mutableListOf<String>()
                val points = mutableListOf<Float>()
                for (week in 3 downTo 0) {
                    val start = today.minusDays((week * 7L) + 6)
                    val end = today.minusDays(week * 7L)
                    points.add(filteredTxs.filter { transactionDate(it) in start..end }.sumOf { it.amount }.toFloat())
                    labels.add("W${4 - week}")
                }
                points to labels
            }

            TimeRange.YEARLY -> {
                val year = today.year
                val labels = (1..12).map { it.toString() }
                val points = (1..12).map { month ->
                    filteredTxs
                        .filter { transactionDate(it).year == year && transactionDate(it).monthValue == month }
                        .sumOf { it.amount }
                        .toFloat()
                }
                points to labels
            }
        }
    }

    private fun updateCalculatedState(
        transactions: List<Transaction>,
        categories: List<ExpenseCategory>,
        profile: UserProfile?
    ) {
        val totalIncome = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val totalExpense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        val baseWealth = repository.getBaseWealth()
        val totalBalance = baseWealth + totalIncome - totalExpense

        val updatedCategories = categories.map { category ->
            val spentForCat = transactions
                .filter { it.type == TransactionType.EXPENSE && it.category == category.name }
                .sumOf { it.amount }
            val count = transactions.count { it.category == category.name }
            category.copy(
                spentAmount = spentForCat,
                transactionCount = count.coerceAtLeast(category.transactionCount)
            )
        }

        val firstDate = transactions.minOfOrNull { transactionDate(it) }
        val trackedDays = if (firstDate != null) {
            maxOf(1L, ChronoUnit.DAYS.between(firstDate, LocalDate.now()) + 1)
        } else 1L
        val dailyAvg = totalExpense / trackedDays

        val streak = calculateStreak(transactions)
        val updatedProfile = profile?.copy(trackingStreakDays = streak)

        val (chartPoints, chartLabels) = buildChartData(transactions, _uiState.value.selectedTimeRange, _uiState.value.selectedChartType)

        _uiState.update {
            it.copy(
                transactions = transactions,
                filteredTransactions = transactions,
                categories = updatedCategories,
                userProfile = updatedProfile,
                totalBalance = totalBalance,
                totalIncome = totalIncome,
                totalExpense = totalExpense,
                chartPoints = chartPoints,
                chartLabels = chartLabels,
                dailyAverage = dailyAvg
            )
        }
    }
}
