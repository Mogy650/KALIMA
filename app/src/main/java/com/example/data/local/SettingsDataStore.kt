package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.kalimaDataStore: DataStore<Preferences> by preferencesDataStore(name = "kalima_settings")

data class UserSettings(
    val isDarkMode: Boolean = true,
    val languageCode: String = "ar",
    val showWatermark: Boolean = true,
    val dailyNotificationEnabled: Boolean = false,
    val notificationHour: Int = 9,
    val notificationMinute: Int = 0
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val SHOW_WATERMARK = booleanPreferencesKey("show_watermark")
        val DAILY_NOTIFICATION_ENABLED = booleanPreferencesKey("daily_notification_enabled")
        val NOTIFICATION_HOUR = intPreferencesKey("notification_hour")
        val NOTIFICATION_MINUTE = intPreferencesKey("notification_minute")
    }

    val settingsFlow: Flow<UserSettings> = context.kalimaDataStore.data.map { prefs ->
        UserSettings(
            isDarkMode = prefs[Keys.DARK_MODE] ?: true,
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "ar",
            showWatermark = prefs[Keys.SHOW_WATERMARK] ?: true,
            dailyNotificationEnabled = prefs[Keys.DAILY_NOTIFICATION_ENABLED] ?: false,
            notificationHour = prefs[Keys.NOTIFICATION_HOUR] ?: 9,
            notificationMinute = prefs[Keys.NOTIFICATION_MINUTE] ?: 0
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.kalimaDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setLanguage(code: String) {
        context.kalimaDataStore.edit { it[Keys.LANGUAGE_CODE] = code }
    }

    suspend fun setShowWatermark(show: Boolean) {
        context.kalimaDataStore.edit { it[Keys.SHOW_WATERMARK] = show }
    }

    suspend fun setDailyNotificationEnabled(enabled: Boolean) {
        context.kalimaDataStore.edit { it[Keys.DAILY_NOTIFICATION_ENABLED] = enabled }
    }

    suspend fun setNotificationTime(hour: Int, minute: Int) {
        context.kalimaDataStore.edit {
            it[Keys.NOTIFICATION_HOUR] = hour.coerceIn(0, 23)
            it[Keys.NOTIFICATION_MINUTE] = minute.coerceIn(0, 59)
        }
    }
}
