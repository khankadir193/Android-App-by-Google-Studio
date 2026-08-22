package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "lifepilot_preferences")

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

data class UserPreferences(
    val userName: String = "Captain",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val hasCompletedOnboarding: Boolean = false,
    val isNotificationsEnabled: Boolean = true,
    val enableSoundAndHaptics: Boolean = true
)

class UserPreferencesRepository(private val context: Context) {

    private object PreferenceKeys {
        val USER_NAME = stringPreferencesKey("user_name")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
        val IS_NOTIFICATIONS_ENABLED = booleanPreferencesKey("is_notifications_enabled")
        val ENABLE_SOUND_HAPTICS = booleanPreferencesKey("enable_sound_haptics")
    }

    val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val userName = preferences[PreferenceKeys.USER_NAME] ?: "Captain"
            val themeString = preferences[PreferenceKeys.THEME_MODE] ?: ThemeMode.SYSTEM.name
            val themeMode = try {
                ThemeMode.valueOf(themeString)
            } catch (e: Exception) {
                ThemeMode.SYSTEM
            }
            val hasCompletedOnboarding = preferences[PreferenceKeys.HAS_COMPLETED_ONBOARDING] ?: false
            val isNotificationsEnabled = preferences[PreferenceKeys.IS_NOTIFICATIONS_ENABLED] ?: true
            val enableSoundHaptics = preferences[PreferenceKeys.ENABLE_SOUND_HAPTICS] ?: true

            UserPreferences(
                userName = userName,
                themeMode = themeMode,
                hasCompletedOnboarding = hasCompletedOnboarding,
                isNotificationsEnabled = isNotificationsEnabled,
                enableSoundAndHaptics = enableSoundHaptics
            )
        }

    suspend fun updateUserName(name: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.USER_NAME] = name.trim()
        }
    }

    suspend fun updateThemeMode(themeMode: ThemeMode) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.THEME_MODE] = themeMode.name
        }
    }

    suspend fun updateNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.IS_NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.HAS_COMPLETED_ONBOARDING] = completed
        }
    }

    suspend fun setSoundAndHaptics(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.ENABLE_SOUND_HAPTICS] = enabled
        }
    }
}
