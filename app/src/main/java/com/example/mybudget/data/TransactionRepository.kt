package com.example.mybudget.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class TransactionRepository(private val context: Context) {
    private val transactionDao = AppDatabase.getDatabase(context).transactionDao()
    
    fun getAllTransactions(username: String): Flow<List<TransactionEntity>> {
        return transactionDao.getAllTransactionsByUsername(username)
    }
    
    fun getAllExpenses(username: String): Flow<List<TransactionEntity>> {
        return transactionDao.getAllExpensesByUsername(username)
    }
    
    fun getAllIncome(username: String): Flow<List<TransactionEntity>> {
        return transactionDao.getAllIncomeByUsername(username)
    }
    
    suspend fun addTransaction(
        username: String,
        amount: Double,
        category: String,
        description: String,
        date: String,
        isExpense: Boolean = true
    ) {
        withContext(Dispatchers.IO) {
            val transaction = TransactionEntity(
                username = username,
                amount = amount,
                category = category,
                description = description,
                date = date,
                timestamp = System.currentTimeMillis(),
                isExpense = isExpense
            )
            transactionDao.insertTransaction(transaction)
        }
    }
    
    suspend fun getTransaction(id: Int): TransactionEntity? {
        return withContext(Dispatchers.IO) {
            transactionDao.getTransactionById(id)
        }
    }
    
    suspend fun updateTransaction(transaction: TransactionEntity) {
        withContext(Dispatchers.IO) {
            transactionDao.updateTransaction(transaction)
        }
    }
    
    suspend fun deleteTransaction(id: Int) {
        withContext(Dispatchers.IO) {
            transactionDao.deleteTransaction(id)
        }
    }
    
    suspend fun clearAllTransactions(username: String) {
        withContext(Dispatchers.IO) {
            transactionDao.deleteAllTransactionsByUsername(username)
        }
    }
}
