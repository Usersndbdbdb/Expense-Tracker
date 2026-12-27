package com.tj.expensetracker.analytics

import com.tj.expensetracker.data.entity.TransactionEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object AnalyticsCalculator {

    fun calculateSummary(
        transactions: List<TransactionEntity>,
        startDate: Long,
        endDate: Long
    ): AnalyticsSummary {
        val filtered = if (startDate == 0L && endDate == Long.MAX_VALUE) {
            transactions
        } else {
            transactions.filter { it.timestamp >= startDate && it.timestamp < endDate }
        }

        val incomeTransactions = filtered.filter { it.type == "Income" }
        val expenseTransactions = filtered.filter { it.type == "Expense" }

        val totalIncome = incomeTransactions.sumOf { it.amount }
        val totalExpense = expenseTransactions.sumOf { it.amount }
        val netSavings = totalIncome - totalExpense

        val savingsRate = if (totalIncome > 0L) {
            ((netSavings.toDouble() / totalIncome.toDouble()) * 100.0).coerceIn(-1000.0, 100.0)
        } else {
            0.0
        }

        val daysInPeriod = calculateDaysInPeriod(startDate, endDate, filtered)
        val avgDailyExpense = if (daysInPeriod > 0) totalExpense / daysInPeriod else 0L
        val avgTransactionValue = if (expenseTransactions.isNotEmpty()) totalExpense / expenseTransactions.size else 0L

        return AnalyticsSummary(
            totalIncomePaise = totalIncome,
            totalExpensePaise = totalExpense,
            netSavingsPaise = netSavings,
            savingsRatePercent = savingsRate,
            avgDailyExpensePaise = avgDailyExpense,
            avgTransactionValuePaise = avgTransactionValue,
            incomeTransactionCount = incomeTransactions.size,
            expenseTransactionCount = expenseTransactions.size,
            totalDaysInPeriod = daysInPeriod
        )
    }

    fun calculatePeriodComparison(
        currentTransactions: List<TransactionEntity>,
        currentStart: Long,
        currentEnd: Long,
        previousTransactions: List<TransactionEntity>,
        previousStart: Long,
        previousEnd: Long
    ): PeriodComparisonResult {
        val currSummary = calculateSummary(currentTransactions, currentStart, currentEnd)
        val prevSummary = calculateSummary(previousTransactions, previousStart, previousEnd)

        val incomeChange = currSummary.totalIncomePaise - prevSummary.totalIncomePaise
        val incomeChangePercent = if (prevSummary.totalIncomePaise > 0L) {
            (incomeChange.toDouble() / prevSummary.totalIncomePaise.toDouble()) * 100.0
        } else 0.0

        val expenseChange = currSummary.totalExpensePaise - prevSummary.totalExpensePaise
        val expenseChangePercent = if (prevSummary.totalExpensePaise > 0L) {
            (expenseChange.toDouble() / prevSummary.totalExpensePaise.toDouble()) * 100.0
        } else 0.0

        val netSavingsChange = currSummary.netSavingsPaise - prevSummary.netSavingsPaise

        return PeriodComparisonResult(
            currentPeriodIncomePaise = currSummary.totalIncomePaise,
            previousPeriodIncomePaise = prevSummary.totalIncomePaise,
            incomeChangePaise = incomeChange,
            incomeChangePercent = incomeChangePercent,
            currentPeriodExpensePaise = currSummary.totalExpensePaise,
            previousPeriodExpensePaise = prevSummary.totalExpensePaise,
            expenseChangePaise = expenseChange,
            expenseChangePercent = expenseChangePercent,
            currentPeriodNetSavingsPaise = currSummary.netSavingsPaise,
            previousPeriodNetSavingsPaise = prevSummary.netSavingsPaise,
            netSavingsChangePaise = netSavingsChange
        )
    }

    fun calculateCategoryBreakdown(
        transactions: List<TransactionEntity>,
        startDate: Long,
        endDate: Long,
        isIncome: Boolean
    ): List<CategoryAnalyticsItem> {
        val typeStr = if (isIncome) "Income" else "Expense"
        val filtered = transactions.filter {
            it.type == typeStr && (startDate == 0L || (it.timestamp >= startDate && it.timestamp < endDate))
        }

        val totalTypeAmount = filtered.sumOf { it.amount }
        if (totalTypeAmount <= 0L) return emptyList()

        return filtered
            .groupBy { it.category }
            .map { (cat, txs) ->
                val catTotal = txs.sumOf { it.amount }
                val pct = (catTotal.toDouble() / totalTypeAmount.toDouble()) * 100.0
                CategoryAnalyticsItem(
                    category = cat,
                    totalAmountPaise = catTotal,
                    percentage = pct,
                    transactionCount = txs.size,
                    isIncome = isIncome
                )
            }
            .sortedByDescending { it.totalAmountPaise }
    }

    fun calculatePeriodTrend(
        transactions: List<TransactionEntity>,
        startDate: Long,
        endDate: Long
    ): List<PeriodTrendPoint> {
        val filtered = transactions.filter {
            startDate == 0L || (it.timestamp >= startDate && it.timestamp < endDate)
        }
        if (filtered.isEmpty()) return emptyList()

        val grouped = filtered.groupBy { tx ->
            val cal = Calendar.getInstance().apply {
                timeInMillis = tx.timestamp
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            cal.timeInMillis
        }.toSortedMap()

        val dateFormat = SimpleDateFormat("dd MMM", Locale.getDefault())

        return grouped.map { (dayStart, dayTxs) ->
            val inc = dayTxs.filter { it.type == "Income" }.sumOf { it.amount }
            val exp = dayTxs.filter { it.type == "Expense" }.sumOf { it.amount }
            PeriodTrendPoint(
                label = dateFormat.format(Date(dayStart)),
                incomePaise = inc,
                expensePaise = exp,
                timestamp = dayStart
            )
        }
    }

    fun calculateWeeklyPattern(
        transactions: List<TransactionEntity>,
        startDate: Long,
        endDate: Long
    ): List<DayOfWeekPatternPoint> {
        val filtered = transactions.filter {
            startDate == 0L || (it.timestamp >= startDate && it.timestamp < endDate)
        }

        val daysMap = listOf(
            Calendar.MONDAY to "Mon",
            Calendar.TUESDAY to "Tue",
            Calendar.WEDNESDAY to "Wed",
            Calendar.THURSDAY to "Thu",
            Calendar.FRIDAY to "Fri",
            Calendar.SATURDAY to "Sat",
            Calendar.SUNDAY to "Sun"
        )

        val cal = Calendar.getInstance()
        val dayGrouped = filtered.groupBy { tx ->
            cal.timeInMillis = tx.timestamp
            cal.get(Calendar.DAY_OF_WEEK)
        }

        return daysMap.map { (dayOfWeek, name) ->
            val txs = dayGrouped[dayOfWeek] ?: emptyList()
            val exp = txs.filter { it.type == "Expense" }.sumOf { it.amount }
            val inc = txs.filter { it.type == "Income" }.sumOf { it.amount }
            DayOfWeekPatternPoint(
                dayName = name,
                dayOfWeek = dayOfWeek,
                totalExpensePaise = exp,
                totalIncomePaise = inc,
                transactionCount = txs.size
            )
        }
    }

    fun calculateMonthlyOverview(
        transactions: List<TransactionEntity>,
        maxMonths: Int = 6
    ): List<MonthlyOverviewPoint> {
        if (transactions.isEmpty()) return emptyList()

        val cal = Calendar.getInstance()
        val monthGrouped = transactions.groupBy { tx ->
            cal.timeInMillis = tx.timestamp
            val year = cal.get(Calendar.YEAR)
            val month = cal.get(Calendar.MONTH)
            year * 100 + month
        }.toSortedMap()

        val monthFormat = SimpleDateFormat("MMM yyyy", Locale.getDefault())

        return monthGrouped.map { (key, txs) ->
            val year = key / 100
            val month = key % 100
            cal.set(Calendar.YEAR, year)
            cal.set(Calendar.MONTH, month)
            cal.set(Calendar.DAY_OF_MONTH, 1)

            val inc = txs.filter { it.type == "Income" }.sumOf { it.amount }
            val exp = txs.filter { it.type == "Expense" }.sumOf { it.amount }

            MonthlyOverviewPoint(
                monthLabel = monthFormat.format(cal.time),
                year = year,
                month = month,
                totalIncomePaise = inc,
                totalExpensePaise = exp,
                netChangePaise = inc - exp
            )
        }.takeLast(maxMonths)
    }

    fun getDateRangeBounds(
        period: AnalyticsPeriod,
        customStart: Long? = null,
        customEnd: Long? = null
    ): Pair<Long, Long> {
        val cal = Calendar.getInstance()

        return when (period) {
            AnalyticsPeriod.THIS_WEEK -> {
                cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
                setStartOfDay(cal)
                val start = cal.timeInMillis
                cal.add(Calendar.WEEK_OF_YEAR, 1)
                Pair(start, cal.timeInMillis)
            }
            AnalyticsPeriod.THIS_MONTH -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                setStartOfDay(cal)
                val start = cal.timeInMillis
                cal.add(Calendar.MONTH, 1)
                Pair(start, cal.timeInMillis)
            }
            AnalyticsPeriod.LAST_MONTH -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                setStartOfDay(cal)
                cal.add(Calendar.MONTH, -1)
                val start = cal.timeInMillis
                cal.add(Calendar.MONTH, 1)
                Pair(start, cal.timeInMillis)
            }
            AnalyticsPeriod.LAST_3_MONTHS -> {
                setStartOfDay(cal)
                val end = cal.timeInMillis + (24 * 60 * 60 * 1000L)
                cal.add(Calendar.MONTH, -3)
                Pair(cal.timeInMillis, end)
            }
            AnalyticsPeriod.LAST_6_MONTHS -> {
                setStartOfDay(cal)
                val end = cal.timeInMillis + (24 * 60 * 60 * 1000L)
                cal.add(Calendar.MONTH, -6)
                Pair(cal.timeInMillis, end)
            }
            AnalyticsPeriod.THIS_YEAR -> {
                cal.set(Calendar.DAY_OF_YEAR, 1)
                setStartOfDay(cal)
                val start = cal.timeInMillis
                cal.add(Calendar.YEAR, 1)
                Pair(start, cal.timeInMillis)
            }
            AnalyticsPeriod.LAST_YEAR -> {
                cal.set(Calendar.DAY_OF_YEAR, 1)
                setStartOfDay(cal)
                cal.add(Calendar.YEAR, -1)
                val start = cal.timeInMillis
                cal.add(Calendar.YEAR, 1)
                Pair(start, cal.timeInMillis)
            }
            AnalyticsPeriod.ALL_TIME -> Pair(0L, Long.MAX_VALUE)
            AnalyticsPeriod.CUSTOM -> {
                if (customStart != null && customEnd != null && customEnd >= customStart) {
                    val start = localDayStart(customStart)
                    val endCal = Calendar.getInstance().apply {
                        timeInMillis = localDayStart(customEnd)
                        add(Calendar.DAY_OF_MONTH, 1)
                    }
                    Pair(start, endCal.timeInMillis)
                } else {
                    Pair(0L, Long.MAX_VALUE)
                }
            }
        }
    }

    fun getPreviousPeriodBounds(period: AnalyticsPeriod, currentStart: Long, currentEnd: Long): Pair<Long, Long> {
        if (currentStart == 0L || currentEnd == Long.MAX_VALUE) {
            return Pair(0L, 0L)
        }
        val duration = currentEnd - currentStart
        val prevEnd = currentStart
        val prevStart = currentStart - duration
        return Pair(prevStart, prevEnd)
    }

    private fun calculateDaysInPeriod(start: Long, end: Long, filtered: List<TransactionEntity>): Int {
        if (start == 0L || end == Long.MAX_VALUE) {
            if (filtered.isEmpty()) return 1
            val minTime = filtered.minOf { it.timestamp }
            val maxTime = filtered.maxOf { it.timestamp }
            val diff = (maxTime - minTime) / (24 * 60 * 60 * 1000L)
            return maxOf(1, diff.toInt() + 1)
        }
        val diff = (end - start) / (24 * 60 * 60 * 1000L)
        return maxOf(1, diff.toInt())
    }

    private fun setStartOfDay(cal: Calendar) {
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
    }

    private fun localDayStart(dateMillis: Long): Long {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = dateMillis
        }
        return Calendar.getInstance().apply {
            clear()
            set(
                utc.get(Calendar.YEAR),
                utc.get(Calendar.MONTH),
                utc.get(Calendar.DAY_OF_MONTH),
                0, 0, 0
            )
        }.timeInMillis
    }
}
