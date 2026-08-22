package com.example

import android.app.Application
import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.LifePilotRepository
import com.example.data.repository.LifePilotRepositoryImpl

interface AppContainer {
    val repository: LifePilotRepository
    val userPreferencesRepository: UserPreferencesRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    private val database: AppDatabase by lazy {
        AppDatabase.getDatabase(context)
    }

    override val repository: LifePilotRepository by lazy {
        LifePilotRepositoryImpl(
            taskDao = database.taskDao(),
            habitDao = database.habitDao(),
            goalDao = database.goalDao(),
            dailyReflectionDao = database.dailyReflectionDao()
        )
    }

    override val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context)
    }
}

class LifePilotApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
