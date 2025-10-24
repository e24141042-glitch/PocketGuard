package com.vic.agora.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vic.agora.ui.theme.ThemeOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Create a DataStore instance at the module level
val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(name = "theme_preferences")

/**
 * Repository for managing theme preferences using DataStore
 */
class ThemePreferences(private val context: Context) {
    
    companion object {
        private val THEME_KEY = stringPreferencesKey("theme")
    }
    
    /**
     * Get the saved theme preference as a Flow
     */
    val themeFlow: Flow<ThemeOption> = context.themeDataStore.data
        .map { preferences ->
            val themeName = preferences[THEME_KEY] ?: ThemeOption.System.name
            try {
                ThemeOption.valueOf(themeName)
            } catch (e: IllegalArgumentException) {
                ThemeOption.System
            }
        }
    
    /**
     * Save the theme preference
     */
    suspend fun saveTheme(theme: ThemeOption) {
        context.themeDataStore.edit { preferences ->
            preferences[THEME_KEY] = theme.name
        }
    }
}