package com.tj.expensetracker

import com.tj.expensetracker.analytics.AnalyticsCalculator
import com.tj.expensetracker.analytics.AnalyticsPeriod
import com.tj.expensetracker.data.entity.TransactionEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnalyticsCalculatorTest {

    private val sampleTxs = listOf(
        TransactionEntity(id = 1, amount = 100000L, type = "Income", timestamp = 1000000000000L, category = "Salary", account = "Bank", note = null),
        TransactionEntity(id = 2, amount = 20000L, type = "Expense", timestamp = 1000000000000L, category = "Food", account = "Cash", note = null),
        TransactionEntity(id = 3, amount = 30000L, type = "Expense", timestamp = 1000000000000L, category = "Travel", account = "UPI", note = null),
        TransactionEntity(id = 4, amount = 10000L, type = "Expense", timestamp = 1000000000000L, category = "Food", account = "Cash", note = null)
    )

    @Test
    fun testCalculateSummary_normalValues() {
        val summary = AnalyticsCalculator.calculateSummary(sampleTxs, 0L, Long.MAX_VALUE)
        assertEquals(100000L, summary.totalIncomePaise)
        assertEquals(60000L, summary.totalExpensePaise)
        assertEquals(40000L, summary.netSavingsPaise)
        assertEquals(40.0, summary.savingsRatePercent, 0.001)
        assertEquals(1, summary.incomeTransactionCount)
        assertEquals(3, summary.expenseTransactionCount)
        assertEquals(20000L, summary.avgTransactionValuePaise)
    }

    @Test
    fun testCalculateSummary_zeroIncome_noNaNOrInfinity() {
        val expenseOnly = sampleTxs.filter { it.type == "Expense" }
        val summary = AnalyticsCalculator.calculateSummary(expenseOnly, 0L, Long.MAX_VALUE)
        assertEquals(0L, summary.totalIncomePaise)
        assertEquals(60000L, summary.totalExpensePaise)
        assertEquals(-60000L, summary.netSavingsPaise)
        assertEquals(0.0, summary.savingsRatePercent, 0.001)
        assertFalse(summary.savingsRatePercent.isNaN())
        assertFalse(summary.savingsRatePercent.isInfinite())
    }

    @Test
    fun testCalculateSummary_emptyTransactions() {
        val summary = AnalyticsCalculator.calculateSummary(emptyList(), 0L, Long.MAX_VALUE)
        assertEquals(0L, summary.totalIncomePaise)
        assertEquals(0L, summary.totalExpensePaise)
        assertEquals(0L, summary.netSavingsPaise)
        assertEquals(0.0, summary.savingsRatePercent, 0.001)
        assertEquals(0L, summary.avgTransactionValuePaise)
    }

    @Test
    fun testCategoryBreakdown() {
        val expenseBreakdown = AnalyticsCalculator.calculateCategoryBreakdown(sampleTxs, 0L, Long.MAX_VALUE, isIncome = false)
        assertEquals(2, expenseBreakdown.size)

        val food = expenseBreakdown.first { it.category == "Food" }
        assertEquals(30000L, food.totalAmountPaise)
        assertEquals(50.0, food.percentage, 0.001)
        assertEquals(2, food.transactionCount)

        val totalPercentage = expenseBreakdown.sumOf { it.percentage }
        assertEquals(100.0, totalPercentage, 0.001)
    }

    @Test
    fun testCalculateWeeklyPattern() {
        val pattern = AnalyticsCalculator.calculateWeeklyPattern(sampleTxs, 0L, Long.MAX_VALUE)
        assertEquals(7, pattern.size)
        val names = pattern.map { it.dayName }
        assertEquals(listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"), names)
    }

    @Test
    fun testCalculateMonthlyOverview() {
        val monthly = AnalyticsCalculator.calculateMonthlyOverview(sampleTxs, maxMonths = 6)
        assertEquals(1, monthly.size)
        assertEquals(100000L, monthly.first().totalIncomePaise)
        assertEquals(60000L, monthly.first().totalExpensePaise)
        assertEquals(40000L, monthly.first().netChangePaise)
    }

    @Test
    fun testPeriodComparison() {
        val currentTxs = listOf(
            TransactionEntity(id = 1, amount = 200000L, type = "Income", timestamp = 2000L, category = "Salary", account = "Bank", note = null),
            TransactionEntity(id = 2, amount = 100000L, type = "Expense", timestamp = 2000L, category = "Food", account = "Cash", note = null)
        )
        val previousTxs = listOf(
            TransactionEntity(id = 3, amount = 100000L, type = "Income", timestamp = 1000L, category = "Salary", account = "Bank", note = null),
            TransactionEntity(id = 4, amount = 50000L, type = "Expense", timestamp = 1000L, category = "Food", account = "Cash", note = null)
        )

        val comp = AnalyticsCalculator.calculatePeriodComparison(
            currentTxs, 1500L, 2500L,
            previousTxs, 500L, 1500L
        )

        assertEquals(100000L, comp.incomeChangePaise)
        assertEquals(100.0, comp.incomeChangePercent, 0.001)
        assertEquals(50000L, comp.expenseChangePaise)
        assertEquals(100.0, comp.expenseChangePercent, 0.001)
        assertEquals(50000L, comp.netSavingsChangePaise)
    }

    @Test
    fun testPeriodComparison_zeroPrevious_noInfinity() {
        val currentTxs = listOf(
            TransactionEntity(id = 1, amount = 200000L, type = "Income", timestamp = 2000L, category = "Salary", account = "Bank", note = null)
        )

        val comp = AnalyticsCalculator.calculatePeriodComparison(
            currentTxs, 1500L, 2500L,
            emptyList(), 500L, 1500L
        )

        assertEquals(200000L, comp.incomeChangePaise)
        assertEquals(0.0, comp.incomeChangePercent, 0.001)
        assertFalse(comp.incomeChangePercent.isInfinite())
    }

    @Test
    fun testDateRangeBounds() {
        val (start, end) = AnalyticsCalculator.getDateRangeBounds(AnalyticsPeriod.THIS_MONTH)
        assertTrue(start > 0L)
        assertTrue(end > start)
    }
}
