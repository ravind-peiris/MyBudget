package com.example.mybudget.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey
    val username: String,
    val totalBudget: Double = 0.0,
    val foodBudget: Double = 0.0,
    val transportBudget: Double = 0.0,
    val entertainmentBudget: Double = 0.0,
    val utilitiesBudget: Double = 0.0,
    val othersBudget: Double = 0.0
)
