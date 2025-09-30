package com.example.wellmehabittracker.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.models.Habit

/**
 * RecyclerView adapter for displaying habits list
 * Each item shows a checkbox and habit name
 */
class HabitsAdapter(
    private val habits: MutableList<Habit>,
    private val onHabitToggle: (Habit, Boolean) -> Unit
) : RecyclerView.Adapter<HabitsAdapter.HabitViewHolder>() {

    /**
     * ViewHolder for habit items
     */
    class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val habitCheckBox: CheckBox = itemView.findViewById(R.id.habit_checkbox)
        val habitName: TextView = itemView.findViewById(R.id.habit_name)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        
        holder.habitName.text = habit.name
        holder.habitCheckBox.isChecked = habit.isCompleted
        
        // Set click listener for checkbox
        holder.habitCheckBox.setOnCheckedChangeListener { _, isChecked ->
            onHabitToggle(habit, isChecked)
        }
    }

    override fun getItemCount(): Int = habits.size
}
