package com.emotional.diary.data.repository

import com.emotional.diary.data.local.dao.ArtifactDao
import com.emotional.diary.data.local.entity.ArtifactEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

/**
 * Repository для работы с артефактами
 * Room = единственный источник правды
 */
class ArtifactRepository(
    private val artifactDao: ArtifactDao
) {

    fun getAllArtifacts(userId: String): Flow<List<ArtifactEntity>> {
        return artifactDao.getAllArtifactsFlow(userId)
    }

    fun getArtifactById(id: String): Flow<ArtifactEntity?> {
        return artifactDao.getArtifactByIdFlow(id)
    }

    suspend fun getArtifactByIdOnce(id: String): ArtifactEntity? {
        return artifactDao.getArtifactById(id)
    }

    fun getArtifactsByDateRange(
        userId: String,
        startTime: Long,
        endTime: Long
    ): Flow<List<ArtifactEntity>> {
        return artifactDao.getArtifactsByDateRangeFlow(userId, startTime, endTime)
    }

    fun getArtifactsByEmotion(userId: String, emotion: String): Flow<List<ArtifactEntity>> {
        return artifactDao.getArtifactsByEmotion(userId, emotion)
    }

    fun getArtifactsByCategory(userId: String, category: String): Flow<List<ArtifactEntity>> {
        return artifactDao.getArtifactsByCategory(userId, category)
    }

    fun searchArtifacts(userId: String, query: String): Flow<List<ArtifactEntity>> {
        return artifactDao.searchArtifacts(userId, query)
    }

    fun getLatestArtifacts(userId: String, limit: Int): Flow<List<ArtifactEntity>> {
        return artifactDao.getLatestArtifactsFlow(userId, limit)
    }

    suspend fun getLatestArtifactsOnce(userId: String, limit: Int): List<ArtifactEntity> {
        return artifactDao.getLatestArtifacts(userId, limit)
    }

    /**
     * Создание нового артефакта
     */
    suspend fun createArtifact(
        userId: String,
        emotion: String,
        intensity: Int,
        title: String,
        description: String,
        category: String,
        localImageUri: String?,
        dateTimeUtc: Long,
        location: String?
    ): String {
        val artifactId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()

        val artifact = ArtifactEntity(
            id = artifactId,
            emotion = emotion,
            intensity = intensity,
            title = title,
            description = description,
            category = category,
            localImageUri = localImageUri,
            remoteImageUrl = null,
            dateTimeUtc = dateTimeUtc,
            location = location,
            userId = userId,
            isSynced = false,
            isDeleted = false,
            localUpdatedAt = now,
            cloudUpdatedAt = null
        )

        artifactDao.insertArtifact(artifact)
        return artifactId
    }

    /**
     * Обновление артефакта
     */
    suspend fun updateArtifact(artifact: ArtifactEntity) {
        val updatedArtifact = artifact.copy(
            localUpdatedAt = System.currentTimeMillis(),
            isSynced = false
        )
        artifactDao.updateArtifact(updatedArtifact)
    }

    /**
     * Мягкое удаление артефакта
     */
    suspend fun deleteArtifact(id: String) {
        artifactDao.softDeleteArtifact(id, System.currentTimeMillis())
    }

    /**
     * Получение всех несинхронизированных артефактов
     */
    suspend fun getUnsyncedArtifacts(userId: String): List<ArtifactEntity> {
        return artifactDao.getUnsyncedArtifacts(userId)
    }

    /**
     * Обновление статуса синхронизации
     */
    suspend fun updateSyncStatus(id: String, isSynced: Boolean) {
        artifactDao.updateSyncStatus(id, isSynced)
    }

    /**
     * Физическое удаление артефакта (после успешного удаления из Firestore)
     */
    suspend fun hardDeleteArtifact(id: String) {
        artifactDao.hardDeleteArtifact(id)
    }

    /**
     * Вставка или обновление списка артефактов (из Firestore)
     */
    suspend fun insertOrUpdateArtifacts(artifacts: List<ArtifactEntity>) {
        artifactDao.insertArtifacts(artifacts)
    }

    /**
     * Вставка артефакта
     */
    suspend fun insertArtifact(artifact: ArtifactEntity) {
        artifactDao.insertArtifact(artifact)
    }

    /**
     * Статистика
     */
    suspend fun getArtifactCountByDateRange(
        userId: String,
        startTime: Long,
        endTime: Long
    ): Int {
        return artifactDao.getArtifactCountByDateRange(userId, startTime, endTime)
    }

    suspend fun getPositiveArtifactCount(
        userId: String,
        startTime: Long,
        endTime: Long
    ): Int {
        return artifactDao.getPositiveArtifactCount(userId, startTime, endTime)
    }

    suspend fun getNegativeArtifactCount(
        userId: String,
        startTime: Long,
        endTime: Long
    ): Int {
        return artifactDao.getNegativeArtifactCount(userId, startTime, endTime)
    }

    /**
     * Удаление всех артефактов пользователя (при logout)
     */
    suspend fun deleteAllArtifactsForUser(userId: String) {
        artifactDao.deleteAllArtifactsForUser(userId)
    }
}
