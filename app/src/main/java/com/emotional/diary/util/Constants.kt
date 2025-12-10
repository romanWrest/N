package com.emotional.diary.util

/**
 * Константы приложения
 */
object Constants {

    // Эмоции
    val EMOTIONS = listOf(
        Emotion("happy", "😊", "Счастье"),
        Emotion("sad", "😢", "Грусть"),
        Emotion("angry", "😠", "Злость"),
        Emotion("anxious", "😰", "Тревога"),
        Emotion("excited", "🤩", "Восторг"),
        Emotion("loved", "🥰", "Любовь"),
        Emotion("grateful", "🙏", "Благодарность"),
        Emotion("stressed", "😫", "Стресс"),
        Emotion("calm", "😌", "Спокойствие"),
        Emotion("confused", "😕", "Растерянность")
    )

    // Категории артефактов
    val CATEGORIES = listOf(
        "photo" to "Фото",
        "event" to "Событие",
        "thought" to "Мысль",
        "note" to "Заметка",
        "object" to "Объект"
    )

    // Интенсивность эмоций
    const val MIN_INTENSITY = 1
    const val MAX_INTENSITY = 10

    // Положительные эмоции (для статистики)
    val POSITIVE_EMOTIONS = setOf("happy", "excited", "loved", "grateful", "calm")

    // Отрицательные эмоции (для статистики)
    val NEGATIVE_EMOTIONS = setOf("sad", "angry", "anxious", "stressed", "confused")
}

data class Emotion(
    val id: String,
    val emoji: String,
    val name: String
)
