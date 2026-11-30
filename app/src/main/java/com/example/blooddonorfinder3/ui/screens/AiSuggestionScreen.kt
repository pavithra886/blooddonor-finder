package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CellTower
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.model.Donor
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun AiSuggestionScreen(
    topDonor: Donor?,
    donors: List<Donor>,
    onScoreBreakdownClick: () -> Unit,
    onNotifyNearbyClick: () -> Unit,
    onDonorClick: (Donor) -> Unit,
    onBackClick: () -> Unit,
    onNavigateBottom: (String) -> Unit
) {
    Scaffold(
        bottomBar = {
            AppBottomNavigationBar(
                currentRoute = "active_requests",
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
                title = "AI match suggestions",
                onBackClick = onBackClick
            )

            Text(
                text = "#BL1042  •  B+  •  2 units  •  Manipal Hospital",
                fontSize = 13.sp,
                color = NeutralMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Top Match Hero Card
            Surface(
                onClick = onScoreBreakdownClick,
                shape = RoundedCornerShape(20.dp),
                color = BloodRedLight,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularScoreView(
                        score = topDonor?.score ?: 0,
                        maxScore = 100,
                        size = 84.dp
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${(topDonor?.name ?: "").split(" ").first()} is your top match",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Compatible ${topDonor?.bloodGroup ?: ""} group, ${topDonor?.distanceKm ?: ""} km away, rested over ${topDonor?.daysRested ?: ""} days.",
                            fontSize = 13.sp,
                            color = NeutralMedium,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "View score breakdown →",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = BloodRedPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Compatible red-blood-cell donors",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            // Blood Group Filter Chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("B+", "B-", "O+", "O-").forEachIndexed { index, group ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (index == 0) BloodRedPrimary else BloodRedLight
                    ) {
                        Text(
                            text = group,
                            color = if (index == 0) Color.White else BloodRedPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            donors.take(2).forEach { donor ->
                DonorCard(
                    donor = donor,
                    onViewProfile = { onDonorClick(donor) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Illustrative ranking: group 50 + distance 40 + rest 10. Not a medical eligibility guarantee.\n\nRed-blood-cell guidance only. Hospital crossmatch and clinical eligibility checks are required.",
                fontSize = 12.sp,
                color = NeutralMedium,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = "Notify nearby donors",
                icon = Icons.Outlined.CellTower,
                onClick = onNotifyNearbyClick
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
