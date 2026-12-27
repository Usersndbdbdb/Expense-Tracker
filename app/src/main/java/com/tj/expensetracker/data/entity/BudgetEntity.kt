package com.tj.expensetracker.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val category: String, // "Overall" or Category Name
    val limitPaise: Long,
    val monthYear: String // Format: "YYYY-MM"
)
