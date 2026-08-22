package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.Category
import com.example.data.model.Priority
import com.example.data.model.Subtask

@Entity(
    tableName = "tasks",
    indices = [
        Index(value = ["isCompleted", "dueDate"]),
        Index(value = ["category"]),
        Index(value = ["priority"])
    ]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val dueDate: Long? = null, // Midnight millis of target day
    val dueTimeHour: Int? = null, // 0-23
    val dueTimeMinute: Int? = null, // 0-59
    val priority: Priority = Priority.MEDIUM,
    val category: Category = Category.PERSONAL,
    val subtasks: List<Subtask> = emptyList(),
    val linkedGoalId: Long? = null,
    val isDailyFocus: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
