package com.bucket.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.bucket.app.ui.theme.SurfaceNeutral

@Composable
fun BucketsScreenSkeleton(
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "bucketsShimmerTransition")
    val translateAnim = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bucketsShimmerTranslate"
    )

    val shimmerColors = listOf(
        SurfaceNeutral,
        SurfaceNeutral.copy(alpha = 0.4f),
        SurfaceNeutral
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = androidx.compose.ui.geometry.Offset(translateAnim.value - 200f, translateAnim.value - 200f),
        end = androidx.compose.ui.geometry.Offset(translateAnim.value, translateAnim.value)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Title Skeleton Line
        Box(
            modifier = Modifier
                .width(180.dp)
                .height(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(brush)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Subtitle Skeleton Line
        Box(
            modifier = Modifier
                .width(220.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(brush)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Filter Chips Skeleton Row
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .width(72.dp)
                    .height(32.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(brush)
            )
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(32.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(brush)
            )
            Box(
                modifier = Modifier
                    .width(88.dp)
                    .height(32.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(brush)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Carousel Skeleton Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(brush)
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Collection Row Skeleton 1
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(brush)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Collection Row Skeleton 2
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(brush)
        )
    }
}
