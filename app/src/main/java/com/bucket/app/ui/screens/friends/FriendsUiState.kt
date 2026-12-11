package com.bucket.app.ui.screens.friends

import com.bucket.app.data.BucketInvitation
import com.bucket.app.data.FriendActivity
import com.bucket.app.data.FriendMoment
import com.bucket.app.data.User

sealed interface FriendsUiState {
    object Loading : FriendsUiState

    data class Success(
        val user: User,
        val featuredMoment: FriendMoment?,
        val activities: List<FriendActivity>,
        val pendingInvitations: List<BucketInvitation>,
        val activeFilterCount: Int = 0,
        val isRefreshing: Boolean = false,
    ) : FriendsUiState

    object Empty : FriendsUiState

    data class Error(val message: String) : FriendsUiState
}
