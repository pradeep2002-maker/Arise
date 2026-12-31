package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "my_tasks_prefs")

data class UserPreferences(
  val themeMode: ThemeMode = ThemeMode.DARK,
  val displayName: String = "",
  val remindersEnabled: Boolean = true,
)

class PreferencesRepository(private val context: Context) {
  private val themeModeKey = stringPreferencesKey("theme_mode")
  private val displayNameKey = stringPreferencesKey("display_name")
  private val remindersEnabledKey = booleanPreferencesKey("reminders_enabled")

  val preferences: Flow<UserPreferences> =
    context.dataStore.data.map { prefs ->
      val modeName = prefs[themeModeKey] ?: ThemeMode.DARK.name
      val mode = runCatching { ThemeMode.valueOf(modeName) }.getOrDefault(ThemeMode.DARK)
      UserPreferences(
        themeMode = mode,
        displayName = prefs[displayNameKey] ?: "",
        remindersEnabled = prefs[remindersEnabledKey] ?: true,
      )
    }

  suspend fun getCurrentPreferences(): UserPreferences = preferences.first()

  suspend fun setThemeMode(mode: ThemeMode) {
    context.dataStore.edit { it[themeModeKey] = mode.name }
  }

  suspend fun setDisplayName(name: String) {
    context.dataStore.edit { it[displayNameKey] = name.trim() }
  }

  suspend fun setRemindersEnabled(enabled: Boolean) {
    context.dataStore.edit { it[remindersEnabledKey] = enabled }
  }
}
