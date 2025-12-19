package com.habittracker.wellness.data

import java.util.Date

/**
 * Data class representing a daily habit
 */
data class Habit(
    val id: String,
    val name: String,
    val description: String,
    val emoji: String,
    val isCompleted: Boolean = false,
    val completedDate: Date? = null
) {
    companion object {
        fun fromString(data: String): Habit? {
            return try {
                val parts = data.split('|')
                if (parts.size >= 4) {
                    Habit(
                        id = parts[0],
                        name = parts[1],
                        description = parts[2],
                        emoji = parts[3],
                        isCompleted = parts.getOrNull(4)?.toBoolean() ?: false,
                        completedDate = if (parts.getOrNull(5)?.isNotEmpty() == true) 
                            Date(parts[5].toLong()) else null
                    )
                } else null
            } catch (e: Exception) {
                null
            }
        }
    }

    override fun toString(): String {
        return "$id|$name|$description|$emoji|$isCompleted|${completedDate?.time ?: ""}"
    }
}
