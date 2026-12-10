package com.bucket.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bucket.app.ui.theme.BackgroundCanvas
import com.bucket.app.ui.theme.BorderLight
import com.bucket.app.ui.theme.PrimaryBlack
import com.bucket.app.ui.theme.TextSecondary

enum class BottomTab(val title: String) {
    HOME("HOME"),
    BUCKETS("BUCKETS"),
    FRIENDS("FRIENDS"),
    PROFILE("PROFILE")
}

@Composable
fun BucketBottomNavigation(
    selectedTab: BottomTab,
    onTabSelected: (BottomTab) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BackgroundCanvas)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(color = BorderLight, thickness = 1.dp)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomTab.values().forEach { tab ->
                val isSelected = tab == selectedTab

                val indicatorWidth by animateDpAsState(
                    targetValue = if (isSelected) 22.dp else 0.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = Spring.DampingRatioNoBouncy),
                    label = "indicatorWidth"
                )

                val textColor by animateColorAsState(
                    targetValue = if (isSelected) PrimaryBlack else TextSecondary,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    label = "textColor"
                )

                val indicatorColor by animateColorAsState(
                    targetValue = if (isSelected) PrimaryBlack else BackgroundCanvas,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    label = "indicatorColor"
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onTabSelected(tab) }
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    // Animated Top Active Indicator Bar
                    Box(
                        modifier = Modifier
                            .width(indicatorWidth)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(indicatorColor)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = tab.title,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp,
                        color = textColor
                    )
                }
            }
        }
    }
}
