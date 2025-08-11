package com.example.mybudget.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BudgetRepository(private val context: Context) {
    private val budgetDao = AppDatabase.getDatabase(context).budgetDao()
    
    suspend fun getBudget(username: String): BudgetEntity? {
        return withContext(Dispatchers.IO) {
            budgetDao.getBudgetByUsername(username)
        }
    }
    
    suspend fun saveBudget(
        username: String,
        totalBudget: Double,
        foodBudget: Double,
        transportBudget: Double,
        entertainmentBudget: Double,
        utilitiesBudget: Double,
        othersBudget: Double
    ) {
        withContext(Dispatchers.IO) {
            val budget = BudgetEntity(
                username = username,
                totalBudget = totalBudget,
                foodBudget = foodBudget,
                transportBudget = transportBudget,
                entertainmentBudget = entertainmentBudget,
                utilitiesBudget = utilitiesBudget,
                othersBudget = othersBudget
            )
            budgetDao.insertBudget(budget)
        }
    }
    
    suspend fun updateBudget(budget: BudgetEntity) {
        withContext(Dispatchers.IO) {
            budgetDao.updateBudget(budget)
        }
    }
    
    suspend fun deleteBudget(username: String) {
        withContext(Dispatchers.IO) {
            budgetDao.deleteBudget(username)
        }
    }
}
