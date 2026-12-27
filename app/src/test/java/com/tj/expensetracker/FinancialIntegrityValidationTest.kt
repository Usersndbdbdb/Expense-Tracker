package com.tj.expensetracker

import com.tj.expensetracker.analytics.AnalyticsCalculator
import com.tj.expensetracker.data.entity.TransactionEntity
import com.tj.expensetracker.data.entity.TransferEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class FinancialIntegrityValidationTest {

    @Test
    fun testRealWorldFinancialIntegrity_scenario1() {
        val openingBalancePaise = 1000000L // ₹10,000.00

        val transactions = listOf(
            TransactionEntity(id = 1, amount = 500000L, type = "Income", timestamp = 1000L, category = "Salary", account = "Bank", note = null),
            TransactionEntity(id = 2, amount = 200000L, type = "Expense", timestamp = 2000L, category = "Food", account = "Bank", note = null)
        )

        val transfers = listOf(
            TransferEntity(id = 1, fromAccount = "Bank", toAccount = "Cash", amountPaise = 100000L, timestamp = 3000L),
            TransferEntity(id = 2, fromAccount = "UPI", toAccount = "Bank", amountPaise = 50000L, timestamp = 4000L)
        )

        // Calculate Analytics Summary
        val summary = AnalyticsCalculator.calculateSummary(transactions, 0L, Long.MAX_VALUE)

        assertEquals(500000L, summary.totalIncomePaise) // ₹5,000
        assertEquals(200000L, summary.totalExpensePaise) // ₹2,000
        assertEquals(300000L, summary.netSavingsPaise) // ₹3,000
        assertEquals(60.0, summary.savingsRatePercent, 0.001) // 60.0%

        // Calculate Account Specific Balance Movement
        val accountIncome = transactions.filter { it.type == "Income" && it.account == "Bank" }.sumOf { it.amount }
        val accountExpense = transactions.filter { it.type == "Expense" && it.account == "Bank" }.sumOf { it.amount }
        val transfersOut = transfers.filter { it.fromAccount == "Bank" }.sumOf { it.amountPaise }
        val transfersIn = transfers.filter { it.toAccount == "Bank" }.sumOf { it.amountPaise }

        val netBankBalance = openingBalancePaise + accountIncome - accountExpense + transfersIn - transfersOut
        assertEquals(1250000L, netBankBalance) // ₹12,500.00
    }

    @Test
    fun testLargeAmountOverflowSafety() {
        val largeIncome = 900000000000000L // ₹9 Trillion in paise
        val largeExpense = 100000000000000L // ₹1 Trillion in paise

        val transactions = listOf(
            TransactionEntity(id = 1, amount = largeIncome, type = "Income", timestamp = 1000L, category = "Salary", account = "Bank", note = null),
            TransactionEntity(id = 2, amount = largeExpense, type = "Expense", timestamp = 2000L, category = "Property", account = "Bank", note = null)
        )

        val summary = AnalyticsCalculator.calculateSummary(transactions, 0L, Long.MAX_VALUE)

        assertEquals(largeIncome, summary.totalIncomePaise)
        assertEquals(largeExpense, summary.totalExpensePaise)
        assertEquals(800000000000000L, summary.netSavingsPaise)
        assertFalse(summary.savingsRatePercent.isNaN())
        assertFalse(summary.savingsRatePercent.isInfinite())
    }
}
