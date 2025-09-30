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
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.databinding.FragmentHydrationBinding
import com.example.wellmehabittracker.receivers.HydrationReminderReceiver
import java.text.SimpleDateFormat
import java.util.*

/**
 * HydrationFragment - Manages daily water intake tracking
 * Allows users to set daily goals, track glasses consumed, and set reminders
 */
class HydrationFragment : Fragment() {

    private var _binding: FragmentHydrationBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var sharedPreferences: SharedPreferences
    private var dailyGoal = 8
    private var glassesConsumed = 0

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
    }

    /**
     * Sets up UI components and click listeners
     */
    private fun setupUI() {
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
        
        // Update progress display
        updateProgressDisplay()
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
        glassesConsumed++
        saveHydrationData()
        updateProgressDisplay()
        
        Toast.makeText(context, "Glass of water added! 💧", Toast.LENGTH_SHORT).show()
        
        // Check if goal is reached
        if (glassesConsumed >= dailyGoal) {
            Toast.makeText(context, "🎉 Congratulations! You've reached your daily goal!", Toast.LENGTH_LONG).show()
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
                if (newGoal != null && newGoal > 0) {
                    dailyGoal = newGoal
                    saveHydrationData()
                    updateProgressDisplay()
                    Toast.makeText(context, "Daily goal set to $dailyGoal glasses", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Please enter a valid number", Toast.LENGTH_SHORT).show()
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
     * Updates the progress display
     */
    private fun updateProgressDisplay() {
        binding.glassesConsumed.text = "$glassesConsumed"
        binding.dailyGoal.text = "/ $dailyGoal"
        
        // Update circular progress
        val progressPercentage = if (dailyGoal > 0) (glassesConsumed * 100) / dailyGoal else 0
        binding.circularProgress.progress = progressPercentage
        binding.progressPercentage.text = "$progressPercentage%"
        
        // Update progress bar
        binding.progressBar.max = dailyGoal
        binding.progressBar.progress = glassesConsumed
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
