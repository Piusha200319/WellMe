package com.example.wellmehabittracker

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.databinding.ActivityMainBinding
import com.example.wellmehabittracker.fragments.*
import com.example.wellmehabittracker.managers.OnboardingNavigationManager

/**
 * MainActivity - The main activity that hosts all fragments
 * Uses BottomNavigationView for navigation between 5 main sections:
 * Home, Habits, Mood, Hydration, and Settings
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var onboardingNavigationManager: OnboardingNavigationManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize theme before setting content view
        initializeTheme()
        
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize onboarding navigation manager
        onboardingNavigationManager = OnboardingNavigationManager(supportFragmentManager)

        // Check if user is logged in
        if (!isUserLoggedIn()) {
            hideBottomNavigation()
            onboardingNavigationManager.startOnboarding()
        } else {
            showBottomNavigation()
            setupBottomNavigation()
            // Load HomeFragment by default
            if (savedInstanceState == null) {
                loadFragment(HomeFragment())
            }
        }
    }

    /**
     * Initializes the app theme based on user preference
     */
    private fun initializeTheme() {
        val sharedPreferences = getSharedPreferences("WellMePrefs", Context.MODE_PRIVATE)
        val isDarkTheme = sharedPreferences.getBoolean("dark_theme", false)
        
        // Set theme without recreating activity
        val nightMode = if (isDarkTheme) {
            AppCompatDelegate.MODE_NIGHT_YES
        } else {
            AppCompatDelegate.MODE_NIGHT_NO
        }
        
        AppCompatDelegate.setDefaultNightMode(nightMode)
    }

    /**
     * Checks if user is logged in
     * @return true if user is logged in, false otherwise
     */
    private fun isUserLoggedIn(): Boolean {
        val sharedPreferences = getSharedPreferences("WellMePrefs", Context.MODE_PRIVATE)
        return sharedPreferences.getBoolean("is_logged_in", false)
    }

    /**
     * Hides the bottom navigation bar
     */
    fun hideBottomNavigation() {
        binding.bottomNavigation.visibility = View.GONE
    }

    /**
     * Shows the bottom navigation bar
     */
    fun showBottomNavigation() {
        binding.bottomNavigation.visibility = View.VISIBLE
    }

    /**
     * Sets up the bottom navigation with 5 tabs
     * Each tab loads a different fragment
     */
    fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    loadFragment(HomeFragment())
                    true
                }
                R.id.nav_habits -> {
                    loadFragment(HabitsFragment())
                    true
                }
                R.id.nav_mood -> {
                    loadFragment(MoodFragment())
                    true
                }
                R.id.nav_hydration -> {
                    loadFragment(HydrationFragment())
                    true
                }
                R.id.nav_settings -> {
                    loadFragment(SettingsFragment())
                    true
                }
                else -> false
            }
        }
    }

    /**
     * Loads the specified fragment into the main container
     * @param fragment The fragment to display
     */
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

}