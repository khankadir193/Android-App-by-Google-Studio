package com.example.data.model

enum class Priority(val displayName: String, val level: Int) {
    LOW("Low", 1),
    MEDIUM("Medium", 2),
    HIGH("High", 3),
    URGENT("Urgent", 4);

    companion object {
        fun fromString(value: String): Priority =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: MEDIUM
    }
}

enum class Category(val displayName: String, val defaultColorHex: String) {
    CAREER("Career & Work", "#3B82F6"),
    HEALTH("Health & Fitness", "#10B981"),
    LEARNING("Learning & Growth", "#8B5CF6"),
    FINANCE("Money & Finance", "#F59E0B"),
    PERSONAL("Personal Life", "#EC4899"),
    RELATIONSHIPS("Social & Family", "#06B6D4");

    companion object {
        fun fromString(value: String): Category =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: PERSONAL
    }
}

enum class TimeSlot(val displayName: String) {
    ANYTIME("Anytime"),
    MORNING("Morning"),
    AFTERNOON("Afternoon"),
    EVENING("Evening");

    companion object {
        fun fromString(value: String): TimeSlot =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: ANYTIME
    }
}

data class Subtask(
    val id: String,
    val title: String,
    val isCompleted: Boolean = false
)

data class Milestone(
    val id: String,
    val title: String,
    val isCompleted: Boolean = false,
    val targetDate: Long? = null
)
