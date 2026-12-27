package com.tj.expensetracker.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import com.tj.expensetracker.data.entity.RecurringTransactionEntity
import com.tj.expensetracker.data.entity.TransactionEntity
import com.tj.expensetracker.ui.components.EmptyStateWidget
import com.tj.expensetracker.ui.components.FinanceSurface
import com.tj.expensetracker.ui.components.TransactionListItem
import com.tj.expensetracker.ui.theme.AppVisualStyle
import com.tj.expensetracker.ui.theme.ExpenseRed
import com.tj.expensetracker.ui.theme.ExpenseRedDark
import com.tj.expensetracker.ui.theme.GlassBackground
import com.tj.expensetracker.ui.theme.IncomeGreen
import com.tj.expensetracker.ui.theme.IncomeGreenDark
import com.tj.expensetracker.ui.theme.LocalIsDarkTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinancialCalendarScreen(
    transactions: List<TransactionEntity>,
    recurringRules: List<RecurringTransactionEntity>,
    visualStyle: AppVisualStyle,
    onBack: () -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit = {}
) {
    val isGlass = visualStyle == AppVisualStyle.GLASS
    val isDark = LocalIsDarkTheme.current ?: false

    var currentCalendar by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedDayTimestamp by remember {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        mutableStateOf(today.timeInMillis)
    }

    val monthHeaderFormat = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()) }
    val dayFormat = remember { SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()) }

    val daysInMonth = remember(currentCalendar.timeInMillis) {
        val cal = currentCalendar.clone() as Calendar
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1
        val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        val list = mutableListOf<Long?>()
        repeat(firstDayOfWeek) { list.add(null) }
        for (day in 1..maxDays) {
            val dayCal = (cal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, day) }
            list.add(dayCal.timeInMillis)
        }
        list
    }

    val selectedDayTransactions = remember(selectedDayTimestamp, transactions) {
        val cal = Calendar.getInstance().apply {
            timeInMillis = selectedDayTimestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dayStart = cal.timeInMillis
        cal.add(Calendar.DAY_OF_MONTH, 1)
        val dayEnd = cal.timeInMillis

        transactions.filter { it.timestamp >= dayStart && it.timestamp < dayEnd }
    }

    Scaffold(
        containerColor = if (isGlass) Color.Transparent else MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Financial Calendar",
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
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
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
                                    IconButton(
                                        onClick = {
                                            val newCal = currentCalendar.clone() as Calendar
                                            newCal.add(Calendar.MONTH, -1)
                                            currentCalendar = newCal
                                        }
                                    ) {
                                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous Month")
                                    }

                                    Text(
                                        text = monthHeaderFormat.format(currentCalendar.time),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )

                                    IconButton(
                                        onClick = {
                                            val newCal = currentCalendar.clone() as Calendar
                                            newCal.add(Calendar.MONTH, 1)
                                            currentCalendar = newCal
                                        }
                                    ) {
                                        Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "Next Month")
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                                    listOf("S", "M", "T", "W", "T", "F", "S").forEach { day ->
                                        Text(
                                            text = day,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(7),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(240.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    items(daysInMonth.size) { index ->
                                        val dayMillis = daysInMonth[index]
                                        if (dayMillis == null) {
                                            Spacer(modifier = Modifier.aspectRatio(1f))
                                        } else {
                                            val cal = Calendar.getInstance().apply { timeInMillis = dayMillis }
                                            val dayNum = cal.get(Calendar.DAY_OF_MONTH)
                                            val isSelected = selectedDayTimestamp == dayMillis

                                            val dayTxs = transactions.filter {
                                                val tCal = Calendar.getInstance().apply { timeInMillis = it.timestamp }
                                                tCal.get(Calendar.YEAR) == cal.get(Calendar.YEAR) &&
                                                        tCal.get(Calendar.DAY_OF_YEAR) == cal.get(Calendar.DAY_OF_YEAR)
                                            }
                                            val hasIncome = dayTxs.any { it.type == "Income" }
                                            val hasExpense = dayTxs.any { it.type == "Expense" }

                                            Box(
                                                modifier = Modifier
                                                    .aspectRatio(1f)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(
                                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                                    )
                                                    .clickable { selectedDayTimestamp = dayMillis },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(
                                                        text = dayNum.toString(),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                                    )

                                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        if (hasIncome) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(4.dp)
                                                                    .clip(RoundedCornerShape(2.dp))
                                                                    .background(if (isDark) IncomeGreenDark else IncomeGreen)
                                                            )
                                                        }
                                                        if (hasExpense) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(4.dp)
                                                                    .clip(RoundedCornerShape(2.dp))
                                                                    .background(if (isDark) ExpenseRedDark else ExpenseRed)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Transactions on ${dayFormat.format(Date(selectedDayTimestamp))}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (selectedDayTransactions.isEmpty()) {
                        item {
                            EmptyStateWidget(
                                title = "No Transactions on this Date",
                                description = "Select another date from the calendar to view recorded expenses and income.",
                                visualStyle = visualStyle
                            )
                        }
                    } else {
                        items(selectedDayTransactions, key = { it.id }) { transaction ->
                            TransactionListItem(
                                transaction = transaction,
                                onDelete = { onDeleteTransaction(transaction) },
                                visualStyle = visualStyle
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
