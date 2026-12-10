package com.bucket.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bucket.app.data.MockData
import com.bucket.app.ui.components.*
import com.bucket.app.ui.theme.*

@Composable
fun BucketsScreen(
    onNavigateToBucketDetail: (String) -> Unit,
    onNavigateToCreateBucket: () -> Unit,
    onNavigateToTab: (BottomTab) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("All 04") }
    val categories = listOf("All 04", "Personal 03", "Shared 01")
    var selectedCarouselIndex by remember { mutableIntStateOf(0) }
    val buckets = MockData.sampleBuckets

    Scaffold(
        topBar = {
            MainTopBar(
                avatarInitial = MockData.currentUser.avatarInitial,
                onProfileClick = { onNavigateToTab(BottomTab.PROFILE) }
            )
        },
        bottomBar = {
            BucketBottomNavigation(
                selectedTab = BottomTab.BUCKETS,
                onTabSelected = onNavigateToTab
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
            // Title Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Your buckets",
                    style = Typography.displayLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Your ideas, all in one place.",
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Filter Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    BucketFilterChip(
                        text = category,
                        isSelected = category == selectedCategory,
                        onClick = { selectedCategory = category }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section Header: "Your collection" + index "01 / 04"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Your collection",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = TextPrimary
                )
                Text(
                    text = String.format("%02d / %02d", selectedCarouselIndex + 1, buckets.size),
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    color = TextTertiary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Layered Carousel of Buckets
            LayeredCardCarousel(
                buckets = buckets,
                selectedIndex = selectedCarouselIndex,
                onIndexChanged = { selectedCarouselIndex = it },
                onBucketClick = { bucket -> onNavigateToBucketDetail(bucket.id) }
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Section Header: "More buckets" + "+ NEW BUCKET" CTA button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "More buckets",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = TextPrimary
                )
                Text(
                    text = "+ NEW BUCKET",
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    color = TextSecondary,
                    modifier = Modifier.clickable { onNavigateToCreateBucket() }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Collection Rows List
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                buckets.drop(2).forEach { bucket ->
                    BucketCollectionRowCard(
                        bucket = bucket,
                        onClick = { onNavigateToBucketDetail(bucket.id) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
