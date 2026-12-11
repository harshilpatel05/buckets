package com.bucket.app.data

object MockData {
    val currentUser = User(
        name = "Harshil Patel",
        handle = "@harshil",
        bio = "Collecting places and little moments.",
        avatarInitial = "H",
        bucketsCount = 8,
        experiencesCount = 31,
        memoriesCount = 12
    )

    // Unsplash High-res imagery matching mockups
    const val IMAGE_COAST_LAKE = "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=1000&q=80"
    const val IMAGE_CLIFF_WALK = "https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?auto=format&fit=crop&w=1000&q=80"
    const val IMAGE_MOUNTAIN_HIKE = "https://images.unsplash.com/photo-1551632811-561732d1e306?auto=format&fit=crop&w=1000&q=80"
    const val IMAGE_NORTHERN_LIGHTS = "https://images.unsplash.com/photo-1531366936337-7c912a4589a7?auto=format&fit=crop&w=1000&q=80"
    const val IMAGE_CLEAR_WATER = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=1000&q=80"
    const val IMAGE_OLD_TOWN = "https://images.unsplash.com/photo-1516483638261-f4dbaf036963?auto=format&fit=crop&w=1000&q=80"
    const val IMAGE_SUNSET_BEACH = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=1000&q=80"
    const val IMAGE_OUTDOOR_LUNCH = "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?auto=format&fit=crop&w=1000&q=80"

    val sampleBuckets = listOf(
        Bucket(
            id = "b1",
            name = "The coast is calling",
            description = "Coastal drives, ocean views and morning walks.",
            type = BucketType.PERSONAL,
            coverImageUrl = IMAGE_COAST_LAKE,
            experiencesCount = 8,
            completedCount = 3,
            subtitle = "FEATURED BUCKET"
        ),
        Bucket(
            id = "b2",
            name = "Places to go",
            description = "A collection of places I want to see, slowly and fully.",
            type = BucketType.PERSONAL,
            coverImageUrl = IMAGE_COAST_LAKE,
            experiencesCount = 12,
            completedCount = 3,
            subtitle = "PERSONAL BUCKET"
        ),
        Bucket(
            id = "b3",
            name = "Little adventures",
            description = "Weekend escapes and quick trips.",
            type = BucketType.PERSONAL,
            coverImageUrl = IMAGE_CLIFF_WALK,
            experiencesCount = 8,
            completedCount = 2
        ),
        Bucket(
            id = "b4",
            name = "Someday, together",
            description = "Shared dreams for the future.",
            type = BucketType.SHARED,
            coverImageUrl = IMAGE_MOUNTAIN_HIKE,
            experiencesCount = 15,
            completedCount = 4,
            sharedWithSummary = "Shared · with Mira + 2",
            members = listOf("M", "A")
        )
    )

    val sampleExperiences = listOf(
        Experience(
            id = "e1",
            bucketId = "b2",
            bucketName = "Places to go",
            title = "See the northern lights",
            description = "A night beneath a sky that moves.",
            location = "Iceland",
            timeframe = "Winter",
            category = "Travel",
            imageUrl = IMAGE_NORTHERN_LIGHTS,
            status = ExperienceStatus.TO_TRY,
            tags = listOf("Iceland", "Winter", "Big dream"),
            collaborators = listOf("M", "A")
        ),
        Experience(
            id = "e2",
            bucketId = "b2",
            bucketName = "Places to go",
            title = "Swim in clear water",
            description = "Crystal clear ocean bays.",
            location = "Somewhere warm",
            timeframe = "Summer",
            category = "Adventure",
            imageUrl = IMAGE_CLEAR_WATER,
            status = ExperienceStatus.TO_TRY,
            tags = listOf("Beach", "Summer"),
            collaborators = listOf("M")
        ),
        Experience(
            id = "e3",
            bucketId = "b2",
            bucketName = "Places to go",
            title = "Walk through an old town",
            description = "Cobblestone streets and vibrant bougainvillea flowers.",
            location = "Portugal",
            timeframe = "Anytime",
            category = "Culture",
            imageUrl = IMAGE_OLD_TOWN,
            status = ExperienceStatus.COMPLETED,
            tags = listOf("Portugal", "Anytime"),
            collaborators = listOf("M", "A")
        )
    )

    val sampleFriendMoments = listOf(
        FriendMoment(
            id = "m1",
            title = "A weekend in the hills",
            subtitle = "Mira + 3 friends · 2 days ago",
            imageUrl = IMAGE_MOUNTAIN_HIKE,
            timeAgo = "2 days ago"
        ),
        FriendMoment(
            id = "m2",
            title = "Sunrise walk at coastal cliff",
            subtitle = "Aarav + 2 friends · Yesterday",
            imageUrl = IMAGE_CLIFF_WALK,
            timeAgo = "Yesterday"
        )
    )

    val sampleActivities = listOf(
        FriendActivity(
            id = "a1",
            friendName = "Mira",
            friendAvatarInitial = "M",
            actionText = "Mira added a new experience",
            detailText = "A weekend in the hills · 18 min ago",
            timeAgo = "18 min ago"
        ),
        FriendActivity(
            id = "a2",
            friendName = "Aarav",
            friendAvatarInitial = "A",
            actionText = "Aarav completed an experience",
            detailText = "Sunrise at the ridge · Yesterday",
            timeAgo = "Yesterday"
        )
    )

    val sampleInvitations = listOf(
        BucketInvitation(
            id = "i1",
            title = "Road trips we should take",
            inviterName = "Aarav",
            inviterAvatarInitial = "A",
            timeAgo = "1 day ago"
        )
    )

    val sampleMemories = listOf(
        Memory(
            id = "mem1",
            experienceId = "e3",
            title = "A weekend by the coast",
            location = "Portugal",
            dateStr = "October",
            imageUrls = listOf(IMAGE_OLD_TOWN)
        ),
        Memory(
            id = "mem2",
            experienceId = "e4",
            title = "Sunrise at the ridge",
            location = "Ridge point",
            dateStr = "November",
            imageUrls = listOf(IMAGE_SUNSET_BEACH)
        ),
        Memory(
            id = "mem3",
            experienceId = "e5",
            title = "Lunch together",
            location = "Tuscany",
            dateStr = "September",
            imageUrls = listOf(IMAGE_OUTDOOR_LUNCH)
        )
    )
}
