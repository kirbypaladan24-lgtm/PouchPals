package com.example.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.expensetracker.ui.ExpenseUiState
import com.example.expensetracker.ui.ExpenseViewModel
import com.example.expensetracker.ui.components.AddExpenseSheet
import com.example.expensetracker.ui.components.ArtisticBottomBar
import com.example.expensetracker.ui.components.EditProfileSheet
import com.example.expensetracker.ui.components.EditThemeSheet
import com.example.expensetracker.ui.components.NavTab
import com.example.expensetracker.ui.components.TransactionDetailDialog
import com.example.expensetracker.ui.model.ExpenseCategory
import com.example.expensetracker.ui.model.TimeRange
import com.example.expensetracker.ui.model.Transaction
import com.example.expensetracker.ui.model.TransactionType
import com.example.expensetracker.ui.screens.AboutScreen
import com.example.expensetracker.ui.screens.AnalyticsScreen
import com.example.expensetracker.ui.screens.CategoryHistoryScreen
import com.example.expensetracker.ui.screens.FilteredHistoryScreen
import com.example.expensetracker.ui.screens.HistoryScreen
import com.example.expensetracker.ui.screens.HomeScreen
import com.example.expensetracker.ui.screens.ProfileScreen
import com.example.expensetracker.ui.screens.SetupWizardScreen
import com.example.expensetracker.ui.screens.WelcomeLandingScreen
import com.example.expensetracker.ui.theme.ExpenseTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ExpenseViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsState()

            ExpenseTrackerTheme(
                darkTheme = uiState.isDarkTheme,
                paletteId = uiState.selectedPalette
            ) {
                ExpenseTrackerApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun ExpenseTrackerApp(
    viewModel: ExpenseViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
    ) {
        if (!uiState.isWelcomeShown) {
            WelcomeLandingScreen(
                onNextClick = { viewModel.dismissWelcome() }
            )
        } else if (!uiState.isSetupComplete) {
            SetupWizardScreen(
                onBackToWelcome = { viewModel.resetWelcome() },
                onLiveThemeChange = { paletteId, isDark ->
                    viewModel.updateTheme(paletteId, isDark)
                },
                onCompleteSetup = { name, age, job, balance, avatarId, currency, palette, isDark ->
                    viewModel.completeSetup(name, age, job, balance, avatarId, currency, palette, isDark)
                }
            )
        } else {
            ExpenseTrackerAppContent(
                uiState = uiState,
                onTabSelected = { viewModel.setSelectedTab(it) },
                onTimeRangeSelected = { viewModel.setTimeRange(it) },
                onChartTypeSelected = { viewModel.setChartType(it) },
                onTransactionClick = { viewModel.selectTransactionForDetail(it) },
                onCategoryClick = { viewModel.setCategoryFilter(it.name) },
                onDeleteTransaction = { viewModel.deleteTransaction(it) },
                onDismissDetail = { viewModel.dismissTransactionDetail() },
                onAddSheetToggle = { viewModel.setAddSheetOpen(it) },
                onOpenHistoryCategory = { viewModel.openHistoryCategory(it) },
                onCloseHistoryCategory = { viewModel.closeHistoryCategory() },
                onSaveTransaction = { title, amount, type, category ->
                    viewModel.addTransaction(title, amount, type, category)
                },
                onEditProfileClick = { viewModel.setEditProfileOpen(true) },
                onEditProfileDismiss = { viewModel.setEditProfileOpen(false) },
                onSaveProfile = { name, age, job, avatarId ->
                    viewModel.updateProfile(name, age, job, avatarId)
                },
                onEditThemeClick = { viewModel.setEditThemeOpen(true) },
                onEditThemeDismiss = { viewModel.setEditThemeOpen(false) },
                onChangeTheme = { palette, isDark ->
                    viewModel.updateTheme(palette, isDark)
                },
                onAboutClick = { viewModel.setAboutOpen(true) },
                onCloseAbout = { viewModel.setAboutOpen(false) },
                onDeleteAllData = { viewModel.deleteAllData() },
                onExportExcel = { viewModel.exportToExcel(context) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseTrackerAppContent(
    uiState: ExpenseUiState,
    onTabSelected: (NavTab) -> Unit,
    onTimeRangeSelected: (TimeRange) -> Unit,
    onChartTypeSelected: (TransactionType) -> Unit,
    onTransactionClick: (Transaction) -> Unit,
    onCategoryClick: (ExpenseCategory) -> Unit,
    onDeleteTransaction: (String) -> Unit,
    onDismissDetail: () -> Unit,
    onAddSheetToggle: (Boolean) -> Unit,
    onOpenHistoryCategory: (String) -> Unit,
    onCloseHistoryCategory: () -> Unit,
    onSaveTransaction: (String, Double, TransactionType, ExpenseCategory) -> Unit,
    onEditProfileClick: () -> Unit,
    onEditProfileDismiss: () -> Unit,
    onSaveProfile: (String, Int, String, String) -> Unit,
    onEditThemeClick: () -> Unit,
    onEditThemeDismiss: () -> Unit,
    onChangeTheme: (String, Boolean) -> Unit,
    onAboutClick: () -> Unit,
    onCloseAbout: () -> Unit,
    onDeleteAllData: () -> Unit,
    onExportExcel: () -> Unit
) {
    val expenseSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val profileSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val themeSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            ArtisticBottomBar(
                selectedTab = uiState.selectedTab,
                onTabSelected = onTabSelected,
                onAddClick = { onAddSheetToggle(true) }
            )
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = uiState.selectedTab,
            transitionSpec = {
                (fadeIn(animationSpec = tween(300)) + slideInHorizontally(animationSpec = tween(300), initialOffsetX = { it / 6 }))
                    .togetherWith(fadeOut(animationSpec = tween(200)) + slideOutHorizontally(animationSpec = tween(200), targetOffsetX = { -it / 6 }))
            },
            label = "TabTransition",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { tab ->
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                when (tab) {
                    NavTab.HOME -> HomeScreen(
                        userName = uiState.userProfile?.name.orEmpty(),
                        userAvatarId = uiState.userAvatarId,
                        currencySymbol = uiState.currencySymbol,
                        totalBalance = uiState.totalBalance,
                        totalIncome = uiState.totalIncome,
                        totalExpense = uiState.totalExpense,
                        selectedTimeRange = uiState.selectedTimeRange,
                        onTimeRangeSelected = onTimeRangeSelected,
                        chartPoints = uiState.chartPoints,
                        chartLabels = uiState.chartLabels,
                        selectedChartType = uiState.selectedChartType,
                        onChartTypeSelected = onChartTypeSelected,
                        categoriesList = uiState.categories,
                        onCategoryClick = onCategoryClick
                    )
                    NavTab.ANALYTICS -> AnalyticsScreen(
                        categories = uiState.categories,
                        dailyAverage = uiState.dailyAverage,
                        currencySymbol = uiState.currencySymbol
                    )
                    NavTab.HISTORY -> {
                        val selectedHistory = uiState.selectedHistoryCategory
                        if (selectedHistory == "__ALL__" || selectedHistory == "__INCOME__") {
                            FilteredHistoryScreen(
                                filterType = selectedHistory,
                                transactions = uiState.transactions,
                                currencySymbol = uiState.currencySymbol,
                                onBack = onCloseHistoryCategory,
                                onTransactionClick = onTransactionClick
                            )
                        } else {
                            val historyCategory = uiState.categories
                                .firstOrNull { it.name == selectedHistory }
                            if (historyCategory != null) {
                                CategoryHistoryScreen(
                                    category = historyCategory,
                                    transactions = uiState.transactions.filter {
                                        it.category == historyCategory.name && it.type == TransactionType.EXPENSE
                                    },
                                    currencySymbol = uiState.currencySymbol,
                                    onBack = onCloseHistoryCategory,
                                    onTransactionClick = onTransactionClick
                                )
                            } else {
                                HistoryScreen(
                                    categories = uiState.categories,
                                    transactions = uiState.filteredTransactions,
                                    currencySymbol = uiState.currencySymbol,
                                    totalExpense = uiState.totalExpense,
                                    onCategorySelected = onOpenHistoryCategory
                                )
                            }
                        }
                    }
                    NavTab.PROFILE -> ProfileScreen(
                        userProfile = uiState.userProfile,
                        userAvatarId = uiState.userAvatarId,
                        currentPaletteName = uiState.selectedPalette,
                        totalSaved = uiState.totalIncome - uiState.totalExpense,
                        currencySymbol = uiState.currencySymbol,
                        onEditProfileClick = onEditProfileClick,
                        onEditThemeClick = onEditThemeClick,
                        onAboutClick = onAboutClick,
                        onDeleteAllData = onDeleteAllData,
                        onExportExcel = onExportExcel
                    )
                }
            }
        }

        // Transaction Detail Popup Dialog
        uiState.selectedTransactionForDetail?.let { transaction ->
            TransactionDetailDialog(
                transaction = transaction,
                currencySymbol = uiState.currencySymbol,
                onDismiss = onDismissDetail,
                onDelete = onDeleteTransaction
            )
        }

        // Artistic Add Expense Bottom Sheet
        if (uiState.isAddSheetOpen) {
            AddExpenseSheet(
                sheetState = expenseSheetState,
                currencySymbol = uiState.currencySymbol,
                onDismiss = { onAddSheetToggle(false) },
                onSaveTransaction = onSaveTransaction
            )
        }

        // Edit Profile Bottom Sheet
        if (uiState.isEditProfileOpen) {
            EditProfileSheet(
                sheetState = profileSheetState,
                currentProfile = uiState.userProfile,
                currentAvatarId = uiState.userAvatarId,
                onDismiss = onEditProfileDismiss,
                onSaveProfile = onSaveProfile
            )
        }

        // Edit Theme Bottom Sheet
        if (uiState.isEditThemeOpen) {
            EditThemeSheet(
                sheetState = themeSheetState,
                currentPaletteId = uiState.selectedPalette,
                onDismiss = onEditThemeDismiss,
                onChangeTheme = onChangeTheme
            )
        }

        // About Screen Overlay
        if (uiState.isAboutOpen) {
            AboutScreen(onBack = onCloseAbout)
        }
    }
}
