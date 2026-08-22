package com.example.ui.screens.tasks

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.TaskEntity
import com.example.data.model.Category
import com.example.data.model.Priority
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LifePilotTopAppBar
import com.example.ui.components.TaskAddEditDialog
import com.example.ui.components.TaskItemCard
import com.example.ui.theme.PrimaryIndigo
import kotlinx.coroutines.launch

@Composable
fun TasksScreen(
    viewModel: TasksViewModel,
    onOpenSettings: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showAddDialog by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<TaskEntity?>(null) }
    var taskToDelete by remember { mutableStateOf<TaskEntity?>(null) }
    var showSortMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            LifePilotTopAppBar(
                title = "Tasks & Action Items",
                onOpenSettings = onOpenSettings,
                actions = {
                    if (uiState.completedCount > 0) {
                        IconButton(
                            onClick = {
                                viewModel.clearCompleted()
                                scope.launch { snackbarHostState.showSnackbar("Cleared completed tasks") }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteSweep,
                                contentDescription = "Clear Completed",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    taskToEdit = null
                    showAddDialog = true
                },
                containerColor = PrimaryIndigo,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("tasks_add_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Task")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize().padding(paddingValues)
            ) {
                CircularProgressIndicator(color = PrimaryIndigo)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Search Bar
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search tasks, notes, subtasks…") },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotBlank()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear Search")
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("task_search_bar")
                )

                // Filter & Sort Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    // Status filters
                    TaskStatusFilter.entries.forEach { status ->
                        val count = when (status) {
                            TaskStatusFilter.ALL -> uiState.tasks.size
                            TaskStatusFilter.ACTIVE -> uiState.activeCount
                            TaskStatusFilter.COMPLETED -> uiState.completedCount
                        }
                        FilterChip(
                            selected = uiState.statusFilter == status,
                            onClick = { viewModel.setStatusFilter(status) },
                            label = { Text("${status.displayName} ($count)") },
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }

                    // Sort dropdown button
                    Box {
                        FilterChip(
                            selected = true,
                            onClick = { showSortMenu = true },
                            label = { Text("Sort: ${uiState.sortOrder.displayName}") },
                            leadingIcon = { Icon(Icons.Filled.Sort, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            TaskSortOrder.entries.forEach { sort ->
                                DropdownMenuItem(
                                    text = { Text(sort.displayName) },
                                    onClick = {
                                        viewModel.setSortOrder(sort)
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Priority & Category secondary filters
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 2.dp)
                ) {
                    // Priority chips
                    Priority.entries.forEach { p ->
                        val isSelected = uiState.selectedPriority == p
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                viewModel.setPriorityFilter(if (isSelected) null else p)
                            },
                            label = { Text(p.displayName, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }

                    // Category chips
                    Category.entries.forEach { cat ->
                        val isSelected = uiState.selectedCategory == cat
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                viewModel.setCategoryFilter(if (isSelected) null else cat)
                            },
                            label = { Text(cat.displayName, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Tasks List
                if (uiState.filteredTasks.isEmpty()) {
                    EmptyStateView(
                        title = "No tasks found",
                        subtitle = if (uiState.searchQuery.isNotBlank() || uiState.selectedPriority != null || uiState.selectedCategory != null) {
                            "Try clearing filters or search query"
                        } else {
                            "Add a new task to organize your day and build momentum."
                        },
                        actionButtonText = if (uiState.searchQuery.isNotBlank()) "Clear Filters" else "Create Task",
                        onActionClick = {
                            if (uiState.searchQuery.isNotBlank() || uiState.selectedPriority != null || uiState.selectedCategory != null) {
                                viewModel.setSearchQuery("")
                                viewModel.setPriorityFilter(null)
                                viewModel.setCategoryFilter(null)
                            } else {
                                taskToEdit = null
                                showAddDialog = true
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("tasks_list")
                    ) {
                        items(uiState.filteredTasks, key = { it.id }) { task ->
                            TaskItemCard(
                                task = task,
                                onToggleComplete = { isDone ->
                                    viewModel.toggleTask(task.id, isDone)
                                    if (isDone) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Task completed!")
                                        }
                                    }
                                },
                                onToggleSubtask = { subtaskId ->
                                    viewModel.toggleSubtask(task.id, subtaskId)
                                },
                                onToggleDailyFocus = { isFocus ->
                                    viewModel.toggleDailyFocus(task.id, isFocus)
                                },
                                onEdit = {
                                    taskToEdit = task
                                    showAddDialog = true
                                },
                                onDelete = {
                                    taskToDelete = task
                                }
                            )
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            TaskAddEditDialog(
                initialTask = taskToEdit,
                onDismiss = {
                    showAddDialog = false
                    taskToEdit = null
                },
                onSave = { savedTask ->
                    viewModel.saveTask(savedTask)
                    showAddDialog = false
                    taskToEdit = null
                    scope.launch { snackbarHostState.showSnackbar("Task saved") }
                }
            )
        }

        if (taskToDelete != null) {
            ConfirmDeleteDialog(
                message = "Are you sure you want to delete \"${taskToDelete?.title}\"?",
                onConfirm = {
                    val id = taskToDelete?.id ?: 0L
                    viewModel.deleteTask(id)
                    taskToDelete = null
                    scope.launch { snackbarHostState.showSnackbar("Task deleted") }
                },
                onDismiss = { taskToDelete = null }
            )
        }
    }
}
