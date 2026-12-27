package com.tj.expensetracker.ui.transaction

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tj.expensetracker.ui.components.FinanceChipGroup
import com.tj.expensetracker.ui.components.FinancePrimaryButton
import com.tj.expensetracker.ui.components.FinanceTextField
import com.tj.expensetracker.ui.components.FinanceTypeSelector
import com.tj.expensetracker.viewmodel.TransactionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    viewModel: TransactionViewModel,
    onBack: () -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var transactionType by remember { mutableStateOf("Expense") }
    var category by remember { mutableStateOf("Food") }
    var account by remember { mutableStateOf("Cash") }
    var isSubmitting by remember { mutableStateOf(false) }

    val categories = listOf("Food", "Travel", "Other")
    val accounts = listOf("Cash", "UPI", "Bank")

    val parsedAmount = amount.toDoubleOrNull()
    val isValidAmount = parsedAmount != null && parsedAmount > 0

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Add Transaction",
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
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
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
                        // Allow numbers and single decimal point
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
                    onTypeSelected = { transactionType = it }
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
                    text = "Save Transaction",
                    enabled = isValidAmount && !isSubmitting,
                    onClick = {
                        if (isValidAmount && !isSubmitting) {
                            isSubmitting = true
                            val amountRupees = parsedAmount!!
                            val amountPaise = (amountRupees * 100).toLong()

                            viewModel.addTransaction(
                                amount = amountPaise,
                                type = transactionType,
                                category = category,
                                account = account,
                                note = note.ifBlank { null }
                            )
                            onBack()
                        }
                    }
                )

                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("Cancel")
                }
            }
        }
    }
}
