package com.example.wellmehabittracker.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.models.MoodEntry

/**
 * RecyclerView adapter for displaying mood history
 * Each item shows mood emoji, time, and notes
 */
class MoodAdapter(
    private val moodEntries: List<MoodEntry>
) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    /**
     * ViewHolder for mood entry items
     */
    class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val moodEmoji: TextView = itemView.findViewById(R.id.mood_emoji)
        val moodTime: TextView = itemView.findViewById(R.id.mood_time)
        val moodNotes: TextView = itemView.findViewById(R.id.mood_notes)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        val moodEntry = moodEntries[position]
        
        holder.moodEmoji.text = moodEntry.mood
        holder.moodTime.text = moodEntry.time
        
        if (moodEntry.notes.isNotEmpty()) {
            holder.moodNotes.text = moodEntry.notes
            holder.moodNotes.visibility = View.VISIBLE
        } else {
            holder.moodNotes.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = moodEntries.size
}
