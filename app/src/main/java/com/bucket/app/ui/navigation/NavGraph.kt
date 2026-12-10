package com.bucket.app.ui.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.bucket.app.ui.components.BottomTab
import com.bucket.app.ui.screens.*

object NavDestinations {
    const val HOME = "home"
    const val BUCKETS = "buckets"
    const val FRIENDS = "friends"
    const val PROFILE = "profile"
    const val BUCKET_DETAIL = "bucket_detail/{bucketId}"
    const val EXPERIENCE_DETAIL = "experience_detail/{experienceId}"
    const val COMPLETE_EXPERIENCE = "complete_experience/{experienceId}"
    const val CREATE_BUCKET = "create_bucket"
    const val ADD_EXPERIENCE = "add_experience/{bucketId}"
}

@Composable
fun BucketNavGraph(
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = NavDestinations.HOME,
        enterTransition = { fadeIn(animationSpec = tween(300)) },
        exitTransition = { fadeOut(animationSpec = tween(300)) },
        popEnterTransition = { fadeIn(animationSpec = tween(300)) },
        popExitTransition = { fadeOut(animationSpec = tween(300)) }
    ) {
        // Tab 1: Home
        composable(NavDestinations.HOME) {
            HomeScreen(
                onNavigateToBucketDetail = { bucketId ->
                    navController.navigate("bucket_detail/$bucketId")
                },
                onNavigateToTab = { tab ->
                    when (tab) {
                        BottomTab.HOME -> navController.navigate(NavDestinations.HOME) { launchSingleTop = true }
                        BottomTab.BUCKETS -> navController.navigate(NavDestinations.BUCKETS) { launchSingleTop = true }
                        BottomTab.FRIENDS -> navController.navigate(NavDestinations.FRIENDS) { launchSingleTop = true }
                        BottomTab.PROFILE -> navController.navigate(NavDestinations.PROFILE) { launchSingleTop = true }
                    }
                }
            )
        }

        // Tab 2: Buckets
        composable(NavDestinations.BUCKETS) {
            BucketsScreen(
                onNavigateToBucketDetail = { bucketId ->
                    navController.navigate("bucket_detail/$bucketId")
                },
                onNavigateToCreateBucket = {
                    navController.navigate(NavDestinations.CREATE_BUCKET)
                },
                onNavigateToTab = { tab ->
                    when (tab) {
                        BottomTab.HOME -> navController.navigate(NavDestinations.HOME) { launchSingleTop = true }
                        BottomTab.BUCKETS -> navController.navigate(NavDestinations.BUCKETS) { launchSingleTop = true }
                        BottomTab.FRIENDS -> navController.navigate(NavDestinations.FRIENDS) { launchSingleTop = true }
                        BottomTab.PROFILE -> navController.navigate(NavDestinations.PROFILE) { launchSingleTop = true }
                    }
                }
            )
        }

        // Tab 3: Friends
        composable(NavDestinations.FRIENDS) {
            FriendsScreen(
                onNavigateToBucketDetail = { bucketId ->
                    navController.navigate("bucket_detail/$bucketId")
                },
                onNavigateToTab = { tab ->
                    when (tab) {
                        BottomTab.HOME -> navController.navigate(NavDestinations.HOME) { launchSingleTop = true }
                        BottomTab.BUCKETS -> navController.navigate(NavDestinations.BUCKETS) { launchSingleTop = true }
                        BottomTab.FRIENDS -> navController.navigate(NavDestinations.FRIENDS) { launchSingleTop = true }
                        BottomTab.PROFILE -> navController.navigate(NavDestinations.PROFILE) { launchSingleTop = true }
                    }
                }
            )
        }

        // Tab 4: Profile
        composable(NavDestinations.PROFILE) {
            ProfileScreen(
                onNavigateToBucketDetail = { bucketId ->
                    navController.navigate("bucket_detail/$bucketId")
                },
                onNavigateToTab = { tab ->
                    when (tab) {
                        BottomTab.HOME -> navController.navigate(NavDestinations.HOME) { launchSingleTop = true }
                        BottomTab.BUCKETS -> navController.navigate(NavDestinations.BUCKETS) { launchSingleTop = true }
                        BottomTab.FRIENDS -> navController.navigate(NavDestinations.FRIENDS) { launchSingleTop = true }
                        BottomTab.PROFILE -> navController.navigate(NavDestinations.PROFILE) { launchSingleTop = true }
                    }
                }
            )
        }

        // Screen 05: Bucket Detail (Horizontal Push Transition)
        composable(
            route = NavDestinations.BUCKET_DETAIL,
            arguments = listOf(navArgument("bucketId") { type = NavType.StringType }),
            enterTransition = {
                slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(350, easing = FastOutSlowInEasing)) + fadeIn(tween(350))
            },
            exitTransition = {
                slideOutHorizontally(targetOffsetX = { -it / 3 }, animationSpec = tween(350, easing = FastOutSlowInEasing)) + fadeOut(tween(350))
            },
            popEnterTransition = {
                slideInHorizontally(initialOffsetX = { -it / 3 }, animationSpec = tween(350, easing = FastOutSlowInEasing)) + fadeIn(tween(350))
            },
            popExitTransition = {
                slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(350, easing = FastOutSlowInEasing)) + fadeOut(tween(350))
            }
        ) { backStackEntry ->
            val bucketId = backStackEntry.arguments?.getString("bucketId") ?: "b2"
            BucketDetailScreen(
                bucketId = bucketId,
                onBackClick = { navController.popBackStack() },
                onNavigateToExperienceDetail = { expId ->
                    navController.navigate("experience_detail/$expId")
                },
                onNavigateToAddExperience = { bId ->
                    navController.navigate("add_experience/$bId")
                }
            )
        }

        // Screen 06: Experience Detail (Horizontal Push Transition)
        composable(
            route = NavDestinations.EXPERIENCE_DETAIL,
            arguments = listOf(navArgument("experienceId") { type = NavType.StringType }),
            enterTransition = {
                slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(350, easing = FastOutSlowInEasing)) + fadeIn(tween(350))
            },
            exitTransition = {
                slideOutHorizontally(targetOffsetX = { -it / 3 }, animationSpec = tween(350, easing = FastOutSlowInEasing)) + fadeOut(tween(350))
            },
            popEnterTransition = {
                slideInHorizontally(initialOffsetX = { -it / 3 }, animationSpec = tween(350, easing = FastOutSlowInEasing)) + fadeIn(tween(350))
            },
            popExitTransition = {
                slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(350, easing = FastOutSlowInEasing)) + fadeOut(tween(350))
            }
        ) { backStackEntry ->
            val experienceId = backStackEntry.arguments?.getString("experienceId") ?: "e1"
            ExperienceDetailScreen(
                experienceId = experienceId,
                onBackClick = { navController.popBackStack() },
                onNavigateToComplete = { expId ->
                    navController.navigate("complete_experience/$expId")
                }
            )
        }

        // Screen 07: Complete Experience (Vertical Modal Transition)
        composable(
            route = NavDestinations.COMPLETE_EXPERIENCE,
            arguments = listOf(navArgument("experienceId") { type = NavType.StringType }),
            enterTransition = {
                slideInVertically(initialOffsetY = { it }, animationSpec = tween(380, easing = FastOutSlowInEasing)) + fadeIn(tween(380))
            },
            exitTransition = {
                slideOutVertically(targetOffsetY = { it }, animationSpec = tween(350, easing = FastOutSlowInEasing)) + fadeOut(tween(350))
            },
            popEnterTransition = {
                fadeIn(tween(300))
            },
            popExitTransition = {
                slideOutVertically(targetOffsetY = { it }, animationSpec = tween(350, easing = FastOutSlowInEasing)) + fadeOut(tween(350))
            }
        ) { backStackEntry ->
            val experienceId = backStackEntry.arguments?.getString("experienceId") ?: "e1"
            CompleteExperienceScreen(
                experienceId = experienceId,
                onBackClick = { navController.popBackStack() },
                onSaveMemoryClick = {
                    navController.popBackStack(NavDestinations.BUCKET_DETAIL, false)
                }
            )
        }

        // Screen 08: Create Bucket (Vertical Modal Transition)
        composable(
            route = NavDestinations.CREATE_BUCKET,
            enterTransition = {
                slideInVertically(initialOffsetY = { it }, animationSpec = tween(380, easing = FastOutSlowInEasing)) + fadeIn(tween(380))
            },
            exitTransition = {
                slideOutVertically(targetOffsetY = { it }, animationSpec = tween(350, easing = FastOutSlowInEasing)) + fadeOut(tween(350))
            },
            popEnterTransition = {
                fadeIn(tween(300))
            },
            popExitTransition = {
                slideOutVertically(targetOffsetY = { it }, animationSpec = tween(350, easing = FastOutSlowInEasing)) + fadeOut(tween(350))
            }
        ) {
            CreateBucketScreen(
                onBackClick = { navController.popBackStack() },
                onCreateBucketClick = {
                    navController.popBackStack()
                }
            )
        }

        // Screen 09: Add Experience (Horizontal Push Transition)
        composable(
            route = NavDestinations.ADD_EXPERIENCE,
            arguments = listOf(navArgument("bucketId") { type = NavType.StringType }),
            enterTransition = {
                slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(350, easing = FastOutSlowInEasing)) + fadeIn(tween(350))
            },
            exitTransition = {
                slideOutHorizontally(targetOffsetX = { -it / 3 }, animationSpec = tween(350, easing = FastOutSlowInEasing)) + fadeOut(tween(350))
            },
            popEnterTransition = {
                slideInHorizontally(initialOffsetX = { -it / 3 }, animationSpec = tween(350, easing = FastOutSlowInEasing)) + fadeIn(tween(350))
            },
            popExitTransition = {
                slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(350, easing = FastOutSlowInEasing)) + fadeOut(tween(350))
            }
        ) { backStackEntry ->
            val bucketId = backStackEntry.arguments?.getString("bucketId") ?: "b2"
            AddExperienceScreen(
                bucketId = bucketId,
                onBackClick = { navController.popBackStack() },
                onSaveExperienceClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
