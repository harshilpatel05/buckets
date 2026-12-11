package com.bucket.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import com.bucket.app.data.repository.FriendRepository
import com.bucket.app.data.repository.UserRepository
import com.bucket.app.ui.components.*
import com.bucket.app.ui.screens.friends.*
import com.bucket.app.ui.theme.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendsScreen(
    onNavigateToBucketDetail: (String) -> Unit,
    onNavigateToTab: (BottomTab) -> Unit,
    viewModel: FriendsViewModel? = null,
) {
    val context = LocalContext.current.applicationContext
    val friendsViewModel = viewModel ?: remember {
        val sessionManager = AuthAndSessionManager(context)
        val apiService = RestBucketApiService()
        val userRepo = UserRepository(apiService, sessionManager)
        val friendRepo = FriendRepository(apiService)
        FriendsViewModel(userRepo, friendRepo)
    }

    val uiState by friendsViewModel.uiState.collectAsState()
    val filterState by friendsViewModel.filterState.collectAsState()
    var showFilterSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            MainTopBar(
                avatarInitial = if (uiState is FriendsUiState.Success) (uiState as FriendsUiState.Success).user.avatarInitial else "H",
                activeFilterCount = filterState.activeCount,
                onProfileClick = { onNavigateToTab(BottomTab.PROFILE) },
                onFilterClick = { showFilterSheet = true }
            )
        },
        bottomBar = {
            BucketBottomNavigation(
                selectedTab = BottomTab.FRIENDS,
                onTabSelected = { tab ->
                    if (tab == BottomTab.FRIENDS) {
                        friendsViewModel.refresh()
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
                onApply = { newFilters -> friendsViewModel.applyFilters(newFilters) },
                onReset = { friendsViewModel.resetFilters() },
                onDismiss = { showFilterSheet = false }
            )
        }

        when (val state = uiState) {
            is FriendsUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    FriendsScreenSkeleton()
                }
            }

            is FriendsUiState.Error -> {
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
                            text = "Unable to load friend activity",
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
                            onClick = { friendsViewModel.loadFriendsData() },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlack)
                        ) {
                            Text("Retry loading", color = SurfaceWhite)
                        }
                    }
                }
            }

            is FriendsUiState.Empty -> {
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
                            text = "No friend activity yet",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Invite friends to share bucket lists and collaborate on experiences.",
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            is FriendsUiState.Success -> {
                PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { friendsViewModel.refresh() },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Header Title: "Your circle."
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Your circle.",
                                style = Typography.displayLarge,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "See what your friends are up to.",
                                fontWeight = FontWeight.Normal,
                                fontSize = 14.sp,
                                color = TextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Section Header: "A moment from your circle" + "FEATURED"
                        if (state.featuredMoment != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "A moment from your circle",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 17.sp,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "FEATURED",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.sp,
                                    color = TextTertiary
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Featured Friend Moment Card
                            val featuredMoment = state.featuredMoment
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp)
                            ) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(310.dp)
                                        .clickable { onNavigateToBucketDetail("b4") },
                                    shape = RoundedCornerShape(32.dp),
                                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(220.dp)
                                                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                                        ) {
                                            AsyncImage(
                                                model = featuredMoment.imageUrl,
                                                contentDescription = featuredMoment.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }

                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 20.dp, vertical = 12.dp)
                                        ) {
                                            Text(
                                                text = "FRIEND MOMENT",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp,
                                                letterSpacing = 1.1.sp,
                                                color = TextTertiary
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = featuredMoment.title,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 18.sp,
                                                color = TextPrimary
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = featuredMoment.subtitle,
                                                fontWeight = FontWeight.Normal,
                                                fontSize = 12.sp,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(28.dp))
                        }

                        // Section Header: "Recent activity" + "VIEW ALL"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recent activity",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 17.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = "VIEW ALL",
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 1.sp,
                                color = TextSecondary,
                                modifier = Modifier.clickable { }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Recent activity list
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        ) {
                            state.activities.forEach { activity ->
                                ActivityListItemCard(
                                    activity = activity,
                                    onClick = { onNavigateToBucketDetail("b4") }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Section Header & Cards: Pending Invites
                        if (state.pendingInvitations.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Invites",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 17.sp,
                                    color = TextPrimary
                                )
                                Text(
                                    text = String.format(
                                        Locale.getDefault(),
                                        "%02d PENDING",
                                        state.pendingInvitations.size
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.sp,
                                    color = TextTertiary
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Pending Invitation Cards List
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                state.pendingInvitations.forEach { invitation ->
                                    InvitationCard(
                                        invitation = invitation,
                                        onJoinClick = {
                                            friendsViewModel.acceptInvitation(invitation.id) {
                                                onNavigateToBucketDetail("b4")
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
        }
    }
}
