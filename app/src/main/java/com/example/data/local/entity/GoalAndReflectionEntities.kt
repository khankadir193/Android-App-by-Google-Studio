package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.Category
import com.example.data.model.Milestone

@Entity(
    tableName = "goals",
    indices = [
        Index(value = ["isCompleted"]),
        Index(value = ["category"])
    ]
)
data class GoalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: Category = Category.CAREER,
    val targetDate: Long? = null,
    val milestones: List<Milestone> = emptyList(),
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    val progressPercentage: Int
        get() {
            if (isCompleted) return 100
            if (milestones.isEmpty()) return 0
            val completedCount = milestones.count { it.isCompleted }
            return (completedCount * 100) / milestones.size
        }
}

@Entity(tableName = "daily_reflections")
data class DailyReflectionEntity(
    @PrimaryKey
    val dateString: String, // "YYYY-MM-DD"
    val moodScore: Int = 3, // 1 to 5 (1=Tired/Stressed, 2=Low, 3=Neutral, 4=Productive, 5=Supercharged)
    val energyScore: Int = 3,
    val dailyFocus: String = "",
    val gratitudeNote: String = "",
    val eveningReview: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
