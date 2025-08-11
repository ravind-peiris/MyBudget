package com.example.mybudget

import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mybudget.data.NotificationRepository
import com.example.mybudget.data.UserRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class NotificationActivity : AppCompatActivity() {
    private lateinit var userRepository: UserRepository
    private lateinit var notificationRepository: NotificationRepository
    
    override fun onCreate(savedInstanceState: Bundle?) {
        userRepository = UserRepository(this)
        notificationRepository = NotificationRepository(this)
        
        // Apply theme based on user preference
        lifecycleScope.launch {
            val darkThemeEnabled = userRepository.isDarkThemeEnabled()
            if (darkThemeEnabled) {
                androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO)
            }
        }
        
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }

        loadNotifications()
    }
    
    private fun loadNotifications() {
        val notificationContainer = findViewById<LinearLayout>(R.id.notificationContainer)
        notificationContainer?.removeAllViews()
        
        lifecycleScope.launch {
            // Get today's start time
            val today = Calendar.getInstance()
            today.set(Calendar.HOUR_OF_DAY, 0)
            today.set(Calendar.MINUTE, 0)
            today.set(Calendar.SECOND, 0)
            today.set(Calendar.MILLISECOND, 0)
            val todayStart = today.timeInMillis
            
            // Collect notifications from the repository
            notificationRepository.getAllNotifications().collectLatest { notifications ->
                // Filter for today's notifications
                val todayNotifications = notifications.filter { it.timestamp >= todayStart }
                
                if (todayNotifications.isEmpty()) {
                    val emptyView = TextView(this@NotificationActivity)
                    emptyView.text = "No notifications yet."
                    emptyView.setTextColor(android.graphics.Color.DKGRAY)
                    emptyView.textSize = 16f
                    emptyView.setPadding(0, 24, 0, 0)
                    notificationContainer?.addView(emptyView)
                } else {
                    // Clear container before adding new views
                    notificationContainer?.removeAllViews()
                    
                    // Add notification items
                    val inflater = layoutInflater
                    for (notification in todayNotifications) {
                        val itemView = inflater.inflate(R.layout.item_notification_transaction_dynamic, notificationContainer, false)
                        val tvTitle = itemView.findViewById<TextView>(R.id.tvTitle)
                        val tvMessage = itemView.findViewById<TextView>(R.id.tvMessage)
                        val tvTimestamp = itemView.findViewById<TextView>(R.id.tvTimestamp)
                        
                        tvTitle.text = notification.title
                        tvMessage.text = notification.message
                        tvTimestamp.text = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(notification.timestamp))
                        
                        notificationContainer?.addView(itemView, 0)
                    }
                }
            }
        }
    }
}
