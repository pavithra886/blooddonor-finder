package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.model.Donor
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun DonorProfileScreen(
    donor: Donor,
    onContactDonorClick: () -> Unit,
    onBackClick: () -> Unit,
    onNavigateBottom: (String) -> Unit
) {
    Scaffold(
        bottomBar = {
            AppBottomNavigationBar(
                currentRoute = "quick_search",
                onNavigate = onNavigateBottom
            )
        },
        containerColor = SurfaceBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            AppScreenHeader(
                title = "Donor profile",
                onBackClick = onBackClick,
                trailingContent = {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Share",
                            tint = BloodRedPrimary
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Donor Header Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(BloodRedLight)
                ) {
                    Text(
                        text = donor.initials,
                        fontWeight = FontWeight.Bold,
                        color = BloodRedPrimary,
                        fontSize = 22.sp
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = donor.name,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "${if (donor.age > 0) "${donor.age} years" else "Age: Not provided"}  •  ${donor.location.ifBlank { "Not provided" }}",
                        fontSize = 14.sp,
                        color = NeutralMedium
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = BloodRedPrimary
                        ) {
                            Text(
                                text = donor.bloodGroup,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = GreenSuccessLight
                        ) {
                            Text(
                                text = "Available",
                                color = GreenSuccess,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Match Score Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = BloodRedLight,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularScoreView(
                        score = donor.score,
                        maxScore = 100,
                        size = 80.dp
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = "Why this match?",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Compatible ${donor.bloodGroup} group, only ${donor.distanceKm} km away, with ${donor.daysRested} days since his last donation.",
                            fontSize = 13.sp,
                            color = NeutralMedium,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Group 50 + distance 38 + rest 10 = ${donor.score}/100",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BloodRedDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stats Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Last donation", fontSize = 14.sp, color = NeutralMedium)
                        Text(text = donor.lastDonation, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = NeutralDark)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Availability", fontSize = 14.sp, color = NeutralMedium)
                        Text(
                            text = if (donor.isAvailable) "Available" else "Unavailable",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (donor.isAvailable) GreenSuccess else NeutralMedium
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Distance", fontSize = 14.sp, color = NeutralMedium)
                        Text(
                            text = if (donor.hasDistance) com.example.blooddonorfinder3.location.LocationHelper.formatDistance(donor.distanceKm) else "Not provided",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = donor.bio,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = NeutralDark,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Red-blood-cell guidance only. Hospital crossmatch and clinical eligibility checks are required.\n\nIllustrative AI ranking, not an eligibility guarantee.",
                fontSize = 12.sp,
                color = NeutralMedium,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = "Contact donor",
                icon = Icons.Outlined.Phone,
                onClick = onContactDonorClick
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
