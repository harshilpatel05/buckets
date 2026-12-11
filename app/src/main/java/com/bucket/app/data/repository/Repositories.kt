package com.bucket.app.data.repository

import com.bucket.app.data.Bucket
import com.bucket.app.data.Experience
import com.bucket.app.data.User
import com.bucket.app.data.local.AuthAndSessionManager
import com.bucket.app.data.remote.BucketApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow

open class UserRepository(
    private val apiService: BucketApiService,
    private val sessionManager: AuthAndSessionManager,
) {
    open suspend fun getUserProfile(): Result<User> {
        return runCatching {
            val token = sessionManager.authTokenFlow.first()
            apiService.getUserProfile(token)
        }
    }
}

open class BucketRepository(
    private val apiService: BucketApiService,
    private val sessionManager: AuthAndSessionManager,
) {
    open suspend fun getHomeScreenBuckets(
        typeFilter: String? = null,
        statusFilter: String? = null,
        categoryFilter: String? = null,
    ): Result<List<Bucket>> {
        return runCatching {
            apiService.getBuckets(typeFilter, statusFilter, categoryFilter)
        }
    }

    open fun getLastViewedExperiencesFlow(): Flow<List<Experience>> = flow {
        val lastViewedIds = sessionManager.lastViewedIdsFlow.first()
        if (lastViewedIds.isEmpty()) {
            emit(emptyList())
        } else {
            val resolvedExperiences = apiService.getExperiencesByIds(lastViewedIds.take(5))
            emit(resolvedExperiences)
        }
    }

    open suspend fun recordExperienceView(experienceId: String) {
        sessionManager.recordLastViewedExperience(experienceId)
    }
}
