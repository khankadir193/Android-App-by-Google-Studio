package com.example.data.repository

import com.example.data.local.entity.DailyReflectionEntity
import com.example.data.local.entity.GoalEntity
import com.example.data.local.entity.HabitEntity
import com.example.data.local.entity.HabitLogEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.model.Category
import com.example.data.model.Priority
import com.example.data.model.Subtask
import kotlinx.coroutines.flow.Flow

interface LifePilotRepository {
    // Tasks
    fun getAllTasks(): Flow<List<TaskEntity>>
    fun getIncompleteTasks(): Flow<List<TaskEntity>>
    fun getCompletedTasks(): Flow<List<TaskEntity>>
    fun getTasksForDate(dateMidnight: Long): Flow<List<TaskEntity>>
    fun getActiveDailyFocusTask(): Flow<TaskEntity?>
    fun getTaskById(id: Long): Flow<TaskEntity?>
    suspend fun insertTask(task: TaskEntity): Long
    suspend fun updateTask(task: TaskEntity)
    suspend fun toggleTaskCompleted(taskId: Long, isCompleted: Boolean)
    suspend fun toggleSubtaskCompleted(taskId: Long, subtaskId: String)
    suspend fun setDailyFocus(taskId: Long, isFocus: Boolean)
    suspend fun deleteTask(task: TaskEntity)
    suspend fun deleteTaskById(id: Long)
    suspend fun clearCompletedTasks()

    // Habits
    fun getActiveHabits(): Flow<List<HabitEntity>>
    fun getAllHabits(): Flow<List<HabitEntity>>
    fun getHabitById(id: Long): Flow<HabitEntity?>
    fun getHabitLogsForDate(dateString: String): Flow<List<HabitLogEntity>>
    fun getHabitLogsForHabit(habitId: Long): Flow<List<HabitLogEntity>>
    fun getHabitLogsForDateRange(startDate: String, endDate: String): Flow<List<HabitLogEntity>>
    fun getAllHabitLogs(): Flow<List<HabitLogEntity>>
    suspend fun insertHabit(habit: HabitEntity): Long
    suspend fun updateHabit(habit: HabitEntity)
    suspend fun deleteHabit(habit: HabitEntity)
    suspend fun toggleHabitCompletion(habitId: Long, dateString: String)

    // Goals
    fun getAllGoals(): Flow<List<GoalEntity>>
    fun getActiveGoals(): Flow<List<GoalEntity>>
    fun getGoalById(id: Long): Flow<GoalEntity?>
    suspend fun insertGoal(goal: GoalEntity): Long
    suspend fun updateGoal(goal: GoalEntity)
    suspend fun toggleMilestoneCompleted(goalId: Long, milestoneId: String)
    suspend fun deleteGoal(goal: GoalEntity)
    suspend fun deleteGoalById(id: Long)

    // Daily Reflections
    fun getReflectionForDate(dateString: String): Flow<DailyReflectionEntity?>
    fun getRecentReflections(limit: Int): Flow<List<DailyReflectionEntity>>
    suspend fun saveReflection(reflection: DailyReflectionEntity)

    // Backup & Data
    suspend fun exportDataJson(): String
    suspend fun importDataJson(json: String): Boolean
    suspend fun clearAllData()
}
