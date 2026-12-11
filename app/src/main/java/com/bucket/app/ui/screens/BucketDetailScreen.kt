package com.bucket.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bucket.app.data.BucketType
import com.bucket.app.data.MockData
import com.bucket.app.ui.components.*
import com.bucket.app.ui.theme.*

@Composable
fun BucketDetailScreen(
    bucketId: String,
    onBackClick: () -> Unit,
    onNavigateToExperienceDetail: (String) -> Unit,
    onNavigateToAddExperience: (String) -> Unit
) {
    val bucket = MockData.sampleBuckets.find { it.id == bucketId } ?: MockData.sampleBuckets.first()
    val experiences = MockData.sampleExperiences
    var selectedFilter by remember { mutableStateOf("All 12") }
    val filters = listOf("All 12", "To try 09", "Completed 03")

    // Stateful members list for interactive adding/toggling between Variant 1 and Variant 2
    var membersList by remember { mutableStateOf(bucket.members) }

    Scaffold(
        topBar = {
            DetailTopBar(
                backLabel = "BUCKETS",
                onBackClick = onBackClick,
                onMoreClick = { }
            )
        },
        containerColor = BackgroundCanvas
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Bucket Title & Subtitle Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = bucket.name,
                    style = Typography.displayLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = bucket.description,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hero Cover Image
            HeroImageCard(
                imageUrl = bucket.coverImageUrl,
                badgeTagText = "",
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Progress Bar Section
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                BucketProgressCard(
                    completedCount = bucket.completedCount,
                    totalCount = bucket.experiencesCount
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Collaborators Section (Only visible if bucket is SHARED)
            if (bucket.type == BucketType.SHARED) {
                val hasMembers = membersList.isNotEmpty()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Title and Subtitle depending on whether friends are added
                    Column {
                        Text(
                            text = if (hasMembers) "Added Friends" else "Who would you go with?",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (hasMembers) "Friends collaborating in this bucket." else "Add friends when you're ready to plan.",
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }

                    // Avatar Group with plus button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy((-8).dp)
                    ) {
                        membersList.forEach { initial ->
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(if (initial == "M") AvatarBgM else AvatarBgA),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initial,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = TextPrimary
                                )
                            }
                        }

                        // '+' Add Friend Button (toggles/adds members dynamically for interaction)
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(SurfaceNeutral)
                                .clickable {
                                    membersList = if (hasMembers) emptyList() else listOf("M", "A")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add friend",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))
            } else {
                Spacer(modifier = Modifier.height(4.dp))
            }

            // Section Header: "Experiences" + "+ Add Experience" CTA on right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Experiences",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = TextPrimary
                )
                Text(
                    text = "+ Add Experience",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = PrimaryBlack,
                    modifier = Modifier.clickable { onNavigateToAddExperience(bucket.id) }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Filter Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { filter ->
                    BucketFilterChip(
                        text = filter,
                        isSelected = filter == selectedFilter,
                        onClick = { selectedFilter = filter }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // List of Experience Cards
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                experiences.forEach { exp ->
                    ExperienceListItemCard(
                        experience = exp,
                        onClick = { onNavigateToExperienceDetail(exp.id) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Main Black Pill CTA Button: "Complete bucket"
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Button(
                    onClick = { },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = PillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlack,
                        contentColor = SurfaceWhite
                    )
                ) {
                    Text(
                        text = "Complete bucket",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = SurfaceWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Footer note
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (bucket.type == BucketType.PERSONAL) "PRIVATE · ONLY YOU CAN SEE THIS BUCKET" else "SHARED · ONLY BUCKET MEMBERS CAN SEE IT",
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.1.sp,
                    color = TextTertiary
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
