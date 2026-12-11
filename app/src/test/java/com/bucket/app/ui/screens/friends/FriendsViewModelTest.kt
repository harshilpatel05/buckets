package com.bucket.app.ui.screens.friends

import com.bucket.app.data.BucketInvitation
import com.bucket.app.data.FriendActivity
import com.bucket.app.data.FriendMoment
import com.bucket.app.data.User
import com.bucket.app.data.local.AuthAndSessionManager
import com.bucket.app.data.remote.BucketApiService
import com.bucket.app.data.repository.FriendRepository
import com.bucket.app.data.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FriendsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val sampleUser = User("Harshil Patel", "@harshil", "Bio", "H", 8, 31, 12)
    private val sampleMoment = FriendMoment("m1", "Weekend trip", "Mira + 3", "http://img.jpg", "2d ago")
    private val sampleActivity = FriendActivity("a1", "Mira", "M", "Added exp", "Weekend", "18m ago")
    private val sampleInvitation = BucketInvitation("i1", "Road trip", "Aarav", "A", "1d ago")

    private lateinit var mockUserRepo: UserRepository
    private lateinit var mockFriendRepo: FriendRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        val fakeApiService = object : BucketApiService {
            override suspend fun getUserProfile(authToken: String): User = sampleUser
            override suspend fun getBuckets(typeFilter: String?, statusFilter: String?, categoryFilter: String?) = emptyList<com.bucket.app.data.Bucket>()
            override suspend fun getExperiencesForBucket(bucketId: String) = emptyList<com.bucket.app.data.Experience>()
            override suspend fun getExperiencesByIds(ids: List<String>) = emptyList<com.bucket.app.data.Experience>()
            override suspend fun getFriendMoments(): List<FriendMoment> = listOf(sampleMoment)
            override suspend fun getFriendActivities(): List<FriendActivity> = listOf(sampleActivity)
            override suspend fun getPendingInvitations(): List<BucketInvitation> = listOf(sampleInvitation)
            override suspend fun acceptInvitation(invitationId: String): Boolean = true
        }

        val fakeSessionManager = object : AuthAndSessionManager(null) {
            override val authTokenFlow: Flow<String> = flowOf("token_test")
        }

        mockUserRepo = object : UserRepository(fakeApiService, fakeSessionManager) {
            override suspend fun getUserProfile(): Result<User> = Result.success(sampleUser)
        }

        mockFriendRepo = object : FriendRepository(fakeApiService) {
            override suspend fun getFriendMoments(): Result<List<FriendMoment>> = Result.success(listOf(sampleMoment))
            override suspend fun getFriendActivities(): Result<List<FriendActivity>> = Result.success(listOf(sampleActivity))
            override suspend fun getPendingInvitations(): Result<List<BucketInvitation>> = Result.success(listOf(sampleInvitation))
            override suspend fun acceptInvitation(invitationId: String): Result<Boolean> = Result.success(true)
        }
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testInitialFriendsDataLoad() = runTest {
        val viewModel = FriendsViewModel(mockUserRepo, mockFriendRepo)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is FriendsUiState.Success)

        val successState = state as FriendsUiState.Success
        assertEquals("Weekend trip", successState.featuredMoment?.title)
        assertEquals(1, successState.activities.size)
        assertEquals(1, successState.pendingInvitations.size)
    }

    @Test
    fun testAcceptInvitationRemovesInviteFromPendingList() = runTest {
        val viewModel = FriendsViewModel(mockUserRepo, mockFriendRepo)
        advanceUntilIdle()

        var acceptedCallbackCalled = false
        viewModel.acceptInvitation("i1") {
            acceptedCallbackCalled = true
        }
        advanceUntilIdle()

        assertTrue(acceptedCallbackCalled)
        val state = viewModel.uiState.value as FriendsUiState.Success
        assertEquals(0, state.pendingInvitations.size)
    }
}
