package com.example.wellmehabittracker.models

/**
 * Data class representing a notification item
 * @param id Unique identifier for the notification
 * @param title The notification title
 * @param message The notification message
 * @param time Time when the notification was created
 * @param date Date when the notification was created
 * @param type Type of notification (hydration, habit, mood, etc.)
 * @param isRead Whether the notification has been read
 */
data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val time: String,
    val date: String,
    val type: String,
    val isRead: Boolean = false
)

