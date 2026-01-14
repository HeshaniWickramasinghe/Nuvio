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
import com.example.nuvio.data.NotificationType
import java.time.LocalDateTime

class NotificationPanelFragment : Fragment() {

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
        
        android.util.Log.d("NotificationPanelFragment", "onViewCreated called")
        
        try {
            setupUI(view)
            setupRecyclerView(view)
            loadSampleNotifications()
            updateNotificationStats()
            android.util.Log.d("NotificationPanelFragment", "Notification panel setup completed successfully")
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragment", "Error in onViewCreated", e)
        }
    }

    private fun setupUI(view: View) {
        try {
            android.util.Log.d("NotificationPanelFragment", "Setting up UI...")
            
            val btnBack = view.findViewById<ImageButton>(R.id.btn_back)
            btnClearAll = view.findViewById<ImageButton>(R.id.btn_clear_all)
            tvTotalNotifications = view.findViewById<TextView>(R.id.tv_total_notifications)
            tvUnreadCount = view.findViewById<TextView>(R.id.tv_unread_count)
            btnFilterAll = view.findViewById<Button>(R.id.btn_filter_all)
            btnFilterUnread = view.findViewById<Button>(R.id.btn_filter_unread)
            btnFilterHydration = view.findViewById<Button>(R.id.btn_filter_hydration)

            android.util.Log.d("NotificationPanelFragment", "Views found: back=${btnBack != null}, clear=${btnClearAll != null}, total=${tvTotalNotifications != null}, unread=${tvUnreadCount != null}")

            btnBack?.setOnClickListener {
                android.util.Log.d("NotificationPanelFragment", "Back button clicked!")
                findNavController().navigateUp()
            }

            btnClearAll?.setOnClickListener {
                android.util.Log.d("NotificationPanelFragment", "Clear all button clicked!")
                clearAllNotifications()
            }

            btnFilterAll?.setOnClickListener {
                android.util.Log.d("NotificationPanelFragment", "Filter All clicked!")
                setFilter(FilterType.ALL)
            }

            btnFilterUnread?.setOnClickListener {
                android.util.Log.d("NotificationPanelFragment", "Filter Unread clicked!")
                setFilter(FilterType.UNREAD)
            }

            btnFilterHydration?.setOnClickListener {
                android.util.Log.d("NotificationPanelFragment", "Filter Hydration clicked!")
                setFilter(FilterType.HYDRATION)
            }

            android.util.Log.d("NotificationPanelFragment", "UI setup completed successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragment", "Error setting up UI", e)
        }
    }

    private fun setupRecyclerView(view: View) {
        try {
            android.util.Log.d("NotificationPanelFragment", "Setting up RecyclerView...")
            
            notificationsRecyclerView = view.findViewById<RecyclerView>(R.id.notifications_recycler_view)
            
            if (notificationsRecyclerView == null) {
                android.util.Log.e("NotificationPanelFragment", "RecyclerView not found!")
                return
            }
            
            android.util.Log.d("NotificationPanelFragment", "RecyclerView found: ${notificationsRecyclerView != null}")
            android.util.Log.d("NotificationPanelFragment", "Initial filtered notifications count: ${filteredNotifications.size}")
            
            notificationsAdapter = NotificationsAdapter(
                filteredNotifications,
                onNotificationClick = { notification ->
                    android.util.Log.d("NotificationPanelFragment", "Notification clicked: ${notification.title}")
                    markNotificationAsRead(notification.id)
                },
                onNotificationAction = { notification ->
                    android.util.Log.d("NotificationPanelFragment", "Notification action clicked: ${notification.title}")
                    showNotificationActionDialog(notification)
                }
            )
            
            notificationsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
            notificationsRecyclerView.adapter = notificationsAdapter
            
            android.util.Log.d("NotificationPanelFragment", "RecyclerView setup completed successfully")
            android.util.Log.d("NotificationPanelFragment", "Adapter item count: ${notificationsAdapter.itemCount}")
            
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragment", "Error setting up RecyclerView", e)
        }
    }

    private fun loadSampleNotifications() {
        try {
            android.util.Log.d("NotificationPanelFragment", "Loading sample notifications...")
            
            allNotifications.clear()
            
            // Add sample notifications
            allNotifications.addAll(listOf(
                AppNotification(
                    id = 1,
                    title = "💧 Hydration Reminder",
                    message = "Time to hydrate! Your body needs water to function properly.",
                    type = NotificationType.HYDRATION_REMINDER,
                    timestamp = LocalDateTime.now().minusMinutes(2),
                    isRead = false
                ),
                AppNotification(
                    id = 2,
                    title = "🏃 Habit Reminder",
                    message = "Don't forget to complete your daily exercise routine!",
                    type = NotificationType.HABIT_REMINDER,
                    timestamp = LocalDateTime.now().minusMinutes(15),
                    isRead = true
                ),
                AppNotification(
                    id = 3,
                    title = "😊 Mood Check-in",
                    message = "How are you feeling today? Take a moment to log your mood.",
                    type = NotificationType.MOOD_REMINDER,
                    timestamp = LocalDateTime.now().minusHours(1),
                    isRead = false
                ),
                AppNotification(
                    id = 4,
                    title = "🎉 Achievement Unlocked!",
                    message = "Congratulations! You've completed 7 days of hydration tracking.",
                    type = NotificationType.ACHIEVEMENT,
                    timestamp = LocalDateTime.now().minusHours(3),
                    isRead = true
                ),
                AppNotification(
                    id = 5,
                    title = "💧 Hydration Reminder",
                    message = "Stay refreshed! Don't forget to drink water regularly.",
                    type = NotificationType.HYDRATION_REMINDER,
                    timestamp = LocalDateTime.now().minusHours(4),
                    isRead = true
                ),
                AppNotification(
                    id = 6,
                    title = "📱 App Update",
                    message = "New features available! Check out the latest improvements.",
                    type = NotificationType.SYSTEM_UPDATE,
                    timestamp = LocalDateTime.now().minusDays(1),
                    isRead = false
                ),
                AppNotification(
                    id = 7,
                    title = "💧 Hydration Reminder",
                    message = "Keep going! Water helps maintain your focus and energy.",
                    type = NotificationType.HYDRATION_REMINDER,
                    timestamp = LocalDateTime.now().minusDays(1).minusHours(2),
                    isRead = true
                ),
                AppNotification(
                    id = 8,
                    title = "🏆 Weekly Summary",
                    message = "Great job this week! You've been consistent with your habits.",
                    type = NotificationType.ACHIEVEMENT,
                    timestamp = LocalDateTime.now().minusDays(2),
                    isRead = true
                )
            ))
            
            applyCurrentFilter()
            
            // Update the adapter with the loaded notifications
            if (::notificationsAdapter.isInitialized) {
                notificationsAdapter.updateNotifications(filteredNotifications)
                android.util.Log.d("NotificationPanelFragment", "Adapter updated with ${filteredNotifications.size} notifications")
            }
            
            android.util.Log.d("NotificationPanelFragment", "Sample notifications loaded: ${allNotifications.size} items")
            
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragment", "Error loading sample notifications", e)
        }
    }

    private fun setFilter(filterType: FilterType) {
        try {
            android.util.Log.d("NotificationPanelFragment", "Setting filter to: $filterType")
            
            currentFilter = filterType
            
            // Update button states
            updateFilterButtons()
            
            // Apply filter
            applyCurrentFilter()
            
            // Update adapter
            notificationsAdapter.updateNotifications(filteredNotifications)
            
            android.util.Log.d("NotificationPanelFragment", "Filter applied successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragment", "Error setting filter", e)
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
        try {
            android.util.Log.d("NotificationPanelFragment", "Applying filter: $currentFilter")
            android.util.Log.d("NotificationPanelFragment", "Total notifications before filter: ${allNotifications.size}")
            
            filteredNotifications.clear()
            
            when (currentFilter) {
                FilterType.ALL -> {
                    filteredNotifications.addAll(allNotifications)
                    android.util.Log.d("NotificationPanelFragment", "Added all ${allNotifications.size} notifications")
                }
                FilterType.UNREAD -> {
                    val unreadNotifications = allNotifications.filter { !it.isRead }
                    filteredNotifications.addAll(unreadNotifications)
                    android.util.Log.d("NotificationPanelFragment", "Added ${unreadNotifications.size} unread notifications")
                }
                FilterType.HYDRATION -> {
                    val hydrationNotifications = allNotifications.filter { it.type == NotificationType.HYDRATION_REMINDER }
                    filteredNotifications.addAll(hydrationNotifications)
                    android.util.Log.d("NotificationPanelFragment", "Added ${hydrationNotifications.size} hydration notifications")
                }
            }
            
            // Sort by timestamp (newest first)
            filteredNotifications.sortByDescending { it.timestamp }
            
            android.util.Log.d("NotificationPanelFragment", "Filter applied successfully: ${filteredNotifications.size} notifications")
            
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragment", "Error applying filter", e)
        }
    }

    private fun updateNotificationStats() {
        try {
            val totalCount = allNotifications.size
            val unreadCount = allNotifications.count { !it.isRead }
            
            tvTotalNotifications.text = totalCount.toString()
            tvUnreadCount.text = unreadCount.toString()
            
            android.util.Log.d("NotificationPanelFragment", "Stats updated: total=$totalCount, unread=$unreadCount")
            
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragment", "Error updating stats", e)
        }
    }

    private fun markNotificationAsRead(notificationId: Long) {
        try {
            val index = allNotifications.indexOfFirst { it.id == notificationId }
            if (index != -1) {
                allNotifications[index] = allNotifications[index].copy(isRead = true)
                applyCurrentFilter()
                notificationsAdapter.updateNotifications(filteredNotifications)
                updateNotificationStats()
                android.util.Log.d("NotificationPanelFragment", "Notification $notificationId marked as read")
            }
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragment", "Error marking notification as read", e)
        }
    }

    private fun clearAllNotifications() {
        try {
            android.util.Log.d("NotificationPanelFragment", "Clearing all notifications")
            
            allNotifications.clear()
            filteredNotifications.clear()
            notificationsAdapter.clearAllNotifications()
            updateNotificationStats()
            
            android.util.Log.d("NotificationPanelFragment", "All notifications cleared successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragment", "Error clearing notifications", e)
        }
    }

    private fun showNotificationActionDialog(notification: AppNotification) {
        try {
            val options = arrayOf("Mark as Read", "Delete", "View Details")
            
            android.app.AlertDialog.Builder(requireContext())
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
            android.util.Log.e("NotificationPanelFragment", "Error showing action dialog", e)
        }
    }

    private fun removeNotification(notificationId: Long) {
        try {
            allNotifications.removeAll { it.id == notificationId }
            applyCurrentFilter()
            notificationsAdapter.updateNotifications(filteredNotifications)
            updateNotificationStats()
            
            android.util.Log.d("NotificationPanelFragment", "Notification $notificationId removed")
            
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragment", "Error removing notification", e)
        }
    }

    private fun showNotificationDetails(notification: AppNotification) {
        try {
            android.app.AlertDialog.Builder(requireContext())
                .setTitle(notification.title)
                .setMessage(notification.message)
                .setPositiveButton("OK") { _, _ ->
                    markNotificationAsRead(notification.id)
                }
                .setNegativeButton("Close", null)
                .show()
                
        } catch (e: Exception) {
            android.util.Log.e("NotificationPanelFragment", "Error showing notification details", e)
        }
    }
}
