package com.bucket.app.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.bucket.app.data.Experience
import com.bucket.app.data.ExperienceStatus
import com.bucket.app.ui.theme.AccentGreen
import com.bucket.app.ui.theme.BorderLight
import com.bucket.app.ui.theme.SurfaceWhite
import com.bucket.app.ui.theme.TextPrimary
import com.bucket.app.ui.theme.TextSecondary
import com.bucket.app.ui.theme.TextTertiary

@Composable
fun ExperienceListItemCard(
    experience: Experience,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, BorderLight, RoundedCornerShape(20.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left square photo thumbnail
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(experience.imageUrl)
                    .crossfade(true)
                    .crossfade(300)
                    .build(),
                contentDescription = experience.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Spacer(modifier = Modifier.width(14.dp))

            // Experience Text Info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = experience.title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${experience.location}${if (experience.timeframe.isNotEmpty()) " · ${experience.timeframe}" else ""}",
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))

                // Tag indicator: uppercase "TO TRY" or "COMPLETED"
                Text(
                    text = if (experience.status == ExperienceStatus.COMPLETED) "COMPLETED" else "TO TRY",
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    color = if (experience.status == ExperienceStatus.COMPLETED) AccentGreen else TextTertiary
                )
            }

            // Right Icon: Checkmark if completed, right arrow if to try
            if (experience.status == ExperienceStatus.COMPLETED) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Completed",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open experience",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
