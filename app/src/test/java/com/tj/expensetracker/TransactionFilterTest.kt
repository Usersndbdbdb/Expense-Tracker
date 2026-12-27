package com.tj.expensetracker

import com.tj.expensetracker.data.entity.DateFilterOption
import com.tj.expensetracker.data.entity.TransactionEntity
import com.tj.expensetracker.data.entity.TransactionFilter
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class TransactionFilterTest {

    private val sampleTransactions = listOf(
        TransactionEntity(id = 1, amount = 50000, type = "Expense", timestamp = System.currentTimeMillis(), category = "Food", account = "Cash", note = "Lunch at McDonald's"),
        TransactionEntity(id = 2, amount = 250000, type = "Expense", timestamp = System.currentTimeMillis(), category = "Travel", account = "UPI", note = "Flight ticket to Mumbai"),
        TransactionEntity(id = 3, amount = 1000000, type = "Income", timestamp = System.currentTimeMillis(), category = "Salary", account = "Bank", note = "Monthly salary payment"),
        TransactionEntity(id = 4, amount = 15000, type = "Expense", timestamp = System.currentTimeMillis(), category = "Bills", account = "UPI", note = "Electricity bill")
    )

    @Test
    fun testSearchQuery_matchesNoteCategoryAccountType() {
        val filterByNote = TransactionFilter(searchQuery = "mcdonald")
        assertTrue(filterByNote.matches(sampleTransactions[0]))
        assertFalse(filterByNote.matches(sampleTransactions[1]))

        val filterByCategory = TransactionFilter(searchQuery = "travel")
        assertTrue(filterByCategory.matches(sampleTransactions[1]))

        val filterByAccount = TransactionFilter(searchQuery = "bank")
        assertTrue(filterByAccount.matches(sampleTransactions[2]))

        val filterByType = TransactionFilter(searchQuery = "income")
        assertTrue(filterByType.matches(sampleTransactions[2]))
        assertFalse(filterByType.matches(sampleTransactions[0]))
    }

    @Test
    fun testTypeFilter_incomeAndExpense() {
        val filterIncome = TransactionFilter(typeFilter = "Income")
        assertTrue(filterIncome.matches(sampleTransactions[2]))
        assertFalse(filterIncome.matches(sampleTransactions[0]))

        val filterExpense = TransactionFilter(typeFilter = "Expense")
        assertTrue(filterExpense.matches(sampleTransactions[0]))
        assertFalse(filterExpense.matches(sampleTransactions[2]))
    }

    @Test
    fun testCategoryFilter() {
        val filterFood = TransactionFilter(categoryFilter = "Food")
        assertTrue(filterFood.matches(sampleTransactions[0]))
        assertFalse(filterFood.matches(sampleTransactions[1]))
    }

    @Test
    fun testAccountFilter() {
        val filterUpi = TransactionFilter(accountFilter = "UPI")
        assertTrue(filterUpi.matches(sampleTransactions[1]))
        assertTrue(filterUpi.matches(sampleTransactions[3]))
        assertFalse(filterUpi.matches(sampleTransactions[0]))
    }

    @Test
    fun testAmountRangeFilter() {
        val filterRange = TransactionFilter(minAmountPaise = 20000L, maxAmountPaise = 300000L)
        assertTrue(filterRange.matches(sampleTransactions[0])) // 50000
        assertTrue(filterRange.matches(sampleTransactions[1])) // 250000
        assertFalse(filterRange.matches(sampleTransactions[2])) // 1000000 (too high)
        assertFalse(filterRange.matches(sampleTransactions[3])) // 15000 (too low)
    }

    @Test
    fun testCombinedFilter() {
        val combined = TransactionFilter(
            typeFilter = "Expense",
            accountFilter = "UPI",
            minAmountPaise = 100000L
        )
        assertTrue(combined.matches(sampleTransactions[1])) // Expense, UPI, 250000
        assertFalse(combined.matches(sampleTransactions[3])) // Expense, UPI, but 15000 (< 100000)
    }

    @Test
    fun testIsFilteredState() {
        assertFalse(TransactionFilter().isFiltered())
        assertTrue(TransactionFilter(searchQuery = "test").isFiltered())
        assertTrue(TransactionFilter(typeFilter = "Income").isFiltered())
        assertTrue(TransactionFilter(categoryFilter = "Food").isFiltered())
        assertTrue(TransactionFilter(accountFilter = "Cash").isFiltered())
        assertTrue(TransactionFilter(minAmountPaise = 100L).isFiltered())
    }
}
