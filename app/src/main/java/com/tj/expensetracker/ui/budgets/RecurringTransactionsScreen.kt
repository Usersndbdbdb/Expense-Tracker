package com.tj.expensetracker.ui.budgets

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
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tj.expensetracker.data.entity.RecurringTransactionEntity
import com.tj.expensetracker.data.model.CategoryConfig
import com.tj.expensetracker.ui.components.EmptyStateWidget
import com.tj.expensetracker.ui.components.FinanceChipGroup
import com.tj.expensetracker.ui.components.FinanceSurface
import com.tj.expensetracker.ui.components.FinanceTextField
import com.tj.expensetracker.ui.components.FinanceTypeSelector
import com.tj.expensetracker.ui.theme.AppVisualStyle
import com.tj.expensetracker.ui.theme.ExpenseRed
import com.tj.expensetracker.ui.theme.ExpenseRedDark
import com.tj.expensetracker.ui.theme.GlassBackground
import com.tj.expensetracker.ui.theme.IncomeGreen
import com.tj.expensetracker.ui.theme.IncomeGreenDark
import com.tj.expensetracker.ui.theme.LocalIsDarkTheme
import com.tj.expensetracker.util.CurrencyFormatter
import com.tj.expensetracker.viewmodel.FinancialPlanningViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecurringTransactionsScreen(
    rules: List<RecurringTransactionEntity>,
    viewModel: FinancialPlanningViewModel,
    visualStyle: AppVisualStyle,
    onBack: (() -> Unit)? = null
) {
    val isGlass = visualStyle == AppVisualStyle.GLASS
    val isDark = LocalIsDarkTheme.current ?: false

    var showAddRuleDialog by remember { mutableStateOf(false) }

    var nameInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var typeInput by remember { mutableStateOf("Expense") }
    var categoryInput by remember { mutableStateOf("Bills") }
    var accountInput by remember { mutableStateOf("UPI") }
    var intervalInput by remember { mutableStateOf("MONTHLY") }

    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    Scaffold(
        containerColor = if (isGlass) Color.Transparent else MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Recurring Reminders",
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
                onClick = { showAddRuleDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Recurring Reminder")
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
                    if (rules.isEmpty()) {
                        item {
                            EmptyStateWidget(
                                title = "No Recurring Reminders",
                                description = "Automate reminders for rent, internet bills, subscriptions, or regular monthly salary.",
                                visualStyle = visualStyle,
                                icon = Icons.Default.EventRepeat,
                                actionLabel = "+ Add Reminder",
                                onActionClick = { showAddRuleDialog = true }
                            )
                        }
                    } else {
                        items(rules, key = { it.id }) { rule ->
                            val isIncome = rule.type == "Income"
                            val accentColor = if (isIncome) (if (isDark) IncomeGreenDark else IncomeGreen) else (if (isDark) ExpenseRedDark else ExpenseRed)

                            FinanceSurface(
                                visualStyle = visualStyle,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = rule.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.size(8.dp))
                                            Text(
                                                text = if (rule.isPaused) "PAUSED" else rule.interval,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (rule.isPaused) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Text(
                                            text = "${rule.category} • ${rule.account} • Due: ${dateFormat.format(Date(rule.nextDueDate))}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Text(
                                            text = if (isIncome) "+${CurrencyFormatter.formatInr(rule.amountPaise)}" else "-${CurrencyFormatter.formatInr(rule.amountPaise)}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = accentColor
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        IconButton(onClick = { viewModel.togglePauseRecurringRule(rule) }) {
                                            Icon(
                                                imageVector = if (rule.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                                contentDescription = if (rule.isPaused) "Resume" else "Pause"
                                            )
                                        }

                                        IconButton(onClick = { viewModel.deleteRecurringRule(rule) }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete Rule",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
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

    // Add Rule Dialog
    if (showAddRuleDialog) {
        val parsedAmount = CurrencyFormatter.rupeesToPaise(amountInput)
        val isValidRule = nameInput.isNotBlank() && parsedAmount != null && parsedAmount > 0L

        AlertDialog(
            onDismissRequest = { showAddRuleDialog = false },
            title = { Text("Create Recurring Reminder", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FinanceTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = "Reminder Name",
                        placeholder = "e.g. House Rent, Wifi Bill"
                    )

                    FinanceTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it },
                        label = "Amount",
                        placeholder = "e.g. 15000",
                        prefix = "₹ ",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )

                    FinanceTypeSelector(
                        selectedType = typeInput,
                        onTypeSelected = { newType ->
                            typeInput = newType
                            categoryInput = CategoryConfig.getCategoriesForType(newType).firstOrNull() ?: "Other"
                        }
                    )

                    FinanceChipGroup(
                        options = listOf("DAILY", "WEEKLY", "MONTHLY", "YEARLY"),
                        selectedOption = intervalInput,
                        onOptionSelected = { intervalInput = it }
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = isValidRule,
                    onClick = {
                        if (isValidRule && parsedAmount != null) {
                            val nextDue = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000L)
                            viewModel.saveRecurringRule(
                                name = nameInput.trim(),
                                amountPaise = parsedAmount,
                                type = typeInput,
                                category = categoryInput,
                                account = accountInput,
                                interval = intervalInput,
                                nextDueDate = nextDue
                            )
                            showAddRuleDialog = false
                            nameInput = ""
                            amountInput = ""
                        }
                    }
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddRuleDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
