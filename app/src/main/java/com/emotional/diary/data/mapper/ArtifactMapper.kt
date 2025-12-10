package com.emotional.diary.data.mapper

import com.emotional.diary.data.local.entity.ArtifactEntity
import com.emotional.diary.data.remote.model.ArtifactDto

/**
 * Конвертация между Room Entity и Firestore DTO
 */

fun ArtifactEntity.toDto(): ArtifactDto {
    return ArtifactDto(
        id = id,
        emotion = emotion,
        intensity = intensity,
        title = title,
        description = description,
        category = category,
        remoteImageUrl = remoteImageUrl,
        dateTimeUtc = dateTimeUtc,
        location = location,
        userId = userId,
        deleted = isDeleted,
        updatedAt = null  // будет установлено через @ServerTimestamp
    )
}

fun ArtifactDto.toEntity(
    localImageUri: String? = null,
    isSynced: Boolean = true
): ArtifactEntity {
    return ArtifactEntity(
        id = id,
        emotion = emotion,
        intensity = intensity,
        title = title,
        description = description,
        category = category,
        localImageUri = localImageUri,
        remoteImageUrl = remoteImageUrl,
        dateTimeUtc = dateTimeUtc,
        location = location,
        userId = userId,
        isSynced = isSynced,
        isDeleted = deleted,
        localUpdatedAt = updatedAt?.time ?: System.currentTimeMillis(),
        cloudUpdatedAt = updatedAt?.time
    )
}
