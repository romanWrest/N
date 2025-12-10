package com.emotional.diary.data.local.dao

import androidx.room.*
import com.emotional.diary.data.local.entity.ArtifactEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ArtifactDao {

    @Query("SELECT * FROM artifacts WHERE userId = :userId AND isDeleted = 0 ORDER BY dateTimeUtc DESC")
    fun getAllArtifactsFlow(userId: String): Flow<List<ArtifactEntity>>

    @Query("SELECT * FROM artifacts WHERE userId = :userId AND isDeleted = 0 ORDER BY dateTimeUtc DESC")
    suspend fun getAllArtifacts(userId: String): List<ArtifactEntity>

    @Query("SELECT * FROM artifacts WHERE id = :id AND isDeleted = 0")
    suspend fun getArtifactById(id: String): ArtifactEntity?

    @Query("SELECT * FROM artifacts WHERE id = :id AND isDeleted = 0")
    fun getArtifactByIdFlow(id: String): Flow<ArtifactEntity?>

    @Query("SELECT * FROM artifacts WHERE userId = :userId AND isSynced = 0")
    suspend fun getUnsyncedArtifacts(userId: String): List<ArtifactEntity>

    @Query("SELECT * FROM artifacts WHERE userId = :userId AND isDeleted = 0 AND dateTimeUtc >= :startTime AND dateTimeUtc <= :endTime ORDER BY dateTimeUtc DESC")
    suspend fun getArtifactsByDateRange(userId: String, startTime: Long, endTime: Long): List<ArtifactEntity>

    @Query("SELECT * FROM artifacts WHERE userId = :userId AND isDeleted = 0 AND dateTimeUtc >= :startTime AND dateTimeUtc <= :endTime ORDER BY dateTimeUtc DESC")
    fun getArtifactsByDateRangeFlow(userId: String, startTime: Long, endTime: Long): Flow<List<ArtifactEntity>>

    @Query("SELECT * FROM artifacts WHERE userId = :userId AND isDeleted = 0 AND emotion = :emotion ORDER BY dateTimeUtc DESC")
    fun getArtifactsByEmotion(userId: String, emotion: String): Flow<List<ArtifactEntity>>

    @Query("SELECT * FROM artifacts WHERE userId = :userId AND isDeleted = 0 AND category = :category ORDER BY dateTimeUtc DESC")
    fun getArtifactsByCategory(userId: String, category: String): Flow<List<ArtifactEntity>>

    @Query("SELECT * FROM artifacts WHERE userId = :userId AND isDeleted = 0 AND (title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%') ORDER BY dateTimeUtc DESC")
    fun searchArtifacts(userId: String, query: String): Flow<List<ArtifactEntity>>

    @Query("SELECT * FROM artifacts WHERE userId = :userId AND isDeleted = 0 ORDER BY dateTimeUtc DESC LIMIT :limit")
    suspend fun getLatestArtifacts(userId: String, limit: Int): List<ArtifactEntity>

    @Query("SELECT * FROM artifacts WHERE userId = :userId AND isDeleted = 0 ORDER BY dateTimeUtc DESC LIMIT :limit")
    fun getLatestArtifactsFlow(userId: String, limit: Int): Flow<List<ArtifactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArtifact(artifact: ArtifactEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArtifacts(artifacts: List<ArtifactEntity>)

    @Update
    suspend fun updateArtifact(artifact: ArtifactEntity)

    @Query("UPDATE artifacts SET isSynced = :isSynced WHERE id = :id")
    suspend fun updateSyncStatus(id: String, isSynced: Boolean)

    @Query("UPDATE artifacts SET isDeleted = 1, localUpdatedAt = :updatedAt, isSynced = 0 WHERE id = :id")
    suspend fun softDeleteArtifact(id: String, updatedAt: Long)

    @Query("DELETE FROM artifacts WHERE id = :id")
    suspend fun hardDeleteArtifact(id: String)

    @Query("DELETE FROM artifacts WHERE userId = :userId")
    suspend fun deleteAllArtifactsForUser(userId: String)

    @Query("SELECT COUNT(*) FROM artifacts WHERE userId = :userId AND isDeleted = 0 AND dateTimeUtc >= :startTime AND dateTimeUtc <= :endTime")
    suspend fun getArtifactCountByDateRange(userId: String, startTime: Long, endTime: Long): Int

    @Query("SELECT COUNT(*) FROM artifacts WHERE userId = :userId AND isDeleted = 0 AND dateTimeUtc >= :startTime AND dateTimeUtc <= :endTime AND (emotion = 'happy' OR emotion = 'excited' OR emotion = 'loved' OR emotion = 'grateful')")
    suspend fun getPositiveArtifactCount(userId: String, startTime: Long, endTime: Long): Int

    @Query("SELECT COUNT(*) FROM artifacts WHERE userId = :userId AND isDeleted = 0 AND dateTimeUtc >= :startTime AND dateTimeUtc <= :endTime AND (emotion = 'sad' OR emotion = 'angry' OR emotion = 'anxious' OR emotion = 'stressed')")
    suspend fun getNegativeArtifactCount(userId: String, startTime: Long, endTime: Long): Int
}
