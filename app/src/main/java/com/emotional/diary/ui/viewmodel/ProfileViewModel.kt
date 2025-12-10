package com.emotional.diary.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emotional.diary.auth.AuthManager
import com.emotional.diary.data.local.entity.UserEntity
import com.emotional.diary.data.repository.ArtifactRepository
import com.emotional.diary.data.repository.MoodRepository
import com.emotional.diary.data.repository.UserRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val authManager: AuthManager,
    private val userRepository: UserRepository,
    private val artifactRepository: ArtifactRepository,
    private val moodRepository: MoodRepository
) : ViewModel() {

    private val userId: String
        get() = authManager.getCurrentUserId() ?: ""

    val user: StateFlow<UserEntity?> = userRepository.getUser(userId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _profileState = MutableStateFlow<ProfileState>(ProfileState.Initial)
    val profileState: StateFlow<ProfileState> = _profileState

    fun updateUserName(name: String) {
        viewModelScope.launch {
            try {
                val currentUser = userRepository.getUserOnce(userId)
                if (currentUser != null) {
                    val updatedUser = currentUser.copy(name = name)
                    userRepository.updateUser(updatedUser)
                    _profileState.value = ProfileState.Success("Имя обновлено")
                }
            } catch (e: Exception) {
                _profileState.value = ProfileState.Error(e.message ?: "Failed to update name")
            }
        }
    }

    fun updateUserAvatar(avatarUri: Uri) {
        viewModelScope.launch {
            try {
                val currentUser = userRepository.getUserOnce(userId)
                if (currentUser != null) {
                    val updatedUser = currentUser.copy(avatarUri = avatarUri.toString())
                    userRepository.updateUser(updatedUser)
                    _profileState.value = ProfileState.Success("Аватар обновлен")
                }
            } catch (e: Exception) {
                _profileState.value = ProfileState.Error(e.message ?: "Failed to update avatar")
            }
        }
    }

    fun updateTheme(theme: String) {
        viewModelScope.launch {
            try {
                val currentUser = userRepository.getUserOnce(userId)
                if (currentUser != null) {
                    val updatedUser = currentUser.copy(theme = theme)
                    userRepository.updateUser(updatedUser)
                    _profileState.value = ProfileState.Success("Тема обновлена")
                }
            } catch (e: Exception) {
                _profileState.value = ProfileState.Error(e.message ?: "Failed to update theme")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                // Удаляем все локальные данные
                artifactRepository.deleteAllArtifactsForUser(userId)
                moodRepository.deleteMood(userId)
                userRepository.deleteUser(userId)

                // Выход из Firebase
                authManager.signOut()

                _profileState.value = ProfileState.LoggedOut
            } catch (e: Exception) {
                _profileState.value = ProfileState.Error(e.message ?: "Failed to logout")
            }
        }
    }

    fun clearState() {
        _profileState.value = ProfileState.Initial
    }
}

sealed class ProfileState {
    object Initial : ProfileState()
    data class Success(val message: String) : ProfileState()
    data class Error(val message: String) : ProfileState()
    object LoggedOut : ProfileState()
}
