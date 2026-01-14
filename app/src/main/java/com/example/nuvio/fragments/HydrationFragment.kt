package com.example.nuvio.fragments

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.nuvio.R
import com.example.nuvio.adapters.HydrationEntriesAdapter
import com.example.nuvio.data.HydrationEntry
import com.example.nuvio.data.HydrationSettings
import com.example.nuvio.data.DataManager
import com.example.nuvio.HydrationReminderReceiver
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.*

class HydrationFragment : Fragment() {

    private lateinit var hydrationEntriesAdapter: HydrationEntriesAdapter
    private val hydrationEntries = mutableListOf<HydrationEntry>()
    private var dailyGoal = 8 // glasses
    private var glassSize = 250 // ml
    private var reminderInterval = 2 // hours
    private var isReminderEnabled = true
    
    private lateinit var dataManager: DataManager
    private lateinit var appNotificationManager: com.example.nuvio.data.NotificationManager
    private lateinit var sharedPreferences: SharedPreferences

    companion object {
        private const val PREFS_NAME = "hydration_prefs"
        private const val KEY_DAILY_GOAL = "daily_goal"
        private const val KEY_GLASS_SIZE = "glass_size"
        private const val KEY_REMINDER_INTERVAL = "reminder_interval"
        private const val KEY_REMINDER_ENABLED = "reminder_enabled"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        android.util.Log.d("HydrationFragment", "onCreateView called")
        return inflater.inflate(R.layout.fragment_hydration, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        android.util.Log.d("HydrationFragment", "onViewCreated called")
        
        try {
            // Initialize SharedPreferences
            sharedPreferences = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            
            // Load hydration settings
            loadHydrationSettings()
            
            // Initialize data managers
            dataManager = DataManager.getInstance(requireContext())
            appNotificationManager = com.example.nuvio.data.NotificationManager.getInstance(requireContext())
            
            setupUI(view)
            loadSampleData()
            setupRecyclerView(view)
            createNotificationChannel()
            
            // Update UI after all data is loaded
            updateProgressStats(view)
            android.util.Log.d("HydrationFragment", "All setup methods completed successfully")
        } catch (e: Exception) {
            android.util.Log.e("HydrationFragment", "Error in onViewCreated", e)
        }
    }

    private fun loadHydrationSettings() {
        try {
            android.util.Log.d("HydrationFragment", "Loading hydration settings...")
            
            dailyGoal = sharedPreferences.getInt(KEY_DAILY_GOAL, 8)
            glassSize = sharedPreferences.getInt(KEY_GLASS_SIZE, 250)
            reminderInterval = sharedPreferences.getInt(KEY_REMINDER_INTERVAL, 2)
            isReminderEnabled = sharedPreferences.getBoolean(KEY_REMINDER_ENABLED, true)
            
            android.util.Log.d("HydrationFragment", "Hydration settings loaded: goal=$dailyGoal, glassSize=$glassSize, interval=$reminderInterval, enabled=$isReminderEnabled")
        } catch (e: Exception) {
            android.util.Log.e("HydrationFragment", "Error loading hydration settings", e)
        }
    }

    private fun saveHydrationSettings() {
        try {
            android.util.Log.d("HydrationFragment", "Saving hydration settings...")
            
            val editor = sharedPreferences.edit()
            editor.putInt(KEY_DAILY_GOAL, dailyGoal)
            editor.putInt(KEY_GLASS_SIZE, glassSize)
            editor.putInt(KEY_REMINDER_INTERVAL, reminderInterval)
            editor.putBoolean(KEY_REMINDER_ENABLED, isReminderEnabled)
            editor.apply()
            
            android.util.Log.d("HydrationFragment", "Hydration settings saved successfully")
        } catch (e: Exception) {
            android.util.Log.e("HydrationFragment", "Error saving hydration settings", e)
        }
    }

    private fun setupUI(view: View) {
        try {
            android.util.Log.d("HydrationFragment", "Setting up UI...")
            
            val btnBack = view.findViewById<ImageButton>(R.id.btn_back)
            val btnSettings = view.findViewById<ImageButton>(R.id.btn_settings)
            val btnReminder = view.findViewById<ImageButton>(R.id.btn_reminder)

            val btnAddGlass = view.findViewById<Button>(R.id.btn_add_glass)
            val btnAddBottle = view.findViewById<Button>(R.id.btn_add_bottle)
            val switchReminder = view.findViewById<Switch>(R.id.switch_reminder)

            android.util.Log.d("HydrationFragment", "Views found: back=${btnBack != null}, settings=${btnSettings != null}, reminder=${btnReminder != null}, addGlass=${btnAddGlass != null}, addBottle=${btnAddBottle != null}, switch=${switchReminder != null}")

            btnBack?.setOnClickListener {
                android.util.Log.d("HydrationFragment", "Back button clicked!")
                findNavController().navigateUp()
            }

            btnSettings?.setOnClickListener {
                android.util.Log.d("HydrationFragment", "Settings button clicked!")
                showSettingsDialog()
            }

            btnReminder?.setOnClickListener {
                android.util.Log.d("HydrationFragment", "Reminder button clicked!")
                try {
                    findNavController().navigate(R.id.action_hydrationFragment_to_reminderFragment)
                    android.util.Log.d("HydrationFragment", "Navigation to reminder fragment successful")
                } catch (e: Exception) {
                    android.util.Log.e("HydrationFragment", "Navigation to reminder fragment failed", e)
                }
            }



            btnAddGlass?.setOnClickListener {
                android.util.Log.d("HydrationFragment", "Add Glass button clicked!")
                addWaterEntry(250) // 250ml glass
            }

            btnAddBottle?.setOnClickListener {
                android.util.Log.d("HydrationFragment", "Add Bottle button clicked!")
                addWaterEntry(500) // 500ml bottle
            }

            // Set switch state based on loaded settings
            switchReminder?.isChecked = isReminderEnabled

        switchReminder?.setOnCheckedChangeListener { _, isChecked ->
            android.util.Log.d("HydrationFragment", "Reminder switch toggled: $isChecked")
            isReminderEnabled = isChecked
            saveHydrationSettings()
            if (isChecked) {
                setupHydrationReminder()
            } else {
                cancelHydrationReminder()
            }
        }
        
        android.util.Log.d("HydrationFragment", "UI setup completed successfully")
        
        } catch (e: Exception) {
            android.util.Log.e("HydrationFragment", "Error setting up UI", e)
        }
    }

    private fun setupRecyclerView(view: View) {
        try {
            android.util.Log.d("HydrationFragment", "Setting up RecyclerView...")
            val recyclerView = view.findViewById<RecyclerView>(R.id.hydration_entries_recycler_view)
            
            if (recyclerView == null) {
                android.util.Log.e("HydrationFragment", "RecyclerView not found!")
                return
            }
            
            hydrationEntriesAdapter = HydrationEntriesAdapter(
                hydrationEntries = hydrationEntries,
                onEntryClick = { entry ->
                    android.util.Log.d("HydrationFragment", "Hydration entry clicked: ${entry.amount}ml")
                }
            )
            
            recyclerView.layoutManager = LinearLayoutManager(requireContext())
            recyclerView.adapter = hydrationEntriesAdapter
            
            android.util.Log.d("HydrationFragment", "RecyclerView setup completed")
        } catch (e: Exception) {
            android.util.Log.e("HydrationFragment", "Error setting up RecyclerView", e)
        }
    }

    private fun loadSampleData() {
        try {
            android.util.Log.d("HydrationFragment", "Loading sample data...")
            
            // Try to load existing data from DataManager first
            val existingEntries = dataManager.loadHydrationEntries()
            if (existingEntries.isNotEmpty()) {
                hydrationEntries.clear()
                hydrationEntries.addAll(existingEntries)
                android.util.Log.d("HydrationFragment", "Loaded ${existingEntries.size} existing hydration entries from DataManager")
            } else {
                // Create sample data if none exists
                hydrationEntries.clear()
                hydrationEntries.addAll(listOf(
                    HydrationEntry(amount = 250, timestamp = System.currentTimeMillis() - 3600000), // 1 hour ago
                    HydrationEntry(amount = 250, timestamp = System.currentTimeMillis() - 7200000), // 2 hours ago
                    HydrationEntry(amount = 500, timestamp = System.currentTimeMillis() - 10800000), // 3 hours ago
                    HydrationEntry(amount = 250, timestamp = System.currentTimeMillis() - 14400000), // 4 hours ago
                ))
                
                // Save sample data to DataManager
                dataManager.saveHydrationEntries(hydrationEntries)
                android.util.Log.d("HydrationFragment", "Created and saved sample hydration data")
            }
            
            android.util.Log.d("HydrationFragment", "Sample data loaded: ${hydrationEntries.size} entries")
            
            // Update today's entries display
            updateTodayEntries()
            
            android.util.Log.d("HydrationFragment", "Sample data submitted to adapter")
        } catch (e: Exception) {
            android.util.Log.e("HydrationFragment", "Error loading sample data", e)
        }
    }

    private fun addWaterEntry(amount: Int) {
        try {
            android.util.Log.d("HydrationFragment", "Adding water entry: ${amount}ml")
            
            val newEntry = HydrationEntry(amount = amount)
            hydrationEntries.add(0, newEntry)
            
            // Update today's entries display
            updateTodayEntries()
            
            // Update progress stats
            updateProgressStats(requireView())
            
            // Save hydration data to DataManager
            dataManager.saveHydrationEntries(hydrationEntries)
            android.util.Log.d("HydrationFragment", "Hydration entry saved to DataManager")
            
            // Trigger notification generation
            val newNotifications = appNotificationManager.generateNotificationsFromUserData()
            if (newNotifications.isNotEmpty()) {
                val existingNotifications = appNotificationManager.loadNotifications().toMutableList()
                existingNotifications.addAll(newNotifications)
                appNotificationManager.saveNotifications(existingNotifications)
                android.util.Log.d("HydrationFragment", "Generated ${newNotifications.size} new notifications after hydration entry")
            }
            
            android.util.Log.d("HydrationFragment", "Water entry added successfully. Total entries: ${hydrationEntries.size}")
        } catch (e: Exception) {
            android.util.Log.e("HydrationFragment", "Error adding water entry", e)
        }
    }

    private fun updateTodayEntries() {
        try {
            android.util.Log.d("HydrationFragment", "Updating today's entries display...")
            
            val today = LocalDate.now()
            val todayEntries = hydrationEntries.filter { it.date == today }
            
            android.util.Log.d("HydrationFragment", "Today's entries: ${todayEntries.size} out of ${hydrationEntries.size} total entries")
            
            // Update the adapter with today's entries
            hydrationEntriesAdapter.updateTodayEntries()
            
        } catch (e: Exception) {
            android.util.Log.e("HydrationFragment", "Error updating today's entries", e)
        }
    }

    private fun refreshUI() {
        try {
            android.util.Log.d("HydrationFragment", "Refreshing UI with current settings...")
            
            // Update progress stats with current settings
            updateProgressStats(requireView())
            
            // Update today's entries display
            updateTodayEntries()
            
            // Update any other UI elements that depend on settings
            val switchReminder = requireView().findViewById<Switch>(R.id.switch_reminder)
            switchReminder?.isChecked = isReminderEnabled
            
            android.util.Log.d("HydrationFragment", "UI refreshed successfully")
        } catch (e: Exception) {
            android.util.Log.e("HydrationFragment", "Error refreshing UI", e)
        }
    }

    private fun updateProgressStats(view: View) {
        try {
            android.util.Log.d("HydrationFragment", "Updating progress stats with settings: goal=$dailyGoal, glassSize=$glassSize")
            
            val today = LocalDate.now()
            val todayEntries = hydrationEntries.filter { 
                it.date == today 
            }
            
            val totalAmount = todayEntries.sumOf { it.amount }
            val glassesConsumed = totalAmount / glassSize
            val progressPercentage = if (dailyGoal > 0) (glassesConsumed * 100) / dailyGoal else 0

            val tvProgress = view.findViewById<TextView>(R.id.tv_hydration_progress)
            val tvAmount = view.findViewById<TextView>(R.id.tv_hydration_amount)
            val progressBar = view.findViewById<ProgressBar>(R.id.progress_bar_hydration)
            
            tvProgress?.text = "$glassesConsumed/$dailyGoal glasses"
            tvAmount?.text = "${totalAmount}ml"
            progressBar?.progress = progressPercentage
            
            android.util.Log.d("HydrationFragment", "Progress updated: $glassesConsumed/$dailyGoal glasses, ${totalAmount}ml, ${progressPercentage}%")
        } catch (e: Exception) {
            android.util.Log.e("HydrationFragment", "Error updating progress stats", e)
        }
    }

    private fun showSettingsDialog() {
        try {
            android.util.Log.d("HydrationFragment", "Showing settings dialog with current values: goal=$dailyGoal, glassSize=$glassSize, interval=$reminderInterval")
            
            val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_hydration_settings, null)
            
            val etDailyGoal = dialogView.findViewById<EditText>(R.id.et_daily_goal)
            val etGlassSize = dialogView.findViewById<EditText>(R.id.et_glass_size)
            val etReminderInterval = dialogView.findViewById<EditText>(R.id.et_reminder_interval)
            
            etDailyGoal.setText(dailyGoal.toString())
            etGlassSize.setText(glassSize.toString())
            etReminderInterval.setText(reminderInterval.toString())
            
            android.util.Log.d("HydrationFragment", "Settings dialog fields populated with current values")
            
            val dialog = android.app.AlertDialog.Builder(requireContext())
            .setTitle("Hydration Settings")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                dailyGoal = etDailyGoal.text.toString().toIntOrNull() ?: 8
                glassSize = etGlassSize.text.toString().toIntOrNull() ?: 250
                reminderInterval = etReminderInterval.text.toString().toIntOrNull() ?: 2
                
                // Save settings to SharedPreferences
                saveHydrationSettings()
                
                // Refresh UI with new settings
                refreshUI()
                
                // Show success message
                android.widget.Toast.makeText(requireContext(), "Hydration settings saved!", android.widget.Toast.LENGTH_SHORT).show()
                
                android.util.Log.d("HydrationFragment", "Settings saved: goal=$dailyGoal, glassSize=$glassSize, interval=$reminderInterval")
            }
            .setNeutralButton("Test Reminder") { _, _ ->
                sendTestNotification()
            }
            .setNegativeButton("Cancel", null)
            .create()
            
            dialog.show()
            
        } catch (e: Exception) {
            android.util.Log.e("HydrationFragment", "Error showing settings dialog", e)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "hydration_reminder",
                "Hydration Reminder",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminds you to drink water"
            }
            
