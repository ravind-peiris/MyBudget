package com.example.mybudget

import android.app.Application
import com.example.mybudget.data.DatabaseMigrationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MyBudgetApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    
    override fun onCreate() {
        super.onCreate()
        
        // Check if migration is needed and perform it
        if (DatabaseMigrationHelper.isMigrationNeeded(this)) {
            val migrationHelper = DatabaseMigrationHelper(this)
            applicationScope.launch {
                migrationHelper.migrateData()
            }
        }
    }
}
