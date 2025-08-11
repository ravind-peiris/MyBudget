package com.example.mybudget.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class NotificationRepository(private val context: Context) {
    private val notificationDao = AppDatabase.getDatabase(context).notificationDao()
    
    fun getAllNotifications(): Flow<List<NotificationEntity>> {
        return notificationDao.getAllNotifications()
    }
    
    suspend fun addNotification(title: String, message: String) {
        withContext(Dispatchers.IO) {
            val notification = NotificationEntity(
                title = title,
                message = message,
                timestamp = System.currentTimeMillis()
            )
            notificationDao.insertNotification(notification)
        }
    }
    
    suspend fun markNotificationAsRead(id: Int) {
        withContext(Dispatchers.IO) {
            notificationDao.updateNotificationReadStatus(id, true)
        }
    }
    
    suspend fun deleteNotification(id: Int) {
        withContext(Dispatchers.IO) {
            notificationDao.deleteNotification(id)
        }
    }
    
    suspend fun clearAllNotifications() {
        withContext(Dispatchers.IO) {
            notificationDao.deleteAllNotifications()
        }
    }
}
