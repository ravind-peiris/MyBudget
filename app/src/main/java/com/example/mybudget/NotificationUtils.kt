package com.example.mybudget

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.mybudget.data.NotificationEntity
import com.example.mybudget.data.NotificationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object NotificationUtils {
    private const val CHANNEL_ID = "transaction_channel"
    private const val CHANNEL_NAME = "Transaction Notifications"
    private const val CHANNEL_DESC = "Notifications for income and expense transactions"

    fun showTransactionNotification(context: Context, title: String, message: String) {
        createNotificationChannel(context)
        val intent = Intent(context, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
        
        // Check for notification permission before showing notification
        if (hasNotificationPermission(context)) {
            try {
                NotificationManagerCompat.from(context).notify(System.currentTimeMillis().toInt(), builder.build())
            } catch (e: SecurityException) {
                // Handle the security exception when permission is denied
                android.util.Log.e("NotificationUtils", "Failed to show notification due to permission issue", e)
            }
        }
    }

    fun saveNotification(context: Context, title: String, message: String) {
        val notificationRepository = NotificationRepository(context)
        CoroutineScope(Dispatchers.IO).launch {
            notificationRepository.addNotification(title, message)
        }
    }

    suspend fun getAllNotifications(context: Context): List<Triple<Long, String, String>> {
        val notificationRepository = NotificationRepository(context)
        return withContext(Dispatchers.IO) {
            notificationRepository.getAllNotifications().first().map { notification ->
                Triple(notification.timestamp, notification.title, notification.message)
            }
        }
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESC
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    // Check if the app has notification permission
    private fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true // Permission not required for Android versions below 13 (Tiramisu)
        }
    }
}
