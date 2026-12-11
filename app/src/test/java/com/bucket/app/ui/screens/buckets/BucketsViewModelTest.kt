package com.bucket.app.ui.screens.buckets

import com.bucket.app.data.Bucket
import com.bucket.app.data.BucketType
import com.bucket.app.data.Experience
import com.bucket.app.data.User
import com.bucket.app.data.local.AuthAndSessionManager
import com.bucket.app.data.remote.BucketApiService
import com.bucket.app.data.repository.BucketRepository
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
class BucketsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val sampleUser = User("Harshil Patel", "@harshil", "Bio", "H", 8, 31, 12)
    private val sampleBuckets = listOf(
        Bucket("b1", "Coast", "Desc", BucketType.PERSONAL, "", 8, 3),
        Bucket("b2", "Together", "Desc", BucketType.SHARED, "", 15, 4)
    )

    private lateinit var mockUserRepo: UserRepository
    private lateinit var mockBucketRepo: BucketRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        val fakeApiService = object : BucketApiService {
            override suspend fun getUserProfile(authToken: String): User = sampleUser
            override suspend fun getBuckets(typeFilter: String?, statusFilter: String?, categoryFilter: String?): List<Bucket> = sampleBuckets
            override suspend fun getExperiencesForBucket(bucketId: String): List<Experience> = emptyList()
            override suspend fun getExperiencesByIds(ids: List<String>): List<Experience> = emptyList()
        }

        val fakeSessionManager = object : AuthAndSessionManager(null) {
            override val authTokenFlow: Flow<String> = flowOf("token_test")
            override val lastViewedIdsFlow: Flow<List<String>> = flowOf(emptyList())
        }

        mockUserRepo = object : UserRepository(fakeApiService, fakeSessionManager) {
            override suspend fun getUserProfile(): Result<User> = Result.success(sampleUser)
        }

        mockBucketRepo = object : BucketRepository(fakeApiService, fakeSessionManager) {
            override suspend fun getHomeScreenBuckets(
                typeFilter: String?,
                statusFilter: String?,
                categoryFilter: String?
            ): Result<List<Bucket>> = Result.success(sampleBuckets)
        }
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testInitialBucketsDataLoadAndCategoryCounts() = runTest {
        val viewModel = BucketsViewModel(mockUserRepo, mockBucketRepo)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is BucketsUiState.Success)

        val successState = state as BucketsUiState.Success
        assertEquals(2, successState.totalCount)
        assertEquals(1, successState.personalCount)
        assertEquals(1, successState.sharedCount)
        assertEquals(2, successState.filteredBuckets.size)
    }

    @Test
    fun testSelectCategoryFiltering() = runTest {
        val viewModel = BucketsViewModel(mockUserRepo, mockBucketRepo)
        advanceUntilIdle()

        viewModel.selectCategory("Personal")

        val state = viewModel.uiState.value as BucketsUiState.Success
        assertEquals("Personal", state.selectedCategory)
        assertEquals(1, state.filteredBuckets.size)
        assertEquals(BucketType.PERSONAL, state.filteredBuckets.first().type)
    }
}
