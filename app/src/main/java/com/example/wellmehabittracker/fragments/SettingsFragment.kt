package com.example.wellmehabittracker.fragments

import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.example.wellmehabittracker.MainActivity
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.databinding.FragmentSettingsBinding

/**
 * SettingsFragment - Manages app preferences and settings
 * Allows users to toggle theme, reset data, and view app information
 */
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var sharedPreferences: SharedPreferences
    private var lastThemeChange: Long = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        sharedPreferences = requireContext().getSharedPreferences("WellMePrefs", Context.MODE_PRIVATE)
        
        setupUI()
        loadSettings()
        updateWellnessStats()
    }

    /**
     * Sets up UI components and click listeners
     */
    private fun setupUI() {
        // Theme toggle with debouncing to prevent rapid switching
        binding.switchTheme.setOnCheckedChangeListener { _, isChecked ->
            // Prevent rapid theme switching
            if (System.currentTimeMillis() - lastThemeChange < 500) {
                // Reset the switch to previous state
                binding.switchTheme.isChecked = !isChecked
                return@setOnCheckedChangeListener
            }
            lastThemeChange = System.currentTimeMillis()
            toggleTheme(isChecked)
        }
        
        // Reset data button
        binding.btnResetData.setOnClickListener {
            showResetDataDialog()
        }
        
        // About button
        binding.btnAbout.setOnClickListener {
            showAboutDialog()
        }
    }

    /**
     * Loads current settings from SharedPreferences
     */
    private fun loadSettings() {
        val isDarkTheme = sharedPreferences.getBoolean("dark_theme", false)
        binding.switchTheme.isChecked = isDarkTheme
        binding.themeStatus.text = if (isDarkTheme) "Dark Theme" else "Light Theme"
    }

    /**
     * Toggles between light and dark theme
     * @param isDarkTheme Whether to enable dark theme
     */
    private fun toggleTheme(isDarkTheme: Boolean) {
        // Save theme preference first
        sharedPreferences.edit()
            .putBoolean("dark_theme", isDarkTheme)
            .apply()
        
        // Update UI immediately
        binding.themeStatus.text = if (isDarkTheme) "Dark Theme" else "Light Theme"
        
        // Apply theme using AppCompatDelegate
        val nightMode = if (isDarkTheme) {
            AppCompatDelegate.MODE_NIGHT_YES
        } else {
            AppCompatDelegate.MODE_NIGHT_NO
        }
        
        // Apply theme change smoothly
        AppCompatDelegate.setDefaultNightMode(nightMode)
        
        // Show toast
        Toast.makeText(context, "Dark mode ${if (isDarkTheme) "enabled" else "disabled"}!", Toast.LENGTH_SHORT).show()
    }

    /**
     * Shows dialog to confirm data reset
     */
    private fun showResetDataDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Reset All Data")
            .setMessage("This will delete all your habits, mood entries, and hydration data. This action cannot be undone.")
            .setPositiveButton("Reset") { _, _ ->
                resetAllData()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /**
     * Resets habits, mood entries, and hydration data while preserving profile and settings
     */
    private fun resetAllData() {
        // Preserve profile and authentication data
        val userName = sharedPreferences.getString("user_name", "")
        val userEmail = sharedPreferences.getString("user_email", "")
        val userPassword = sharedPreferences.getString("user_password", "")
        val isLoggedIn = sharedPreferences.getBoolean("is_logged_in", false)
        val currentUserEmail = sharedPreferences.getString("current_user_email", "")
        val darkTheme = sharedPreferences.getBoolean("dark_theme", false)
        
        // Clear all data
        sharedPreferences.edit().clear().apply()
        
        // Restore profile and authentication data
        sharedPreferences.edit()
            .putString("user_name", userName)
            .putString("user_email", userEmail)
            .putString("user_password", userPassword)
            .putBoolean("is_logged_in", isLoggedIn)
            .putString("current_user_email", currentUserEmail)
            .putBoolean("dark_theme", darkTheme)
            .apply()
        
        Toast.makeText(context, "Habits, mood entries, and hydration data have been reset", Toast.LENGTH_SHORT).show()
        
        // Refresh the UI
        loadSettings()
        updateWellnessStats()
    }

    /**
     * Shows about dialog with app information
     */
    private fun showAboutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("About WellMe")
            .setMessage("WellMe v1.0\n\nYour daily path to balance and wellness.\n\nTrack your habits, log your mood, and stay hydrated with WellMe!")
            .setPositiveButton("OK", null)
            .show()
    }

    /**
     * Updates the wellness journey stats in real-time
     */
    private fun updateWellnessStats() {
        try {
            // Get habits count
            val habitsJson = sharedPreferences.getString("habits_list", "[]")
            val habitsArray = org.json.JSONArray(habitsJson)
            val habitsCount = habitsArray.length()
            
            // Get mood entries count
            val moodEntriesJson = sharedPreferences.getString("mood_entries", "[]")
            val moodArray = org.json.JSONArray(moodEntriesJson)
            val moodCount = moodArray.length()
            
            // Get hydration entries count
            val hydrationJson = sharedPreferences.getString("hydration_entries", "[]")
            val hydrationArray = org.json.JSONArray(hydrationJson)
            val hydrationCount = hydrationArray.length()
            
            // Update the stats display
            binding.habitsCount.text = habitsCount.toString()
            binding.moodsCount.text = moodCount.toString()
            binding.hydrationCount.text = hydrationCount.toString()
            
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Update stats when returning to settings
        updateWellnessStats()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
