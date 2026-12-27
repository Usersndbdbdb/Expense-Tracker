package com.tj.expensetracker.ui.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tj.expensetracker.data.entity.TransactionEntity
import com.tj.expensetracker.ui.components.EmptyStateWidget
import com.tj.expensetracker.ui.components.FinanceBalanceCard
import com.tj.expensetracker.ui.components.FinanceSummaryCard
import com.tj.expensetracker.ui.components.TransactionListItem
import com.tj.expensetracker.ui.theme.AppVisualStyle
import com.tj.expensetracker.ui.theme.GlassBackground
import com.tj.expensetracker.viewmodel.TransactionViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    transactions: List<TransactionEntity>,
    viewModel: TransactionViewModel,
    onAddTransaction: () -> Unit,
    onAnalytics: () -> Unit,
    onBalance: () -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    visualStyle: AppVisualStyle
) {
    var transactionToDelete by remember {
        mutableStateOf<TransactionEntity?>(null)
    }

    val bankBalance by viewModel.balance.collectAsStateWithLifecycle()

    val totalIncome = transactions
        .filter { it.type == "Income" }
        .sumOf { it.amount }

    val totalExpense = transactions
        .filter { it.type == "Expense" }
        .sumOf { it.amount }

    // Current Balance formula preserved
    val currentBalance = bankBalance + totalIncome - totalExpense

    val isGlass = visualStyle == AppVisualStyle.GLASS

    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 4..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    val currentDate = remember {
        SimpleDateFormat("EEEE, dd MMM", Locale.getDefault()).format(Date())
    }

    Scaffold(
        containerColor = if (isGlass) Color.Transparent else MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "TJ Finance",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$greeting • $currentDate",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (isGlass) Color.Transparent else MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTransaction,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Transaction",
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val listContent: @Composable () -> Unit = {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Balance Card
                    item {
                        FinanceBalanceCard(
                            currentBalance = currentBalance,
                            bankBalance = bankBalance,
                            visualStyle = visualStyle
                        )
                    }

                    // 2. Income & Expense Cards
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FinanceSummaryCard(
                                title = "Income",
                                amount = totalIncome,
                                isIncome = true,
                                visualStyle = visualStyle,
                                modifier = Modifier.weight(1f)
                            )

                            FinanceSummaryCard(
                                title = "Expense",
                                amount = totalExpense,
                                isIncome = false,
                                visualStyle = visualStyle,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // 3. Transactions Section Header
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recent Transactions",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (transactions.isNotEmpty()) {
                                TextButton(onClick = onAnalytics) {
                                    Text(
                                        text = "View Analytics",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    // 4. Transactions List or Empty State
                    if (transactions.isEmpty()) {
                        item {
                            EmptyStateWidget(
                                title = "No Transactions Yet",
                                description = "Keep track of your spending and income by adding your first transaction.",
                                visualStyle = visualStyle,
                                icon = Icons.Default.AccountBalanceWallet,
                                actionLabel = "+ Add First Transaction",
                                onActionClick = onAddTransaction
                            )
                        }
                    } else {
                        items(
                            items = transactions,
                            key = { transaction -> transaction.id }
                        ) { transaction ->
                            TransactionListItem(
                                transaction = transaction,
                                onDelete = { transactionToDelete = transaction },
                                visualStyle = visualStyle
                            )
                        }
                    }
                }
            }

            if (isGlass) {
                GlassBackground(
                    modifier = Modifier.fillMaxSize()
                ) {
                    listContent()
                }
            } else {
                listContent()
            }
        }
    }

    // Delete confirmation dialog
    if (transactionToDelete != null) {
        AlertDialog(
            onDismissRequest = { transactionToDelete = null },
            title = {
                Text(
                    text = "Delete Transaction?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("Are you sure you want to delete this transaction? This action will adjust your total balance.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        transactionToDelete?.let { transaction ->
                            onDeleteTransaction(transaction)
                        }
                        transactionToDelete = null
                    }
                ) {
                    Text(
                        text = "Delete",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { transactionToDelete = null }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
