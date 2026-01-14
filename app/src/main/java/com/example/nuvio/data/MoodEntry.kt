package com.example.nuvio.data

import java.time.LocalDate
import java.time.LocalDateTime

data class MoodEntry(
    val id: String = "",
    val emoji: String = "😊",
    val mood: String = "Happy",
    val note: String = "",
    val date: LocalDate = LocalDate.now(),
    val time: LocalDateTime = LocalDateTime.now(),
    val activities: List<String> = emptyList(),
    val weather: String = "",
    val energy: Int = 5, // 1-10 scale
    val stress: Int = 5  // 1-10 scale
)

data class HydrationSettings(
    val id: String = "",
    val dailyGoal: Int = 8, // glasses
    val glassSize: Int = 250, // ml
    val reminderInterval: Int = 2, // hours
    val startTime: String = "08:00",
    val endTime: String = "22:00",
    val isEnabled: Boolean = true
)

data class HydrationEntry(
    val id: String = "",
    val amount: Int, // ml
    val timestamp: Long = System.currentTimeMillis(),
    val date: LocalDate = LocalDate.now()
)
