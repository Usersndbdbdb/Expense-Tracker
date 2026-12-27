package com.tj.expensetracker.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val type: String, // "Cash", "Bank", "UPI", "Other"
    val openingBalancePaise: Long = 0L,
    val currentBalancePaise: Long = 0L,
    val isArchived: Boolean = false
)
