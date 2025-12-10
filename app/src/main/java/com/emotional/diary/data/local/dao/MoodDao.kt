package com.emotional.diary.data.local.dao

import androidx.room.*
import com.emotional.diary.data.local.entity.MoodEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MoodDao {

    @Query("SELECT * FROM moods WHERE userId = :userId")
    suspend fun getMoodByUserId(userId: String): MoodEntity?

    @Query("SELECT * FROM moods WHERE userId = :userId")
    fun getMoodByUserIdFlow(userId: String): Flow<MoodEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMood(mood: MoodEntity)

    @Update
    suspend fun updateMood(mood: MoodEntity)

    @Query("DELETE FROM moods WHERE userId = :userId")
    suspend fun deleteMood(userId: String)
}
