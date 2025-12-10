package com.emotional.diary.worker

import android.content.Context
import android.net.Uri
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.emotional.diary.data.local.dao.ArtifactDao
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Worker для загрузки изображений в Firebase Storage
 *
 * Принципы работы (согласно ТЗ):
 * - SyncWorker синхронизирует метаданные артефакта
 * - ImageUploaderWorker загружает изображения и обновляет remoteImageUrl
 * - Если артефакт удаляется до загрузки, загрузка отменяется
 * - При физическом удалении артефакта из Room, файл удаляется из Storage
 */
class ImageUploaderWorker(
    context: Context,
    params: WorkerParameters,
    private val artifactDao: ArtifactDao,
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val artifactId = inputData.getString(KEY_ARTIFACT_ID)
                ?: return@withContext Result.failure()

            val localImageUri = inputData.getString(KEY_LOCAL_IMAGE_URI)
                ?: return@withContext Result.failure()

            val userId = FirebaseAuth.getInstance().currentUser?.uid
                ?: return@withContext Result.failure()

            // Проверяем, существует ли артефакт и не удален ли он
            val artifact = artifactDao.getArtifactById(artifactId)
            if (artifact == null || artifact.isDeleted) {
                // Артефакт удален - отменяем загрузку
                return@withContext Result.failure()
            }

            // Загружаем изображение в Storage
            val remoteImageUrl = uploadImage(userId, artifactId, localImageUri)

            // Обновляем remoteImageUrl в Room
            val updatedArtifact = artifact.copy(
                remoteImageUrl = remoteImageUrl,
                localUpdatedAt = System.currentTimeMillis(),
                isSynced = false  // Нужно синхронизировать с Firestore
            )
            artifactDao.updateArtifact(updatedArtifact)

            Result.success(workDataOf(KEY_REMOTE_IMAGE_URL to remoteImageUrl))
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }

    private suspend fun uploadImage(
        userId: String,
        artifactId: String,
        localImageUri: String
    ): String {
        val uri = Uri.parse(localImageUri)
        val fileName = "${UUID.randomUUID()}.jpg"
        val storageRef = storage.reference
            .child("users")
            .child(userId)
            .child("artifacts")
            .child(artifactId)
            .child(fileName)

        // Загрузка файла
        storageRef.putFile(uri).await()

        // Получение URL для скачивания
        return storageRef.downloadUrl.await().toString()
    }

    companion object {
        const val WORK_NAME_PREFIX = "image_uploader_"
        const val KEY_ARTIFACT_ID = "artifact_id"
        const val KEY_LOCAL_IMAGE_URI = "local_image_uri"
        const val KEY_REMOTE_IMAGE_URL = "remote_image_url"

        fun getWorkName(artifactId: String): String {
            return "$WORK_NAME_PREFIX$artifactId"
        }
    }
}
