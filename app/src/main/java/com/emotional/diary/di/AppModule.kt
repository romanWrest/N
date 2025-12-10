package com.emotional.diary.di

import android.content.Context
import androidx.room.Room
import androidx.work.WorkManager
import com.emotional.diary.auth.AuthManager
import com.emotional.diary.data.local.AppDatabase
import com.emotional.diary.data.remote.FirestoreDataSource
import com.emotional.diary.data.repository.ArtifactRepository
import com.emotional.diary.data.repository.MoodRepository
import com.emotional.diary.data.repository.UserRepository

/**
 * Простой DI контейнер (без использования Hilt/Koin)
 * Для production рекомендуется использовать Hilt
 */
object AppModule {

    private lateinit var database: AppDatabase
    private lateinit var workManager: WorkManager

    fun init(context: Context) {
        database = Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        ).build()

        workManager = WorkManager.getInstance(context)
    }

    // Database
    fun provideDatabase(): AppDatabase = database

    // DAOs
    fun provideArtifactDao() = database.artifactDao()
    fun provideMoodDao() = database.moodDao()
    fun provideUserDao() = database.userDao()

    // Remote
    fun provideFirestoreDataSource() = FirestoreDataSource()

    // Auth
    fun provideAuthManager() = AuthManager()

    // Repositories
    fun provideArtifactRepository() = ArtifactRepository(provideArtifactDao())
    fun provideMoodRepository() = MoodRepository(provideMoodDao())
    fun provideUserRepository() = UserRepository(provideUserDao())

    // WorkManager
    fun provideWorkManager() = workManager
}
