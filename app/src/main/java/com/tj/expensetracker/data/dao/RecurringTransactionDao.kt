package com.tj.expensetracker.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tj.expensetracker.data.entity.RecurringTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurringTransactionDao {
    @Query("SELECT * FROM recurring_transactions ORDER BY nextDueDate ASC")
    fun getAllRecurringRules(): Flow<List<RecurringTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: RecurringTransactionEntity)

    @Update
    suspend fun updateRule(rule: RecurringTransactionEntity)

    @Delete
    suspend fun deleteRule(rule: RecurringTransactionEntity)

    @Query("DELETE FROM recurring_transactions")
    suspend fun clearRules()
}
