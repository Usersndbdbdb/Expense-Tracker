package com.tj.expensetracker.ui.analytics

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tj.expensetracker.analytics.AnalyticsCalculator
import com.tj.expensetracker.analytics.AnalyticsPeriod
import com.tj.expensetracker.analytics.DayOfWeekPatternPoint
import com.tj.expensetracker.analytics.MonthlyOverviewPoint
import com.tj.expensetracker.data.entity.AnalyticsFilter
import com.tj.expensetracker.data.entity.CategoryExpense
import com.tj.expensetracker.data.entity.DailyExpense
import com.tj.expensetracker.data.entity.TransactionEntity
import com.tj.expensetracker.data.model.CategoryConfig
import com.tj.expensetracker.ui.components.AnimatedPopItem
import com.tj.expensetracker.ui.components.FinanceSurface
import com.tj.expensetracker.ui.theme.AppVisualStyle
import com.tj.expensetracker.ui.theme.ExpenseRed
import com.tj.expensetracker.ui.theme.ExpenseRedDark
import com.tj.expensetracker.ui.theme.GlassBackground
import com.tj.expensetracker.ui.theme.IncomeGreen
import com.tj.expensetracker.ui.theme.IncomeGreenDark
import com.tj.expensetracker.ui.theme.LocalIsDarkTheme
import com.tj.expensetracker.ui.theme.SageGreen
import com.tj.expensetracker.ui.theme.TerracottaRed
import com.tj.expensetracker.util.CurrencyFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    dailyExpenses: List<DailyExpense>,
    analyticsFilter: AnalyticsFilter,
    onFilterChange: (AnalyticsFilter) -> Unit,
    onCustomRangeChange: (Long, Long) -> Unit,
    totalIncome: Long,
    totalExpense: Long,
    categoryExpenses: List<CategoryExpense>,
    visualStyle: AppVisualStyle,
    onBack: () -> Unit,
    transactions: List<TransactionEntity> = emptyList(),
    onExportReportClick: (() -> Unit)? = null
) {
    val isGlass = visualStyle == AppVisualStyle.GLASS
    val isDark = LocalIsDarkTheme.current ?: false

    var filterMenuExpanded by remember { mutableStateOf(false) }
    var showDateRangePicker by remember { mutableStateOf(false) }
    var selectedPeriod by remember { mutableStateOf(AnalyticsPeriod.THIS_MONTH) }

    val dateRangePickerState = rememberDateRangePickerState()

    val listState = rememberLazyListState()
    val visibleKeys by remember {
        derivedStateOf {
            listState.layoutInfo.visibleItemsInfo.mapNotNull { it.key as? String }.toSet()
        }
    }

    // Calculate dates & analytics bounds
    val (startBound, endBound) = remember(selectedPeriod, analyticsFilter) {
        if (analyticsFilter == AnalyticsFilter.CUSTOM) {
            AnalyticsCalculator.getDateRangeBounds(AnalyticsPeriod.CUSTOM)
        } else {
            when (analyticsFilter) {
                AnalyticsFilter.THIS_MONTH -> AnalyticsCalculator.getDateRangeBounds(AnalyticsPeriod.THIS_MONTH)
                AnalyticsFilter.LAST_MONTH -> AnalyticsCalculator.getDateRangeBounds(AnalyticsPeriod.LAST_MONTH)
                AnalyticsFilter.ALL_TIME -> AnalyticsCalculator.getDateRangeBounds(AnalyticsPeriod.ALL_TIME)
                else -> AnalyticsCalculator.getDateRangeBounds(selectedPeriod)
            }
        }
    }

    // Filter transactions
    val currentPeriodTxs = remember(transactions, startBound, endBound) {
        if (startBound == 0L && endBound == Long.MAX_VALUE) transactions
        else transactions.filter { it.timestamp >= startBound && it.timestamp < endBound }
    }

    // Calculate Summary metrics
    val summary = remember(currentPeriodTxs, startBound, endBound, totalIncome, totalExpense) {
        if (transactions.isNotEmpty()) {
            AnalyticsCalculator.calculateSummary(transactions, startBound, endBound)
        } else {
            val net = totalIncome - totalExpense
            val rate = if (totalIncome > 0L) ((net.toDouble() / totalIncome.toDouble()) * 100.0).coerceIn(-100.0, 100.0) else 0.0
            com.tj.expensetracker.analytics.AnalyticsSummary(
                totalIncomePaise = totalIncome,
                totalExpensePaise = totalExpense,
                netSavingsPaise = net,
                savingsRatePercent = rate
            )
        }
    }

    // Period Comparison
    val (prevStart, prevEnd) = remember(selectedPeriod, startBound, endBound) {
        AnalyticsCalculator.getPreviousPeriodBounds(selectedPeriod, startBound, endBound)
    }
    val previousPeriodTxs = remember(transactions, prevStart, prevEnd) {
        if (prevStart == 0L && prevEnd == 0L) emptyList()
        else transactions.filter { it.timestamp >= prevStart && it.timestamp < prevEnd }
    }
    val comparison = remember(currentPeriodTxs, previousPeriodTxs, startBound, endBound, prevStart, prevEnd) {
        AnalyticsCalculator.calculatePeriodComparison(
            currentPeriodTxs, startBound, endBound,
            previousPeriodTxs, prevStart, prevEnd
        )
    }

    // Weekly Pattern & Monthly Overview
    val weeklyPattern = remember(currentPeriodTxs, startBound, endBound) {
        AnalyticsCalculator.calculateWeeklyPattern(currentPeriodTxs, startBound, endBound)
    }

    val monthlyOverview = remember(transactions) {
        AnalyticsCalculator.calculateMonthlyOverview(transactions, maxMonths = 6)
    }

    // Income & Expense Category breakdowns
    val expenseBreakdown = remember(currentPeriodTxs, categoryExpenses, startBound, endBound) {
        if (transactions.isNotEmpty()) {
            AnalyticsCalculator.calculateCategoryBreakdown(transactions, startBound, endBound, isIncome = false)
        } else {
            val catTotal = categoryExpenses.sumOf { it.totalAmount }
            categoryExpenses.map { item ->
                com.tj.expensetracker.analytics.CategoryAnalyticsItem(
                    category = item.category,
                    totalAmountPaise = item.totalAmount,
                    percentage = if (catTotal > 0) (item.totalAmount.toDouble() / catTotal.toDouble()) * 100.0 else 0.0,
                    transactionCount = 1,
                    isIncome = false
                )
            }
        }
    }

    val incomeBreakdown = remember(currentPeriodTxs, startBound, endBound) {
        if (transactions.isNotEmpty()) {
            AnalyticsCalculator.calculateCategoryBreakdown(transactions, startBound, endBound, isIncome = true)
        } else emptyList()
    }

    if (showDateRangePicker) {
        DatePickerDialog(
            onDismissRequest = { showDateRangePicker = false },
            confirmButton = {
                TextButton(
                    enabled = dateRangePickerState.selectedStartDateMillis != null && dateRangePickerState.selectedEndDateMillis != null,
                    onClick = {
                        val start = dateRangePickerState.selectedStartDateMillis
                        val end = dateRangePickerState.selectedEndDateMillis
                        if (start != null && end != null && end >= start) {
                            onCustomRangeChange(start, end)
                            selectedPeriod = AnalyticsPeriod.CUSTOM
                            showDateRangePicker = false
                        }
                    }
                ) {
                    Text("Apply", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDateRangePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DateRangePicker(
                state = dateRangePickerState,
                modifier = Modifier.height(480.dp),
                title = { Text("Select Date Range", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold) },
                showModeToggle = false
            )
        }
    }

    Scaffold(
        containerColor = if (isGlass) Color.Transparent else MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Analytics & Insights",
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
                actions = {
                    if (onExportReportClick != null) {
                        IconButton(onClick = onExportReportClick) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Export Report",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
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
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 90.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Date Period Selector Dropdown
                    item(key = "period_selector") {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { filterMenuExpanded = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FilterList,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = when (selectedPeriod) {
                                            AnalyticsPeriod.THIS_WEEK -> "Period: This Week"
                                            AnalyticsPeriod.THIS_MONTH -> "Period: This Month"
                                            AnalyticsPeriod.LAST_MONTH -> "Period: Last Month"
                                            AnalyticsPeriod.LAST_3_MONTHS -> "Period: Last 3 Months"
                                            AnalyticsPeriod.LAST_6_MONTHS -> "Period: Last 6 Months"
                                            AnalyticsPeriod.THIS_YEAR -> "Period: This Year"
                                            AnalyticsPeriod.LAST_YEAR -> "Period: Last Year"
                                            AnalyticsPeriod.ALL_TIME -> "Period: All Time"
                                            AnalyticsPeriod.CUSTOM -> "Period: Custom Range"
                                        },
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = filterMenuExpanded,
                                onDismissRequest = { filterMenuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("This Week") },
                                    onClick = {
                                        selectedPeriod = AnalyticsPeriod.THIS_WEEK
                                        onFilterChange(AnalyticsFilter.THIS_MONTH)
                                        filterMenuExpanded = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("This Month") },
                                    onClick = {
                                        selectedPeriod = AnalyticsPeriod.THIS_MONTH
                                        onFilterChange(AnalyticsFilter.THIS_MONTH)
                                        filterMenuExpanded = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Last Month") },
                                    onClick = {
                                        selectedPeriod = AnalyticsPeriod.LAST_MONTH
                                        onFilterChange(AnalyticsFilter.LAST_MONTH)
                                        filterMenuExpanded = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Last 3 Months") },
                                    onClick = {
                                        selectedPeriod = AnalyticsPeriod.LAST_3_MONTHS
                                        filterMenuExpanded = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Last 6 Months") },
                                    onClick = {
                                        selectedPeriod = AnalyticsPeriod.LAST_6_MONTHS
                                        filterMenuExpanded = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("This Year") },
                                    onClick = {
                                        selectedPeriod = AnalyticsPeriod.THIS_YEAR
                                        filterMenuExpanded = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Last Year") },
                                    onClick = {
                                        selectedPeriod = AnalyticsPeriod.LAST_YEAR
                                        filterMenuExpanded = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("All Time") },
                                    onClick = {
                                        selectedPeriod = AnalyticsPeriod.ALL_TIME
                                        onFilterChange(AnalyticsFilter.ALL_TIME)
                                        filterMenuExpanded = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Custom Date Range...") },
                                    onClick = {
                                        filterMenuExpanded = false
                                        showDateRangePicker = true
                                    }
                                )
                            }
                        }
                    }

                    // Financial Summary Metrics Cards Grid
                    item(key = "summary_grid") {
                        AnimatedPopItem(isVisibleInViewport = visibleKeys.contains("summary_grid"), delayMillis = 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FinanceSurface(
                                    visualStyle = visualStyle,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "Total Income",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = CurrencyFormatter.formatInr(summary.totalIncomePaise),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) IncomeGreenDark else IncomeGreen
                                        )
                                    }
                                }

                                FinanceSurface(
                                    visualStyle = visualStyle,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "Total Expense",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = CurrencyFormatter.formatInr(summary.totalExpensePaise),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) ExpenseRedDark else ExpenseRed
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Net Savings & Savings Rate Card
                    item(key = "net_savings") {
                        AnimatedPopItem(isVisibleInViewport = visibleKeys.contains("net_savings"), delayMillis = 100) {
                            FinanceSurface(
                                visualStyle = visualStyle,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (summary.netSavingsPaise >= 0) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                                            contentDescription = null,
                                            tint = if (summary.netSavingsPaise >= 0) (if (isDark) IncomeGreenDark else IncomeGreen) else (if (isDark) ExpenseRedDark else ExpenseRed),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "Net Period Savings / Cash Flow",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = CurrencyFormatter.formatInr(summary.netSavingsPaise),
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (summary.netSavingsPaise >= 0) (if (isDark) IncomeGreenDark else IncomeGreen) else (if (isDark) ExpenseRedDark else ExpenseRed)
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer)
                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "Savings Rate: %.1f%%".format(Locale.US, summary.savingsRatePercent),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Secondary Financial Indicators (Avg Daily Expense & Avg Transaction Value)
                    item(key = "secondary_indicators") {
                        AnimatedPopItem(isVisibleInViewport = visibleKeys.contains("secondary_indicators"), delayMillis = 150) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FinanceSurface(
                                    visualStyle = visualStyle,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = "Avg Daily Expense",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = CurrencyFormatter.formatInr(summary.avgDailyExpensePaise),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                FinanceSurface(
                                    visualStyle = visualStyle,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = "Avg Transaction Value",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = CurrencyFormatter.formatInr(summary.avgTransactionValuePaise),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Period-over-Period Comparison Banner
                    if (prevStart > 0L) {
                        item(key = "period_comparison") {
                            AnimatedPopItem(isVisibleInViewport = visibleKeys.contains("period_comparison"), delayMillis = 200) {
                                FinanceSurface(
                                    visualStyle = visualStyle,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "Period vs Previous Equivalent Period",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        Spacer(modifier = Modifier.height(10.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text("Income Change", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(
                                                    text = "${CurrencyFormatter.formatInr(comparison.incomeChangePaise)} (${"%.1f%%".format(Locale.US, comparison.incomeChangePercent)})",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (comparison.incomeChangePaise >= 0) (if (isDark) IncomeGreenDark else IncomeGreen) else (if (isDark) ExpenseRedDark else ExpenseRed)
                                                )
                                            }

                                            Column(horizontalAlignment = Alignment.End) {
                                                Text("Expense Change", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(
                                                    text = "${CurrencyFormatter.formatInr(comparison.expenseChangePaise)} (${"%.1f%%".format(Locale.US, comparison.expenseChangePercent)})",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (comparison.expenseChangePaise <= 0) (if (isDark) IncomeGreenDark else IncomeGreen) else (if (isDark) ExpenseRedDark else ExpenseRed)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Daily Spending Trend Chart Header & Chart
                    item(key = "daily_trend_header") {
                        Text(
                            text = "Daily Spending Trend",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    item(key = "daily_trend_chart") {
                        AnimatedPopItem(isVisibleInViewport = visibleKeys.contains("daily_trend_chart"), delayMillis = 0) {
                            FinanceSurface(
                                visualStyle = visualStyle,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    SpendingTrendChart(dailyExpenses = dailyExpenses)
                                }
                            }
                        }
                    }

                    // Weekly Pattern Chart
                    if (weeklyPattern.any { it.totalExpensePaise > 0L || it.totalIncomePaise > 0L }) {
                        item(key = "weekly_pattern_chart") {
                            AnimatedPopItem(isVisibleInViewport = visibleKeys.contains("weekly_pattern_chart"), delayMillis = 0) {
                                FinanceSurface(
                                    visualStyle = visualStyle,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        WeeklyPatternChart(weeklyPattern = weeklyPattern)
                                    }
                                }
                            }
                        }
                    }

                    // Monthly Overview Chart
                    if (monthlyOverview.isNotEmpty()) {
                        item(key = "monthly_overview_chart") {
                            AnimatedPopItem(isVisibleInViewport = visibleKeys.contains("monthly_overview_chart"), delayMillis = 0) {
                                FinanceSurface(
                                    visualStyle = visualStyle,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        MonthlyOverviewChart(monthlyOverview = monthlyOverview)
                                    }
                                }
                            }
                        }
                    }

                    // Expense Category Breakdown Header & Chart
                    item(key = "expense_breakdown_header") {
                        Text(
                            text = "Expense Category Breakdown",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    item(key = "expense_breakdown_chart") {
                        AnimatedPopItem(isVisibleInViewport = visibleKeys.contains("expense_breakdown_chart"), delayMillis = 0) {
                            FinanceSurface(
                                visualStyle = visualStyle,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    ExpensePieChart(categoryExpenses = categoryExpenses)
                                }
                            }
                        }
                    }

                    // Expense Category Details List
                    if (expenseBreakdown.isNotEmpty()) {
                        items(
                            items = expenseBreakdown,
                            key = { "exp_${it.category}" }
                        ) { item ->
                            AnimatedPopItem(
                                isVisibleInViewport = visibleKeys.contains("exp_${item.category}"),
                                delayMillis = 0
                            ) {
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
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = CategoryConfig.getCategoryIcon(item.category),
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = item.category,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = String.format(Locale.US, "%.1f%% • %d transactions", item.percentage, item.transactionCount),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }

                                        Text(
                                            text = CurrencyFormatter.formatInr(item.totalAmountPaise),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Income Category Analysis
                    if (incomeBreakdown.isNotEmpty()) {
                        item(key = "income_distribution_header") {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Income Category Distribution",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        items(
                            items = incomeBreakdown,
                            key = { "inc_${it.category}" }
                        ) { item ->
                            AnimatedPopItem(
                                isVisibleInViewport = visibleKeys.contains("inc_${item.category}"),
                                delayMillis = 0
                            ) {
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
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = CategoryConfig.getCategoryIcon(item.category),
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = item.category,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = String.format(Locale.US, "%.1f%% of total income", item.percentage),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }

                                        Text(
                                            text = "+${CurrencyFormatter.formatInr(item.totalAmountPaise)}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) IncomeGreenDark else IncomeGreen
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
}

@Composable
fun WeeklyPatternChart(
    weeklyPattern: List<DayOfWeekPatternPoint>,
    modifier: Modifier = Modifier
) {
    val maxExp = (weeklyPattern.maxOfOrNull { it.totalExpensePaise } ?: 1L).coerceAtLeast(1L)

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Weekly Spending Pattern (Mon - Sun)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            weeklyPattern.forEach { point ->
                val barRatio = (point.totalExpensePaise.toFloat() / maxExp.toFloat()).coerceIn(0.05f, 1f)
                val isPeak = point.totalExpensePaise == maxExp && maxExp > 0L

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    if (point.totalExpensePaise > 0L) {
                        Text(
                            text = CurrencyFormatter.formatInr(point.totalExpensePaise, includeSymbol = false),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isPeak) TerracottaRed else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                    }

                    Box(
                        modifier = Modifier
                            .width(20.dp)
                            .height((100 * barRatio).dp)
                            .shadow(if (isPeak) 6.dp else 2.dp, CircleShape)
                            .clip(CircleShape)
                            .background(
                                if (isPeak) TerracottaRed else MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                            )
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = point.dayName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isPeak) FontWeight.Bold else FontWeight.Medium,
                        color = if (isPeak) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun MonthlyOverviewChart(
    monthlyOverview: List<MonthlyOverviewPoint>,
    modifier: Modifier = Modifier
) {
    val maxVal = (monthlyOverview.flatMap { listOf(it.totalIncomePaise, it.totalExpensePaise) }.maxOfOrNull { it } ?: 1L).coerceAtLeast(1L)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Monthly Financial Overview",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(SageGreen))
                    Text("Income", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(TerracottaRed))
                    Text("Expense", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            monthlyOverview.forEach { month ->
                val incRatio = (month.totalIncomePaise.toFloat() / maxVal.toFloat()).coerceIn(0.04f, 1f)
                val expRatio = (month.totalExpensePaise.toFloat() / maxVal.toFloat()).coerceIn(0.04f, 1f)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.weight(1f)
                    ) {
                        // Income Bar
                        Box(
                            modifier = Modifier
                                .width(12.dp)
                                .height((110 * incRatio).dp)
                                .shadow(3.dp, CircleShape)
                                .clip(CircleShape)
                                .background(SageGreen)
                        )
                        // Expense Bar
                        Box(
                            modifier = Modifier
                                .width(12.dp)
                                .height((110 * expRatio).dp)
                                .shadow(3.dp, CircleShape)
                                .clip(CircleShape)
                                .background(TerracottaRed)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = month.monthLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
