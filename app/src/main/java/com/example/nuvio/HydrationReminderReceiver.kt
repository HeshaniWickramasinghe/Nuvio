package com.example.nuvio

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import java.util.*

class HydrationReminderReceiver : BroadcastReceiver() {

    private val hydrationMessages = listOf(
        "Time to hydrate! 💧 Your body needs water to function properly.",
        "Stay refreshed! 🌊 Don't forget to drink water.",
        "Hydration check! 💦 Keep your energy levels up with water.",
        "Water break! 🥤 Your health depends on staying hydrated.",
        "Drink up! 💧 Water helps your brain and body work better.",
        "Stay healthy! 🌟 Regular water intake is essential.",
        "Hydration reminder! 💧 Your cells are waiting for water.",
        "Keep going! 💦 Water helps maintain your focus and energy."
    )

    override fun onReceive(context: Context, intent: Intent) {
        try {
            android.util.Log.d("HydrationReminderReceiver", "Received hydration reminder")
            
            createNotificationChannel(context)
            
            // Get a random message
            val randomMessage = hydrationMessages.random()
            
            // Get default notification sound
            val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            
            val notification = NotificationCompat.Builder(context, "hydration_reminder")
                .setSmallIcon(R.drawable.ic_water)
                .setContentTitle("💧 Hydration Reminder")
                .setContentText(randomMessage)
                .setStyle(NotificationCompat.BigTextStyle()
                    .bigText(randomMessage + "\n\nTap to open the app and log your water intake!"))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setSound(defaultSoundUri) // Explicit sound setting
                .setVibrate(longArrayOf(0, 1000, 500, 1000)) // Custom vibration pattern
                .setLights(0xFF00FF00.toInt(), 1000, 1000) // Green LED light
                .setTimeoutAfter(300000) // Auto-dismiss after 5 minutes
                .build()

            with(NotificationManagerCompat.from(context)) {
                notify(System.currentTimeMillis().toInt(), notification)
            }
            
            // Trigger vibration manually for better reliability
            triggerVibration(context)
            
            // Also add to notification panel
            addToNotificationPanel(context, randomMessage)
            
            android.util.Log.d("HydrationReminderReceiver", "Hydration notification sent successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("HydrationReminderReceiver", "Error sending hydration notification", e)
        }
    }
    
    private fun addToNotificationPanel(context: Context, message: String) {
        try {
            android.util.Log.d("HydrationReminderReceiver", "Adding notification to panel")
            
            // Get notification manager instance
            val notificationManager = com.example.nuvio.data.NotificationManager.getInstance(context)
            
            // Create app notification
            val appNotification = com.example.nuvio.data.AppNotification(
                id = System.currentTimeMillis(),
                title = "💧 Hydration Reminder",
                message = message,
                type = com.example.nuvio.data.NotificationType.HYDRATION_REMINDER,
                timestamp = java.time.LocalDateTime.now(),
                isRead = false,
                actionData = "hydration_reminder"
            )
            
            // Load existing notifications
            val existingNotifications = notificationManager.loadNotifications().toMutableList()
            
            // Add new notification
            existingNotifications.add(0, appNotification) // Add to beginning
            
            // Keep only the most recent 50 notifications
            val limitedNotifications = existingNotifications.take(50)
            
            // Save updated notifications
            notificationManager.saveNotifications(limitedNotifications)
            
            android.util.Log.d("HydrationReminderReceiver", "Notification added to panel successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("HydrationReminderReceiver", "Error adding notification to panel", e)
        }
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Get default notification sound
            val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            
            // Configure audio attributes for better sound
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            
            val channel = NotificationChannel(
                "hydration_reminder",
                "Hydration Reminder",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminds you to drink water regularly"
                enableVibration(true)
                enableLights(true)
                setShowBadge(true)
                setSound(defaultSoundUri, audioAttributes) // Explicit sound with audio attributes
                vibrationPattern = longArrayOf(0, 1000, 500, 1000) // Custom vibration pattern
                lightColor = 0xFF00FF00.toInt() // Green LED light
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
            
            android.util.Log.d("HydrationReminderReceiver", "Notification channel created with sound and vibration")
        }
    }

    private fun triggerVibration(context: Context) {
        try {
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // For Android 8.0+ use VibrationEffect
                val vibrationEffect = VibrationEffect.createWaveform(
                    longArrayOf(0, 1000, 500, 1000), // Pattern: delay, vibrate, pause, vibrate
                    -1 // Don't repeat
                )
                vibrator.vibrate(vibrationEffect)
            } else {
                // For older versions use the deprecated method
                vibrator.vibrate(longArrayOf(0, 1000, 500, 1000), -1)
            }
            android.util.Log.d("HydrationReminderReceiver", "Vibration triggered manually")
        } catch (e: Exception) {
            android.util.Log.e("HydrationReminderReceiver", "Error triggering vibration", e)
        }
    }
}
