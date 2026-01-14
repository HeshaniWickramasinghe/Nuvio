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

class ReminderFragmentFixed : Fragment() {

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
        
        android.util.Log.d("ReminderFragmentFixed", "onViewCreated called")
        
        try {
            // Initialize SharedPreferences
            sharedPreferences = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            
            // Load saved settings
            loadReminderSettings()
            
            setupUI(view)
            createNotificationChannel()
            checkNotificationPermission()
            updateNextReminderTime(view)
            
            android.util.Log.d("ReminderFragmentFixed", "Fragment setup completed successfully")
        } catch (e: Exception) {
            android.util.Log.e("ReminderFragmentFixed", "Error in onViewCreated", e)
        }
    }

    private fun loadReminderSettings() {
        reminderHour = sharedPreferences.getInt(KEY_REMINDER_HOUR, 8)
        reminderMinute = sharedPreferences.getInt(KEY_REMINDER_MINUTE, 0)
        reminderInterval = sharedPreferences.getInt(KEY_REMINDER_INTERVAL, 2)
        isReminderEnabled = sharedPreferences.getBoolean(KEY_REMINDER_ENABLED, false)
        
        android.util.Log.d("ReminderFragmentFixed", "Loaded settings: $reminderHour:$reminderMinute, interval: $reminderInterval, enabled: $isReminderEnabled")
    }

    private fun updateNextReminderTime(view: View) {
        try {
            val tvReminderTime = view.findViewById<TextView>(R.id.tv_reminder_time)
            if (tvReminderTime != null) {
                val timeString = String.format("%02d:%02d", reminderHour, reminderMinute)
                tvReminderTime.text = timeString
                android.util.Log.d("ReminderFragmentFixed", "Next reminder time updated to: $timeString")
            }
        } catch (e: Exception) {
            android.util.Log.e("ReminderFragmentFixed", "Error updating next reminder time", e)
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
        
        android.util.Log.d("ReminderFragmentFixed", "Saved settings: $reminderHour:$reminderMinute, interval: $reminderInterval, enabled: $isReminderEnabled")
    }

    private fun setupUI(view: View) {
        try {
            android.util.Log.d("ReminderFragmentFixed", "Setting up UI...")
            
            val btnBack = view.findViewById<ImageButton>(R.id.btn_back)
            val btnSetTime = view.findViewById<Button>(R.id.btn_set_time)
            val tvReminderTime = view.findViewById<TextView>(R.id.tv_reminder_time)
            val switchReminder = view.findViewById<Switch>(R.id.switch_reminder)
            val btnSettings = view.findViewById<ImageButton>(R.id.btn_settings)


            // Set initial switch state
            switchReminder?.isChecked = isReminderEnabled

            // Set initial time display
            updateTimeDisplay(tvReminderTime)

            btnBack?.setOnClickListener {
                android.util.Log.d("ReminderFragmentFixed", "Back button clicked!")
                findNavController().navigateUp()
            }

            btnSetTime?.setOnClickListener {
                android.util.Log.d("ReminderFragmentFixed", "Set time button clicked!")
                showTimePickerDialog(tvReminderTime)
            }

            btnSettings?.setOnClickListener {
                android.util.Log.d("ReminderFragmentFixed", "Settings button clicked!")
                showReminderSettingsDialog()
            }



            switchReminder?.setOnCheckedChangeListener { _, isChecked ->
                android.util.Log.d("ReminderFragmentFixed", "Reminder switch toggled: $isChecked")
                isReminderEnabled = isChecked
                saveReminderSettings()
                
                if (isChecked) {
                    if (checkNotificationPermission()) {
                        setupHydrationReminder()
                    } else {
                        switchReminder.isChecked = false
                        android.widget.Toast.makeText(requireContext(), "Notification permission required", android.widget.Toast.LENGTH_SHORT).show()
                    }
                } else {
                    cancelHydrationReminder()
                }
            }

            android.util.Log.d("ReminderFragmentFixed", "UI setup completed successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("ReminderFragmentFixed", "Error setting up UI", e)
        }
    }

    private fun updateTimeDisplay(tvReminderTime: TextView?) {
        try {
            if (tvReminderTime != null) {
                val timeString = String.format("%02d:%02d", reminderHour, reminderMinute)
                tvReminderTime.text = timeString
                android.util.Log.d("ReminderFragmentFixed", "Time display updated to: $timeString")
            }
        } catch (e: Exception) {
            android.util.Log.e("ReminderFragmentFixed", "Error updating time display", e)
        }
    }

    private fun showTimePickerDialog(tvReminderTime: TextView?) {
        try {
            android.util.Log.d("ReminderFragmentFixed", "Showing time picker dialog")
            
            val timePickerDialog = TimePickerDialog(
                requireContext(),
                { _, hourOfDay, minute ->
                    try {
                        android.util.Log.d("ReminderFragmentFixed", "Time selected: $hourOfDay:$minute")
                        
                        reminderHour = hourOfDay
                        reminderMinute = minute
                        updateTimeDisplay(tvReminderTime)
                        saveReminderSettings()
                        
                        // If reminders are enabled, reschedule them with the new time
                        if (isReminderEnabled) {
                            android.util.Log.d("ReminderFragmentFixed", "Rescheduling reminders with new time")
                            setupHydrationReminder()
                        }
                        
                        android.widget.Toast.makeText(requireContext(), "Reminder time updated to ${String.format("%02d:%02d", hourOfDay, minute)}", android.widget.Toast.LENGTH_SHORT).show()
                        
                    } catch (e: Exception) {
                        android.util.Log.e("ReminderFragmentFixed", "Error handling time selection", e)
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
            android.util.Log.e("ReminderFragmentFixed", "Error showing time picker dialog", e)
            android.widget.Toast.makeText(requireContext(), "Error opening time picker: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun showReminderSettingsDialog() {
        try {
            android.util.Log.d("ReminderFragmentFixed", "Showing reminder settings dialog")
            
            val builder = android.app.AlertDialog.Builder(requireContext())
            builder.setTitle("Reminder Settings")
            
            val message = "Current Settings:\n" +
                    "• Reminder Time: ${String.format("%02d:%02d", reminderHour, reminderMinute)}\n" +
                    "• Interval: $reminderInterval hours\n" +
                    "• Status: ${if (isReminderEnabled) "Enabled" else "Disabled"}\n\n" +
                    "To change the reminder time, use the \"Choose Time\" button above."
            
            builder.setMessage(message)
            
            builder.setPositiveButton("Test Reminder") { _, _ ->
                android.util.Log.d("ReminderFragmentFixed", "User requested test reminder")
                sendTestNotification()
            }
            
            builder.setNegativeButton("Close", null)
            
            builder.show()
            
        } catch (e: Exception) {
            android.util.Log.e("ReminderFragmentFixed", "Error showing reminder settings dialog", e)
            android.widget.Toast.makeText(requireContext(), "Error opening settings: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupHydrationReminder() {
        try {
            android.util.Log.d("ReminderFragmentFixed", "Setting up hydration reminder for ${String.format("%02d:%02d", reminderHour, reminderMinute)} with interval: ${reminderInterval} hours")
            
            val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
            
            // Cancel any existing reminders first
            cancelAllReminders(alarmManager)
            
            // Calculate the next reminder time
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
            
            // Schedule reminders for the next 7 days
            scheduleRemindersForWeek(alarmManager, calendar.timeInMillis, intervalMillis)
            
            // Show confirmation
            android.widget.Toast.makeText(
                requireContext(), 
                "Hydration reminders scheduled for ${String.format("%02d:%02d", reminderHour, reminderMinute)} every $reminderInterval hours", 
                android.widget.Toast.LENGTH_LONG
            ).show()
            
            android.util.Log.d("ReminderFragmentFixed", "Hydration reminder set successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("ReminderFragmentFixed", "Error setting up hydration reminder", e)
            android.widget.Toast.makeText(requireContext(), "Error setting up reminders: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun scheduleRemindersForWeek(alarmManager: AlarmManager, startTime: Long, intervalMillis: Long) {
        try {
            android.util.Log.d("ReminderFragmentFixed", "Scheduling reminders for week starting at: ${java.util.Date(startTime)}")
            
            var currentTime = startTime
            var requestCode = 1000
            
            for (day in 0..6) { // Next 7 days
                val dayCalendar = Calendar.getInstance().apply {
                    timeInMillis = currentTime
                }
                
                // Schedule reminders for this day
                for (hour in 0..23 step reminderInterval) {
                    val reminderCalendar = Calendar.getInstance().apply {
                        set(Calendar.YEAR, dayCalendar.get(Calendar.YEAR))
                        set(Calendar.MONTH, dayCalendar.get(Calendar.MONTH))
                        set(Calendar.DAY_OF_MONTH, dayCalendar.get(Calendar.DAY_OF_MONTH))
                        set(Calendar.HOUR_OF_DAY, reminderHour + hour)
                        set(Calendar.MINUTE, reminderMinute)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    
                    val reminderTime = reminderCalendar.timeInMillis
                    
                    // Only schedule if it's in the future
                    if (reminderTime > System.currentTimeMillis()) {
                        val intent = Intent(requireContext(), HydrationReminderReceiver::class.java).apply {
                            action = "com.example.nuvio.HYDRATION_REMINDER"
                            putExtra("reminder_time", "${String.format("%02d:%02d", reminderHour, reminderMinute)}")
                            putExtra("interval_hours", reminderInterval)
                        }
                        
                        val pendingIntent = PendingIntent.getBroadcast(
                            requireContext(),
                            requestCode++,
                            intent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            alarmManager.setExactAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP,
                                reminderTime,
                                pendingIntent
                            )
                        } else {
                            alarmManager.set(
                                AlarmManager.RTC_WAKEUP,
                                reminderTime,
                                pendingIntent
                            )
                        }
                        
                        android.util.Log.d("ReminderFragmentFixed", "Scheduled reminder $requestCode for: ${java.util.Date(reminderTime)}")
                    }
                }
                
                // Move to next day
                currentTime += 24 * 60 * 60 * 1000L
            }
            
        } catch (e: Exception) {
            android.util.Log.e("ReminderFragmentFixed", "Error scheduling reminders", e)
        }
    }
    
    private fun cancelAllReminders(alarmManager: AlarmManager) {
        try {
            android.util.Log.d("ReminderFragmentFixed", "Cancelling all existing reminders")
            
            // Cancel reminders with various request codes
            for (i in 1000..9999) {
                val intent = Intent(requireContext(), HydrationReminderReceiver::class.java)
                val pendingIntent = PendingIntent.getBroadcast(
                    requireContext(),
                    i,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                alarmManager.cancel(pendingIntent)
            }
            
            android.util.Log.d("ReminderFragmentFixed", "All reminders cancelled")
        } catch (e: Exception) {
            android.util.Log.e("ReminderFragmentFixed", "Error cancelling reminders", e)
        }
    }

    private fun cancelHydrationReminder() {
        try {
            android.util.Log.d("ReminderFragmentFixed", "Cancelling hydration reminder")
            
            val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
            cancelAllReminders(alarmManager)
            
            android.widget.Toast.makeText(requireContext(), "Hydration reminders cancelled", android.widget.Toast.LENGTH_SHORT).show()
            android.util.Log.d("ReminderFragmentFixed", "Hydration reminder cancelled")
            
        } catch (e: Exception) {
            android.util.Log.e("ReminderFragmentFixed", "Error cancelling hydration reminder", e)
        }
    }

    private fun sendTestNotification() {
        try {
            android.util.Log.d("ReminderFragmentFixed", "Sending test notification")
            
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
                .setSound(defaultSoundUri)
                .setVibrate(longArrayOf(0, 1000, 500, 1000))
                .setLights(0xFF00FF00.toInt(), 1000, 1000)
                .setTimeoutAfter(300000)
                .build()

            with(NotificationManagerCompat.from(requireContext())) {
                notify(999, notification)
            }
            
            // Trigger vibration manually
            triggerVibration()
            
            android.widget.Toast.makeText(requireContext(), "Test notification sent! Check your notification panel.", android.widget.Toast.LENGTH_LONG).show()
            android.util.Log.d("ReminderFragmentFixed", "Test notification sent successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("ReminderFragmentFixed", "Error sending test notification", e)
            android.widget.Toast.makeText(requireContext(), "Error sending test notification: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun checkNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(requireContext(), android.Manifest.permission.POST_NOTIFICATIONS) 
                == PackageManager.PERMISSION_GRANTED) {
                android.util.Log.d("ReminderFragmentFixed", "Notification permission granted")
                true
            } else {
                android.util.Log.d("ReminderFragmentFixed", "Requesting notification permission")
                ActivityCompat.requestPermissions(
                    requireActivity(),
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    REQUEST_CODE_NOTIFICATION
                )
                false
            }
        } else {
            android.util.Log.d("ReminderFragmentFixed", "Notification permission not required for this Android version")
            true
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            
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
                setSound(defaultSoundUri, audioAttributes)
                vibrationPattern = longArrayOf(0, 1000, 500, 1000)
                lightColor = 0xFF00FF00.toInt()
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }
            
            val notificationManager = requireContext().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
            
            android.util.Log.d("ReminderFragmentFixed", "Notification channel created")
        }
    }

    private fun triggerVibration() {
        try {
            val vibrator = requireContext().getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val vibrationEffect = VibrationEffect.createWaveform(
                    longArrayOf(0, 1000, 500, 1000),
                    -1
                )
                vibrator.vibrate(vibrationEffect)
            } else {
                vibrator.vibrate(longArrayOf(0, 1000, 500, 1000), -1)
            }
            android.util.Log.d("ReminderFragmentFixed", "Vibration triggered")
        } catch (e: Exception) {
            android.util.Log.e("ReminderFragmentFixed", "Error triggering vibration", e)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        if (requestCode == REQUEST_CODE_NOTIFICATION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                android.util.Log.d("ReminderFragmentFixed", "Notification permission granted by user")
                if (isReminderEnabled) {
                    setupHydrationReminder()
                }
            } else {
                android.util.Log.d("ReminderFragmentFixed", "Notification permission denied by user")
                android.widget.Toast.makeText(requireContext(), "Notification permission is required for reminders", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }
}
