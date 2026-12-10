package com.bucket.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bucket.app.ui.theme.PillShape
import com.bucket.app.ui.theme.PrimaryBlack
import com.bucket.app.ui.theme.SurfaceNeutral
import com.bucket.app.ui.theme.SurfaceWhite
import com.bucket.app.ui.theme.TextPrimary
import com.bucket.app.ui.theme.TextSecondary

@Composable
fun BucketFilterChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(PillShape)
            .background(if (isSelected) PrimaryBlack else SurfaceNeutral)
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = 13.sp,
            color = if (isSelected) SurfaceWhite else TextSecondary
        )
    }
}
