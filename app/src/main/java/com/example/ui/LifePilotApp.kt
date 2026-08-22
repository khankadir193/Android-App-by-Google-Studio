package com.example.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.LifePilotBottomBar
import com.example.ui.navigation.Screen
import com.example.ui.screens.goals.GoalsScreen
import com.example.ui.screens.goals.GoalsViewModel
import com.example.ui.screens.habits.HabitsScreen
import com.example.ui.screens.habits.HabitsViewModel
import com.example.ui.screens.insights.InsightsScreen
import com.example.ui.screens.insights.InsightsViewModel
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.settings.SettingsViewModel
import com.example.ui.screens.tasks.TasksScreen
import com.example.ui.screens.tasks.TasksViewModel
import com.example.ui.screens.today.TodayScreen
import com.example.ui.screens.today.TodayViewModel

@Composable
fun LifePilotApp(
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Today.route

    val showBottomBar = currentRoute in Screen.bottomNavItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                LifePilotBottomBar(
                    currentRoute = currentRoute,
                    onNavigateToRoute = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Today.route,
            enterTransition = { fadeIn(animationSpec = tween(220)) },
            exitTransition = { fadeOut(animationSpec = tween(220)) },
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Today.route) {
                val viewModel: TodayViewModel = viewModel(factory = AppViewModelProvider.Factory)
                TodayScreen(
                    viewModel = viewModel,
                    onOpenSettings = { navController.navigate(Screen.Settings.route) },
                    onNavigateToTasks = {
                        navController.navigate(Screen.Tasks.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToHabits = {
                        navController.navigate(Screen.Habits.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(Screen.Tasks.route) {
                val viewModel: TasksViewModel = viewModel(factory = AppViewModelProvider.Factory)
                TasksScreen(
                    viewModel = viewModel,
                    onOpenSettings = { navController.navigate(Screen.Settings.route) }
                )
            }

            composable(Screen.Habits.route) {
                val viewModel: HabitsViewModel = viewModel(factory = AppViewModelProvider.Factory)
                HabitsScreen(
                    viewModel = viewModel,
                    onOpenSettings = { navController.navigate(Screen.Settings.route) }
                )
            }

            composable(Screen.Goals.route) {
                val viewModel: GoalsViewModel = viewModel(factory = AppViewModelProvider.Factory)
                GoalsScreen(
                    viewModel = viewModel,
                    onOpenSettings = { navController.navigate(Screen.Settings.route) }
                )
            }

            composable(Screen.Insights.route) {
                val viewModel: InsightsViewModel = viewModel(factory = AppViewModelProvider.Factory)
                InsightsScreen(
                    viewModel = viewModel,
                    onOpenSettings = { navController.navigate(Screen.Settings.route) }
                )
            }

            composable(Screen.Settings.route) {
                val viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory)
                SettingsScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
