package com.example.nuvio.data

import java.time.LocalDate

data class Habit(
    val id: String = "",
    val name: String,
    val description: String = "",
    val emoji: String = "💧",
    val targetCount: Int = 1,
    val unit: String = "times",
    val color: String = "#4CAF50",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

data class HabitCompletion(
    val id: String = "",
    val habitId: String,
    val date: LocalDate,
    val completedCount: Int = 0,
    val isCompleted: Boolean = false,
    val completedAt: Long = System.currentTimeMillis()
)
