package com.emotional.diary.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emotional.diary.auth.AuthManager
import com.emotional.diary.data.local.entity.ArtifactEntity
import com.emotional.diary.data.repository.ArtifactRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ArtifactListViewModel(
    private val authManager: AuthManager,
    private val artifactRepository: ArtifactRepository
) : ViewModel() {

    private val userId: String
        get() = authManager.getCurrentUserId() ?: ""

    // Фильтры
    private val _selectedEmotion = MutableStateFlow<String?>(null)
    val selectedEmotion: StateFlow<String?> = _selectedEmotion

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedDateRange = MutableStateFlow<DateRange?>(null)
    val selectedDateRange: StateFlow<DateRange?> = _selectedDateRange

    // Список артефактов с применением фильтров
    val artifacts: StateFlow<List<ArtifactEntity>> = combine(
        _selectedEmotion,
        _selectedCategory,
        _searchQuery,
        _selectedDateRange
    ) { emotion, category, query, dateRange ->
        FilterCriteria(emotion, category, query, dateRange)
    }.flatMapLatest { criteria ->
        getFilteredArtifacts(criteria)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private fun getFilteredArtifacts(criteria: FilterCriteria): Flow<List<ArtifactEntity>> {
        return when {
            // Поиск по тексту
            criteria.query.isNotBlank() -> {
                artifactRepository.searchArtifacts(userId, criteria.query)
            }
            // Фильтр по эмоции
            criteria.emotion != null -> {
                artifactRepository.getArtifactsByEmotion(userId, criteria.emotion)
            }
            // Фильтр по категории
            criteria.category != null -> {
                artifactRepository.getArtifactsByCategory(userId, criteria.category)
            }
            // Фильтр по диапазону дат
            criteria.dateRange != null -> {
                artifactRepository.getArtifactsByDateRange(
                    userId,
                    criteria.dateRange.startTime,
                    criteria.dateRange.endTime
                )
            }
            // Без фильтров - все артефакты
            else -> {
                artifactRepository.getAllArtifacts(userId)
            }
        }
    }

    fun setEmotionFilter(emotion: String?) {
        _selectedEmotion.value = emotion
    }

    fun setCategoryFilter(category: String?) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setDateRangeFilter(startTime: Long, endTime: Long) {
        _selectedDateRange.value = DateRange(startTime, endTime)
    }

    fun clearDateRangeFilter() {
        _selectedDateRange.value = null
    }

    fun clearAllFilters() {
        _selectedEmotion.value = null
        _selectedCategory.value = null
        _searchQuery.value = ""
        _selectedDateRange.value = null
    }
}

private data class FilterCriteria(
    val emotion: String?,
    val category: String?,
    val query: String,
    val dateRange: DateRange?
)

data class DateRange(
    val startTime: Long,
    val endTime: Long
)
