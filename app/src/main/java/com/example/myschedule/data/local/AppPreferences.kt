package com.example.myschedule.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

@Singleton
class AppPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    companion object {
        private val KEY_THEME_MODE = intPreferencesKey("theme_mode")
        private val KEY_LANGUAGE = stringPreferencesKey("app_language")
        private val KEY_IS_FIRST_LAUNCH = booleanPreferencesKey("is_first_launch")
    }

    val isDarkTheme: Flow<Boolean?> = dataStore.data.map { prefs ->
        when (prefs[KEY_THEME_MODE] ?: -1) {
            0 -> false
            1 -> true
            else -> null
        }
    }

    suspend fun setDarkTheme(isDark: Boolean?) {
        val mode = when (isDark) {
            false -> 0
            true -> 1
            null -> -1
        }
        dataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = mode
        }
    }

    val languageTag: Flow<String> = dataStore.data.map { prefs ->
        prefs[KEY_LANGUAGE] ?: Locale.getDefault().language
    }

    suspend fun setLanguageTag(language: String) {
        dataStore.edit { prefs ->
            prefs[KEY_LANGUAGE] = language
        }
    }

    val isFirstLaunch: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_IS_FIRST_LAUNCH] ?: true
    }

    suspend fun setFirstLaunchCompleted() {
        dataStore.edit { prefs ->
            prefs[KEY_IS_FIRST_LAUNCH] = false
        }
    }
}