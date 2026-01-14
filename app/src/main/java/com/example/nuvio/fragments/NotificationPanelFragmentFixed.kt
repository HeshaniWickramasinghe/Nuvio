package com.example.nuvio.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.nuvio.R
import com.example.nuvio.adapters.NotificationsAdapter
import com.example.nuvio.data.AppNotification
import com.example.nuvio.data.NotificationManager
import com.example.nuvio.data.NotificationType
import com.example.nuvio.data.DataManager
import java.time.LocalDateTime

class NotificationPanelFragmentFixed : Fragment() {

    private lateinit var notificationsRecyclerView: RecyclerView
    private lateinit var notificationsAdapter: NotificationsAdapter
    private lateinit var tvTotalNotifications: TextView
    private lateinit var tvUnreadCount: TextView
    private lateinit var btnFilterAll: Button
    private lateinit var btnFilterUnread: Button
    private lateinit var btnFilterHydration: Button
    private lateinit var btnClearAll: ImageButton

    private var allNotifications = mutableListOf<AppNotification>()
    private var filteredNotifications = mutableListOf<AppNotification>()
    private var currentFilter = FilterType.ALL
    
    private lateinit var notificationManager: NotificationManager
    private lateinit var dataManager: DataManager

    enum class FilterType {
        ALL, UNREAD, HYDRATION
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_notification_panel, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        android.util.Log.d("NotificationPanelFragmentFixed", "onViewCreated called")
        
        try {
            // Initialize managers
            notificationManager = NotificationManager.getInstance(requireContext())
            dataManager = DataManager.getInstance(requireContext())
            
            setupUI(view)
            loadNotifications()
            setupRecyclerView(view)
            updateNotificationStats()
            android.util.Log.d("NotificationPanelFragmentFixed", "Notification panel setup completed successfully")
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragmentFixed", "Error in onViewCreated", e)
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Refresh notifications when returning to this fragment
        try {
            android.util.Log.d("NotificationPanelFragmentFixed", "onResume - refreshing notifications")
            loadNotifications()
            updateNotificationStats()
            applyCurrentFilter()
            notificationsAdapter.updateNotifications(filteredNotifications)
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragmentFixed", "Error refreshing notifications", e)
        }
    }

    private fun setupUI(view: View) {
        try {
            android.util.Log.d("NotificationPanelFragmentFixed", "Setting up UI...")
            
            val btnBack = view.findViewById<ImageButton>(R.id.btn_back)
            btnClearAll = view.findViewById<ImageButton>(R.id.btn_clear_all)
            tvTotalNotifications = view.findViewById<TextView>(R.id.tv_total_notifications)
            tvUnreadCount = view.findViewById<TextView>(R.id.tv_unread_count)
            btnFilterAll = view.findViewById<Button>(R.id.btn_filter_all)
            btnFilterUnread = view.findViewById<Button>(R.id.btn_filter_unread)
            btnFilterHydration = view.findViewById<Button>(R.id.btn_filter_hydration)

            android.util.Log.d("NotificationPanelFragmentFixed", "Views found: back=${btnBack != null}, clear=${btnClearAll != null}, total=${tvTotalNotifications != null}, unread=${tvUnreadCount != null}")

            btnBack?.setOnClickListener {
                android.util.Log.d("NotificationPanelFragmentFixed", "Back button clicked!")
                findNavController().navigateUp()
            }

            btnClearAll?.setOnClickListener {
                android.util.Log.d("NotificationPanelFragmentFixed", "Clear all button clicked!")
                clearAllNotifications()
            }

            btnFilterAll?.setOnClickListener {
                android.util.Log.d("NotificationPanelFragmentFixed", "Filter All clicked!")
                setFilter(FilterType.ALL)
            }

            btnFilterUnread?.setOnClickListener {
                android.util.Log.d("NotificationPanelFragmentFixed", "Filter Unread clicked!")
                setFilter(FilterType.UNREAD)
            }

            btnFilterHydration?.setOnClickListener {
                android.util.Log.d("NotificationPanelFragmentFixed", "Filter Hydration clicked!")
                setFilter(FilterType.HYDRATION)
            }

            android.util.Log.d("NotificationPanelFragmentFixed", "UI setup completed successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragmentFixed", "Error setting up UI", e)
        }
    }

