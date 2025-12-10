package com.emotional.diary.util

import java.text.SimpleDateFormat
import java.util.*

/**
 * Утилиты для работы с датой и временем
 */
object DateTimeUtils {

    /**
     * Получить начало дня (00:00:00) в UTC миллисекундах
     */
    fun getStartOfDay(timestamp: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    /**
     * Получить конец дня (23:59:59.999) в UTC миллисекундах
     */
    fun getEndOfDay(timestamp: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.timeInMillis
    }

    /**
     * Получить начало сегодняшнего дня
     */
    fun getStartOfToday(): Long {
        return getStartOfDay(System.currentTimeMillis())
    }

    /**
     * Получить конец сегодняшнего дня
     */
    fun getEndOfToday(): Long {
        return getEndOfDay(System.currentTimeMillis())
    }

    /**
     * Форматирование даты для отображения
     */
    fun formatDate(timestamp: Long, pattern: String = "dd.MM.yyyy"): String {
        val sdf = SimpleDateFormat(pattern, Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    /**
     * Форматирование времени для отображения
     */
    fun formatTime(timestamp: Long, pattern: String = "HH:mm"): String {
        val sdf = SimpleDateFormat(pattern, Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    /**
     * Форматирование даты и времени
     */
    fun formatDateTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    /**
     * Проверка, является ли дата сегодняшней
     */
    fun isToday(timestamp: Long): Boolean {
        val today = getStartOfToday()
        val endOfToday = getEndOfToday()
        return timestamp in today..endOfToday
    }

    /**
     * Проверка, является ли дата вчерашней
     */
    fun isYesterday(timestamp: Long): Boolean {
        val yesterday = getStartOfToday() - 24 * 60 * 60 * 1000
        val endOfYesterday = getEndOfDay(yesterday)
        return timestamp in yesterday..endOfYesterday
    }

    /**
     * Получить относительное время (Сегодня, Вчера, дата)
     */
    fun getRelativeTime(timestamp: Long): String {
        return when {
            isToday(timestamp) -> "Сегодня"
            isYesterday(timestamp) -> "Вчера"
            else -> formatDate(timestamp)
        }
    }
}
