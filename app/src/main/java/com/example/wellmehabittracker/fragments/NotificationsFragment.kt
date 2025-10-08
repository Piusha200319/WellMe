package com.example.wellmehabittracker.fragments

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.adapters.NotificationsAdapter
import com.example.wellmehabittracker.databinding.FragmentNotificationsBinding
import com.example.wellmehabittracker.models.NotificationItem
import java.text.SimpleDateFormat
import java.util.*

/**
 * NotificationsFragment - Displays app notifications
 * Shows hydration reminders, habit completion notifications, etc.
 */
class NotificationsFragment : Fragment() {

    private var _binding: FragmentNotificationsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var notificationsAdapter: NotificationsAdapter
    private val notificationsList = mutableListOf<NotificationItem>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotificationsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        sharedPreferences = requireContext().getSharedPreferences("WellMePrefs", Context.MODE_PRIVATE)
        
        setupRecyclerView()
        loadNotifications()
    }

    /**
     * Sets up the RecyclerView for displaying notifications
     */
    private fun setupRecyclerView() {
        notificationsAdapter = NotificationsAdapter(notificationsList)
        
        binding.notificationsRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = notificationsAdapter
        }
    }

    /**
     * Loads notifications from SharedPreferences
     */
    private fun loadNotifications() {
        notificationsList.clear()
        
        // Add sample notifications
        val currentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val currentDate = SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date())
        
        notificationsList.addAll(listOf(
            NotificationItem(
                id = "1",
                title = "Hydration Reminder",
                message = "Time to drink a glass of water! 💧",
                time = currentTime,
                date = currentDate,
                type = "hydration",
                isRead = false
            ),
            NotificationItem(
                id = "2",
                title = "Habit Completed!",
                message = "Great job completing your morning meditation! 🧘‍♀️",
                time = "09:30",
                date = currentDate,
                type = "habit",
                isRead = true
            ),
            NotificationItem(
                id = "3",
                title = "Daily Goal Achieved",
                message = "Congratulations! You've completed all your habits today! 🎉",
                time = "18:45",
                date = "Yesterday",
                type = "achievement",
                isRead = true
            ),
            NotificationItem(
                id = "4",
                title = "Mood Check-in",
                message = "How are you feeling today? Log your mood to track your wellness journey.",
                time = "14:20",
                date = "Yesterday",
                type = "mood",
                isRead = false
            ),
            NotificationItem(
                id = "5",
                title = "Weekly Summary",
                message = "Your wellness score this week: 85% - Keep up the great work! 📊",
                time = "10:00",
                date = "2 days ago",
                type = "summary",
                isRead = true
            )
        ))
        
        notificationsAdapter.notifyDataSetChanged()
        updateNotificationCount()
    }

    /**
     * Updates the notification count display
     */
    private fun updateNotificationCount() {
        val unreadCount = notificationsList.count { !it.isRead }
        if (unreadCount > 0) {
            binding.notificationCount.text = "$unreadCount new notifications"
            binding.notificationCount.visibility = View.VISIBLE
        } else {
            binding.notificationCount.visibility = View.GONE
        }
    }

    override fun onResume() {
        super.onResume()
        // Update notifications when returning to this fragment
        loadNotifications()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