            val notificationManager = requireContext().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun setupHydrationReminder() {
        try {
            android.util.Log.d("HydrationFragment", "Setting up hydration reminder with interval: ${reminderInterval} hours")
            
            val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(requireContext(), HydrationReminderReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                requireContext(),
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            val intervalMillis = reminderInterval * 60 * 60 * 1000L // Convert hours to milliseconds
            val startTime = System.currentTimeMillis() + (reminderInterval * 60 * 60 * 1000L) // Start after the interval
            
            // Cancel any existing reminders first
            alarmManager.cancel(pendingIntent)
            
            // Set the repeating alarm
            alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                startTime,
                intervalMillis,
                pendingIntent
            )
            
            android.util.Log.d("HydrationFragment", "Hydration reminder set successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("HydrationFragment", "Error setting up hydration reminder", e)
        }
    }

    private fun cancelHydrationReminder() {
        try {
            android.util.Log.d("HydrationFragment", "Cancelling hydration reminder")
            
            val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(requireContext(), HydrationReminderReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                requireContext(),
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            alarmManager.cancel(pendingIntent)
            
            android.util.Log.d("HydrationFragment", "Hydration reminder cancelled successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("HydrationFragment", "Error cancelling hydration reminder", e)
        }
    }

    private fun sendTestNotification() {
        try {
            android.util.Log.d("HydrationFragment", "Sending test notification")
            
            createNotificationChannel()
            
            val notification = NotificationCompat.Builder(requireContext(), "hydration_reminder")
                .setSmallIcon(R.drawable.ic_water)
                .setContentTitle("🧪 Test Hydration Reminder")
                .setContentText("This is a test notification to verify reminder functionality!")
                .setStyle(NotificationCompat.BigTextStyle()
                    .bigText("This is a test notification to verify that hydration reminders are working correctly. If you see this, your reminders are set up properly!"))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()


            
            android.util.Log.d("HydrationFragment", "Test notification sent successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("HydrationFragment", "Error sending test notification", e)
        }
    }
}
