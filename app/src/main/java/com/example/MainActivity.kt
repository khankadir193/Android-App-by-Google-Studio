package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.data.preferences.ThemeMode
import com.example.ui.LifePilotApp
import com.example.ui.theme.LifePilotTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as LifePilotApplication
        val preferencesRepo = app.container.userPreferencesRepository

        setContent {
            val userPreferences by preferencesRepo.userPreferencesFlow.collectAsState(
                initial = com.example.data.preferences.UserPreferences()
            )

            LifePilotTheme(
                themeMode = userPreferences.themeMode,
                dynamicColor = false
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    LifePilotApp()
                }
            }
        }
    }
}
