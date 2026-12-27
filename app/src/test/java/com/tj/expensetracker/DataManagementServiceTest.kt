package com.tj.expensetracker

import com.tj.expensetracker.data.dao.BalanceDao
import com.tj.expensetracker.data.dao.TransactionDao
import com.tj.expensetracker.data.database.AppDatabase
import com.tj.expensetracker.data.entity.BalanceEntity
import com.tj.expensetracker.data.entity.CategoryExpense
import com.tj.expensetracker.data.entity.TransactionEntity
import com.tj.expensetracker.data.repository.DataManagementService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.ByteArrayInputStream

class DataManagementServiceTest {

    private lateinit var dataManagementService: DataManagementService

    @Before
    fun setUp() {
        val dummyTransactionDao = object : TransactionDao {
            override suspend fun insertTransaction(transaction: TransactionEntity) {}
            override suspend fun updateTransaction(transaction: TransactionEntity) {}
            override suspend fun insertTransactions(transactions: List<TransactionEntity>) {}
            override suspend fun deleteAllTransactions() {}
            override suspend fun getTransactionsForBackup(): List<TransactionEntity> = emptyList()
            override fun getAllTransactions(): Flow<List<TransactionEntity>> = emptyFlow()
            override suspend fun deleteTransaction(transaction: TransactionEntity) {}
            override fun getTotalIncome(): Flow<Long> = emptyFlow()
            override fun getTotalExpense(): Flow<Long> = emptyFlow()
            override fun getExpenseByCategory(): Flow<List<CategoryExpense>> = emptyFlow()
            override fun getExpenseTransactionsBetween(startTime: Long, endTime: Long): Flow<List<TransactionEntity>> = emptyFlow()
            override fun getIncomeBetween(startTime: Long, endTime: Long): Flow<Long> = emptyFlow()
            override fun getExpenseBetween(startTime: Long, endTime: Long): Flow<Long> = emptyFlow()
            override fun getExpenseByCategoryBetween(startTime: Long, endTime: Long): Flow<List<CategoryExpense>> = emptyFlow()
        }

        val dummyBalanceDao = object : BalanceDao {
            override fun getBalance(): Flow<BalanceEntity?> = emptyFlow()
            override suspend fun setBalance(balance: BalanceEntity) {}
            override suspend fun addToBalance(amount: Long) {}
            override suspend fun subtractFromBalance(amount: Long) {}
            override suspend fun clearBalance() {}
        }

        @Suppress("DEPRECATION")
        val dummyDatabase = object : AppDatabase() {
            override fun transactionDao(): TransactionDao = dummyTransactionDao
            override fun balanceDao(): BalanceDao = dummyBalanceDao
            override fun budgetDao(): com.tj.expensetracker.data.dao.BudgetDao = throw NotImplementedError()
            override fun savingsGoalDao(): com.tj.expensetracker.data.dao.SavingsGoalDao = throw NotImplementedError()
            override fun recurringTransactionDao(): com.tj.expensetracker.data.dao.RecurringTransactionDao = throw NotImplementedError()
            override fun accountDao(): com.tj.expensetracker.data.dao.AccountDao = throw NotImplementedError()
            override fun transferDao(): com.tj.expensetracker.data.dao.TransferDao = throw NotImplementedError()
            override fun createOpenHelper(config: androidx.room.DatabaseConfiguration) = throw NotImplementedError()
            override fun createInvalidationTracker() = throw NotImplementedError()
            override fun clearAllTables() = throw NotImplementedError()
        }

        dataManagementService = DataManagementService(dummyDatabase)
    }

    @Test
    fun testCsvEscape_formulaInjectionProtection() {
        // Formula injection prefixes (=, +, -, @, \t, \r) must be prepended with a single quote
        assertEquals("\"'=1+2\"", dataManagementService.csvEscape("=1+2"))
        assertEquals("\"'+SUM(A1:A10)\"", dataManagementService.csvEscape("+SUM(A1:A10)"))
        assertEquals("\"'-100\"", dataManagementService.csvEscape("-100"))
        assertEquals("\"'@cmd\"", dataManagementService.csvEscape("@cmd"))
    }

    @Test
    fun testCsvEscape_quotesAndSpecialChars() {
        // Double quotes inside string must be escaped as ""
        assertEquals("\"Hello \"\"World\"\"\"", dataManagementService.csvEscape("Hello \"World\""))
        assertEquals("\"Normal Text\"", dataManagementService.csvEscape("Normal Text"))
        assertEquals("\"Comma, inside\"", dataManagementService.csvEscape("Comma, inside"))
    }

    @Test
    fun testRestoreBackup_emptyInput_throwsException() {
        val inputStream = ByteArrayInputStream("".toByteArray())
        val exception = assertThrows(IllegalArgumentException::class.java) {
            kotlinx.coroutines.runBlocking {
                dataManagementService.restoreBackup(inputStream)
            }
        }
        assertTrue(exception.message?.contains("no data") == true)
    }

    @Test
    fun testRestoreBackup_invalidFormat_throwsException() {
        val invalidJson = """
            {
                "format": "invalid_format",
                "version": 1,
                "transactions": [],
                "balance": null
            }
        """.trimIndent()

        val inputStream = ByteArrayInputStream(invalidJson.toByteArray())
        val exception = assertThrows(IllegalArgumentException::class.java) {
            kotlinx.coroutines.runBlocking {
                dataManagementService.restoreBackup(inputStream)
            }
        }
        assertTrue(exception.message?.contains("not an Expense Tracker backup") == true)
    }

    @Test
    fun testRestoreBackup_duplicateTransactionId_throwsException() {
        val duplicateIdJson = """
            {
                "format": "expense_tracker_backup",
                "version": 1,
                "transactions": [
                    { "id": 1, "amount": 500, "type": "Expense", "timestamp": 1000, "category": "Food", "account": "Cash", "note": null },
                    { "id": 1, "amount": 200, "type": "Income", "timestamp": 2000, "category": "Salary", "account": "Bank", "note": null }
                ],
                "balance": null
            }
        """.trimIndent()

        val inputStream = ByteArrayInputStream(duplicateIdJson.toByteArray())
        val exception = assertThrows(IllegalArgumentException::class.java) {
            kotlinx.coroutines.runBlocking {
                dataManagementService.restoreBackup(inputStream)
            }
        }
        assertTrue(exception.message?.contains("duplicate transaction ID") == true)
    }

    @Test
    fun testRestoreBackup_invalidType_throwsException() {
        val invalidTypeJson = """
            {
                "format": "expense_tracker_backup",
                "version": 1,
                "transactions": [
                    { "id": 1, "amount": 500, "type": "InvalidType", "timestamp": 1000, "category": "Food", "account": "Cash", "note": null }
                ],
                "balance": null
            }
        """.trimIndent()

        val inputStream = ByteArrayInputStream(invalidTypeJson.toByteArray())
        val exception = assertThrows(IllegalArgumentException::class.java) {
            kotlinx.coroutines.runBlocking {
                dataManagementService.restoreBackup(inputStream)
            }
        }
        assertTrue(exception.message?.contains("unsupported type") == true)
    }
}
