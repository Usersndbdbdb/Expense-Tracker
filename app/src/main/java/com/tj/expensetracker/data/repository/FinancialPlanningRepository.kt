package com.tj.expensetracker.data.repository

import androidx.room.withTransaction
import com.tj.expensetracker.data.dao.AccountDao
import com.tj.expensetracker.data.dao.BudgetDao
import com.tj.expensetracker.data.dao.RecurringTransactionDao
import com.tj.expensetracker.data.dao.SavingsGoalDao
import com.tj.expensetracker.data.dao.TransferDao
import com.tj.expensetracker.data.database.AppDatabase
import com.tj.expensetracker.data.entity.AccountEntity
import com.tj.expensetracker.data.entity.BudgetEntity
import com.tj.expensetracker.data.entity.RecurringTransactionEntity
import com.tj.expensetracker.data.entity.SavingsGoalEntity
import com.tj.expensetracker.data.entity.TransferEntity
import kotlinx.coroutines.flow.Flow

class FinancialPlanningRepository(
    private val database: AppDatabase,
    private val budgetDao: BudgetDao = database.budgetDao(),
    private val savingsGoalDao: SavingsGoalDao = database.savingsGoalDao(),
    private val recurringDao: RecurringTransactionDao = database.recurringTransactionDao(),
    private val accountDao: AccountDao = database.accountDao(),
    private val transferDao: TransferDao = database.transferDao()
) {
    // Budgets
    fun getBudgetsForMonth(monthYear: String): Flow<List<BudgetEntity>> =
        budgetDao.getBudgetsForMonth(monthYear)

    suspend fun insertBudget(budget: BudgetEntity) = budgetDao.insertBudget(budget)
    suspend fun updateBudget(budget: BudgetEntity) = budgetDao.updateBudget(budget)
    suspend fun deleteBudget(budget: BudgetEntity) = budgetDao.deleteBudget(budget)

    // Savings Goals
    fun getAllSavingsGoals(): Flow<List<SavingsGoalEntity>> =
        savingsGoalDao.getAllGoals()

    suspend fun insertGoal(goal: SavingsGoalEntity) = savingsGoalDao.insertGoal(goal)
    suspend fun updateGoal(goal: SavingsGoalEntity) = savingsGoalDao.updateGoal(goal)
    suspend fun deleteGoal(goal: SavingsGoalEntity) = savingsGoalDao.deleteGoal(goal)

    // Recurring Rules
    fun getAllRecurringRules(): Flow<List<RecurringTransactionEntity>> =
        recurringDao.getAllRecurringRules()

    suspend fun insertRecurringRule(rule: RecurringTransactionEntity) = recurringDao.insertRule(rule)
    suspend fun updateRecurringRule(rule: RecurringTransactionEntity) = recurringDao.updateRule(rule)
    suspend fun deleteRecurringRule(rule: RecurringTransactionEntity) = recurringDao.deleteRule(rule)

    // Accounts
    fun getActiveAccounts(): Flow<List<AccountEntity>> =
        accountDao.getActiveAccounts()

    suspend fun insertAccount(account: AccountEntity) = accountDao.insertAccount(account)
    suspend fun updateAccount(account: AccountEntity) = accountDao.updateAccount(account)
    suspend fun deleteAccount(account: AccountEntity) = accountDao.deleteAccount(account)

    // Transfers
    fun getAllTransfers(): Flow<List<TransferEntity>> =
        transferDao.getAllTransfers()

    suspend fun executeTransfer(transfer: TransferEntity) {
        database.withTransaction {
            transferDao.insertTransfer(transfer)
        }
    }
}
