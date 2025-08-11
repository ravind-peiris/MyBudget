package com.example.mybudget.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class OnboardingRepository(private val context: Context) {
    private val onboardingDao = AppDatabase.getDatabase(context).onboardingDao()
    
    suspend fun isOnboardingShown(): Boolean {
        return withContext(Dispatchers.IO) {
            val onboarding = onboardingDao.getOnboardingStatus()
            onboarding?.onboardingShown ?: false
        }
    }
    
    suspend fun setOnboardingShown(shown: Boolean) {
        withContext(Dispatchers.IO) {
            val onboarding = onboardingDao.getOnboardingStatus()
            if (onboarding == null) {
                onboardingDao.insertOnboardingStatus(OnboardingEntity(onboardingShown = shown))
            } else {
                onboardingDao.updateOnboardingShown(shown)
            }
        }
    }
}
