package com.emotional.diary.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Хранение текущего настроения пользователя
 */
@Entity(tableName = "moods")
data class MoodEntity(
    @PrimaryKey
    val userId: String,
    val currentMood: String,      // Смайлик или код эмоции
    val updatedAt: Long            // UTC timestamp
)
