package com.bucket.app.data.repository

import com.bucket.app.data.BucketInvitation
import com.bucket.app.data.FriendActivity
import com.bucket.app.data.FriendMoment
import com.bucket.app.data.remote.BucketApiService

open class FriendRepository(
    private val apiService: BucketApiService,
) {
    open suspend fun getFriendMoments(): Result<List<FriendMoment>> {
        return runCatching { apiService.getFriendMoments() }
    }

    open suspend fun getFriendActivities(): Result<List<FriendActivity>> {
        return runCatching { apiService.getFriendActivities() }
    }

    open suspend fun getPendingInvitations(): Result<List<BucketInvitation>> {
        return runCatching { apiService.getPendingInvitations() }
    }

    open suspend fun acceptInvitation(invitationId: String): Result<Boolean> {
        return runCatching { apiService.acceptInvitation(invitationId) }
    }
}