    private fun setupRecyclerView(view: View) {
        try {
            android.util.Log.d("NotificationPanelFragmentFixed", "Setting up RecyclerView...")
            
            notificationsRecyclerView = view.findViewById<RecyclerView>(R.id.notifications_recycler_view)
            
            notificationsAdapter = NotificationsAdapter(
                filteredNotifications,
                onNotificationClick = { notification ->
                    android.util.Log.d("NotificationPanelFragmentFixed", "Notification clicked: ${notification.title}")
                    markNotificationAsRead(notification.id)
                },
                onNotificationAction = { notification ->
                    android.util.Log.d("NotificationPanelFragmentFixed", "Notification action clicked: ${notification.title}")
                    showNotificationActionDialog(notification)
                }
            )
            
            notificationsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
            notificationsRecyclerView.adapter = notificationsAdapter
            
            android.util.Log.d("NotificationPanelFragmentFixed", "RecyclerView setup completed successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragmentFixed", "Error setting up RecyclerView", e)
        }
    }

    private fun loadNotifications() {
        try {
            android.util.Log.d("NotificationPanelFragmentFixed", "Loading notifications...")
            
            // First, try to load existing notifications
            val existingNotifications = notificationManager.loadNotifications()
            android.util.Log.d("NotificationPanelFragmentFixed", "Loaded ${existingNotifications.size} existing notifications")
            
            // If no notifications exist, create some sample ones to ensure the page works
            if (existingNotifications.isEmpty()) {
                android.util.Log.d("NotificationPanelFragmentFixed", "No existing notifications, creating sample ones")
                createSampleNotifications()
            } else {
                allNotifications.clear()
                allNotifications.addAll(existingNotifications)
            }
            
            // Try to generate new notifications from user data
            try {
                val newNotifications = notificationManager.generateNotificationsFromUserData()
                android.util.Log.d("NotificationPanelFragmentFixed", "Generated ${newNotifications.size} new notifications")
                
                // Add new notifications that don't already exist
                for (newNotification in newNotifications) {
                    val exists = allNotifications.any { existing ->
                        existing.title == newNotification.title && 
                        existing.message == newNotification.message &&
                        existing.type == newNotification.type
                    }
                    
                    if (!exists) {
                        allNotifications.add(newNotification)
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("NotificationPanelFragmentFixed", "Error generating notifications from user data", e)
            }
            
            // Sort by timestamp (newest first)
            allNotifications.sortByDescending { it.timestamp }
            
            // Save notifications
            notificationManager.saveNotifications(allNotifications)
            
            applyCurrentFilter()
            
            android.util.Log.d("NotificationPanelFragmentFixed", "Notifications loaded: ${allNotifications.size} items")
            
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragmentFixed", "Error loading notifications", e)
        }
    }
    
    private fun createSampleNotifications() {
        try {
            android.util.Log.d("NotificationPanelFragmentFixed", "Creating sample notifications...")
            
            val now = LocalDateTime.now()
            
            allNotifications.clear()
            
            // Always include hydration notifications
            val hydrationNotifications = listOf(
                notificationManager.forceGenerateHydrationNotification().copy(
                    id = System.currentTimeMillis(),
                    timestamp = now.minusMinutes(2),
                    isRead = false
                ),
                notificationManager.forceGenerateHydrationNotification().copy(
                    id = System.currentTimeMillis() + 4,
                    timestamp = now.minusHours(4),
                    isRead = true
                )
            )
            
            allNotifications.addAll(hydrationNotifications)
            allNotifications.addAll(listOf(
                AppNotification(
                    id = System.currentTimeMillis() + 1,
                    title = "🏃 Habit Reminder",
                    message = "Don't forget to complete your daily exercise routine!",
                    type = NotificationType.HABIT_REMINDER,
                    timestamp = now.minusMinutes(15),
                    isRead = true
                ),
                AppNotification(
                    id = System.currentTimeMillis() + 2,
                    title = "😊 Mood Check-in",
                    message = "How are you feeling today? Take a moment to log your mood.",
                    type = NotificationType.MOOD_REMINDER,
                    timestamp = now.minusHours(1),
                    isRead = false
                ),
                AppNotification(
                    id = System.currentTimeMillis() + 3,
                    title = "🎉 Achievement Unlocked!",
                    message = "Congratulations! You've completed 7 days of hydration tracking.",
                    type = NotificationType.ACHIEVEMENT,
                    timestamp = now.minusHours(3),
                    isRead = true
                ),
                AppNotification(
                    id = System.currentTimeMillis() + 5,
                    title = "📱 Welcome to Nuvio!",
                    message = "Start your wellness journey by tracking your habits, mood, and hydration.",
                    type = NotificationType.GENERAL,
                    timestamp = now.minusDays(1),
                    isRead = false
                ),
                AppNotification(
                    id = System.currentTimeMillis() + 6,
                    title = "💧 Hydration Reminder",
                    message = "Time to hydrate! Your body needs water to function properly.",
                    type = NotificationType.HYDRATION_REMINDER,
                    timestamp = now.minusMinutes(5),
                    isRead = false
                ),
                AppNotification(
                    id = System.currentTimeMillis() + 7,
                    title = "💧 Hydration Reminder",
                    message = "Stay refreshed! Don't forget to drink water regularly.",
                    type = NotificationType.HYDRATION_REMINDER,
                    timestamp = now.minusHours(2),
                    isRead = true
                )
            ))
            
            android.util.Log.d("NotificationPanelFragmentFixed", "Created ${allNotifications.size} sample notifications with ${hydrationNotifications.size} hydration reminders")
            
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragmentFixed", "Error creating sample notifications", e)
        }
    }

    private fun setFilter(filterType: FilterType) {
        try {
            android.util.Log.d("NotificationPanelFragmentFixed", "Setting filter to: $filterType")
            
            currentFilter = filterType
            
            // Update button states
            updateFilterButtons()
            
            // Apply filter
            applyCurrentFilter()
            
            // Update adapter
            notificationsAdapter.updateNotifications(filteredNotifications)
            
            android.util.Log.d("NotificationPanelFragmentFixed", "Filter applied successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragmentFixed", "Error setting filter", e)
        }
    }

    private fun updateFilterButtons() {
        // Reset all buttons to secondary style
        btnFilterAll.setBackgroundResource(R.drawable.button_secondary)
        btnFilterAll.setTextColor(requireContext().getColor(R.color.button_text_secondary))
        
        btnFilterUnread.setBackgroundResource(R.drawable.button_secondary)
        btnFilterUnread.setTextColor(requireContext().getColor(R.color.button_text_secondary))
        
        btnFilterHydration.setBackgroundResource(R.drawable.button_secondary)
        btnFilterHydration.setTextColor(requireContext().getColor(R.color.button_text_secondary))
        
        // Set active button to primary style
        when (currentFilter) {
            FilterType.ALL -> {
                btnFilterAll.setBackgroundResource(R.drawable.button_primary)
                btnFilterAll.setTextColor(requireContext().getColor(R.color.button_text_primary))
            }
            FilterType.UNREAD -> {
                btnFilterUnread.setBackgroundResource(R.drawable.button_primary)
                btnFilterUnread.setTextColor(requireContext().getColor(R.color.button_text_primary))
            }
            FilterType.HYDRATION -> {
                btnFilterHydration.setBackgroundResource(R.drawable.button_primary)
                btnFilterHydration.setTextColor(requireContext().getColor(R.color.button_text_primary))
            }
        }
    }

    private fun applyCurrentFilter() {
        filteredNotifications.clear()
        
        when (currentFilter) {
            FilterType.ALL -> filteredNotifications.addAll(allNotifications)
            FilterType.UNREAD -> filteredNotifications.addAll(allNotifications.filter { !it.isRead })
            FilterType.HYDRATION -> filteredNotifications.addAll(allNotifications.filter { it.type == NotificationType.HYDRATION_REMINDER })
        }
        
        // Sort by timestamp (newest first)
        filteredNotifications.sortByDescending { it.timestamp }
        
        android.util.Log.d("NotificationPanelFragmentFixed", "Filter applied: ${filteredNotifications.size} notifications")
    }

    private fun updateNotificationStats() {
        try {
            val totalCount = allNotifications.size
            val unreadCount = allNotifications.count { !it.isRead }
            
            tvTotalNotifications.text = totalCount.toString()
            tvUnreadCount.text = unreadCount.toString()
            
            android.util.Log.d("NotificationPanelFragmentFixed", "Stats updated: total=$totalCount, unread=$unreadCount")
            
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragmentFixed", "Error updating stats", e)
        }
    }

    private fun markNotificationAsRead(notificationId: Long) {
        try {
            val index = allNotifications.indexOfFirst { it.id == notificationId }
            if (index != -1) {
                allNotifications[index] = allNotifications[index].copy(isRead = true)
                
                // Save to storage
                notificationManager.markNotificationAsRead(notificationId)
                
                applyCurrentFilter()
                notificationsAdapter.updateNotifications(filteredNotifications)
                updateNotificationStats()
                
                android.util.Log.d("NotificationPanelFragmentFixed", "Notification $notificationId marked as read")
            }
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragmentFixed", "Error marking notification as read", e)
        }
    }

    private fun clearAllNotifications() {
        try {
            android.util.Log.d("NotificationPanelFragmentFixed", "Clearing all notifications")
            
            allNotifications.clear()
            filteredNotifications.clear()
            notificationsAdapter.clearAllNotifications()
            
            // Clear from storage
            notificationManager.clearAllNotifications()
            
            updateNotificationStats()
            
            Toast.makeText(requireContext(), "All notifications cleared", Toast.LENGTH_SHORT).show()
            
            android.util.Log.d("NotificationPanelFragmentFixed", "All notifications cleared successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragmentFixed", "Error clearing notifications", e)
        }
    }

    private fun showNotificationActionDialog(notification: AppNotification) {
        try {
            val options = arrayOf("Mark as Read", "Delete", "View Details")
            
            androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle(notification.title)
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> markNotificationAsRead(notification.id)
                        1 -> removeNotification(notification.id)
                        2 -> showNotificationDetails(notification)
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
                
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragmentFixed", "Error showing action dialog", e)
        }
    }

    private fun removeNotification(notificationId: Long) {
        try {
            allNotifications.removeAll { it.id == notificationId }
            
            // Remove from storage
            notificationManager.removeNotification(notificationId)
            
            applyCurrentFilter()
            notificationsAdapter.updateNotifications(filteredNotifications)
            updateNotificationStats()
            
            android.util.Log.d("NotificationPanelFragmentFixed", "Notification $notificationId removed")
            
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragmentFixed", "Error removing notification", e)
        }
    }

    private fun showNotificationDetails(notification: AppNotification) {
        try {
            val message = buildString {
                append(notification.message)
                append("\n\n")
                append("Type: ${notification.type.name.replace("_", " ")}")
                append("\n")
                append("Time: ${formatDateTime(notification.timestamp)}")
                if (notification.actionData != null) {
                    append("\n")
                    append("Action: ${notification.actionData}")
                }
            }
            
            androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle(notification.title)
                .setMessage(message)
                .setPositiveButton("Mark as Read") { _, _ ->
                    markNotificationAsRead(notification.id)
                }
                .setNegativeButton("Close", null)
                .show()
                
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragmentFixed", "Error showing notification details", e)
        }
    }
    
    private fun formatDateTime(dateTime: LocalDateTime): String {
        return dateTime.format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' HH:mm"))
    }
}
