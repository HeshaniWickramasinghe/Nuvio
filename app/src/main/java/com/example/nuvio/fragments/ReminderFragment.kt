package com.example.nuvio.fragments

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.nuvio.HydrationReminderReceiver
import com.example.nuvio.R
import java.util.*

class ReminderFragment : Fragment() {

    private var reminderHour = 8
    private var reminderMinute = 0
    private var reminderInterval = 2 // hours
    private var isReminderEnabled = false
    private val REQUEST_CODE_NOTIFICATION = 1001
    private lateinit var sharedPreferences: SharedPreferences

    companion object {
        const val PREFS_NAME = "reminder_prefs"
        const val KEY_REMINDER_HOUR = "reminder_hour"
        const val KEY_REMINDER_MINUTE = "reminder_minute"
        const val KEY_REMINDER_INTERVAL = "reminder_interval"
        const val KEY_REMINDER_ENABLED = "reminder_enabled"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_reminder, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        android.util.Log.d("ReminderFragment", "onViewCreated called")
        
        // Initialize SharedPreferences
        sharedPreferences = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        
        // Load saved settings
        loadReminderSettings()
        
        setupUI(view)
        createNotificationChannel()
        checkNotificationPermission()
        updateNextReminderTime(view)
    }

    private fun loadReminderSettings() {
        reminderHour = sharedPreferences.getInt(KEY_REMINDER_HOUR, 8)
        reminderMinute = sharedPreferences.getInt(KEY_REMINDER_MINUTE, 0)
        reminderInterval = sharedPreferences.getInt(KEY_REMINDER_INTERVAL, 2)
        isReminderEnabled = sharedPreferences.getBoolean(KEY_REMINDER_ENABLED, false)
        
        android.util.Log.d("ReminderFragment", "Loaded settings: $reminderHour:$reminderMinute, interval: $reminderInterval, enabled: $isReminderEnabled")
    }

    private fun updateNextReminderTime(view: View) {
        try {
            val tvReminderTime = view.findViewById<TextView>(R.id.tv_reminder_time)
            if (tvReminderTime != null) {
                val timeString = String.format("%02d:%02d", reminderHour, reminderMinute)
                tvReminderTime.text = timeString
                android.util.Log.d("ReminderFragment", "Next reminder time updated to: $timeString")
            }
        } catch (e: Exception) {
            android.util.Log.e("ReminderFragment", "Error updating next reminder time", e)
        }
    }

    private fun saveReminderSettings() {
        sharedPreferences.edit().apply {
            putInt(KEY_REMINDER_HOUR, reminderHour)
            putInt(KEY_REMINDER_MINUTE, reminderMinute)
            putInt(KEY_REMINDER_INTERVAL, reminderInterval)
            putBoolean(KEY_REMINDER_ENABLED, isReminderEnabled)
            apply()
        }
        
        android.util.Log.d("ReminderFragment", "Saved settings: $reminderHour:$reminderMinute, interval: $reminderInterval, enabled: $isReminderEnabled")
    }

