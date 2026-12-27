package com.tj.expensetracker.data.entity

import java.util.Calendar
import java.util.TimeZone

enum class DateFilterOption {
    TODAY,
    THIS_WEEK,
    THIS_MONTH,
    LAST_MONTH,
    THIS_YEAR,
    ALL_TIME,
    CUSTOM
}

data class TransactionFilter(
    val searchQuery: String = "",
    val typeFilter: String = "All", // "All", "Income", "Expense"
    val categoryFilter: String = "All", // "All" or specific category name
    val accountFilter: String = "All", // "All", "Cash", "UPI", "Bank"
    val dateFilterOption: DateFilterOption = DateFilterOption.ALL_TIME,
    val customStartDate: Long? = null,
    val customEndDate: Long? = null,
    val minAmountPaise: Long? = null,
    val maxAmountPaise: Long? = null
) {
    fun isFiltered(): Boolean {
        return searchQuery.isNotBlank() ||
                typeFilter != "All" ||
                categoryFilter != "All" ||
                accountFilter != "All" ||
                dateFilterOption != DateFilterOption.ALL_TIME ||
                minAmountPaise != null ||
                maxAmountPaise != null
    }

    fun matches(transaction: TransactionEntity): Boolean {
        if (searchQuery.isNotBlank()) {
            val query = searchQuery.trim().lowercase()
            val noteMatch = transaction.note?.lowercase()?.contains(query) ?: false
            val categoryMatch = transaction.category.lowercase().contains(query)
            val accountMatch = transaction.account.lowercase().contains(query)
            val typeMatch = transaction.type.lowercase().contains(query)
            if (!noteMatch && !categoryMatch && !accountMatch && !typeMatch) {
                return false
            }
        }

        if (typeFilter != "All" && !transaction.type.equals(typeFilter, ignoreCase = true)) {
            return false
        }

        if (categoryFilter != "All" && !transaction.category.equals(categoryFilter, ignoreCase = true)) {
            return false
        }

        if (accountFilter != "All" && !transaction.account.equals(accountFilter, ignoreCase = true)) {
            return false
        }

        if (minAmountPaise != null && transaction.amount < minAmountPaise) {
            return false
        }

        if (maxAmountPaise != null && transaction.amount > maxAmountPaise) {
            return false
        }

        val (startTime, endTime) = getDateRangeBounds()
        if (transaction.timestamp < startTime || transaction.timestamp >= endTime) {
            return false
        }

        return true
    }

    fun getDateRangeBounds(): Pair<Long, Long> {
        val cal = Calendar.getInstance()

        return when (dateFilterOption) {
            DateFilterOption.TODAY -> {
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val start = cal.timeInMillis
                cal.add(Calendar.DAY_OF_MONTH, 1)
                Pair(start, cal.timeInMillis)
            }
            DateFilterOption.THIS_WEEK -> {
                cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val start = cal.timeInMillis
                cal.add(Calendar.WEEK_OF_YEAR, 1)
                Pair(start, cal.timeInMillis)
            }
            DateFilterOption.THIS_MONTH -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val start = cal.timeInMillis
                cal.add(Calendar.MONTH, 1)
                Pair(start, cal.timeInMillis)
            }
            DateFilterOption.LAST_MONTH -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                cal.add(Calendar.MONTH, -1)
                val start = cal.timeInMillis
                cal.add(Calendar.MONTH, 1)
                Pair(start, cal.timeInMillis)
            }
            DateFilterOption.THIS_YEAR -> {
                cal.set(Calendar.DAY_OF_YEAR, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val start = cal.timeInMillis
                cal.add(Calendar.YEAR, 1)
                Pair(start, cal.timeInMillis)
            }
            DateFilterOption.ALL_TIME -> Pair(0L, Long.MAX_VALUE)
            DateFilterOption.CUSTOM -> {
                if (customStartDate != null && customEndDate != null && customEndDate >= customStartDate) {
                    val start = localDayStart(customStartDate)
                    val endCal = Calendar.getInstance().apply {
                        timeInMillis = localDayStart(customEndDate)
                        add(Calendar.DAY_OF_MONTH, 1)
                    }
                    Pair(start, endCal.timeInMillis)
                } else {
                    Pair(0L, Long.MAX_VALUE)
                }
            }
        }
    }

    private fun localDayStart(dateMillis: Long): Long {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = dateMillis
        }
        return Calendar.getInstance().apply {
            clear()
            set(
                utc.get(Calendar.YEAR),
                utc.get(Calendar.MONTH),
                utc.get(Calendar.DAY_OF_MONTH),
                0, 0, 0
            )
        }.timeInMillis
    }
}
