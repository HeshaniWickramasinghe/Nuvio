package com.example.nuvio.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.nuvio.R
import com.example.nuvio.data.HydrationEntry
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class HydrationEntriesAdapter(
    private val hydrationEntries: MutableList<HydrationEntry>,
    private val onEntryClick: (HydrationEntry) -> Unit
) : RecyclerView.Adapter<HydrationEntriesAdapter.HydrationEntryViewHolder>() {

    // Filter entries to show only today's entries
    private val todayEntries = mutableListOf<HydrationEntry>()

    init {
        updateTodayEntries()
    }

    fun updateTodayEntries() {
        todayEntries.clear()
        todayEntries.addAll(hydrationEntries.filter { it.date == LocalDate.now() })
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HydrationEntryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_hydration_entry, parent, false)
        return HydrationEntryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HydrationEntryViewHolder, position: Int) {
        val hydrationEntry = todayEntries[position]
        holder.bind(hydrationEntry)
    }

    override fun getItemCount(): Int = todayEntries.size

    inner class HydrationEntryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvAmount: TextView = itemView.findViewById(R.id.tv_hydration_amount)
        private val tvTime: TextView = itemView.findViewById(R.id.tv_hydration_time)
        private val tvType: TextView = itemView.findViewById(R.id.tv_hydration_type)

        fun bind(hydrationEntry: HydrationEntry) {
            tvAmount.text = "${hydrationEntry.amount}ml"
            
            val time = LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(hydrationEntry.timestamp),
                java.time.ZoneId.systemDefault()
            )
            tvTime.text = time.format(DateTimeFormatter.ofPattern("HH:mm"))
            
            val type = when {
                hydrationEntry.amount <= 250 -> "Glass"
                hydrationEntry.amount <= 500 -> "Bottle"
                else -> "Custom"
            }
            tvType.text = type
            
            itemView.setOnClickListener {
                onEntryClick(hydrationEntry)
            }
        }
    }
}
