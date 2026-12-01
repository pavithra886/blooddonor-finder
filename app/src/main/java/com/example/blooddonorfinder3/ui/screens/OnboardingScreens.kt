package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.ui.components.PrimaryButton
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun GenericOnboardingScreen(
    headerPrefix: String,
    badgeText: String,
    chipText: String,
    title: String,
    subtitle: String,
    buttonText: String,
    captionText: String,
    activeDotIndex: Int,
    icon: ImageVector,
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = SurfaceBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = headerPrefix.uppercase(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralMedium,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "Skip",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = BloodRedPrimary,
                    modifier = Modifier.clickable { onSkip() }
                )
            }

            // Image Graphic Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFFECEFF1),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (activeDotIndex == 0) {
                            com.example.blooddonorfinder3.ui.components.AppLogoImage(
                                size = 132.dp,
                                cornerRadius = 26.dp
                            )
                        } else {
                            Surface(
                                shape = CircleShape,
                                color = BloodRedLight,
                                modifier = Modifier.size(72.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = BloodRedPrimary,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Badge Pill at bottom of image
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        tonalElevation = 4.dp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 16.dp)
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = BloodRedPrimary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Content Section
            Column(modifier = Modifier.fillMaxWidth()) {
                // Category Tag Chip
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = BloodRedLight,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Text(
                        text = chipText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BloodRedDark,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = title,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark,
                    lineHeight = 34.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = subtitle,
                    fontSize = 15.sp,
                    color = NeutralMedium,
                    lineHeight = 22.sp
                )
            }

            // Footer Section
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Indicator dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 20.dp)
                ) {
                    repeat(3) { index ->
                        Box(
                            modifier = Modifier
                                .size(if (index == activeDotIndex) 10.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (index == activeDotIndex) BloodRedPrimary else BorderLight
                                )
                        )
                    }
                }

                PrimaryButton(text = buttonText, onClick = onNext)

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = captionText,
                    fontSize = 12.sp,
                    color = NeutralMedium
                )
            }
        }
    }
}

@Composable
fun Onboarding1Screen(onNext: () -> Unit, onSkip: () -> Unit) {
    GenericOnboardingScreen(
        headerPrefix = "",
        badgeText = "B+ donors · just 1.2 km away",
        chipText = "CLOSER TO CARE",
        title = "The right donor, closer than you think.",
        subtitle = "Find local blood donors by group and distance. Connect with people ready to help.",
        buttonText = "Next",
        captionText = "Your contact details stay private until you share.",
        activeDotIndex = 0,
        icon = Icons.Outlined.Group,
        onNext = onNext,
        onSkip = onSkip
    )
}

@Composable
fun Onboarding2Screen(onNext: () -> Unit, onSkip: () -> Unit) {
    GenericOnboardingScreen(
        headerPrefix = "",
        badgeText = "One request. A nearby community.",
        chipText = "HELP WITHOUT THE WAIT",
        title = "Reach out when every minute counts.",
        subtitle = "Create an urgent blood request. We help you find compatible donors and notify them nearby.",
        buttonText = "Next",
        captionText = "For medical emergencies, call 112 first.",
        activeDotIndex = 1,
        icon = Icons.Outlined.Favorite,
        onNext = onNext,
        onSkip = onSkip
    )
}

@Composable
fun Onboarding3Screen(onGetStarted: () -> Unit, onSkip: () -> Unit) {
    GenericOnboardingScreen(
        headerPrefix = "",
        badgeText = "A B+ request within your 3 km area",
        chipText = "YOUR AREA. YOUR IMPACT.",
        title = "Be there for someone nearby.",
        subtitle = "Choose your alert radius and availability. Receive relevant requests, on your terms.",
        buttonText = "Get started",
        captionText = "You can pause alerts whenever you need.",
        activeDotIndex = 2,
        icon = Icons.Outlined.NotificationsActive,
        onNext = onGetStarted,
        onSkip = onSkip
    )
}
