package com.tj.expensetracker.ui.transaction

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tj.expensetracker.data.entity.TransactionEntity
import com.tj.expensetracker.data.model.CategoryConfig
import com.tj.expensetracker.ui.components.FinanceChipGroup
import com.tj.expensetracker.ui.components.FinancePrimaryButton
import com.tj.expensetracker.ui.components.FinanceTextField
import com.tj.expensetracker.ui.components.FinanceTypeSelector
import com.tj.expensetracker.ui.theme.AppVisualStyle
import com.tj.expensetracker.ui.theme.GlassBackground
import com.tj.expensetracker.util.CurrencyFormatter
import com.tj.expensetracker.viewmodel.TransactionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    viewModel: TransactionViewModel,
    onBack: () -> Unit,
    transactionToEdit: TransactionEntity? = null,
    visualStyle: AppVisualStyle = AppVisualStyle.CLASSIC
) {
    val isEditMode = transactionToEdit != null
    val isGlass = visualStyle == AppVisualStyle.GLASS

    var amount by remember(transactionToEdit) {
        mutableStateOf(
            if (transactionToEdit != null) {
                CurrencyFormatter.formatInr(transactionToEdit.amount, includeSymbol = false)
            } else ""
        )
    }

    var transactionType by remember(transactionToEdit) {
        mutableStateOf(transactionToEdit?.type ?: "Expense")
    }

    var category by remember(transactionToEdit, transactionType) {
        mutableStateOf(
            if (transactionToEdit != null && transactionToEdit.type == transactionType) {
                transactionToEdit.category
            } else {
                CategoryConfig.getCategoriesForType(transactionType).firstOrNull() ?: "Other"
            }
        )
    }

    var account by remember(transactionToEdit) {
        mutableStateOf(transactionToEdit?.account ?: "Cash")
    }

    var note by remember(transactionToEdit) {
        mutableStateOf(transactionToEdit?.note.orEmpty())
    }

    var isSubmitting by remember { mutableStateOf(false) }

    val categories = CategoryConfig.getCategoriesForType(transactionType)
    val accounts = listOf("Cash", "UPI", "Bank")

    val amountPaise = CurrencyFormatter.rupeesToPaise(amount)
    val isValidAmount = amountPaise != null && amountPaise > 0L

    Scaffold(
        containerColor = if (isGlass) Color.Transparent else MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "Edit Transaction" else "Add Transaction",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = if (isGlass) Color.Transparent else MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val content: @Composable () -> Unit = {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Amount Input Header
                    Column {
                        Text(
                            text = "Amount",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FinanceTextField(
                            value = amount,
                            onValueChange = { input ->
                                if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                                    amount = input
                                }
                            },
                            label = "Transaction Amount",
                            placeholder = "0.00",
                            prefix = "₹ ",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                    }

                    // Transaction Type Selector
                    Column {
                        Text(
                            text = "Transaction Type",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FinanceTypeSelector(
                            selectedType = transactionType,
                            onTypeSelected = { newType ->
                                transactionType = newType
                                category = CategoryConfig.getCategoriesForType(newType).firstOrNull() ?: "Other"
                            }
                        )
                    }

                    // Category Chips
                    Column {
                        Text(
                            text = "Category",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FinanceChipGroup(
                            options = categories,
                            selectedOption = category,
                            onOptionSelected = { category = it }
                        )
                    }

                    // Account Chips
                    Column {
                        Text(
                            text = "Account",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FinanceChipGroup(
                            options = accounts,
                            selectedOption = account,
                            onOptionSelected = { account = it }
                        )
                    }

                    // Optional Note Input
                    Column {
                        Text(
                            text = "Note (Optional)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FinanceTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = "Note",
                            placeholder = "e.g., Grocery shopping at D-Mart",
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Action Buttons
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        FinancePrimaryButton(
                            text = if (isEditMode) "Update Transaction" else "Save Transaction",
                            enabled = isValidAmount && !isSubmitting,
                            onClick = {
                                if (isValidAmount && amountPaise != null && !isSubmitting) {
                                    isSubmitting = true

                                    if (isEditMode && transactionToEdit != null) {
                                        viewModel.updateTransaction(
                                            id = transactionToEdit.id,
                                            amount = amountPaise,
                                            type = transactionType,
                                            category = category,
                                            account = account,
                                            note = note.ifBlank { null },
                                            timestamp = transactionToEdit.timestamp
                                        )
                                    } else {
                                        viewModel.addTransaction(
                                            amount = amountPaise,
                                            type = transactionType,
                                            category = category,
                                            account = account,
                                            note = note.ifBlank { null }
                                        )
                                    }
                                    onBack()
                                }
                            }
                        )

                        OutlinedButton(
                            onClick = onBack,
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Text("Cancel", fontWeight = FontWeight.Bold)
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
}
