package com.example.mybudget

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mybudget.data.OnboardingRepository
import com.example.mybudget.data.UserRepository
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {
    private lateinit var userRepository: UserRepository
    private lateinit var onboardingRepository: OnboardingRepository
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        
        userRepository = UserRepository(this)
        onboardingRepository = OnboardingRepository(this)
        
        // Delay for 1.5 seconds to show splash screen
        Handler(Looper.getMainLooper()).postDelayed({
            checkAppState()
        }, 1500)
    }
    
    private fun checkAppState() {
        lifecycleScope.launch {
            val onboardingShown = onboardingRepository.isOnboardingShown()
            
            if (!onboardingShown) {
                // If onboarding hasn't been shown, direct to OnboardingActivity
                startActivity(Intent(this@SplashActivity, OnboardingActivity::class.java))
            } else {
                // If onboarding has been shown, check login status
                val isLoggedIn = userRepository.isUserLoggedIn()
                
                if (isLoggedIn) {
                    // If user is logged in, go to MainActivity
                    startActivity(Intent(this@SplashActivity, MainActivity::class.java))
                } else {
                    // If user is not logged in, go to LoginActivity
                    startActivity(Intent(this@SplashActivity, LoginActivity::class.java))
                }
            }
            finish()
        }
    }
}
