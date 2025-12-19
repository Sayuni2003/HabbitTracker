package com.habittracker.wellness.data

import android.content.Context
import android.content.SharedPreferences
import java.util.*

/**
 * Manages data persistence using SharedPreferences
 */
class DataManager(private val context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences("wellness_data", Context.MODE_PRIVATE)
    
    companion object {
        private const val HABITS_KEY = "habits"
        private const val MOODS_KEY = "moods"
        private const val SETTINGS_KEY = "settings"
        private const val HYDRATION_INTERVAL_KEY = "hydration_interval"
        private const val HYDRATION_ENABLED_KEY = "hydration_enabled"
        private const val LAST_HYDRATION_KEY = "last_hydration"
    }

    // Habit Management
    fun saveHabits(habits: List<Habit>) {
        val habitsString = habits.joinToString(";") { it.toString() }
        prefs.edit().putString(HABITS_KEY, habitsString).apply()
    }

    fun getHabits(): List<Habit> {
        val habitsString = prefs.getString(HABITS_KEY, "") ?: ""
        return if (habitsString.isEmpty()) {
            emptyList()
        } else {
            habitsString.split(";").mapNotNull { Habit.fromString(it) }
        }
    }

    fun addHabit(habit: Habit) {
        val habits = getHabits().toMutableList()
        habits.add(habit)
        saveHabits(habits)
    }

    fun updateHabit(habit: Habit) {
        val habits = getHabits().toMutableList()
        val index = habits.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            habits[index] = habit
            saveHabits(habits)
        }
    }

    fun deleteHabit(habitId: String) {
        val habits = getHabits().toMutableList()
        habits.removeAll { it.id == habitId }
        saveHabits(habits)
    }

    fun completeHabit(habitId: String) {
        val habits = getHabits().toMutableList()
        val index = habits.indexOfFirst { it.id == habitId }
        if (index != -1) {
            val habit = habits[index]
            habits[index] = habit.copy(
                isCompleted = true,
                completedDate = Date()
            )
            saveHabits(habits)
        }
    }

    fun resetDailyHabits() {
        val habits = getHabits().map { it.copy(isCompleted = false, completedDate = null) }
        saveHabits(habits)
    }

    // Mood Management
    fun saveMoodEntry(moodEntry: MoodEntry) {
        val moods = getMoodEntries().toMutableList()
        moods.add(moodEntry)
        val moodsString = moods.joinToString(";") { it.toString() }
        prefs.edit().putString(MOODS_KEY, moodsString).apply()
    }

    fun getMoodEntries(): List<MoodEntry> {
        val moodsString = prefs.getString(MOODS_KEY, "") ?: ""
        return if (moodsString.isEmpty()) {
            emptyList()
        } else {
            moodsString.split(";").mapNotNull { MoodEntry.fromString(it) }
        }
    }

    fun getMoodEntriesForDate(date: Date): List<MoodEntry> {
        val calendar = Calendar.getInstance()
        calendar.time = date
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.time
        
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        val endOfDay = calendar.time
        
        return getMoodEntries().filter { 
            it.date >= startOfDay && it.date < endOfDay 
        }
    }

    // Settings Management
    fun setHydrationInterval(intervalMinutes: Int) {
        prefs.edit().putInt(HYDRATION_INTERVAL_KEY, intervalMinutes).apply()
    }

    fun getHydrationInterval(): Int {
        return prefs.getInt(HYDRATION_INTERVAL_KEY, 60) // Default 60 minutes
    }

    fun setHydrationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(HYDRATION_ENABLED_KEY, enabled).apply()
    }

    fun isHydrationEnabled(): Boolean {
        return prefs.getBoolean(HYDRATION_ENABLED_KEY, false)
    }

    fun setLastHydrationTime(time: Long) {
        prefs.edit().putLong(LAST_HYDRATION_KEY, time).apply()
    }

    fun getLastHydrationTime(): Long {
        return prefs.getLong(LAST_HYDRATION_KEY, 0)
    }

    // Clear all stored data
    fun clearAll() {
        prefs.edit().clear().apply()
    }

    // Utility methods
    fun getTodayHabitsCompletionPercentage(): Int {
        val habits = getHabits()
        if (habits.isEmpty()) return 0
        
        val completedCount = habits.count { it.isCompleted }
        return (completedCount * 100) / habits.size
    }

    fun getWeeklyMoodTrends(): List<MoodEntry> {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_WEEK, -7)
        val weekAgo = calendar.time
        
        return getMoodEntries().filter { it.date >= weekAgo }
    }
}
