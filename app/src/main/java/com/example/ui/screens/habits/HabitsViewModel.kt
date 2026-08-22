package com.example.ui.screens.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.HabitEntity
import com.example.data.local.entity.HabitLogEntity
import com.example.data.model.TimeSlot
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

data class HabitsUiState(
    val habits: List<HabitEntity> = emptyList(),
    val filteredHabits: List<HabitEntity> = emptyList(),
    val allLogs: List<HabitLogEntity> = emptyList(),
    val selectedTimeSlot: TimeSlot? = null,
    val topStreak: Int = 0,
    val totalCompletions: Int = 0,
    val isLoading: Boolean = false
)

class HabitsViewModel(
    private val repository: LifePilotRepository
) : ViewModel() {

    private val _selectedTimeSlot = MutableStateFlow<TimeSlot?>(null)

    val uiState: StateFlow<HabitsUiState> = combine(
        repository.getActiveHabits(),
        repository.getAllHabitLogs(),
        _selectedTimeSlot
    ) { habits, logs, timeSlot ->
        val filtered = habits.filter { habit ->
            timeSlot == null || habit.timeSlot == timeSlot
        }

        val topStreak = habits.maxOfOrNull { it.bestStreak } ?: 0
        val totalCompletions = logs.size

        HabitsUiState(
            habits = habits,
            filteredHabits = filtered,
            allLogs = logs,
            selectedTimeSlot = timeSlot,
            topStreak = topStreak,
            totalCompletions = totalCompletions,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HabitsUiState(isLoading = true)
    )

    fun setTimeSlotFilter(timeSlot: TimeSlot?) {
        _selectedTimeSlot.value = timeSlot
    }

    fun toggleHabitDate(habitId: Long, dateString: String) {
        viewModelScope.launch {
            repository.toggleHabitCompletion(habitId, dateString)
        }
    }

    fun saveHabit(habit: HabitEntity) {
        viewModelScope.launch {
            if (habit.id == 0L) {
                repository.insertHabit(habit)
            } else {
                repository.updateHabit(habit)
            }
        }
    }

    fun deleteHabit(habit: HabitEntity) {
        viewModelScope.launch {
            repository.deleteHabit(habit)
        }
    }
}
