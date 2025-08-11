package com.example.mybudget

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class AddExpensesActivity : AppCompatActivity() {
    
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Permission granted, proceed with saving and notification
            saveExpenseData()
        } else {
            // Permission denied, still save data but inform user about notifications
            Toast.makeText(
                this,
                "Notification permission denied. You won't receive transaction notifications.",
                Toast.LENGTH_LONG
            ).show()
            saveExpenseData(showNotification = false)
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_expenses)

        // Back button functionality
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener { finish() }

        // Category spinner setup
        val spinnerCategory = findViewById<Spinner>(R.id.spinnerCategory)
        val categories = listOf("Transport", "Food", "Medicine", "Groceries", "Gifts", "Others")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)
        spinnerCategory.adapter = adapter

        // Date picker setup
        val etDate = findViewById<EditText>(R.id.etDate)
        // Find the calendar icon inside the date field's parent layout
        val calendarIcon = (etDate.parent as? android.view.ViewGroup)?.findViewById<ImageView>(R.id.calendarIcon)
        val dateClickListener = View.OnClickListener {
            val calendar = java.util.Calendar.getInstance()
            val year = calendar.get(java.util.Calendar.YEAR)
            val month = calendar.get(java.util.Calendar.MONTH)
            val day = calendar.get(java.util.Calendar.DAY_OF_MONTH)
            val datePicker = android.app.DatePickerDialog(this, { _, y, m, d ->
                val formatted = java.text.SimpleDateFormat("MMMM dd, yyyy", java.util.Locale.getDefault()).format(
                    java.util.GregorianCalendar(y, m, d).time
                )
                etDate.setText(formatted)
            }, year, month, day)
            datePicker.show()
        }
        etDate.setOnClickListener(dateClickListener)
        calendarIcon?.setOnClickListener(dateClickListener)

        // Save button
        val btnSave = findViewById<Button>(R.id.btnSave)
        btnSave.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                when {
                    ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED -> {
                        // Permission already granted, proceed with saving
                        saveExpenseData()
                    }
                    shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                        // Explain why the app needs this permission
                        Toast.makeText(
                            this,
                            "Notification permission is needed to show transaction alerts",
                            Toast.LENGTH_LONG
                        ).show()
                        requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    else -> {
                        // Request the permission directly
                        requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            } else {
                // For Android versions below 13, no runtime permission needed
                saveExpenseData()
            }
        }
    }
    
    private fun saveExpenseData(showNotification: Boolean = true) {
        val etDate = findViewById<EditText>(R.id.etDate)
        val spinnerCategory = findViewById<android.widget.Spinner>(R.id.spinnerCategory)
        val etAmount = findViewById<EditText>(R.id.etAmount)
        val etExpenseTitle = findViewById<EditText>(R.id.etExpenseTitle)
        val etMessage = findViewById<EditText>(R.id.etMessage)

        val date = etDate.text.toString()
        val category = spinnerCategory.selectedItem?.toString() ?: ""
        val amount = etAmount.text.toString()
        val title = etExpenseTitle.text.toString()
        val message = etMessage.text.toString()

        val expenseData = "EXPENSE|$date|$category|$amount|$title|$message"
        val filename = "user_data.txt"
        openFileOutput(filename, MODE_APPEND or MODE_PRIVATE).use { outputStream ->
            outputStream.write((expenseData + "\n").toByteArray())
        }
        
        // Always save to notification history
        NotificationUtils.saveNotification(
            this,
            "Expense Added",
            "You added an expense of $amount in $category."
        )
        
        // Only show notification if permission granted
        if (showNotification) {
            NotificationUtils.showTransactionNotification(
                this,
                "Expense Added",
                "You added an expense of $amount in $category."
            )
        }
        
        finish()
    }
}
