package com.tj.expensetracker.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.tj.expensetracker.data.dao.AccountDao
import com.tj.expensetracker.data.dao.BalanceDao
import com.tj.expensetracker.data.dao.BudgetDao
import com.tj.expensetracker.data.dao.RecurringTransactionDao
import com.tj.expensetracker.data.dao.SavingsGoalDao
import com.tj.expensetracker.data.dao.TransactionDao
import com.tj.expensetracker.data.dao.TransferDao
import com.tj.expensetracker.data.entity.AccountEntity
import com.tj.expensetracker.data.entity.BalanceEntity
import com.tj.expensetracker.data.entity.BudgetEntity
import com.tj.expensetracker.data.entity.RecurringTransactionEntity
import com.tj.expensetracker.data.entity.SavingsGoalEntity
import com.tj.expensetracker.data.entity.TransactionEntity
import com.tj.expensetracker.data.entity.TransferEntity

@Database(
    entities = [
        TransactionEntity::class,
        BalanceEntity::class,
        BudgetEntity::class,
        SavingsGoalEntity::class,
        RecurringTransactionEntity::class,
        AccountEntity::class,
        TransferEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun balanceDao(): BalanceDao
    abstract fun budgetDao(): BudgetDao
    abstract fun savingsGoalDao(): SavingsGoalDao
    abstract fun recurringTransactionDao(): RecurringTransactionDao
    abstract fun accountDao(): AccountDao
    abstract fun transferDao(): TransferDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                        CREATE TABLE IF NOT EXISTS balance (
                        id INTEGER NOT NULL,
                        amount INTEGER NOT NULL,
                        PRIMARY KEY(id)
                        )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                        CREATE TABLE IF NOT EXISTS budgets (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        category TEXT NOT NULL,
                        limitPaise INTEGER NOT NULL,
                        monthYear TEXT NOT NULL
                        )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                        CREATE TABLE IF NOT EXISTS savings_goals (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        targetAmountPaise INTEGER NOT NULL,
                        savedAmountPaise INTEGER NOT NULL,
                        targetDate INTEGER NOT NULL
                        )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                        CREATE TABLE IF NOT EXISTS recurring_transactions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        amountPaise INTEGER NOT NULL,
                        type TEXT NOT NULL,
                        category TEXT NOT NULL,
                        account TEXT NOT NULL,
                        interval TEXT NOT NULL,
                        nextDueDate INTEGER NOT NULL,
                        isPaused INTEGER NOT NULL
                        )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                        CREATE TABLE IF NOT EXISTS accounts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        type TEXT NOT NULL,
                        openingBalancePaise INTEGER NOT NULL,
                        currentBalancePaise INTEGER NOT NULL,
                        isArchived INTEGER NOT NULL
                        )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                        CREATE TABLE IF NOT EXISTS transfers (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        fromAccount TEXT NOT NULL,
                        toAccount TEXT NOT NULL,
                        amountPaise INTEGER NOT NULL,
                        timestamp INTEGER NOT NULL,
                        note TEXT
                        )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS index_transactions_timestamp ON transactions(timestamp)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_transactions_category ON transactions(category)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_transactions_type ON transactions(type)")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "expense_tracker_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
