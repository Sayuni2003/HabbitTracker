package com.habittracker.wellness.data

import java.util.Date

/**
 * Data class representing a mood entry
 */
data class MoodEntry(
    val id: String,
    val emoji: String,
    val note: String,
    val date: Date,
    val timestamp: Long = System.currentTimeMillis()
) {
    companion object {
        fun fromString(data: String): MoodEntry? {
            return try {
                val parts = data.split('|')
                if (parts.size >= 5) {
                    MoodEntry(
                        id = parts[0],
                        emoji = parts[1],
                        note = parts[2],
                        date = Date(parts[3].toLong()),
                        timestamp = parts[4].toLong()
                    )
                } else null
            } catch (e: Exception) {
                null
            }
        }
    }

    override fun toString(): String {
        return "$id|$emoji|$note|${date.time}|$timestamp"
    }
}
