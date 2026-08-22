package com.example.ui.screens.today

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.DailyReflectionEntity
import com.example.data.local.entity.TaskEntity
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.DailyReflectionDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.HabitItemCard
import com.example.ui.components.LifePilotTopAppBar
import com.example.ui.components.StatCard
import com.example.ui.components.TaskAddEditDialog
import com.example.ui.components.TaskItemCard
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.PrimaryIndigoLight
import com.example.ui.theme.SecondaryCyan
import com.example.ui.theme.TertiaryAmber
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
    onOpenSettings: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToHabits: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showTaskDialog by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<TaskEntity?>(null) }
    var taskToDelete by remember { mutableStateOf<TaskEntity?>(null) }
    var showReflectionDialog by remember { mutableStateOf(false) }

    val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        currentHour < 12 -> "Good morning"
        currentHour < 17 -> "Good afternoon"
        else -> "Good evening"
    }

    Scaffold(
        topBar = {
            LifePilotTopAppBar(
                title = "LifePilot",
                onOpenSettings = onOpenSettings
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    taskToEdit = null
                    showTaskDialog = true
                },
                containerColor = PrimaryIndigo,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("today_add_task_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Task")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                CircularProgressIndicator(color = PrimaryIndigo)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
            ) {
                // Header Hero Card with Cockpit Greeting
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFF2D534A),
                                            Color(0xFF3F695E),
                                            Color(0xFF537A6F)
                                        )
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column {
                                        Text(
                                            text = "$greeting, ${uiState.userName} ✈️",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = uiState.todayFormattedDate,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                    }

                                    // Quick Reflection / Check-in button
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White.copy(alpha = 0.2f))
                                            .clickable { showReflectionDialog = true }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Filled.Psychology,
                                                contentDescription = "Daily Check-In",
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Check-in",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                if (uiState.todayReflection?.gratitudeNote?.isNotBlank() == true) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "✨ \"${uiState.todayReflection?.gratitudeNote}\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.95f),
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }

                // Quick Stat Cards
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StatCard(
                            title = "Done Today",
                            value = "${uiState.totalTasksCompletedToday}",
                            subtitle = "tasks",
                            icon = Icons.Filled.CheckCircle,
                            accentColor = Color(0xFF10B981),
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "Active Streaks",
                            value = "${uiState.activeStreaksCount}",
                            subtitle = "habits",
                            icon = Icons.Filled.LocalFireDepartment,
                            accentColor = Color(0xFFF97316),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Today's #1 Focus
                item {
                    val focus = uiState.dailyFocusTask
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (focus != null) TertiaryAmber.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = TertiaryAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Primary Focus for Today",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            if (focus != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = focus.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (focus.description.isNotBlank()) {
                                            Text(
                                                text = focus.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            viewModel.toggleTask(focus.id, true)
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Target accomplished! 🎉")
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "Complete Focus Task",
                                            tint = Color(0xFF10B981)
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = "Tap the star on any task to make it your #1 daily victory target.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Daily Habits Header
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Daily Habits (${uiState.activeHabits.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "View All",
                            style = MaterialTheme.typography.labelMedium,
                            color = PrimaryIndigo,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onNavigateToHabits() }
                                .padding(4.dp)
                        )
                    }
                }

                // Habits List (Top 3 on Today screen)
                val habitsToShow = uiState.activeHabits.take(3)
                if (habitsToShow.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "No Active Habits",
                            subtitle = "Build daily rituals to level up your focus.",
                            actionButtonText = "Forge Habit",
                            onActionClick = { onNavigateToHabits() }
                        )
                    }
                } else {
                    items(habitsToShow, key = { it.id }) { habit ->
                        val completedDateSet = uiState.todayHabitLogs
                            .filter { it.habitId == habit.id }
                            .map { it.dateString }
                            .toSet()

                        HabitItemCard(
                            habit = habit,
                            recentLogDates = completedDateSet,
                            onToggleDate = { dateStr ->
                                viewModel.toggleHabitDate(habit.id, dateStr)
                            },
                            onEdit = { onNavigateToHabits() },
                            onDelete = { onNavigateToHabits() }
                        )
                    }
                }

                // Today's Action Items Header
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Scheduled Tasks (${uiState.tasksForToday.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "View All",
                            style = MaterialTheme.typography.labelMedium,
                            color = PrimaryIndigo,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onNavigateToTasks() }
                                .padding(4.dp)
                        )
                    }
                }

                // Tasks list for today
                if (uiState.tasksForToday.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "All clear for today!",
                            subtitle = "No urgent tasks pending. Add a task to stay ahead of your goals.",
                            actionButtonText = "Add Task",
                            onActionClick = {
                                taskToEdit = null
                                showTaskDialog = true
                            }
                        )
                    }
                } else {
                    items(uiState.tasksForToday, key = { it.id }) { task ->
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
                                showTaskDialog = true
                            },
                            onDelete = {
                                taskToDelete = task
                            }
                        )
                    }
                }
            }
        }

        // Dialogs
        if (showTaskDialog) {
            TaskAddEditDialog(
                initialTask = taskToEdit,
                onDismiss = {
                    showTaskDialog = false
                    taskToEdit = null
                },
                onSave = { savedTask ->
                    viewModel.saveTask(savedTask)
                    showTaskDialog = false
                    taskToEdit = null
                }
            )
        }

        if (taskToDelete != null) {
            ConfirmDeleteDialog(
                message = "Are you sure you want to delete task \"${taskToDelete?.title}\"?",
                onConfirm = {
                    val id = taskToDelete?.id ?: 0L
                    viewModel.deleteTask(id)
                    taskToDelete = null
                    scope.launch {
                        snackbarHostState.showSnackbar("Task deleted")
                    }
                },
                onDismiss = { taskToDelete = null }
            )
        }

        if (showReflectionDialog) {
            val reflection = uiState.todayReflection ?: DailyReflectionEntity(
                dateString = uiState.todayDateString,
                moodScore = 4,
                energyScore = 4
            )
            DailyReflectionDialog(
                initialReflection = reflection,
                onDismiss = { showReflectionDialog = false },
                onSave = { savedRef ->
                    viewModel.saveReflection(savedRef)
                    showReflectionDialog = false
                    scope.launch {
                        snackbarHostState.showSnackbar("Daily check-in recorded! ⭐")
                    }
                }
            )
        }
    }
}
