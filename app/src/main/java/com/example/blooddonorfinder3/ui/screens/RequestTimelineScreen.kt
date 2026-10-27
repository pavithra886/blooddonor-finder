package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.model.BloodRequest
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun RequestTimelineScreen(
    request: BloodRequest,
    onViewAcceptedDonorClick: () -> Unit,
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
                screenNumberPrefix = "23",
                title = "Request timeline",
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Summary Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BloodRedPrimary
                        ) {
                            Text(
                                text = "${request.bloodGroup} · ${request.units} units",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GreenSuccessLight
                        ) {
                            Text(
                                text = "Accepted",
                                color = GreenSuccess,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = request.hospitalName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "For ${request.recipientName} · Request #${request.id} · Today, 9:30",
                        fontSize = 13.sp,
                        color = NeutralMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Request #${request.id}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark
                )

                Text(
                    text = "Edit",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = BloodRedPrimary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Timeline Items
            TimelineItem(
                time = "9:30 AM",
                title = "Request created",
                subtitle = "B+ · 2 units · for Meera Nair",
                isCompleted = true,
                isLast = false
            )

            TimelineItem(
                time = "9:31 AM",
                title = "8 nearby donors notified",
                subtitle = "Within 3 km of Manipal Hospital",
                isCompleted = true,
                isLast = false
            )

            TimelineItem(
                time = "9:37 AM",
                title = "Aarav accepted",
                subtitle = "B+ · 1.2 km away · phone shared",
                isCompleted = true,
                isLast = false
            )

            TimelineItem(
                time = "Next step",
                title = "Coordinate with your donor",
                subtitle = "Confirm time and hospital requirements",
                isCompleted = false,
                isLast = true
            )

            Spacer(modifier = Modifier.height(20.dp))

            InfoBanner(
                text = "Accepted is not a completed donation. Mark fulfilled only after your hospital confirms the need is met."
            )

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = "View accepted donor",
                onClick = onViewAcceptedDonorClick
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun TimelineItem(
    time: String,
    title: String,
    subtitle: String,
    isCompleted: Boolean,
    isLast: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(28.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(if (isCompleted) BloodRedPrimary else BorderLight)
            )

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(56.dp)
                        .background(BorderLight)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.padding(bottom = 16.dp)) {
            Text(
                text = time,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralMedium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = NeutralMedium
            )
        }
    }
}
