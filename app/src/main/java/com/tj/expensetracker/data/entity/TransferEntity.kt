package com.tj.expensetracker.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transfers")
data class TransferEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val fromAccount: String,
    val toAccount: String,
    val amountPaise: Long,
    val timestamp: Long,
    val note: String? = null
)
