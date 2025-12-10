package com.emotional.diary.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emotional.diary.notification.ReminderScheduler
import com.emotional.diary.preferences.UserPreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val userPreferences: UserPreferences,
    private val reminderScheduler: ReminderScheduler,
    private val context: Context
) : ViewModel() {

    // Тема
    val theme: StateFlow<String> = userPreferences.theme
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences.DEFAULT_THEME
        )

    // Уведомления
    val notificationsEnabled: StateFlow<Boolean> = userPreferences.notificationsEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences.DEFAULT_NOTIFICATIONS_ENABLED
        )

    val notificationTimeHour: StateFlow<Int> = userPreferences.notificationTimeHour
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences.DEFAULT_NOTIFICATION_HOUR
        )

    val notificationTimeMinute: StateFlow<Int> = userPreferences.notificationTimeMinute
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences.DEFAULT_NOTIFICATION_MINUTE
        )

    val notificationFrequency: StateFlow<String> = userPreferences.notificationFrequency
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences.DEFAULT_NOTIFICATION_FREQUENCY
        )

    /**
     * Изменить тему
     */
    fun setTheme(theme: String) {
        viewModelScope.launch {
            userPreferences.setTheme(theme)
        }
    }

    /**
     * Включить/выключить уведомления
     */
    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setNotificationsEnabled(enabled)

            if (enabled) {
                // Запланировать уведомления
                scheduleNotifications()
            } else {
                // Отменить уведомления
                reminderScheduler.cancelReminders()
            }
        }
    }

    /**
     * Установить время уведомления
     */
    fun setNotificationTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            userPreferences.setNotificationTime(hour, minute)
            if (notificationsEnabled.value) {
                scheduleNotifications()
            }
        }
    }

    /**
     * Установить частоту уведомлений
     */
    fun setNotificationFrequency(frequency: String) {
        viewModelScope.launch {
            userPreferences.setNotificationFrequency(frequency)
            if (notificationsEnabled.value) {
                scheduleNotifications()
            }
        }
    }

    /**
     * Запланировать уведомления на основе настроек
     */
    private fun scheduleNotifications() {
        val hour = notificationTimeHour.value
        val minute = notificationTimeMinute.value
        val frequency = notificationFrequency.value

        when (frequency) {
            "daily" -> reminderScheduler.scheduleDailyReminder(hour, minute)
            "weekly" -> reminderScheduler.scheduleWeeklyReminder(
                java.util.Calendar.MONDAY,
                hour,
                minute
            )
        }
    }
}
