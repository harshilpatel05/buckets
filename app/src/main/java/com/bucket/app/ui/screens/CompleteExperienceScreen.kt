package com.bucket.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bucket.app.data.MockData
import com.bucket.app.ui.components.BucketTextField
import com.bucket.app.ui.components.DetailTopBar
import com.bucket.app.ui.components.PhotoUploadGrid
import com.bucket.app.ui.theme.*

@Composable
fun CompleteExperienceScreen(
    experienceId: String,
    onBackClick: () -> Unit,
    onSaveMemoryClick: () -> Unit
) {
    var dateStr by remember { mutableStateOf("6 December 2026") }
    var noteText by remember { mutableStateOf("") }
    val photos = listOf(MockData.IMAGE_NORTHERN_LIGHTS, MockData.IMAGE_OUTDOOR_LUNCH)

    Scaffold(
        topBar = {
            DetailTopBar(
                backLabel = "EXPERIENCE",
                onBackClick = onBackClick,
                actionText = "SAVE LATER",
                onActionClick = onBackClick
            )
        },
        containerColor = BackgroundCanvas
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Title: "Keep this one."
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Keep this one.",
                    style = Typography.displayLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "The best parts deserve a place to live.",
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section Header: "Your photos" + "ADD FROM GALLERY"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Your photos",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = TextPrimary
                )
                Text(
                    text = "ADD FROM GALLERY",
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Photo Upload Grid
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                PhotoUploadGrid(
                    photoUrls = photos,
                    onAddPhotoClick = { }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Field: "WHEN DID IT HAPPEN?"
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                BucketTextField(
                    headerLabel = "WHEN DID IT HAPPEN?",
                    value = dateStr,
                    onValueChange = { dateStr = it },
                    placeholderText = "Select date",
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Dropdown",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Field: "A NOTE TO REMEMBER"
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                BucketTextField(
                    headerLabel = "A NOTE TO REMEMBER",
                    value = noteText,
                    onValueChange = { noteText = it },
                    placeholderText = "What made this moment special?",
                    singleLine = false
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Collaborator Section: "Who was there?"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Who was there?",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Tag friends who shared this memory.",
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(AvatarBgM),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("M", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = TextPrimary)
                    }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(AvatarBgA),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("A", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = TextPrimary)
                    }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(SurfaceNeutral),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Tag friend", tint = TextSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Primary Button: "Save this memory"
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Button(
                    onClick = onSaveMemoryClick,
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
                        text = "Save this memory",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = SurfaceWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Footer note
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SAVED TO PLACES TO GO · ONLY BUCKET MEMBERS CAN SEE IT",
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.1.sp,
                    color = TextTertiary
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
