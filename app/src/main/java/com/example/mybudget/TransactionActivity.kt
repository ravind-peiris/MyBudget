package com.example.mybudget

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import android.widget.Button

class TransactionActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val sharedPref = getSharedPreferences("user_profile", MODE_PRIVATE)
        val darkThemeEnabled = sharedPref.getBoolean("dark_theme", false)
        if (darkThemeEnabled) {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO)
        }
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_transaction)

        val context = this
        val records = DataUtils.readAllRecords(context)
        val grouped = records
            .mapNotNull { parseTransactionRecord(it) }
            .groupBy { it.date }
            .toSortedMap(compareByDescending { parseDate(it) })

        // Display grouped transactions in the ScrollView's dynamic container as styled cards
        val transactionListContainer = findViewById<LinearLayout>(R.id.transactionListContainer)
        transactionListContainer.removeAllViews()
        val inflater = LayoutInflater.from(context)
        grouped.forEach { (date, transactions) ->
            val dateHeader = TextView(context)
            dateHeader.text = date
            dateHeader.textSize = 18f
            dateHeader.setPadding(0, 16, 0, 8)
            dateHeader.setTypeface(null, android.graphics.Typeface.BOLD)
            transactionListContainer.addView(dateHeader)
            transactions.forEach { tx ->
                val card = inflater.inflate(R.layout.item_transaction_card, transactionListContainer, false)
                val ivIcon = card.findViewById<ImageView>(R.id.ivIcon)
                val tvTitle = card.findViewById<TextView>(R.id.tvTitle)
                val tvSubtitle = card.findViewById<TextView>(R.id.tvSubtitle)
                val tvCategory = card.findViewById<TextView>(R.id.tvCategory)
                val tvAmount = card.findViewById<TextView>(R.id.tvAmount)
                // Set icon and colors based on type/category
                if (tx.type == "INCOME") {
                    ivIcon.setImageResource(android.R.drawable.ic_menu_info_details)
                    ivIcon.setColorFilter(android.graphics.Color.parseColor("#00BFA5"))
                    tvTitle.text = tx.info.getOrNull(2) ?: "Income"
                    tvSubtitle.text = tx.info.getOrNull(1) ?: ""
                    tvCategory.text = "Source"
                    tvAmount.text = formatAmount(tx.info.getOrNull(3))
                    tvAmount.setTextColor(android.graphics.Color.parseColor("#00BFA5"))
                } else {
                    // Expense: use category for icon and color
                    val category = tx.info.getOrNull(2)?.lowercase() ?: "expense"
                    when (category) {
                        "food" -> ivIcon.setImageResource(android.R.drawable.ic_menu_crop)
                        "transport" -> ivIcon.setImageResource(android.R.drawable.ic_menu_directions)
                        "groceries" -> ivIcon.setImageResource(android.R.drawable.ic_menu_agenda)
                        "rent" -> ivIcon.setImageResource(android.R.drawable.ic_menu_myplaces)
                        "gifts" -> ivIcon.setImageResource(android.R.drawable.ic_menu_share)
                        "medicine" -> ivIcon.setImageResource(android.R.drawable.ic_menu_compass)
                        else -> ivIcon.setImageResource(android.R.drawable.ic_menu_report_image)
                    }
                    ivIcon.setColorFilter(android.graphics.Color.parseColor("#3F51B5"))
                    tvTitle.text = tx.info.getOrNull(4) ?: "Expense"
                    tvSubtitle.text = tx.info.getOrNull(1) ?: ""
                    tvCategory.text = category.replaceFirstChar { it.uppercase() }
                    tvAmount.text = formatAmount(tx.info.getOrNull(3))
                    tvAmount.setTextColor(android.graphics.Color.parseColor("#3F51B5"))
                }
                card.setOnClickListener {
                    if (tx.type == "INCOME") {
                        val intent = Intent(this, TransActivity::class.java)
                        intent.putExtra("type", tx.type)
                        intent.putExtra("date", tx.date)
                        intent.putExtra("category", tx.info.getOrNull(2) ?: "")
                        intent.putExtra("amount", tx.info.getOrNull(3) ?: "")
                        intent.putExtra("message", tx.info.getOrNull(4) ?: "")
                        startActivity(intent)
                    } else {
                        val intent = Intent(this, Trans2Activity::class.java)
                        intent.putExtra("date", tx.date)
                        intent.putExtra("category", tx.info.getOrNull(2) ?: "")
                        intent.putExtra("amount", tx.info.getOrNull(3) ?: "")
                        intent.putExtra("title", tx.info.getOrNull(4) ?: "")
                        intent.putExtra("message", tx.info.getOrNull(5) ?: "")
                        startActivity(intent)
                    }
                }
                transactionListContainer.addView(card)
            }
            // Calculate totals
            updateTotals(records)
        }

        // Back button functionality
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }

        // Add Expenses button click listener
        val btnAddExpenses = findViewById<AppCompatButton>(R.id.btnAddExpenses)
        btnAddExpenses?.setOnClickListener {
            val intent = Intent(this, AddExpensesActivity::class.java)
            startActivity(intent)
        }

        // Add Income button click listener
        val btnAddIncome = findViewById<Button>(R.id.btnAddIncome)
        btnAddIncome?.setOnClickListener {
            val intent = Intent(this, IncomeActivity::class.java)
            startActivity(intent)
        }
    }

    private fun getCurrencyPrefs(): Pair<Double, String> {
        val sharedPref = getSharedPreferences("user_profile", MODE_PRIVATE)
        val currency = sharedPref.getString("currency", "USD ($)") ?: "USD ($)"
        val rates = mapOf(
            "USD ($)" to 1.0,
            "EUR (€)" to 0.93,
            "LKR (₨)" to 300.0,
            "GBP (£)" to 0.80,
            "JPY (¥)" to 155.0
        )
        val symbols = mapOf(
            "USD ($)" to "$",
            "EUR (€)" to "€",
            "LKR (₨)" to "₨",
            "GBP (£)" to "£",
            "JPY (¥)" to "¥"
        )
        return (rates[currency] ?: 1.0) to (symbols[currency] ?: "$")
    }

    private fun formatAmount(amount: String?): String {
        val (rate, symbol) = getCurrencyPrefs()
        val value = amount?.replace(Regex("[^\\d.-]"), "")?.toDoubleOrNull() ?: 0.0
        return "$symbol${"%.2f".format(value * rate)}"
    }

    private fun updateTotals(records: List<String>) {
        var totalIncome = 0.0
        var totalExpense = 0.0
        for (record in records) {
            val parts = record.trim().split("|")
            if (parts.isNotEmpty()) {
                if (parts[0] == "INCOME" && parts.size >= 4) {
                    parts[3].toDoubleOrNull()?.let { totalIncome += it }
                } else if (parts[0] == "EXPENSE" && parts.size >= 5) {
                    parts[3].toDoubleOrNull()?.let { totalExpense += it }
                }
            }
        }
        val (rate, symbol) = getCurrencyPrefs()
        val balance = totalIncome - totalExpense
        findViewById<TextView>(R.id.tvIncome)?.text = "$symbol${"%.2f".format(totalIncome * rate)}"
        findViewById<TextView>(R.id.tvExpense)?.text = "$symbol${"%.2f".format(totalExpense * rate)}"
        findViewById<TextView>(R.id.tvTotalBalance)?.text = "$symbol${"%.2f".format(balance * rate)}"
    }

    override fun onResume() {
        super.onResume()
        val records = com.example.mybudget.DataUtils.readAllRecords(this)
        updateTotals(records)
    }

    private data class TransactionRecord(val type: String, val date: String, val info: List<String>) {
        fun displayText(): String = when (type) {
            "EXPENSE" -> "Expense: ${info.getOrNull(1)} | ${info.getOrNull(2)} | ${info.getOrNull(3)} | ${info.getOrNull(4)}"
            "INCOME" -> "Income: ${info.getOrNull(1)} | ${info.getOrNull(2)} | ${info.getOrNull(3)}"
            else -> info.joinToString(" | ")
        }
    }

    private fun parseTransactionRecord(line: String): TransactionRecord? {
        val parts = line.split("|")
        if (parts.size < 2) return null
        val type = parts[0]
        val date = parts[1]
        val info = parts
        return TransactionRecord(type, date, info)
    }

    private fun parseDate(dateStr: String): Long {
        return try {
            java.text.SimpleDateFormat("MMMM dd, yyyy", java.util.Locale.getDefault()).parse(dateStr)?.time ?: 0L
        } catch (e: Exception) { 0L }
    }
}
