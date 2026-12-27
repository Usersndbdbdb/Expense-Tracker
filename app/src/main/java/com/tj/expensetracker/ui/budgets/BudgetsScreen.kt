package com.tj.expensetracker.ui.budgets

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tj.expensetracker.data.entity.BudgetEntity
import com.tj.expensetracker.data.entity.TransactionEntity
import com.tj.expensetracker.data.model.CategoryConfig
import com.tj.expensetracker.ui.components.EmptyStateWidget
import com.tj.expensetracker.ui.components.FinancePrimaryButton
import com.tj.expensetracker.ui.components.FinanceSurface
import com.tj.expensetracker.ui.components.FinanceTextField
import com.tj.expensetracker.ui.theme.AppVisualStyle
import com.tj.expensetracker.ui.theme.ExpenseRed
import com.tj.expensetracker.ui.theme.ExpenseRedDark
import com.tj.expensetracker.ui.theme.GlassBackground
import com.tj.expensetracker.ui.theme.IncomeGreen
import com.tj.expensetracker.ui.theme.IncomeGreenDark
import com.tj.expensetracker.ui.theme.LocalIsDarkTheme
import com.tj.expensetracker.util.CurrencyFormatter
import com.tj.expensetracker.viewmodel.FinancialPlanningViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetsScreen(
    budgets: List<BudgetEntity>,
    transactions: List<TransactionEntity>,
    viewModel: FinancialPlanningViewModel,
    visualStyle: AppVisualStyle,
    onBack: (() -> Unit)? = null
) {
    val isGlass = visualStyle == AppVisualStyle.GLASS
    val isDark = LocalIsDarkTheme.current ?: false

    var showAddBudgetDialog by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("Overall") }
    var budgetAmountInput by remember { mutableStateOf("") }
    var categoryMenuExpanded by remember { mutableStateOf(false) }

    val totalSpentInMonth = remember(transactions) {
        transactions.filter { it.type == "Expense" }.sumOf { it.amount }
    }

    val overallBudget = remember(budgets) {
        budgets.firstOrNull { it.category == "Overall" }
    }

    val overallLimit = overallBudget?.limitPaise ?: 0L
    val overallProgress = if (overallLimit > 0L) (totalSpentInMonth.toFloat() / overallLimit.toFloat()).coerceIn(0f, 1f) else 0f

    Scaffold(
        containerColor = if (isGlass) Color.Transparent else MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Budget & Expense Limits",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (isGlass) Color.Transparent else MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddBudgetDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Budget")
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val content: @Composable () -> Unit = {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Overall Monthly Budget Hero Card
                    item {
                        FinanceSurface(
                            visualStyle = visualStyle,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Monthly Spending Budget",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )

                                    if (overallBudget != null) {
                                        IconButton(onClick = { viewModel.deleteBudget(overallBudget) }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Remove Overall Budget",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                if (overallLimit > 0L) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("Spent", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(
                                                text = CurrencyFormatter.formatInr(totalSpentInMonth),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (totalSpentInMonth > overallLimit) (if (isDark) ExpenseRedDark else ExpenseRed) else MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Limit", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(
                                                text = CurrencyFormatter.formatInr(overallLimit),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    LinearProgressIndicator(
                                        progress = { overallProgress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(5.dp)),
                                        color = if (overallProgress >= 0.9f) (if (isDark) ExpenseRedDark else ExpenseRed) else MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    val remaining = overallLimit - totalSpentInMonth
                                    Text(
                                        text = if (remaining >= 0) "Remaining: ${CurrencyFormatter.formatInr(remaining)}" else "Over budget by ${CurrencyFormatter.formatInr(-remaining)}!",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (remaining >= 0) (if (isDark) IncomeGreenDark else IncomeGreen) else (if (isDark) ExpenseRedDark else ExpenseRed)
                                    )
                                } else {
                                    Text(
                                        text = "No overall monthly budget set. Tap '+' to set a budget limit.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Category Budgets Section Header
                    item {
                        Text(
                            text = "Category Limits",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    val categoryBudgets = budgets.filter { it.category != "Overall" }

                    if (categoryBudgets.isEmpty()) {
                        item {
                            EmptyStateWidget(
                                title = "No Category Budgets",
                                description = "Set spending targets for Food, Travel, Shopping, and more to manage your expenses.",
                                visualStyle = visualStyle,
                                icon = Icons.Default.PieChart,
                                actionLabel = "+ Add Category Budget",
                                onActionClick = { showAddBudgetDialog = true }
                            )
                        }
                    } else {
                        items(categoryBudgets, key = { it.id }) { budget ->
                            val catSpent = transactions.filter { it.type == "Expense" && it.category.equals(budget.category, ignoreCase = true) }.sumOf { it.amount }
                            val catProgress = if (budget.limitPaise > 0L) (catSpent.toFloat() / budget.limitPaise.toFloat()).coerceIn(0f, 1f) else 0f
                            val catRemaining = budget.limitPaise - catSpent

                            FinanceSurface(
                                visualStyle = visualStyle,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = CategoryConfig.getCategoryIcon(budget.category),
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.size(8.dp))
                                            Text(
                                                text = budget.category,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        IconButton(onClick = { viewModel.deleteBudget(budget) }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete Budget",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    LinearProgressIndicator(
                                        progress = { catProgress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = if (catProgress >= 0.9f) (if (isDark) ExpenseRedDark else ExpenseRed) else MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Spent: ${CurrencyFormatter.formatInr(catSpent)} / ${CurrencyFormatter.formatInr(budget.limitPaise)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "%.0f%%".format(Locale.US, catProgress * 100),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isGlass) {
                GlassBackground(modifier = Modifier.fillMaxSize()) {
                    content()
                }
            } else {
                content()
            }
        }
    }

    // Add Budget Dialog
    if (showAddBudgetDialog) {
        val parsedAmount = CurrencyFormatter.rupeesToPaise(budgetAmountInput)
        val isValidAmount = parsedAmount != null && parsedAmount > 0L

        AlertDialog(
            onDismissRequest = { showAddBudgetDialog = false },
            title = { Text("Set Spending Budget", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Category Selection Pill
                    Box {
                        OutlinedButton(
                            onClick = { categoryMenuExpanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Category: $selectedCategory")
                        }

                        DropdownMenu(
                            expanded = categoryMenuExpanded,
                            onDismissRequest = { categoryMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Overall Monthly") },
                                onClick = {
                                    selectedCategory = "Overall"
                                    categoryMenuExpanded = false
                                }
                            )
                            CategoryConfig.EXPENSE_CATEGORIES.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat) },
                                    onClick = {
                                        selectedCategory = cat
                                        categoryMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    FinanceTextField(
                        value = budgetAmountInput,
                        onValueChange = { budgetAmountInput = it },
                        label = "Limit Amount",
                        placeholder = "e.g. 5000",
                        prefix = "₹ ",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = isValidAmount,
                    onClick = {
                        if (isValidAmount && parsedAmount != null) {
                            viewModel.saveBudget(category = selectedCategory, limitPaise = parsedAmount)
                            showAddBudgetDialog = false
                            budgetAmountInput = ""
                        }
                    }
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddBudgetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
