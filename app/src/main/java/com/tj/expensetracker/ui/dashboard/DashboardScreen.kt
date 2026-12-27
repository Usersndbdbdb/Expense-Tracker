package com.tj.expensetracker.ui.dashboard

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tj.expensetracker.data.entity.TransactionEntity
import com.tj.expensetracker.data.model.CategoryConfig
import com.tj.expensetracker.ui.components.AnimatedPopItem
import com.tj.expensetracker.ui.components.EmptyStateWidget
import com.tj.expensetracker.ui.components.FinanceBalanceCard
import com.tj.expensetracker.ui.components.FinanceSummaryCard
import com.tj.expensetracker.ui.components.FinanceSurface
import com.tj.expensetracker.ui.components.TransactionListItem
import com.tj.expensetracker.ui.theme.AppVisualStyle
import com.tj.expensetracker.ui.theme.ExpenseRed
import com.tj.expensetracker.ui.theme.ExpenseRedDark
import com.tj.expensetracker.ui.theme.GlassBackground
import com.tj.expensetracker.ui.theme.IncomeGreen
import com.tj.expensetracker.ui.theme.IncomeGreenDark
import com.tj.expensetracker.ui.theme.LocalIsDarkTheme
import com.tj.expensetracker.util.CurrencyFormatter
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
    onEditTransaction: (TransactionEntity) -> Unit = {},
    onAnalytics: () -> Unit,
    onBalance: () -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    visualStyle: AppVisualStyle
) {
    var transactionToDelete by remember { mutableStateOf<TransactionEntity?>(null) }
    val listState = rememberLazyListState()

    val visibleKeys by remember {
        derivedStateOf {
            listState.layoutInfo.visibleItemsInfo.mapNotNull { it.key as? String }.toSet()
        }
    }

    val bankBalance by viewModel.balance.collectAsStateWithLifecycle()
    val filterState by viewModel.transactionFilter.collectAsStateWithLifecycle()
    val displayTransactions by viewModel.filteredTransactions.collectAsStateWithLifecycle()

    val totalIncome = transactions
        .filter { it.type == "Income" }
        .sumOf { it.amount }

    val totalExpense = transactions
        .filter { it.type == "Expense" }
        .sumOf { it.amount }

    // Current Balance = Bank Balance + Income - Expense
    val currentBalance = bankBalance + totalIncome - totalExpense

    val isGlass = visualStyle == AppVisualStyle.GLASS
    val isDark = LocalIsDarkTheme.current ?: false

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

    var categoryMenuExpanded by remember { mutableStateOf(false) }

    // Group transactions by Date Header (e.g., Today, Yesterday, dd MMM yyyy)
    val groupedTransactions = remember(displayTransactions) {
        val todayCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val yesterdayCal = (todayCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, -1)
        }

        displayTransactions.groupBy { tx ->
            val txCal = Calendar.getInstance().apply {
                timeInMillis = tx.timestamp
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            when {
                txCal.timeInMillis == todayCal.timeInMillis -> "Today"
                txCal.timeInMillis == yesterdayCal.timeInMillis -> "Yesterday"
                else -> SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(Date(tx.timestamp))
            }
        }
    }

    Scaffold(
        containerColor = if (isGlass) Color.Transparent else MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTransaction,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                modifier = Modifier.padding(bottom = 70.dp)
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
                Box(modifier = Modifier.fillMaxSize()) {
                    // Main Scrollable List
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 80.dp, bottom = 90.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 1. Balance Card with Pop Effect
                        item(key = "balance_card") {
                            AnimatedPopItem(isVisibleInViewport = visibleKeys.contains("balance_card"), delayMillis = 0) {
                                FinanceBalanceCard(
                                    currentBalance = currentBalance,
                                    bankBalance = bankBalance,
                                    visualStyle = visualStyle
                                )
                            }
                        }

                        // 2. Income & Expense Summary Cards with Staggered Pop Effect
                        item(key = "income_expense_grid") {
                            AnimatedPopItem(isVisibleInViewport = visibleKeys.contains("income_expense_grid"), delayMillis = 100) {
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
                        }

                        // 3. Search & Filter Bar Section with Pop Effect
                        item(key = "search_filter_bar") {
                            AnimatedPopItem(isVisibleInViewport = visibleKeys.contains("search_filter_bar"), delayMillis = 150) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = filterState.searchQuery,
                                        onValueChange = { viewModel.setSearchQuery(it) },
                                        modifier = Modifier.fillMaxWidth(),
                                        placeholder = { Text("Search category, note, account...") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Search,
                                                contentDescription = "Search"
                                            )
                                        },
                                        trailingIcon = {
                                            if (filterState.searchQuery.isNotEmpty()) {
                                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                                    Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear search")
                                                }
                                            }
                                        },
                                        singleLine = true,
                                        shape = CircleShape,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                        )
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        listOf("All", "Expense", "Income").forEach { type ->
                                            FilterChip(
                                                selected = filterState.typeFilter == type,
                                                onClick = { viewModel.setTypeFilter(type) },
                                                label = { Text(type) },
                                                shape = CircleShape
                                            )
                                        }

                                        Box {
                                            FilterChip(
                                                selected = filterState.categoryFilter != "All",
                                                onClick = { categoryMenuExpanded = true },
                                                label = {
                                                    Text(
                                                        if (filterState.categoryFilter == "All") "Category: All"
                                                        else "Category: ${filterState.categoryFilter}"
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.FilterList,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                },
                                                shape = CircleShape
                                            )

                                            DropdownMenu(
                                                expanded = categoryMenuExpanded,
                                                onDismissRequest = { categoryMenuExpanded = false }
                                            ) {
                                                DropdownMenuItem(
                                                    text = { Text("All Categories") },
                                                    onClick = {
                                                        viewModel.setCategoryFilter("All")
                                                        categoryMenuExpanded = false
                                                    }
                                                )
                                                (CategoryConfig.EXPENSE_CATEGORIES + CategoryConfig.INCOME_CATEGORIES).distinct().forEach { cat ->
                                                    DropdownMenuItem(
                                                        text = { Text(cat) },
                                                        onClick = {
                                                            viewModel.setCategoryFilter(cat)
                                                            categoryMenuExpanded = false
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        if (filterState.isFiltered()) {
                                            TextButton(onClick = { viewModel.resetFilters() }) {
                                                Text("Reset Filters", color = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 4. Section Header
                        item(key = "section_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (filterState.isFiltered()) "Filtered Transactions (${displayTransactions.size})" else "Transactions History",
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

                        // 5. Date Grouped Transactions List or Empty State
                        if (displayTransactions.isEmpty()) {
                            item(key = "empty_state") {
                                EmptyStateWidget(
                                    title = if (filterState.isFiltered()) "No Matching Transactions" else "No Transactions Yet",
                                    description = if (filterState.isFiltered()) "Try adjusting your search query or filter options." else "Keep track of your spending and income by adding your first transaction.",
                                    visualStyle = visualStyle,
                                    icon = Icons.Default.Receipt,
                                    actionLabel = if (filterState.isFiltered()) "Reset Filters" else "+ Add Transaction",
                                    onActionClick = if (filterState.isFiltered()) {
                                        { viewModel.resetFilters() }
                                    } else {
                                        onAddTransaction
                                    }
                                )
                            }
                        } else {
                            groupedTransactions.forEach { (dateHeader, dayTransactions) ->
                                val dayIncome = dayTransactions.filter { it.type == "Income" }.sumOf { it.amount }
                                val dayExpense = dayTransactions.filter { it.type == "Expense" }.sumOf { it.amount }

                                item(key = "header_$dateHeader") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp, bottom = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = dateHeader,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (dayIncome > 0L) {
                                                Text(
                                                    text = "+${CurrencyFormatter.formatInr(dayIncome)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isDark) IncomeGreenDark else IncomeGreen
                                                )
                                            }
                                            if (dayExpense > 0L) {
                                                Text(
                                                    text = "-${CurrencyFormatter.formatInr(dayExpense)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isDark) ExpenseRedDark else ExpenseRed
                                                )
                                            }
                                        }
                                    }
                                }

                                items(
                                    items = dayTransactions,
                                    key = { transaction -> "tx_${transaction.id}" }
                                ) { transaction ->
                                    AnimatedPopItem(
                                        isVisibleInViewport = visibleKeys.contains("tx_${transaction.id}"),
                                        delayMillis = 0
                                    ) {
                                        TransactionListItem(
                                            transaction = transaction,
                                            onDelete = { transactionToDelete = transaction },
                                            onEdit = { onEditTransaction(transaction) },
                                            visualStyle = visualStyle
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Floating Top Header Card (Dynamically translates UP out of view when scrolling down)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .graphicsLayer {
                                val rawOffset = if (listState.firstVisibleItemIndex == 0) {
                                    listState.firstVisibleItemScrollOffset.toFloat()
                                } else {
                                    300f
                                }
                                translationY = -rawOffset.coerceAtMost(180f)
                                alpha = (1f - (rawOffset / 140f)).coerceIn(0f, 1f)
                            }
                    ) {
                        FinanceSurface(
                            visualStyle = visualStyle,
                            shape = CircleShape,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "TJ Finance",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "$greeting • $currentDate",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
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

    // Delete Confirmation Dialog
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
