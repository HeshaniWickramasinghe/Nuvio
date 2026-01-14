package com.example.nuvio.fragments

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.nuvio.R
import com.example.nuvio.data.Habit
import com.example.nuvio.data.HabitCompletion
import com.example.nuvio.data.MoodEntry
import com.example.nuvio.data.DataManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.*

class CalendarFragment : Fragment() {

    private lateinit var calendarGrid: LinearLayout
    private lateinit var tvMonthYear: TextView
    private lateinit var btnPrevMonth: ImageButton
    private lateinit var btnNextMonth: ImageButton
    private lateinit var btnToday: Button
    private lateinit var btnViewMode: Button
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var dataManager: DataManager
    
    private var currentDate = LocalDate.now()
    private val habits = mutableListOf<Habit>()
    private val habitCompletions = mutableListOf<HabitCompletion>()
    private val moodEntries = mutableListOf<MoodEntry>()
    
    private var isMoodView = false

    companion object {
        private const val PREFS_NAME = "mood_journal_prefs" // Use same prefs as MoodJournalFragment
        private const val KEY_MOOD_ENTRIES = "mood_entries" // Use same key as MoodJournalFragment
        private const val KEY_HABITS = "habits"
        private const val KEY_HABIT_COMPLETIONS = "habit_completions" // Use same key as DashboardFragment
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_calendar, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize SharedPreferences and DataManager
        sharedPreferences = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        dataManager = DataManager.getInstance(requireContext())
        
        // Register as data change listener
        dataManager.addListener(object : DataManager.DataChangeListener {
            override fun onHabitCompletionsChanged() {
                // Refresh calendar when habit completions change
                loadRealData()
                generateCalendar()
            }
            
            override fun onHabitsChanged() {
                // Refresh calendar when habits change
                loadRealData()
                generateCalendar()
            }
        })
        
        setupUI(view)
        loadRealData() // Load real data instead of sample data
        generateCalendar()
    }
    
    override fun onResume() {
        super.onResume()
        // Refresh data when returning to calendar to show latest mood entries and habit completions
        try {
            android.util.Log.d("CalendarFragment", "onResume - refreshing calendar data")
            loadRealData()
            generateCalendar()
        } catch (e: Exception) {
            android.util.Log.e("CalendarFragment", "Error refreshing calendar data", e)
        }
    }

    private fun setupUI(view: View) {
        try {
            android.util.Log.d("CalendarFragment", "Setting up UI")
            
            calendarGrid = view.findViewById(R.id.calendar_grid)
            tvMonthYear = view.findViewById(R.id.tv_month_year)
            btnPrevMonth = view.findViewById(R.id.btn_prev_month)
            btnNextMonth = view.findViewById(R.id.btn_next_month)
            btnToday = view.findViewById(R.id.btn_today)
            btnViewMode = view.findViewById(R.id.btn_view_mode)
            
            val btnBack = view.findViewById<ImageButton>(R.id.btn_back)
            
            btnBack?.setOnClickListener {
                findNavController().navigateUp()
            }
            
            btnPrevMonth.setOnClickListener {
                currentDate = currentDate.minusMonths(1)
                updateMonthYear()
                generateCalendar()
            }
            
            btnNextMonth.setOnClickListener {
                currentDate = currentDate.plusMonths(1)
                updateMonthYear()
                generateCalendar()
            }
            
            btnToday.setOnClickListener {
                currentDate = LocalDate.now()
                updateMonthYear()
                generateCalendar()
            }
            
            btnViewMode.setOnClickListener {
                isMoodView = !isMoodView
                btnViewMode.text = if (isMoodView) "Habit View" else "Mood View"
                generateCalendar()
            }
            
            updateMonthYear()
            
        } catch (e: Exception) {
            android.util.Log.e("CalendarFragment", "Error setting up UI", e)
        }
    }

    private fun updateMonthYear() {
        val formatter = DateTimeFormatter.ofPattern("MMMM yyyy")
        tvMonthYear.text = currentDate.format(formatter)
    }

    private fun generateCalendar() {
        try {
            android.util.Log.d("CalendarFragment", "Generating calendar for ${currentDate.format(DateTimeFormatter.ofPattern("MMMM yyyy"))}")
            
            calendarGrid.removeAllViews()
            
            // Add day headers
            addDayHeaders()
            
            // Get first day of month and calculate starting position
            val firstDayOfMonth = currentDate.withDayOfMonth(1)
            val firstDayOfWeek = firstDayOfMonth.dayOfWeek.value % 7 // Convert to 0-6 (Sunday = 0)
            
            // Add empty cells for days before the first day of the month
            for (i in 0 until firstDayOfWeek) {
                addEmptyDayCell()
            }
            
            // Add days of the month
            val daysInMonth = currentDate.lengthOfMonth()
            for (day in 1..daysInMonth) {
                val dayDate = currentDate.withDayOfMonth(day)
                addDayCell(dayDate)
            }
            
        } catch (e: Exception) {
            android.util.Log.e("CalendarFragment", "Error generating calendar", e)
        }
    }

