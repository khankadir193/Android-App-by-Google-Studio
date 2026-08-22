package com.example.ui.screens.goals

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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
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
import com.example.data.local.entity.GoalEntity
import com.example.data.model.Category
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GoalAddEditDialog
import com.example.ui.components.GoalItemCard
import com.example.ui.components.LifePilotTopAppBar
import com.example.ui.components.StatCard
import com.example.ui.theme.PrimaryIndigo
import kotlinx.coroutines.launch

@Composable
fun GoalsScreen(
    viewModel: GoalsViewModel,
    onOpenSettings: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showAddDialog by remember { mutableStateOf(false) }
    var goalToEdit by remember { mutableStateOf<GoalEntity?>(null) }
    var goalToDelete by remember { mutableStateOf<GoalEntity?>(null) }

    Scaffold(
        topBar = {
            LifePilotTopAppBar(
                title = "Long-Term Goals",
                onOpenSettings = onOpenSettings
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    goalToEdit = null
                    showAddDialog = true
                },
                containerColor = PrimaryIndigo,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("goals_add_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "New Goal")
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
                // Goals Stats
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    StatCard(
                        title = "Active Goals",
                        value = "${uiState.activeGoalsCount}",
                        subtitle = "In progress",
                        icon = Icons.Filled.Flag,
                        accentColor = PrimaryIndigo,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Achieved",
                        value = "${uiState.completedGoalsCount}",
                        subtitle = "100% completed",
                        icon = Icons.Filled.EmojiEvents,
                        accentColor = Color(0xFF10B981),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Category & Status Filters
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    FilterChip(
                        selected = !uiState.showCompletedOnly,
                        onClick = { viewModel.setShowCompletedOnly(false) },
                        label = { Text("Active (${uiState.activeGoalsCount})") },
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    FilterChip(
                        selected = uiState.showCompletedOnly,
                        onClick = { viewModel.setShowCompletedOnly(true) },
                        label = { Text("Achieved (${uiState.completedGoalsCount})") },
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    FilterChip(
                        selected = uiState.selectedCategory == null,
                        onClick = { viewModel.setCategoryFilter(null) },
                        label = { Text("All Categories") },
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    Category.entries.forEach { cat ->
                        FilterChip(
                            selected = uiState.selectedCategory == cat,
                            onClick = { viewModel.setCategoryFilter(cat) },
                            label = { Text(cat.displayName) },
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (uiState.filteredGoals.isEmpty()) {
                    EmptyStateView(
                        title = if (uiState.showCompletedOnly) "No achieved goals yet" else "No active goals",
                        subtitle = "Define your vision and break it down into actionable milestones.",
                        actionButtonText = "Set Goal",
                        onActionClick = {
                            goalToEdit = null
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
                            .testTag("goals_list")
                    ) {
                        items(uiState.filteredGoals, key = { it.id }) { goal ->
                            GoalItemCard(
                                goal = goal,
                                onToggleMilestone = { milestoneId ->
                                    viewModel.toggleMilestone(goal.id, milestoneId)
                                    scope.launch { snackbarHostState.showSnackbar("Milestone updated!") }
                                },
                                onEdit = {
                                    goalToEdit = goal
                                    showAddDialog = true
                                },
                                onDelete = {
                                    goalToDelete = goal
                                }
                            )
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            GoalAddEditDialog(
                initialGoal = goalToEdit,
                onDismiss = {
                    showAddDialog = false
                    goalToEdit = null
                },
                onSave = { savedGoal ->
                    viewModel.saveGoal(savedGoal)
                    showAddDialog = false
                    goalToEdit = null
                    scope.launch { snackbarHostState.showSnackbar("Goal saved") }
                }
            )
        }

        if (goalToDelete != null) {
            ConfirmDeleteDialog(
                message = "Are you sure you want to delete goal \"${goalToDelete?.title}\"?",
                onConfirm = {
                    val goal = goalToDelete ?: return@ConfirmDeleteDialog
                    viewModel.deleteGoal(goal)
                    goalToDelete = null
                    scope.launch { snackbarHostState.showSnackbar("Goal deleted") }
                },
                onDismiss = { goalToDelete = null }
            )
        }
    }
}
