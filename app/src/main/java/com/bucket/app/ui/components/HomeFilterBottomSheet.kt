package com.bucket.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bucket.app.ui.screens.home.FilterState
import com.bucket.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeFilterBottomSheet(
    filterState: FilterState,
    onApply: (FilterState) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    var typeSelection by remember { mutableStateOf(filterState.typeFilter) }
    var statusSelection by remember { mutableStateOf(filterState.statusFilter) }
    var categorySelection by remember { mutableStateOf(filterState.categoryFilter) }

    val types = listOf("All", "Personal", "Shared")
    val statuses = listOf("All", "Completed", "Pending")
    val categories = listOf("All", "Travel", "Adventure", "Food", "Culture")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = BackgroundCanvas,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            // Title Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filter buckets",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = TextPrimary
                )

                Text(
                    text = "RESET ALL",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = TextSecondary,
                    modifier = Modifier.clickable {
                        onReset()
                        onDismiss()
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 1. Bucket Type Filter
            Text(
                text = "BUCKET TYPE",
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 1.1.sp,
                color = TextTertiary
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(types) { type ->
                    BucketFilterChip(
                        text = type,
                        isSelected = type == typeSelection,
                        onClick = { typeSelection = type }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. Status Filter
            Text(
                text = "COMPLETION STATUS",
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 1.1.sp,
                color = TextTertiary
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(statuses) { status ->
                    BucketFilterChip(
                        text = status,
                        isSelected = status == statusSelection,
                        onClick = { statusSelection = status }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 3. Category Filter
            Text(
                text = "CATEGORY",
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 1.1.sp,
                color = TextTertiary
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    BucketFilterChip(
                        text = cat,
                        isSelected = cat == categorySelection,
                        onClick = { categorySelection = cat }
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Apply Button
            Button(
                onClick = {
                    onApply(
                        FilterState(
                            typeFilter = typeSelection,
                            statusFilter = statusSelection,
                            categoryFilter = categorySelection
                        )
                    )
                    onDismiss()
                },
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
                    text = "Apply filters",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = SurfaceWhite
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
