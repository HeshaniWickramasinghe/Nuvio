package com.example.nuvio.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.nuvio.R
import com.example.nuvio.data.MoodEntry
import java.time.format.DateTimeFormatter

class MoodEntriesAdapter(
    private val moodEntries: List<MoodEntry>,
    private val onMoodClick: (MoodEntry) -> Unit
) : RecyclerView.Adapter<MoodEntriesAdapter.MoodEntryViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodEntryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood_entry, parent, false)
        return MoodEntryViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodEntryViewHolder, position: Int) {
        val moodEntry = moodEntries[position]
        holder.bind(moodEntry)
    }

    override fun getItemCount(): Int = moodEntries.size

    inner class MoodEntryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivEmoji: TextView = itemView.findViewById(R.id.iv_mood_emoji)
        private val tvMood: TextView = itemView.findViewById(R.id.tv_mood_name)
        private val tvNote: TextView = itemView.findViewById(R.id.tv_mood_note)
        private val tvTime: TextView = itemView.findViewById(R.id.tv_mood_time)
        private val tvActivities: TextView = itemView.findViewById(R.id.tv_mood_activities)

        fun bind(moodEntry: MoodEntry) {
            ivEmoji.text = moodEntry.emoji
            tvMood.text = moodEntry.mood
            tvNote.text = moodEntry.note
            tvTime.text = moodEntry.time.format(DateTimeFormatter.ofPattern("HH:mm"))
            
            val activitiesText = if (moodEntry.activities.isNotEmpty()) {
                "Activities: ${moodEntry.activities.joinToString(", ")}"
            } else {
                ""
            }
            tvActivities.text = activitiesText
            
            itemView.setOnClickListener {
                onMoodClick(moodEntry)
            }
        }
    }
}
