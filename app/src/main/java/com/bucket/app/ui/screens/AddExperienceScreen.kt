package com.bucket.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bucket.app.data.MockData
import com.bucket.app.ui.components.BucketFilterChip
import com.bucket.app.ui.components.BucketTextField
import com.bucket.app.ui.components.DetailTopBar
import com.bucket.app.ui.theme.*

@Composable
fun AddExperienceScreen(
    bucketId: String,
    onBackClick: () -> Unit,
    onSaveExperienceClick: () -> Unit
) {
    var experienceName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var timeframe by remember { mutableStateOf("Anytime") }

    var selectedCategory by remember { mutableStateOf("Travel") }
    val categories = listOf("Travel", "Adventure", "Food", "Culture")

    Scaffold(
        topBar = {
            DetailTopBar(
                backLabel = "PLACES TO GO",
                onBackClick = onBackClick,
                actionText = "NEW EXPERIENCE",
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
            // Header Title: "Add to the list."
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Add to the list.",
                    style = Typography.displayLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Save something you want to do, see or remember.",
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Inspiration Photo Picker Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = MockData.IMAGE_NORTHERN_LIGHTS,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Overlay "+ Add inspiration photos" Pill button
                    Box(
                        modifier = Modifier
                            .padding(14.dp)
                            .clip(PillShape)
                            .background(SurfaceWhite.copy(alpha = 0.95f))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "+ Add inspiration photos",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // EXPERIENCE NAME Field
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                BucketTextField(
                    headerLabel = "EXPERIENCE NAME",
                    value = experienceName,
                    onValueChange = { experienceName = it },
                    placeholderText = "e.g. See the northern lights"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // DESCRIPTION Field
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                BucketTextField(
                    headerLabel = "DESCRIPTION",
                    value = description,
                    onValueChange = { description = it },
                    placeholderText = "Add a little detail or a note to yourself.",
                    singleLine = false
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // LOCATION · OPTIONAL Field
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                BucketTextField(
                    headerLabel = "LOCATION · OPTIONAL",
                    value = location,
                    onValueChange = { location = it },
                    placeholderText = "Where would you like to do this?"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // WHEN? · OPTIONAL Field
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                BucketTextField(
                    headerLabel = "WHEN? · OPTIONAL",
                    value = timeframe,
                    onValueChange = { timeframe = it },
                    placeholderText = "Anytime",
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

            Spacer(modifier = Modifier.height(24.dp))

            // Category Selector Section: "Add a category" + "OPTIONAL"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Add a category",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = TextPrimary
                )
                Text(
                    text = "OPTIONAL",
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    color = TextTertiary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Category Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    BucketFilterChip(
                        text = category,
                        isSelected = category == selectedCategory,
                        onClick = { selectedCategory = category }
                    )
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Primary Button: "Save experience"
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Button(
                    onClick = onSaveExperienceClick,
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
                        text = "Save experience",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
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
                    text = "YOU CAN ADD MORE PHOTOS OR DETAILS LATER",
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
