package com.example.wellmehabittracker.models

/**
 * Data class representing a habit
 * @param id Unique identifier for the habit
 * @param name The name of the habit
 * @param isCompleted Whether the habit is completed today
 */
data class Habit(
    val id: String,
    val name: String,
    val isCompleted: Boolean = false
)
