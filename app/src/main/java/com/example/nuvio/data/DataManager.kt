package com.example.nuvio.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * DataManager handles synchronization of habit completions across fragments
 * Uses SharedPreferences with change listeners to notify fragments of data updates
 */
class DataManager private constructor(context: Context) {
    
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val listeners = mutableSetOf<DataChangeListener>()
    
    companion object {
        private const val PREFS_NAME = "nuvio_data_sync"
        private const val KEY_HABITS = "habits"
        private const val KEY_HABIT_COMPLETIONS = "habit_completions"
        private const val KEY_DATA_VERSION = "data_version"
        
        @Volatile
        private var INSTANCE: DataManager? = null
        
        fun getInstance(context: Context): DataManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: DataManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    interface DataChangeListener {
        fun onHabitCompletionsChanged()
        fun onHabitsChanged()
    }
    
    fun addListener(listener: DataChangeListener) {
        listeners.add(listener)
    }
    
    fun removeListener(listener: DataChangeListener) {
        listeners.remove(listener)
    }
    
    fun saveHabits(habits: List<Habit>) {
        try {
            val habitsJson = Gson().toJson(habits)
            val editor = sharedPreferences.edit()
            editor.putString(KEY_HABITS, habitsJson)
            editor.putLong(KEY_DATA_VERSION, System.currentTimeMillis())
            editor.apply()
            
            // Notify listeners
            listeners.forEach { it.onHabitsChanged() }
            
            android.util.Log.d("DataManager", "Habits saved: ${habits.size} habits")
        } catch (e: Exception) {
            android.util.Log.e("DataManager", "Error saving habits", e)
        }
    }
    
    fun saveHabitCompletions(completions: List<HabitCompletion>) {
        try {
            val completionsJson = Gson().toJson(completions)
            val editor = sharedPreferences.edit()
            editor.putString(KEY_HABIT_COMPLETIONS, completionsJson)
            editor.putLong(KEY_DATA_VERSION, System.currentTimeMillis())
            editor.apply()
            
            // Notify listeners
            listeners.forEach { it.onHabitCompletionsChanged() }
            
            android.util.Log.d("DataManager", "Habit completions saved: ${completions.size} completions")
        } catch (e: Exception) {
            android.util.Log.e("DataManager", "Error saving habit completions", e)
        }
    }
    
    fun loadHabits(): List<Habit> {
        return try {
            val habitsJson = sharedPreferences.getString(KEY_HABITS, null)
            if (habitsJson != null) {
                val type = object : TypeToken<List<Habit>>() {}.type
                Gson().fromJson<List<Habit>>(habitsJson, type)
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            android.util.Log.e("DataManager", "Error loading habits", e)
            emptyList()
        }
    }
    
    fun loadHabitCompletions(): List<HabitCompletion> {
        return try {
            val completionsJson = sharedPreferences.getString(KEY_HABIT_COMPLETIONS, null)
            if (completionsJson != null) {
                val type = object : TypeToken<List<HabitCompletion>>() {}.type
                Gson().fromJson<List<HabitCompletion>>(completionsJson, type)
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            android.util.Log.e("DataManager", "Error loading habit completions", e)
            emptyList()
        }
    }
    
    fun getDataVersion(): Long {
        return sharedPreferences.getLong(KEY_DATA_VERSION, 0)
    }
    
    fun loadHydrationEntries(): List<HydrationEntry> {
        return try {
            val hydrationJson = sharedPreferences.getString("hydration_entries", null)
            if (hydrationJson != null) {
                val type = object : TypeToken<List<HydrationEntry>>() {}.type
                Gson().fromJson<List<HydrationEntry>>(hydrationJson, type) ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            android.util.Log.e("DataManager", "Error loading hydration entries", e)
            emptyList()
        }
    }
    
    fun saveHydrationEntries(entries: List<HydrationEntry>) {
        try {
            val entriesJson = Gson().toJson(entries)
            val editor = sharedPreferences.edit()
            editor.putString("hydration_entries", entriesJson)
            editor.putLong(KEY_DATA_VERSION, System.currentTimeMillis())
            editor.apply()
            
            android.util.Log.d("DataManager", "Hydration entries saved: ${entries.size} entries")
        } catch (e: Exception) {
            android.util.Log.e("DataManager", "Error saving hydration entries", e)
        }
    }
    
    fun loadMoodEntries(): List<MoodEntry> {
        return try {
            val moodJson = sharedPreferences.getString("mood_entries", null)
            if (moodJson != null) {
                val type = object : TypeToken<List<MoodEntry>>() {}.type
                Gson().fromJson<List<MoodEntry>>(moodJson, type) ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            android.util.Log.e("DataManager", "Error loading mood entries", e)
            emptyList()
        }
    }
    
    fun saveMoodEntries(entries: List<MoodEntry>) {
        try {
            val entriesJson = Gson().toJson(entries)
            val editor = sharedPreferences.edit()
            editor.putString("mood_entries", entriesJson)
            editor.putLong(KEY_DATA_VERSION, System.currentTimeMillis())
            editor.apply()
            
            android.util.Log.d("DataManager", "Mood entries saved: ${entries.size} entries")
        } catch (e: Exception) {
            android.util.Log.e("DataManager", "Error saving mood entries", e)
        }
    }
}
