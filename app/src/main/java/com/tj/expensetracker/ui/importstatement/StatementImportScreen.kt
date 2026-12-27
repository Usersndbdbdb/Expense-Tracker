package com.tj.expensetracker.ui.importstatement

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tj.expensetracker.data.entity.TransactionEntity
import com.tj.expensetracker.data.model.CategoryConfig
import com.tj.expensetracker.importstatement.ParsedStatementTransaction
import com.tj.expensetracker.importstatement.StatementImportPreview
import com.tj.expensetracker.importstatement.StatementParser
import com.tj.expensetracker.ui.components.EmptyStateWidget
import com.tj.expensetracker.ui.components.FinancePrimaryButton
import com.tj.expensetracker.ui.components.FinanceSurface
import com.tj.expensetracker.ui.theme.AppVisualStyle
import com.tj.expensetracker.ui.theme.ExpenseRed
import com.tj.expensetracker.ui.theme.ExpenseRedDark
import com.tj.expensetracker.ui.theme.GlassBackground
import com.tj.expensetracker.ui.theme.IncomeGreen
import com.tj.expensetracker.ui.theme.IncomeGreenDark
import com.tj.expensetracker.ui.theme.LocalIsDarkTheme
import com.tj.expensetracker.util.CurrencyFormatter
import com.tj.expensetracker.viewmodel.TransactionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatementImportScreen(
    viewModel: TransactionViewModel,
    existingTransactions: List<TransactionEntity>,
    visualStyle: AppVisualStyle,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isGlass = visualStyle == AppVisualStyle.GLASS
    val isDark = LocalIsDarkTheme.current ?: false

    var importPreview by remember { mutableStateOf<StatementImportPreview?>(null) }
    var activeCategoryDropdownIndex by remember { mutableStateOf<Int?>(null) }

    val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

    val existingRefIds = remember(existingTransactions) {
        existingTransactions.mapNotNull { it.note }.toSet()
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                try {
                    val preview = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            StatementParser.parseCsvStatement(stream, existingRefIds)
                        }
                    }
                    if (preview != null) {
                        importPreview = preview
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Could not read statement: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    Scaffold(
        containerColor = if (isGlass) Color.Transparent else MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Import Statement (PhonePe / Bank)",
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
                colors = TopAppBarDefaults.topAppBarColors(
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
                val preview = importPreview

                if (preview == null) {
                    EmptyStateWidget(
                        title = "Select Payment Statement",
                        description = "Pick a downloaded PhonePe or Bank CSV statement file using Storage Access Framework. All processing happens 100% locally on your device.",
                        visualStyle = visualStyle,
                        icon = Icons.Default.FileOpen,
                        actionLabel = "Choose CSV File",
                        onActionClick = { filePickerLauncher.launch(arrayOf("*/*", "text/csv", "text/comma-separated-values")) },
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Summary Card
                        item {
                            FinanceSurface(
                                visualStyle = visualStyle,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Text(
                                        text = "Statement Detection Summary",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Total Detected: ${preview.totalDetected}")
                                        Text("Valid: ${preview.validCount}", fontWeight = FontWeight.Bold, color = if (isDark) IncomeGreenDark else IncomeGreen)
                                        Text("Duplicates: ${preview.duplicateCount}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }

                        // Action Header
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Preview Transactions",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                OutlinedButton(onClick = { filePickerLauncher.launch(arrayOf("*/*")) }) {
                                    Text("Pick Another File")
                                }
                            }
                        }

                        // Parsed Items List
                        itemsIndexed(preview.transactions) { index, item ->
                            val isIncome = item.type == "Income"
                            val accentColor = if (isIncome) (if (isDark) IncomeGreenDark else IncomeGreen) else (if (isDark) ExpenseRedDark else ExpenseRed)

                            FinanceSurface(
                                visualStyle = visualStyle,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = item.isSelected,
                                        onCheckedChange = { checked ->
                                            val updatedList = preview.transactions.toMutableList()
                                            updatedList[index] = item.copy(isSelected = checked)
                                            importPreview = preview.copy(transactions = updatedList)
                                        }
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = item.note ?: "Payment",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (item.isDuplicate) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(MaterialTheme.colorScheme.errorContainer)
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text("DUPLICATE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                                }
                                            }
                                        }

                                        Text(
                                            text = "${dateFormat.format(Date(item.timestamp))} • ${item.account}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        // Category Pill Selector
                                        Box {
                                            Text(
                                                text = "Category: ${item.category} ▼",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                                    .clickable { activeCategoryDropdownIndex = index }
                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                            )

                                            DropdownMenu(
                                                expanded = activeCategoryDropdownIndex == index,
                                                onDismissRequest = { activeCategoryDropdownIndex = null }
                                            ) {
                                                CategoryConfig.getCategoriesForType(item.type).forEach { cat ->
                                                    DropdownMenuItem(
                                                        text = { Text(cat) },
                                                        onClick = {
                                                            val updatedList = preview.transactions.toMutableList()
                                                            updatedList[index] = item.copy(category = cat)
                                                            importPreview = preview.copy(transactions = updatedList)
                                                            activeCategoryDropdownIndex = null
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Text(
                                        text = if (isIncome) "+${CurrencyFormatter.formatInr(item.amountPaise)}" else "-${CurrencyFormatter.formatInr(item.amountPaise)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor
                                    )
                                }
                            }
                        }

                        // Confirm Import Button
                        item {
                            val selectedCount = preview.transactions.count { it.isSelected }
                            FinancePrimaryButton(
                                text = "Confirm Import ($selectedCount Transactions)",
                                enabled = selectedCount > 0,
                                onClick = {
                                    val selected = preview.transactions.filter { it.isSelected }
                                    selected.forEach { tx ->
                                        viewModel.addTransaction(
                                            amount = tx.amountPaise,
                                            type = tx.type,
                                            category = tx.category,
                                            account = tx.account,
                                            note = tx.note,
                                            timestamp = tx.timestamp
                                        )
                                    }
                                    Toast.makeText(context, "Successfully imported ${selected.size} transactions!", Toast.LENGTH_LONG).show()
                                    onBack()
                                }
                            )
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
