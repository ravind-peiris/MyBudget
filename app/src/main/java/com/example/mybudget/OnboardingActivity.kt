package com.example.mybudget

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.mybudget.data.OnboardingRepository
import com.example.mybudget.data.UserRepository
import kotlinx.coroutines.launch

class OnboardingActivity : AppCompatActivity() {
    private lateinit var viewPager: ViewPager2
    private lateinit var adapter: OnboardingAdapter
    private lateinit var userRepository: UserRepository
    private lateinit var onboardingRepository: OnboardingRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        userRepository = UserRepository(this)
        onboardingRepository = OnboardingRepository(this)
        
        // Set theme based on user preference
        lifecycleScope.launch {
            val darkThemeEnabled = userRepository.isDarkThemeEnabled()
            if (darkThemeEnabled) {
                androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO)
            }
        }
        
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        viewPager = findViewById(R.id.viewPager)
        val layouts = listOf(
            R.layout.onboarding_screen1,
            R.layout.onboarding_screen2,
            R.layout.onboarding_screen3
        )
        adapter = OnboardingAdapter(layouts, viewPager)
        viewPager.adapter = adapter

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                if (position == 2) {
                    attachGetStartedButton()
                }
            }
        })
    }

    private fun attachGetStartedButton() {
        val recyclerView = viewPager.getChildAt(0) as? RecyclerView ?: return
        for (i in 0 until recyclerView.childCount) {
            val pageView = recyclerView.getChildAt(i)
            val btnGetStarted = pageView.findViewById<Button>(R.id.btn_get_started)
            btnGetStarted?.setOnClickListener {
                lifecycleScope.launch {
                    // Mark onboarding as shown
                    onboardingRepository.setOnboardingShown(true)
                    
                    // Check if user is logged in
                    val isLoggedIn = userRepository.isUserLoggedIn()
                    
                    // Determine which activity to start
                    val intent = if (isLoggedIn) {
                        Intent(this@OnboardingActivity, MainActivity::class.java)
                    } else {
                        Intent(this@OnboardingActivity, LoginActivity::class.java)
                    }
                    
                    // Start the appropriate activity
                    startActivity(intent)
                    finish()
                }
            }
        }
    }
}
