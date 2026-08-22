package com.example.ui.screens.habits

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.HabitEntity
import com.example.data.model.TimeSlot
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.HabitAddEditDialog
import com.example.ui.components.HabitItemCard
import com.example.ui.components.LifePilotTopAppBar
import com.example.ui.components.StatCard
import com.example.ui.theme.PrimaryIndigo
import kotlinx.coroutines.launch

@Composable
fun HabitsScreen(
    viewModel: HabitsViewModel,
    onOpenSettings: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showAddDialog by remember { mutableStateOf(false) }
    var habitToEdit by remember { mutableStateOf<HabitEntity?>(null) }
    var habitToDelete by remember { mutableStateOf<HabitEntity?>(null) }

    Scaffold(
        topBar = {
            LifePilotTopAppBar(
                title = "Habit Forge",
                onOpenSettings = onOpenSettings
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    habitToEdit = null
                    showAddDialog = true
                },
                containerColor = PrimaryIndigo,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("habits_add_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Create Habit")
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
                // Streak Stats Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    StatCard(
                        title = "Best Streak",
                        value = "${uiState.topStreak} days",
                        subtitle = "Personal record",
                        icon = Icons.Filled.LocalFireDepartment,
                        accentColor = Color(0xFFF97316),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Completions",
                        value = "${uiState.totalCompletions}",
                        subtitle = "Total check-ins",
                        icon = Icons.Filled.TaskAlt,
                        accentColor = Color(0xFF10B981),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Time of Day Filter Bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    FilterChip(
                        selected = uiState.selectedTimeSlot == null,
                        onClick = { viewModel.setTimeSlotFilter(null) },
                        label = { Text("All Time Slots") },
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    TimeSlot.entries.forEach { slot ->
                        FilterChip(
                            selected = uiState.selectedTimeSlot == slot,
                            onClick = { viewModel.setTimeSlotFilter(slot) },
                            label = { Text(slot.displayName) },
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (uiState.filteredHabits.isEmpty()) {
                    EmptyStateView(
                        title = "No habits in this slot",
                        subtitle = "Consistency is the mother of mastery. Forge a habit to build unstoppable momentum.",
                        actionButtonText = "Create Habit",
                        onActionClick = {
                            habitToEdit = null
                            showAddDialog = true
                        },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("habits_list")
                    ) {
                        items(uiState.filteredHabits, key = { it.id }) { habit ->
                            val logsSet = uiState.allLogs
                                .filter { it.habitId == habit.id }
                                .map { it.dateString }
                                .toSet()

                            HabitItemCard(
                                habit = habit,
                                recentLogDates = logsSet,
                                onToggleDate = { dateStr ->
                                    viewModel.toggleHabitDate(habit.id, dateStr)
                                },
                                onEdit = {
                                    habitToEdit = habit
                                    showAddDialog = true
                                },
                                onDelete = {
                                    habitToDelete = habit
                                }
                            )
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            HabitAddEditDialog(
                initialHabit = habitToEdit,
                onDismiss = {
                    showAddDialog = false
                    habitToEdit = null
                },
                onSave = { savedHabit ->
                    viewModel.saveHabit(savedHabit)
                    showAddDialog = false
                    habitToEdit = null
                    scope.launch { snackbarHostState.showSnackbar("Habit saved") }
                }
            )
        }

        if (habitToDelete != null) {
            ConfirmDeleteDialog(
                message = "Are you sure you want to delete habit \"${habitToDelete?.name}\" and its streak history?",
                onConfirm = {
                    val habit = habitToDelete ?: return@ConfirmDeleteDialog
                    viewModel.deleteHabit(habit)
                    habitToDelete = null
                    scope.launch { snackbarHostState.showSnackbar("Habit deleted") }
                },
                onDismiss = { habitToDelete = null }
            )
        }
    }
}
