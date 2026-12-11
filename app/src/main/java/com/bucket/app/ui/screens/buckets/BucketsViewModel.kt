package com.bucket.app.ui.screens.buckets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bucket.app.data.Bucket
import com.bucket.app.data.BucketType
import com.bucket.app.data.repository.BucketRepository
import com.bucket.app.data.repository.UserRepository
import com.bucket.app.ui.screens.home.FilterState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BucketsViewModel(
    private val userRepository: UserRepository,
    private val bucketRepository: BucketRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<BucketsUiState>(BucketsUiState.Loading)
    val uiState: StateFlow<BucketsUiState> = _uiState.asStateFlow()

    private val _filterState = MutableStateFlow(FilterState())
    val filterState: StateFlow<FilterState> = _filterState.asStateFlow()

    var carouselIndex: Int = 0
    var selectedCategory: String = "All"

    init {
        loadBucketsData()
    }

    fun loadBucketsData(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (!isRefresh) {
                _uiState.value = BucketsUiState.Loading
            } else {
                (_uiState.value as? BucketsUiState.Success)?.let { current ->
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

            if (userResult.isSuccess && bucketsResult.isSuccess) {
                val user = userResult.getOrThrow()
                val allBuckets = bucketsResult.getOrThrow()

                val personalCount = allBuckets.count { it.type == BucketType.PERSONAL }
                val sharedCount = allBuckets.count { it.type == BucketType.SHARED }
                val totalCount = allBuckets.size

                val filtered = filterBucketsByCategory(allBuckets, selectedCategory)

                if (allBuckets.isEmpty()) {
                    _uiState.value = BucketsUiState.Empty
                } else {
                    _uiState.value = BucketsUiState.Success(
                        user = user,
                        allBuckets = allBuckets,
                        filteredBuckets = filtered,
                        totalCount = totalCount,
                        personalCount = personalCount,
                        sharedCount = sharedCount,
                        selectedCategory = selectedCategory,
                        activeFilterCount = filters.activeCount,
                        isRefreshing = false
                    )
                }
            } else {
                _uiState.value = BucketsUiState.Error("Unable to load buckets list.")
            }
        }
    }

    fun selectCategory(category: String) {
        selectedCategory = category
        val current = _uiState.value
        if (current is BucketsUiState.Success) {
            val filtered = filterBucketsByCategory(current.allBuckets, category)
            _uiState.value = current.copy(
                selectedCategory = category,
                filteredBuckets = filtered
            )
        }
    }

    fun applyFilters(newFilters: FilterState) {
        _filterState.value = newFilters
        loadBucketsData()
    }

    fun resetFilters() {
        _filterState.value = FilterState()
        loadBucketsData()
    }

    fun refresh() {
        loadBucketsData(isRefresh = true)
    }

    private fun filterBucketsByCategory(buckets: List<Bucket>, category: String): List<Bucket> {
        return when (category.lowercase()) {
            "personal" -> buckets.filter { it.type == BucketType.PERSONAL }
            "shared" -> buckets.filter { it.type == BucketType.SHARED }
            else -> buckets
        }
    }
}
