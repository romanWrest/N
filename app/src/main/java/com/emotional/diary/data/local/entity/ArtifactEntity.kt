package com.emotional.diary.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "artifacts")
data class ArtifactEntity(
    @PrimaryKey
    val id: String,
    val emotion: String,
    val intensity: Int,
    val title: String,
    val description: String,
    val category: String,
    val localImageUri: String? = null,       // до загрузки в Storage
    val remoteImageUrl: String? = null,      // URL из Storage
    val dateTimeUtc: Long,                    // UTC timestamp
    val location: String? = null,
    val userId: String,                       // Firebase UID
    val isSynced: Boolean = false,
    val isDeleted: Boolean = false,
    val localUpdatedAt: Long,                 // локальное время изменения (UTC millis)
    val cloudUpdatedAt: Long? = null          // серверное время Firestore (UTC millis)
)
