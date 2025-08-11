package com.example.mybudget

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.mybudget.data.UserRepository
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    
    // UI elements
    private lateinit var btnDaily: TextView
    private lateinit var btnWeekly: TextView
    private lateinit var btnMonthly: TextView
    
    // Data elements
    private lateinit var tvTotalBalance: TextView
    private lateinit var tvTotalExpenses: TextView
    private lateinit var tvRevenue: TextView
    private lateinit var tvFood: TextView
    private lateinit var tvSalaryAmount: TextView
    private lateinit var tvGroceriesAmount: TextView
    private lateinit var tvRentAmount: TextView
    private lateinit var budgetProgressBar: android.widget.ProgressBar
    
    // Data elements
    private val dailyData = mapOf(
        "balance" to "$0.00",
        "expenses" to "-$25.00",
        "revenue" to "$0.00",
        "food" to "-$25.00",
        "salary" to "$0.00",
        "groceries" to "-$25.00",
        "rent" to "$0.00"
    )
    
    private val weeklyData = mapOf(
        "balance" to "$1500.00",
        "expenses" to "-$87.40",
        "revenue" to "$1,500.00",
        "food" to "-$87.50",
        "salary" to "$1,500.00",
        "groceries" to "-$87.50",
        "rent" to "-$0.00"
    )
    
    private val monthlyData = mapOf(
        "balance" to "$4000.00",
        "expenses" to "-$974.00",
        "revenue" to "$4,000.00",
        "food" to "-$100.00",
        "salary" to "$4,000.00",
        "groceries" to "-$100.00",
        "rent" to "-$874.40"
    )
    
    private lateinit var userRepository: UserRepository
    
    override fun onCreate(savedInstanceState: Bundle?) {
        userRepository = UserRepository(this)
        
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
        setContentView(R.layout.activity_main)
        
        // Initialize UI elements
        initializeViews()
        
        // Set up click listeners for period tabs
        setupTabClickListeners()
        
        // Set up notification icon click listener
        val notificationIcon = findViewById<android.widget.ImageView>(R.id.notificationIcon)
        notificationIcon?.setOnClickListener {
            val intent = android.content.Intent(this, NotificationActivity::class.java)
            startActivity(intent)
        }
        
        // Set up profile icon click listener
        val profileIcon = findViewById<android.widget.ImageView>(R.id.navProfile)
        profileIcon?.setOnClickListener {
            val intent = android.content.Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }
        
        // Set up transfer icon click listener
        val transferIcon = findViewById<android.widget.ImageView>(R.id.navTransfer)
        transferIcon?.setOnClickListener {
            val intent = android.content.Intent(this, TransactionActivity::class.java)
            startActivity(intent)
        }
        
        // Set up wallet icon click listener
        val navWallet = findViewById<View>(R.id.navWallet)
        navWallet.setOnClickListener {
            val intent = android.content.Intent(this, BudgetSetupActivity::class.java)
            startActivity(intent)
        }
        
        // Set up chart icon click listener
        val navChart = findViewById<View>(R.id.navChart)
        navChart.setOnClickListener {
            val intent = android.content.Intent(this, SummaryActivity::class.java)
            startActivity(intent)
        }
        
        // Set initial data (Monthly is selected by default in the layout)
        updateDataForPeriod(monthlyData)
    }
    
    private fun initializeViews() {
        // Period tabs
        btnDaily = findViewById(R.id.btnDaily)
        btnWeekly = findViewById(R.id.btnWeekly)
        btnMonthly = findViewById(R.id.btnMonthly)
        
        // Data views
        tvTotalBalance = findViewById(R.id.tvTotalBalance)
        tvTotalExpenses = findViewById(R.id.tvTotalExpenses)
        tvRevenue = findViewById(R.id.tvRevenue)
        tvFood = findViewById(R.id.tvFood)
        tvSalaryAmount = findViewById(R.id.tvSalaryAmount)
        tvGroceriesAmount = findViewById(R.id.tvGroceriesAmount)
        tvRentAmount = findViewById(R.id.tvRentAmount)
        budgetProgressBar = findViewById(R.id.budgetProgressBar)
    }
    
    private fun setupTabClickListeners() {
        btnDaily.setOnClickListener {
            updateTabSelection(it)
            updateDataForPeriod(dailyData)
        }
        
        btnWeekly.setOnClickListener {
            updateTabSelection(it)
            updateDataForPeriod(weeklyData)
        }
        
        btnMonthly.setOnClickListener {
            updateTabSelection(it)
            updateDataForPeriod(monthlyData)
        }
    }
    
    private fun updateTabSelection(selectedTab: View) {
        // Reset all tabs to unselected state
        btnDaily.background = ContextCompat.getDrawable(this, R.drawable.rounded_tab_unselected)
        btnDaily.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray))
        
        btnWeekly.background = ContextCompat.getDrawable(this, R.drawable.rounded_tab_unselected)
        btnWeekly.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray))
        
        btnMonthly.background = ContextCompat.getDrawable(this, R.drawable.rounded_tab_unselected)
        btnMonthly.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray))
        
        // Set selected tab
        selectedTab.background = ContextCompat.getDrawable(this, R.drawable.rounded_tab_selected)
        (selectedTab as TextView).setTextColor(ContextCompat.getColor(this, android.R.color.white))
    }
    
    private fun getCurrencyPrefs(): Pair<Double, String> {
        // Default to USD
        val currency = "USD ($)"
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

    private fun updateDataForPeriod(data: Map<String, String>) {
        // Update all data elements with the values for the selected period
        val (rate, symbol) = getCurrencyPrefs()
        fun convert(amount: String?): String {
            val value = amount?.replace(Regex("[^\\d.-]"), "")?.toDoubleOrNull() ?: 0.0
            return "$symbol${"%.2f".format(value * rate)}"
        }
        tvTotalBalance.text = convert(data["balance"])
        tvTotalExpenses.text = convert(data["expenses"])
        tvRevenue.text = convert(data["revenue"])
        tvFood.text = convert(data["food"])
        tvSalaryAmount.text = convert(data["salary"])
        tvGroceriesAmount.text = convert(data["groceries"])
        tvRentAmount.text = convert(data["rent"])
        
        // Update progress bar
        val expenseValue = data["expenses"]?.replace(Regex("[^\\d.-]"), "")?.toDoubleOrNull()?.times(-1) ?: 0.0
        val maxBudget = 20000.0
        val progressPercentage = (expenseValue / maxBudget * 100).toInt().coerceIn(0, 100)
        budgetProgressBar.progress = progressPercentage
    }

    private fun updateMainFromTransactions() {
        val records = com.example.mybudget.DataUtils.readAllRecords(this)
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
        tvTotalBalance.text = "$symbol${"%.2f".format(balance * rate)}"
        tvTotalExpenses.text = "$symbol${"%.2f".format(totalExpense * rate)}"
        // If you have other fields to update, do so here
    }

    override fun onResume() {
        super.onResume()
        updateMainFromTransactions()
    }
}