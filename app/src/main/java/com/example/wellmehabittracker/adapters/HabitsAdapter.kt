package com.example.wellmehabittracker.adapters

import android.animation.ObjectAnimator
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.models.Habit
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

/**
 * Enhanced RecyclerView adapter for displaying habits with detailed information
 * Supports completion tracking, editing, and deletion
 */
class HabitsAdapter(
    private val habits: MutableList<Habit>,
    private val onHabitComplete: (Habit) -> Unit,
    private val onHabitEdit: (Habit) -> Unit,
    private val onHabitDelete: (Habit) -> Unit
) : RecyclerView.Adapter<HabitsAdapter.HabitViewHolder>() {

    /**
     * ViewHolder for enhanced habit items
     */
    class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val habitCard: MaterialCardView = itemView.findViewById(R.id.habit_card)
        val colorIndicator: View = itemView.findViewById(R.id.habit_color_indicator)
        val categoryEmoji: TextView = itemView.findViewById(R.id.habit_category_emoji)
        val habitName: TextView = itemView.findViewById(R.id.habit_name)
        val habitStreak: TextView = itemView.findViewById(R.id.habit_streak)
        val habitDescription: TextView = itemView.findViewById(R.id.habit_description)
        val habitProgressText: TextView = itemView.findViewById(R.id.habit_progress_text)
        val habitPercentage: TextView = itemView.findViewById(R.id.habit_percentage)
        val habitProgressBar: ProgressBar = itemView.findViewById(R.id.habit_progress_bar)
        val btnCompleteHabit: MaterialButton = itemView.findViewById(R.id.btn_complete_habit)
        val btnHabitMenu: ImageView = itemView.findViewById(R.id.btn_habit_menu)
        val expandedActions: LinearLayout = itemView.findViewById(R.id.expanded_actions)
        val btnEditHabit: MaterialButton = itemView.findViewById(R.id.btn_edit_habit)
        val btnDeleteHabit: MaterialButton = itemView.findViewById(R.id.btn_delete_habit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        
        // Set basic info
        holder.habitName.text = habit.name
        holder.categoryEmoji.text = getCategoryEmoji(habit.category)
        
        // Set description visibility
        if (habit.description.isNotEmpty()) {
            holder.habitDescription.text = habit.description
            holder.habitDescription.visibility = View.VISIBLE
        } else {
            holder.habitDescription.visibility = View.GONE
        }
        
        // Set color indicator
        try {
            holder.colorIndicator.setBackgroundColor(Color.parseColor(habit.color))
        } catch (e: IllegalArgumentException) {
            holder.colorIndicator.setBackgroundColor(
                ContextCompat.getColor(holder.itemView.context, R.color.primary_blue)
            )
        }
        
        // Set streak
        holder.habitStreak.text = "🔥 ${habit.streak}"
        
        // Calculate and set progress
        val percentage = if (habit.targetCount > 0) {
            (habit.currentCount * 100) / habit.targetCount
        } else 0
        
        holder.habitProgressText.text = "${habit.currentCount} of ${habit.targetCount} completed today"
        holder.habitPercentage.text = "$percentage%"
        holder.habitProgressBar.progress = percentage
        
        // Update completion button based on progress
        updateCompletionButton(holder, habit)
        
        // Set click listeners
        setupClickListeners(holder, habit, position)
    }
    
    private fun getCategoryEmoji(category: String): String {
        return when (category) {
            "Health" -> "🏥"
            "Fitness" -> "💪"
            "Mindfulness" -> "🧠"
            "Productivity" -> "⚡"
            "Social" -> "👥"
            else -> "📝"
        }
    }
    
    private fun updateCompletionButton(holder: HabitViewHolder, habit: Habit) {
        val context = holder.itemView.context
        
        if (habit.currentCount >= habit.targetCount) {
            // Completed
            holder.btnCompleteHabit.apply {
                setBackgroundColor(ContextCompat.getColor(context, R.color.accent_amber))
                setIconResource(R.drawable.ic_check)
                isEnabled = false
            }
        } else {
            // Not completed
            holder.btnCompleteHabit.apply {
                setBackgroundColor(ContextCompat.getColor(context, R.color.primary_blue))
                setIconResource(R.drawable.ic_add)
                isEnabled = true
            }
        }
    }
    
    private fun setupClickListeners(holder: HabitViewHolder, habit: Habit, position: Int) {
        // Completion button
        holder.btnCompleteHabit.setOnClickListener {
            if (habit.currentCount < habit.targetCount) {
                onHabitComplete(habit)
                
                // Animate button press
                val scaleDown = ObjectAnimator.ofFloat(holder.btnCompleteHabit, "scaleX", 1f, 0.9f)
                val scaleUp = ObjectAnimator.ofFloat(holder.btnCompleteHabit, "scaleX", 0.9f, 1f)
                scaleDown.duration = 100
                scaleUp.duration = 100
                scaleDown.start()
                scaleUp.startDelay = 100
                scaleUp.start()
            }
        }
        
        // Menu button
        holder.btnHabitMenu.setOnClickListener {
            toggleExpandedActions(holder)
        }
        
        // Edit button
        holder.btnEditHabit.setOnClickListener {
            onHabitEdit(habit)
            holder.expandedActions.visibility = View.GONE
        }
        
        // Delete button
        holder.btnDeleteHabit.setOnClickListener {
            onHabitDelete(habit)
            holder.expandedActions.visibility = View.GONE
        }
    }
    
    private fun toggleExpandedActions(holder: HabitViewHolder) {
        if (holder.expandedActions.visibility == View.VISIBLE) {
            holder.expandedActions.visibility = View.GONE
        } else {
            holder.expandedActions.visibility = View.VISIBLE
        }
    }

    override fun getItemCount(): Int = habits.size
}
