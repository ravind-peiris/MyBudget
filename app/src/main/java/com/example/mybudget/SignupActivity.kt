package com.example.mybudget

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mybudget.data.NotificationRepository
import com.example.mybudget.data.TransactionRepository
import com.example.mybudget.data.UserRepository
import kotlinx.coroutines.launch

class SignupActivity : AppCompatActivity() {
    private lateinit var userRepository: UserRepository
    private lateinit var transactionRepository: TransactionRepository
    private lateinit var notificationRepository: NotificationRepository
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)
        
        userRepository = UserRepository(this)
        transactionRepository = TransactionRepository(this)
        notificationRepository = NotificationRepository(this)

        val nameEditText = findViewById<EditText>(R.id.et_signup_name)
        val contactEditText = findViewById<EditText>(R.id.et_signup_contact)
        val emailEditText = findViewById<EditText>(R.id.et_signup_email)
        val passwordEditText = findViewById<EditText>(R.id.et_signup_password)
        val confirmPasswordEditText = findViewById<EditText>(R.id.et_signup_confirm_password)
        val signupButton = findViewById<Button>(R.id.btn_signup)

        signupButton.setOnClickListener {
            val name = nameEditText.text.toString().trim()
            val contact = contactEditText.text.toString().trim()
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString()
            val confirmPassword = confirmPasswordEditText.text.toString()

            if (name.isEmpty()) {
                nameEditText.error = "Name is required"
                nameEditText.requestFocus()
                return@setOnClickListener
            }

            if (contact.isEmpty() || !contact.matches(Regex("^[0-9]{10,15}$"))) {
                contactEditText.error = "Enter a valid contact number (10-15 digits, numbers only)"
                contactEditText.requestFocus()
                return@setOnClickListener
            }

            if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailEditText.error = "Enter a valid email address"
                emailEditText.requestFocus()
                return@setOnClickListener
            }

            if (password.isEmpty() || !password.matches(Regex("^(?=.*[a-z])(?=.*[A-Z]).{8,}$"))) {
                passwordEditText.error = "Password must be at least 8 characters, include upper and lower case letters"
                passwordEditText.requestFocus()
                return@setOnClickListener
            }

            if (confirmPassword.isEmpty() || confirmPassword != password) {
                confirmPasswordEditText.error = "Passwords do not match"
                confirmPasswordEditText.requestFocus()
                return@setOnClickListener
            }

            // If all validations pass, create user account using Room Database
            lifecycleScope.launch {
                // Using email as username for simplicity
                val username = email
                
                // Create the user in the database
                val userCreated = userRepository.createUser(username, password, email, name)
                
                if (userCreated) {
                    // Clear all previous user data if any exists for this user
                    transactionRepository.clearAllTransactions(username)
                    notificationRepository.clearAllNotifications()
                    
                    // Show success message and navigate to MainActivity
                    Toast.makeText(this@SignupActivity, "Account created successfully!", Toast.LENGTH_SHORT).show()
                    
                    val intent = Intent(this@SignupActivity, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                } else {
                    Toast.makeText(this@SignupActivity, "Failed to create account. Please try again.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
