package com.tj.expensetracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tj.expensetracker.data.entity.AccountEntity
import com.tj.expensetracker.data.entity.BudgetEntity
import com.tj.expensetracker.data.entity.RecurringTransactionEntity
import com.tj.expensetracker.data.entity.SavingsGoalEntity
import com.tj.expensetracker.data.entity.TransferEntity
import com.tj.expensetracker.data.repository.FinancialPlanningRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class FinancialPlanningViewModel(
    private val repository: FinancialPlanningRepository
) : ViewModel() {

    private val currentMonthYear = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
    private val _selectedMonthYear = MutableStateFlow(currentMonthYear)

    val budgets: StateFlow<List<BudgetEntity>> =
        _selectedMonthYear
            .flatMapLatest { month -> repository.getBudgetsForMonth(month) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    val savingsGoals: StateFlow<List<SavingsGoalEntity>> =
        repository.getAllSavingsGoals().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val recurringRules: StateFlow<List<RecurringTransactionEntity>> =
        repository.getAllRecurringRules().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val accounts: StateFlow<List<AccountEntity>> =
        repository.getActiveAccounts().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val transfers: StateFlow<List<TransferEntity>> =
        repository.getAllTransfers().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Budget Operations
    fun saveBudget(category: String, limitPaise: Long, monthYear: String = _selectedMonthYear.value) {
        viewModelScope.launch {
            repository.insertBudget(
                BudgetEntity(
                    category = category,
                    limitPaise = limitPaise,
                    monthYear = monthYear
                )
            )
        }
    }

    fun deleteBudget(budget: BudgetEntity) {
        viewModelScope.launch {
            repository.deleteBudget(budget)
        }
    }

    // Savings Goals Operations
    fun saveSavingsGoal(name: String, targetAmountPaise: Long, targetDate: Long) {
        viewModelScope.launch {
            repository.insertGoal(
                SavingsGoalEntity(
                    name = name,
                    targetAmountPaise = targetAmountPaise,
                    targetDate = targetDate
                )
            )
        }
    }

    fun addContributionToGoal(goal: SavingsGoalEntity, contributionPaise: Long) {
        val updated = goal.copy(savedAmountPaise = goal.savedAmountPaise + contributionPaise)
        viewModelScope.launch {
            repository.updateGoal(updated)
        }
    }

    fun deleteSavingsGoal(goal: SavingsGoalEntity) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
        }
    }

    // Recurring Rules Operations
    fun saveRecurringRule(
        name: String,
        amountPaise: Long,
        type: String,
        category: String,
        account: String,
        interval: String,
        nextDueDate: Long
    ) {
        viewModelScope.launch {
            repository.insertRecurringRule(
                RecurringTransactionEntity(
                    name = name,
                    amountPaise = amountPaise,
                    type = type,
                    category = category,
                    account = account,
                    interval = interval,
                    nextDueDate = nextDueDate
                )
            )
        }
    }

    fun togglePauseRecurringRule(rule: RecurringTransactionEntity) {
        val updated = rule.copy(isPaused = !rule.isPaused)
        viewModelScope.launch {
            repository.updateRecurringRule(updated)
        }
    }

    fun deleteRecurringRule(rule: RecurringTransactionEntity) {
        viewModelScope.launch {
            repository.deleteRecurringRule(rule)
        }
    }

    // Account & Transfer Operations
    fun saveAccount(name: String, type: String, openingBalancePaise: Long) {
        viewModelScope.launch {
            repository.insertAccount(
                AccountEntity(
                    name = name,
                    type = type,
                    openingBalancePaise = openingBalancePaise,
                    currentBalancePaise = openingBalancePaise
                )
            )
        }
    }

    fun executeTransfer(fromAccount: String, toAccount: String, amountPaise: Long, note: String?) {
        viewModelScope.launch {
            repository.executeTransfer(
                TransferEntity(
                    fromAccount = fromAccount,
                    toAccount = toAccount,
                    amountPaise = amountPaise,
                    timestamp = System.currentTimeMillis(),
                    note = note
                )
            )
        }
    }
}

class FinancialPlanningViewModelFactory(
    private val repository: FinancialPlanningRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FinancialPlanningViewModel::class.java)) {
            return FinancialPlanningViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
