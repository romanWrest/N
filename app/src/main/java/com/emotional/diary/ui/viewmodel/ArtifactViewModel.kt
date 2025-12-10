package com.emotional.diary.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.emotional.diary.auth.AuthManager
import com.emotional.diary.data.local.entity.ArtifactEntity
import com.emotional.diary.data.repository.ArtifactRepository
import com.emotional.diary.worker.ImageUploaderWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ArtifactViewModel(
    private val authManager: AuthManager,
    private val artifactRepository: ArtifactRepository,
    private val workManager: WorkManager,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val userId: String
        get() = authManager.getCurrentUserId() ?: ""

    private val _artifactState = MutableStateFlow<ArtifactState>(ArtifactState.Initial)
    val artifactState: StateFlow<ArtifactState> = _artifactState

    private val _artifact = MutableStateFlow<ArtifactEntity?>(null)
    val artifact: StateFlow<ArtifactEntity?> = _artifact

    fun loadArtifact(artifactId: String) {
        viewModelScope.launch {
            artifactRepository.getArtifactById(artifactId).collect { artifact ->
                _artifact.value = artifact
            }
        }
    }

    fun createArtifact(
        emotion: String,
        intensity: Int,
        title: String,
        description: String,
        category: String,
        imageUri: Uri?,
        dateTimeUtc: Long,
        location: String?
    ) {
        viewModelScope.launch {
            try {
                _artifactState.value = ArtifactState.Loading

                val artifactId = artifactRepository.createArtifact(
                    userId = userId,
                    emotion = emotion,
                    intensity = intensity,
                    title = title,
                    description = description,
                    category = category,
                    localImageUri = imageUri?.toString(),
                    dateTimeUtc = dateTimeUtc,
                    location = location
                )

                // Если есть изображение, запускаем worker для загрузки
                if (imageUri != null) {
                    scheduleImageUpload(artifactId, imageUri.toString())
                }

                _artifactState.value = ArtifactState.Success(artifactId)
            } catch (e: Exception) {
                _artifactState.value = ArtifactState.Error(e.message ?: "Failed to create artifact")
            }
        }
    }

    fun updateArtifact(
        artifactId: String,
        emotion: String,
        intensity: Int,
        title: String,
        description: String,
        category: String,
        imageUri: Uri?,
        dateTimeUtc: Long,
        location: String?
    ) {
        viewModelScope.launch {
            try {
                _artifactState.value = ArtifactState.Loading

                val existingArtifact = artifactRepository.getArtifactByIdOnce(artifactId)
                if (existingArtifact != null) {
                    val updatedArtifact = existingArtifact.copy(
                        emotion = emotion,
                        intensity = intensity,
                        title = title,
                        description = description,
                        category = category,
                        localImageUri = imageUri?.toString() ?: existingArtifact.localImageUri,
                        dateTimeUtc = dateTimeUtc,
                        location = location
                    )

                    artifactRepository.updateArtifact(updatedArtifact)

                    // Если добавлено новое изображение, запускаем worker
                    if (imageUri != null && imageUri.toString() != existingArtifact.localImageUri) {
                        scheduleImageUpload(artifactId, imageUri.toString())
                    }

                    _artifactState.value = ArtifactState.Success(artifactId)
                } else {
                    _artifactState.value = ArtifactState.Error("Artifact not found")
                }
            } catch (e: Exception) {
                _artifactState.value = ArtifactState.Error(e.message ?: "Failed to update artifact")
            }
        }
    }

    fun deleteArtifact(artifactId: String) {
        viewModelScope.launch {
            try {
                artifactRepository.deleteArtifact(artifactId)
                _artifactState.value = ArtifactState.Deleted
            } catch (e: Exception) {
                _artifactState.value = ArtifactState.Error(e.message ?: "Failed to delete artifact")
            }
        }
    }

    private fun scheduleImageUpload(artifactId: String, imageUri: String) {
        val uploadWorkRequest = OneTimeWorkRequestBuilder<ImageUploaderWorker>()
            .setInputData(
                workDataOf(
                    ImageUploaderWorker.KEY_ARTIFACT_ID to artifactId,
                    ImageUploaderWorker.KEY_LOCAL_IMAGE_URI to imageUri
                )
            )
            .addTag(ImageUploaderWorker.getWorkName(artifactId))
            .build()

        workManager.enqueue(uploadWorkRequest)
    }

    fun clearState() {
        _artifactState.value = ArtifactState.Initial
    }
}

sealed class ArtifactState {
    object Initial : ArtifactState()
    object Loading : ArtifactState()
    data class Success(val artifactId: String) : ArtifactState()
    object Deleted : ArtifactState()
    data class Error(val message: String) : ArtifactState()
}
