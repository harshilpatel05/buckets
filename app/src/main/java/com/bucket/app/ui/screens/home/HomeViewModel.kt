package com.bucket.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bucket.app.data.repository.BucketRepository
import com.bucket.app.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

class HomeViewModel(
    private val userRepository: UserRepository,
    private val bucketRepository: BucketRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _filterState = MutableStateFlow(FilterState())
    val filterState: StateFlow<FilterState> = _filterState.asStateFlow()

    var carouselIndex: Int = 0

    init {
        loadHomeData()
    }

    fun loadHomeData(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (!isRefresh) {
                _uiState.value = HomeUiState.Loading
            } else {
                val current = _uiState.value
                if (current is HomeUiState.Success) {
                    _uiState.value = current.copy(isRefreshing = true)
                }
            }

            val userResult = userRepository.getUserProfile()
            val filters = _filterState.value

            val bucketsResult = bucketRepository.getHomeScreenBuckets(
                typeFilter = filters.typeFilter,
                statusFilter = filters.statusFilter,
                categoryFilter = filters.categoryFilter
            )

            val lastViewed = bucketRepository.getLastViewedExperiencesFlow().first()

            if (userResult.isSuccess && bucketsResult.isSuccess) {
                val user = userResult.getOrThrow()
                val buckets = bucketsResult.getOrThrow()

                if (buckets.isEmpty()) {
                    _uiState.value = HomeUiState.Empty
                } else {
                    val greeting = computeGreetingTimeOfDay()
                    _uiState.value = HomeUiState.Success(
                        user = user,
                        greetingTimeOfDay = greeting,
                        buckets = buckets,
                        lastViewedExperiences = lastViewed,
                        activeFilterCount = filters.activeCount,
                        isRefreshing = false
                    )
                }
            } else {
                _uiState.value = HomeUiState.Error("Unable to load buckets. Please check your connection.")
            }
        }
    }

    fun applyFilters(newFilters: FilterState) {
        _filterState.value = newFilters
        loadHomeData()
    }

    fun resetFilters() {
        _filterState.value = FilterState()
        loadHomeData()
    }

    fun refresh() {
        loadHomeData(isRefresh = true)
    }

    private fun computeGreetingTimeOfDay(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "GOOD MORNING"
            in 12..16 -> "GOOD AFTERNOON"
            else -> "GOOD EVENING"
        }
    }
}
