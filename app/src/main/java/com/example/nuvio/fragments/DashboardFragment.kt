package com.example.nuvio.fragments

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.nuvio.R
import com.example.nuvio.adapters.HabitsAdapter
import com.example.nuvio.data.Habit
import com.example.nuvio.data.HabitCompletion
import com.example.nuvio.data.MoodEntry
import com.example.nuvio.data.DataManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.github.mikephil.charting.highlight.Highlight
import androidx.appcompat.app.AlertDialog
import android.widget.EditText
import android.widget.SeekBar
import android.widget.TextView
import android.widget.LinearLayout
import android.widget.Button
import android.widget.Toast
import java.time.LocalDateTime
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class DashboardFragment : Fragment() {

    private lateinit var habitsAdapter: HabitsAdapter
    private val habits = mutableListOf<Habit>()
    private val habitCompletions = mutableListOf<HabitCompletion>()
    
    // Mood chart data
    private val moodData = mutableListOf<MoodEntry>()
    private lateinit var moodChart: LineChart
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var dataManager: DataManager

    companion object {
        const val PREFS_NAME = "reminder_prefs"
        const val KEY_REMINDER_HOUR = "reminder_hour"
        const val KEY_REMINDER_MINUTE = "reminder_minute"
        const val KEY_REMINDER_ENABLED = "reminder_enabled"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        android.util.Log.d("DashboardFragment", "onViewCreated called")
        
        try {
            // Initialize SharedPreferences and DataManager
            sharedPreferences = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            dataManager = DataManager.getInstance(requireContext())
            
            // Register as data change listener
            dataManager.addListener(object : DataManager.DataChangeListener {
                override fun onHabitCompletionsChanged() {
                    // Refresh data when habit completions change
                    loadSampleData()
                    updateProgressStats(requireView())
                    habitsAdapter.notifyDataSetChanged()
                }
                
                override fun onHabitsChanged() {
                    // Refresh data when habits change
                    loadSampleData()
                    habitsAdapter.notifyDataSetChanged()
                }
            })
            
            setupUI(view)
            loadSampleData()
            setupRecyclerView(view)
            updateProgressStats(view)
            setupMoodTrendChart(view)
            updateReminderTime(view) // Update reminder time display
            android.util.Log.d("DashboardFragment", "All setup methods completed successfully")
        } catch (e: Exception) {
            android.util.Log.e("DashboardFragment", "Error in onViewCreated", e)
            android.widget.Toast.makeText(requireContext(), "Error in Dashboard setup: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    private fun setupUI(view: View) {
        android.util.Log.d("DashboardFragment", "Setting up UI...")
        
        val btnAddHabit = view.findViewById<ImageButton>(R.id.btn_add_habit)
        val btnMoodEntry = view.findViewById<ImageButton>(R.id.btn_mood_entry)
        val btnHydration = view.findViewById<ImageButton>(R.id.btn_hydration)
        val btnStats = view.findViewById<ImageButton>(R.id.btn_stats)
        val btnCalendar = view.findViewById<ImageButton>(R.id.btn_calendar)
        val btnProfile = view.findViewById<ImageButton>(R.id.btn_profile)
        
        // Add reminder card click listener
        val reminderCard = view.findViewById<androidx.cardview.widget.CardView>(R.id.reminder_card)
        
        // Add streak card click listener
        val streakCard = view.findViewById<androidx.cardview.widget.CardView>(R.id.streak_card)
        
        android.util.Log.d("DashboardFragment", "Buttons found: addHabit=${btnAddHabit != null}, mood=${btnMoodEntry != null}, hydration=${btnHydration != null}, stats=${btnStats != null}, calendar=${btnCalendar != null}, profile=${btnProfile != null}, reminderCard=${reminderCard != null}, streakCard=${streakCard != null}")

        // Make buttons clickable and add visual feedback
        btnMoodEntry?.isClickable = true
        btnMoodEntry?.isFocusable = true
        btnHydration?.isClickable = true
        btnHydration?.isFocusable = true
        btnAddHabit?.isClickable = true
        btnAddHabit?.isFocusable = true

        btnAddHabit?.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_habitTrackerFragment)
        }

        btnMoodEntry?.setOnClickListener {
            android.util.Log.d("DashboardFragment", "Mood button clicked!")
            try {
                findNavController().navigate(R.id.action_dashboardFragment_to_moodJournalFragment)
                android.util.Log.d("DashboardFragment", "Navigation to mood journal successful")
            } catch (e: Exception) {
                android.util.Log.e("DashboardFragment", "Navigation to mood journal failed", e)
                android.widget.Toast.makeText(requireContext(), "Navigation failed: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
            }
        }

        btnHydration?.setOnClickListener {
            android.util.Log.d("DashboardFragment", "Hydration button clicked!")
            try {
                findNavController().navigate(R.id.action_dashboardFragment_to_hydrationFragment)
                android.util.Log.d("DashboardFragment", "Navigation to hydration successful")
            } catch (e: Exception) {
                android.util.Log.e("DashboardFragment", "Navigation to hydration failed", e)
                android.widget.Toast.makeText(requireContext(), "Navigation failed: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
            }
        }

        btnStats?.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_statsFragment)
        }

        btnCalendar?.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_calendarFragment)
        }

        btnProfile?.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_profileFragment)
        }

        val btnNotifications = view.findViewById<ImageButton>(R.id.btn_notifications)
        btnNotifications?.setOnClickListener {
            android.util.Log.d("DashboardFragment", "Notifications button clicked!")
            try {
                findNavController().navigate(R.id.action_dashboardFragment_to_notificationPanelFragment)
                android.util.Log.d("DashboardFragment", "Navigation to notification panel successful")
            } catch (e: Exception) {
                android.util.Log.e("DashboardFragment", "Navigation to notification panel failed", e)
                android.widget.Toast.makeText(requireContext(), "Navigation failed: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
            }
        }

        // Add reminder card click listener
        reminderCard?.setOnClickListener {
            android.util.Log.d("DashboardFragment", "Reminder card clicked!")
            try {
                findNavController().navigate(R.id.action_dashboardFragment_to_reminderFragment)
                android.util.Log.d("DashboardFragment", "Navigation to reminder fragment successful")
            } catch (e: Exception) {
                android.util.Log.e("DashboardFragment", "Navigation to reminder fragment failed", e)
                android.widget.Toast.makeText(requireContext(), "Navigation failed: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
            }
        }

        streakCard?.setOnClickListener {
            android.util.Log.d("DashboardFragment", "Streak card clicked!")
            showStreakDetailsDialog()
        }

        // Also add click listeners to the containers for better touch area
        val moodContainer = view.findViewById<android.widget.LinearLayout>(R.id.mood_container)
        val hydrationContainer = view.findViewById<android.widget.LinearLayout>(R.id.hydration_container)

        moodContainer?.setOnClickListener {
            android.util.Log.d("DashboardFragment", "Mood container clicked!")
            try {
                findNavController().navigate(R.id.action_dashboardFragment_to_moodJournalFragment)
                android.util.Log.d("DashboardFragment", "Navigation to mood journal successful")
            } catch (e: Exception) {
                android.util.Log.e("DashboardFragment", "Navigation to mood journal failed", e)
                android.widget.Toast.makeText(requireContext(), "Navigation failed: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
            }
        }

        hydrationContainer?.setOnClickListener {
            android.util.Log.d("DashboardFragment", "Hydration container clicked!")
            try {
                findNavController().navigate(R.id.action_dashboardFragment_to_hydrationFragment)
                android.util.Log.d("DashboardFragment", "Navigation to hydration successful")
            } catch (e: Exception) {
                android.util.Log.e("DashboardFragment", "Navigation to hydration failed", e)
                android.widget.Toast.makeText(requireContext(), "Navigation failed: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
            }
        }

    }

    private fun setupMoodTrendChart(view: View) {
        try {
            android.util.Log.d("DashboardFragment", "Setting up mood trend chart...")
            
            moodChart = view.findViewById<LineChart>(R.id.mood_trend_chart)
            if (moodChart == null) {
                android.util.Log.e("DashboardFragment", "Mood chart not found!")
                return
            }

            // Load or create mood data
            loadMoodData()
            
            // Ensure we have exactly 7 days of data, sorted by date
            ensureSevenDaysOfData()
            
            // Create chart entries from mood data
            val entries = mutableListOf<Entry>()
            val xLabels = mutableListOf<String>()

            moodData.forEachIndexed { index, moodEntry ->
                entries.add(Entry(index.toFloat(), moodEntry.energy.toFloat()))
                xLabels.add(getDayLabel(index))
                android.util.Log.d("DashboardFragment", "Chart entry $index: ${moodEntry.date} -> energy=${moodEntry.energy}")
            }

            val dataSet = LineDataSet(entries, "Mood Level").apply {
                color = requireContext().getColor(R.color.colorPrimary)
                setCircleColor(requireContext().getColor(R.color.colorPrimary))
                lineWidth = 3f
                circleRadius = 8f
                setCircleHoleColor(requireContext().getColor(R.color.white))
                setDrawCircleHole(true)
                setDrawValues(false)
                setDrawFilled(true)
                fillColor = requireContext().getColor(R.color.colorPrimary)
                fillAlpha = 50
                setDrawHorizontalHighlightIndicator(false)
                setDrawVerticalHighlightIndicator(true)
            }

            val lineData = LineData(dataSet)
            moodChart.data = lineData

            // Configure chart appearance
            moodChart.description.isEnabled = false
            moodChart.legend.isEnabled = false
            moodChart.setTouchEnabled(true)
            moodChart.isDragEnabled = true
            moodChart.setScaleEnabled(true)
            moodChart.setPinchZoom(true)

            // Configure X-axis
            val xAxis = moodChart.xAxis
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.setDrawGridLines(false)
            xAxis.setDrawAxisLine(true)
            xAxis.granularity = 1f
            xAxis.valueFormatter = IndexAxisValueFormatter(xLabels)
            xAxis.textColor = requireContext().getColor(R.color.text_secondary)
            xAxis.textSize = 12f

            // Configure Y-axis
            val leftAxis = moodChart.axisLeft
            leftAxis.setDrawGridLines(true)
            leftAxis.setDrawAxisLine(true)
            leftAxis.axisMinimum = 0f
            leftAxis.axisMaximum = 10f
            leftAxis.granularity = 1f
            leftAxis.textColor = requireContext().getColor(R.color.text_secondary)
            leftAxis.textSize = 12f

            val rightAxis = moodChart.axisRight
            rightAxis.isEnabled = false

            // Add click listener for editing mood entries
            moodChart.setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
                override fun onValueSelected(e: Entry?, h: Highlight?) {
                    e?.let { entry ->
                        val index = entry.x.toInt()
                        if (index < moodData.size) {
                            val moodEntry = moodData[index]
                            showMoodEditDialog(moodEntry, index)
                        }
                    }
                }

                override fun onNothingSelected() {
                    // Do nothing
                }
            })

            // Refresh chart
            moodChart.invalidate()
            
            android.util.Log.d("DashboardFragment", "Mood trend chart setup completed with interactive features")
            
        } catch (e: Exception) {
            android.util.Log.e("DashboardFragment", "Error setting up mood trend chart", e)
        }
    }

    private fun loadMoodData() {
        try {
            android.util.Log.d("DashboardFragment", "Loading mood data...")
            
            // Load from SharedPreferences or create default data
            val moodDataJson = sharedPreferences.getString("mood_data", null)
            
            if (moodDataJson != null) {
                // Load existing data (simplified for now)
                android.util.Log.d("DashboardFragment", "Loading existing mood data")
            } else {
                // Create default mood data for the last 7 days
                createDefaultMoodData()
                android.util.Log.d("DashboardFragment", "Created default mood data")
            }
            
        } catch (e: Exception) {
            android.util.Log.e("DashboardFragment", "Error loading mood data", e)
            createDefaultMoodData()
        }
    }

    private fun createDefaultMoodData() {
        try {
            moodData.clear()
            
            val today = LocalDate.now()
            val defaultMoods = listOf(7, 8, 6, 9, 7, 8, 9)
            val moodEmojis = listOf("😊", "🤩", "😐", "😍", "😊", "🤩", "😍")
            val moodNotes = listOf(
                "Had a great day!",
                "Feeling excited about new projects",
                "Just an average day",
                "Amazing day with friends",
                "Good workout session",
                "Productive day at work",
                "Relaxing weekend"
            )
            
            // Create mood data for the last 7 days (including today)
            for (i in 0..6) {
                val date = today.minusDays(6 - i.toLong()) // 6 days ago to today
                val moodEntry = MoodEntry(
                    id = i.toString(),
                    emoji = moodEmojis[i],
                    mood = "Happy",
                    note = moodNotes[i],
                    date = date,
                    time = date.atStartOfDay(),
                    activities = listOf("Exercise", "Work", "Social"),
                    energy = defaultMoods[i]
                )
                moodData.add(moodEntry)
                
                android.util.Log.d("DashboardFragment", "Created mood entry for ${date}: energy=${defaultMoods[i]}")
            }
            
            // Sort by date to ensure chronological order
            moodData.sortBy { it.date }
            
            saveMoodData()
            android.util.Log.d("DashboardFragment", "Created default mood data for last 7 days: ${moodData.map { "${it.date} (${it.energy})" }}")
            
        } catch (e: Exception) {
            android.util.Log.e("DashboardFragment", "Error creating default mood data", e)
        }
    }
    
    private fun ensureSevenDaysOfData() {
        try {
            val today = LocalDate.now()
            val requiredDates = (0..6).map { today.minusDays(6 - it.toLong()) }
            
            android.util.Log.d("DashboardFragment", "Ensuring 7 days of data. Required dates: ${requiredDates}")
            
            // Remove any data that's not in the last 7 days
            moodData.removeAll { moodEntry -> moodEntry.date !in requiredDates }
            
            // Add missing dates with default values
            requiredDates.forEach { requiredDate ->
                if (moodData.none { it.date == requiredDate }) {
                    val defaultMoods = listOf(7, 8, 6, 9, 7, 8, 9)
                    val moodEmojis = listOf("😊", "🤩", "😐", "😍", "😊", "🤩", "😍")
                    val moodNotes = listOf(
                        "Had a great day!",
                        "Feeling excited about new projects", 
                        "Just an average day",
                        "Amazing day with friends",
                        "Good workout session",
                        "Productive day at work",
                        "Relaxing weekend"
                    )
                    
                    val index = requiredDates.indexOf(requiredDate)
                    val moodEntry = MoodEntry(
                        id = java.util.UUID.randomUUID().toString(),
                        emoji = moodEmojis[index],
                        mood = "Happy",
                        note = moodNotes[index],
                        date = requiredDate,
                        time = requiredDate.atStartOfDay(),
                        activities = listOf("Exercise", "Work", "Social"),
                        energy = defaultMoods[index]
                    )
                    moodData.add(moodEntry)
                    android.util.Log.d("DashboardFragment", "Added missing mood entry for ${requiredDate}")
                }
            }
            
            // Sort by date to ensure chronological order
            moodData.sortBy { it.date }
            
            android.util.Log.d("DashboardFragment", "Final mood data: ${moodData.map { "${it.date} (${it.energy})" }}")
            
        } catch (e: Exception) {
            android.util.Log.e("DashboardFragment", "Error ensuring seven days of data", e)
        }
    }

    private fun saveMoodData() {
        try {
            // Save mood data to SharedPreferences (simplified)
            val editor = sharedPreferences.edit()
            editor.putInt("mood_data_count", moodData.size)
            
            // Save each mood entry
            moodData.forEachIndexed { index, moodEntry ->
                editor.putInt("mood_level_$index", moodEntry.energy)
                editor.putString("mood_emoji_$index", moodEntry.emoji)
                editor.putString("mood_note_$index", moodEntry.note)
            }
            
            editor.apply()
            android.util.Log.d("DashboardFragment", "Mood data saved successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("DashboardFragment", "Error saving mood data", e)
        }
    }
    
    private fun saveHabitsData() {
        try {
            android.util.Log.d("DashboardFragment", "Saving habits data...")
            
            // Serialize habits to JSON
            val habitsJson = Gson().toJson(habits)
            
            // Save to SharedPreferences
            val editor = sharedPreferences.edit()
            editor.putString("habits", habitsJson)
            editor.apply()
            
            android.util.Log.d("DashboardFragment", "Habits data saved successfully. Count: ${habits.size}")
            
        } catch (e: Exception) {
            android.util.Log.e("DashboardFragment", "Error saving habits data", e)
        }
    }
    
    private fun saveHabitCompletionsData() {
        try {
            android.util.Log.d("DashboardFragment", "Saving habit completions data...")
            
            // Serialize habit completions to JSON
            val habitCompletionsJson = Gson().toJson(habitCompletions)
            
            // Save to SharedPreferences
            val editor = sharedPreferences.edit()
            editor.putString("habit_completions", habitCompletionsJson)
            editor.apply()
            
            android.util.Log.d("DashboardFragment", "Habit completions data saved successfully. Count: ${habitCompletions.size}")
            
        } catch (e: Exception) {
            android.util.Log.e("DashboardFragment", "Error saving habit completions data", e)
        }
    }
    
    private fun showHabitDetailsDialog(habit: Habit) {
        try {
            android.util.Log.d("DashboardFragment", "Showing habit details dialog for: ${habit.name}")
            
            val today = java.time.LocalDate.now()
            val completion = habitCompletions.find { 
                it.habitId == habit.id && it.date == today 
            }
            val isCompleted = completion?.isCompleted ?: false
            val completedCount = completion?.completedCount ?: 0
            
            val builder = androidx.appcompat.app.AlertDialog.Builder(requireContext())
            builder.setTitle("${habit.emoji} ${habit.name}")
            builder.setMessage(
                "Description: ${habit.description}\n\n" +
                "Target: ${habit.targetCount} ${habit.unit}\n" +
                "Completed Today: ${if (isCompleted) "Yes" else "No"}\n" +
                "Progress: $completedCount/${habit.targetCount} ${habit.unit}\n\n" +
                "Click 'Toggle Completion' to mark as ${if (isCompleted) "incomplete" else "complete"}."
            )
            
            builder.setPositiveButton("Toggle Completion") { _, _ ->
                android.util.Log.d("DashboardFragment", "User confirmed habit toggle for: ${habit.name}")
                toggleHabitCompletion(habit)
            }
            
            builder.setNegativeButton("Cancel") { dialog, _ ->
                android.util.Log.d("DashboardFragment", "User cancelled habit dialog")
                dialog.dismiss()
            }
            
            builder.setNeutralButton("View Calendar") { _, _ ->
                android.util.Log.d("DashboardFragment", "User wants to view calendar")
                try {
                    findNavController().navigate(R.id.action_dashboardFragment_to_calendarFragment)
                } catch (e: Exception) {
                    android.util.Log.e("DashboardFragment", "Navigation to calendar failed", e)
                }
            }
            
            val dialog = builder.create()
            dialog.show()
            
        } catch (e: Exception) {
            android.util.Log.e("DashboardFragment", "Error showing habit details dialog", e)
            android.widget.Toast.makeText(requireContext(), "Error showing habit details: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    private fun showMoodEditDialog(moodEntry: MoodEntry, index: Int) {
        try {
            android.util.Log.d("DashboardFragment", "Showing mood edit dialog for index: $index")
            
            val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_mood_edit, null)
            
            val tvDate = dialogView.findViewById<TextView>(R.id.tv_mood_date)
            val seekBarMood = dialogView.findViewById<SeekBar>(R.id.seekbar_mood_level)
            val tvMoodLevel = dialogView.findViewById<TextView>(R.id.tv_mood_level)
            val etNote = dialogView.findViewById<EditText>(R.id.et_mood_note)
            val btnSave = dialogView.findViewById<Button>(R.id.btn_save_mood)
            val btnCancel = dialogView.findViewById<Button>(R.id.btn_cancel_mood)
            
            // Set current values
            tvDate.text = moodEntry.date.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
            seekBarMood.progress = moodEntry.energy
            tvMoodLevel.text = "Mood Level: ${moodEntry.energy}"
            etNote.setText(moodEntry.note)
            
            // Update mood level display when seekbar changes
            seekBarMood.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    tvMoodLevel.text = "Mood Level: $progress"
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
            
            val dialog = AlertDialog.Builder(requireContext())
                .setTitle("Edit Mood Entry")
                .setView(dialogView)
                .create()
            
            btnSave.setOnClickListener {
                try {
                    val newMoodLevel = seekBarMood.progress
                    val newNote = etNote.text.toString()
                    
                    // Update mood entry
                    val updatedMoodEntry = moodEntry.copy(
                        energy = newMoodLevel,
                        note = newNote
                    )
                    
                    moodData[index] = updatedMoodEntry
                    saveMoodData()
                    
                    // Update chart
                    updateChart()
                    
                    dialog.dismiss()
                    
                    android.util.Log.d("DashboardFragment", "Mood entry updated successfully")
                    
                } catch (e: Exception) {
                    android.util.Log.e("DashboardFragment", "Error updating mood entry", e)
                    Toast.makeText(requireContext(), "Error updating mood entry: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
            
            btnCancel.setOnClickListener {
                dialog.dismiss()
            }
            
            dialog.show()
            
        } catch (e: Exception) {
            android.util.Log.e("DashboardFragment", "Error showing mood edit dialog", e)
            Toast.makeText(requireContext(), "Error opening edit dialog: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun updateChart() {
        try {
            android.util.Log.d("DashboardFragment", "Updating chart with new data...")
            
            val entries = mutableListOf<Entry>()
            val xLabels = mutableListOf<String>()

            moodData.forEachIndexed { index, moodEntry ->
                entries.add(Entry(index.toFloat(), moodEntry.energy.toFloat()))
                xLabels.add(getDayLabel(index))
            }

            val dataSet = LineDataSet(entries, "Mood Level").apply {
                color = requireContext().getColor(R.color.colorPrimary)
                setCircleColor(requireContext().getColor(R.color.colorPrimary))
                lineWidth = 3f
                circleRadius = 8f
                setCircleHoleColor(requireContext().getColor(R.color.white))
                setDrawCircleHole(true)
                setDrawValues(false)
                setDrawFilled(true)
                fillColor = requireContext().getColor(R.color.colorPrimary)
                fillAlpha = 50
                setDrawHorizontalHighlightIndicator(false)
                setDrawVerticalHighlightIndicator(true)
            }

            val lineData = LineData(dataSet)
            moodChart.data = lineData
            
            // Update X-axis labels
            val xAxis = moodChart.xAxis
            xAxis.valueFormatter = IndexAxisValueFormatter(xLabels)
            
            moodChart.invalidate()
            
            android.util.Log.d("DashboardFragment", "Chart updated successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("DashboardFragment", "Error updating chart", e)
        }
    }

    private fun getDayLabel(index: Int): String {
        try {
            if (index < moodData.size) {
                val date = moodData[index].date
                
                // Format date as "MMM d" (e.g., "Dec 15", "Dec 16")
                val formatter = java.time.format.DateTimeFormatter.ofPattern("MMM d")
                return date.format(formatter)
            }
            
            // Fallback: calculate date from today backwards
            val today = java.time.LocalDate.now()
            val targetDate = today.minusDays(6 - index.toLong())
            val formatter = java.time.format.DateTimeFormatter.ofPattern("MMM d")
            return targetDate.format(formatter)
            
        } catch (e: Exception) {
            android.util.Log.e("DashboardFragment", "Error formatting day label", e)
            return "Day ${index + 1}"
        }
    }

    private fun loadSampleData() {
        try {
            android.util.Log.d("DashboardFragment", "Loading sample data...")
            habits.clear()
            habitCompletions.clear()
            
            // Load habits from DataManager or create sample data
            val loadedHabits = dataManager.loadHabits()
            if (loadedHabits.isNotEmpty()) {
                habits.clear()
                habits.addAll(loadedHabits)
                android.util.Log.d("DashboardFragment", "Loaded ${habits.size} habits from DataManager")
            } else {
                // Create sample habits if none exist
                habits.clear()
                habits.addAll(listOf(
                    Habit(id = "1", name = "Morning Exercise", emoji = "🏃", targetCount = 1, unit = "session"),
                    Habit(id = "2", name = "Read Books", emoji = "📚", targetCount = 20, unit = "minutes"),
                    Habit(id = "3", name = "Meditation", emoji = "🧘", targetCount = 1, unit = "session"),
                    Habit(id = "4", name = "Drink Water", emoji = "💧", targetCount = 8, unit = "glasses")
                ))
                // Save sample habits to DataManager
                dataManager.saveHabits(habits)
                android.util.Log.d("DashboardFragment", "Created and saved sample habits")
            }
            
            // Load habit completions from DataManager or create sample data
            val loadedCompletions = dataManager.loadHabitCompletions()
            if (loadedCompletions.isNotEmpty()) {
                habitCompletions.clear()
                habitCompletions.addAll(loadedCompletions)
                android.util.Log.d("DashboardFragment", "Loaded ${habitCompletions.size} habit completions from DataManager")
            } else {
                // Create sample habit completions for today
                val today = java.time.LocalDate.now()
                habitCompletions.clear()
                habitCompletions.addAll(listOf(
                    // Morning Exercise - not completed
                    HabitCompletion(
                        id = "1_${today}",
                        habitId = "1",
                        date = today,
                        completedCount = 0,
                        isCompleted = false
                    ),
                    // Read Books - completed
                    HabitCompletion(
                        id = "2_${today}",
                        habitId = "2",
                        date = today,
                        completedCount = 20,
                        isCompleted = true
                    ),
                    // Meditation - completed
                    HabitCompletion(
                        id = "3_${today}",
                        habitId = "3",
                        date = today,
                        completedCount = 1,
                        isCompleted = true
                    ),
                    // Drink Water - completed
                    HabitCompletion(
                        id = "4_${today}",
                        habitId = "4",
                        date = today,
                        completedCount = 8,
                        isCompleted = true
                    )
                ))
                // Save sample completions to DataManager
                dataManager.saveHabitCompletions(habitCompletions)
                android.util.Log.d("DashboardFragment", "Created and saved sample habit completions")
            }
            
            android.util.Log.d("DashboardFragment", "Sample data loaded: ${habits.size} habits, ${habitCompletions.size} completions")
        } catch (e: Exception) {
            android.util.Log.e("DashboardFragment", "Error loading sample data", e)
        }
    }
    
    private fun setupRecyclerView(view: View) {
        try {
            android.util.Log.d("DashboardFragment", "Setting up RecyclerView...")
            val recyclerView = view.findViewById<RecyclerView>(R.id.habits_recycler_view)
            
            if (recyclerView == null) {
                android.util.Log.e("DashboardFragment", "RecyclerView not found!")
                return
            }
            
            android.util.Log.d("DashboardFragment", "Creating HabitsAdapter with ${habits.size} habits and ${habitCompletions.size} completions")
            
            habitsAdapter = HabitsAdapter(
                habits = habits,
                habitCompletions = habitCompletions,
                onHabitClick = { habit ->
                    android.util.Log.d("DashboardFragment", "Habit clicked: ${habit.name}")
                    showHabitDetailsDialog(habit)
                },
                onHabitComplete = { habit ->
                    android.util.Log.d("DashboardFragment", "Habit completion toggled: ${habit.name}")
                    toggleHabitCompletion(habit)
                }
            )
            
            recyclerView.layoutManager = LinearLayoutManager(requireContext())
            recyclerView.adapter = habitsAdapter
            
            android.util.Log.d("DashboardFragment", "RecyclerView setup completed")
            
        } catch (e: Exception) {
            android.util.Log.e("DashboardFragment", "Error setting up RecyclerView", e)
        }
    }


    private fun toggleHabitCompletion(habit: Habit) {
        try {
            val today = java.time.LocalDate.now()
            val existingCompletion = habitCompletions.find { 
                it.habitId == habit.id && it.date == today 
            }
            
            val wasCompleted = existingCompletion?.isCompleted ?: false
            val newCompletionStatus = !wasCompleted
            
            if (existingCompletion != null) {
                // Update existing completion
                val updatedCompletion = existingCompletion.copy(
                    isCompleted = newCompletionStatus,
                    completedCount = if (newCompletionStatus) habit.targetCount else 0,
                    completedAt = System.currentTimeMillis()
                )
                habitCompletions.remove(existingCompletion)
                habitCompletions.add(updatedCompletion)
            } else {
                // Create new completion
                habitCompletions.add(HabitCompletion(
                    id = java.util.UUID.randomUUID().toString(),
                    habitId = habit.id,
                    date = today,
                    completedCount = if (newCompletionStatus) habit.targetCount else 0,
                    isCompleted = newCompletionStatus,
                    completedAt = System.currentTimeMillis()
                ))
            }
            
            // Find the position of the updated habit and notify only that item
            val habitPosition = habits.indexOfFirst { it.id == habit.id }
            if (habitPosition != -1) {
                habitsAdapter.notifyItemChanged(habitPosition)
                android.util.Log.d("DashboardFragment", "Notified item change for habit: ${habit.name} at position: $habitPosition")
            } else {
                habitsAdapter.notifyDataSetChanged()
                android.util.Log.d("DashboardFragment", "Habit not found, notifying all items")
            }
            
            // Update all related statistics
            updateProgressStats(requireView())
            // Note: Mood chart doesn't need updating for habit completions
            
            // Save habit completions data using DataManager (this will notify other fragments)
            dataManager.saveHabitCompletions(habitCompletions)
            dataManager.saveHabits(habits)
            
            // Show achievement notifications
            showAchievementNotification(habit, newCompletionStatus)
            
            // Add debug logging
            android.util.Log.d("DashboardFragment", "Habit ${habit.name} toggled. Completed: $newCompletionStatus")
            
            // Show contextual feedback with sync information
            val message = when {
                newCompletionStatus && habit.name == "Morning Exercise" -> "Great start to your day! 🌅 Updated in Calendar & Stats!"
                newCompletionStatus && habit.name == "Read Books" -> "Knowledge is power! 📚 Updated in Calendar & Stats!"
                newCompletionStatus && habit.name == "Meditation" -> "Peace and mindfulness! 🧘 Updated in Calendar & Stats!"
                newCompletionStatus && habit.name == "Drink Water" -> "Stay hydrated! 💧 Updated in Calendar & Stats!"
                !newCompletionStatus -> "Keep trying! You've got this! 💪 Updated in Calendar & Stats!"
                else -> "Habit ${if (newCompletionStatus) "completed" else "uncompleted"}! Updated in Calendar & Stats!"
            }
            
            // Note: Toast message removed as requested by user
            
        } catch (e: Exception) {
            android.util.Log.e("DashboardFragment", "Error toggling habit completion", e)
        }
    }
    
    private fun showAchievementNotification(habit: Habit, isCompleted: Boolean) {
        try {
            if (isCompleted) {
                val today = java.time.LocalDate.now()
                val completedToday = habitCompletions.count { it.date == today && it.isCompleted }
                val totalHabits = habits.size
                
                // Check for special achievements
                when {
                    completedToday == totalHabits -> {
                        // Perfect day achievement
                    }
                    completedToday == 1 && habit.name == "Morning Exercise" -> {
                        // First habit of the day
                    }
                    completedToday == totalHabits - 1 -> {
                        // Almost perfect day
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("DashboardFragment", "Error showing achievement notification", e)
        }
    }

    private fun updateProgressStats(view: View) {
        try {
            val today = java.time.LocalDate.now()
            
            // Calculate today's completion statistics
            val completedToday = habitCompletions.count { it.date == today && it.isCompleted }
            val totalHabits = habits.size
            val progressPercentage = if (totalHabits > 0) (completedToday * 100) / totalHabits else 0
            
            // Calculate weekly statistics
            val weekStart = today.minusDays(today.dayOfWeek.value - 1L)
            val weekEnd = weekStart.plusDays(6)
            val weeklyCompletions = habitCompletions.count { 
                it.date >= weekStart && it.date <= weekEnd && it.isCompleted 
            }
            val weeklyTotal = habits.size * 7 // 7 days worth of habits
            val weeklyPercentage = if (weeklyTotal > 0) (weeklyCompletions * 100) / weeklyTotal else 0
            
            // Calculate current streak
            val currentStreak = calculateCurrentStreak()
            
            // Update UI elements
            val tvProgress = view.findViewById<TextView>(R.id.tv_daily_progress)
            val tvStreak = view.findViewById<TextView>(R.id.tv_streak_count)
            
            // Update daily progress with more detailed information
            tvProgress?.text = when {
                completedToday == totalHabits -> "Perfect day! 🎉"
                progressPercentage >= 80 -> "Great progress! 💪"
                progressPercentage >= 60 -> "Good work! 👍"
                progressPercentage >= 40 -> "Keep going! 💫"
                completedToday > 0 -> "Getting started! 🌱"
                else -> "Ready to begin! 🚀"
            }
            
            // Update streak with dynamic calculation
            tvStreak?.text = when {
                currentStreak >= 7 -> "$currentStreak day streak 🔥"
                currentStreak >= 3 -> "$currentStreak day streak ⭐"
                currentStreak > 0 -> "$currentStreak day streak 💪"
                else -> "Start your streak! 🎯"
            }
            
            // Add visual feedback based on completion
            val progressCard = view.findViewById<androidx.cardview.widget.CardView>(R.id.progress_card)
            progressCard?.let { card ->
                when {
                    completedToday == totalHabits -> {
                        card.setCardBackgroundColor(resources.getColor(R.color.colorPrimary, null))
                        // Add celebration animation
                        animateCardSuccess(card)
                    }
                    progressPercentage >= 80 -> {
                        card.setCardBackgroundColor(resources.getColor(R.color.colorPrimary, null))
                    }
                    progressPercentage >= 60 -> {
                        card.setCardBackgroundColor(resources.getColor(R.color.orange, null))
                    }
                    else -> {
                        card.setCardBackgroundColor(resources.getColor(R.color.colorPrimary, null))
                    }
                }
            }
            
            android.util.Log.d("DashboardFragment", "Progress stats updated: $completedToday/$totalHabits daily, $weeklyCompletions/$weeklyTotal weekly, streak: $currentStreak")
            
        } catch (e: Exception) {
            android.util.Log.e("DashboardFragment", "Error updating progress stats", e)
        }
    }
    
    private fun animateCardSuccess(card: androidx.cardview.widget.CardView) {
        try {
            // Scale animation for celebration
            card.animate()
                .scaleX(1.05f)
                .scaleY(1.05f)
                .setDuration(200)
                .withEndAction {
                    card.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(200)
                        .start()
                }
                .start()
        } catch (e: Exception) {
            android.util.Log.e("DashboardFragment", "Error animating card", e)
        }
    }

    // Test method to debug checkbox issues
    private fun testCheckboxFunctionality(view: View) {
        try {
            android.util.Log.d("DashboardFragment", "Testing checkbox functionality...")
            val recyclerView = view.findViewById<RecyclerView>(R.id.habits_recycler_view)
            
            if (recyclerView != null && recyclerView.adapter != null) {
                android.util.Log.d("DashboardFragment", "RecyclerView found with adapter")
                
                // Try to find the first checkbox
                val firstViewHolder = recyclerView.findViewHolderForAdapterPosition(0)
                if (firstViewHolder != null) {
                    val checkbox = firstViewHolder.itemView.findViewById<android.widget.CheckBox>(R.id.cb_habit_completed)
                    if (checkbox != null) {
                        android.util.Log.d("DashboardFragment", "Checkbox found - Clickable: ${checkbox.isClickable}, Enabled: ${checkbox.isEnabled}")
                        
                        // Test clicking the checkbox programmatically
                        checkbox.performClick()
                        android.util.Log.d("DashboardFragment", "Checkbox clicked programmatically")
                        
                        // Show toast
                    } else {
                        android.util.Log.e("DashboardFragment", "Checkbox not found in first item")
                    }
                } else {
                    android.util.Log.e("DashboardFragment", "No ViewHolder found for first item")
                }
            } else {
                android.util.Log.e("DashboardFragment", "RecyclerView or adapter not found")
            }
        } catch (e: Exception) {
            android.util.Log.e("DashboardFragment", "Error testing checkbox functionality", e)
        }
    }

    private fun updateReminderTime(view: View) {
        try {
            val reminderHour = sharedPreferences.getInt(KEY_REMINDER_HOUR, 8)
            val reminderMinute = sharedPreferences.getInt(KEY_REMINDER_MINUTE, 0)
            val isReminderEnabled = sharedPreferences.getBoolean(KEY_REMINDER_ENABLED, false)
            
            val timeString = String.format("%02d:%02d", reminderHour, reminderMinute)
            
            // Find the reminder time TextView in the dashboard
            val reminderTimeText = view.findViewById<TextView>(R.id.tv_reminder_time)
            if (reminderTimeText != null) {
                reminderTimeText.text = timeString
                android.util.Log.d("DashboardFragment", "Reminder time updated to: $timeString")
            } else {
                android.util.Log.w("DashboardFragment", "Reminder time TextView not found")
            }
            
            // Update reminder card visibility or styling based on enabled state
            val reminderCard = view.findViewById<androidx.cardview.widget.CardView>(R.id.reminder_card)
            if (reminderCard != null) {
                if (isReminderEnabled) {
                    reminderCard.alpha = 1.0f
                    android.util.Log.d("DashboardFragment", "Reminder enabled - card fully visible")
                } else {
                    reminderCard.alpha = 0.6f
                    android.util.Log.d("DashboardFragment", "Reminder disabled - card dimmed")
                }
            }
            
        } catch (e: Exception) {
            android.util.Log.e("DashboardFragment", "Error updating reminder time", e)
        }
    }

    private fun showStreakDetailsDialog() {
        try {
            android.util.Log.d("DashboardFragment", "Showing streak details dialog")
            
            val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_streak_details, null)
            
            val tvCurrentStreak = dialogView.findViewById<TextView>(R.id.tv_current_streak)
            val tvLongestStreak = dialogView.findViewById<TextView>(R.id.tv_longest_streak)
            val tvTotalDays = dialogView.findViewById<TextView>(R.id.tv_total_days)
            val tvStreakStartDate = dialogView.findViewById<TextView>(R.id.tv_streak_start_date)
            val btnClose = dialogView.findViewById<Button>(R.id.btn_close_streak)
            
            // Calculate streak data
            val currentStreak = calculateCurrentStreak()
            val longestStreak = calculateLongestStreak()
            val totalDays = calculateTotalDays()
            val streakStartDate = calculateStreakStartDate()
            
            // Set values
            tvCurrentStreak.text = "$currentStreak days"
            tvLongestStreak.text = "$longestStreak days"
            tvTotalDays.text = "$totalDays days"
            tvStreakStartDate.text = streakStartDate
            
            val dialog = AlertDialog.Builder(requireContext())
                .setTitle("Streak Details")
                .setView(dialogView)
                .create()
            
            btnClose.setOnClickListener {
                dialog.dismiss()
            }
            
            dialog.show()
            
        } catch (e: Exception) {
            android.util.Log.e("DashboardFragment", "Error showing streak details dialog", e)
        }
    }

    private fun calculateCurrentStreak(): Int {
        // Calculate current streak based on habit completions
        val today = LocalDate.now()
        var streak = 0
        
        for (i in 0..6) {
            val checkDate = today.minusDays(i.toLong())
            val hasCompletedHabits = habitCompletions.any { 
                it.date == checkDate 
            }
            
            if (hasCompletedHabits) {
                streak++
            } else {
                break
            }
        }
        
        return streak
    }

    private fun calculateLongestStreak(): Int {
        // For now, return a sample longest streak
        // In a real app, this would be calculated from historical data
        return 15
    }

    private fun calculateTotalDays(): Int {
        // Calculate total days with habit completions
        val uniqueDates = habitCompletions.map { 
            it.date 
        }.distinct()
        
        return uniqueDates.size
    }

    private fun calculateStreakStartDate(): String {
        val currentStreak = calculateCurrentStreak()
        val startDate = LocalDate.now().minusDays((currentStreak - 1).toLong())
        return startDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
    }
}