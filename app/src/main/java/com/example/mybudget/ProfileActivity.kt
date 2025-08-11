package com.example.mybudget

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import com.example.mybudget.data.UserEntity
import com.example.mybudget.data.UserRepository
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {
    // Hardcoded conversion rates for demo
    private val currencyRates = mapOf(
        "USD ($)" to 1.0,
        "EUR (€)" to 0.93,
        "LKR (₨)" to 300.0,
        "GBP (£)" to 0.80,
        "JPY (¥)" to 155.0
    )
    private val currencySymbols = mapOf(
        "USD ($)" to "$",
        "EUR (€)" to "€",
        "LKR (₨)" to "₨",
        "GBP (£)" to "£",
        "JPY (¥)" to "¥"
    )
    
    private lateinit var userRepository: UserRepository
    private var currentUser: UserEntity? = null
    private var selectedCurrency = "USD ($)"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)
        
        userRepository = UserRepository(this)
        
        // Load user data
        loadUserData()
        
        // Backup & Restore button
        findViewById<Button>(R.id.btnBackupRestore)?.setOnClickListener {
            startActivity(Intent(this, BackupRestoreActivity::class.java))
        }

        // Back button (now ImageView)
        findViewById<ImageView>(R.id.btnProfileBack)?.setOnClickListener {
            finish()
        }

        // Update Profile button
        findViewById<Button>(R.id.btnUpdateProfile)?.setOnClickListener {
            updateProfile()
        }
        
        // Logout button
        findViewById<Button>(R.id.btnLogout)?.setOnClickListener {
            // Show confirmation dialog
            android.app.AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes") { _, _ ->
                    lifecycleScope.launch {
                        // Clear login status
                        userRepository.logoutCurrentUser()
                        
                        // Redirect to login screen
                        val intent = Intent(this@ProfileActivity, LoginActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    }
                }
                .setNegativeButton("No", null)
                .show()
        }
    }
    
    private fun loadUserData() {
        lifecycleScope.launch {
            // Get current logged in user
            currentUser = userRepository.getCurrentUser()
            
            if (currentUser != null) {
                // Apply dark theme if enabled
                val darkThemeEnabled = currentUser?.darkThemeEnabled ?: false
                if (darkThemeEnabled) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                }

                // Set values to profile views
                findViewById<TextView>(R.id.tvProfileName)?.text = currentUser?.name
                findViewById<EditText>(R.id.etProfileUsername)?.setText(currentUser?.name)
                findViewById<EditText>(R.id.etProfileEmail)?.setText(currentUser?.email)
                
                // For now, we don't have contact in the UserEntity, so we'll need to add it if needed
                // findViewById<EditText>(R.id.etProfilePhone)?.setText(currentUser?.contact)

                // Set up currency spinner
                setupCurrencySpinner()
                
                // Set up dark theme switch
                setupDarkThemeSwitch(darkThemeEnabled)
            }
        }
    }
    
    private fun setupCurrencySpinner() {
        val spinner = findViewById<Spinner>(R.id.spinnerCurrency)
        val currencies = resources.getStringArray(R.array.currency_types)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, currencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        
        // Default to USD if no currency is selected
        spinner.setSelection(currencies.indexOf(selectedCurrency))

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                selectedCurrency = currencies[position]
                updateCurrencyForAllScreens(selectedCurrency)
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }
    
    private fun setupDarkThemeSwitch(darkThemeEnabled: Boolean) {
        val switchDarkTheme = findViewById<Switch>(R.id.switchDarkTheme)
        switchDarkTheme?.isChecked = darkThemeEnabled
        switchDarkTheme?.setOnCheckedChangeListener { _, isChecked ->
            lifecycleScope.launch {
                currentUser?.let { user ->
                    userRepository.updateDarkTheme(user.username, isChecked)
                    if (isChecked) {
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                    } else {
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                    }
                    recreate() // Restart activity to apply theme
                }
            }
        }
    }
    
    private fun updateProfile() {
        val etName = findViewById<EditText>(R.id.etProfileUsername)
        val etEmail = findViewById<EditText>(R.id.etProfileEmail)
        val name = etName?.text?.toString()?.trim() ?: ""
        val email = etEmail?.text?.toString()?.trim() ?: ""
        
        lifecycleScope.launch {
            currentUser?.let { user ->
                // Create updated user with new values
                val updatedUser = user.copy(
                    name = name,
                    email = email
                )
                
                // Update user in database
                userRepository.updateUser(updatedUser)
                
                // Update display
                findViewById<TextView>(R.id.tvProfileName)?.text = name
                
                // Show success message
                Toast.makeText(this@ProfileActivity, "Profile updated!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateCurrencyForAllScreens(currency: String) {
        // For demo: send a broadcast or use another mechanism to notify other activities
        // In real app, use ViewModel, LiveData, or a shared repository
        // Here, just save the currency and let other activities read and convert as needed
    }
}
