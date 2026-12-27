package com.tj.expensetracker.data.repository

import androidx.room.withTransaction
import com.tj.expensetracker.analytics.AnalyticsCalculator
import com.tj.expensetracker.data.database.AppDatabase
import com.tj.expensetracker.data.entity.BalanceEntity
import com.tj.expensetracker.data.entity.TransactionEntity
import com.tj.expensetracker.util.CurrencyFormatter
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStream
import java.io.InputStreamReader
import java.io.OutputStream
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DataManagementService(
    private val database: AppDatabase
) {
    private val transactionDao = database.transactionDao()
    private val balanceDao = database.balanceDao()

    suspend fun exportCsv(outputStream: OutputStream) {
        val transactions = transactionDao.getTransactionsForBackup()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

        BufferedWriter(
            OutputStreamWriter(outputStream, StandardCharsets.UTF_8)
        ).use { writer ->
            writer.write("ID,Date,Timestamp,Type,Amount (INR),Category,Account,Note")
            writer.newLine()

            transactions.forEach { transaction ->
                val formattedDate = dateFormat.format(Date(transaction.timestamp))
                val formattedAmount = CurrencyFormatter.formatInr(transaction.amount, includeSymbol = false)

                val fields = listOf(
                    transaction.id.toString(),
                    formattedDate,
                    transaction.timestamp.toString(),
                    transaction.type,
                    formattedAmount,
                    transaction.category,
                    transaction.account,
                    transaction.note.orEmpty()
                )

                writer.write(fields.joinToString(",") { csvEscape(it) })
                writer.newLine()
            }
        }
    }

    suspend fun exportFinancialReportCsv(
        outputStream: OutputStream,
        startDate: Long = 0L,
        endDate: Long = Long.MAX_VALUE
    ) {
        val allTransactions = transactionDao.getTransactionsForBackup()
        val filtered = if (startDate == 0L && endDate == Long.MAX_VALUE) {
            allTransactions
        } else {
            allTransactions.filter { it.timestamp >= startDate && it.timestamp < endDate }
        }

        val summary = AnalyticsCalculator.calculateSummary(filtered, startDate, endDate)
        val expenseBreakdown = AnalyticsCalculator.calculateCategoryBreakdown(filtered, startDate, endDate, isIncome = false)
        val incomeBreakdown = AnalyticsCalculator.calculateCategoryBreakdown(filtered, startDate, endDate, isIncome = true)

        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        val dateLabelFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        val periodLabel = if (startDate == 0L && endDate == Long.MAX_VALUE) "All Time"
        else "${dateLabelFormat.format(Date(startDate))} to ${dateLabelFormat.format(Date(endDate - 1))}"

        BufferedWriter(
            OutputStreamWriter(outputStream, StandardCharsets.UTF_8)
        ).use { writer ->
            // Header Section
            writer.write("TJ FINANCE FINANCIAL REPORT")
            writer.newLine()
            writer.write("Generated Date,${csvEscape(dateFormat.format(Date()))}")
            writer.newLine()
            writer.write("Selected Period,${csvEscape(periodLabel)}")
            writer.newLine()
            writer.write("Total Income,${csvEscape(CurrencyFormatter.formatInr(summary.totalIncomePaise))}")
            writer.newLine()
            writer.write("Total Expenses,${csvEscape(CurrencyFormatter.formatInr(summary.totalExpensePaise))}")
            writer.newLine()
            writer.write("Net Savings,${csvEscape(CurrencyFormatter.formatInr(summary.netSavingsPaise))}")
            writer.newLine()
            writer.write("Savings Rate,${csvEscape("%.2f%%".format(Locale.US, summary.savingsRatePercent))}")
            writer.newLine()
            writer.write("Total Transactions,${summary.incomeTransactionCount + summary.expenseTransactionCount}")
            writer.newLine()
            writer.newLine()

            // Expense Breakdown Section
            writer.write("EXPENSE CATEGORY BREAKDOWN")
            writer.newLine()
            writer.write("Category,Total Amount (INR),Percentage,Transaction Count")
            writer.newLine()
            expenseBreakdown.forEach { item ->
                writer.write(
                    listOf(
                        item.category,
                        CurrencyFormatter.formatInr(item.totalAmountPaise, includeSymbol = false),
                        "%.2f%%".format(Locale.US, item.percentage),
                        item.transactionCount.toString()
                    ).joinToString(",") { csvEscape(it) }
                )
                writer.newLine()
            }
            writer.newLine()

            // Income Breakdown Section
            writer.write("INCOME CATEGORY BREAKDOWN")
            writer.newLine()
            writer.write("Category,Total Amount (INR),Percentage,Transaction Count")
            writer.newLine()
            incomeBreakdown.forEach { item ->
                writer.write(
                    listOf(
                        item.category,
                        CurrencyFormatter.formatInr(item.totalAmountPaise, includeSymbol = false),
                        "%.2f%%".format(Locale.US, item.percentage),
                        item.transactionCount.toString()
                    ).joinToString(",") { csvEscape(it) }
                )
                writer.newLine()
            }
            writer.newLine()

            // Transactions Table
            writer.write("DETAILED TRANSACTIONS")
            writer.newLine()
            writer.write("ID,Date,Timestamp,Type,Amount (INR),Category,Account,Note")
            writer.newLine()

            filtered.forEach { transaction ->
                val formattedDate = dateFormat.format(Date(transaction.timestamp))
                val formattedAmount = CurrencyFormatter.formatInr(transaction.amount, includeSymbol = false)

                val fields = listOf(
                    transaction.id.toString(),
                    formattedDate,
                    transaction.timestamp.toString(),
                    transaction.type,
                    formattedAmount,
                    transaction.category,
                    transaction.account,
                    transaction.note.orEmpty()
                )

                writer.write(fields.joinToString(",") { csvEscape(it) })
                writer.newLine()
            }
        }
    }

    fun csvEscape(value: String): String {
        var sanitized = value
        // Prevent CSV formula injection (=, +, -, @, \t, \r at the beginning of a cell)
        if (sanitized.isNotEmpty() && sanitized[0] in listOf('=', '+', '-', '@', '\t', '\r')) {
            sanitized = "'$sanitized"
        }
        return "\"" + sanitized.replace("\"", "\"\"") + "\""
    }

    suspend fun createBackup(outputStream: OutputStream) {
        val transactions = transactionDao.getTransactionsForBackup()
        val balance = balanceDao.getBalance().first()

        val transactionArray = JSONArray()

        transactions.forEach { transaction ->
            transactionArray.put(
                JSONObject().apply {
                    put("id", transaction.id)
                    put("amount", transaction.amount)
                    put("type", transaction.type)
                    put("timestamp", transaction.timestamp)
                    put("category", transaction.category)
                    put("account", transaction.account)
                    put("note", transaction.note ?: JSONObject.NULL)
                }
            )
        }

        val balanceObject = balance?.let {
            JSONObject().apply {
                put("id", it.id)
                put("amount", it.amount)
            }
        } ?: JSONObject.NULL

        val backup = JSONObject().apply {
            put("format", "expense_tracker_backup")
            put("version", 1)
            put("transactions", transactionArray)
            put("balance", balanceObject)
        }

        outputStream.writer(StandardCharsets.UTF_8).use { writer ->
            writer.write(backup.toString(2))
        }
    }

    suspend fun restoreBackup(inputStream: InputStream) {
        val jsonText = BufferedReader(
            InputStreamReader(inputStream, StandardCharsets.UTF_8)
        ).use { it.readText() }

        require(jsonText.isNotBlank()) {
            "There is no data in the file."
        }

        val backup = JSONObject(jsonText)

        require(backup.optString("format") == "expense_tracker_backup") {
            "This is not an Expense Tracker backup file."
        }

        require(backup.optInt("version", -1) == 1) {
            "Unsupported backup version."
        }

        require(backup.has("transactions") && backup.opt("transactions") is JSONArray) {
            "The backup does not contain a valid transactions list."
        }

        require(backup.has("balance")) {
            "The backup does not contain balance information."
        }

        val transactionArray = backup.getJSONArray("transactions")
        val restoredTransactions = mutableListOf<TransactionEntity>()
        val seenIds = mutableSetOf<Int>()

        for (index in 0 until transactionArray.length()) {
            val item = transactionArray.optJSONObject(index)
                ?: throw IllegalArgumentException("Invalid transaction at item ${index + 1}.")

            require(item.has("id") && !item.isNull("id")) {
                "A transaction is missing its ID."
            }
            require(item.has("amount") && !item.isNull("amount")) {
                "A transaction is missing its amount."
            }
            require(item.has("timestamp") && !item.isNull("timestamp")) {
                "A transaction is missing its timestamp."
            }

            val id = item.getInt("id")
            val amount = item.getLong("amount")
            val type = item.optString("type")
            val timestamp = item.getLong("timestamp")
            val category = item.optString("category")
            val account = item.optString("account")
            val note = if (item.isNull("note")) null else item.optString("note")

            require(id > 0 && seenIds.add(id)) {
                "The backup contains an invalid or duplicate transaction ID."
            }
            require(amount >= 0L) {
                "A transaction has an invalid amount."
            }
            require(type == "Income" || type == "Expense") {
                "A transaction has an unsupported type."
            }
            require(category.isNotBlank() && account.isNotBlank()) {
                "A transaction has a missing category or account."
            }

            restoredTransactions.add(
                TransactionEntity(
                    id = id,
                    amount = amount,
                    type = type,
                    timestamp = timestamp,
                    category = category,
                    account = account,
                    note = note
                )
            )
        }

        val balanceValue = backup.opt("balance")
        val restoredBalance: BalanceEntity? = when {
            balanceValue == JSONObject.NULL -> null

            balanceValue is JSONObject -> {
                require(balanceValue.has("amount") && !balanceValue.isNull("amount")) {
                    "The backup balance is invalid."
                }

                val amount = balanceValue.getLong("amount")
                require(amount >= 0L) {
                    "The backup contains an invalid balance."
                }

                BalanceEntity(id = 1, amount = amount)
            }

            else -> throw IllegalArgumentException("The backup balance has an invalid format.")
        }

        database.withTransaction {
            transactionDao.deleteAllTransactions()

            if (restoredTransactions.isNotEmpty()) {
                transactionDao.insertTransactions(restoredTransactions)
            }

            balanceDao.clearBalance()

            if (restoredBalance != null) {
                balanceDao.setBalance(restoredBalance)
            }
        }
    }

    suspend fun clearAllData() {
        database.withTransaction {
            transactionDao.deleteAllTransactions()
            balanceDao.clearBalance()
            database.budgetDao().clearBudgets()
            database.savingsGoalDao().clearGoals()
            database.recurringTransactionDao().clearRules()
            database.accountDao().clearAccounts()
            database.transferDao().clearTransfers()
        }
    }
}
