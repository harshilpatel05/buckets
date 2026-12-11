package com.bucket.app.ui.screens.buckets

import com.bucket.app.data.Bucket
import com.bucket.app.data.User

sealed interface BucketsUiState {
    object Loading : BucketsUiState

    data class Success(
        val user: User,
        val allBuckets: List<Bucket>,
        val filteredBuckets: List<Bucket>,
        val totalCount: Int,
        val personalCount: Int,
        val sharedCount: Int,
        val selectedCategory: String = "All", // "All", "Personal", "Shared"
        val activeFilterCount: Int = 0,
        val isRefreshing: Boolean = false,
    ) : BucketsUiState

    object Empty : BucketsUiState

    data class Error(val message: String) : BucketsUiState
}
