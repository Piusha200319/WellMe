package com.example.wellmehabittracker.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.models.NotificationItem
import com.google.android.material.card.MaterialCardView

/**
 * NotificationsAdapter - RecyclerView adapter for displaying notifications
 * Handles different notification types with appropriate styling
 */
class NotificationsAdapter(
    private val notifications: MutableList<NotificationItem>
) : RecyclerView.Adapter<NotificationsAdapter.NotificationViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)
        return NotificationViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        val notification = notifications[position]
        holder.bind(notification)
    }

    override fun getItemCount(): Int = notifications.size

    /**
     * ViewHolder for notification items
     */
    class NotificationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: MaterialCardView = itemView.findViewById(R.id.notification_card)
        private val titleText: TextView = itemView.findViewById(R.id.notification_title)
        private val messageText: TextView = itemView.findViewById(R.id.notification_message)
        private val timeText: TextView = itemView.findViewById(R.id.notification_time)
        private val dateText: TextView = itemView.findViewById(R.id.notification_date)
        private val typeIndicator: View = itemView.findViewById(R.id.notification_type_indicator)

        fun bind(notification: NotificationItem) {
            titleText.text = notification.title
            messageText.text = notification.message
            timeText.text = notification.time
            dateText.text = notification.date

            // Set notification type styling
            when (notification.type) {
                "hydration" -> {
                    typeIndicator.setBackgroundColor(itemView.context.getColor(R.color.primary_blue))
                }
                "habit" -> {
                    typeIndicator.setBackgroundColor(itemView.context.getColor(R.color.accent_amber))
                }
                "achievement" -> {
                    typeIndicator.setBackgroundColor(itemView.context.getColor(R.color.accent_amber))
                }
                "mood" -> {
                    typeIndicator.setBackgroundColor(itemView.context.getColor(R.color.secondary_blue))
                }
                "summary" -> {
                    typeIndicator.setBackgroundColor(itemView.context.getColor(R.color.primary_blue))
                }
                else -> {
                    typeIndicator.setBackgroundColor(itemView.context.getColor(R.color.primary_blue))
                }
            }

            // Set read/unread styling
            if (notification.isRead) {
                cardView.setCardBackgroundColor(itemView.context.getColor(R.color.white))
                titleText.setTextColor(itemView.context.getColor(R.color.text_light))
                messageText.setTextColor(itemView.context.getColor(R.color.text_light))
            } else {
                cardView.setCardBackgroundColor(itemView.context.getColor(R.color.primary_background))
                titleText.setTextColor(itemView.context.getColor(R.color.primary_blue))
                messageText.setTextColor(itemView.context.getColor(R.color.text_light))
            }
        }
    }
}
