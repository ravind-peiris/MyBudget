package com.example.mybudget.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)
    
    @Update
    suspend fun updateUser(user: UserEntity)
    
    @Query("SELECT * FROM users WHERE username = :username")
    suspend fun getUserByUsername(username: String): UserEntity?
    
    @Query("SELECT * FROM users WHERE isLoggedIn = 1 LIMIT 1")
    suspend fun getLoggedInUser(): UserEntity?
    
    @Query("UPDATE users SET isLoggedIn = :isLoggedIn WHERE username = :username")
    suspend fun updateLoginStatus(username: String, isLoggedIn: Boolean)
    
    @Query("UPDATE users SET isLoggedIn = 0")
    suspend fun logoutAllUsers()
    
    @Query("UPDATE users SET darkThemeEnabled = :enabled WHERE username = :username")
    suspend fun updateDarkTheme(username: String, enabled: Boolean)
    
    @Query("DELETE FROM users WHERE username = :username")
    suspend fun deleteUser(username: String)
}
