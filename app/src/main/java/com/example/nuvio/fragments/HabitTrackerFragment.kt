package com.example.nuvio.fragments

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
import java.time.LocalDate

class HabitTrackerFragment : Fragment() {

    private lateinit var habitsAdapter: HabitsAdapter
    private val habits = mutableListOf<Habit>()
    private val habitCompletions = mutableListOf<HabitCompletion>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_habit_tracker, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupUI(view)
        loadSampleData()
        setupRecyclerView(view)
    }

    private fun setupUI(view: View) {
        val btnBack = view.findViewById<ImageButton>(R.id.btn_back)
        val btnAddHabit = view.findViewById<Button>(R.id.btn_add_habit)
        val btnEditHabit = view.findViewById<Button>(R.id.btn_edit_habit)
        val btnDeleteHabit = view.findViewById<Button>(R.id.btn_delete_habit)

        btnBack?.setOnClickListener {
            findNavController().navigateUp()
        }

        btnAddHabit?.setOnClickListener {
            showAddHabitDialog()
        }

        btnEditHabit?.setOnClickListener {
            showEditHabitDialog()
        }

        btnDeleteHabit?.setOnClickListener {
            showDeleteHabitDialog()
        }
    }

    private fun setupRecyclerView(view: View) {
        val recyclerView = view.findViewById<RecyclerView>(R.id.habits_recycler_view)
        habitsAdapter = HabitsAdapter(
            habits = habits,
            habitCompletions = habitCompletions,
            onHabitClick = { habit ->
                showHabitDetails(habit)
            },
            onHabitComplete = { habit ->
                toggleHabitCompletion(habit)
            }
        )
        
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = habitsAdapter
    }

    private fun loadSampleData() {
        habits.clear()
        habits.addAll(listOf(
            Habit("1", "Drink Water", "Stay hydrated throughout the day", "💧", 8, "glasses", "#2196F3"),
            Habit("2", "Meditation", "Daily mindfulness practice", "🧘", 1, "session", "#9C27B0"),
            Habit("3", "Exercise", "Physical activity for health", "🏃", 30, "minutes", "#FF9800"),
            Habit("4", "Read", "Expand knowledge daily", "📚", 20, "minutes", "#4CAF50"),
            Habit("5", "Sleep", "Get adequate rest", "😴", 8, "hours", "#607D8B"),
            Habit("6", "Journal", "Reflect on the day", "📝", 1, "entry", "#795548"),
            Habit("7", "Walk", "Take a daily walk", "🚶", 30, "minutes", "#8BC34A"),
            Habit("8", "Learn", "Learn something new", "🎓", 15, "minutes", "#E91E63")
        ))

        // Load today's completions
        val today = LocalDate.now()
        habitCompletions.clear()
        habits.forEach { habit ->
            habitCompletions.add(
                HabitCompletion(
                    habitId = habit.id,
                    date = today,
                    completedCount = if (habit.id in listOf("1", "2", "3")) habit.targetCount else 0,
                    isCompleted = habit.id in listOf("1", "2", "3")
                )
            )
        }
    }

    private fun toggleHabitCompletion(habit: Habit) {
        val today = LocalDate.now()
        val completion = habitCompletions.find { 
            it.habitId == habit.id && it.date == today 
        }
        
        if (completion != null) {
            val updatedCompletion = completion.copy(
                completedCount = if (completion.isCompleted) 0 else habit.targetCount,
                isCompleted = !completion.isCompleted
            )
            val index = habitCompletions.indexOf(completion)
            habitCompletions[index] = updatedCompletion
        } else {
            habitCompletions.add(
                HabitCompletion(
                    habitId = habit.id,
                    date = today,
                    completedCount = habit.targetCount,
                    isCompleted = true
                )
            )
        }
        
        habitsAdapter.notifyDataSetChanged()
    }

    private fun showAddHabitDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_habit, null)
        
        val etName = dialogView.findViewById<EditText>(R.id.et_habit_name)
        val etDescription = dialogView.findViewById<EditText>(R.id.et_habit_description)
        val etEmoji = dialogView.findViewById<EditText>(R.id.et_habit_emoji)
        val etTargetCount = dialogView.findViewById<EditText>(R.id.et_habit_target_count)
        val etUnit = dialogView.findViewById<EditText>(R.id.et_habit_unit)
        
        etEmoji.setText("💧")
        etTargetCount.setText("1")
        etUnit.setText("times")
        
        val dialog = android.app.AlertDialog.Builder(requireContext())
            .setTitle("Add New Habit")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val name = etName.text.toString()
                val description = etDescription.text.toString()
                val emoji = etEmoji.text.toString()
                val targetCount = etTargetCount.text.toString().toIntOrNull() ?: 1
                val unit = etUnit.text.toString()
                
                if (name.isNotEmpty()) {
                    val newHabit = Habit(
                        id = System.currentTimeMillis().toString(),
                        name = name,
                        description = description,
                        emoji = emoji,
                        targetCount = targetCount,
                        unit = unit
                    )
                    
                    habits.add(newHabit)
                    habitsAdapter.notifyItemInserted(habits.size - 1)
                }
            }
            .setNegativeButton("Cancel", null)
            .create()
        
        dialog.show()
    }

    private fun showEditHabitDialog() {
        if (habits.isEmpty()) {
            return
        }
        
        val habitNames = habits.map { "${it.emoji} ${it.name}" }.toTypedArray()
        
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Select Habit to Edit")
            .setItems(habitNames) { _, which ->
                val selectedHabit = habits[which]
                showEditHabitForm(selectedHabit)
            }
            .show()
    }

    private fun showEditHabitForm(habit: Habit) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_habit, null)
        
        val etName = dialogView.findViewById<EditText>(R.id.et_habit_name)
        val etDescription = dialogView.findViewById<EditText>(R.id.et_habit_description)
        val etEmoji = dialogView.findViewById<EditText>(R.id.et_habit_emoji)
        val etTargetCount = dialogView.findViewById<EditText>(R.id.et_habit_target_count)
        val etUnit = dialogView.findViewById<EditText>(R.id.et_habit_unit)
        
        etName.setText(habit.name)
        etDescription.setText(habit.description)
        etEmoji.setText(habit.emoji)
        etTargetCount.setText(habit.targetCount.toString())
        etUnit.setText(habit.unit)
        
        val dialog = android.app.AlertDialog.Builder(requireContext())
            .setTitle("Edit Habit")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val name = etName.text.toString()
                val description = etDescription.text.toString()
                val emoji = etEmoji.text.toString()
                val targetCount = etTargetCount.text.toString().toIntOrNull() ?: 1
                val unit = etUnit.text.toString()
                
                if (name.isNotEmpty()) {
                    val updatedHabit = habit.copy(
                        name = name,
                        description = description,
                        emoji = emoji,
                        targetCount = targetCount,
                        unit = unit
                    )
                    
                    val index = habits.indexOf(habit)
                    habits[index] = updatedHabit
                    habitsAdapter.notifyItemChanged(index)
                }
            }
            .setNegativeButton("Cancel", null)
            .create()
        
        dialog.show()
    }

    private fun showDeleteHabitDialog() {
        if (habits.isEmpty()) {
            return
        }
        
        val habitNames = habits.map { "${it.emoji} ${it.name}" }.toTypedArray()
        
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Select Habit to Delete")
            .setItems(habitNames) { _, which ->
                val selectedHabit = habits[which]
                
                android.app.AlertDialog.Builder(requireContext())
                    .setTitle("Delete Habit")
                    .setMessage("Are you sure you want to delete '${selectedHabit.name}'?")
                    .setPositiveButton("Delete") { _, _ ->
                        val index = habits.indexOf(selectedHabit)
                        habits.removeAt(index)
                        habitsAdapter.notifyItemRemoved(index)
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
            .show()
    }

    private fun showHabitDetails(habit: Habit) {
        val completion = habitCompletions.find { it.habitId == habit.id }
        val message = """
            Habit: ${habit.name}
            Description: ${habit.description}
            Target: ${habit.targetCount} ${habit.unit}
            Completed: ${completion?.completedCount ?: 0}/${habit.targetCount}
            Status: ${if (completion?.isCompleted == true) "✅ Completed" else "⏳ Pending"}
        """.trimIndent()
        
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("${habit.emoji} ${habit.name}")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
}
