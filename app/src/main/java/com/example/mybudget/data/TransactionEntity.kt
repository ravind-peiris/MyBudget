package com.example.mybudget.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String,
    val amount: Double,
    val category: String,
    val description: String,
    val date: String,
    val timestamp: Long,
    val isExpense: Boolean = true
)
