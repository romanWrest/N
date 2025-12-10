package com.emotional.diary.data.remote.model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

/**
 * DTO для Firestore
 */
data class ArtifactDto(
    val id: String = "",
    val emotion: String = "",
    val intensity: Int = 0,
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val remoteImageUrl: String? = null,
    val dateTimeUtc: Long = 0L,
    val location: String? = null,
    val userId: String = "",
    val deleted: Boolean = false,              // для маркировки удаленных записей в Firestore
    @ServerTimestamp
    val updatedAt: Date? = null                 // автоматическая серверная временная метка
) {
    // Пустой конструктор для Firestore
    constructor() : this(
        id = "",
        emotion = "",
        intensity = 0,
        title = "",
        description = "",
        category = "",
        remoteImageUrl = null,
        dateTimeUtc = 0L,
        location = null,
        userId = "",
        deleted = false,
        updatedAt = null
    )
}
