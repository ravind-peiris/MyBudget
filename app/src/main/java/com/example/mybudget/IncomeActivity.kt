package com.example.mybudget

import android.Manifest
import android.app.DatePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.*

class IncomeActivity : AppCompatActivity() {
    
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Permission granted, proceed with saving and notification
            saveIncomeData()
        } else {
            // Permission denied, still save data but inform user about notifications
            Toast.makeText(
                this,
                "Notification permission denied. You won't receive transaction notifications.",
                Toast.LENGTH_LONG
            ).show()
            saveIncomeData(showNotification = false)
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_income)

        val etDate = findViewById<EditText>(R.id.etIncomeDate)
        val btnBack = findViewById<View>(R.id.btnBack)
        btnBack.setOnClickListener { finish() }

        val dateClickListener = View.OnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)
            val datePicker = DatePickerDialog(this, { _, y, m, d ->
                val formatted = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(
                    GregorianCalendar(y, m, d).time
                )
                etDate.setText(formatted)
            }, year, month, day)
            datePicker.show()
        }
        etDate.setOnClickListener(dateClickListener)

        val btnSave = findViewById<Button>(R.id.btnSaveIncome)
        btnSave.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                when {
                    ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED -> {
                        // Permission already granted, proceed with saving
                        saveIncomeData()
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
                saveIncomeData()
            }
        }
    }
    
    private fun saveIncomeData(showNotification: Boolean = true) {
        val etDate = findViewById<EditText>(R.id.etIncomeDate)
        val etSource = findViewById<EditText>(R.id.etIncomeSource)
        val etAmount = findViewById<EditText>(R.id.etIncomeAmount)
        val etMessage = findViewById<EditText>(R.id.etIncomeMessage)

        val date = etDate.text.toString()
        val source = etSource.text.toString()
        val amount = etAmount.text.toString()
        val message = etMessage.text.toString()

        val incomeData = "INCOME|$date|$source|$amount|$message\n"
        val filename = "user_data.txt"
        openFileOutput(filename, MODE_APPEND or MODE_PRIVATE).use { outputStream ->
            outputStream.write(incomeData.toByteArray())
        }
        
        // Always save to notification history
        NotificationUtils.saveNotification(
            this,
            "Income Added",
            "You added an income of $amount from $source."
        )
        
        // Only show notification if permission granted
        if (showNotification) {
            NotificationUtils.showTransactionNotification(
                this,
                "Income Added",
                "You added an income of $amount from $source."
            )
        }
        
        finish()
    }
}
