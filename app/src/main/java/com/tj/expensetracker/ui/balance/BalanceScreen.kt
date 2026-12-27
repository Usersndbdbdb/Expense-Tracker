package com.tj.expensetracker.ui.balance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tj.expensetracker.ui.components.FinancePrimaryButton
import com.tj.expensetracker.ui.components.FinanceSurface
import com.tj.expensetracker.ui.components.FinanceTextField
import com.tj.expensetracker.ui.theme.AppVisualStyle
import com.tj.expensetracker.ui.theme.GlassBackground
import com.tj.expensetracker.viewmodel.TransactionViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BalanceScreen(
    viewModel: TransactionViewModel,
    visualStyle: AppVisualStyle,
    onBack: () -> Unit
) {
    val balance by viewModel.balance.collectAsStateWithLifecycle()
    val isGlass = visualStyle == AppVisualStyle.GLASS

    var amount by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun formatAmount(amountPaise: Long): String {
        val rupees = amountPaise / 100
        return "₹%,d".format(Locale.US, rupees)
    }

    val parsedAmount = amount.toDoubleOrNull()
    val isValidAmount = parsedAmount != null && parsedAmount > 0

    Scaffold(
        containerColor = if (isGlass) Color.Transparent else MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Bank Balance Settings",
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
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val content: @Composable () -> Unit = {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Current Bank Balance Overview
                    FinanceSurface(
                        visualStyle = visualStyle,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalance,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(bottom = 8.dp)
                                    .height(36.dp)
                            )

                            Text(
                                text = "Current Bank Balance",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = formatAmount(balance),
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Amount Input
                    Column {
                        Text(
                            text = "Enter Amount",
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
                                    errorMessage = null
                                }
                            },
                            label = "Amount",
                            placeholder = "0.00",
                            prefix = "₹ ",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )

                        if (errorMessage != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = errorMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    // Quick Actions
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = {
                                    val rupees = parsedAmount
                                    if (rupees != null && rupees > 0) {
                                        viewModel.addToBalance((rupees * 100).toLong())
                                        amount = ""
                                        errorMessage = null
                                    } else {
                                        errorMessage = "Please enter a valid amount"
                                    }
                                },
                                enabled = isValidAmount,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = null)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Add Money", fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = {
                                    val rupees = parsedAmount
                                    if (rupees != null && rupees > 0) {
                                        val amountPaise = (rupees * 100).toLong()
                                        if (amountPaise <= balance) {
                                            viewModel.subtractFromBalance(amountPaise)
                                            amount = ""
                                            errorMessage = null
                                        } else {
                                            errorMessage = "Cannot remove more than current bank balance"
                                        }
                                    } else {
                                        errorMessage = "Please enter a valid amount"
                                    }
                                },
                                enabled = isValidAmount,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Remove, contentDescription = null)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Remove Money", fontWeight = FontWeight.Bold)
                            }
                        }

                        FinancePrimaryButton(
                            text = "Set Exact Balance",
                            enabled = parsedAmount != null && parsedAmount >= 0,
                            onClick = {
                                val rupees = parsedAmount
                                if (rupees != null && rupees >= 0) {
                                    viewModel.setBalance((rupees * 100).toLong())
                                    amount = ""
                                    errorMessage = null
                                } else {
                                    errorMessage = "Please enter a valid amount"
                                }
                            }
                        )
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
