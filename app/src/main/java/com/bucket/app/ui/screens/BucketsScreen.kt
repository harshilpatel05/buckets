package com.bucket.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bucket.app.data.local.AuthAndSessionManager
import com.bucket.app.data.remote.RestBucketApiService
import com.bucket.app.data.repository.BucketRepository
import com.bucket.app.data.repository.UserRepository
import com.bucket.app.ui.components.*
import com.bucket.app.ui.screens.buckets.*
import com.bucket.app.ui.theme.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BucketsScreen(
    onNavigateToBucketDetail: (String) -> Unit,
    onNavigateToCreateBucket: () -> Unit,
    onNavigateToTab: (BottomTab) -> Unit,
    viewModel: BucketsViewModel? = null,
) {
    val context = LocalContext.current.applicationContext
    val bucketsViewModel = viewModel ?: remember {
        val sessionManager = AuthAndSessionManager(context)
        val apiService = RestBucketApiService()
        val userRepo = UserRepository(apiService, sessionManager)
        val bucketRepo = BucketRepository(apiService, sessionManager)
        BucketsViewModel(userRepo, bucketRepo)
    }

    val uiState by bucketsViewModel.uiState.collectAsState()
    val filterState by bucketsViewModel.filterState.collectAsState()
    var showFilterSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            MainTopBar(
                avatarInitial = if (uiState is BucketsUiState.Success) (uiState as BucketsUiState.Success).user.avatarInitial else "H",
                activeFilterCount = filterState.activeCount,
                onProfileClick = { onNavigateToTab(BottomTab.PROFILE) },
                onFilterClick = { showFilterSheet = true }
            )
        },
        bottomBar = {
            BucketBottomNavigation(
                selectedTab = BottomTab.BUCKETS,
                onTabSelected = { tab ->
                    if (tab == BottomTab.BUCKETS) {
                        bucketsViewModel.refresh()
                    } else {
                        onNavigateToTab(tab)
                    }
                }
            )
        },
        containerColor = BackgroundCanvas
    ) { paddingValues ->

        if (showFilterSheet) {
            HomeFilterBottomSheet(
                filterState = filterState,
                onApply = { newFilters -> bucketsViewModel.applyFilters(newFilters) },
                onReset = { bucketsViewModel.resetFilters() },
                onDismiss = { showFilterSheet = false }
            )
        }

        when (val state = uiState) {
            is BucketsUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    BucketsScreenSkeleton()
                }
            }

            is BucketsUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text = "Unable to load buckets",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = state.message,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { bucketsViewModel.loadBucketsData() },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlack)
                        ) {
                            Text("Retry loading", color = SurfaceWhite)
                        }
                    }
                }
            }

            is BucketsUiState.Empty -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text = "No buckets found",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Start by creating your first bucket collection.",
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.sp,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = onNavigateToCreateBucket,
                            shape = PillShape,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlack)
                        ) {
                            Text("+ Create your first bucket", color = SurfaceWhite, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            is BucketsUiState.Success -> {
                PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { bucketsViewModel.refresh() },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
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

                        // Filter Chips with Dynamic Category Counts
                        val categoriesWithCounts = listOf(
                            Pair("All", "All " + String.format(Locale.getDefault(), "%02d", state.totalCount)),
                            Pair("Personal", "Personal " + String.format(Locale.getDefault(), "%02d", state.personalCount)),
                            Pair("Shared", "Shared " + String.format(Locale.getDefault(), "%02d", state.sharedCount))
                        )

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(categoriesWithCounts) { (categoryKey, displayLabel) ->
                                BucketFilterChip(
                                    text = displayLabel,
                                    isSelected = categoryKey.equals(state.selectedCategory, ignoreCase = true),
                                    onClick = { bucketsViewModel.selectCategory(categoryKey) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        if (state.filteredBuckets.isNotEmpty()) {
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
                                    text = String.format(
                                        Locale.getDefault(),
                                        "%02d / %02d",
                                        bucketsViewModel.carouselIndex + 1,
                                        state.filteredBuckets.size
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.sp,
                                    color = TextTertiary
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Layered Carousel of Buckets
                            LayeredCardCarousel(
                                buckets = state.filteredBuckets,
                                selectedIndex = bucketsViewModel.carouselIndex,
                                onIndexChanged = { bucketsViewModel.carouselIndex = it },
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
                                state.filteredBuckets.forEach { bucket ->
                                    BucketCollectionRowCard(
                                        bucket = bucket,
                                        onClick = { onNavigateToBucketDetail(bucket.id) }
                                    )
                                }
                            }
                        } else {
                            // Category empty fallback
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No buckets found in this category.",
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 14.sp,
                                    color = TextTertiary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
        }
    }
}
