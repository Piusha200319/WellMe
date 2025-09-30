package com.example.wellmehabittracker.fragments

import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.adapters.HabitsAdapter
import com.example.wellmehabittracker.databinding.FragmentHabitsBinding
import com.example.wellmehabittracker.models.Habit
import com.google.android.material.floatingactionbutton.FloatingActionButton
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
        
        setupRecyclerView()
        loadHabits()
        setupFloatingActionButton()
    }

    /**
     * Sets up the RecyclerView for displaying habits
     */
    private fun setupRecyclerView() {
        habitsAdapter = HabitsAdapter(habitsList) { habit, isCompleted ->
            toggleHabitCompletion(habit, isCompleted)
        }
        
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
            showAddHabitDialog()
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
                    isCompleted = habitJson.getBoolean("isCompleted")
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
     * Shows dialog to add a new habit
     */
    private fun showAddHabitDialog() {
        val editText = EditText(context).apply {
            hint = getString(R.string.enter_habit_name)
        }

        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.add_habit))
            .setView(editText)
            .setPositiveButton(getString(R.string.save)) { _, _ ->
                val habitName = editText.text.toString().trim()
                if (!TextUtils.isEmpty(habitName)) {
                    addHabit(habitName)
                } else {
                    Toast.makeText(context, "Please enter a habit name", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    /**
     * Adds a new habit to the list
     * @param habitName The name of the habit to add
     */
    private fun addHabit(habitName: String) {
        val habitId = UUID.randomUUID().toString()
        val newHabit = Habit(habitId, habitName, false)
        
        habitsList.add(newHabit)
        saveHabitsToPreferences()
        habitsAdapter.notifyItemInserted(habitsList.size - 1)
        updateSummary()
        
        Toast.makeText(context, "Habit added successfully", Toast.LENGTH_SHORT).show()
    }

    /**
     * Toggles habit completion status
     * @param habit The habit to toggle
     * @param isCompleted The new completion status
     */
    private fun toggleHabitCompletion(habit: Habit, isCompleted: Boolean) {
        val habitIndex = habitsList.indexOfFirst { it.id == habit.id }
        if (habitIndex != -1) {
            habitsList[habitIndex] = habit.copy(isCompleted = isCompleted)
            saveHabitsToPreferences()
            habitsAdapter.notifyItemChanged(habitIndex)
            updateSummary()
        }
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
                put("isCompleted", habit.isCompleted)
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
        
        binding.habitsSummary.text = "You completed $completedCount/$totalCount habits today"
        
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
