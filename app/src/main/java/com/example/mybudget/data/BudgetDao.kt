package com.example.mybudget.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: BudgetEntity)
    
    @Update
    suspend fun updateBudget(budget: BudgetEntity)
    
    @Query("SELECT * FROM budgets WHERE username = :username")
    suspend fun getBudgetByUsername(username: String): BudgetEntity?
    
    @Query("DELETE FROM budgets WHERE username = :username")
    suspend fun deleteBudget(username: String)
}
