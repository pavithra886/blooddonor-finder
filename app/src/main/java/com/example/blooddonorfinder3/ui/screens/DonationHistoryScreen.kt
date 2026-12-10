package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.model.DonationRecord
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun DonationHistoryScreen(
    history: List<DonationRecord>,
    donationStats: com.example.blooddonorfinder3.data.remote.dto.DonationListResponse? = null,
    feedbackStats: com.example.blooddonorfinder3.data.remote.dto.DonorFeedbackStatsDto? = null,
    onAddRecordClick: () -> Unit,
    onBackClick: () -> Unit,
    onNavigateBottom: (String) -> Unit
) {
    Scaffold(
        bottomBar = {
            AppBottomNavigationBar(
                currentRoute = "donor_dashboard",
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
                title = "Donation history",
                onBackClick = onBackClick,
                trailingContent = {
                    IconButton(onClick = onAddRecordClick) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Add Record",
                            tint = BloodRedPrimary
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Impact Top Banner Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = BloodRedLight,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "${history.size}",
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = BloodRedPrimary,
                            lineHeight = 48.sp
                        )

                        Icon(
                            imageVector = Icons.Outlined.VolunteerActivism,
                            contentDescription = null,
                            tint = BloodRedPrimary,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Small acts. Lasting impact.",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    val lastDonText = donationStats?.lastDonation ?: "No previous donation recorded"
                    val timeSinceText = donationStats?.timeSinceLastDonation ?: "New Donor"
                    Text(
                        text = "Last Donation: $lastDonText  •  $timeSinceText",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = NeutralDark
                    )
                    if (!donationStats?.firstDonation.isNullOrBlank()) {
                        Text(
                            text = "First Recorded Donation: ${donationStats?.firstDonation}",
                            fontSize = 12.sp,
                            color = NeutralMedium,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Feedback Summary Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Recipient Feedback",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark
                    )
                    if (feedbackStats == null || feedbackStats.totalFeedbackCount == 0) {
                        Text("No feedback yet", fontSize = 13.sp, color = NeutralMedium)
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = RoundedCornerShape(8.dp), color = GreenSuccessLight) {
                                Text(
                                    text = "Positive: ${feedbackStats.positivePercentage}%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GreenSuccess,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Surface(shape = RoundedCornerShape(8.dp), color = BloodRedLight) {
                                Text(
                                    text = "Negative: ${feedbackStats.negativePercentage}%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BloodRedPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFFEF3C7)) {
                                Text(
                                    text = "${feedbackStats.averageRating}★ Avg",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF92400E),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        feedbackStats.recentComments.take(3).forEach { fb ->
                            Text(
                                text = "${fb.recipientName} (${fb.sentiment}, ${fb.rating}★): ${fb.comment}",
                                fontSize = 12.sp,
                                color = NeutralDark
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Your donation records",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (history.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceCard,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No completed donations recorded yet.",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Your donation history will update automatically after a blood donation is completed and verified.",
                            fontSize = 13.sp,
                            color = NeutralMedium
                        )
                    }
                }
            }

            history.forEach { record ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceCard,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = record.date,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeutralDark
                            )

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BloodRedLight
                            ) {
                                Text(
                                    text = record.sourceTag,
                                    color = BloodRedPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = record.facilityName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = NeutralDark
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "${record.type}  •  ${record.units} unit",
                            fontSize = 13.sp,
                            color = NeutralMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            InfoBanner(
                text = "Records are self-reported, not medical clearance. Your blood bank determines when you can donate again."
            )

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = "Add a donation record",
                icon = Icons.Outlined.Add,
                onClick = onAddRecordClick
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
