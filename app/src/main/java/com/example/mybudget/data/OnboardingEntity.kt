package com.example.mybudget.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "onboarding")
data class OnboardingEntity(
    @PrimaryKey
    val id: Int = 1, // Single row table
    val onboardingShown: Boolean = false
)
