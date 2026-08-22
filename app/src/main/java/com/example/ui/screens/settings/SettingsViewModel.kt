package com.example.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.LifePilotRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val userName: String = "Captain",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val isNotificationsEnabled: Boolean = true,
    val exportedJson: String? = null,
    val importSuccess: Boolean? = null,
    val isLoading: Boolean = false
)

class SettingsViewModel(
    private val preferencesRepository: UserPreferencesRepository,
    private val lifePilotRepository: LifePilotRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = preferencesRepository.userPreferencesFlow
        .combine(MutableStateFlow<String?>(null)) { prefs, _ ->
            SettingsUiState(
                userName = prefs.userName,
                themeMode = prefs.themeMode,
                isNotificationsEnabled = prefs.isNotificationsEnabled,
                isLoading = false
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SettingsUiState(isLoading = true)
        )

    fun updateUserName(name: String) {
        viewModelScope.launch {
            preferencesRepository.updateUserName(name)
        }
    }

    fun updateThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.updateThemeMode(themeMode)
        }
    }

    fun updateNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateNotificationsEnabled(enabled)
        }
    }

    suspend fun exportData(): String {
        return lifePilotRepository.exportDataJson()
    }

    suspend fun importData(json: String): Boolean {
        return lifePilotRepository.importDataJson(json)
    }

    fun clearAllData() {
        viewModelScope.launch {
            lifePilotRepository.clearAllData()
        }
    }
}
