package com.emotional.diary

import android.app.Application
import androidx.work.*
import com.emotional.diary.di.AppModule
import com.emotional.diary.worker.SyncWorker
import java.util.concurrent.TimeUnit

class EmotionalDiaryApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // Инициализация DI
        AppModule.init(this)

        // Настройка периодической синхронизации
        setupPeriodicSync()
    }

    private fun setupPeriodicSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncWorkRequest = PeriodicWorkRequestBuilder<SyncWorker>(
            repeatInterval = 30,
            repeatIntervalTimeUnit = TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .setBackoffCriteria(
                BackoffPolicy.LINEAR,
                WorkRequest.MIN_BACKOFF_MILLIS,
                TimeUnit.MILLISECONDS
            )
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            SyncWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            syncWorkRequest
        )
    }
}
