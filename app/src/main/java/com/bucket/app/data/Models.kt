package com.bucket.app.data

enum class BucketType {
    PERSONAL, SHARED
}

enum class ExperienceStatus {
    TO_TRY, COMPLETED
}

data class User(
    val name: String,
    val handle: String,
    val bio: String,
    val avatarInitial: String,
    val bucketsCount: Int,
    val experiencesCount: Int,
    val memoriesCount: Int
)

data class Bucket(
    val id: String,
    val name: String,
    val description: String,
    val type: BucketType,
    val coverImageUrl: String,
    val experiencesCount: Int,
    val completedCount: Int,
    val subtitle: String = "",
    val sharedWithSummary: String = "",
    val members: List<String> = emptyList()
)

data class Experience(
    val id: String,
    val bucketId: String,
    val bucketName: String,
    val title: String,
    val description: String,
    val location: String = "",
    val timeframe: String = "",
    val category: String = "Travel",
    val imageUrl: String,
    val status: ExperienceStatus = ExperienceStatus.TO_TRY,
    val tags: List<String> = emptyList(),
    val note: String = "",
    val collaborators: List<String> = emptyList()
)

data class Memory(
    val id: String,
    val experienceId: String,
    val title: String,
    val location: String,
    val dateStr: String,
    val imageUrls: List<String>,
    val note: String = ""
)

data class FriendActivity(
    val id: String,
    val friendName: String,
    val friendAvatarInitial: String,
    val actionText: String,
    val detailText: String,
    val timeAgo: String
)

data class BucketInvitation(
    val id: String,
    val title: String,
    val inviterName: String,
    val inviterAvatarInitial: String,
    val timeAgo: String
)

data class FriendMoment(
    val id: String,
    val title: String,
    val subtitle: String,
    val imageUrl: String,
    val timeAgo: String
)
