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
    }

    /**
     * Sets up UI components and click listeners
     */
    private fun setupUI() {
        // Theme toggle
        binding.switchTheme.setOnCheckedChangeListener { _, isChecked ->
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
        if (isDarkTheme) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            binding.themeStatus.text = "Dark Theme"
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            binding.themeStatus.text = "Light Theme"
        }
        
        // Save theme preference
        sharedPreferences.edit()
            .putBoolean("dark_theme", isDarkTheme)
            .apply()
        
        Toast.makeText(context, "Theme changed. Restart app to see full changes.", Toast.LENGTH_SHORT).show()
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
     * Resets all app data
     */
    private fun resetAllData() {
        sharedPreferences.edit().clear().apply()
        
        Toast.makeText(context, "All data has been reset", Toast.LENGTH_SHORT).show()
        
        // Refresh the UI
        loadSettings()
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
