package com.example.mybudget.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val username: String,
    val password: String,
    val email: String,
    val name: String,
    val darkThemeEnabled: Boolean = false,
    val isLoggedIn: Boolean = false
)
