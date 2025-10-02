package com.example.wellmehabittracker.fragments

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.databinding.FragmentHydrationBinding
import com.example.wellmehabittracker.receivers.HydrationReminderReceiver
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

/**
 * Enhanced HydrationFragment - Comprehensive water intake tracking
 * Features: Real-time progress, visual glass grid, weekly charts, quotes, and smart reminders
 */
class HydrationFragment : Fragment() {

    private var _binding: FragmentHydrationBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var sharedPreferences: SharedPreferences
    private var dailyGoal = 8
    private var glassesConsumed = 0
    
    private val hydrationQuotes = listOf(
        "Water is life's matter and matrix",
        "Stay hydrated, stay healthy",
        "Your body is 60% water - keep it flowing",
        "Drink water like your life depends on it",
        "Hydration is the foundation of health",
        "Water: the elixir of life",
        "Every sip counts towards your wellness",
        "Fuel your body with nature's best drink"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHydrationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        sharedPreferences = requireContext().getSharedPreferences("WellMePrefs", Context.MODE_PRIVATE)
        
        loadHydrationData()
        setupUI()
        setupGlassGrid()
        setupWeeklyChart()
    }

    /**
     * Sets up UI components and click listeners
     */
    private fun setupUI() {
        // Set random inspirational quote
        binding.hydrationQuote.text = hydrationQuotes.random()
        
        // Add glass button
        binding.btnAddGlass.setOnClickListener {
            addGlass()
        }
        
        // Set goal button
        binding.btnSetGoal.setOnClickListener {
            showSetGoalDialog()
        }
        
        // Set reminder button
        binding.btnSetReminder.setOnClickListener {
            showSetReminderDialog()
        }
        
        // Navigation buttons
        binding.btnNotifications.setOnClickListener {
            navigateToNotifications()
        }
        
        binding.btnProfile.setOnClickListener {
            navigateToProfile()
        }
        
        // Update progress display
        updateProgressDisplay()
    }

    /**
     * Sets up the interactive glass grid
     */
    private fun setupGlassGrid() {
        binding.glassesGrid.removeAllViews()
        
        for (i in 1..dailyGoal) {
            val glassView = LayoutInflater.from(context).inflate(R.layout.item_water_glass, binding.glassesGrid, false)
            val glassIcon: ImageView = glassView.findViewById(R.id.glass_icon)
            val glassNumber: TextView = glassView.findViewById(R.id.glass_number)
            
            glassNumber.text = i.toString()
            
            // Set glass state based on consumption
            if (i <= glassesConsumed) {
                glassIcon.setColorFilter(ContextCompat.getColor(requireContext(), R.color.primary_blue))
                glassView.alpha = 1.0f
            } else {
                glassIcon.setColorFilter(ContextCompat.getColor(requireContext(), R.color.text_light))
                glassView.alpha = 0.3f
            }
            
            glassView.setOnClickListener {
                if (i <= glassesConsumed + 1) {
                    if (i <= glassesConsumed) {
                        // Remove glass
                        glassesConsumed = i - 1
                    } else {
                        // Add glass
                        glassesConsumed = i
                    }
                    saveHydrationData()
                    updateProgressDisplay()
                    setupGlassGrid()
                    setupWeeklyChart()
                    
                    if (glassesConsumed >= dailyGoal) {
                        Toast.makeText(context, "🎉 Daily goal achieved! Great job!", Toast.LENGTH_LONG).show()
                    }
                }
            }
            
            binding.glassesGrid.addView(glassView)
        }
    }

    /**
     * Sets up the weekly progress chart
     */
    private fun setupWeeklyChart() {
        binding.weeklyChartContainer.removeAllViews()
        
        val calendar = Calendar.getInstance()
        val weeklyData = mutableListOf<Pair<String, Int>>()
        
        // Get last 7 days of data
        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
            val dayName = SimpleDateFormat("EEE", Locale.getDefault()).format(calendar.time)
            val glasses = sharedPreferences.getInt("glasses_consumed_$dateKey", 0)
            weeklyData.add(Pair(dayName, glasses))
        }
        
        weeklyData.forEach { (day, glasses) ->
            val dayView = LayoutInflater.from(context).inflate(R.layout.item_chart_day, binding.weeklyChartContainer, false)
            val barView: View = dayView.findViewById(R.id.chart_bar)
            val dayLabel: TextView = dayView.findViewById(R.id.day_label)
            
            dayLabel.text = day
            
            // Calculate bar height based on glasses consumed
            val maxHeight = 80 // dp
            val height = if (dailyGoal > 0) (glasses * maxHeight) / dailyGoal else 0
            val heightPx = (height * resources.displayMetrics.density).toInt()
            
            val layoutParams = barView.layoutParams
            layoutParams.height = Math.max(heightPx, (8 * resources.displayMetrics.density).toInt()) // Minimum 8dp
            barView.layoutParams = layoutParams
            
            // Color based on goal achievement
            val color = if (glasses >= dailyGoal) {
                R.color.accent_amber
            } else if (glasses > 0) {
                R.color.primary_blue
            } else {
                R.color.text_light
            }
            barView.setBackgroundColor(ContextCompat.getColor(requireContext(), color))
            
            binding.weeklyChartContainer.addView(dayView)
        }
        
        // Update weekly summary
        val totalGlasses = weeklyData.sumOf { it.second }
        val avgGlasses = if (weeklyData.isNotEmpty()) totalGlasses / weeklyData.size else 0
        val goalDays = weeklyData.count { it.second >= dailyGoal }
        
