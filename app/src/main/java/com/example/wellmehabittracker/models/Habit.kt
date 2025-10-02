package com.example.wellmehabittracker.models

/**
 * Data class representing a habit with detailed information
 * @param id Unique identifier for the habit
 * @param name The name of the habit
 * @param description Optional description of the habit
 * @param category Category of the habit (Health, Fitness, Mindfulness, etc.)
 * @param icon Icon identifier for the habit
 * @param color Color theme for the habit
 * @param targetCount Daily target count (default 1 for simple habits)
 * @param currentCount Current completion count for today
 * @param streak Current streak in days
 * @param isCompleted Whether the habit is completed today
 * @param createdDate Date when habit was created
 * @param reminderTime Optional reminder time
 */
data class Habit(
    val id: String,
    val name: String,
    val description: String = "",
    val category: String = "General",
    val icon: String = "default",
    val color: String = "#1E88E5",
    val targetCount: Int = 1,
    val currentCount: Int = 0,
    val streak: Int = 0,
    val isCompleted: Boolean = false,
    val createdDate: String = "",
    val reminderTime: String = ""
)
