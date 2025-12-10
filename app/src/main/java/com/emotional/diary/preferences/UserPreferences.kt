package com.emotional.diary.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Управление настройками пользователя через DataStore
 */
class UserPreferences(private val context: Context) {

    companion object {
        private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

        // Ключи настроек
        val KEY_THEME = stringPreferencesKey("theme")
        val KEY_NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val KEY_NOTIFICATION_TIME_HOUR = intPreferencesKey("notification_time_hour")
        val KEY_NOTIFICATION_TIME_MINUTE = intPreferencesKey("notification_time_minute")
        val KEY_NOTIFICATION_FREQUENCY = stringPreferencesKey("notification_frequency")

        // Значения по умолчанию
        const val DEFAULT_THEME = "system" // "light", "dark", "system"
        const val DEFAULT_NOTIFICATIONS_ENABLED = false
        const val DEFAULT_NOTIFICATION_HOUR = 20
        const val DEFAULT_NOTIFICATION_MINUTE = 0
        const val DEFAULT_NOTIFICATION_FREQUENCY = "daily" // "daily", "weekly"
    }

    /**
     * Тема приложения
     */
    val theme: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_THEME] ?: DEFAULT_THEME
    }

    suspend fun setTheme(theme: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_THEME] = theme
        }
    }

    /**
     * Уведомления включены
     */
    val notificationsEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_NOTIFICATIONS_ENABLED] ?: DEFAULT_NOTIFICATIONS_ENABLED
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_NOTIFICATIONS_ENABLED] = enabled
        }
    }

    /**
     * Время уведомления
     */
    val notificationTimeHour: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[KEY_NOTIFICATION_TIME_HOUR] ?: DEFAULT_NOTIFICATION_HOUR
    }

    val notificationTimeMinute: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[KEY_NOTIFICATION_TIME_MINUTE] ?: DEFAULT_NOTIFICATION_MINUTE
    }

    suspend fun setNotificationTime(hour: Int, minute: Int) {
        context.dataStore.edit { preferences ->
            preferences[KEY_NOTIFICATION_TIME_HOUR] = hour
            preferences[KEY_NOTIFICATION_TIME_MINUTE] = minute
        }
    }

    /**
     * Частота уведомлений
     */
    val notificationFrequency: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_NOTIFICATION_FREQUENCY] ?: DEFAULT_NOTIFICATION_FREQUENCY
    }

    suspend fun setNotificationFrequency(frequency: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_NOTIFICATION_FREQUENCY] = frequency
        }
    }

    /**
     * Очистка всех настроек
     */
    suspend fun clearAll() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
