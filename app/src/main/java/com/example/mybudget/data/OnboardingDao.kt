package com.example.mybudget.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface OnboardingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOnboardingStatus(onboardingEntity: OnboardingEntity)
    
    @Query("SELECT * FROM onboarding WHERE id = 1")
    suspend fun getOnboardingStatus(): OnboardingEntity?
    
    @Query("UPDATE onboarding SET onboardingShown = :shown WHERE id = 1")
    suspend fun updateOnboardingShown(shown: Boolean)
}
