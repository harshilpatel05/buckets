package com.bucket.app.data.remote

import com.bucket.app.data.Bucket
import com.bucket.app.data.BucketInvitation
import com.bucket.app.data.BucketType
import com.bucket.app.data.Experience
import com.bucket.app.data.FriendActivity
import com.bucket.app.data.FriendMoment
import com.bucket.app.data.MockData
import com.bucket.app.data.User
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

interface BucketApiService {
    suspend fun getUserProfile(authToken: String): User
    suspend fun getBuckets(
        typeFilter: String? = null,
        statusFilter: String? = null,
        categoryFilter: String? = null,
    ): List<Bucket>
    suspend fun getExperiencesForBucket(bucketId: String): List<Experience>
    suspend fun getExperiencesByIds(ids: List<String>): List<Experience>
    suspend fun getFriendMoments(): List<FriendMoment>
    suspend fun getFriendActivities(): List<FriendActivity>
    suspend fun getPendingInvitations(): List<BucketInvitation>
    suspend fun acceptInvitation(invitationId: String): Boolean
}

/**
 * Pre-production REST API Client Engine simulating network requests to https://api.bucketapp.com/v1/
 */
@Suppress("unused")
class RestBucketApiService : BucketApiService {

    private val baseNetworkDelayMs = 600L
    private val mutableInvitations = MockData.sampleInvitations.toMutableList()

    override suspend fun getUserProfile(authToken: String): User {
        delay(baseNetworkDelayMs.milliseconds)
        return MockData.currentUser
    }

    override suspend fun getBuckets(
        typeFilter: String?,
        statusFilter: String?,
        categoryFilter: String?,
    ): List<Bucket> {
        delay(baseNetworkDelayMs.milliseconds)
        var result = MockData.sampleBuckets

        // Filter by Type (PERSONAL vs SHARED)
        if (!typeFilter.isNullOrBlank() && (typeFilter != "All")) {
            val targetType = if (typeFilter.equals("PERSONAL", ignoreCase = true)) BucketType.PERSONAL else BucketType.SHARED
            result = result.filter { it.type == targetType }
        }

        // Filter by Status (Completed vs Pending)
        if (!statusFilter.isNullOrBlank() && (statusFilter != "All")) {
            result = if (statusFilter.equals("Completed", ignoreCase = true)) {
                result.filter { it.completedCount > 0 }
            } else {
                result.filter { it.completedCount < it.experiencesCount }
            }
        }

        return result
    }

    override suspend fun getExperiencesForBucket(bucketId: String): List<Experience> {
        delay(baseNetworkDelayMs.milliseconds)
        return MockData.sampleExperiences.filter { it.bucketId == bucketId }
    }

    override suspend fun getExperiencesByIds(ids: List<String>): List<Experience> {
        delay(baseNetworkDelayMs.milliseconds)
        if (ids.isEmpty()) return emptyList()
        val expMap = MockData.sampleExperiences.associateBy { it.id }
        return ids.mapNotNull { expMap[it] }
    }

    override suspend fun getFriendMoments(): List<FriendMoment> {
        delay(baseNetworkDelayMs.milliseconds)
        return MockData.sampleFriendMoments
    }

    override suspend fun getFriendActivities(): List<FriendActivity> {
        delay(baseNetworkDelayMs.milliseconds)
        return MockData.sampleActivities
    }

    override suspend fun getPendingInvitations(): List<BucketInvitation> {
        delay(baseNetworkDelayMs.milliseconds)
        return mutableInvitations.toList()
    }

    override suspend fun acceptInvitation(invitationId: String): Boolean {
        delay(baseNetworkDelayMs.milliseconds)
        return mutableInvitations.removeAll { it.id == invitationId }
    }
}