        val summaryText = when {
            goalDays >= 6 -> "🏆 Excellent hydration week! Keep it up!"
            goalDays >= 4 -> "💪 Great progress this week!"
            goalDays >= 2 -> "🌟 Good effort! Try to drink more water daily"
            avgGlasses > 0 -> "💧 Keep building your hydration habit"
            else -> "🚰 Start your hydration journey today!"
        }
        binding.weeklySummary.text = summaryText
    }

    /**
     * Loads hydration data from SharedPreferences
     */
    private fun loadHydrationData() {
        dailyGoal = sharedPreferences.getInt("hydration_goal", 8)
        glassesConsumed = sharedPreferences.getInt("glasses_consumed_${getTodayKey()}", 0)
    }

    /**
     * Adds a glass of water to the daily count
     */
    private fun addGlass() {
        if (glassesConsumed < dailyGoal) {
            glassesConsumed++
            saveHydrationData()
            updateProgressDisplay()
            setupGlassGrid()
            setupWeeklyChart()
            
            val messages = listOf(
                "Great job! Keep it up! 💧",
                "Hydration hero! 🌟",
                "Your body thanks you! 💙",
                "One step closer to your goal! 🎯"
            )
            Toast.makeText(context, messages.random(), Toast.LENGTH_SHORT).show()
            
            // Check if goal is reached
            if (glassesConsumed >= dailyGoal) {
                Toast.makeText(context, "🎉 Daily hydration goal achieved! Excellent work!", Toast.LENGTH_LONG).show()
            }
        } else {
            Toast.makeText(context, "🎉 You've already reached your daily goal! Amazing!", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Shows dialog to set daily hydration goal
     */
    private fun showSetGoalDialog() {
        val editText = EditText(context).apply {
            setText(dailyGoal.toString())
            setInputType(android.text.InputType.TYPE_CLASS_NUMBER)
        }

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Set Daily Goal")
            .setMessage("How many glasses of water do you want to drink daily?")
            .setView(editText)
            .setPositiveButton("Set Goal") { _, _ ->
                val newGoal = editText.text.toString().toIntOrNull()
                if (newGoal != null && newGoal > 0 && newGoal <= 20) {
                    dailyGoal = newGoal
                    saveHydrationData()
                    updateProgressDisplay()
                    setupGlassGrid()
                    setupWeeklyChart()
                    Toast.makeText(context, "Daily goal updated to $dailyGoal glasses! 🎯", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Please enter a number between 1 and 20", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /**
     * Shows dialog to set hydration reminder
     */
    private fun showSetReminderDialog() {
        val editText = EditText(context).apply {
            setText("2")
            setInputType(android.text.InputType.TYPE_CLASS_NUMBER)
            hint = "Hours between reminders"
        }

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Set Hydration Reminder")
            .setMessage("How often would you like to be reminded to drink water?")
            .setView(editText)
            .setPositiveButton("Set Reminder") { _, _ ->
                val intervalHours = editText.text.toString().toIntOrNull()
                if (intervalHours != null && intervalHours > 0) {
                    setHydrationReminder(intervalHours)
                    Toast.makeText(context, "Reminder set for every $intervalHours hours", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Please enter a valid number", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /**
     * Sets up hydration reminder using AlarmManager
     * @param intervalHours Hours between reminders
     */
    private fun setHydrationReminder(intervalHours: Int) {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), HydrationReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Cancel existing alarms
        alarmManager.cancel(pendingIntent)
        
        // Set new alarm
        val intervalMillis = intervalHours * 60 * 60 * 1000L
        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + intervalMillis,
            intervalMillis,
            pendingIntent
        )
        
        // Save reminder settings
        sharedPreferences.edit()
            .putInt("reminder_interval_hours", intervalHours)
            .putBoolean("reminder_enabled", true)
            .apply()
    }

    /**
     * Updates the progress display with real-time data
     */
    private fun updateProgressDisplay() {
        // Update main display
        binding.glassesConsumed.text = "$glassesConsumed"
        binding.dailyGoal.text = "/ $dailyGoal"
        
        // Update circular progress
        val progressPercentage = if (dailyGoal > 0) (glassesConsumed * 100) / dailyGoal else 0
        binding.circularProgress.progress = Math.min(progressPercentage, 100)
        binding.progressPercentage.text = "$progressPercentage%"
        
        // Update progress bar
        binding.progressBar.max = dailyGoal
        binding.progressBar.progress = glassesConsumed
        
        // Update remaining glasses
        val remaining = Math.max(0, dailyGoal - glassesConsumed)
        binding.glassesRemaining.text = if (remaining > 0) "$remaining glasses" else "Goal achieved!"
        
        // Update goal display
        binding.goalDisplay.text = "$dailyGoal glasses"
        
        // Change colors based on progress
        val color = if (glassesConsumed >= dailyGoal) {
            R.color.accent_amber
        } else {
            R.color.primary_blue
        }
        binding.circularProgress.setIndicatorColor(ContextCompat.getColor(requireContext(), color))
    }

    /**
     * Saves hydration data to SharedPreferences
     */
    private fun saveHydrationData() {
        sharedPreferences.edit()
            .putInt("hydration_goal", dailyGoal)
            .putInt("glasses_consumed_${getTodayKey()}", glassesConsumed)
            .apply()
    }

    /**
     * Gets today's date key for SharedPreferences
     * @return String in format "yyyy-MM-dd"
     */
    private fun getTodayKey(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(Date())
    }

    /**
     * Navigates to the notifications page
     */
    private fun navigateToNotifications() {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, NotificationsFragment())
            .addToBackStack(null)
            .commit()
    }

    /**
     * Navigates to the profile page
     */
    private fun navigateToProfile() {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, ProfileFragment())
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
