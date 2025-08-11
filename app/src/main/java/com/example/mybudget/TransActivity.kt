package com.example.mybudget

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class TransActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val sharedPref = getSharedPreferences("user_profile", MODE_PRIVATE)
        val darkThemeEnabled = sharedPref.getBoolean("dark_theme", false)
        if (darkThemeEnabled) {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO)
        }
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_trans)

        val etType = findViewById<EditText>(R.id.etType)
        val etDate = findViewById<EditText>(R.id.etDate)
        val etCategory = findViewById<EditText>(R.id.etCategory)
        val etAmount = findViewById<EditText>(R.id.etAmount)
        val etMessage = findViewById<EditText>(R.id.etMessage)
        val btnUpdate = findViewById<Button>(R.id.btnUpdateTrans)
        val btnDelete = findViewById<Button>(R.id.btnDeleteTrans)

        // Retrieve data from intent
        val type = intent.getStringExtra("type") ?: ""
        val date = intent.getStringExtra("date") ?: ""
        val category = intent.getStringExtra("category") ?: ""
        val amount = intent.getStringExtra("amount") ?: ""
        val message = intent.getStringExtra("message") ?: ""

        etType.setText(type)
        etDate.setText(date)
        etCategory.setText(category)
        etAmount.setText(amount)
        etMessage.setText(message)

        // For identifying the original record
        val originalType = type
        val originalDate = date
        val originalCategory = category
        val originalAmount = amount
        val originalMessage = message

        btnUpdate.setOnClickListener {
            val newType = etType.text.toString()
            val newDate = etDate.text.toString()
            val newCategory = etCategory.text.toString()
            val newAmount = etAmount.text.toString()
            val newMessage = etMessage.text.toString()

            val oldLine = if (originalType == "INCOME")
                "INCOME|$originalDate|$originalCategory|$originalAmount|$originalMessage"
            else
                "EXPENSE|$originalDate|$originalCategory|$originalAmount|$originalMessage|$originalMessage"

            val newLine = if (newType == "INCOME")
                "INCOME|$newDate|$newCategory|$newAmount|$newMessage"
            else
                "EXPENSE|$newDate|$newCategory|$newAmount|$newMessage|$newMessage"

            updateOrDeleteLine(this, oldLine, newLine)
            finish()
        }

        btnDelete.setOnClickListener {
            val oldLine = if (originalType == "INCOME")
                "INCOME|$originalDate|$originalCategory|$originalAmount|$originalMessage"
            else
                "EXPENSE|$originalDate|$originalCategory|$originalAmount|$originalMessage|$originalMessage"
            updateOrDeleteLine(this, oldLine, null)
            finish()
        }
    }
}

private fun updateOrDeleteLine(context: Context, oldLine: String, newLine: String?) {
    val filename = "user_data.txt"
    val file = File(context.filesDir, filename)
    if (!file.exists()) return
    val lines = file.readLines().toMutableList()
    val oldParts = oldLine.trim().split("|").map { it.trim() }
    val idx = lines.indexOfFirst { line ->
        val parts = line.trim().split("|").map { it.trim() }
        // For expense, match type, date, category, amount, title, and message
        if (oldParts.isNotEmpty() && oldParts[0] == "EXPENSE" && parts.size >= 6 && oldParts.size >= 6) {
            parts[0] == "EXPENSE" &&
            parts[1] == oldParts[1] && // date
            parts[2] == oldParts[2] && // category
            parts[3] == oldParts[3] && // amount
            parts[4] == oldParts[4] && // title
            parts[5] == oldParts[5]
        } else {
            parts.size == oldParts.size && parts == oldParts
        }
    }
    if (idx >= 0) {
        if (newLine == null) {
            lines.removeAt(idx)
            // Show notification for deletion
            val parts = oldLine.split("|")
            if (parts.isNotEmpty()) {
                val type = parts[0]
                val amount = parts.getOrNull(3) ?: ""
                val category = parts.getOrNull(2) ?: ""
                val context = context
                if (type == "INCOME") {
                    NotificationUtils.showTransactionNotification(
                        context,
                        "Income Deleted",
                        "You deleted an income of $amount from $category."
                    )
                    NotificationUtils.saveNotification(
                        context,
                        "Income Deleted",
                        "You deleted an income of $amount from $category."
                    )
                } else if (type == "EXPENSE") {
                    NotificationUtils.showTransactionNotification(
                        context,
                        "Expense Deleted",
                        "You deleted an expense of $amount in $category."
                    )
                    NotificationUtils.saveNotification(
                        context,
                        "Expense Deleted",
                        "You deleted an expense of $amount in $category."
                    )
                }
            }
        } else {
            lines[idx] = newLine
            // Show notification for update
            val parts = newLine.split("|")
            if (parts.isNotEmpty()) {
                val type = parts[0]
                val amount = parts.getOrNull(3) ?: ""
                val category = parts.getOrNull(2) ?: ""
                val context = context
                if (type == "INCOME") {
                    NotificationUtils.showTransactionNotification(
                        context,
                        "Income Updated",
                        "You updated an income to $amount from $category."
                    )
                    NotificationUtils.saveNotification(
                        context,
                        "Income Updated",
                        "You updated an income to $amount from $category."
                    )
                } else if (type == "EXPENSE") {
                    NotificationUtils.showTransactionNotification(
                        context,
                        "Expense Updated",
                        "You updated an expense to $amount in $category."
                    )
                    NotificationUtils.saveNotification(
                        context,
                        "Expense Updated",
                        "You updated an expense to $amount in $category."
                    )
                }
            }
        }
        file.writeText(lines.joinToString("\n"))
    }
}
