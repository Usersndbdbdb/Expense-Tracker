package com.tj.expensetracker.ui.main

import android.app.Application
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tj.expensetracker.data.database.AppDatabase
import com.tj.expensetracker.data.entity.TransactionEntity
import com.tj.expensetracker.data.repository.DataManagementService
import com.tj.expensetracker.data.repository.TransactionRepository
import com.tj.expensetracker.ui.analytics.AnalyticsScreen
import com.tj.expensetracker.ui.balance.BalanceScreen
import com.tj.expensetracker.ui.components.FinanceBottomNavigation
import com.tj.expensetracker.ui.dashboard.DashboardScreen
import com.tj.expensetracker.ui.settings.SettingsScreen
import com.tj.expensetracker.ui.settings.ThemeMode
import com.tj.expensetracker.ui.theme.AppVisualStyle
import com.tj.expensetracker.ui.theme.GlassBackground
import com.tj.expensetracker.viewmodel.TransactionViewModel
import com.tj.expensetracker.viewmodel.TransactionViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun MainScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    visualStyle: AppVisualStyle,
    onVisualStyleChange: (AppVisualStyle) -> Unit,
    onNavigateToAddTransaction: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit = {},
    initialTab: Int = 0,
    onTabSelected: ((Int) -> Unit)? = null,
    onNavigateToBudgets: (() -> Unit)? = null,
    onNavigateToSavingsGoals: (() -> Unit)? = null,
    onNavigateToRecurring: (() -> Unit)? = null,
    onNavigateToImportStatement: (() -> Unit)? = null,
    onNavigateToCalendar: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val database = AppDatabase.getDatabase(application)
    val repository = TransactionRepository(database.transactionDao(), database.balanceDao())
    val transactionViewModel: TransactionViewModel = viewModel(
        factory = TransactionViewModelFactory(repository)
    )

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    val transactions by transactionViewModel.transactions.collectAsStateWithLifecycle()
    val analyticsFilter by transactionViewModel.analyticsFilter.collectAsStateWithLifecycle()
    val totalIncome by transactionViewModel.filteredIncome.collectAsStateWithLifecycle()
    val totalExpense by transactionViewModel.filteredExpense.collectAsStateWithLifecycle()
    val categoryExpenses by transactionViewModel.filteredCategoryExpenses.collectAsStateWithLifecycle()
    val dailyExpenses by transactionViewModel.dailyExpense.collectAsStateWithLifecycle()

    val dataService = remember(database) {
        DataManagementService(database)
    }
    val scope = rememberCoroutineScope()

    var showDataManagementDialog by remember { mutableStateOf(false) }
    var pendingRestoreUri by remember { mutableStateOf<Uri?>(null) }
    var showRestoreConfirmation by remember { mutableStateOf(false) }
    var showClearConfirmation by remember { mutableStateOf(false) }

    val csvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        val output = context.contentResolver.openOutputStream(uri)
                            ?: error("Could not open the selected file.")
                        output.use { dataService.exportCsv(it) }
                    }
                    Toast.makeText(context, "CSV exported successfully", Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "CSV export failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val backupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        val output = context.contentResolver.openOutputStream(uri)
                            ?: error("Could not open the selected file.")
                        output.use { dataService.createBackup(it) }
                    }
                    Toast.makeText(context, "Backup created successfully", Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Backup failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val reportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        val output = context.contentResolver.openOutputStream(uri)
                            ?: error("Could not open the selected file.")
                        output.use { dataService.exportFinancialReportCsv(it) }
                    }
                    Toast.makeText(context, "Financial report exported successfully", Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Report export failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pendingRestoreUri = uri
            showRestoreConfirmation = true
        }
    }

    val isGlass = visualStyle == AppVisualStyle.GLASS

    Scaffold(
        containerColor = if (isGlass) Color.Transparent else MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val tabContent: @Composable () -> Unit = {
                when (selectedTab) {
                    0 -> {
                        DashboardScreen(
                            transactions = transactions,
                            viewModel = transactionViewModel,
                            onAddTransaction = onNavigateToAddTransaction,
                            onEditTransaction = onEditTransaction,
                            onAnalytics = {
                                selectedTab = 1
                                onTabSelected?.invoke(1)
                            },
                            onBalance = {
                                selectedTab = 3
                                onTabSelected?.invoke(3)
                            },
                            onDeleteTransaction = { transaction ->
                                transactionViewModel.deleteTransaction(transaction)
                            },
                            visualStyle = visualStyle
                        )
                    }
                    1 -> {
                        AnalyticsScreen(
                            dailyExpenses = dailyExpenses,
                            analyticsFilter = analyticsFilter,
                            onFilterChange = { filter ->
                                transactionViewModel.setAnalyticsFilter(filter)
                            },
                            onCustomRangeChange = { start, end ->
                                transactionViewModel.setCustomDateRange(start, end)
                            },
                            totalIncome = totalIncome,
                            totalExpense = totalExpense,
                            categoryExpenses = categoryExpenses,
                            visualStyle = visualStyle,
                            onBack = {
                                selectedTab = 0
                                onTabSelected?.invoke(0)
                            },
                            transactions = transactions,
                            onExportReportClick = {
                                reportLauncher.launch("tj_finance_report.csv")
                            }
                        )
                    }
                    2 -> {
                        SettingsScreen(
                            themeMode = themeMode,
                            onThemeModeChange = onThemeModeChange,
                            visualStyle = visualStyle,
                            onVisualStyleChange = onVisualStyleChange,
                            onDataManagementClick = {
                                showDataManagementDialog = true
                            },
                            onNavigateToBudgets = onNavigateToBudgets,
                            onNavigateToSavingsGoals = onNavigateToSavingsGoals,
                            onNavigateToRecurring = onNavigateToRecurring,
                            onNavigateToImportStatement = onNavigateToImportStatement,
                            onNavigateToCalendar = onNavigateToCalendar
                        )
                    }
                    3 -> {
                        BalanceScreen(
                            viewModel = transactionViewModel,
                            visualStyle = visualStyle,
                            onBack = {
                                selectedTab = 0
                                onTabSelected?.invoke(0)
                            }
                        )
                    }
                }
            }

            if (isGlass) {
                GlassBackground(
                    modifier = Modifier.fillMaxSize()
                ) {
                    tabContent()
                }
            } else {
                tabContent()
            }

            // Floating Navigation Bar Overlay above background screen content
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp)
            ) {
                FinanceBottomNavigation(
                    selectedTab = selectedTab,
                    onTabSelected = { tab ->
                        selectedTab = tab
                        onTabSelected?.invoke(tab)
                    },
                    visualStyle = visualStyle
                )
            }
        }
    }

    // Redesigned Data Management Dialog with Modern Action Buttons
    if (showDataManagementDialog) {
        AlertDialog(
            onDismissRequest = { showDataManagementDialog = false },
            title = {
                Text("Data Management", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DataManagementActionButton(
                        icon = Icons.Default.FileDownload,
                        title = "Export Transactions (CSV)",
                        subtitle = "Save transaction log to CSV spreadsheet",
                        onClick = {
                            showDataManagementDialog = false
                            csvLauncher.launch("tj_finance_transactions.csv")
                        }
                    )

                    DataManagementActionButton(
                        icon = Icons.Default.Save,
                        title = "Create Backup (JSON)",
                        subtitle = "Create full offline backup file of all data",
                        onClick = {
                            showDataManagementDialog = false
                            backupLauncher.launch("tj_finance_backup.json")
                        }
                    )

                    DataManagementActionButton(
                        icon = Icons.Default.UploadFile,
                        title = "Restore Backup",
                        subtitle = "Restore data from a JSON backup file",
                        onClick = {
                            showDataManagementDialog = false
                            restoreLauncher.launch(arrayOf("*/*"))
                        }
                    )

                    DataManagementActionButton(
                        icon = Icons.Default.DeleteForever,
                        title = "Clear All Data",
                        subtitle = "Permanently delete all stored financial records",
                        isDestructive = true,
                        onClick = {
                            showDataManagementDialog = false
                            showClearConfirmation = true
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showDataManagementDialog = false }) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Restore Backup Confirmation Dialog
    if (showRestoreConfirmation) {
        AlertDialog(
            onDismissRequest = {
                showRestoreConfirmation = false
                pendingRestoreUri = null
            },
            title = {
                Text("Restore Backup?", fontWeight = FontWeight.Bold)
            },
            text = {
                Text("This will replace your current transactions and saved bank balance. Make sure you have backed up any important current data.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val uri = pendingRestoreUri
                        showRestoreConfirmation = false
                        pendingRestoreUri = null

                        if (uri != null) {
                            scope.launch {
                                try {
                                    withContext(Dispatchers.IO) {
                                        val input = context.contentResolver.openInputStream(uri)
                                            ?: error("Could not open backup file.")
                                        input.use { dataService.restoreBackup(it) }
                                    }
                                    Toast.makeText(context, "Backup restored successfully", Toast.LENGTH_LONG).show()
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Restore failed: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    }
                ) {
                    Text("Restore", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showRestoreConfirmation = false
                        pendingRestoreUri = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Clear All Data Confirmation Dialog
    if (showClearConfirmation) {
        AlertDialog(
            onDismissRequest = { showClearConfirmation = false },
            title = {
                Text("Clear All Data?", fontWeight = FontWeight.Bold)
            },
            text = {
                Text("This permanently deletes all transactions and your starting bank balance. This action cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearConfirmation = false
                        scope.launch {
                            try {
                                withContext(Dispatchers.IO) {
                                    dataService.clearAllData()
                                }
                                Toast.makeText(context, "All data cleared", Toast.LENGTH_LONG).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, "Could not clear data: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                ) {
                    Text(
                        "Clear Everything",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmation = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DataManagementActionButton(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    val containerColor = if (isDestructive) {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    }
    val contentColor = if (isDestructive) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val iconTint = if (isDestructive) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.primary
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDestructive) MaterialTheme.colorScheme.error.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
