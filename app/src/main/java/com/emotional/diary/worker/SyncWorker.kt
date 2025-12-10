package com.emotional.diary.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.emotional.diary.data.local.dao.ArtifactDao
import com.emotional.diary.data.local.entity.ArtifactEntity
import com.emotional.diary.data.mapper.toDto
import com.emotional.diary.data.mapper.toEntity
import com.emotional.diary.data.remote.FirestoreDataSource
import com.emotional.diary.data.remote.model.ArtifactDto
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * WorkManager worker для синхронизации Room ↔ Firestore
 *
 * Принципы синхронизации (согласно ТЗ):
 * 1. Local-first: изменения всегда сохраняются сначала в Room
 * 2. Отправка изменений в Firestore: передаются записи с isSynced = false
 * 3. Получение изменений: применяются только если cloudUpdatedAt > localUpdatedAt
 * 4. Soft delete: локальное удаление имеет приоритет
 */
class SyncWorker(
    context: Context,
    params: WorkerParameters,
    private val artifactDao: ArtifactDao,
    private val firestoreDataSource: FirestoreDataSource
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val userId = FirebaseAuth.getInstance().currentUser?.uid
            if (userId == null) {
                return@withContext Result.failure()
            }

            // Шаг 1: Отправка локальных изменений в Firestore
            sendLocalChangesToFirestore(userId)

            // Шаг 2: Получение изменений из Firestore
            pullChangesFromFirestore(userId)

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }

    /**
     * Шаг 1: Отправка изменений в Firestore
     * Выбираются все записи с isSynced = false
     */
    private suspend fun sendLocalChangesToFirestore(userId: String) {
        val unsyncedArtifacts = artifactDao.getUnsyncedArtifacts(userId)

        for (artifact in unsyncedArtifacts) {
            try {
                if (artifact.isDeleted) {
                    // Отправка команды удаления в Firestore
                    firestoreDataSource.markArtifactAsDeleted(userId, artifact.id)

                    // Физическое удаление из Room после успешного удаления из Firestore
                    artifactDao.hardDeleteArtifact(artifact.id)
                } else {
                    // Отправка новых или изменённых данных
                    val dto = artifact.toDto()
                    firestoreDataSource.saveArtifact(userId, dto)

                    // После успешной отправки isSynced = true
                    artifactDao.updateSyncStatus(artifact.id, true)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // Пропускаем эту запись и продолжаем с остальными
            }
        }
    }

    /**
     * Шаг 2: Получение изменений из Firestore
     *
     * Алгоритм разрешения конфликтов (согласно ТЗ):
     *
     * Шаг 1: Проверка статуса удаления в Room
     * ЕСЛИ (запись в Room имеет isDeleted = true) ТО:
     *   - Отправить команду удаления в Firestore
     *   - Удалить запись физически из Room
     *   - ИГНОРИРОВАТЬ любые приходящие обновления
     *   - ВЫХОД
     *
     * Шаг 2: Проверка статуса удаления в Firestore
     * ЕСЛИ (запись в Firestore имеет deleted = true) ТО:
     *   - Пометить запись в Room как isDeleted = true
     *   - Установить localUpdatedAt = текущее время
     *   - isSynced = false
     *   - ВЫХОД
     *
     * Шаг 3: Обработка временных меток
     * ЕСЛИ (cloudUpdatedAt == localUpdatedAt) ТО: уже синхронизирована
     * ИНАЧЕ ЕСЛИ (cloudUpdatedAt > localUpdatedAt) ТО: обновить Room данными из Firestore
     * ИНАЧЕ ЕСЛИ (localUpdatedAt > cloudUpdatedAt) ТО: отправить в Firestore
     */
    private suspend fun pullChangesFromFirestore(userId: String) {
        try {
            // Получаем все артефакты из Firestore
            val remoteArtifacts = firestoreDataSource.getAllArtifacts(userId)
            val localArtifacts = artifactDao.getAllArtifacts(userId)

            // Создаем map для быстрого поиска
            val localArtifactsMap = localArtifacts.associateBy { it.id }

            for (remoteArtifact in remoteArtifacts) {
                val localArtifact = localArtifactsMap[remoteArtifact.id]

                // Шаг 1: Проверка статуса удаления в Room
                if (localArtifact != null && localArtifact.isDeleted) {
                    // Локальное удаление имеет приоритет
                    // Игнорируем любые обновления из Firestore
                    continue
                }

                // Шаг 2: Проверка статуса удаления в Firestore
                if (remoteArtifact.deleted) {
                    if (localArtifact != null) {
                        // Пометить как удаленную локально
                        artifactDao.softDeleteArtifact(
                            localArtifact.id,
                            System.currentTimeMillis()
                        )
                    }
                    continue
                }

                // Шаг 3: Обработка временных меток
                val cloudUpdatedAt = remoteArtifact.updatedAt?.time

                if (localArtifact == null) {
                    // Новая запись из Firestore - добавляем в Room
                    val entity = remoteArtifact.toEntity(isSynced = true)
                    artifactDao.insertArtifact(entity)
                } else if (cloudUpdatedAt != null) {
                    val localUpdatedAt = localArtifact.localUpdatedAt

                    when {
                        cloudUpdatedAt == localUpdatedAt -> {
                            // Уже синхронизирована
                            if (!localArtifact.isSynced) {
                                artifactDao.updateSyncStatus(localArtifact.id, true)
                            }
                        }
                        cloudUpdatedAt > localUpdatedAt -> {
                            // Облачная версия новее - обновляем Room
                            val updatedEntity = remoteArtifact.toEntity(
                                localImageUri = localArtifact.localImageUri,
                                isSynced = true
                            )
                            artifactDao.insertArtifact(updatedEntity)
                        }
                        localUpdatedAt > cloudUpdatedAt -> {
                            // Локальная версия новее - помечаем для отправки
                            if (localArtifact.isSynced) {
                                artifactDao.updateSyncStatus(localArtifact.id, false)
                            }
                        }
                    }
                }
            }

            // Обработка записей, которые есть локально, но нет в Firestore
            val remoteIds = remoteArtifacts.map { it.id }.toSet()
            val localOnlyArtifacts = localArtifacts.filter { it.id !in remoteIds }

            for (artifact in localOnlyArtifacts) {
                if (!artifact.isDeleted && !artifact.isSynced) {
                    // Локальная запись еще не отправлена в Firestore
                    // Будет отправлена в sendLocalChangesToFirestore
                    continue
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    companion object {
        const val WORK_NAME = "sync_worker"
    }
}
