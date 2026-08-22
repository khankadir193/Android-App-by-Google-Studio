package com.example.ui.screens.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.GoalEntity
import com.example.data.model.Category
import com.example.data.repository.LifePilotRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GoalsUiState(
    val goals: List<GoalEntity> = emptyList(),
    val filteredGoals: List<GoalEntity> = emptyList(),
    val selectedCategory: Category? = null,
    val showCompletedOnly: Boolean = false,
    val activeGoalsCount: Int = 0,
    val completedGoalsCount: Int = 0,
    val isLoading: Boolean = false
)

class GoalsViewModel(
    private val repository: LifePilotRepository
) : ViewModel() {

    private val _selectedCategory = MutableStateFlow<Category?>(null)
    private val _showCompletedOnly = MutableStateFlow(false)

    val uiState: StateFlow<GoalsUiState> = combine(
        repository.getAllGoals(),
        _selectedCategory,
        _showCompletedOnly
    ) { goals, category, showCompleted ->
        val activeCount = goals.count { !it.isCompleted }
        val completedCount = goals.count { it.isCompleted }

        val filtered = goals.filter { goal ->
            val statusMatch = if (showCompleted) goal.isCompleted else !goal.isCompleted
            val catMatch = category == null || goal.category == category
            statusMatch && catMatch
        }

        GoalsUiState(
            goals = goals,
            filteredGoals = filtered,
            selectedCategory = category,
            showCompletedOnly = showCompleted,
            activeGoalsCount = activeCount,
            completedGoalsCount = completedCount,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GoalsUiState(isLoading = true)
    )

    fun setCategoryFilter(category: Category?) {
        _selectedCategory.value = category
    }

    fun setShowCompletedOnly(completed: Boolean) {
        _showCompletedOnly.value = completed
    }

    fun toggleMilestone(goalId: Long, milestoneId: String) {
        viewModelScope.launch {
            val goal = uiState.value.goals.firstOrNull { it.id == goalId } ?: return@launch
            val updatedMilestones = goal.milestones.map {
                if (it.id == milestoneId) it.copy(isCompleted = !it.isCompleted) else it
            }
            val allDone = updatedMilestones.isNotEmpty() && updatedMilestones.all { it.isCompleted }
            val updatedGoal = goal.copy(
                milestones = updatedMilestones,
                isCompleted = allDone,
                completedAt = if (allDone) System.currentTimeMillis() else null
            )
            repository.updateGoal(updatedGoal)
        }
    }

    fun saveGoal(goal: GoalEntity) {
        viewModelScope.launch {
            if (goal.id == 0L) {
                repository.insertGoal(goal)
            } else {
                repository.updateGoal(goal)
            }
        }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
        }
    }
}
