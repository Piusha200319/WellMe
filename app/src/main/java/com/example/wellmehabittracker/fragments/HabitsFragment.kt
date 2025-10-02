package com.example.wellmehabittracker.fragments

import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.adapters.HabitsAdapter
import com.example.wellmehabittracker.databinding.FragmentHabitsBinding
import com.example.wellmehabittracker.dialogs.HabitFormDialog
import com.example.wellmehabittracker.models.Habit
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

/**
 * HabitsFragment - Manages daily habits with CRUD operations
 * Allows users to add, edit, delete habits and track completion
 */
class HabitsFragment : Fragment() {

    private var _binding: FragmentHabitsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var habitsAdapter: HabitsAdapter
    private val habitsList = mutableListOf<Habit>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHabitsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        sharedPreferences = requireContext().getSharedPreferences("WellMePrefs", Context.MODE_PRIVATE)
        
        setupUI()
        setupRecyclerView()
        loadHabits()
        setupFloatingActionButton()
    }

    /**
     * Sets up the UI components and click listeners
     */
    private fun setupUI() {
        // Setup click listeners
        binding.btnProfile.setOnClickListener {
            navigateToProfile()
        }
        
        binding.btnNotifications.setOnClickListener {
            navigateToNotifications()
        }
    }

    /**
     * Sets up the RecyclerView for displaying habits
     */
    private fun setupRecyclerView() {
        habitsAdapter = HabitsAdapter(
            habits = habitsList,
            onHabitComplete = { habit -> completeHabit(habit) },
            onHabitEdit = { habit -> editHabit(habit) },
            onHabitDelete = { habit -> deleteHabit(habit) }
        )
        
        binding.habitsRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = habitsAdapter
        }
    }

    /**
     * Sets up the floating action button for adding new habits
     */
    private fun setupFloatingActionButton() {
        binding.fabAddHabit.setOnClickListener {
            showHabitFormDialog()
        }
    }

    /**
     * Loads habits from SharedPreferences
     */
    private fun loadHabits() {
        habitsList.clear()
        val habitsJson = sharedPreferences.getString("habits_list", "[]")
        
        try {
            val jsonArray = JSONArray(habitsJson)
            for (i in 0 until jsonArray.length()) {
                val habitJson = jsonArray.getJSONObject(i)
                val habit = Habit(
                    id = habitJson.getString("id"),
                    name = habitJson.getString("name"),
                    description = habitJson.optString("description", ""),
                    category = habitJson.optString("category", "General"),
                    icon = habitJson.optString("icon", "default"),
                    color = habitJson.optString("color", "#1E88E5"),
                    targetCount = habitJson.optInt("targetCount", 1),
                    currentCount = habitJson.optInt("currentCount", 0),
                    streak = habitJson.optInt("streak", 0),
                    isCompleted = habitJson.optBoolean("isCompleted", false),
                    createdDate = habitJson.optString("createdDate", ""),
                    reminderTime = habitJson.optString("reminderTime", "")
                )
                habitsList.add(habit)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        habitsAdapter.notifyDataSetChanged()
        updateSummary()
    }

    /**
     * Shows the enhanced habit form dialog for adding new habits
     */
    private fun showHabitFormDialog() {
        val dialog = HabitFormDialog.newInstance()
        dialog.setOnHabitSavedListener { habit ->
            addHabit(habit)
        }
        dialog.show(parentFragmentManager, "HabitFormDialog")
    }

    /**
     * Adds a new habit to the list
     * @param habit The habit to add
     */
    private fun addHabit(habit: Habit) {
        habitsList.add(habit)
        saveHabitsToPreferences()
        habitsAdapter.notifyItemInserted(habitsList.size - 1)
        updateSummary()
        
        Toast.makeText(context, "Habit added successfully", Toast.LENGTH_SHORT).show()
    }

    /**
     * Completes a habit (increments current count)
     * @param habit The habit to complete
     */
    private fun completeHabit(habit: Habit) {
        val habitIndex = habitsList.indexOfFirst { it.id == habit.id }
        if (habitIndex != -1) {
            val updatedHabit = habit.copy(
                currentCount = habit.currentCount + 1,
                isCompleted = (habit.currentCount + 1) >= habit.targetCount
            )
            habitsList[habitIndex] = updatedHabit
            saveHabitsToPreferences()
            habitsAdapter.notifyItemChanged(habitIndex)
            updateSummary()
            
            // Show completion feedback
            if (updatedHabit.isCompleted) {
                Toast.makeText(context, "🎉 Habit completed for today!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * Shows edit dialog for a habit
     * @param habit The habit to edit
     */
    private fun editHabit(habit: Habit) {
        val dialog = HabitFormDialog.newInstance(habit)
        dialog.setOnHabitSavedListener { updatedHabit ->
            updateHabit(updatedHabit)
        }
        dialog.show(parentFragmentManager, "HabitFormDialog")
    }

    /**
     * Updates an existing habit
     * @param updatedHabit The updated habit
     */
    private fun updateHabit(updatedHabit: Habit) {
        val habitIndex = habitsList.indexOfFirst { it.id == updatedHabit.id }
        if (habitIndex != -1) {
            habitsList[habitIndex] = updatedHabit
            saveHabitsToPreferences()
            habitsAdapter.notifyItemChanged(habitIndex)
            updateSummary()
            
            Toast.makeText(context, "Habit updated successfully", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Shows confirmation dialog and deletes a habit
     * @param habit The habit to delete
     */
    private fun deleteHabit(habit: Habit) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete '${habit.name}'? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                val habitIndex = habitsList.indexOfFirst { it.id == habit.id }
                if (habitIndex != -1) {
                    habitsList.removeAt(habitIndex)
                    saveHabitsToPreferences()
                    habitsAdapter.notifyItemRemoved(habitIndex)
                    updateSummary()
                    
                    Toast.makeText(context, "Habit deleted", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /**
     * Saves habits list to SharedPreferences
     */
    private fun saveHabitsToPreferences() {
        val jsonArray = JSONArray()
        habitsList.forEach { habit ->
            val habitJson = JSONObject().apply {
                put("id", habit.id)
                put("name", habit.name)
                put("description", habit.description)
                put("category", habit.category)
                put("icon", habit.icon)
                put("color", habit.color)
                put("targetCount", habit.targetCount)
                put("currentCount", habit.currentCount)
                put("streak", habit.streak)
                put("isCompleted", habit.isCompleted)
                put("createdDate", habit.createdDate)
                put("reminderTime", habit.reminderTime)
            }
            jsonArray.put(habitJson)
        }
        
        sharedPreferences.edit()
            .putString("habits_list", jsonArray.toString())
            .putInt("total_habits", habitsList.size)
            .apply()
    }

    /**
     * Updates the summary text showing completed habits
     */
    private fun updateSummary() {
        val completedCount = habitsList.count { it.isCompleted }
        val totalCount = habitsList.size
        val totalCurrentCount = habitsList.sumOf { it.currentCount }
        val totalTargetCount = habitsList.sumOf { it.targetCount }
        
        // Update daily progress
        binding.habitsProgressText.text = "$completedCount/$totalCount habits completed"
        val percentage = if (totalCount > 0) (completedCount * 100) / totalCount else 0
        binding.habitsPercentage.text = "$percentage%"
        
        // Update weekly progress
        val maxStreak = habitsList.maxOfOrNull { it.streak } ?: 0
        val avgProgress = if (totalTargetCount > 0) (totalCurrentCount * 100) / totalTargetCount else 0
        
        binding.weeklyCompleted.text = completedCount.toString()
        binding.weeklyStreak.text = maxStreak.toString()
        binding.weeklyAverage.text = "$avgProgress%"
        binding.weeklyProgressBar.progress = percentage
        
        // Save completion count for HomeFragment
        sharedPreferences.edit()
            .putInt("completed_habits_${getTodayKey()}", completedCount)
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
     * Navigates to the profile page
     */
    private fun navigateToProfile() {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, ProfileFragment())
            .addToBackStack(null)
            .commit()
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
