package com.tj.expensetracker.navigation

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tj.expensetracker.data.database.AppDatabase
import com.tj.expensetracker.data.entity.TransactionEntity
import com.tj.expensetracker.data.repository.FinancialPlanningRepository
import com.tj.expensetracker.data.repository.TransactionRepository
import com.tj.expensetracker.ui.analytics.AnalyticsScreen
import com.tj.expensetracker.ui.budgets.BudgetsScreen
import com.tj.expensetracker.ui.budgets.RecurringTransactionsScreen
import com.tj.expensetracker.ui.budgets.SavingsGoalsScreen
import com.tj.expensetracker.ui.calendar.FinancialCalendarScreen
import com.tj.expensetracker.ui.importstatement.StatementImportScreen
import com.tj.expensetracker.ui.main.MainScreen
import com.tj.expensetracker.ui.settings.ThemeMode
import com.tj.expensetracker.ui.theme.AppVisualStyle
import com.tj.expensetracker.ui.transaction.AddTransactionScreen
import com.tj.expensetracker.viewmodel.FinancialPlanningViewModel
import com.tj.expensetracker.viewmodel.FinancialPlanningViewModelFactory
import com.tj.expensetracker.viewmodel.TransactionViewModel
import com.tj.expensetracker.viewmodel.TransactionViewModelFactory

sealed class Screen(val route: String) {
    data object Main : Screen("main")
    data object AddTransaction : Screen("add_transaction")
    data object Analytics : Screen("analytics")
    data object Budgets : Screen("budgets")
    data object SavingsGoals : Screen("savings_goals")
    data object Recurring : Screen("recurring")
    data object ImportStatement : Screen("import_statement")
    data object Calendar : Screen("calendar")
}

