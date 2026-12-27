package com.tj.expensetracker

import com.tj.expensetracker.data.dao.BalanceDao
import com.tj.expensetracker.data.dao.TransactionDao
import com.tj.expensetracker.data.entity.BalanceEntity
import com.tj.expensetracker.data.entity.CategoryExpense
import com.tj.expensetracker.data.entity.TransactionEntity
import com.tj.expensetracker.data.repository.TransactionRepository
import com.tj.expensetracker.viewmodel.TransactionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var viewModel: TransactionViewModel
    private val transactionsFlow = MutableStateFlow<List<TransactionEntity>>(emptyList())
    private val balanceFlow = MutableStateFlow<BalanceEntity?>(null)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        val fakeTransactionDao = object : TransactionDao {
            override suspend fun insertTransaction(transaction: TransactionEntity) {
                val current = transactionsFlow.value.toMutableList()
                current.add(transaction)
                transactionsFlow.value = current
            }

            override suspend fun updateTransaction(transaction: TransactionEntity) {
                val current = transactionsFlow.value.toMutableList()
                val idx = current.indexOfFirst { it.id == transaction.id }
                if (idx != -1) {
                    current[idx] = transaction
                    transactionsFlow.value = current
                }
            }

            override suspend fun deleteTransaction(transaction: TransactionEntity) {
                val current = transactionsFlow.value.toMutableList()
                current.removeAll { it.id == transaction.id }
                transactionsFlow.value = current
            }

            override fun getAllTransactions(): Flow<List<TransactionEntity>> = transactionsFlow.asStateFlow()
            override suspend fun insertTransactions(transactions: List<TransactionEntity>) {}
            override suspend fun deleteAllTransactions() { transactionsFlow.value = emptyList() }
            override suspend fun getTransactionsForBackup(): List<TransactionEntity> = transactionsFlow.value
            override fun getTotalIncome(): Flow<Long> = MutableStateFlow(0L)
            override fun getTotalExpense(): Flow<Long> = MutableStateFlow(0L)
            override fun getExpenseByCategory(): Flow<List<CategoryExpense>> = MutableStateFlow(emptyList())
            override fun getExpenseTransactionsBetween(startTime: Long, endTime: Long): Flow<List<TransactionEntity>> = MutableStateFlow(emptyList())
            override fun getIncomeBetween(startTime: Long, endTime: Long): Flow<Long> = MutableStateFlow(0L)
            override fun getExpenseBetween(startTime: Long, endTime: Long): Flow<Long> = MutableStateFlow(0L)
            override fun getExpenseByCategoryBetween(startTime: Long, endTime: Long): Flow<List<CategoryExpense>> = MutableStateFlow(emptyList())
        }

        val fakeBalanceDao = object : BalanceDao {
            override fun getBalance(): Flow<BalanceEntity?> = balanceFlow.asStateFlow()
            override suspend fun setBalance(balance: BalanceEntity) { balanceFlow.value = balance }
            override suspend fun addToBalance(amount: Long) {
                val cur = balanceFlow.value?.amount ?: 0L
                balanceFlow.value = BalanceEntity(id = 1, amount = cur + amount)
            }
            override suspend fun subtractFromBalance(amount: Long) {
                val cur = balanceFlow.value?.amount ?: 0L
                balanceFlow.value = BalanceEntity(id = 1, amount = cur - amount)
            }
            override suspend fun clearBalance() { balanceFlow.value = null }
        }

        val repository = TransactionRepository(fakeTransactionDao, fakeBalanceDao)
        viewModel = TransactionViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testAddAndUpdateTransaction() = runTest {
        viewModel.addTransaction(amount = 50000L, type = "Expense", category = "Food", account = "Cash", note = "Lunch")

        val listAfterAdd = transactionsFlow.value
        assertEquals(1, listAfterAdd.size)
        val inserted = listAfterAdd.first()
        assertEquals(50000L, inserted.amount)
        assertEquals("Food", inserted.category)

        // Test updating transaction
        viewModel.updateTransaction(
            id = inserted.id,
            amount = 75000L,
            type = "Expense",
            category = "Groceries",
            account = "UPI",
            note = "Weekly groceries",
            timestamp = inserted.timestamp
        )

        val listAfterUpdate = transactionsFlow.value
        assertEquals(1, listAfterUpdate.size)
        val updated = listAfterUpdate.first()
        assertEquals(inserted.id, updated.id)
        assertEquals(75000L, updated.amount)
        assertEquals("Groceries", updated.category)
        assertEquals("UPI", updated.account)
        assertEquals("Weekly groceries", updated.note)
    }

    @Test
    fun testFilterUpdates() {
        viewModel.setSearchQuery("Travel")
        assertEquals("Travel", viewModel.transactionFilter.value.searchQuery)

        viewModel.setTypeFilter("Expense")
        assertEquals("Expense", viewModel.transactionFilter.value.typeFilter)

        viewModel.setCategoryFilter("Food")
        assertEquals("Food", viewModel.transactionFilter.value.categoryFilter)

        viewModel.setAccountFilter("UPI")
        assertEquals("UPI", viewModel.transactionFilter.value.accountFilter)

        assertTrue(viewModel.transactionFilter.value.isFiltered())

        viewModel.resetFilters()
        assertFalse(viewModel.transactionFilter.value.isFiltered())
        assertEquals("", viewModel.transactionFilter.value.searchQuery)
        assertEquals("All", viewModel.transactionFilter.value.typeFilter)
    }
}
