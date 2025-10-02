package com.example.wellmehabittracker.fragments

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
import com.example.wellmehabittracker.adapters.MoodAdapter
import com.example.wellmehabittracker.databinding.FragmentMoodBinding
import com.example.wellmehabittracker.dialogs.MoodLogDialog
import com.example.wellmehabittracker.models.MoodEntry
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
    
    private val inspirationalQuotes = listOf(
        "Your feelings are valid and important",
        "Every emotion is a teacher in disguise",
        "Feelings are temporary, but growth is permanent",
        "You are stronger than your strongest emotion",
        "Today's mood doesn't define tomorrow's possibilities",
        "Embrace your feelings, they guide your healing",
        "Your emotional journey is uniquely yours",
        "Small steps in self-awareness create big changes"
    )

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
        
        setupUI()
        setupRecyclerView()
        setupMoodSelector()
        loadMoodEntries()
        setupFloatingActionButton()
        updateDailySummary()
        updateMoodChart()
        updateTrendChart()
    }

    /**
     * Sets up UI components and navigation
     */
    private fun setupUI() {
        // Set random inspirational quote
        binding.moodQuote.text = inspirationalQuotes.random()
        
        // Setup navigation buttons
        binding.btnNotifications.setOnClickListener {
            navigateToNotifications()
        }
        
        binding.btnProfile.setOnClickListener {
            navigateToProfile()
        }
    }

    /**
     * Sets up the RecyclerView for displaying mood history
     */
    private fun setupRecyclerView() {
        moodAdapter = MoodAdapter(
            moodEntries = moodEntries,
            onMoodEdit = { mood -> editMoodFromRecent(mood) },
            onMoodDelete = { mood -> deleteMoodFromRecent(mood) }
        )
        
        binding.moodRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = moodAdapter
            isNestedScrollingEnabled = false
        }
    }

    /**
     * Sets up the interactive mood chart
     */
    private fun setupMoodSelector() {
        // Set up click listeners for chart days
        binding.chartDay1.setOnClickListener { showDailyMoods(getDayDate(0)) }
        binding.chartDay2.setOnClickListener { showDailyMoods(getDayDate(1)) }
        binding.chartDay3.setOnClickListener { showDailyMoods(getDayDate(2)) }
        binding.chartDay4.setOnClickListener { showDailyMoods(getDayDate(3)) }
        binding.chartDay5.setOnClickListener { showDailyMoods(getDayDate(4)) }
        binding.chartDay6.setOnClickListener { showDailyMoods(getDayDate(5)) }
        binding.chartDay7.setOnClickListener { showDailyMoods(getDayDate(6)) }
    }

    /**
     * Shows daily moods dialog for a specific date
     * @param date The date to show moods for
     */
    private fun showDailyMoods(date: String) {
        val dailyMoods = moodEntries.filter { it.date == date }
        val dialog = com.example.wellmehabittracker.dialogs.DailyMoodsDialog.newInstance(date, dailyMoods)
        
        dialog.setOnMoodUpdatedListener {
            loadMoodEntries()
            updateDailySummary()
            updateMoodChart()
        }
        
        dialog.setOnAddMoodListener { selectedDate ->
            showMoodLogDialogForDate(selectedDate)
        }
        
        dialog.show(parentFragmentManager, "DailyMoodsDialog")
    }

    /**
     * Gets date for a specific day offset (0 = today, 1 = yesterday, etc.)
     */
    private fun getDayDate(daysAgo: Int): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
    }

    /**
     * Sets up the floating action button for logging mood
     */
    private fun setupFloatingActionButton() {
        binding.fabLogMood.setOnClickListener {
            showMoodLogDialog()
        }
    }

    /**
     * Shows the enhanced mood logging dialog
     */
    private fun showMoodLogDialog() {
        val dialog = MoodLogDialog.newInstance()
        dialog.setOnMoodLoggedListener { emoji, moodName, notes ->
            logMood(emoji, moodName, notes)
            Toast.makeText(context, "✨ $moodName mood logged successfully!", Toast.LENGTH_SHORT).show()
        }
        dialog.show(parentFragmentManager, "MoodLogDialog")
    }

    /**
     * Shows mood logging dialog for a specific date
     */
    private fun showMoodLogDialogForDate(date: String) {
        val dialog = MoodLogDialog.newInstance()
        dialog.setOnMoodLoggedListener { emoji, moodName, notes ->
            logMoodForDate(emoji, moodName, notes, date)
            Toast.makeText(context, "✨ $moodName mood logged for ${formatDateForDisplay(date)}!", Toast.LENGTH_SHORT).show()
        }
        dialog.show(parentFragmentManager, "MoodLogDialog")
    }

    /**
     * Logs a mood entry for today
     * @param emoji The mood emoji
     * @param moodName The mood name
     * @param notes Optional notes for the mood
     */
    private fun logMood(emoji: String, moodName: String, notes: String) {
        val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        logMoodForDate(emoji, moodName, notes, currentDate)
    }

    /**
     * Logs a mood entry for a specific date
     * @param emoji The mood emoji
     * @param moodName The mood name
     * @param notes Optional notes for the mood
     * @param date The date to log the mood for
     */
    private fun logMoodForDate(emoji: String, moodName: String, notes: String, date: String) {
        val moodId = UUID.randomUUID().toString()
        val currentTimestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        
        val moodEntry = MoodEntry(
            id = moodId,
            emoji = emoji,
            name = moodName,
            notes = notes,
            timestamp = currentTimestamp,
            date = date
        )
        
        moodEntries.add(0, moodEntry) // Add to beginning of list
        saveMoodEntriesToPreferences()
        moodAdapter.notifyItemInserted(0)
        
        // Save today's mood for HomeFragment if it's today's entry
        val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        if (date == todayDate) {
            sharedPreferences.edit()
                .putString("mood_${getTodayKey()}", "$emoji $moodName")
                .apply()
        }
        
        // Update UI
        updateDailySummary()
        updateMoodChart()
        updateTrendChart()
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
                    emoji = moodJson.optString("emoji", moodJson.optString("mood", "😊")),
                    name = moodJson.optString("name", "Great"),
                    notes = moodJson.optString("notes", ""),
                    timestamp = moodJson.optString("timestamp", moodJson.optString("time", "")),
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
                put("emoji", moodEntry.emoji)
                put("name", moodEntry.name)
                put("notes", moodEntry.notes)
                put("timestamp", moodEntry.timestamp)
                put("date", moodEntry.date)
            }
            jsonArray.put(moodJson)
        }
        
        sharedPreferences.edit()
            .putString("mood_entries", jsonArray.toString())
            .apply()
    }

    /**
     * Updates the daily mood summary
     */
    private fun updateDailySummary() {
        val today = getTodayKey()
        val todayEntries = moodEntries.filter { it.date == today }
        
        // Update entry count
        binding.todayMoodCount.text = todayEntries.size.toString()
        
        // Update current mood (latest entry)
        if (todayEntries.isNotEmpty()) {
            binding.currentMood.text = todayEntries.first().emoji
        } else {
            binding.currentMood.text = "😊"
        }
        
        // Calculate streak (days with at least one mood entry)
        val uniqueDates = moodEntries.map { it.date }.distinct().sorted().reversed()
        var streak = 0
        
        for (date in uniqueDates) {
            val daysDiff = daysBetween(date, today)
            if (daysDiff == streak) {
                streak++
            } else {
                break
            }
        }
        
        binding.moodStreak.text = streak.toString()
    }

    /**
     * Updates the weekly mood calendar
     */
    private fun updateMoodChart() {
        val dayEmojiViews = listOf(
            binding.day1Emoji, binding.day2Emoji, binding.day3Emoji,
            binding.day4Emoji, binding.day5Emoji, binding.day6Emoji, binding.day7Emoji
        )
        
        val dayLabelViews = listOf(
            binding.day1Label, binding.day2Label, binding.day3Label,
            binding.day4Label, binding.day5Label, binding.day6Label, binding.day7Label
        )
        
        // Get last 7 days of data
        val calendar = Calendar.getInstance()
        val last7Days = mutableListOf<String>()
        
        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
            last7Days.add(dateKey)
        }
        
        // Update calendar days based on mood data
        dayEmojiViews.forEachIndexed { index, emojiView ->
            val date = last7Days[index]
            val dayEntries = moodEntries.filter { it.date == date }
            
            // Update day label
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -(6 - index))
            val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
            dayLabelViews[index].text = dayFormat.format(calendar.time)
            
            if (dayEntries.isNotEmpty()) {
                // Show the most recent mood emoji for the day
                val latestMood = dayEntries.first()
                emojiView.text = latestMood.emoji
            } else {
                // No mood logged for this day
                emojiView.text = "😶"
            }
        }
    }

    /**
     * Updates the weekly mood trend chart
     */
    private fun updateTrendChart() {
        val chartBars = listOf(
            binding.chartBarDay1, binding.chartBarDay2, binding.chartBarDay3,
            binding.chartBarDay4, binding.chartBarDay5, binding.chartBarDay6, binding.chartBarDay7
        )
        
        val chartLabels = listOf(
            binding.chartLabelDay1, binding.chartLabelDay2, binding.chartLabelDay3,
            binding.chartLabelDay4, binding.chartLabelDay5, binding.chartLabelDay6, binding.chartLabelDay7
        )
        
        // Get last 7 days of data
        val calendar = Calendar.getInstance()
        val last7Days = mutableListOf<String>()
        
        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
            last7Days.add(dateKey)
        }
        
        var totalMoodScore = 0.0
        var daysWithMood = 0
        
        // Update chart bars based on mood data
        chartBars.forEachIndexed { index, barView ->
            val date = last7Days[index]
            val dayEntries = moodEntries.filter { it.date == date }
            
            // Update day label
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -(6 - index))
            val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
            chartLabels[index].text = dayFormat.format(calendar.time)
            
            if (dayEntries.isNotEmpty()) {
                // Calculate average mood score for the day
                val avgMoodScore = dayEntries.map { getMoodScore(it.emoji) }.average()
                val height = ((avgMoodScore / 7.0) * 120).toInt() + 20 // Scale to 20-140dp range
                
                val layoutParams = barView.layoutParams
                layoutParams.height = (height * resources.displayMetrics.density).toInt()
                barView.layoutParams = layoutParams
                
                // Color based on mood level
                if (avgMoodScore >= 5) {
                    barView.setBackgroundColor(resources.getColor(R.color.accent_amber, null))
                } else {
                    barView.setBackgroundColor(resources.getColor(R.color.primary_blue, null))
                }
                
                totalMoodScore += avgMoodScore
                daysWithMood++
            } else {
                // No data for this day
                val layoutParams = barView.layoutParams
                layoutParams.height = (20 * resources.displayMetrics.density).toInt()
                barView.layoutParams = layoutParams
                barView.setBackgroundColor(resources.getColor(R.color.text_light, null))
            }
        }
        
        // Update trend summary
        if (daysWithMood > 0) {
            val avgMood = totalMoodScore / daysWithMood
            val trendText = when {
                avgMood >= 6 -> "🎉 Excellent mood this week!"
                avgMood >= 5 -> "😊 Great mood this week!"
                avgMood >= 4 -> "🙂 Good mood this week!"
                avgMood >= 3 -> "😐 Average mood this week"
                else -> "💙 Take care of yourself this week"
            }
            binding.moodTrendSummary.text = trendText
        } else {
            binding.moodTrendSummary.text = "📝 Start logging your moods to see trends!"
        }
    }

    /**
     * Gets mood score for chart calculation
     */
    private fun getMoodScore(mood: String): Double {
        return when (mood) {
            "😢" -> 1.0
            "😔" -> 2.0
            "😐" -> 3.0
            "🙂" -> 4.0
            "😊" -> 5.0
            "😄" -> 6.0
            "🤩" -> 7.0
            else -> 4.0
        }
    }

    /**
     * Calculates days between two date strings
     */
    private fun daysBetween(date1: String, date2: String): Int {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return try {
            val d1 = format.parse(date1)
            val d2 = format.parse(date2)
            ((d2?.time ?: 0) - (d1?.time ?: 0)) / (1000 * 60 * 60 * 24)
        } catch (e: Exception) {
            0L
        }.toInt()
    }

    /**
     * Navigation methods
     */
    private fun navigateToNotifications() {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, NotificationsFragment())
            .addToBackStack(null)
            .commit()
    }

    private fun navigateToProfile() {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, ProfileFragment())
            .addToBackStack(null)
            .commit()
    }

    /**
     * Edits a mood entry from the recent entries list
     */
    private fun editMoodFromRecent(mood: MoodEntry) {
        val dialog = MoodLogDialog.newInstance(mood)
        dialog.setOnMoodLoggedListener { emoji, moodName, notes ->
            updateMoodEntry(mood, emoji, moodName, notes)
        }
        dialog.show(parentFragmentManager, "EditMoodDialog")
    }

    /**
     * Deletes a mood entry from the recent entries list
     */
    private fun deleteMoodFromRecent(mood: MoodEntry) {
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Delete Mood Entry")
            .setMessage("Are you sure you want to delete this mood entry?")
            .setPositiveButton("Delete") { _, _ ->
                val index = moodEntries.indexOfFirst { it.id == mood.id }
                if (index != -1) {
                    moodEntries.removeAt(index)
                    saveMoodEntriesToPreferences()
                    moodAdapter.notifyItemRemoved(index)
                    updateDailySummary()
                    updateMoodChart()
                    Toast.makeText(context, "Mood entry deleted", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /**
     * Updates an existing mood entry
     */
    private fun updateMoodEntry(originalMood: MoodEntry, newEmoji: String, newName: String, newNotes: String) {
        val index = moodEntries.indexOfFirst { it.id == originalMood.id }
        if (index != -1) {
            val updatedMood = originalMood.copy(
                emoji = newEmoji,
                name = newName,
                notes = newNotes
            )
            moodEntries[index] = updatedMood
            saveMoodEntriesToPreferences()
            moodAdapter.notifyItemChanged(index)
            updateDailySummary()
            updateMoodChart()
            Toast.makeText(context, "Mood entry updated", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Formats date for display
     */
    private fun formatDateForDisplay(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outputFormat = SimpleDateFormat("MMM d", Locale.getDefault())
            val date = inputFormat.parse(dateString)
            date?.let { outputFormat.format(it) } ?: dateString
        } catch (e: Exception) {
            dateString
        }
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
