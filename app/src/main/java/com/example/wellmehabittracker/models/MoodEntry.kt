package com.example.wellmehabittracker.models

/**
 * Data class representing a mood entry
 * @param id Unique identifier for the mood entry
 * @param mood The mood emoji
 * @param notes Optional notes for the mood
 * @param time Time when the mood was logged
 * @param date Date when the mood was logged
 */
data class MoodEntry(
    val id: String,
    val mood: String,
    val notes: String,
    val time: String,
    val date: String
)
