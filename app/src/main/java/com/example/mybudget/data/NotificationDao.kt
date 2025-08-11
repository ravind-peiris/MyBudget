package com.example.mybudget.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)
    
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationEntity>>
    
    @Query("UPDATE notifications SET isRead = :isRead WHERE id = :id")
    suspend fun updateNotificationReadStatus(id: Int, isRead: Boolean)
    
    @Query("DELETE FROM notifications WHERE id = :id")
    suspend fun deleteNotification(id: Int)
    
    @Query("DELETE FROM notifications")
    suspend fun deleteAllNotifications()
}
