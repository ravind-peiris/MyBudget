package com.example.mybudget

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mybudget.data.BudgetEntity
import com.example.mybudget.data.BudgetRepository
import com.example.mybudget.data.TransactionRepository
import com.example.mybudget.data.UserRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BudgetSetupActivity : AppCompatActivity() {
    private lateinit var userRepository: UserRepository
    private lateinit var budgetRepository: BudgetRepository
    private lateinit var transactionRepository: TransactionRepository
    private var currentUsername: String = ""
    
    override fun onCreate(savedInstanceState: Bundle?) {
        userRepository = UserRepository(this)
        budgetRepository = BudgetRepository(this)
        transactionRepository = TransactionRepository(this)
        
        // Apply theme based on user preference
        lifecycleScope.launch {
            val darkThemeEnabled = userRepository.isDarkThemeEnabled()
            if (darkThemeEnabled) {
                androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO)
            }
            
            // Get current user
            val currentUser = userRepository.getCurrentUser()
            if (currentUser != null) {
                currentUsername = currentUser.username
            }
        }
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_budget_setup)

        val etBudgetAmount = findViewById<EditText>(R.id.etBudgetAmount)
        val btnSaveBudget = findViewById<Button>(R.id.btnSaveBudget)
        val tvBudgetStatus = findViewById<TextView>(R.id.tvBudgetStatus)
        val tvIncomeBudget = findViewById<TextView>(R.id.tvIncomeBudget)
        val tvExpenseBudget = findViewById<TextView>(R.id.tvExpenseBudget)
        val recyclerView = findViewById<RecyclerView>(R.id.recycler_summary)
        recyclerView.layoutManager = LinearLayoutManager(this)
        
        // Load data from Room Database
        lifecycleScope.launch {
            // Load saved budget
            val budget = budgetRepository.getBudget(currentUsername)
            if (budget != null && budget.totalBudget > 0) {
                etBudgetAmount.setText(budget.totalBudget.toString())
            }
            
            // Calculate and display totals
            val (incomeTotal, expenseTotal) = getIncomeExpenseTotals()
            tvIncomeBudget.text = "$%.2f".format(incomeTotal)
            tvExpenseBudget.text = "$%.2f".format(expenseTotal)
            
            // Get category summary
            val summaryList = getCategorySummary()
            recyclerView.adapter = CategorySummaryAdapter(summaryList)

            // Show warning if expenses exceed or near budget
            fun showBudgetWarning(budget: Double, expenseTotal: Double) {
                val percent = if (budget > 0) (expenseTotal / budget) * 100 else 0.0
                when {
                    percent >= 100 -> {
                        tvBudgetStatus.text = "Warning: Expenses exceed your monthly budget!"
                        tvBudgetStatus.setTextColor(resources.getColor(android.R.color.holo_red_dark, theme))
                    }
                    percent >= 80 -> {
                        tvBudgetStatus.text = "Caution: You are nearing your budget limit."
                        tvBudgetStatus.setTextColor(resources.getColor(android.R.color.holo_orange_dark, theme))
                    }
                    else -> {
                        updateStatus(tvBudgetStatus, budget)
                    }
                }
            }

            val budgetAmount = budget?.totalBudget ?: 0.0
            if (budgetAmount > 0) {
                showBudgetWarning(budgetAmount, expenseTotal)
            } else {
                updateStatus(tvBudgetStatus, budgetAmount)
            }
        } // Close the lifecycleScope.launch block

        btnSaveBudget.setOnClickListener {
            val budgetAmount = etBudgetAmount.text.toString().toDoubleOrNull()
            if (budgetAmount == null || budgetAmount <= 0) {
                Toast.makeText(this, "Please enter a valid budget amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            lifecycleScope.launch {
                // Save budget to Room Database
                budgetRepository.saveBudget(
                    username = currentUsername,
                    totalBudget = budgetAmount,
                    foodBudget = budgetAmount * 0.3, // Default allocations
                    transportBudget = budgetAmount * 0.15,
                    entertainmentBudget = budgetAmount * 0.1,
                    utilitiesBudget = budgetAmount * 0.2,
                    othersBudget = budgetAmount * 0.25
                )
                
                Toast.makeText(this@BudgetSetupActivity, "Budget saved", Toast.LENGTH_SHORT).show()
                
                // Recalculate warning after saving
                val (_, newExpenseTotal) = getIncomeExpenseTotals()
                
                // Display warning based on budget percentage
                val percent = if (budgetAmount > 0) (newExpenseTotal / budgetAmount) * 100 else 0.0
                when {
                    percent >= 100 -> {
                        tvBudgetStatus.text = "Warning: Expenses exceed your monthly budget!"
                        tvBudgetStatus.setTextColor(resources.getColor(android.R.color.holo_red_dark, theme))
                    }
                    percent >= 80 -> {
                        tvBudgetStatus.text = "Caution: You are nearing your budget limit."
                        tvBudgetStatus.setTextColor(resources.getColor(android.R.color.holo_orange_dark, theme))
                    }
                    else -> {
                        updateStatus(tvBudgetStatus, budgetAmount)
                    }
                }
            }
        }

        // Back button to navigate to home
        findViewById<ImageView>(R.id.btnBack)?.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        // Show status will be handled in the lifecycleScope.launch block above
    }

    private fun getCurrencyPrefs(): Pair<Double, String> {
        // Default to USD for now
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

    private fun updateStatus(tv: TextView, budget: Double) {
        val (rate, symbol) = getCurrencyPrefs()
        if (budget > 0) {
            tv.text = "Current budget: $symbol${"%.2f".format(budget * rate)}"
            tv.setTextColor(resources.getColor(android.R.color.holo_green_dark, theme))
        } else {
            tv.text = "No budget set yet."
            tv.setTextColor(resources.getColor(android.R.color.holo_red_dark, theme))
        }
    }

    private suspend fun getIncomeExpenseTotals(): Pair<Double, Double> {
        if (currentUsername.isEmpty()) return 0.0 to 0.0
        
        val transactions = transactionRepository.getAllTransactions(currentUsername).first()
        var income = 0.0
        var expense = 0.0
        
        for (transaction in transactions) {
            if (transaction.isExpense) {
                expense += transaction.amount
            } else {
                income += transaction.amount
            }
        }
        
        return income to expense
    }

    private suspend fun getCategorySummary(): List<Pair<String, Double>> {
        if (currentUsername.isEmpty()) return emptyList()
        
        val transactions = transactionRepository.getAllTransactions(currentUsername).first()
        val categoryTotals = mutableMapOf<String, Double>()
        
        for (transaction in transactions) {
            val category = transaction.category
            val amount = transaction.amount
            categoryTotals[category] = categoryTotals.getOrDefault(category, 0.0) + if (transaction.isExpense) -amount else amount
        }
        
        return categoryTotals.entries.map { it.key to it.value }.sortedByDescending { it.second }
    }

    inner class CategorySummaryAdapter(private val summary: List<Pair<String, Double>>) : RecyclerView.Adapter<CategorySummaryAdapter.CategorySummaryViewHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategorySummaryViewHolder {
            val view = layoutInflater.inflate(R.layout.item_category_summary, parent, false)
            return CategorySummaryViewHolder(view)
        }
        override fun getItemCount() = summary.size
        override fun onBindViewHolder(holder: CategorySummaryViewHolder, position: Int) {
            holder.bind(summary[position])
        }
        inner class CategorySummaryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvCategory: TextView = itemView.findViewById(R.id.tv_category)
            private val tvTotal: TextView = itemView.findViewById(R.id.tv_total)
            fun bind(pair: Pair<String, Double>) {
                val (rate, symbol) = getCurrencyPrefs()
                tvCategory.text = pair.first
                tvTotal.text = "$symbol${"%.2f".format(pair.second * rate)}"
                if (pair.second >= 0) {
                    tvTotal.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
                } else {
                    tvTotal.setTextColor(android.graphics.Color.parseColor("#F44336"))
                }
            }
        }
    }
}
