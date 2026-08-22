package com.example.ui.screens.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.DailyReflectionEntity
import com.example.data.local.entity.GoalEntity
import com.example.data.local.entity.HabitEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.model.Category
import com.example.data.repository.LifePilotRepository
import com.example.ui.components.DayCompletionData
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class InsightsUiState(
    val productivityScore: Int = 0,
    val totalTasksCompleted: Int = 0,
    val activeStreaksCount: Int = 0,
    val weeklyCompletionData: List<DayCompletionData> = emptyList(),
    val categoryDistribution: Map<Category, Int> = emptyMap(),
    val habitConsistencyRate: Int = 0,
    val recentReflections: List<DailyReflectionEntity> = emptyList(),
    val activeGoalsCount: Int = 0,
    val isLoading: Boolean = false
)

class InsightsViewModel(
    private val repository: LifePilotRepository
) : ViewModel() {

    private val dayLetterFormat = SimpleDateFormat("EEEEE", Locale.getDefault())
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    val uiState: StateFlow<InsightsUiState> = combine(
        repository.getAllTasks(),
        repository.getActiveHabits(),
        repository.getAllHabitLogs(),
        repository.getAllGoals(),
        repository.getRecentReflections(7)
    ) { tasks, habits, logs, goals, reflections ->
        val completedTasks = tasks.filter { it.isCompleted }
        val totalCompleted = completedTasks.size

        // Calculate 7-day completion bars (Mon-Sun or past 7 days)
        val nowCal = Calendar.getInstance()
        val todayStr = dateFormat.format(nowCal.time)

        val past7DaysData = (6 downTo 0).map { offset ->
            val cal = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -offset)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val startMillis = cal.timeInMillis
            val endMillis = startMillis + (24 * 60 * 60 * 1000) - 1
            val dayLabel = dayLetterFormat.format(cal.time)
            val dateStr = dateFormat.format(cal.time)

            val countOnDay = completedTasks.count {
                val compTime = it.completedAt ?: 0L
                compTime in startMillis..endMillis
            }

            DayCompletionData(
                dayLabel = dayLabel,
                completedCount = countOnDay,
                isToday = dateStr == todayStr
            )
        }

        // Category distribution
        val categoryCounts = mutableMapOf<Category, Int>()
        Category.entries.forEach { categoryCounts[it] = 0 }
        tasks.forEach { task ->
            categoryCounts[task.category] = (categoryCounts[task.category] ?: 0) + 1
        }
        goals.forEach { goal ->
            categoryCounts[goal.category] = (categoryCounts[goal.category] ?: 0) + 2
        }

        // Habit consistency rate (logs over past 7 days vs potential target)
        val habitLogsPast7 = logs.count {
            val logCal = Calendar.getInstance().apply {
                try {
                    val d = dateFormat.parse(it.dateString)
                    if (d != null) time = d
                } catch (e: Exception) {}
            }
            val diffDays = (System.currentTimeMillis() - logCal.timeInMillis) / (24 * 60 * 60 * 1000)
            diffDays in 0..7
        }
        val expectedHabits = maxOf(habits.size * 7, 1)
        val habitRate = minOf((habitLogsPast7 * 100) / expectedHabits, 100)

        // Productivity Score (0-100)
        val taskScore = minOf(totalCompleted * 8, 40)
        val habitScore = minOf(habitRate / 2, 40)
        val moodBonus = if (reflections.isNotEmpty()) reflections.map { it.moodScore }.average().toInt() * 4 else 12
        val finalScore = (taskScore + habitScore + moodBonus).coerceIn(10, 100)

        InsightsUiState(
            productivityScore = finalScore,
            totalTasksCompleted = totalCompleted,
            activeStreaksCount = habits.count { it.currentStreak > 0 },
            weeklyCompletionData = past7DaysData,
            categoryDistribution = categoryCounts,
            habitConsistencyRate = habitRate,
            recentReflections = reflections,
            activeGoalsCount = goals.count { !it.isCompleted },
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = InsightsUiState(isLoading = true)
    )
}
