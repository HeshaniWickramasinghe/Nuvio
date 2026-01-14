package com.example.nuvio.data

import java.time.LocalDateTime

data class AppNotification(
    val id: Long,
    val title: String,
    val message: String,
    val type: NotificationType,
    val timestamp: LocalDateTime,
    val isRead: Boolean = false,
    val actionData: String? = null
)

enum class NotificationType {
    HYDRATION_REMINDER,
    HABIT_REMINDER,
    MOOD_REMINDER,
    ACHIEVEMENT,
    SYSTEM_UPDATE,
    GENERAL
}
