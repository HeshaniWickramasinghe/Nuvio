package com.example.nuvio.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.nuvio.R
import com.example.nuvio.data.Habit
import com.example.nuvio.data.HabitCompletion
import java.time.LocalDate

class HabitsAdapter(
    private val habits: MutableList<Habit>,
    private val habitCompletions: MutableList<HabitCompletion>,
    private val onHabitClick: (Habit) -> Unit,
    private val onHabitComplete: (Habit) -> Unit
) : RecyclerView.Adapter<HabitsAdapter.HabitViewHolder>() {

    private val today = LocalDate.now()
    private var isUpdating = false // Flag to prevent listener conflicts

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        try {
            android.util.Log.d("HabitsAdapter", "Binding view holder for position $position")
            val habit = habits[position]
            val completion = habitCompletions.find { 
                it.habitId == habit.id && it.date == today 
            }

            android.util.Log.d("HabitsAdapter", "Habit: ${habit.name}, Completion: ${completion?.isCompleted}")
            holder.bind(habit, completion)
        } catch (e: Exception) {
            android.util.Log.e("HabitsAdapter", "Error binding view holder for position $position", e)
        }
    }

    override fun getItemCount(): Int = habits.size

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivEmoji: TextView = itemView.findViewById(R.id.iv_habit_emoji)
        private val tvName: TextView = itemView.findViewById(R.id.tv_habit_name)
        private val tvProgress: TextView = itemView.findViewById(R.id.tv_habit_progress)
        private val progressBar: ProgressBar = itemView.findViewById(R.id.progress_bar)
        private val cbCompleted: CheckBox = itemView.findViewById(R.id.cb_habit_completed)

        fun bind(habit: Habit, completion: HabitCompletion?) {
            try {
                android.util.Log.d("HabitsAdapter", "Binding habit: ${habit.name}")
                
                ivEmoji.text = habit.emoji
                tvName.text = habit.name
                
                val completedCount = completion?.completedCount ?: 0
                val targetCount = habit.targetCount
                val progressText = "$completedCount/$targetCount ${habit.unit}"
                
                tvProgress.text = progressText
                
                // Update progress bar with better calculation
                val progressPercentage = if (targetCount > 0) {
                    Math.min(100, (completedCount * 100) / targetCount)
                } else 0
                
                progressBar.progress = progressPercentage
                
                // Update checkbox
                val isCompleted = completion?.isCompleted ?: false
                
                // CRITICAL FIX: Set updating flag and remove listener before setting checkbox state
                isUpdating = true
                cbCompleted.setOnCheckedChangeListener(null)
                cbCompleted.isChecked = isCompleted
                isUpdating = false
                
                // Update progress bar color based on completion
                if (isCompleted) {
                    progressBar.progressTintList = ContextCompat.getColorStateList(itemView.context, R.color.colorPrimary)
                    // Add subtle animation for completed habits
                    animateCompletion(itemView)
                } else {
                    progressBar.progressTintList = ContextCompat.getColorStateList(itemView.context, R.color.divider_color)
                }
                
                android.util.Log.d("HabitsAdapter", "Habit: ${habit.name}, completed: $isCompleted, count: $completedCount, progress: $progressPercentage%")
                
                // Set click listeners with visual feedback
                itemView.setOnClickListener {
                    android.util.Log.d("HabitsAdapter", "Habit item clicked: ${habit.name}")
                    // Add visual feedback for click
                    animateClick(itemView)
                    onHabitClick(habit)
                }
                
                // Set checkbox listener AFTER setting the state
                cbCompleted.setOnCheckedChangeListener { _, isChecked ->
                    android.util.Log.d("HabitsAdapter", "Checkbox clicked for ${habit.name}: $isChecked (was: $isCompleted)")
                    if (!isUpdating && isChecked != isCompleted) {
                        android.util.Log.d("HabitsAdapter", "Calling onHabitComplete for ${habit.name}")
                        onHabitComplete(habit)
                    }
                }
                
            } catch (e: Exception) {
                android.util.Log.e("HabitsAdapter", "Error binding habit: ${habit.name}", e)
            }
        }
        
        private fun animateCompletion(itemView: View) {
            try {
                // Subtle scale animation for completion feedback
                itemView.animate()
                    .scaleX(1.02f)
                    .scaleY(1.02f)
                    .setDuration(150)
                    .withEndAction {
                        itemView.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(150)
                            .start()
                    }
                    .start()
            } catch (e: Exception) {
                android.util.Log.e("HabitsAdapter", "Error animating completion", e)
            }
        }
        
        private fun animateClick(itemView: View) {
            try {
                // Subtle ripple animation for click feedback
                itemView.animate()
                    .scaleX(0.98f)
                    .scaleY(0.98f)
                    .setDuration(100)
                    .withEndAction {
                        itemView.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(100)
                            .start()
                    }
                    .start()
            } catch (e: Exception) {
                android.util.Log.e("HabitsAdapter", "Error animating click", e)
            }
        }
    }
}