@Composable
fun AppNavigation(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    visualStyle: AppVisualStyle,
    onVisualStyleChange: (AppVisualStyle) -> Unit
) {
    val navController = rememberNavController()
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var activeMainTab by remember { mutableIntStateOf(0) }

    val context = LocalContext.current
    val application = context.applicationContext as Application

    NavHost(
        navController = navController,
        startDestination = Screen.Main.route
    ) {
        composable(Screen.Main.route) {
            if (editingTransaction != null) {
                val database = AppDatabase.getDatabase(application)
                val repository = TransactionRepository(database.transactionDao(), database.balanceDao())
                val transactionViewModel: TransactionViewModel = viewModel(
                    factory = TransactionViewModelFactory(repository)
                )

                AddTransactionScreen(
                    viewModel = transactionViewModel,
                    transactionToEdit = editingTransaction,
                    visualStyle = visualStyle,
                    onBack = {
                        editingTransaction = null
                    }
                )
            } else {
                MainScreen(
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    visualStyle = visualStyle,
                    onVisualStyleChange = onVisualStyleChange,
                    initialTab = activeMainTab,
                    onTabSelected = { tab -> activeMainTab = tab },
                    onNavigateToAddTransaction = {
                        navController.navigate(Screen.AddTransaction.route)
                    },
                    onEditTransaction = { transaction ->
                        editingTransaction = transaction
                    },
                    onNavigateToBudgets = {
                        activeMainTab = 2
                        navController.navigate(Screen.Budgets.route)
                    },
                    onNavigateToSavingsGoals = {
                        activeMainTab = 2
                        navController.navigate(Screen.SavingsGoals.route)
                    },
                    onNavigateToRecurring = {
                        activeMainTab = 2
                        navController.navigate(Screen.Recurring.route)
                    },
                    onNavigateToImportStatement = {
                        activeMainTab = 2
                        navController.navigate(Screen.ImportStatement.route)
                    },
                    onNavigateToCalendar = {
                        activeMainTab = 2
                        navController.navigate(Screen.Calendar.route)
                    }
                )
            }
        }

        composable(Screen.AddTransaction.route) {
            val database = AppDatabase.getDatabase(application)
            val repository = TransactionRepository(database.transactionDao(), database.balanceDao())
            val transactionViewModel: TransactionViewModel = viewModel(
                factory = TransactionViewModelFactory(repository)
            )

            AddTransactionScreen(
                viewModel = transactionViewModel,
                visualStyle = visualStyle,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Analytics.route) {
            val database = AppDatabase.getDatabase(application)
            val repository = TransactionRepository(database.transactionDao(), database.balanceDao())
            val transactionViewModel: TransactionViewModel = viewModel(
                factory = TransactionViewModelFactory(repository)
            )

            val dailyExpenses by transactionViewModel.dailyExpense.collectAsStateWithLifecycle()
            val analyticsFilter by transactionViewModel.analyticsFilter.collectAsStateWithLifecycle()
            val totalIncome by transactionViewModel.filteredIncome.collectAsStateWithLifecycle()
            val totalExpense by transactionViewModel.filteredExpense.collectAsStateWithLifecycle()
            val categoryExpenses by transactionViewModel.filteredCategoryExpenses.collectAsStateWithLifecycle()
            val transactions by transactionViewModel.transactions.collectAsStateWithLifecycle()

            AnalyticsScreen(
                dailyExpenses = dailyExpenses,
                analyticsFilter = analyticsFilter,
                onFilterChange = { filter -> transactionViewModel.setAnalyticsFilter(filter) },
                onCustomRangeChange = { start, end -> transactionViewModel.setCustomDateRange(start, end) },
                totalIncome = totalIncome,
                totalExpense = totalExpense,
                categoryExpenses = categoryExpenses,
                visualStyle = visualStyle,
                onBack = { navController.popBackStack() },
                transactions = transactions
            )
        }

        composable(Screen.Budgets.route) {
            val database = AppDatabase.getDatabase(application)
            val planningRepo = FinancialPlanningRepository(database)
            val txRepo = TransactionRepository(database.transactionDao(), database.balanceDao())
            val planningViewModel: FinancialPlanningViewModel = viewModel(factory = FinancialPlanningViewModelFactory(planningRepo))
            val txViewModel: TransactionViewModel = viewModel(factory = TransactionViewModelFactory(txRepo))

            val budgets by planningViewModel.budgets.collectAsStateWithLifecycle()
            val transactions by txViewModel.transactions.collectAsStateWithLifecycle()

            BudgetsScreen(
                budgets = budgets,
                transactions = transactions,
                viewModel = planningViewModel,
                visualStyle = visualStyle,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.SavingsGoals.route) {
            val database = AppDatabase.getDatabase(application)
            val planningRepo = FinancialPlanningRepository(database)
            val planningViewModel: FinancialPlanningViewModel = viewModel(factory = FinancialPlanningViewModelFactory(planningRepo))

            val goals by planningViewModel.savingsGoals.collectAsStateWithLifecycle()

            SavingsGoalsScreen(
                goals = goals,
                viewModel = planningViewModel,
                visualStyle = visualStyle,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Recurring.route) {
            val database = AppDatabase.getDatabase(application)
            val planningRepo = FinancialPlanningRepository(database)
            val planningViewModel: FinancialPlanningViewModel = viewModel(factory = FinancialPlanningViewModelFactory(planningRepo))

            val rules by planningViewModel.recurringRules.collectAsStateWithLifecycle()

            RecurringTransactionsScreen(
                rules = rules,
                viewModel = planningViewModel,
                visualStyle = visualStyle,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.ImportStatement.route) {
            val database = AppDatabase.getDatabase(application)
            val txRepo = TransactionRepository(database.transactionDao(), database.balanceDao())
            val txViewModel: TransactionViewModel = viewModel(factory = TransactionViewModelFactory(txRepo))

            val transactions by txViewModel.transactions.collectAsStateWithLifecycle()

            StatementImportScreen(
                viewModel = txViewModel,
                existingTransactions = transactions,
                visualStyle = visualStyle,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Calendar.route) {
            val database = AppDatabase.getDatabase(application)
            val txRepo = TransactionRepository(database.transactionDao(), database.balanceDao())
            val planningRepo = FinancialPlanningRepository(database)
            val txViewModel: TransactionViewModel = viewModel(factory = TransactionViewModelFactory(txRepo))
            val planningViewModel: FinancialPlanningViewModel = viewModel(factory = FinancialPlanningViewModelFactory(planningRepo))

            val transactions by txViewModel.transactions.collectAsStateWithLifecycle()
            val recurringRules by planningViewModel.recurringRules.collectAsStateWithLifecycle()

            FinancialCalendarScreen(
                transactions = transactions,
                recurringRules = recurringRules,
                visualStyle = visualStyle,
                onBack = { navController.popBackStack() },
                onDeleteTransaction = { txViewModel.deleteTransaction(it) }
            )
        }
    }
}