    private fun addDayHeaders() {
        val dayHeaders = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        val headerRow = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 16
            }
        }
        
        for (dayHeader in dayHeaders) {
            val headerText = TextView(requireContext()).apply {
                text = dayHeader
                textSize = 12f
                setTextColor(resources.getColor(R.color.text_secondary, null))
                gravity = android.view.Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            headerRow.addView(headerText)
        }
        
        calendarGrid.addView(headerRow)
    }

    private fun addEmptyDayCell() {
        val emptyView = View(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(0, 120, 1f).apply {
                setMargins(2, 2, 2, 2)
            }
        }
        
        val currentRow = getCurrentRow()
        currentRow.addView(emptyView)
    }

    private fun addDayCell(dayDate: LocalDate) {
        val dayView = createDayView(dayDate)
        
        val currentRow = getCurrentRow()
        currentRow.addView(dayView)
    }

    private fun getCurrentRow(): LinearLayout {
        val childCount = calendarGrid.childCount
        val lastChild = if (childCount > 0) calendarGrid.getChildAt(childCount - 1) else null
        
        if (lastChild is LinearLayout && lastChild.childCount < 7) {
            return lastChild
        }
        
        val newRow = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        
        calendarGrid.addView(newRow)
        return newRow
    }

    private fun createDayView(dayDate: LocalDate): View {
        val dayView = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, 120, 1f).apply {
                setMargins(2, 2, 2, 2)
            }
            setPadding(8, 8, 8, 8)
            background = resources.getDrawable(R.drawable.day_cell_background, null)
        }
        
        val dayText = TextView(requireContext()).apply {
            text = dayDate.dayOfMonth.toString()
            textSize = 16f
            setTextColor(resources.getColor(R.color.text_primary, null))
            gravity = android.view.Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        
        val indicatorView = View(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(24, 4).apply {
                topMargin = 4
            }
            background = getDayIndicatorColor(dayDate)
        }
        
        dayView.addView(dayText)
        dayView.addView(indicatorView)
        
        dayView.setOnClickListener {
            showDayDetailsDialog(dayDate)
        }
        
        return dayView
    }

    private fun getDayIndicatorColor(dayDate: LocalDate): android.graphics.drawable.Drawable {
        val completionRate = calculateDayCompletionRate(dayDate)
        
        return when {
            completionRate >= 0.8 -> resources.getDrawable(R.drawable.indicator_green, null)
            completionRate >= 0.5 -> resources.getDrawable(R.drawable.indicator_orange, null)
            completionRate > 0.0 -> resources.getDrawable(R.drawable.indicator_yellow, null)
            else -> resources.getDrawable(R.drawable.indicator_grey, null)
        }
    }

    private fun calculateDayCompletionRate(dayDate: LocalDate): Double {
        val dayHabits = habits.filter { it.isActive }
        val completedHabits = habitCompletions.filter { 
            it.date == dayDate && it.isCompleted 
        }
        
        return if (dayHabits.isNotEmpty()) {
            completedHabits.size.toDouble() / dayHabits.size.toDouble()
        } else {
            0.0
        }
    }

    private fun showDayDetailsDialog(dayDate: LocalDate) {
        try {
            android.util.Log.d("CalendarFragment", "Showing day details for $dayDate")
            
            val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_day_details, null)
            
            val tvDate = dialogView.findViewById<TextView>(R.id.tv_dialog_date)
            val tvMood = dialogView.findViewById<TextView>(R.id.tv_dialog_mood)
            val tvMoodNote = dialogView.findViewById<TextView>(R.id.tv_dialog_mood_note)
            val llHabits = dialogView.findViewById<LinearLayout>(R.id.ll_dialog_habits)
            val btnOk = dialogView.findViewById<Button>(R.id.btn_dialog_ok)
            
            // Set date
            val formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy")
            tvDate.text = dayDate.format(formatter)
            
            // Set mood
            val moodEntry = moodEntries.find { it.date == dayDate }
            if (moodEntry != null) {
                tvMood.text = "Mood: ${moodEntry.emoji} ${moodEntry.mood}"
                tvMoodNote.text = "Note: ${moodEntry.note}"
            } else {
                tvMood.text = "Mood: No entry"
                tvMoodNote.text = "Note: No mood recorded"
            }
            
            // Add habits
            llHabits.removeAllViews()
            val dayHabits = habits.filter { it.isActive }
            val dayCompletions = habitCompletions.filter { it.date == dayDate }
            
            if (dayHabits.isEmpty()) {
                val noHabitsText = TextView(requireContext()).apply {
                    text = "No habits set up yet"
                    textSize = 14f
                    setTextColor(resources.getColor(R.color.text_secondary, null))
                    gravity = android.view.Gravity.CENTER
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        topMargin = 16
                        bottomMargin = 16
                    }
                }
                llHabits.addView(noHabitsText)
            } else {
                val completedCount = dayCompletions.count { it.isCompleted }
                val totalCount = dayHabits.size
                
                // Add summary text
                val summaryText = TextView(requireContext()).apply {
                    text = "Habits: $completedCount/$totalCount completed"
                    textSize = 14f
                    setTextColor(resources.getColor(R.color.text_primary, null))
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        bottomMargin = 12
                    }
                }
                llHabits.addView(summaryText)
                
                // Add individual habits
                for (habit in dayHabits) {
                    val habitView = createHabitView(habit, dayCompletions)
                    llHabits.addView(habitView)
                }
            }
            
            val dialog = AlertDialog.Builder(requireContext())
                .setTitle("Day Details")
                .setView(dialogView)
                .create()
            
            btnOk.setOnClickListener {
                dialog.dismiss()
            }
            
            dialog.show()
            
        } catch (e: Exception) {
            android.util.Log.e("CalendarFragment", "Error showing day details dialog", e)
        }
    }

    private fun createHabitView(habit: Habit, dayCompletions: List<HabitCompletion>): View {
        val habitView = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 8
            }
            setPadding(8, 8, 8, 8)
            background = resources.getDrawable(R.drawable.habit_item_background, null)
        }
        
        val completion = dayCompletions.find { it.habitId == habit.id }
        val isCompleted = completion?.isCompleted ?: false
        
        val statusIcon = ImageView(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(32, 32).apply {
                marginEnd = 16
            }
            setImageResource(if (isCompleted) R.drawable.ic_check else R.drawable.ic_close)
            setColorFilter(resources.getColor(
                if (isCompleted) R.color.colorPrimary else R.color.colorAccent, null
            ))
        }
        
        val habitIcon = TextView(requireContext()).apply {
            text = habit.emoji
            textSize = 24f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginEnd = 16
            }
        }
        
        val habitInfoLayout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        
        val habitName = TextView(requireContext()).apply {
            text = habit.name
            textSize = 16f
            setTextColor(resources.getColor(R.color.text_primary, null))
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        
        val habitDetails = TextView(requireContext()).apply {
            text = if (isCompleted) {
                val completedCount = completion?.completedCount ?: 0
                "Completed: $completedCount/${habit.targetCount} ${habit.unit}"
            } else {
                "Target: ${habit.targetCount} ${habit.unit}"
            }
            textSize = 12f
            setTextColor(resources.getColor(R.color.text_secondary, null))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 2
            }
        }
        
        habitInfoLayout.addView(habitName)
        habitInfoLayout.addView(habitDetails)
        
        habitView.addView(statusIcon)
        habitView.addView(habitIcon)
        habitView.addView(habitInfoLayout)
        
        return habitView
    }

    private fun loadRealData() {
        try {
            android.util.Log.d("CalendarFragment", "Loading real data...")
            
            // Load mood entries from SharedPreferences
            val moodDataJson = sharedPreferences.getString(KEY_MOOD_ENTRIES, null)
            if (moodDataJson != null) {
                val type = object : TypeToken<List<MoodEntry>>() {}.type
                val loadedMoods = Gson().fromJson<List<MoodEntry>>(moodDataJson, type)
                moodEntries.clear()
                moodEntries.addAll(loadedMoods)
                android.util.Log.d("CalendarFragment", "Loaded ${moodEntries.size} real mood entries")
                
                // Log each mood entry for debugging
                moodEntries.forEach { mood ->
                    android.util.Log.d("CalendarFragment", "Mood entry: ${mood.date} - ${mood.emoji} ${mood.mood} (${mood.energy})")
                }
            } else {
                android.util.Log.d("CalendarFragment", "No saved mood data found")
            }
            
            // Load habits from DataManager
            val loadedHabits = dataManager.loadHabits()
            habits.clear()
            habits.addAll(loadedHabits)
            android.util.Log.d("CalendarFragment", "Loaded ${habits.size} habits from DataManager")
            
            // Load habit completions from DataManager
            val loadedCompletions = dataManager.loadHabitCompletions()
            habitCompletions.clear()
            habitCompletions.addAll(loadedCompletions)
            android.util.Log.d("CalendarFragment", "Loaded ${habitCompletions.size} habit completions from DataManager")
            
            android.util.Log.d("CalendarFragment", "Real data loaded successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("CalendarFragment", "Error loading real data", e)
        }
    }
}