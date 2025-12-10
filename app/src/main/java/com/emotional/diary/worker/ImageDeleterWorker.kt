package com.emotional.diary.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Worker для удаления изображений из Firebase Storage
 */
class ImageDeleterWorker(
    context: Context,
    params: WorkerParameters,
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val artifactId = inputData.getString(KEY_ARTIFACT_ID)
                ?: return@withContext Result.failure()

            val remoteImageUrl = inputData.getString(KEY_REMOTE_IMAGE_URL)
                ?: return@withContext Result.success()  // Нет изображения для удаления

            val userId = FirebaseAuth.getInstance().currentUser?.uid
                ?: return@withContext Result.failure()

            // Удаляем изображение из Storage
            deleteImage(userId, artifactId, remoteImageUrl)

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }

    private suspend fun deleteImage(
        userId: String,
        artifactId: String,
        remoteImageUrl: String
    ) {
        try {
            // Получаем reference из URL
            val storageRef = storage.getReferenceFromUrl(remoteImageUrl)
            storageRef.delete().await()
        } catch (e: Exception) {
            e.printStackTrace()
            // Игнорируем ошибки - файл может быть уже удален
        }
    }

    companion object {
        const val WORK_NAME_PREFIX = "image_deleter_"
        const val KEY_ARTIFACT_ID = "artifact_id"
        const val KEY_REMOTE_IMAGE_URL = "remote_image_url"

        fun getWorkName(artifactId: String): String {
            return "$WORK_NAME_PREFIX$artifactId"
        }
    }
}
