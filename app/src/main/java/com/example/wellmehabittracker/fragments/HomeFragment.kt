package com.example.wellmehabittracker.fragments

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.databinding.FragmentHomeBinding
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

/**
 * Enhanced HomeFragment - Beautiful comprehensive wellness dashboard
 * Real-time data from habits, mood, and hydration with intelligent analytics
 */
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var sharedPreferences: SharedPreferences
    
    private val motivationalQuotes = listOf(
        "Every small step counts towards wellness",
        "Progress, not perfection, is the goal",
        "Your wellness journey is uniquely yours",
        "Small habits create big transformations",
        "Today's choices shape tomorrow's health",
        "Consistency is the key to lasting change",
        "Wellness is a journey, not a destination",
        "You are stronger than you think"
    )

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
        loadRealTimeData()
    }

    override fun onResume() {
        super.onResume()
        // Refresh data when returning to home page
        loadRealTimeData()
    }

    /**
     * Sets up the UI components and click listeners
     */
    private fun setupUI() {
        // Set random motivational quote
        binding.motivationalQuote.text = motivationalQuotes.random()
        
        // Set dynamic greeting based on time
        val greeting = getTimeBasedGreeting()
        binding.greetingTime.text = greeting
        
        // Set current date
        val dateFormat = SimpleDateFormat("EEEE, MMMM dd", Locale.getDefault())
        binding.currentDate.text = dateFormat.format(Date())
        
        // Set user greeting
        val userName = sharedPreferences.getString("user_name", "User")
        binding.userGreeting.text = "Welcome back, $userName!"
        
        // Setup click listeners
        binding.btnProfile.setOnClickListener {
            navigateToProfile()
        }
        
        binding.btnNotifications.setOnClickListener {
            navigateToNotifications()
        }
    }

    /**
     * Gets time-based greeting message
     */
    private fun getTimeBasedGreeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            in 17..20 -> "Good Evening"
            else -> "Good Night"
        }
    }

    /**
     * Loads real-time data from all wellness categories
     */
    private fun loadRealTimeData() {
        val todayKey = getTodayKey()
        
        // Load habits data
        val habitsData = loadHabitsData(todayKey)
        updateHabitsUI(habitsData)
        
        // Load mood data
        val moodData = loadMoodData(todayKey)
        updateMoodUI(moodData)
        
        // Load hydration data
        val hydrationData = loadHydrationData(todayKey)
        updateHydrationUI(hydrationData)
        
        // Calculate and update overall wellness score
        updateOverallWellnessScore(habitsData, moodData, hydrationData)
        
        // Load and update weekly summary
        updateWeeklySummary()
    }

    /**
     * Loads habits data for today
     */
    private fun loadHabitsData(todayKey: String): HabitsData {
        val habitsJson = sharedPreferences.getString("habits_list", "[]")
        var totalHabits = 0
        var completedHabits = 0
        
        try {
            val jsonArray = JSONArray(habitsJson)
            totalHabits = jsonArray.length()
            
            for (i in 0 until jsonArray.length()) {
                val habit = jsonArray.getJSONObject(i)
                val isCompleted = habit.optBoolean("isCompleted", false)
                
                if (isCompleted) {
                    completedHabits++
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        return HabitsData(totalHabits, completedHabits)
    }

    /**
     * Loads mood data for today
     */
    private fun loadMoodData(todayKey: String): MoodData {
        val moodsJson = sharedPreferences.getString("mood_entries", "[]")
        var todayEntries = 0
        var latestMood = ""
        var latestEmoji = "😊"
        
        try {
            val jsonArray = JSONArray(moodsJson)
            
            for (i in 0 until jsonArray.length()) {
                val mood = jsonArray.getJSONObject(i)
                val date = mood.getString("date")
                
                if (date == todayKey) {
                    todayEntries++
                    if (latestMood.isEmpty()) { // Get the first (most recent) entry
                        latestMood = mood.optString("name", "Great")
                        latestEmoji = mood.optString("emoji", "😊")
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        return MoodData(todayEntries, latestMood, latestEmoji)
    }

    /**
     * Loads hydration data for today
     */
    private fun loadHydrationData(todayKey: String): HydrationData {
        val dailyGoal = sharedPreferences.getInt("hydration_goal", 8)
        val glassesConsumed = sharedPreferences.getInt("glasses_consumed_$todayKey", 0)
        
        return HydrationData(dailyGoal, glassesConsumed)
    }

    /**
     * Updates habits UI with real-time data
     */
    private fun updateHabitsUI(data: HabitsData) {
        val percentage = if (data.total > 0) (data.completed * 100) / data.total else 0
        
        // Quick stats card
        binding.habitsCompletedCount.text = "${data.completed}/${data.total}"
        binding.habitsMiniProgress.max = data.total
        binding.habitsMiniProgress.progress = data.completed
        
        // Detailed card
        binding.habitsPercentage.text = "$percentage%"
        binding.habitsProgressText.text = "${data.completed} of ${data.total} habits completed"
        binding.habitsProgressBar.max = data.total
        binding.habitsProgressBar.progress = data.completed
        
        // Calculate streak (simplified for demo)
        val streak = calculateHabitsStreak()
        binding.habitsStreakInfo.text = "🔥 $streak day streak"
        
        // Update progress bar color based on completion
        val color = if (percentage >= 80) R.color.accent_amber else R.color.primary_blue
        binding.habitsProgressBar.progressTintList = ContextCompat.getColorStateList(requireContext(), color)
        binding.habitsMiniProgress.progressTintList = ContextCompat.getColorStateList(requireContext(), color)
    }

    /**
     * Updates mood UI with real-time data
     */
    private fun updateMoodUI(data: MoodData) {
        binding.moodEmojiDisplay.text = data.emoji
        
        if (data.entriesCount > 0) {
            binding.moodStatus.text = "Feeling ${data.latestMood}"
            binding.moodEntriesCount.text = "${data.entriesCount} ${if (data.entriesCount == 1) "entry" else "entries"} today"
        } else {
            binding.moodStatus.text = "No mood logged yet"
            binding.moodEntriesCount.text = "0 entries today"
            binding.moodEmojiDisplay.text = "😊"
        }
    }

    /**
     * Updates hydration UI with real-time data
     */
    private fun updateHydrationUI(data: HydrationData) {
        val percentage = if (data.goal > 0) (data.consumed * 100) / data.goal else 0
        val remaining = Math.max(0, data.goal - data.consumed)
        
        // Quick stats card
        binding.hydrationGlassesCount.text = "${data.consumed}/${data.goal}"
        binding.hydrationMiniProgress.max = data.goal
        binding.hydrationMiniProgress.progress = data.consumed
        
        // Detailed card
        binding.hydrationPercentage.text = "$percentage%"
        binding.hydrationProgressText.text = "${data.consumed} of ${data.goal} glasses consumed"
        binding.hydrationProgressBar.max = data.goal
        binding.hydrationProgressBar.progress = data.consumed
        binding.hydrationRemaining.text = if (remaining > 0) "$remaining glasses remaining" else "Goal achieved!"
        binding.hydrationGoalInfo.text = "Goal: ${data.goal} glasses"
        
        // Update progress bar color based on completion
        val color = if (percentage >= 100) R.color.accent_amber else R.color.primary_blue
        binding.hydrationProgressBar.progressTintList = ContextCompat.getColorStateList(requireContext(), color)
        binding.hydrationMiniProgress.progressTintList = ContextCompat.getColorStateList(requireContext(), color)
    }

    /**
     * Updates overall wellness score with enhanced UI
     */
    private fun updateOverallWellnessScore(habits: HabitsData, mood: MoodData, hydration: HydrationData) {
        val habitScore = if (habits.total > 0) (habits.completed * 100) / habits.total else 0
        val moodScore = if (mood.entriesCount > 0) 100 else 0 // Simple: 100% if any mood logged
        val hydrationScore = if (hydration.goal > 0) Math.min(100, (hydration.consumed * 100) / hydration.goal) else 0
        
        val overallScore = (habitScore + moodScore + hydrationScore) / 3
        
        // Update main progress circle
        binding.overallPercentage.text = "$overallScore%"
        binding.overallProgressCircle.progress = overallScore
        
        // Update individual score displays
        binding.habitsScoreDisplay.text = "$habitScore%"
        binding.moodScoreDisplay.text = if (mood.entriesCount > 0) "✓" else "—"
        binding.hydrationScoreDisplay.text = "$hydrationScore%"
        
        // Update circle color based on score
        val color = when {
            overallScore >= 80 -> R.color.accent_amber
            overallScore >= 60 -> R.color.primary_blue
            else -> R.color.text_light
        }
        binding.overallProgressCircle.setIndicatorColor(ContextCompat.getColor(requireContext(), color))
        
        // Update status message based on score
        val statusMessage = when {
            overallScore >= 90 -> "🏆 Outstanding wellness day! You're crushing it!"
            overallScore >= 80 -> "🌟 Excellent progress! You're doing amazing!"
            overallScore >= 70 -> "💪 Great job! Keep up the momentum!"
            overallScore >= 60 -> "👍 Good work! You're on the right track!"
            overallScore >= 40 -> "🚀 Making progress! Every step counts!"
            overallScore >= 20 -> "💙 Getting started! Small steps lead to big changes!"
            else -> "🌱 Begin your wellness journey today!"
        }
        binding.wellnessStatusMessage.text = statusMessage
        
        // Update score breakdown colors
        updateScoreBreakdownColors(habitScore, moodScore, hydrationScore)
    }

    /**
     * Updates colors for score breakdown indicators
     */
    private fun updateScoreBreakdownColors(habitScore: Int, moodScore: Int, hydrationScore: Int) {
        // Update habits score color
        val habitsColor = if (habitScore >= 80) R.color.accent_amber else R.color.primary_blue
        binding.habitsScoreDisplay.setTextColor(ContextCompat.getColor(requireContext(), habitsColor))
        
        // Update mood score color
        val moodColor = if (moodScore > 0) R.color.accent_amber else R.color.text_light
        binding.moodScoreDisplay.setTextColor(ContextCompat.getColor(requireContext(), moodColor))
        
        // Update hydration score color
        val hydrationColor = if (hydrationScore >= 100) R.color.accent_amber else R.color.primary_blue
        binding.hydrationScoreDisplay.setTextColor(ContextCompat.getColor(requireContext(), hydrationColor))
    }

    /**
     * Updates weekly summary with historical data
     */
    private fun updateWeeklySummary() {
        val calendar = Calendar.getInstance()
        var weeklyHabitsTotal = 0
        var weeklyHabitsCompleted = 0
        var weeklyMoodEntries = 0
        var weeklyHydrationTotal = 0
        var weeklyHydrationConsumed = 0
        
        // Calculate last 7 days
        for (i in 0..6) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
            
            // Habits data
            val dayHabits = loadHabitsData(dateKey)
            weeklyHabitsTotal += dayHabits.total
            weeklyHabitsCompleted += dayHabits.completed
            
            // Mood data
            val dayMood = loadMoodData(dateKey)
            weeklyMoodEntries += dayMood.entriesCount
            
            // Hydration data
            val dayHydration = loadHydrationData(dateKey)
            weeklyHydrationTotal += dayHydration.goal
            weeklyHydrationConsumed += dayHydration.consumed
        }
        
        val weeklyHabitsPercentage = if (weeklyHabitsTotal > 0) (weeklyHabitsCompleted * 100) / weeklyHabitsTotal else 0
        val weeklyHydrationPercentage = if (weeklyHydrationTotal > 0) (weeklyHydrationConsumed * 100) / weeklyHydrationTotal else 0
        
        binding.weeklyHabitsScore.text = "$weeklyHabitsPercentage%"
        binding.weeklyMoodScore.text = weeklyMoodEntries.toString()
        binding.weeklyHydrationScore.text = "$weeklyHydrationPercentage%"
        
        // Motivational message based on performance
        val avgScore = (weeklyHabitsPercentage + weeklyHydrationPercentage) / 2
        val motivationMessage = when {
            avgScore >= 80 -> "Outstanding wellness week! 🌟"
            avgScore >= 60 -> "Great progress this week! 💪"
            avgScore >= 40 -> "Keep building those habits! 🚀"
            else -> "Every step counts towards wellness! 💙"
        }
        binding.weeklyMotivation.text = motivationMessage
    }

    /**
     * Calculates habits streak (simplified)
     */
    private fun calculateHabitsStreak(): Int {
        // Simplified streak calculation - could be enhanced
        val calendar = Calendar.getInstance()
        var streak = 0
        
        for (i in 0..6) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
            val dayHabits = loadHabitsData(dateKey)
            
            if (dayHabits.total > 0 && dayHabits.completed >= (dayHabits.total * 0.8)) {
                streak++
            } else {
                break
            }
        }
        
        return streak
    }

    // Data classes for organized data handling
    data class HabitsData(val total: Int, val completed: Int)
    data class MoodData(val entriesCount: Int, val latestMood: String, val emoji: String)
    data class HydrationData(val goal: Int, val consumed: Int)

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
