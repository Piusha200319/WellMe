package com.example.wellmehabittracker.fragments

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.databinding.FragmentHomeBinding
import java.text.SimpleDateFormat
import java.util.*

/**
 * HomeFragment - The main dashboard showing daily summary
 * Displays habit completion progress, today's mood, and hydration status
 */
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        sharedPreferences = requireContext().getSharedPreferences("WellMePrefs", Context.MODE_PRIVATE)
        
        setupUI()
        loadDailyData()
    }

    /**
     * Sets up the UI components and click listeners
     */
    private fun setupUI() {
        // Set motivational quote
        binding.motivationalQuote.text = getString(R.string.motivational_quote)
        
        // Set current date
        val dateFormat = SimpleDateFormat("EEEE, MMMM dd", Locale.getDefault())
        binding.currentDate.text = dateFormat.format(Date())
    }

    /**
     * Loads and displays daily data from SharedPreferences
     */
    private fun loadDailyData() {
        // Load habit completion data
        val totalHabits = sharedPreferences.getInt("total_habits", 0)
        val completedHabits = sharedPreferences.getInt("completed_habits_${getTodayKey()}", 0)
        
        binding.habitsProgress.text = "$completedHabits/$totalHabits"
        binding.habitsProgressBar.max = totalHabits
        binding.habitsProgressBar.progress = completedHabits
        
        // Load mood data
        val todayMood = sharedPreferences.getString("mood_${getTodayKey()}", null)
        if (todayMood != null) {
            binding.moodToday.text = "😊 $todayMood"
        } else {
            binding.moodToday.text = "No mood logged today"
        }
        
        // Load hydration data
        val dailyGoal = sharedPreferences.getInt("hydration_goal", 8)
        val glassesConsumed = sharedPreferences.getInt("glasses_consumed_${getTodayKey()}", 0)
        
        binding.hydrationProgress.text = "$glassesConsumed/$dailyGoal"
        binding.hydrationProgressBar.max = dailyGoal
        binding.hydrationProgressBar.progress = glassesConsumed
        
        // Calculate completion percentage
        val habitPercentage = if (totalHabits > 0) (completedHabits * 100) / totalHabits else 0
        val hydrationPercentage = if (dailyGoal > 0) (glassesConsumed * 100) / dailyGoal else 0
        
        binding.completionPercentage.text = "Overall: ${(habitPercentage + hydrationPercentage) / 2}%"
    }

    /**
     * Gets today's date key for SharedPreferences
     * @return String in format "yyyy-MM-dd"
     */
    private fun getTodayKey(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(Date())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
