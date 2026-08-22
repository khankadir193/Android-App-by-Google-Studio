package com.example.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.LifePilotApplication
import com.example.ui.screens.goals.GoalsViewModel
import com.example.ui.screens.habits.HabitsViewModel
import com.example.ui.screens.insights.InsightsViewModel
import com.example.ui.screens.settings.SettingsViewModel
import com.example.ui.screens.tasks.TasksViewModel
import com.example.ui.screens.today.TodayViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            val app = lifePilotApplication()
            TodayViewModel(
                repository = app.container.repository,
                preferencesRepository = app.container.userPreferencesRepository
            )
        }
        initializer {
            val app = lifePilotApplication()
            TasksViewModel(
                repository = app.container.repository
            )
        }
        initializer {
            val app = lifePilotApplication()
            HabitsViewModel(
                repository = app.container.repository
            )
        }
        initializer {
            val app = lifePilotApplication()
            GoalsViewModel(
                repository = app.container.repository
            )
        }
        initializer {
            val app = lifePilotApplication()
            InsightsViewModel(
                repository = app.container.repository
            )
        }
        initializer {
            val app = lifePilotApplication()
            SettingsViewModel(
                preferencesRepository = app.container.userPreferencesRepository,
                lifePilotRepository = app.container.repository
            )
        }
    }
}

fun CreationExtras.lifePilotApplication(): LifePilotApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as LifePilotApplication)
