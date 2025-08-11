package com.example.mybudget.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)
    
    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)
    
    @Query("SELECT * FROM transactions WHERE username = :username ORDER BY timestamp DESC")
    fun getAllTransactionsByUsername(username: String): Flow<List<TransactionEntity>>
    
    @Query("SELECT * FROM transactions WHERE username = :username AND isExpense = 1 ORDER BY timestamp DESC")
    fun getAllExpensesByUsername(username: String): Flow<List<TransactionEntity>>
    
    @Query("SELECT * FROM transactions WHERE username = :username AND isExpense = 0 ORDER BY timestamp DESC")
    fun getAllIncomeByUsername(username: String): Flow<List<TransactionEntity>>
    
    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Int): TransactionEntity?
    
    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransaction(id: Int)
    
    @Query("DELETE FROM transactions WHERE username = :username")
    suspend fun deleteAllTransactionsByUsername(username: String)
}
