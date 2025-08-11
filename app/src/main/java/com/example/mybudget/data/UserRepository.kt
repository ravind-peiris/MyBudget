package com.example.mybudget.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserRepository(private val context: Context) {
    private val userDao = AppDatabase.getDatabase(context).userDao()
    
    suspend fun createUser(username: String, password: String, email: String, name: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val user = UserEntity(
                    username = username,
                    password = password,
                    email = email,
                    name = name,
                    isLoggedIn = true
                )
                userDao.insertUser(user)
                true
            } catch (e: Exception) {
                false
            }
        }
    }
    
    suspend fun updateUser(user: UserEntity) {
        withContext(Dispatchers.IO) {
            userDao.updateUser(user)
        }
    }
    
    suspend fun loginUser(username: String, password: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val user = userDao.getUserByUsername(username)
                if (user != null && user.password == password) {
                    // Log out any previously logged in users
                    userDao.logoutAllUsers()
                    // Log in this user
                    userDao.updateLoginStatus(username, true)
                    true
                } else {
                    false
                }
            } catch (e: Exception) {
                false
            }
        }
    }
    
    suspend fun logoutCurrentUser() {
        withContext(Dispatchers.IO) {
            userDao.logoutAllUsers()
        }
    }
    
    suspend fun getCurrentUser(): UserEntity? {
        return withContext(Dispatchers.IO) {
            userDao.getLoggedInUser()
        }
    }
    
    suspend fun updateDarkTheme(username: String, enabled: Boolean) {
        withContext(Dispatchers.IO) {
            userDao.updateDarkTheme(username, enabled)
        }
    }
    
    suspend fun isDarkThemeEnabled(): Boolean {
        return withContext(Dispatchers.IO) {
            val user = userDao.getLoggedInUser()
            user?.darkThemeEnabled ?: false
        }
    }
    
    suspend fun isUserLoggedIn(): Boolean {
        return withContext(Dispatchers.IO) {
            userDao.getLoggedInUser() != null
        }
    }
}
