package com.example.wellmehabittracker.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Data class representing a mood entry
 * @param id Unique identifier for the mood entry
 * @param emoji The mood emoji
 * @param name The mood name (e.g., "Great", "Good", etc.)
 * @param notes Optional notes for the mood
 * @param timestamp Full timestamp when the mood was logged
 * @param date Date when the mood was logged (yyyy-MM-dd format)
 */
@Parcelize
data class MoodEntry(
    val id: String,
    val emoji: String,
    val name: String,
    val notes: String,
    val timestamp: String,
    val date: String
) : Parcelable
