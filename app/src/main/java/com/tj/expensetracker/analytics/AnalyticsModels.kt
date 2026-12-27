package com.tj.expensetracker.analytics

enum class AnalyticsPeriod {
    THIS_WEEK,
    THIS_MONTH,
    LAST_MONTH,
    LAST_3_MONTHS,
    LAST_6_MONTHS,
    THIS_YEAR,
    LAST_YEAR,
    ALL_TIME,
    CUSTOM
}

data class AnalyticsSummary(
    val totalIncomePaise: Long = 0L,
    val totalExpensePaise: Long = 0L,
    val netSavingsPaise: Long = 0L,
    val savingsRatePercent: Double = 0.0,
    val avgDailyExpensePaise: Long = 0L,
    val avgTransactionValuePaise: Long = 0L,
    val incomeTransactionCount: Int = 0,
    val expenseTransactionCount: Int = 0,
    val totalDaysInPeriod: Int = 1
)

data class PeriodComparisonResult(
    val currentPeriodIncomePaise: Long = 0L,
    val previousPeriodIncomePaise: Long = 0L,
    val incomeChangePaise: Long = 0L,
    val incomeChangePercent: Double = 0.0,

    val currentPeriodExpensePaise: Long = 0L,
    val previousPeriodExpensePaise: Long = 0L,
    val expenseChangePaise: Long = 0L,
    val expenseChangePercent: Double = 0.0,

    val currentPeriodNetSavingsPaise: Long = 0L,
    val previousPeriodNetSavingsPaise: Long = 0L,
    val netSavingsChangePaise: Long = 0L
)

data class CategoryAnalyticsItem(
    val category: String,
    val totalAmountPaise: Long,
    val percentage: Double,
    val transactionCount: Int,
    val isIncome: Boolean
)

data class PeriodTrendPoint(
    val label: String,
    val incomePaise: Long,
    val expensePaise: Long,
    val timestamp: Long
)

data class DayOfWeekPatternPoint(
    val dayName: String, // "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"
    val dayOfWeek: Int,
    val totalExpensePaise: Long = 0L,
    val totalIncomePaise: Long = 0L,
    val transactionCount: Int = 0
)

data class MonthlyOverviewPoint(
    val monthLabel: String, // "Jan 2024", "Feb 2024"
    val year: Int,
    val month: Int,
    val totalIncomePaise: Long = 0L,
    val totalExpensePaise: Long = 0L,
    val netChangePaise: Long = 0L
)