    private fun setupUI(view: View) {
        try {
            android.util.Log.d("ReminderFragment", "Setting up UI...")
            
            val btnBack = view.findViewById<ImageButton>(R.id.btn_back)
            val btnSetTime = view.findViewById<Button>(R.id.btn_set_time)
            val tvReminderTime = view.findViewById<TextView>(R.id.tv_reminder_time)
            val switchReminder = view.findViewById<Switch>(R.id.switch_reminder)
            val btnSettings = view.findViewById<ImageButton>(R.id.btn_settings)



            // Set initial time display
            updateTimeDisplay(tvReminderTime)

            btnBack?.setOnClickListener {
                android.util.Log.d("ReminderFragment", "Back button clicked!")
                findNavController().navigateUp()
            }

            btnSetTime?.setOnClickListener {
                android.util.Log.d("ReminderFragment", "Set time button clicked!")
                showTimePickerDialog(tvReminderTime)
            }



            btnSettings?.setOnClickListener {
                android.util.Log.d("ReminderFragment", "Settings button clicked!")
                showReminderSettingsDialog()
            }


            switchReminder?.setOnCheckedChangeListener { _, isChecked ->
                android.util.Log.d("ReminderFragment", "Reminder switch toggled: $isChecked")
                isReminderEnabled = isChecked
                saveReminderSettings() // Save the enabled state
                if (isChecked) {
                    if (checkNotificationPermission()) {
                        setupHydrationReminder()
                    } else {
                        switchReminder.isChecked = false
                    }
                } else {
                    cancelHydrationReminder()
                }
            }

            android.util.Log.d("ReminderFragment", "UI setup completed successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("ReminderFragment", "Error setting up UI", e)
        }
    }

    private fun checkNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(requireContext(), android.Manifest.permission.POST_NOTIFICATIONS) 
                == PackageManager.PERMISSION_GRANTED) {
                android.util.Log.d("ReminderFragment", "Notification permission granted")
                true
            } else {
                android.util.Log.d("ReminderFragment", "Requesting notification permission")
                ActivityCompat.requestPermissions(
                    requireActivity(),
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    REQUEST_CODE_NOTIFICATION
                )
                false
            }
        } else {
            android.util.Log.d("ReminderFragment", "Notification permission not required for this Android version")
            true
        }
    }

    private fun updateTimeDisplay(tvReminderTime: TextView?) {
        val timeString = String.format("%02d:%02d", reminderHour, reminderMinute)
        tvReminderTime?.text = timeString
        android.util.Log.d("ReminderFragment", "Time display updated: $timeString")
    }

    private fun showTimePickerDialog(tvReminderTime: TextView) {
        try {
            android.util.Log.d("ReminderFragment", "Showing time picker dialog")
            
            val timePickerDialog = TimePickerDialog(
                requireContext(),
                { _, hourOfDay, minute ->
                    try {
                        android.util.Log.d("ReminderFragment", "Time selected: $hourOfDay:$minute")
                        reminderHour = hourOfDay
                        reminderMinute = minute
                        updateTimeDisplay(tvReminderTime)
                        saveReminderSettings() // Save the new time
                        
                        // If reminders are enabled, reschedule them with the new time
                        if (isReminderEnabled) {
                            android.util.Log.d("ReminderFragment", "Rescheduling reminders with new time")
                            setupHydrationReminder()
                        }
                        
                        android.widget.Toast.makeText(requireContext(), "Reminder time updated to ${String.format("%02d:%02d", hourOfDay, minute)}", android.widget.Toast.LENGTH_SHORT).show()
                        
                    } catch (e: Exception) {
                        android.util.Log.e("ReminderFragment", "Error handling time selection", e)
                        android.widget.Toast.makeText(requireContext(), "Error updating time: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
                    }
                },
                reminderHour,
                reminderMinute,
                true
            )
            timePickerDialog.setTitle("Set Reminder Time")
            timePickerDialog.show()
            
        } catch (e: Exception) {
            android.util.Log.e("ReminderFragment", "Error showing time picker dialog", e)
            android.widget.Toast.makeText(requireContext(), "Error opening time picker: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun showReminderSettingsDialog() {
        try {
            android.util.Log.d("ReminderFragment", "Showing reminder settings dialog")
            
            // Create a simple dialog without custom layout
            val builder = android.app.AlertDialog.Builder(requireContext())
            builder.setTitle("Reminder Settings")
            
            val message = "Current Settings:\n" +
                    "• Reminder Time: ${String.format("%02d:%02d", reminderHour, reminderMinute)}\n" +
                    "• Interval: $reminderInterval hours\n" +
                    "• Status: ${if (isReminderEnabled) "Enabled" else "Disabled"}\n\n" +
                    "To change the reminder time, use the \"Choose Time\" button above."
            
            builder.setMessage(message)
            
            builder.setPositiveButton("Test Reminder") { _, _ ->
                android.util.Log.d("ReminderFragment", "User requested test reminder")
                sendTestNotification()
            }
            
            builder.setNegativeButton("Close") { dialog, _ ->
                dialog.dismiss()
            }
            
            val dialog = builder.create()
            dialog.show()
            
        } catch (e: Exception) {
            android.util.Log.e("ReminderFragment", "Error showing reminder settings dialog", e)
            android.widget.Toast.makeText(requireContext(), "Error opening settings: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupHydrationReminder() {
        try {
            android.util.Log.d("ReminderFragment", "Setting up hydration reminder for ${String.format("%02d:%02d", reminderHour, reminderMinute)} with interval: ${reminderInterval} hours")
            
            val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
            
            // Cancel any existing reminders first
            cancelAllReminders(alarmManager)
            
            // Create intent for the reminder
            val intent = Intent(requireContext(), HydrationReminderReceiver::class.java).apply {
                action = "com.example.nuvio.HYDRATION_REMINDER"
                putExtra("reminder_time", "${String.format("%02d:%02d", reminderHour, reminderMinute)}")
                putExtra("interval_hours", reminderInterval)
            }
            
            val pendingIntent = PendingIntent.getBroadcast(
                requireContext(),
                REQUEST_CODE_NOTIFICATION,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            // Calculate start time for today
            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, reminderHour)
                set(Calendar.MINUTE, reminderMinute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                
                // If the time has already passed today, set it for tomorrow
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.DAY_OF_MONTH, 1)
                }
            }
            
            val intervalMillis = reminderInterval * 60 * 60 * 1000L // Convert hours to milliseconds
            
            // Schedule multiple reminders throughout the day
            scheduleMultipleReminders(alarmManager, pendingIntent, calendar.timeInMillis, intervalMillis)
            
            // Show confirmation
            android.widget.Toast.makeText(
                requireContext(), 
                "Hydration reminders scheduled for ${String.format("%02d:%02d", reminderHour, reminderMinute)} every $reminderInterval hours", 
                android.widget.Toast.LENGTH_LONG
            ).show()
            
            android.util.Log.d("ReminderFragment", "Hydration reminder set successfully for ${String.format("%02d:%02d", reminderHour, reminderMinute)}")
            
        } catch (e: Exception) {
            android.util.Log.e("ReminderFragment", "Error setting up hydration reminder", e)
            android.widget.Toast.makeText(requireContext(), "Error setting up reminders: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun cancelAllReminders(alarmManager: AlarmManager) {
        try {
            android.util.Log.d("ReminderFragment", "Cancelling all existing reminders")
            
            // Cancel reminders for the next 7 days
            for (day in 0..6) {
                for (reminder in 0..23) {
                    val intent = Intent(requireContext(), HydrationReminderReceiver::class.java)
                    val pendingIntent = PendingIntent.getBroadcast(
                        requireContext(),
                        day * 1000 + reminder,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    alarmManager.cancel(pendingIntent)
                }
            }
            
            android.util.Log.d("ReminderFragment", "All reminders cancelled")
        } catch (e: Exception) {
            android.util.Log.e("ReminderFragment", "Error cancelling reminders", e)
        }
    }

    private fun scheduleMultipleReminders(alarmManager: AlarmManager, pendingIntent: PendingIntent, startTime: Long, intervalMillis: Long) {
        try {
            android.util.Log.d("ReminderFragment", "Scheduling multiple reminders starting at: ${java.util.Date(startTime)}")
            
            // Schedule reminders for the next 7 days
            var currentTime = startTime
            val maxReminders = 24 // Maximum reminders per day (every hour)
            
            for (day in 0..6) { // Next 7 days
                for (reminder in 0 until maxReminders) {
                    val reminderTime = currentTime + (reminder * intervalMillis)
                    
                    // Only schedule if it's in the future
                    if (reminderTime > System.currentTimeMillis()) {
                    val intent = Intent(requireContext(), HydrationReminderReceiver::class.java).apply {
                        action = "com.example.nuvio.HYDRATION_REMINDER"
                    }
                    val dayPendingIntent = PendingIntent.getBroadcast(
                        requireContext(),
                        day * 1000 + reminder, // Unique request code for each reminder
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                        
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            alarmManager.setExactAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP,
                                reminderTime,
                                dayPendingIntent
                            )
                        } else {
                            alarmManager.set(
                                AlarmManager.RTC_WAKEUP,
                                reminderTime,
                                dayPendingIntent
                            )
                        }
                        
                        android.util.Log.d("ReminderFragment", "Scheduled reminder ${day}-${reminder} for: ${java.util.Date(reminderTime)}")
                    }
                }
                
                // Move to next day
                currentTime += (24 * 60 * 60 * 1000L) // Add 24 hours
            }
            
            android.util.Log.d("ReminderFragment", "Multiple reminders scheduled successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("ReminderFragment", "Error scheduling multiple reminders", e)
        }
    }

    private fun cancelHydrationReminder() {
        try {
            android.util.Log.d("ReminderFragment", "Cancelling all hydration reminders")
            
            val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
            
            // Cancel all scheduled reminders (up to 7 days * 24 reminders per day)
            for (day in 0..6) {
                for (reminder in 0 until 24) {
                    val intent = Intent(requireContext(), HydrationReminderReceiver::class.java).apply {
                        action = "com.example.nuvio.HYDRATION_REMINDER"
                    }
                    val pendingIntent = PendingIntent.getBroadcast(
                        requireContext(),
                        day * 1000 + reminder, // Same request code as used in scheduling
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    
                    alarmManager.cancel(pendingIntent)
                }
            }
            
            android.util.Log.d("ReminderFragment", "All hydration reminders cancelled successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("ReminderFragment", "Error cancelling hydration reminder", e)
        }
    }

    private fun sendTestNotification() {
        try {
            android.util.Log.d("ReminderFragment", "Sending test notification")
            
            if (!checkNotificationPermission()) {
                android.widget.Toast.makeText(requireContext(), "Notification permission required for test", android.widget.Toast.LENGTH_SHORT).show()
                return
            }
            
            createNotificationChannel()
            
            // Get default notification sound
            val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            
            val notification = NotificationCompat.Builder(requireContext(), "hydration_reminder")
                .setSmallIcon(R.drawable.ic_water)
                .setContentTitle("🧪 Test Hydration Reminder")
                .setContentText("This is a test notification to verify reminder functionality!")
                .setStyle(NotificationCompat.BigTextStyle()
                    .bigText("This is a test notification to verify that hydration reminders are working correctly. If you see this, your reminders are set up properly!\n\nScheduled time: ${String.format("%02d:%02d", reminderHour, reminderMinute)}\nInterval: $reminderInterval hours"))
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

            with(NotificationManagerCompat.from(requireContext())) {
                notify(999, notification)
            }
            
            // Trigger vibration manually for better reliability
            triggerVibration()
            
            android.widget.Toast.makeText(requireContext(), "Test notification sent! Check your notification panel.", android.widget.Toast.LENGTH_LONG).show()
            android.util.Log.d("ReminderFragment", "Test notification sent successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("ReminderFragment", "Error sending test notification", e)
            android.widget.Toast.makeText(requireContext(), "Error sending test notification: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun scheduleTestReminderIn10Seconds() {
        try {
            android.util.Log.d("ReminderFragment", "Scheduling test reminder in 10 seconds")
            
            if (!checkNotificationPermission()) {
                return
            }
            
            val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(requireContext(), HydrationReminderReceiver::class.java).apply {
                action = "com.example.nuvio.HYDRATION_REMINDER"
            }
            val pendingIntent = PendingIntent.getBroadcast(
                requireContext(),
                999, // Different request code for test
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            val testTime = System.currentTimeMillis() + (10 * 1000L) // 10 seconds from now
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    testTime,
                    pendingIntent
                )
            } else {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    testTime,
                    pendingIntent
                )
            }
            
            android.util.Log.d("ReminderFragment", "Test reminder scheduled for: ${java.util.Date(testTime)}")
            
        } catch (e: Exception) {
            android.util.Log.e("ReminderFragment", "Error scheduling test reminder", e)
        }
    }

    private fun createNotificationChannel() {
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
                description = "Reminds you to drink water"
                enableVibration(true)
                enableLights(true)
                setShowBadge(true)
                setSound(defaultSoundUri, audioAttributes) // Explicit sound with audio attributes
                vibrationPattern = longArrayOf(0, 1000, 500, 1000) // Custom vibration pattern
                lightColor = 0xFF00FF00.toInt() // Green LED light
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }
            
            val notificationManager = requireContext().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
            
            android.util.Log.d("ReminderFragment", "Notification channel created with sound and vibration")
        }
    }

    private fun triggerVibration() {
        try {
            val vibrator = requireContext().getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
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
            android.util.Log.d("ReminderFragment", "Vibration triggered manually")
        } catch (e: Exception) {
            android.util.Log.e("ReminderFragment", "Error triggering vibration", e)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        if (requestCode == REQUEST_CODE_NOTIFICATION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                android.util.Log.d("ReminderFragment", "Notification permission granted by user")
                android.widget.Toast.makeText(requireContext(), "Notification permission granted! You can now enable reminders.", android.widget.Toast.LENGTH_SHORT).show()
            } else {
                android.util.Log.d("ReminderFragment", "Notification permission denied by user")
                android.widget.Toast.makeText(requireContext(), "Notification permission denied. Reminders won't work without this permission.", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }
}

