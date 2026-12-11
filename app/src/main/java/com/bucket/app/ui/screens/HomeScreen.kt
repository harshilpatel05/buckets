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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bucket.app.data.local.AuthAndSessionManager
import com.bucket.app.data.remote.RestBucketApiService
import com.bucket.app.data.repository.BucketRepository
import com.bucket.app.data.repository.UserRepository
import com.bucket.app.ui.components.*
import com.bucket.app.ui.screens.home.*
import com.bucket.app.ui.theme.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToBucketDetail: (String) -> Unit,
    onNavigateToExperienceDetail: (String) -> Unit = {},
    onNavigateToTab: (BottomTab) -> Unit,
    viewModel: HomeViewModel? = null,
) {
    val context = LocalContext.current.applicationContext
    val homeViewModel = viewModel ?: remember {
        val sessionManager = AuthAndSessionManager(context)
        val apiService = RestBucketApiService()
        val userRepo = UserRepository(apiService, sessionManager)
        val bucketRepo = BucketRepository(apiService, sessionManager)
        HomeViewModel(userRepo, bucketRepo)
    }

    val uiState by homeViewModel.uiState.collectAsState()
    val filterState by homeViewModel.filterState.collectAsState()
    var showFilterSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            MainTopBar(
                avatarInitial = if (uiState is HomeUiState.Success) (uiState as HomeUiState.Success).user.avatarInitial else "H",
                activeFilterCount = filterState.activeCount,
                onProfileClick = { onNavigateToTab(BottomTab.PROFILE) },
                onFilterClick = { showFilterSheet = true }
            )
        },
        bottomBar = {
            BucketBottomNavigation(
                selectedTab = BottomTab.HOME,
                onTabSelected = { tab ->
                    if (tab == BottomTab.HOME) {
                        homeViewModel.refresh()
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
                onApply = { newFilters -> homeViewModel.applyFilters(newFilters) },
                onReset = { homeViewModel.resetFilters() },
                onDismiss = { showFilterSheet = false }
            )
        }

        when (val state = uiState) {
            is HomeUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    HomeScreenSkeleton()
                }
            }

            is HomeUiState.Error -> {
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
                            text = "Something went wrong",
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
                            onClick = { homeViewModel.loadHomeData() },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlack)
                        ) {
                            Text("Retry loading", color = SurfaceWhite)
                        }
                    }
                }
            }

            is HomeUiState.Empty -> {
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
                            text = "Create your first bucket list to start collecting experiences.",
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.sp,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { onNavigateToTab(BottomTab.BUCKETS) },
                            shape = PillShape,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlack)
                        ) {
                            Text("+ Create your first bucket", color = SurfaceWhite, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            is HomeUiState.Success -> {
                PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { homeViewModel.refresh() },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Greeting & Header Title Section
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "${state.greetingTimeOfDay}, ${state.user.name.uppercase()}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 1.1.sp,
                                color = TextTertiary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "A life worth\nlooking back to.",
                                style = Typography.displayLarge,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "One bucket at a time.",
                                fontWeight = FontWeight.Normal,
                                fontSize = 14.sp,
                                color = TextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Section Header: "Buckets around you" + index "01 / 04"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Buckets around you",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 17.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = String.format(Locale.getDefault(), "%02d / %02d", homeViewModel.carouselIndex + 1, state.buckets.size),
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 1.sp,
                                color = TextTertiary
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Layered Card Carousel
                        LayeredCardCarousel(
                            buckets = state.buckets,
                            selectedIndex = homeViewModel.carouselIndex,
                            onIndexChanged = { homeViewModel.carouselIndex = it },
                            onBucketClick = { bucket -> onNavigateToBucketDetail(bucket.id) }
                        )

                        Spacer(modifier = Modifier.height(28.dp))

                        // Section Header: "Last viewed" + "SEE ALL"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Last viewed",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 17.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = "SEE ALL",
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 1.sp,
                                color = TextSecondary,
                                modifier = Modifier.clickable { onNavigateToTab(BottomTab.BUCKETS) }
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Horizontal row of last viewed cards
                        if (state.lastViewedExperiences.isNotEmpty()) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(state.lastViewedExperiences) { exp ->
                                    Card(
                                        modifier = Modifier
                                            .width(180.dp)
                                            .height(90.dp)
                                            .clickable { onNavigateToExperienceDetail(exp.id) },
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            AsyncImage(
                                                model = exp.imageUrl,
                                                contentDescription = exp.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(68.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = exp.title,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp,
                                                color = TextPrimary,
                                                maxLines = 2
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // Fallback if no last viewed experiences history
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp)
                            ) {
                                Text(
                                    text = "No recently viewed experiences yet.",
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 13.sp,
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
