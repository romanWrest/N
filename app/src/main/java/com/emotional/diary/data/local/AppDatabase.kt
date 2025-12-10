package com.emotional.diary.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.emotional.diary.data.local.dao.ArtifactDao
import com.emotional.diary.data.local.dao.MoodDao
import com.emotional.diary.data.local.dao.UserDao
import com.emotional.diary.data.local.entity.ArtifactEntity
import com.emotional.diary.data.local.entity.MoodEntity
import com.emotional.diary.data.local.entity.UserEntity

@Database(
    entities = [
        ArtifactEntity::class,
        UserEntity::class,
        MoodEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun artifactDao(): ArtifactDao
    abstract fun userDao(): UserDao
    abstract fun moodDao(): MoodDao

    companion object {
        const val DATABASE_NAME = "emotional_diary_db"
    }
}
