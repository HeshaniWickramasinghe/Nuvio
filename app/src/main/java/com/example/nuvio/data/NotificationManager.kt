package com.example.nuvio.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

/**
 * NotificationManager handles creating and managing notifications based on real user data
 * from habits, hydration, and mood tracking activities
 */
class NotificationManager private constructor(context: Context) {
    
    private val sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val dataManager = DataManager.getInstance(context)
    
    companion object {
        private const val PREFS_NAME = "notification_prefs"
        private const val KEY_NOTIFICATIONS = "notifications"
        private const val KEY_LAST_HYDRATION_CHECK = "last_hydration_check"
        private const val KEY_LAST_HABIT_CHECK = "last_habit_check"
        private const val KEY_LAST_MOOD_CHECK = "last_mood_check"
        
        @Volatile
        private var INSTANCE: NotificationManager? = null
        
        fun getInstance(context: Context): NotificationManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: NotificationManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    fun generateNotificationsFromUserData(): List<AppNotification> {
        val notifications = mutableListOf<AppNotification>()
        
        try {
            // Generate hydration notifications
            notifications.addAll(generateHydrationNotifications())
            
            // Generate habit notifications
            notifications.addAll(generateHabitNotifications())
            
            // Generate mood notifications
            notifications.addAll(generateMoodNotifications())
            
            // Generate achievement notifications
            notifications.addAll(generateAchievementNotifications())
            
            android.util.Log.d("NotificationManager", "Generated ${notifications.size} notifications from user data")
            
        } catch (e: Exception) {
            android.util.Log.e("NotificationManager", "Error generating notifications", e)
        }
        
        return notifications
    }
    
    private fun generateHydrationNotifications(): List<AppNotification> {
        val notifications = mutableListOf<AppNotification>()
        
        try {
            val today = java.time.LocalDate.now()
            val now = LocalDateTime.now()
            
            // Check if user has hydration data
            val hydrationEntries = dataManager.loadHydrationEntries()
            val todayHydration = hydrationEntries.filter { it.date == today }
            
            val totalToday = todayHydration.sumOf { it.amount }
            val targetAmount = 2000 // 2L target
            
            // Check if user needs hydration reminder
            val lastCheck = sharedPreferences.getLong(KEY_LAST_HYDRATION_CHECK, 0)
            val hoursSinceLastCheck = (System.currentTimeMillis() - lastCheck) / (1000 * 60 * 60)
            
            // More lenient conditions for generating hydration notifications
            val shouldGenerateReminder = when {
                // If no hydration data exists, generate a welcome reminder
                hydrationEntries.isEmpty() -> true
                // If user has very little hydration today
                totalToday < targetAmount * 0.3 -> true
                // If it's been more than 2 hours since last check and user is behind
                hoursSinceLastCheck >= 2 && totalToday < targetAmount * 0.8 -> true
                // If it's been more than 4 hours since last check (regardless of intake)
                hoursSinceLastCheck >= 4 -> true
                else -> false
            }
            
            if (shouldGenerateReminder) {
                val message = when {
                    hydrationEntries.isEmpty() -> "Welcome to hydration tracking! Start your day by drinking some water. 💧"
                    totalToday < targetAmount * 0.3 -> "You're behind on your hydration goals! Drink some water to stay healthy. 💧"
                    totalToday < targetAmount * 0.6 -> "Keep up the good work! Don't forget to drink water regularly. 💧"
                    totalToday < targetAmount * 0.8 -> "You're doing great with hydration! Just a bit more to reach your daily goal. 💧"
                    else -> "Stay hydrated! Regular water intake helps maintain your energy and focus. 💧"
                }
                
                notifications.add(
                    AppNotification(
                        id = System.currentTimeMillis(),
                        title = "💧 Hydration Reminder",
                        message = message,
                        type = NotificationType.HYDRATION_REMINDER,
                        timestamp = now,
                        isRead = false,
                        actionData = "hydration_reminder"
                    )
                )
                
                sharedPreferences.edit().putLong(KEY_LAST_HYDRATION_CHECK, System.currentTimeMillis()).apply()
                android.util.Log.d("NotificationManager", "Generated hydration reminder notification")
            }
            
            // Generate hydration achievement notifications
            if (totalToday >= targetAmount) {
                notifications.add(
                    AppNotification(
                        id = System.currentTimeMillis() + 1,
                        title = "🎉 Hydration Goal Achieved!",
                        message = "Congratulations! You've reached your daily hydration target of ${targetAmount}ml. Keep up the great work!",
                        type = NotificationType.ACHIEVEMENT,
                        timestamp = now,
                        isRead = false,
                        actionData = "hydration_achievement"
                    )
                )
                android.util.Log.d("NotificationManager", "Generated hydration achievement notification")
            }
            
        } catch (e: Exception) {
            android.util.Log.e("NotificationManager", "Error generating hydration notifications", e)
        }
        
        return notifications
    }
    
    private fun generateHabitNotifications(): List<AppNotification> {
        val notifications = mutableListOf<AppNotification>()
        
        try {
            val today = java.time.LocalDate.now()
            val now = LocalDateTime.now()
            val habits = dataManager.loadHabits()
            val habitCompletions = dataManager.loadHabitCompletions()
            
            val todayCompletions = habitCompletions.filter { it.date == today }
            val completedToday = todayCompletions.count { it.isCompleted }
            val totalHabits = habits.size
            
            // Check if user needs habit reminder
            val lastCheck = sharedPreferences.getLong(KEY_LAST_HABIT_CHECK, 0)
            val hoursSinceLastCheck = (System.currentTimeMillis() - lastCheck) / (1000 * 60 * 60)
            
            if (hoursSinceLastCheck >= 4 && completedToday < totalHabits) {
                val incompleteHabits = habits.filter { habit ->
                    !todayCompletions.any { completion -> 
                        completion.habitId == habit.id && completion.isCompleted 
                    }
                }
                
                if (incompleteHabits.isNotEmpty()) {
                    val habitName = incompleteHabits.first().name
                    val message = when {
                        completedToday == 0 -> "Start your day right! Don't forget to complete your habits. You have $totalHabits habits waiting for you! 🏃"
                        completedToday < totalHabits / 2 -> "You're making progress! Don't forget to complete your remaining habits. Keep going! 💪"
                        else -> "Almost there! Just a few more habits to complete today. You can do it! 🌟"
                    }
                    
                    notifications.add(
                        AppNotification(
                            id = System.currentTimeMillis() + 2,
                            title = "🏃 Habit Reminder",
                            message = message,
                            type = NotificationType.HABIT_REMINDER,
                            timestamp = now,
                            isRead = false,
                            actionData = "habit_reminder"
                        )
                    )
                    
                    sharedPreferences.edit().putLong(KEY_LAST_HABIT_CHECK, System.currentTimeMillis()).apply()
                }
            }
            
            // Generate habit achievement notifications
            if (completedToday == totalHabits && totalHabits > 0) {
                notifications.add(
                    AppNotification(
                        id = System.currentTimeMillis() + 3,
                        title = "🎉 Perfect Day!",
                        message = "Amazing! You've completed all $totalHabits habits today. You're building great routines!",
                        type = NotificationType.ACHIEVEMENT,
                        timestamp = now,
                        isRead = false,
                        actionData = "habit_achievement"
                    )
                )
            }
            
        } catch (e: Exception) {
            android.util.Log.e("NotificationManager", "Error generating habit notifications", e)
        }
        
        return notifications
    }
    
    private fun generateMoodNotifications(): List<AppNotification> {
        val notifications = mutableListOf<AppNotification>()
        
        try {
            val today = java.time.LocalDate.now()
            val now = LocalDateTime.now()
            
            // Check if user has logged mood today
            val moodEntries = dataManager.loadMoodEntries()
            val todayMood = moodEntries.find { it.date == today }
            
            val lastCheck = sharedPreferences.getLong(KEY_LAST_MOOD_CHECK, 0)
            val hoursSinceLastCheck = (System.currentTimeMillis() - lastCheck) / (1000 * 60 * 60)
            
            if (todayMood == null && hoursSinceLastCheck >= 6) {
                notifications.add(
                    AppNotification(
                        id = System.currentTimeMillis() + 4,
                        title = "😊 Mood Check-in",
                        message = "How are you feeling today? Take a moment to log your mood and reflect on your day.",
                        type = NotificationType.MOOD_REMINDER,
                        timestamp = now,
                        isRead = false,
                        actionData = "mood_reminder"
                    )
                )
                
                sharedPreferences.edit().putLong(KEY_LAST_MOOD_CHECK, System.currentTimeMillis()).apply()
            }
            
        } catch (e: Exception) {
            android.util.Log.e("NotificationManager", "Error generating mood notifications", e)
        }
        
        return notifications
    }
    
    private fun generateAchievementNotifications(): List<AppNotification> {
        val notifications = mutableListOf<AppNotification>()
        
        try {
            val now = LocalDateTime.now()
            val habits = dataManager.loadHabits()
            val habitCompletions = dataManager.loadHabitCompletions()
            
            // Check for streak achievements
            val currentStreak = calculateCurrentStreak(habitCompletions)
            if (currentStreak > 0 && currentStreak % 7 == 0) {
                notifications.add(
                    AppNotification(
                        id = System.currentTimeMillis() + 5,
                        title = "🔥 Streak Milestone!",
                        message = "Incredible! You've maintained a $currentStreak day streak. Consistency is key to success!",
                        type = NotificationType.ACHIEVEMENT,
                        timestamp = now,
                        isRead = false,
                        actionData = "streak_achievement"
                    )
                )
            }
            
            // Check for weekly completion achievements
            val today = java.time.LocalDate.now()
            val weekStart = today.minusDays(today.dayOfWeek.value - 1L)
            val weekEnd = weekStart.plusDays(6)
            val weeklyCompletions = habitCompletions.count { 
                it.date >= weekStart && it.date <= weekEnd && it.isCompleted 
            }
            val weeklyTotal = habits.size * 7
            
            if (weeklyCompletions >= weeklyTotal * 0.8 && weeklyTotal > 0) {
                notifications.add(
                    AppNotification(
                        id = System.currentTimeMillis() + 6,
                        title = "⭐ Weekly Achievement!",
                        message = "Outstanding week! You've completed ${(weeklyCompletions * 100) / weeklyTotal}% of your habits this week.",
                        type = NotificationType.ACHIEVEMENT,
                        timestamp = now,
                        isRead = false,
                        actionData = "weekly_achievement"
                    )
                )
            }
            
        } catch (e: Exception) {
            android.util.Log.e("NotificationManager", "Error generating achievement notifications", e)
        }
        
        return notifications
    }
    
    private fun calculateCurrentStreak(habitCompletions: List<HabitCompletion>): Int {
        val today = java.time.LocalDate.now()
        var streak = 0
        
        for (i in 0..6) {
            val checkDate = today.minusDays(i.toLong())
            val hasCompletedHabits = habitCompletions.any { it.date == checkDate && it.isCompleted }
            
            if (hasCompletedHabits) {
                streak++
            } else {
                break
            }
        }
        
        return streak
    }
    
    fun saveNotifications(notifications: List<AppNotification>) {
        try {
            val notificationsJson = Gson().toJson(notifications)
            val editor = sharedPreferences.edit()
            editor.putString(KEY_NOTIFICATIONS, notificationsJson)
            editor.apply()
            
            android.util.Log.d("NotificationManager", "Saved ${notifications.size} notifications")
        } catch (e: Exception) {
            android.util.Log.e("NotificationManager", "Error saving notifications", e)
        }
    }
    
    fun loadNotifications(): List<AppNotification> {
        return try {
            val notificationsJson = sharedPreferences.getString(KEY_NOTIFICATIONS, null)
            if (notificationsJson != null) {
                val type = object : TypeToken<List<AppNotification>>() {}.type
                Gson().fromJson<List<AppNotification>>(notificationsJson, type) ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            android.util.Log.e("NotificationManager", "Error loading notifications", e)
            emptyList()
        }
    }
    
    fun clearAllNotifications() {
        try {
            val editor = sharedPreferences.edit()
            editor.remove(KEY_NOTIFICATIONS)
            editor.apply()
            
            android.util.Log.d("NotificationManager", "All notifications cleared")
        } catch (e: Exception) {
            android.util.Log.e("NotificationManager", "Error clearing notifications", e)
        }
    }
    
    fun markNotificationAsRead(notificationId: Long) {
        try {
            val notifications = loadNotifications().toMutableList()
            val index = notifications.indexOfFirst { it.id == notificationId }
            if (index != -1) {
                notifications[index] = notifications[index].copy(isRead = true)
                saveNotifications(notifications)
                
                android.util.Log.d("NotificationManager", "Notification $notificationId marked as read")
            }
        } catch (e: Exception) {
            android.util.Log.e("NotificationManager", "Error marking notification as read", e)
        }
    }
    
    fun removeNotification(notificationId: Long) {
        try {
            val notifications = loadNotifications().toMutableList()
            notifications.removeAll { it.id == notificationId }
            saveNotifications(notifications)
            
            android.util.Log.d("NotificationManager", "Notification $notificationId removed")
        } catch (e: Exception) {
            android.util.Log.e("NotificationManager", "Error removing notification", e)
        }
    }
    
    fun forceGenerateHydrationNotification(): AppNotification {
        val now = LocalDateTime.now()
        val hydrationMessages = listOf(
            "Time to hydrate! 💧 Your body needs water to function properly.",
            "Stay refreshed! 🌊 Don't forget to drink water.",
            "Hydration check! 💦 Keep your energy levels up with water.",
            "Water break! 🥤 Your health depends on staying hydrated.",
            "Drink up! 💧 Water helps your brain and body work better.",
            "Stay healthy! 🌟 Regular water intake is essential.",
            "Hydration reminder! 💧 Your cells are waiting for water.",
            "Keep going! 💦 Water helps maintain your focus and energy."
        )
        
        return AppNotification(
            id = System.currentTimeMillis(),
            title = "💧 Hydration Reminder",
            message = hydrationMessages.random(),
            type = NotificationType.HYDRATION_REMINDER,
            timestamp = now,
            isRead = false,
            actionData = "hydration_reminder"
        )
    }
}
