package com.bucket.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.bucket.app.data.Bucket
import com.bucket.app.data.BucketType
import com.bucket.app.ui.theme.PrimaryBlack
import com.bucket.app.ui.theme.SurfaceWhite
import com.bucket.app.ui.theme.TextPrimary
import com.bucket.app.ui.theme.TextSecondary
import com.bucket.app.ui.theme.TextTertiary
import kotlin.math.absoluteValue

@Composable
fun LayeredCardCarousel(
    buckets: List<Bucket>,
    selectedIndex: Int,
    onIndexChanged: (Int) -> Unit,
    onBucketClick: (Bucket) -> Unit,
    modifier: Modifier = Modifier
) {
    if (buckets.isEmpty()) return

    val context = LocalContext.current
    val pagerState = rememberPagerState(
        initialPage = selectedIndex,
        pageCount = { buckets.size }
    )

    // Sync selectedIndex with pagerState
    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage != selectedIndex) {
            onIndexChanged(pagerState.currentPage)
        }
    }
    LaunchedEffect(selectedIndex) {
        if (selectedIndex != pagerState.currentPage && selectedIndex in buckets.indices) {
            pagerState.animateScrollToPage(
                page = selectedIndex,
                animationSpec = spring(
                    stiffness = Spring.StiffnessLow,
                    dampingRatio = Spring.DampingRatioMediumBouncy
                )
            )
        }
    }

    val flingBehavior = PagerDefaults.flingBehavior(
        state = pagerState,
        snapAnimationSpec = spring(
            stiffness = Spring.StiffnessLow,
            dampingRatio = Spring.DampingRatioMediumBouncy
        )
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            flingBehavior = flingBehavior,
            modifier = Modifier
                .fillMaxWidth()
                .height(415.dp)
                .graphicsLayer { clip = false },
            contentPadding = PaddingValues(horizontal = 48.dp),
            pageSpacing = (-24).dp,
            beyondViewportPageCount = 2
        ) { page ->
            val bucket = buckets[page]
            val pageOffset = (
                (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
            )
            val absOffset = pageOffset.absoluteValue.coerceIn(0f, 2f)

            // Scale: Center page = 1.0f, adjacent pages = 0.88f
            val baseScale = lerp(1.0f, 0.88f, absOffset.coerceIn(0f, 1f))

            // Touch Press-Down Interaction Scale Feedback
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val pressScale by animateFloatAsState(
                targetValue = if (isPressed) 0.96f else 1.0f,
                animationSpec = spring(stiffness = Spring.StiffnessHigh, dampingRatio = Spring.DampingRatioNoBouncy),
                label = "pressScale"
            )

            val finalScale = baseScale * pressScale

            // Rotation: Center = 0 deg, Left page (offset > 0) = -6 deg, Right page (offset < 0) = +6 deg
            val rotation = when {
                pageOffset > 0f -> lerp(0f, -6f, absOffset.coerceIn(0f, 1f))
                pageOffset < 0f -> lerp(0f, 6f, absOffset.coerceIn(0f, 1f))
                else -> 0f
            }

            // Alpha transparency: Center = 1.0f, side = 0.85f
            val alpha = lerp(1.0f, 0.85f, absOffset.coerceIn(0f, 1f))

            // Custom shadow elevation (lerp from 12.dp to 2.dp)
            val shadowElevation = lerp(12f, 2f, absOffset.coerceIn(0f, 1f)).dp

            // Z-Index calculation: center card (absOffset ~ 0) gets highest Z-index (10f), side cards get lower Z-index
            val computedZIndex = 10f - absOffset

            Box(
                modifier = Modifier
                    .zIndex(computedZIndex)
                    .fillMaxWidth()
                    .height(390.dp)
                    .graphicsLayer { clip = false },
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .width(280.dp)
                        .fillMaxHeight()
                        .shadow(
                            elevation = shadowElevation,
                            shape = RoundedCornerShape(32.dp),
                            clip = false,
                            ambientColor = Color.Black.copy(alpha = 0.08f),
                            spotColor = Color.Black.copy(alpha = 0.12f)
                        )
                        .graphicsLayer {
                            this.scaleX = finalScale
                            this.scaleY = finalScale
                            this.rotationZ = rotation
                            this.alpha = alpha
                            this.clip = false
                        }
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) {
                            if (page == pagerState.currentPage) {
                                onBucketClick(bucket)
                            }
                        },
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    ) {
                        // Photo framed inside white card container with rounded corners on all 4 sides!
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(24.dp))
                        ) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(bucket.coverImageUrl)
                                    .crossfade(true)
                                    .crossfade(300)
                                    .build(),
                                contentDescription = bucket.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Bottom Metadata text block
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = (bucket.subtitle.ifEmpty {
                                    if (bucket.type == BucketType.PERSONAL) "PERSONAL BUCKET" else "SHARED BUCKET"
                                }).uppercase(),
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 1.1.sp,
                                color = TextTertiary
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = bucket.name,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 20.sp,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${bucket.experiencesCount} experiences · ${bucket.completedCount} completed",
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Pagination Dots Indicator (`. = . .`)
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            buckets.indices.forEach { index ->
                val isSelected = index == pagerState.currentPage
                val dotWidth by animateFloatAsState(
                    targetValue = if (isSelected) 22f else 5f,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = Spring.DampingRatioNoBouncy),
                    label = "dotWidth"
                )
                Box(
                    modifier = Modifier
                        .height(5.dp)
                        .width(dotWidth.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) PrimaryBlack else TextTertiary.copy(alpha = 0.4f))
                )
            }
        }
    }
}
