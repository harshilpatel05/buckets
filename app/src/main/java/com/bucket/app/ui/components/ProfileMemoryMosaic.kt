package com.bucket.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.bucket.app.data.Memory
import com.bucket.app.ui.theme.SurfaceWhite
import com.bucket.app.ui.theme.TextPrimary
import com.bucket.app.ui.theme.TextSecondary

@Composable
fun ProfileMemoryMosaic(
    memories: List<Memory>,
    onMemoryClick: (Memory) -> Unit,
    modifier: Modifier = Modifier
) {
    if (memories.isEmpty()) return
    val context = LocalContext.current

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left Column (Tall feature memory card)
        if (memories.isNotEmpty()) {
            val leftMem = memories[0]
            Card(
                modifier = Modifier
                    .weight(1.1f)
                    .height(290.dp)
                    .clickable { onMemoryClick(leftMem) },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(leftMem.imageUrls.firstOrNull() ?: "")
                            .crossfade(true)
                            .crossfade(300)
                            .build(),
                        contentDescription = leftMem.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Text(
                            text = leftMem.title,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${leftMem.location} · ${leftMem.dateStr}",
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Right Column (Two stacked memory cards)
        Column(
            modifier = Modifier.weight(0.9f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (memories.size > 1) {
                val mem2 = memories[1]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(139.dp)
                        .clickable { onMemoryClick(mem2) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(mem2.imageUrls.firstOrNull() ?: "")
                                .crossfade(true)
                                .crossfade(300)
                                .build(),
                            contentDescription = mem2.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(85.dp)
                                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                        )
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Text(
                                text = mem2.title,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                color = TextPrimary
                            )
                            Text(
                                text = mem2.dateStr,
                                fontWeight = FontWeight.Normal,
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            if (memories.size > 2) {
                val mem3 = memories[2]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(139.dp)
                        .clickable { onMemoryClick(mem3) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(mem3.imageUrls.firstOrNull() ?: "")
                                .crossfade(true)
                                .crossfade(300)
                                .build(),
                            contentDescription = mem3.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(85.dp)
                                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                        )
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Text(
                                text = mem3.title,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                color = TextPrimary
                            )
                            Text(
                                text = mem3.dateStr,
                                fontWeight = FontWeight.Normal,
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
