package com.example.ui.screens.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.DailyReflectionEntity
import com.example.data.local.entity.HabitEntity
import com.example.data.local.entity.HabitLogEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.LifePilotRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class TodayUiState(
    val userName: String = "Captain",
    val todayDateString: String = "",
    val todayFormattedDate: String = "",
    val dailyFocusTask: TaskEntity? = null,
    val tasksForToday: List<TaskEntity> = emptyList(),
    val activeHabits: List<HabitEntity> = emptyList(),
    val todayHabitLogs: List<HabitLogEntity> = emptyList(),
    val todayReflection: DailyReflectionEntity? = null,
    val totalTasksCompletedToday: Int = 0,
    val activeStreaksCount: Int = 0,
    val isLoading: Boolean = false
)

class TodayViewModel(
    private val repository: LifePilotRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val displayDateFormat = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())

    private val todayMidnight: Long = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private val todayDateStr = dateFormat.format(Date())

    val uiState: StateFlow<TodayUiState> = combine(
        preferencesRepository.userPreferencesFlow,
        repository.getAllTasks(),
        repository.getActiveHabits(),
        repository.getHabitLogsForDate(todayDateStr),
        repository.getReflectionForDate(todayDateStr)
    ) { prefs, tasks, habits, logs, reflection ->
        val todayTasks = tasks.filter {
            it.dueDate == null || (it.dueDate in todayMidnight..(todayMidnight + 24 * 60 * 60 * 1000 - 1))
        }
        val dailyFocus = todayTasks.firstOrNull { it.isDailyFocus && !it.isCompleted }
            ?: tasks.firstOrNull { it.isDailyFocus && !it.isCompleted }
            ?: todayTasks.firstOrNull { !it.isCompleted }

        val completedTodayCount = tasks.count {
            it.isCompleted && (it.completedAt ?: 0L) >= todayMidnight
        }
        val streakHabitsCount = habits.count { it.currentStreak > 0 }

        TodayUiState(
            userName = prefs.userName,
            todayDateString = todayDateStr,
            todayFormattedDate = displayDateFormat.format(Date()),
            dailyFocusTask = dailyFocus,
            tasksForToday = todayTasks,
            activeHabits = habits,
            todayHabitLogs = logs,
            todayReflection = reflection,
            totalTasksCompletedToday = completedTodayCount,
            activeStreaksCount = streakHabitsCount,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TodayUiState(
            todayDateString = todayDateStr,
            todayFormattedDate = displayDateFormat.format(Date()),
            isLoading = true
        )
    )

    fun toggleTask(taskId: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.toggleTaskCompleted(taskId, isCompleted)
        }
    }

    fun toggleSubtask(taskId: Long, subtaskId: String) {
        viewModelScope.launch {
            repository.toggleSubtaskCompleted(taskId, subtaskId)
        }
    }

    fun toggleDailyFocus(taskId: Long, isFocus: Boolean) {
        viewModelScope.launch {
            repository.setDailyFocus(taskId, isFocus)
        }
    }

    fun saveTask(task: TaskEntity) {
        viewModelScope.launch {
            if (task.id == 0L) {
                repository.insertTask(task)
            } else {
                repository.updateTask(task)
            }
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            repository.deleteTaskById(taskId)
        }
    }

    fun toggleHabitDate(habitId: Long, dateString: String) {
        viewModelScope.launch {
            repository.toggleHabitCompletion(habitId, dateString)
        }
    }

    fun saveReflection(reflection: DailyReflectionEntity) {
        viewModelScope.launch {
            repository.saveReflection(reflection)
        }
    }
}
