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
import com.example.nuvio.adapters.MoodEntriesAdapter
import com.example.nuvio.data.MoodEntry
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

class MoodJournalFragment : Fragment() {

    private lateinit var moodEntriesAdapter: MoodEntriesAdapter
    private val moodEntries = mutableListOf<MoodEntry>()
    private var selectedMood = "Happy"
    private var selectedEmoji = "😊"
    private lateinit var sharedPreferences: SharedPreferences

    companion object {
        private const val PREFS_NAME = "mood_journal_prefs"
        private const val KEY_MOOD_ENTRIES = "mood_entries"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        android.util.Log.d("MoodJournalFragment", "onCreateView called")
        return inflater.inflate(R.layout.fragment_mood_journal, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize SharedPreferences
        sharedPreferences = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        
        setupUI(view)
        loadRealData() // Load real data instead of sample data
        setupRecyclerView(view)
    }

    private fun setupUI(view: View) {
        try {
            android.util.Log.d("MoodJournalFragment", "Setting up UI...")
            
            val btnBack = view.findViewById<ImageButton>(R.id.btn_back)
            val btnCalendar = view.findViewById<ImageButton>(R.id.btn_calendar)
            val btnStats = view.findViewById<ImageButton>(R.id.btn_stats)
            val etNote = view.findViewById<EditText>(R.id.et_mood_note)
            val btnSave = view.findViewById<Button>(R.id.btn_save_mood)

            android.util.Log.d("MoodJournalFragment", "Views found: back=${btnBack != null}, calendar=${btnCalendar != null}, stats=${btnStats != null}, note=${etNote != null}, save=${btnSave != null}")

            btnBack?.setOnClickListener {
                findNavController().navigateUp()
            }

        btnCalendar?.setOnClickListener {
            android.util.Log.d("MoodJournalFragment", "Navigating to Calendar...")
            try {
                findNavController().navigate(R.id.action_moodJournalFragment_to_calendarFragment)
                android.util.Log.d("MoodJournalFragment", "Navigation to calendar successful")
            } catch (e: Exception) {
                android.util.Log.e("MoodJournalFragment", "Navigation to calendar failed", e)
                android.widget.Toast.makeText(requireContext(), "Navigation failed: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
            }
        }

        btnStats?.setOnClickListener {
            findNavController().navigate(R.id.action_moodJournalFragment_to_statsFragment)
        }

        btnSave?.setOnClickListener {
            saveMoodEntry(view)
        }

        setupMoodSelector(view)
        setupActivitySelector(view)
        
        android.util.Log.d("MoodJournalFragment", "UI setup completed successfully")
        
        } catch (e: Exception) {
            android.util.Log.e("MoodJournalFragment", "Error setting up UI", e)
        }
    }

    private fun setupMoodSelector(view: View) {
        val moodButtons = listOf(
            view.findViewById<Button>(R.id.btn_mood_angry),
            view.findViewById<Button>(R.id.btn_mood_sad),
            view.findViewById<Button>(R.id.btn_mood_neutral),
            view.findViewById<Button>(R.id.btn_mood_happy),
            view.findViewById<Button>(R.id.btn_mood_excited)
        )

        val moods = listOf("Angry", "Sad", "Neutral", "Happy", "Excited")
        val emojis = listOf("😠", "😢", "😐", "😊", "🤩")

        moodButtons.forEachIndexed { index, button ->
            button.text = emojis[index]
            button.setOnClickListener {
                selectedMood = moods[index]
                selectedEmoji = emojis[index]
                updateMoodSelection(moodButtons, index)
            }
        }

        // Set default selection
        updateMoodSelection(moodButtons, 3) // Happy
    }

    private fun updateMoodSelection(buttons: List<Button>, selectedIndex: Int) {
        buttons.forEachIndexed { index, button ->
            button.isSelected = index == selectedIndex
            button.setBackgroundResource(
                if (index == selectedIndex) R.drawable.mood_selector_selected
                else R.drawable.mood_selector
            )
        }
    }

    private fun setupActivitySelector(view: View) {
        val activityButtons = listOf(
            view.findViewById<Button>(R.id.btn_activity_exercise),
            view.findViewById<Button>(R.id.btn_activity_work),
            view.findViewById<Button>(R.id.btn_activity_social),
            view.findViewById<Button>(R.id.btn_activity_rest),
            view.findViewById<Button>(R.id.btn_activity_hobby),
            view.findViewById<Button>(R.id.btn_activity_meal)
        )

        val activities = listOf("Exercise", "Work", "Social", "Rest", "Hobby", "Meal")
        val icons = listOf("🏃", "💼", "👥", "😴", "🎨", "🍽️")

        activityButtons.forEachIndexed { index, button ->
            button.text = icons[index]
            button.setOnClickListener {
                button.isSelected = !button.isSelected
                button.setBackgroundResource(
                    if (button.isSelected) R.drawable.mood_selector_selected
                    else R.drawable.mood_selector
                )
            }
        }
    }

    private fun setupRecyclerView(view: View) {
        try {
            android.util.Log.d("MoodJournalFragment", "Setting up RecyclerView...")
            val recyclerView = view.findViewById<RecyclerView>(R.id.mood_entries_recycler_view)
            
            if (recyclerView == null) {
                android.util.Log.e("MoodJournalFragment", "RecyclerView not found!")
                return
            }
            
            moodEntriesAdapter = MoodEntriesAdapter(
                moodEntries = moodEntries,
                onMoodClick = { moodEntry ->
                    android.util.Log.d("MoodJournalFragment", "Mood entry clicked: ${moodEntry.mood}")
                }
            )
            
            recyclerView.layoutManager = LinearLayoutManager(requireContext())
            recyclerView.adapter = moodEntriesAdapter
            
            android.util.Log.d("MoodJournalFragment", "RecyclerView setup completed")
        } catch (e: Exception) {
            android.util.Log.e("MoodJournalFragment", "Error setting up RecyclerView", e)
        }
    }

    private fun loadRealData() {
        try {
            android.util.Log.d("MoodJournalFragment", "Loading real mood data...")
            moodEntries.clear()
            
            val moodDataJson = sharedPreferences.getString(KEY_MOOD_ENTRIES, null)
            if (moodDataJson != null) {
                val type = object : TypeToken<List<MoodEntry>>() {}.type
                val loadedMoods = Gson().fromJson<List<MoodEntry>>(moodDataJson, type)
                moodEntries.addAll(loadedMoods)
                android.util.Log.d("MoodJournalFragment", "Loaded ${moodEntries.size} real mood entries")
            } else {
                android.util.Log.d("MoodJournalFragment", "No saved mood data found")
            }
            
            // Sort by date (newest first)
            moodEntries.sortByDescending { it.date }
            
            if (::moodEntriesAdapter.isInitialized) {
                moodEntriesAdapter.notifyDataSetChanged()
            }
            
        } catch (e: Exception) {
            android.util.Log.e("MoodJournalFragment", "Error loading real mood data", e)
        }
    }
    
    private fun saveMoodData() {
        try {
            val moodDataJson = Gson().toJson(moodEntries)
            sharedPreferences.edit()
                .putString(KEY_MOOD_ENTRIES, moodDataJson)
                .apply()
            android.util.Log.d("MoodJournalFragment", "Mood data saved successfully")
        } catch (e: Exception) {
            android.util.Log.e("MoodJournalFragment", "Error saving mood data", e)
        }
    }

    private fun saveMoodEntry(view: View) {
        try {
            android.util.Log.d("MoodJournalFragment", "Saving mood entry...")
            
            val etNote = view.findViewById<EditText>(R.id.et_mood_note)
            val note = etNote?.text?.toString() ?: ""
            
            android.util.Log.d("MoodJournalFragment", "Note: $note, Selected mood: $selectedMood, Selected emoji: $selectedEmoji")
            
            val selectedActivities = mutableListOf<String>()
            val activityButtons = listOf(
                view.findViewById<Button>(R.id.btn_activity_exercise),
                view.findViewById<Button>(R.id.btn_activity_work),
                view.findViewById<Button>(R.id.btn_activity_social),
                view.findViewById<Button>(R.id.btn_activity_rest),
                view.findViewById<Button>(R.id.btn_activity_hobby),
                view.findViewById<Button>(R.id.btn_activity_meal)
            )
            
            val activities = listOf("Exercise", "Work", "Social", "Rest", "Hobby", "Meal")
            activityButtons.forEachIndexed { index, button ->
                if (button.isSelected) {
                    selectedActivities.add(activities[index])
                }
            }

            // Calculate energy level based on mood
            val energyLevel = when (selectedMood) {
                "Angry" -> 3
                "Sad" -> 2
                "Neutral" -> 5
                "Happy" -> 8
                "Excited" -> 9
                else -> 5
            }

            // Calculate stress level based on mood
            val stressLevel = when (selectedMood) {
                "Angry" -> 8
                "Sad" -> 7
                "Neutral" -> 5
                "Happy" -> 2
                "Excited" -> 1
                else -> 5
            }

            val today = LocalDate.now()
            val now = LocalDateTime.now()
            
            val newMoodEntry = MoodEntry(
                id = UUID.randomUUID().toString(),
                emoji = selectedEmoji,
                mood = selectedMood,
                note = note,
                date = today,
                time = now,
                activities = selectedActivities,
                energy = energyLevel,
                stress = stressLevel
            )

            // Add to the beginning of the list (newest first)
            moodEntries.add(0, newMoodEntry)
            
            // Save to SharedPreferences
            saveMoodData()
            
            // Update adapter
            moodEntriesAdapter.notifyItemInserted(0)
            
            // Clear form
            etNote?.text?.clear()
            activityButtons.forEach { it.isSelected = false }
            
            // Reset mood selection to default
            selectedMood = "Happy"
            selectedEmoji = "😊"
            updateMoodSelection(getMoodButtons(view), 3)
            
            android.util.Log.d("MoodJournalFragment", "Mood entry saved successfully!")
            
        } catch (e: Exception) {
            android.util.Log.e("MoodJournalFragment", "Error saving mood entry", e)
            android.widget.Toast.makeText(requireContext(), "Error saving mood entry: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }
    
    private fun getMoodButtons(view: View): List<Button> {
        return listOf(
            view.findViewById<Button>(R.id.btn_mood_angry),
            view.findViewById<Button>(R.id.btn_mood_sad),
            view.findViewById<Button>(R.id.btn_mood_neutral),
            view.findViewById<Button>(R.id.btn_mood_happy),
            view.findViewById<Button>(R.id.btn_mood_excited)
        )
    }
}
