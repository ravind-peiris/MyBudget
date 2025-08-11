package com.example.mybudget.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.mybudget.DataUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Helper class to migrate data from SharedPreferences to Room Database
 */
class DatabaseMigrationHelper(private val context: Context) {
    private val userRepository = UserRepository(context)
    private val onboardingRepository = OnboardingRepository(context)
    private val transactionRepository = TransactionRepository(context)
    private val notificationRepository = NotificationRepository(context)
    private val budgetRepository = BudgetRepository(context)
    
    suspend fun migrateData() {
        withContext(Dispatchers.IO) {
            try {
                // Get SharedPreferences instances
                val userPrefs = context.getSharedPreferences("user_profile", Context.MODE_PRIVATE)
                val notificationPrefs = context.getSharedPreferences("notifications", Context.MODE_PRIVATE)
                val budgetPrefs = context.getSharedPreferences("budget_prefs", Context.MODE_PRIVATE)
                
                // Migrate user data
                migrateUserData(userPrefs)
                
                // Migrate onboarding status
                migrateOnboardingStatus(userPrefs)
                
                // Migrate transaction data
                migrateTransactionData()
                
                // Clear SharedPreferences after migration
                // userPrefs.edit().clear().apply()
                // notificationPrefs.edit().clear().apply()
                // budgetPrefs.edit().clear().apply()
                
                // Mark migration as complete
                val migrationPrefs = context.getSharedPreferences("migration_status", Context.MODE_PRIVATE)
                migrationPrefs.edit().putBoolean("migration_completed", true).apply()
                
                Log.d("DatabaseMigration", "Migration completed successfully")
            } catch (e: Exception) {
                Log.e("DatabaseMigration", "Migration failed", e)
            }
        }
    }
    
    private suspend fun migrateUserData(userPrefs: SharedPreferences) {
        val name = userPrefs.getString("name", "") ?: ""
        val email = userPrefs.getString("email", "") ?: ""
        val password = userPrefs.getString("password", "") ?: ""
        val isLoggedIn = userPrefs.getBoolean("is_logged_in", false)
        val darkThemeEnabled = userPrefs.getBoolean("dark_theme", false)
        
        if (email.isNotEmpty() && password.isNotEmpty()) {
            // Create user in Room Database
            val user = UserEntity(
                username = email, // Using email as username
                password = password,
                email = email,
                name = name,
                darkThemeEnabled = darkThemeEnabled,
                isLoggedIn = isLoggedIn
            )
            
            // Use createUser method instead of directly accessing DAO
            val success = userRepository.createUser(email, password, email, name)
            if (success) {
                // Update dark theme setting if needed
                userRepository.updateDarkTheme(email, darkThemeEnabled)
                Log.d("DatabaseMigration", "User data migrated: $email")
            }
        }
    }
    
    private suspend fun migrateOnboardingStatus(userPrefs: SharedPreferences) {
        val onboardingShown = userPrefs.getBoolean("onboarding_shown", false)
        onboardingRepository.setOnboardingShown(onboardingShown)
        Log.d("DatabaseMigration", "Onboarding status migrated: $onboardingShown")
    }
    
    private suspend fun migrateTransactionData() {
        try {
            // Read transaction data from file
            val file = File(context.filesDir, "user_data.txt")
            if (!file.exists()) {
                Log.d("DatabaseMigration", "No transaction data file found")
                return
            }
            
            val records = file.readLines().filter { it.isNotBlank() }
            val currentUser = userRepository.getCurrentUser()
            
            if (currentUser != null) {
                val username = currentUser.username
                
                for (record in records) {
                    try {
                        val parts = record.split("|") // Using | as separator based on memory info
                        if (parts.size >= 4) {
                            val isExpense = parts[0] == "EXPENSE"
                            val category = parts[2]
                            val amount = parts[3].toDoubleOrNull() ?: 0.0
                            val description = if (parts.size > 4) parts[4] else ""
                            val date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                                .format(java.util.Date())
                            
                            transactionRepository.addTransaction(
                                username = username,
                                amount = amount,
                                category = category,
                                description = description,
                                date = date,
                                isExpense = isExpense
                            )
                        }
                    } catch (e: Exception) {
                        Log.e("DatabaseMigration", "Error parsing record: $record", e)
                    }
                }
                
                Log.d("DatabaseMigration", "Transaction data migrated: ${records.size} records")
            }
        } catch (e: Exception) {
            Log.e("DatabaseMigration", "Failed to migrate transaction data", e)
        }
    }
    
    companion object {
        fun isMigrationNeeded(context: Context): Boolean {
            val migrationPrefs = context.getSharedPreferences("migration_status", Context.MODE_PRIVATE)
            return !migrationPrefs.getBoolean("migration_completed", false)
        }
    }
}
