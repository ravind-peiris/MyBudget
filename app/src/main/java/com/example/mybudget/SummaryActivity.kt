package com.example.mybudget

import android.graphics.Color
import android.os.Bundle
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.content.ContentValues
import android.content.ContentResolver
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SummaryActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val sharedPref = getSharedPreferences("user_profile", MODE_PRIVATE)
        val darkThemeEnabled = sharedPref.getBoolean("dark_theme", false)
        if (darkThemeEnabled) {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO)
        }
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_summary)
        Log.d("SummaryActivity", "onCreate started")

        try {
            val recyclerView = findViewById<RecyclerView>(R.id.recycler_summary)
            Log.d("SummaryActivity", "recyclerView found: $recyclerView")
            val chartContainer = findViewById<LinearLayout>(R.id.chart_container)
            Log.d("SummaryActivity", "chartContainer found: $chartContainer")
            val pieChart = findViewById<PieChartView>(R.id.pie_chart)
            Log.d("SummaryActivity", "pieChart found: $pieChart")

            // Read transaction data from file (same as TransactionActivity)
            val records = DataUtils.readAllRecords(this)
            
            // Prepare income/expense totals before setting up listeners
            val incomeTotals = mutableMapOf<String, Double>()
            val expenseTotals = mutableMapOf<String, Double>()
            for (record in records) {
                val parts = record.trim().split("|")
                if (parts.isNotEmpty() && parts.size >= 4) {
                    val type = parts[0]
                    val category = parts[2]
                    val amount = parts[3].toDoubleOrNull() ?: 0.0
                    if (type == "INCOME") {
                        incomeTotals[category] = incomeTotals.getOrDefault(category, 0.0) + amount
                    } else if (type == "EXPENSE") {
                        expenseTotals[category] = expenseTotals.getOrDefault(category, 0.0) + amount
                    }
                }
            }

            val btnExportSummary = findViewById<Button>(R.id.btnExportSummary)
            btnExportSummary.setOnClickListener {
                // Gather summary details
                val incomeTotal = incomeTotals.values.sum()
                val expenseTotal = expenseTotals.values.sum()
                val sb = StringBuilder()
                sb.appendLine("Financial Summary")
                sb.appendLine("Date: ${SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())}")
                sb.appendLine()
                sb.appendLine("Income Total: $incomeTotal")
                sb.appendLine("Expense Total: $expenseTotal")
                sb.appendLine()
                sb.appendLine("Income Breakdown:")
                incomeTotals.entries.forEach { sb.appendLine("- ${it.key}: ${it.value}") }
                sb.appendLine()
                sb.appendLine("Expense Breakdown:")
                expenseTotals.entries.forEach { sb.appendLine("- ${it.key}: ${it.value}") }

                val fileName = "summary_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.txt"
                val textData = sb.toString().toByteArray()

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    // Use MediaStore for Android 10+
                    val resolver: ContentResolver = contentResolver
                    val contentValues = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                        put(MediaStore.Downloads.MIME_TYPE, "text/plain")
                        put(MediaStore.Downloads.IS_PENDING, 1)
                    }
                    val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                    val itemUri = resolver.insert(collection, contentValues)
                    if (itemUri != null) {
                        resolver.openOutputStream(itemUri)?.use { it.write(textData) }
                        contentValues.clear()
                        contentValues.put(MediaStore.Downloads.IS_PENDING, 0)
                        resolver.update(itemUri, contentValues, null, null)
                        Toast.makeText(this, "Summary exported to Downloads as $fileName", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this, "Failed to export summary.", Toast.LENGTH_LONG).show()
                    }
                } else {
                    // Legacy method for pre-Android 10
                    val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                    val file = File(downloadsDir, fileName)
                    try {
                        FileOutputStream(file).use { it.write(textData) }
                        Toast.makeText(this, "Summary exported to Downloads as $fileName", Toast.LENGTH_LONG).show()
                    } catch (e: Exception) {
                        Toast.makeText(this, "Export failed: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }

            // Back button for summary page
            findViewById<android.widget.ImageView>(R.id.btnBackSummary)?.setOnClickListener {
                finish()
            }

            // Create summary lists
            val incomeSummary = incomeTotals.entries.map { it.key to it.value }.sortedByDescending { it.second }
            val expenseSummary = expenseTotals.entries.map { it.key to it.value }.sortedByDescending { it.second }
            
            // Create pie chart data
            val pieData = mutableListOf<PieChartView.PieSlice>()
            
            // Add income slices (green shades)
            incomeSummary.forEach { (category, amount) ->
                pieData.add(PieChartView.PieSlice(category, amount))
            }
            
            // Add expense slices (red shades)
            expenseSummary.forEach { (category, amount) ->
                pieData.add(PieChartView.PieSlice(category, amount))
            }
            
            // Set pie chart data
            if (pieData.isNotEmpty()) {
                pieChart.setData(pieData, "Summary")
            }
            
            // Create visual representation
            if (incomeSummary.isEmpty() && expenseSummary.isEmpty()) {
                val noDataText = TextView(this).apply {
                    text = "No transaction data available. Please add income and expenses first."
                    textSize = 16f
                    setTextColor(Color.RED)
                    setPadding(0, 32, 0, 32)
                    textAlignment = View.TEXT_ALIGNMENT_CENTER
                }
                chartContainer.addView(noDataText)
            } else {
                createSummaryViews(chartContainer, incomeSummary, expenseSummary)
            }

            // RecyclerView setup for detailed list
            recyclerView.layoutManager = LinearLayoutManager(this)
            
            // Combine and sort all data for the recycler view
            val allSummary = (incomeSummary.map { it.first to it.second } + 
                             expenseSummary.map { it.first to -it.second })
                            .sortedByDescending { it.second }
            
            recyclerView.adapter = CategorySummaryAdapter(allSummary)
        } catch (e: Exception) {
            Log.e("SummaryActivity", "Exception in onCreate", e)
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

    private fun createSummaryViews(container: LinearLayout, incomeSummary: List<Pair<String, Double>>, expenseSummary: List<Pair<String, Double>>) {
        // Add income header
        val incomeHeader = TextView(this).apply {
            text = "Income Summary"
            textSize = 18f
            setTextColor(Color.parseColor("#4CAF50"))
            setPadding(0, 16, 0, 8)
        }
        container.addView(incomeHeader)
        
        // Add income bars
        val totalIncome = incomeSummary.sumOf { it.second }
        if (totalIncome > 0) {
            incomeSummary.forEach { (category, amount) ->
                val percentage = (amount / totalIncome * 100).toInt()
                addCategoryBar(container, category, amount, percentage, Color.parseColor("#4CAF50"))
            }
        } else {
            val noIncomeText = TextView(this).apply {
                text = "No income data available"
                textSize = 14f
                setPadding(0, 8, 0, 16)
            }
            container.addView(noIncomeText)
        }
        
        // Add expense header
        val expenseHeader = TextView(this).apply {
            text = "Expense Summary"
            textSize = 18f
            setTextColor(Color.parseColor("#F44336"))
            setPadding(0, 24, 0, 8)
        }
        container.addView(expenseHeader)
        
        // Add expense bars
        val totalExpense = expenseSummary.sumOf { it.second }
        if (totalExpense > 0) {
            expenseSummary.forEach { (category, amount) ->
                val percentage = (amount / totalExpense * 100).toInt()
                addCategoryBar(container, category, amount, percentage, Color.parseColor("#F44336"))
            }
        } else {
            val noExpenseText = TextView(this).apply {
                text = "No expense data available"
                textSize = 14f
                setPadding(0, 8, 0, 16)
            }
            container.addView(noExpenseText)
        }
    }
    
    private fun addCategoryBar(container: LinearLayout, category: String, amount: Double, percentage: Int, color: Int) {
        // Category label and amount
        val labelLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setPadding(0, 8, 0, 4)
        }
        
        val categoryLabel = TextView(this).apply {
            text = category
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }
        
        val amountLabel = TextView(this).apply {
            text = "$%.2f".format(amount)
            textAlignment = View.TEXT_ALIGNMENT_TEXT_END
        }
        
        labelLayout.addView(categoryLabel)
        labelLayout.addView(amountLabel)
        container.addView(labelLayout)
        
        // Progress bar
        val barBackground = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                24
            )
            setBackgroundColor(Color.LTGRAY)
        }
        
        val barLayoutParams = LinearLayout.LayoutParams(
            (percentage * resources.displayMetrics.widthPixels / 100) / 2, // Divide by 2 to not take full width
            24
        )
        
        val bar = View(this).apply {
            layoutParams = barLayoutParams
            setBackgroundColor(color)
        }
        
        val barLayout = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        
        barLayout.addView(barBackground)
        (barLayout as ViewGroup).overlay.add(bar)
        container.addView(barLayout)
        
        // Percentage label
        val percentageLabel = TextView(this).apply {
            text = "$percentage%"
            textSize = 12f
            setPadding(0, 2, 0, 16)
        }
        container.addView(percentageLabel)
    }
    
    inner class CategorySummaryAdapter(private val summary: List<Pair<String, Double>>) : 
            RecyclerView.Adapter<CategorySummaryAdapter.CategorySummaryViewHolder>() {
            
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategorySummaryViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_category_summary, parent, false)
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
                
                // Set text color based on whether it's income (positive) or expense (negative)
                if (pair.second >= 0) {
                    tvTotal.setTextColor(Color.parseColor("#4CAF50")) // Green for income
                } else {
                    tvTotal.setTextColor(Color.parseColor("#F44336")) // Red for expense
                }
            }
        }
    }
}
