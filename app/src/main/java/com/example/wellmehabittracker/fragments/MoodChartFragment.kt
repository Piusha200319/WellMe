package com.example.wellmehabittracker.fragments

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.databinding.FragmentMoodChartBinding
import com.example.wellmehabittracker.models.MoodEntry
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

/**
 * MoodChartFragment - Displays mood trends using MPAndroidChart
 * Shows weekly mood visualization with line chart
 */
class MoodChartFragment : Fragment() {

    private var _binding: FragmentMoodChartBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var sharedPreferences: SharedPreferences
    private val moodEntries = mutableListOf<MoodEntry>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoodChartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        sharedPreferences = requireContext().getSharedPreferences("WellMePrefs", Context.MODE_PRIVATE)
        
        loadMoodEntries()
        setupChart()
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
    }

    /**
     * Sets up the mood trend chart
     */
    private fun setupChart() {
        val chart = binding.moodChart
        
        // Configure chart appearance
        chart.description.isEnabled = false
        chart.setTouchEnabled(true)
        chart.isDragEnabled = true
        chart.setScaleEnabled(true)
        chart.setPinchZoom(true)
        chart.setBackgroundColor(Color.WHITE)
        
        // Configure X-axis
        val xAxis = chart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.setDrawAxisLine(true)
        xAxis.granularity = 1f
        xAxis.textColor = Color.parseColor("#2E2A3B")
        
        // Configure Y-axis
        val leftAxis = chart.axisLeft
        leftAxis.setDrawGridLines(true)
        leftAxis.textColor = Color.parseColor("#2E2A3B")
        leftAxis.axisMinimum = 0f
        leftAxis.axisMaximum = 7f
        
        val rightAxis = chart.axisRight
        rightAxis.isEnabled = false
        
        // Configure legend
        val legend = chart.legend
        legend.isEnabled = true
        legend.textColor = Color.parseColor("#2E2A3B")
        
        // Create mood data
        val moodData = createMoodData()
        if (moodData.entryCount > 0) {
            chart.data = moodData
            chart.invalidate()
        } else {
            binding.noDataText.visibility = View.VISIBLE
            chart.visibility = View.GONE
        }
    }

    /**
     * Creates mood trend data for the chart
     * @return LineData object with mood entries
     */
    private fun createMoodData(): LineData {
        val entries = mutableListOf<Entry>()
        val labels = mutableListOf<String>()
        
        // Get last 7 days of mood data
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        
        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dateKey = dateFormat.format(calendar.time)
            
            // Find mood entry for this date
            val moodEntry = moodEntries.find { it.date == dateKey }
            val moodValue = if (moodEntry != null) {
                getMoodValue(moodEntry.emoji)
            } else {
                0f // No mood logged
            }
            
            entries.add(Entry((6 - i).toFloat(), moodValue))
            labels.add(SimpleDateFormat("MMM dd", Locale.getDefault()).format(calendar.time))
        }
        
        // Create dataset
        val dataSet = LineDataSet(entries, "Mood Trend").apply {
            color = Color.parseColor("#7B2CBF")
            setCircleColor(Color.parseColor("#7B2CBF"))
            lineWidth = 3f
            circleRadius = 6f
            setDrawCircleHole(false)
            setDrawValues(false)
            setDrawFilled(true)
            fillColor = Color.parseColor("#7B2CBF")
            fillAlpha = 50
        }
        
        // Set X-axis labels
        binding.moodChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        
        return LineData(dataSet)
    }

    /**
     * Converts mood emoji to numeric value for chart
     * @param mood The mood emoji
     * @return Float value from 1-7
     */
    private fun getMoodValue(mood: String): Float {
        return when (mood) {
            "😢" -> 1f
            "😔" -> 2f
            "😐" -> 3f
            "🙂" -> 4f
            "😊" -> 5f
            "😄" -> 6f
            "🤩" -> 7f
            else -> 0f
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
