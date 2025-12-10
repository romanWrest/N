package com.emotional.diary.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emotional.diary.auth.AuthManager
import com.emotional.diary.data.local.entity.ArtifactEntity
import com.emotional.diary.data.repository.ArtifactRepository
import com.emotional.diary.util.Constants
import com.emotional.diary.util.DateTimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

class StatisticsViewModel(
    private val authManager: AuthManager,
    private val artifactRepository: ArtifactRepository
) : ViewModel() {

    private val userId: String
        get() = authManager.getCurrentUserId() ?: ""

    private val _statistics = MutableStateFlow<StatisticsData?>(null)
    val statistics: StateFlow<StatisticsData?> = _statistics

    private val _selectedPeriod = MutableStateFlow(Period.WEEK)
    val selectedPeriod: StateFlow<Period> = _selectedPeriod

    init {
        loadStatistics()
    }

    fun setPeriod(period: Period) {
        _selectedPeriod.value = period
        loadStatistics()
    }

    fun loadStatistics() {
        viewModelScope.launch {
            val (startTime, endTime) = getPeriodRange(_selectedPeriod.value)

            val artifacts = artifactRepository.getArtifactsByDateRange(userId, startTime, endTime)

            // Подписываемся на Flow и собираем данные
            artifacts.collect { artifactList ->
                if (artifactList.isNotEmpty()) {
                    val stats = calculateStatistics(artifactList)
                    _statistics.value = stats
                } else {
                    _statistics.value = StatisticsData.empty()
                }
            }
        }
    }

    private fun getPeriodRange(period: Period): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        val endTime = calendar.timeInMillis

        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        val startTime = when (period) {
            Period.WEEK -> {
                calendar.add(Calendar.DAY_OF_YEAR, -7)
                calendar.timeInMillis
            }
            Period.MONTH -> {
                calendar.add(Calendar.MONTH, -1)
                calendar.timeInMillis
            }
            Period.YEAR -> {
                calendar.add(Calendar.YEAR, -1)
                calendar.timeInMillis
            }
        }

        return Pair(startTime, endTime)
    }

    private fun calculateStatistics(artifacts: List<ArtifactEntity>): StatisticsData {
        // Распределение по эмоциям
        val emotionDistribution = artifacts.groupBy { it.emotion }
            .mapValues { it.value.size }

        // Средняя интенсивность
        val averageIntensity = if (artifacts.isNotEmpty()) {
            artifacts.map { it.intensity }.average()
        } else {
            0.0
        }

        // Топ положительных артефактов (по интенсивности)
        val topPositive = artifacts
            .filter { it.emotion in Constants.POSITIVE_EMOTIONS }
            .sortedByDescending { it.intensity }
            .take(5)

        // Топ триггеров негативных эмоций
        val topNegative = artifacts
            .filter { it.emotion in Constants.NEGATIVE_EMOTIONS }
            .sortedByDescending { it.intensity }
            .take(5)

        // График изменения интенсивности по дням
        val intensityOverTime = artifacts
            .groupBy { DateTimeUtils.formatDate(it.dateTimeUtc) }
            .mapValues { entry ->
                entry.value.map { it.intensity }.average()
            }
            .toList()
            .sortedBy { it.first }

        // Общее количество
        val totalArtifacts = artifacts.size
        val positiveCount = artifacts.count { it.emotion in Constants.POSITIVE_EMOTIONS }
        val negativeCount = artifacts.count { it.emotion in Constants.NEGATIVE_EMOTIONS }

        return StatisticsData(
            emotionDistribution = emotionDistribution,
            averageIntensity = averageIntensity,
            topPositiveArtifacts = topPositive,
            topNegativeArtifacts = topNegative,
            intensityOverTime = intensityOverTime,
            totalArtifacts = totalArtifacts,
            positiveCount = positiveCount,
            negativeCount = negativeCount
        )
    }
}

data class StatisticsData(
    val emotionDistribution: Map<String, Int>,
    val averageIntensity: Double,
    val topPositiveArtifacts: List<ArtifactEntity>,
    val topNegativeArtifacts: List<ArtifactEntity>,
    val intensityOverTime: List<Pair<String, Double>>,
    val totalArtifacts: Int,
    val positiveCount: Int,
    val negativeCount: Int
) {
    companion object {
        fun empty() = StatisticsData(
            emotionDistribution = emptyMap(),
            averageIntensity = 0.0,
            topPositiveArtifacts = emptyList(),
            topNegativeArtifacts = emptyList(),
            intensityOverTime = emptyList(),
            totalArtifacts = 0,
            positiveCount = 0,
            negativeCount = 0
        )
    }
}

enum class Period {
    WEEK, MONTH, YEAR
}
