package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun SplashScreen(
    onNavigateNext: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onNavigateNext() },
        color = SurfaceBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header prefix
            Text(
                text = "01 · LOCAL BLOOD DONOR FINDER",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralMedium,
                letterSpacing = 0.5.sp,
                modifier = Modifier.padding(top = 16.dp)
            )

            // Center content
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Drop Icon in Red Rounded Squircle
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = BloodRedPrimary,
                    modifier = Modifier.size(100.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.WaterDrop,
                            contentDescription = "Logo",
                            tint = Color.White,
                            modifier = Modifier.size(56.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = "Local Blood\nDonor Finder",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark,
                    textAlign = TextAlign.Center,
                    lineHeight = 38.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Find blood. Save lives.",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = BloodRedPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "A little closer. A life-changing difference.",
                    fontSize = 15.sp,
                    color = NeutralMedium,
                    textAlign = TextAlign.Center
                )
            }

            // Footer
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                Text(
                    text = "A community of care in Bengaluru",
                    fontSize = 13.sp,
                    color = NeutralMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Page indicator dots
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(BloodRedPrimary)
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(BloodRedPrimary)
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(BloodRedPrimary)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Tap anywhere to continue",
                    fontSize = 11.sp,
                    color = NeutralLight
                )
            }
        }
    }
}
