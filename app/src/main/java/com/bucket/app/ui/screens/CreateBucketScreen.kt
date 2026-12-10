package com.bucket.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.bucket.app.data.BucketType
import com.bucket.app.data.MockData
import com.bucket.app.ui.components.BucketRadioChoiceCard
import com.bucket.app.ui.components.BucketTextField
import com.bucket.app.ui.components.DetailTopBar
import com.bucket.app.ui.theme.*

@Composable
fun CreateBucketScreen(
    onBackClick: () -> Unit,
    onCreateBucketClick: () -> Unit
) {
    var bucketName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(BucketType.PERSONAL) }

    Scaffold(
        topBar = {
            DetailTopBar(
                backLabel = "BUCKETS",
                onBackClick = onBackClick,
                actionText = "NEW COLLECTION",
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
            // Header Title: "Start a new bucket."
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Start a new bucket.",
                    style = Typography.displayLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Give the things you want to experience a place to live.",
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Cover Photo Picker Card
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
                        model = MockData.IMAGE_COAST_LAKE,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Overlay "+ Add a cover photo" Pill button
                    Box(
                        modifier = Modifier
                            .padding(14.dp)
                            .clip(PillShape)
                            .background(SurfaceWhite.copy(alpha = 0.95f))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "+ Add a cover photo",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // BUCKET NAME Input
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                BucketTextField(
                    headerLabel = "BUCKET NAME",
                    value = bucketName,
                    onValueChange = { bucketName = it },
                    placeholderText = "e.g. Places to go"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // DESCRIPTION Input
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                BucketTextField(
                    headerLabel = "DESCRIPTION",
                    value = description,
                    onValueChange = { description = it },
                    placeholderText = "What is this bucket about?",
                    singleLine = false
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Privacy Section: "Who can see this bucket?"
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = "Who can see this bucket?",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "You can invite friends to collaborate later.",
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BucketRadioChoiceCard(
                        title = "Personal",
                        subtitle = "Only you",
                        isSelected = selectedType == BucketType.PERSONAL,
                        onSelect = { selectedType = BucketType.PERSONAL },
                        modifier = Modifier.weight(1f)
                    )

                    BucketRadioChoiceCard(
                        title = "Shared",
                        subtitle = "Invite friends",
                        isSelected = selectedType == BucketType.SHARED,
                        onSelect = { selectedType = BucketType.SHARED },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "ⓘ Shared buckets are visible only to invited members.",
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                    color = TextTertiary
                )
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Primary Button: "Create bucket"
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Button(
                    onClick = onCreateBucketClick,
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
                        text = "Create bucket",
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
                    text = "YOU CAN ADD EXPERIENCES AFTER CREATING YOUR BUCKET",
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
