package com.bucket.app.ui.screens.friends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bucket.app.data.repository.FriendRepository
import com.bucket.app.data.repository.UserRepository
import com.bucket.app.ui.screens.home.FilterState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FriendsViewModel(
    private val userRepository: UserRepository,
    private val friendRepository: FriendRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<FriendsUiState>(FriendsUiState.Loading)
    val uiState: StateFlow<FriendsUiState> = _uiState.asStateFlow()

    private val _filterState = MutableStateFlow(FilterState())
    val filterState: StateFlow<FilterState> = _filterState.asStateFlow()

    init {
        loadFriendsData()
    }

    fun loadFriendsData(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (!isRefresh) {
                _uiState.value = FriendsUiState.Loading
            } else {
                (_uiState.value as? FriendsUiState.Success)?.let { current ->
                    _uiState.value = current.copy(isRefreshing = true)
                }
            }

            val userResult = userRepository.getUserProfile()
            val momentsResult = friendRepository.getFriendMoments()
            val activitiesResult = friendRepository.getFriendActivities()
            val invitesResult = friendRepository.getPendingInvitations()

            if (userResult.isSuccess && momentsResult.isSuccess && activitiesResult.isSuccess && invitesResult.isSuccess) {
                val user = userResult.getOrThrow()
                val moments = momentsResult.getOrThrow()
                val activities = activitiesResult.getOrThrow()
                val invites = invitesResult.getOrThrow()

                _uiState.value = FriendsUiState.Success(
                    user = user,
                    featuredMoment = moments.firstOrNull(),
                    activities = activities,
                    pendingInvitations = invites,
                    activeFilterCount = _filterState.value.activeCount,
                    isRefreshing = false
                )
            } else {
                _uiState.value = FriendsUiState.Error("Unable to load friend activities.")
            }
        }
    }

    fun acceptInvitation(invitationId: String, onAccepted: () -> Unit) {
        viewModelScope.launch {
            val result = friendRepository.acceptInvitation(invitationId)
            if (result.isSuccess && result.getOrDefault(false)) {
                (_uiState.value as? FriendsUiState.Success)?.let { current ->
                    val updatedInvites = current.pendingInvitations.filterNot { it.id == invitationId }
                    _uiState.value = current.copy(pendingInvitations = updatedInvites)
                }
                onAccepted()
            }
        }
    }

    fun applyFilters(newFilters: FilterState) {
        _filterState.value = newFilters
        loadFriendsData()
    }

    fun resetFilters() {
        _filterState.value = FilterState()
        loadFriendsData()
    }

    fun refresh() {
        loadFriendsData(isRefresh = true)
    }
}
