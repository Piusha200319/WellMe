package com.example.wellmehabittracker.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.models.MoodEntry
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.*

/**
 * RecyclerView adapter for displaying daily mood entries with edit/delete functionality
 */
class DailyMoodsAdapter(
    private val moods: MutableList<MoodEntry>,
    private val onMoodEdit: (MoodEntry) -> Unit,
    private val onMoodDelete: (MoodEntry) -> Unit
) : RecyclerView.Adapter<DailyMoodsAdapter.DailyMoodViewHolder>() {

    /**
     * ViewHolder for daily mood items
     */
    class DailyMoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val moodEmoji: TextView = itemView.findViewById(R.id.mood_emoji)
        val moodName: TextView = itemView.findViewById(R.id.mood_name)
        val moodTime: TextView = itemView.findViewById(R.id.mood_time)
        val moodNotes: TextView = itemView.findViewById(R.id.mood_notes)
        val btnMoodMenu: ImageView = itemView.findViewById(R.id.btn_mood_menu)
        val expandedActions: LinearLayout = itemView.findViewById(R.id.expanded_actions)
        val btnEditMood: MaterialButton = itemView.findViewById(R.id.btn_edit_mood)
        val btnDeleteMood: MaterialButton = itemView.findViewById(R.id.btn_delete_mood)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DailyMoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_daily_mood, parent, false)
        return DailyMoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: DailyMoodViewHolder, position: Int) {
        val mood = moods[position]

        // Set mood info
        holder.moodEmoji.text = mood.emoji
        holder.moodName.text = mood.name
        holder.moodTime.text = formatTime(mood.timestamp)

        // Set notes visibility and content
        if (mood.notes.isNotEmpty()) {
            holder.moodNotes.text = mood.notes
            holder.moodNotes.visibility = View.VISIBLE
        } else {
            holder.moodNotes.visibility = View.GONE
        }

        // Setup click listeners
        setupClickListeners(holder, mood)
    }

    private fun setupClickListeners(holder: DailyMoodViewHolder, mood: MoodEntry) {
        // Menu button
        holder.btnMoodMenu.setOnClickListener {
            toggleExpandedActions(holder)
        }

        // Edit button
        holder.btnEditMood.setOnClickListener {
            onMoodEdit(mood)
            holder.expandedActions.visibility = View.GONE
        }

        // Delete button
        holder.btnDeleteMood.setOnClickListener {
            onMoodDelete(mood)
            holder.expandedActions.visibility = View.GONE
        }
    }

    private fun toggleExpandedActions(holder: DailyMoodViewHolder) {
        if (holder.expandedActions.visibility == View.VISIBLE) {
            holder.expandedActions.visibility = View.GONE
        } else {
            holder.expandedActions.visibility = View.VISIBLE
        }
    }

    private fun formatTime(timestamp: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val outputFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
            val date = inputFormat.parse(timestamp)
            date?.let { outputFormat.format(it) } ?: timestamp
        } catch (e: Exception) {
            // Try alternative format
            try {
                val inputFormat2 = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                val outputFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
                val date = inputFormat2.parse(timestamp)
                date?.let { outputFormat.format(it) } ?: timestamp
            } catch (e2: Exception) {
                timestamp
            }
        }
    }

    override fun getItemCount(): Int = moods.size
}
