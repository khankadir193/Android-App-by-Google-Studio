package com.example.ui.screens.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.TaskEntity
import com.example.data.model.Category
import com.example.data.model.Priority
import com.example.data.repository.LifePilotRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TaskStatusFilter(val displayName: String) {
    ALL("All"),
    ACTIVE("Active"),
    COMPLETED("Completed")
}

enum class TaskSortOrder(val displayName: String) {
    PRIORITY_DESC("Priority"),
    DUE_DATE_ASC("Due Date"),
    TITLE_ASC("Title"),
    CREATED_DESC("Newest")
}

data class FilterParams(
    val query: String = "",
    val status: TaskStatusFilter = TaskStatusFilter.ACTIVE,
    val priority: Priority? = null,
    val category: Category? = null,
    val sort: TaskSortOrder = TaskSortOrder.PRIORITY_DESC
)

data class TasksUiState(
    val tasks: List<TaskEntity> = emptyList(),
    val filteredTasks: List<TaskEntity> = emptyList(),
    val searchQuery: String = "",
    val statusFilter: TaskStatusFilter = TaskStatusFilter.ACTIVE,
    val selectedPriority: Priority? = null,
    val selectedCategory: Category? = null,
    val sortOrder: TaskSortOrder = TaskSortOrder.PRIORITY_DESC,
    val completedCount: Int = 0,
    val activeCount: Int = 0,
    val isLoading: Boolean = false
)

class TasksViewModel(
    private val repository: LifePilotRepository
) : ViewModel() {

    private val _filterParams = MutableStateFlow(FilterParams())

    val uiState: StateFlow<TasksUiState> = combine(
        repository.getAllTasks(),
        _filterParams
    ) { tasks, params ->
        val activeCount = tasks.count { !it.isCompleted }
        val completedCount = tasks.count { it.isCompleted }

        val filtered = tasks.filter { task ->
            val statusMatch = when (params.status) {
                TaskStatusFilter.ALL -> true
                TaskStatusFilter.ACTIVE -> !task.isCompleted
                TaskStatusFilter.COMPLETED -> task.isCompleted
            }

            val queryMatch = if (params.query.isBlank()) true else {
                task.title.contains(params.query, ignoreCase = true) ||
                        task.description.contains(params.query, ignoreCase = true) ||
                        task.subtasks.any { it.title.contains(params.query, ignoreCase = true) }
            }

            val priorityMatch = params.priority == null || task.priority == params.priority
            val categoryMatch = params.category == null || task.category == params.category

            statusMatch && queryMatch && priorityMatch && categoryMatch
        }.sortedWith { a, b ->
            when (params.sort) {
                TaskSortOrder.PRIORITY_DESC -> b.priority.level.compareTo(a.priority.level)
                TaskSortOrder.DUE_DATE_ASC -> (a.dueDate ?: Long.MAX_VALUE).compareTo(b.dueDate ?: Long.MAX_VALUE)
                TaskSortOrder.TITLE_ASC -> a.title.compareTo(b.title, ignoreCase = true)
                TaskSortOrder.CREATED_DESC -> b.createdAt.compareTo(a.createdAt)
            }
        }

        TasksUiState(
            tasks = tasks,
            filteredTasks = filtered,
            searchQuery = params.query,
            statusFilter = params.status,
            selectedPriority = params.priority,
            selectedCategory = params.category,
            sortOrder = params.sort,
            completedCount = completedCount,
            activeCount = activeCount,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TasksUiState(isLoading = true)
    )

    fun setSearchQuery(query: String) {
        _filterParams.value = _filterParams.value.copy(query = query)
    }

    fun setStatusFilter(filter: TaskStatusFilter) {
        _filterParams.value = _filterParams.value.copy(status = filter)
    }

    fun setPriorityFilter(priority: Priority?) {
        _filterParams.value = _filterParams.value.copy(priority = priority)
    }

    fun setCategoryFilter(category: Category?) {
        _filterParams.value = _filterParams.value.copy(category = category)
    }

    fun setSortOrder(sortOrder: TaskSortOrder) {
        _filterParams.value = _filterParams.value.copy(sort = sortOrder)
    }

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

    fun clearCompleted() {
        viewModelScope.launch {
            repository.clearCompletedTasks()
        }
    }
}
