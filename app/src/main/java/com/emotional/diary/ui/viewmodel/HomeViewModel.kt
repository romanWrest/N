package com.emotional.diary.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emotional.diary.auth.AuthManager
import com.emotional.diary.data.local.entity.ArtifactEntity
import com.emotional.diary.data.local.entity.MoodEntity
import com.emotional.diary.data.repository.ArtifactRepository
import com.emotional.diary.data.repository.MoodRepository
import com.emotional.diary.util.DateTimeUtils
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel(
    private val authManager: AuthManager,
    private val artifactRepository: ArtifactRepository,
    private val moodRepository: MoodRepository
) : ViewModel() {

    private val userId: String
        get() = authManager.getCurrentUserId() ?: ""

    // Текущее настроение
    val currentMood: StateFlow<MoodEntity?> = moodRepository.getCurrentMood(userId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Последние 5 артефактов
    val latestArtifacts: StateFlow<List<ArtifactEntity>> = artifactRepository.getLatestArtifacts(userId, 5)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Статистика за сегодня
    private val _todayStats = MutableStateFlow(TodayStats())
    val todayStats: StateFlow<TodayStats> = _todayStats

    init {
        loadTodayStats()
    }

    fun updateMood(mood: String) {
        viewModelScope.launch {
            moodRepository.updateMood(userId, mood)
        }
    }

    private fun loadTodayStats() {
        viewModelScope.launch {
            val startOfToday = DateTimeUtils.getStartOfToday()
            val endOfToday = DateTimeUtils.getEndOfToday()

            val totalCount = artifactRepository.getArtifactCountByDateRange(userId, startOfToday, endOfToday)
            val positiveCount = artifactRepository.getPositiveArtifactCount(userId, startOfToday, endOfToday)
            val negativeCount = artifactRepository.getNegativeArtifactCount(userId, startOfToday, endOfToday)

            _todayStats.value = TodayStats(
                totalArtifacts = totalCount,
                positiveArtifacts = positiveCount,
                negativeArtifacts = negativeCount
            )
        }
    }

    fun refreshStats() {
        loadTodayStats()
    }
}

data class TodayStats(
    val totalArtifacts: Int = 0,
    val positiveArtifacts: Int = 0,
    val negativeArtifacts: Int = 0
)
