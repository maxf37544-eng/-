package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.userPreferencesDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "smart_notes_prefs")

data class UserPreferences(
  val isDarkTheme: Boolean = false,
  val isListView: Boolean = false,
  val hasSeededWelcome: Boolean = false,
)

class UserPreferencesRepository(private val context: Context) {

  private object Keys {
    val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
    val IS_LIST_VIEW = booleanPreferencesKey("is_list_view")
    val HAS_SEEDED_WELCOME = booleanPreferencesKey("has_seeded_welcome")
  }

  val preferencesFlow: Flow<UserPreferences> =
    context.userPreferencesDataStore.data.map { prefs ->
      UserPreferences(
        isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: false,
        isListView = prefs[Keys.IS_LIST_VIEW] ?: false,
        hasSeededWelcome = prefs[Keys.HAS_SEEDED_WELCOME] ?: false,
      )
    }

  suspend fun getHasSeededWelcome(): Boolean =
    context.userPreferencesDataStore.data.first()[Keys.HAS_SEEDED_WELCOME] ?: false

  suspend fun markWelcomeSeeded() {
    context.userPreferencesDataStore.edit { it[Keys.HAS_SEEDED_WELCOME] = true }
  }

  suspend fun setDarkTheme(isDark: Boolean) {
    context.userPreferencesDataStore.edit { it[Keys.IS_DARK_THEME] = isDark }
  }

  suspend fun setListView(isList: Boolean) {
    context.userPreferencesDataStore.edit { it[Keys.IS_LIST_VIEW] = isList }
  }
}
