package com.emotional.diary.data.remote

import com.emotional.diary.data.remote.model.ArtifactDto
import com.emotional.diary.data.remote.model.UserDto
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class FirestoreDataSource(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    companion object {
        private const val USERS_COLLECTION = "users"
        private const val ARTIFACTS_COLLECTION = "artifacts"
    }

    // ========== USER OPERATIONS ==========

    suspend fun saveUser(user: UserDto) {
        firestore.collection(USERS_COLLECTION)
            .document(user.id)
            .set(user)
            .await()
    }

    suspend fun getUser(userId: String): UserDto? {
        return try {
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .get()
                .await()
                .toObject(UserDto::class.java)
        } catch (e: Exception) {
            null
        }
    }

    // ========== ARTIFACT OPERATIONS ==========

    /**
     * Сохранение или обновление артефакта в Firestore
     */
    suspend fun saveArtifact(userId: String, artifact: ArtifactDto) {
        firestore.collection(USERS_COLLECTION)
            .document(userId)
            .collection(ARTIFACTS_COLLECTION)
            .document(artifact.id)
            .set(artifact)
            .await()
    }

    /**
     * Получение всех артефактов пользователя
     */
    suspend fun getAllArtifacts(userId: String): List<ArtifactDto> {
        return try {
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection(ARTIFACTS_COLLECTION)
                .orderBy("dateTimeUtc", Query.Direction.DESCENDING)
                .get()
                .await()
                .toObjects(ArtifactDto::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Получение артефактов, обновленных после указанного времени
     */
    suspend fun getArtifactsUpdatedAfter(userId: String, timestamp: Long): List<ArtifactDto> {
        return try {
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection(ARTIFACTS_COLLECTION)
                .whereGreaterThan("updatedAt", timestamp)
                .get()
                .await()
                .toObjects(ArtifactDto::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Удаление артефакта из Firestore
     */
    suspend fun deleteArtifact(userId: String, artifactId: String) {
        firestore.collection(USERS_COLLECTION)
            .document(userId)
            .collection(ARTIFACTS_COLLECTION)
            .document(artifactId)
            .delete()
            .await()
    }

    /**
     * Мягкое удаление - пометка как deleted
     */
    suspend fun markArtifactAsDeleted(userId: String, artifactId: String) {
        firestore.collection(USERS_COLLECTION)
            .document(userId)
            .collection(ARTIFACTS_COLLECTION)
            .document(artifactId)
            .update("deleted", true)
            .await()
    }

    /**
     * Удаление всех данных пользователя (при logout)
     */
    suspend fun deleteAllUserData(userId: String) {
        // Удаление всех артефактов
        val artifacts = firestore.collection(USERS_COLLECTION)
            .document(userId)
            .collection(ARTIFACTS_COLLECTION)
            .get()
            .await()

        artifacts.documents.forEach { doc ->
            doc.reference.delete().await()
        }
    }
}
