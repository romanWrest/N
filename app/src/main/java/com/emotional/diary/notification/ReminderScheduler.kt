package com.emotional.diary.notification

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit
import java.util.Calendar

/**
 * Планировщик напоминаний
 */
class ReminderScheduler(private val context: Context) {

    /**
     * Запланировать ежедневное напоминание
     */
    fun scheduleDailyReminder(hour: Int, minute: Int) {
        val currentTime = Calendar.getInstance()
        val reminderTime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
        }

        // Если время уже прошло сегодня, планируем на завтра
        if (reminderTime.before(currentTime)) {
            reminderTime.add(Calendar.DAY_OF_MONTH, 1)
        }

        val initialDelay = reminderTime.timeInMillis - currentTime.timeInMillis

        val dailyWorkRequest = PeriodicWorkRequestBuilder<ReminderWorker>(
            repeatInterval = 1,
            repeatIntervalTimeUnit = TimeUnit.DAYS
        )
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .addTag(ReminderWorker.WORK_NAME)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            ReminderWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.REPLACE,
            dailyWorkRequest
        )
    }

    /**
     * Запланировать еженедельное напоминание
     */
    fun scheduleWeeklyReminder(dayOfWeek: Int, hour: Int, minute: Int) {
        val currentTime = Calendar.getInstance()
        val reminderTime = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, dayOfWeek)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
        }

        // Если время уже прошло на этой неделе, планируем на следующую
        if (reminderTime.before(currentTime)) {
            reminderTime.add(Calendar.WEEK_OF_YEAR, 1)
        }

        val initialDelay = reminderTime.timeInMillis - currentTime.timeInMillis

        val weeklyWorkRequest = PeriodicWorkRequestBuilder<ReminderWorker>(
            repeatInterval = 7,
            repeatIntervalTimeUnit = TimeUnit.DAYS
        )
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .addTag(ReminderWorker.WORK_NAME)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            ReminderWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.REPLACE,
            weeklyWorkRequest
        )
    }

    /**
     * Отменить все напоминания
     */
    fun cancelReminders() {
        WorkManager.getInstance(context).cancelUniqueWork(ReminderWorker.WORK_NAME)
    }
}
