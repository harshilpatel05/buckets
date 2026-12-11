package com.bucket.app.ui.screens.home

import com.bucket.app.data.Bucket
import com.bucket.app.data.Experience
import com.bucket.app.data.User

sealed interface HomeUiState {
    object Loading : HomeUiState

    data class Success(
        val user: User,
        val greetingTimeOfDay: String, // "GOOD MORNING", "GOOD AFTERNOON", "GOOD EVENING"
        val buckets: List<Bucket>,
        val lastViewedExperiences: List<Experience>,
        val activeFilterCount: Int = 0,
        val isRefreshing: Boolean = false,
    ) : HomeUiState

    object Empty : HomeUiState

    data class Error(val message: String) : HomeUiState
}

data class FilterState(
    val typeFilter: String = "All",       // All, Personal, Shared
    val statusFilter: String = "All",     // All, Completed, Pending
    val categoryFilter: String = "All",   // All, Travel, Adventure, Food, Culture
) {
    val activeCount: Int
        get() = (if (typeFilter != "All") 1 else 0) +
                (if (statusFilter != "All") 1 else 0) +
                (if (categoryFilter != "All") 1 else 0)
}
