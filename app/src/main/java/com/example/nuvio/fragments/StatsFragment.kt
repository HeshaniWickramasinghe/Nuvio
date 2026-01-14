package com.example.nuvio.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.nuvio.R
import com.example.nuvio.data.MoodEntry
import com.example.nuvio.data.HabitCompletion
import com.example.nuvio.data.Habit
import com.example.nuvio.data.DataManager
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class StatsFragment : Fragment() {

    private val moodEntries = mutableListOf<MoodEntry>()
    private val habitCompletions = mutableListOf<HabitCompletion>()
    private val habits = mutableListOf<Habit>()
    
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var dataManager: DataManager
    
    companion object {
        private const val PREFS_NAME = "mood_journal_prefs" // Use same prefs as other fragments
        private const val KEY_MOOD_ENTRIES = "mood_entries"
        private const val KEY_HABITS = "habits"
        private const val KEY_HABIT_COMPLETIONS = "habit_completions"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_stats, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize SharedPreferences and DataManager
        sharedPreferences = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        dataManager = DataManager.getInstance(requireContext())
        
        // Register as data change listener
        dataManager.addListener(object : DataManager.DataChangeListener {
            override fun onHabitCompletionsChanged() {
                // Refresh stats when habit completions change
                loadRealData()
                updateStats(requireView())
            }
            
            override fun onHabitsChanged() {
                // Refresh stats when habits change
                loadRealData()
                updateStats(requireView())
            }
        })
        
        setupUI(view)
        loadRealData() // Load real data instead of sample data
        updateStats(view)
    }
    
    override fun onResume() {
        super.onResume()
        // Refresh data when returning to stats to show latest habit completions
        try {
            android.util.Log.d("StatsFragment", "onResume - refreshing stats data")
            loadRealData()
            updateStats(requireView())
        } catch (e: Exception) {
            android.util.Log.e("StatsFragment", "Error refreshing stats data", e)
        }
    }

    private fun setupUI(view: View) {
        val btnBack = view.findViewById<ImageButton>(R.id.btn_back)
        val btnExport = view.findViewById<Button>(R.id.btn_export_stats)
        val btnShare = view.findViewById<Button>(R.id.btn_share_stats)

        btnBack?.setOnClickListener {
            findNavController().navigateUp()
        }

        btnExport?.setOnClickListener {
        }

        btnShare?.setOnClickListener {
        }
    }

    private fun loadRealData() {
        try {
            android.util.Log.d("StatsFragment", "Loading real data...")
            
            // Load mood entries from SharedPreferences
            val moodDataJson = sharedPreferences.getString(KEY_MOOD_ENTRIES, null)
            if (moodDataJson != null) {
                val type = object : TypeToken<List<MoodEntry>>() {}.type
                val loadedMoods = Gson().fromJson<List<MoodEntry>>(moodDataJson, type)
                moodEntries.clear()
                moodEntries.addAll(loadedMoods)
                android.util.Log.d("StatsFragment", "Loaded ${moodEntries.size} real mood entries")
            } else {
                android.util.Log.d("StatsFragment", "No saved mood data found")
            }
            
            // Load habits from DataManager
            val loadedHabits = dataManager.loadHabits()
            habits.clear()
            habits.addAll(loadedHabits)
            android.util.Log.d("StatsFragment", "Loaded ${habits.size} habits from DataManager")
            
            // Load habit completions from DataManager
            val loadedCompletions = dataManager.loadHabitCompletions()
            habitCompletions.clear()
            habitCompletions.addAll(loadedCompletions)
            android.util.Log.d("StatsFragment", "Loaded ${habitCompletions.size} habit completions from DataManager")
            
            android.util.Log.d("StatsFragment", "Real data loaded successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("StatsFragment", "Error loading real data", e)
        }
    }

    private fun updateStats(view: View) {
        // Update mood statistics
        val tvMoodStats = view.findViewById<TextView>(R.id.tv_mood_stats)
        val tvMoodTrend = view.findViewById<TextView>(R.id.tv_mood_trend)
        
        val happyDays = moodEntries.count { it.mood in listOf("Happy", "Excited") }
        val totalDays = moodEntries.size
        val moodPercentage = if (totalDays > 0) (happyDays * 100) / totalDays else 0
        
        tvMoodStats?.text = "$happyDays/$totalDays days positive"
        tvMoodTrend?.text = "${moodPercentage}% positive mood"

        // Update habit statistics
        val tvHabitStats = view.findViewById<TextView>(R.id.tv_habit_stats)
        val tvHabitStreak = view.findViewById<TextView>(R.id.tv_habit_streak)
        
        val today = LocalDate.now()
        val completedToday = habitCompletions.count { 
            it.date == today && it.isCompleted 
        }
        val totalHabits = habits.size
        val habitPercentage = if (totalHabits > 0) (completedToday * 100) / totalHabits else 0
        
        tvHabitStats?.text = "$completedToday/$totalHabits habits completed"
        tvHabitStreak?.text = "7 day streak"

        // Update weekly progress
        updateWeeklyProgress(view)
        
        // Update mood chart data
        updateMoodChart(view)
    }

    private fun updateWeeklyProgress(view: View) {
        val tvWeeklyProgress = view.findViewById<TextView>(R.id.tv_weekly_progress)
        val progressBar = view.findViewById<ProgressBar>(R.id.progress_bar_weekly)
        
        val today = LocalDate.now()
        var totalCompletions = 0
        var totalPossible = 0
        
        for (i in 6 downTo 0) {
            val date = today.minusDays(i.toLong())
            val dayCompletions = habitCompletions.filter { it.date == date }
            totalCompletions += dayCompletions.count { it.isCompleted }
            totalPossible += habits.size
        }
        
        val weeklyPercentage = if (totalPossible > 0) (totalCompletions * 100) / totalPossible else 0
        
        tvWeeklyProgress?.text = "$totalCompletions/$totalPossible habits completed this week"
        progressBar?.progress = weeklyPercentage
    }

    private fun updateMoodChart(view: View) {
        val tvChartData = view.findViewById<TextView>(R.id.tv_chart_data)
        
        val moodCounts = moodEntries.groupBy { it.mood }
            .mapValues { it.value.size }
        
        val chartText = buildString {
            appendLine("Mood Distribution (Last 7 Days):")
            moodCounts.forEach { (mood, count) ->
                val emoji = when (mood) {
                    "Happy" -> "😊"
                    "Excited" -> "🤩"
                    "Neutral" -> "😐"
                    "Sad" -> "😢"
                    "Angry" -> "😠"
                    else -> "😐"
                }
                appendLine("$emoji $mood: $count days")
            }
        }
        
        tvChartData?.text = chartText
    }
}
