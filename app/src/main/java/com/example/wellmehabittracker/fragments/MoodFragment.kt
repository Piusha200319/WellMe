package com.example.wellmehabittracker.fragments

import android.content.Context
import android.content.Intent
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
import com.example.wellmehabittracker.adapters.MoodAdapter
import com.example.wellmehabittracker.databinding.FragmentMoodBinding
import com.example.wellmehabittracker.models.MoodEntry
import com.google.android.material.floatingactionbutton.FloatingActionButton
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

/**
 * MoodFragment - Manages mood journaling with emoji selector
 * Allows users to log moods, add notes, and view mood history
 */
class MoodFragment : Fragment() {

    private var _binding: FragmentMoodBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var moodAdapter: MoodAdapter
    private val moodEntries = mutableListOf<MoodEntry>()
    
    private val moodEmojis = listOf("😢", "😔", "😐", "🙂", "😊", "😄", "🤩")
    private var selectedMood = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoodBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        sharedPreferences = requireContext().getSharedPreferences("WellMePrefs", Context.MODE_PRIVATE)
        
        setupRecyclerView()
        setupMoodSelector()
        loadMoodEntries()
        setupFloatingActionButton()
    }

    /**
     * Sets up the RecyclerView for displaying mood history
     */
    private fun setupRecyclerView() {
        moodAdapter = MoodAdapter(moodEntries)
        
        binding.moodRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = moodAdapter
        }
    }

    /**
     * Sets up the mood emoji selector
     */
    private fun setupMoodSelector() {
        // Set up click listeners for mood emojis
        binding.moodSad.setOnClickListener { selectMood("😢") }
        binding.moodDown.setOnClickListener { selectMood("😔") }
        binding.moodNeutral.setOnClickListener { selectMood("😐") }
        binding.moodSlightlyHappy.setOnClickListener { selectMood("🙂") }
        binding.moodHappy.setOnClickListener { selectMood("😊") }
        binding.moodVeryHappy.setOnClickListener { selectMood("😄") }
        binding.moodExcited.setOnClickListener { selectMood("🤩") }
    }

    /**
     * Selects a mood emoji and updates UI
     * @param mood The selected mood emoji
     */
    private fun selectMood(mood: String) {
        selectedMood = mood
        clearMoodSelection()
        
        // Highlight selected mood
        when (mood) {
            "😢" -> binding.moodSad.setBackgroundResource(R.drawable.selected_mood_background)
            "😔" -> binding.moodDown.setBackgroundResource(R.drawable.selected_mood_background)
            "😐" -> binding.moodNeutral.setBackgroundResource(R.drawable.selected_mood_background)
            "🙂" -> binding.moodSlightlyHappy.setBackgroundResource(R.drawable.selected_mood_background)
            "😊" -> binding.moodHappy.setBackgroundResource(R.drawable.selected_mood_background)
            "😄" -> binding.moodVeryHappy.setBackgroundResource(R.drawable.selected_mood_background)
            "🤩" -> binding.moodExcited.setBackgroundResource(R.drawable.selected_mood_background)
        }
    }

    /**
     * Clears all mood selection backgrounds
     */
    private fun clearMoodSelection() {
        binding.moodSad.setBackgroundResource(android.R.color.transparent)
        binding.moodDown.setBackgroundResource(android.R.color.transparent)
        binding.moodNeutral.setBackgroundResource(android.R.color.transparent)
        binding.moodSlightlyHappy.setBackgroundResource(android.R.color.transparent)
        binding.moodHappy.setBackgroundResource(android.R.color.transparent)
        binding.moodVeryHappy.setBackgroundResource(android.R.color.transparent)
        binding.moodExcited.setBackgroundResource(android.R.color.transparent)
    }

    /**
     * Sets up the floating action button for logging mood
     */
    private fun setupFloatingActionButton() {
        binding.fabLogMood.setOnClickListener {
            if (selectedMood.isNotEmpty()) {
                showMoodNotesDialog()
            } else {
                Toast.makeText(context, "Please select a mood first", Toast.LENGTH_SHORT).show()
            }
        }
        
        // Chart button
        binding.btnMoodChart.setOnClickListener {
            // Navigate to mood chart fragment
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, MoodChartFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    /**
     * Shows dialog to add notes for the mood entry
     */
    private fun showMoodNotesDialog() {
        val editText = EditText(context).apply {
            hint = getString(R.string.enter_notes)
        }

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Log Mood: $selectedMood")
            .setMessage("Add notes (optional)")
            .setView(editText)
            .setPositiveButton("Log Mood") { _, _ ->
                val notes = editText.text.toString().trim()
                logMood(selectedMood, notes)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /**
     * Logs a mood entry
     * @param mood The mood emoji
     * @param notes Optional notes for the mood
     */
    private fun logMood(mood: String, notes: String) {
        val moodId = UUID.randomUUID().toString()
        val currentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        
        val moodEntry = MoodEntry(
            id = moodId,
            mood = mood,
            notes = notes,
            time = currentTime,
            date = currentDate
        )
        
        moodEntries.add(0, moodEntry) // Add to beginning of list
        saveMoodEntriesToPreferences()
        moodAdapter.notifyItemInserted(0)
        
        // Save today's mood for HomeFragment
        sharedPreferences.edit()
            .putString("mood_${getTodayKey()}", mood)
            .apply()
        
        Toast.makeText(context, "Mood logged successfully", Toast.LENGTH_SHORT).show()
        clearMoodSelection()
        selectedMood = ""
    }

    /**
     * Loads mood entries from SharedPreferences
     */
    private fun loadMoodEntries() {
        moodEntries.clear()
        val moodsJson = sharedPreferences.getString("mood_entries", "[]")
        
        try {
            val jsonArray = JSONArray(moodsJson)
            for (i in 0 until jsonArray.length()) {
                val moodJson = jsonArray.getJSONObject(i)
                val moodEntry = MoodEntry(
                    id = moodJson.getString("id"),
                    mood = moodJson.getString("mood"),
                    notes = moodJson.getString("notes"),
                    time = moodJson.getString("time"),
                    date = moodJson.getString("date")
                )
                moodEntries.add(moodEntry)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        moodAdapter.notifyDataSetChanged()
    }

    /**
     * Saves mood entries to SharedPreferences
     */
    private fun saveMoodEntriesToPreferences() {
        val jsonArray = JSONArray()
        moodEntries.forEach { moodEntry ->
            val moodJson = JSONObject().apply {
                put("id", moodEntry.id)
                put("mood", moodEntry.mood)
                put("notes", moodEntry.notes)
                put("time", moodEntry.time)
                put("date", moodEntry.date)
            }
            jsonArray.put(moodJson)
        }
        
        sharedPreferences.edit()
            .putString("mood_entries", jsonArray.toString())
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
