package com.example.wellmehabittracker.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.models.MoodEntry
import java.text.SimpleDateFormat
import java.util.*

/**
 * RecyclerView adapter for displaying mood history with edit/delete functionality
 * Each item shows mood emoji, name, time, and notes with action menu
 */
class MoodAdapter(
    private val moodEntries: MutableList<MoodEntry>,
    private val onMoodEdit: (MoodEntry) -> Unit,
    private val onMoodDelete: (MoodEntry) -> Unit
) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    /**
     * ViewHolder for mood entry items
     */
    class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val moodEmoji: TextView = itemView.findViewById(R.id.mood_emoji)
        val moodName: TextView = itemView.findViewById(R.id.mood_name)
        val moodTime: TextView = itemView.findViewById(R.id.mood_time)
        val moodDate: TextView = itemView.findViewById(R.id.mood_date)
        val moodNotes: TextView = itemView.findViewById(R.id.mood_notes)
        val btnMoodMenu: ImageView = itemView.findViewById(R.id.btn_mood_menu)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        val moodEntry = moodEntries[position]
        
        // Set mood info
        holder.moodEmoji.text = moodEntry.emoji
        holder.moodName.text = moodEntry.name
        holder.moodTime.text = formatTime(moodEntry.timestamp)
        holder.moodDate.text = formatDate(moodEntry.timestamp)
        
        // Set notes visibility and content
        if (moodEntry.notes.isNotEmpty()) {
            holder.moodNotes.text = moodEntry.notes
            holder.moodNotes.visibility = View.VISIBLE
        } else {
            holder.moodNotes.visibility = View.GONE
        }

        // Setup menu button
        holder.btnMoodMenu.setOnClickListener {
            showPopupMenu(holder.btnMoodMenu, moodEntry, position)
        }
    }

    private fun formatTime(timestamp: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val date = inputFormat.parse(timestamp) ?: return timestamp
            
            val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
            timeFormat.format(date)
        } catch (e: Exception) {
            timestamp
        }
    }

    private fun formatDate(timestamp: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val date = inputFormat.parse(timestamp) ?: return timestamp
            
            val now = Date()
            val diffInMillis = now.time - date.time
            val diffInDays = diffInMillis / (1000 * 60 * 60 * 24)

            when {
                diffInDays < 1 -> "Today"
                diffInDays < 2 -> "Yesterday"
                diffInDays < 7 -> {
                    val dayFormat = SimpleDateFormat("EEEE", Locale.getDefault())
                    dayFormat.format(date)
                }
                else -> {
                    val dateFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
                    dateFormat.format(date)
                }
            }
        } catch (e: Exception) {
            timestamp
        }
    }

    private fun showPopupMenu(view: View, moodEntry: MoodEntry, position: Int) {
        val popup = PopupMenu(view.context, view)
        popup.menuInflater.inflate(R.menu.mood_item_menu, popup.menu)
        
        popup.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_edit_mood -> {
                    onMoodEdit(moodEntry)
                    true
                }
                R.id.action_delete_mood -> {
                    onMoodDelete(moodEntry)
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    override fun getItemCount(): Int = moodEntries.size
}
