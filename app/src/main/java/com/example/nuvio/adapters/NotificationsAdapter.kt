package com.example.nuvio.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.nuvio.R
import com.example.nuvio.data.AppNotification
import com.example.nuvio.data.NotificationType
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class NotificationsAdapter(
    private var notifications: MutableList<AppNotification>,
    private val onNotificationClick: (AppNotification) -> Unit,
    private val onNotificationAction: (AppNotification) -> Unit
) : RecyclerView.Adapter<NotificationsAdapter.NotificationViewHolder>() {

    class NotificationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivIcon: ImageView = itemView.findViewById(R.id.iv_notification_icon)
        val tvTitle: TextView = itemView.findViewById(R.id.tv_notification_title)
        val tvMessage: TextView = itemView.findViewById(R.id.tv_notification_message)
        val tvTime: TextView = itemView.findViewById(R.id.tv_notification_time)
        val viewUnreadIndicator: View = itemView.findViewById(R.id.view_unread_indicator)
        val btnAction: ImageButton = itemView.findViewById(R.id.btn_notification_action)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)
        return NotificationViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        val notification = notifications[position]
        
        try {
            android.util.Log.d("NotificationsAdapter", "Binding notification: ${notification.title}")
            
            // Set notification icon based on type
            holder.ivIcon.setImageResource(getNotificationIcon(notification.type))
            
            // Set notification content
            holder.tvTitle.text = notification.title
            holder.tvMessage.text = notification.message
            holder.tvTime.text = formatTimeAgo(notification.timestamp)
            
            // Set unread indicator visibility
            holder.viewUnreadIndicator.visibility = if (notification.isRead) View.GONE else View.VISIBLE
            
            // Set click listeners
            holder.itemView.setOnClickListener {
                android.util.Log.d("NotificationsAdapter", "Notification clicked: ${notification.title}")
                onNotificationClick(notification)
            }
            
            holder.btnAction.setOnClickListener {
                android.util.Log.d("NotificationsAdapter", "Notification action clicked: ${notification.title}")
                onNotificationAction(notification)
            }
            
            android.util.Log.d("NotificationsAdapter", "Notification bound successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("NotificationsAdapter", "Error binding notification", e)
            Toast.makeText(holder.itemView.context, "Error loading notification", Toast.LENGTH_SHORT).show()
        }
    }

    override fun getItemCount(): Int = notifications.size

    private fun getNotificationIcon(type: NotificationType): Int {
        return when (type) {
            NotificationType.HYDRATION_REMINDER -> R.drawable.ic_water
            NotificationType.HABIT_REMINDER -> R.drawable.ic_habit
            NotificationType.MOOD_REMINDER -> R.drawable.ic_mood
            NotificationType.ACHIEVEMENT -> R.drawable.ic_achievement
            NotificationType.SYSTEM_UPDATE -> R.drawable.ic_system
            NotificationType.GENERAL -> R.drawable.ic_notification
        }
    }

    private fun formatTimeAgo(timestamp: LocalDateTime): String {
        val now = LocalDateTime.now()
        val minutesAgo = ChronoUnit.MINUTES.between(timestamp, now)
        val hoursAgo = ChronoUnit.HOURS.between(timestamp, now)
        val daysAgo = ChronoUnit.DAYS.between(timestamp, now)

        return when {
            minutesAgo < 1 -> "Just now"
            minutesAgo < 60 -> "$minutesAgo minutes ago"
            hoursAgo < 24 -> "$hoursAgo hours ago"
            daysAgo < 7 -> "$daysAgo days ago"
            else -> timestamp.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
        }
    }

    fun updateNotifications(newNotifications: List<AppNotification>) {
        notifications.clear()
        notifications.addAll(newNotifications)
        notifyDataSetChanged()
        android.util.Log.d("NotificationsAdapter", "Notifications updated: ${notifications.size} items")
    }

    fun markAsRead(notificationId: Long) {
        val index = notifications.indexOfFirst { it.id == notificationId }
        if (index != -1) {
            notifications[index] = notifications[index].copy(isRead = true)
            notifyItemChanged(index)
            android.util.Log.d("NotificationsAdapter", "Notification $notificationId marked as read")
        }
    }

    fun removeNotification(notificationId: Long) {
        val index = notifications.indexOfFirst { it.id == notificationId }
        if (index != -1) {
            notifications.removeAt(index)
            notifyItemRemoved(index)
            android.util.Log.d("NotificationsAdapter", "Notification $notificationId removed")
        }
    }

    fun clearAllNotifications() {
        val size = notifications.size
        notifications.clear()
        notifyItemRangeRemoved(0, size)
        android.util.Log.d("NotificationsAdapter", "All notifications cleared")
    }
}
