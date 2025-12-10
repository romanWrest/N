package com.emotional.diary.data.repository

import com.emotional.diary.data.local.dao.MoodDao
import com.emotional.diary.data.local.entity.MoodEntity
import kotlinx.coroutines.flow.Flow

class MoodRepository(
    private val moodDao: MoodDao
) {

    fun getCurrentMood(userId: String): Flow<MoodEntity?> {
        return moodDao.getMoodByUserIdFlow(userId)
    }

    suspend fun getCurrentMoodOnce(userId: String): MoodEntity? {
        return moodDao.getMoodByUserId(userId)
    }

    suspend fun updateMood(userId: String, mood: String) {
        val moodEntity = MoodEntity(
            userId = userId,
            currentMood = mood,
            updatedAt = System.currentTimeMillis()
        )
        moodDao.insertMood(moodEntity)
    }

    suspend fun deleteMood(userId: String) {
        moodDao.deleteMood(userId)
    }
}
