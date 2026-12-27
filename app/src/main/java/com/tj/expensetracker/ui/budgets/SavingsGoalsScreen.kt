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
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import com.tj.expensetracker.data.entity.SavingsGoalEntity
import com.tj.expensetracker.ui.components.EmptyStateWidget
import com.tj.expensetracker.ui.components.FinanceSurface
import com.tj.expensetracker.ui.components.FinanceTextField
import com.tj.expensetracker.ui.theme.AppVisualStyle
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
fun SavingsGoalsScreen(
    goals: List<SavingsGoalEntity>,
    viewModel: FinancialPlanningViewModel,
    visualStyle: AppVisualStyle,
    onBack: (() -> Unit)? = null
) {
    val isGlass = visualStyle == AppVisualStyle.GLASS
    val isDark = LocalIsDarkTheme.current ?: false

    var showAddGoalDialog by remember { mutableStateOf(false) }
    var goalToContribute by remember { mutableStateOf<SavingsGoalEntity?>(null) }

    var nameInput by remember { mutableStateOf("") }
    var targetAmountInput by remember { mutableStateOf("") }
    var contributionInput by remember { mutableStateOf("") }

    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    Scaffold(
        containerColor = if (isGlass) Color.Transparent else MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Savings Goals",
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
                onClick = { showAddGoalDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Goal")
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
                    if (goals.isEmpty()) {
                        item {
                            EmptyStateWidget(
                                title = "No Savings Goals Yet",
                                description = "Set target goals for an Emergency Fund, Laptop, Vacation, or Major Purchase to track your progress.",
                                visualStyle = visualStyle,
                                icon = Icons.Default.Savings,
                                actionLabel = "+ Add First Goal",
                                onActionClick = { showAddGoalDialog = true }
                            )
                        }
                    } else {
                        items(goals, key = { it.id }) { goal ->
                            val progress = if (goal.targetAmountPaise > 0L) {
                                (goal.savedAmountPaise.toFloat() / goal.targetAmountPaise.toFloat()).coerceIn(0f, 1f)
                            } else 0f
                            val remaining = (goal.targetAmountPaise - goal.savedAmountPaise).coerceAtLeast(0L)

                            FinanceSurface(
                                visualStyle = visualStyle,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = goal.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Target Date: ${dateFormat.format(Date(goal.targetDate))}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        IconButton(onClick = { viewModel.deleteSavingsGoal(goal) }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete Goal",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(5.dp)),
                                        color = if (isDark) IncomeGreenDark else IncomeGreen,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Saved: ${CurrencyFormatter.formatInr(goal.savedAmountPaise)} / ${CurrencyFormatter.formatInr(goal.targetAmountPaise)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "%.0f%%".format(Locale.US, progress * 100),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) IncomeGreenDark else IncomeGreen
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (remaining > 0L) "Remaining: ${CurrencyFormatter.formatInr(remaining)}" else "Goal Reached! 🎉",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Button(
                                            onClick = { goalToContribute = goal },
                                            modifier = Modifier.height(38.dp)
                                        ) {
                                            Text("+ Add Contribution", style = MaterialTheme.typography.labelLarge)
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

    // Add Goal Dialog
    if (showAddGoalDialog) {
        val parsedTarget = CurrencyFormatter.rupeesToPaise(targetAmountInput)
        val isValidGoal = nameInput.isNotBlank() && parsedTarget != null && parsedTarget > 0L

        AlertDialog(
            onDismissRequest = { showAddGoalDialog = false },
            title = { Text("Create Savings Goal", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FinanceTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = "Goal Name",
                        placeholder = "e.g. Laptop Fund, Emergency Fund"
                    )

                    FinanceTextField(
                        value = targetAmountInput,
                        onValueChange = { targetAmountInput = it },
                        label = "Target Amount",
                        placeholder = "e.g. 50000",
                        prefix = "₹ ",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = isValidGoal,
                    onClick = {
                        if (isValidGoal && parsedTarget != null) {
                            val sixMonthsLater = System.currentTimeMillis() + (180L * 24 * 60 * 60 * 1000L)
                            viewModel.saveSavingsGoal(
                                name = nameInput.trim(),
                                targetAmountPaise = parsedTarget,
                                targetDate = sixMonthsLater
                            )
                            showAddGoalDialog = false
                            nameInput = ""
                            targetAmountInput = ""
                        }
                    }
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddGoalDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Add Contribution Dialog
    if (goalToContribute != null) {
        val parsedContribution = CurrencyFormatter.rupeesToPaise(contributionInput)
        val isValidContrib = parsedContribution != null && parsedContribution > 0L

        AlertDialog(
            onDismissRequest = { goalToContribute = null },
            title = { Text("Add Contribution to ${goalToContribute?.name}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Recording a savings contribution tracks your goal progress. (Does not create a bank expense automatically).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FinanceTextField(
                        value = contributionInput,
                        onValueChange = { contributionInput = it },
                        label = "Contribution Amount",
                        placeholder = "e.g. 1000",
                        prefix = "₹ ",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = isValidContrib,
                    onClick = {
                        if (isValidContrib && parsedContribution != null && goalToContribute != null) {
                            viewModel.addContributionToGoal(goalToContribute!!, parsedContribution)
                            goalToContribute = null
                            contributionInput = ""
                        }
                    }
                ) {
                    Text("Add", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { goalToContribute = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
