package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.model.BloodRequest
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*

@Composable
fun ActiveRequestsScreen(
    request: BloodRequest,
    onCreateRequestClick: () -> Unit,
    onRequestDetailsClick: () -> Unit,
    onNavigateBottom: (String) -> Unit
) {
    var selectedFilterIndex by remember { mutableIntStateOf(0) } // 0: Pending, 1: Accepted, 2: Fulfilled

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
                screenNumberPrefix = "22",
                title = "Active requests",
                trailingContent = {
                    IconButton(onClick = onCreateRequestClick) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Create Request",
                            tint = BloodRedPrimary
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Tabs
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    val tabs = listOf("Pending · 1", "Accepted · 1", "Fulfilled · 3")
                    tabs.forEachIndexed { index, label ->
                        val isSelected = selectedFilterIndex == index
                        Surface(
                            onClick = { selectedFilterIndex = index },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) Color.White else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) BloodRedPrimary else NeutralMedium
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Your requests · newest first",
                fontSize = 13.sp,
                color = NeutralMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Request Card
            Surface(
                onClick = onRequestDetailsClick,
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
                            color = BloodRedLight
                        ) {
                            Text(
                                text = "Pending",
                                color = BloodRedPrimary,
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
                        text = "For ${request.recipientName} · Request #${request.id} · ${request.createdAt}",
                        fontSize = 13.sp,
                        color = NeutralMedium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Urgent · needed by 2:00 PM",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = BloodRedPrimary
                        )

                        TextButton(onClick = onRequestDetailsClick) {
                            Text(
                                text = "Details →",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = BloodRedPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            InfoBanner(
                text = "8 donors notified in a 3 km radius. You'll receive an alert when a donor accepts."
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Request Activity Card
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
                        Text(
                            text = "Request activity",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GreenSuccessLight
                        ) {
                            Text(
                                text = "Live",
                                color = GreenSuccess,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "9:31 AM · Nearby donors notified\n9:30 AM · Request #${request.id} created",
                        fontSize = 14.sp,
                        color = NeutralDark,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "No donor responses yet. You can expand the radius if you need more options.",
                        fontSize = 13.sp,
                        color = NeutralMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            PrimaryButton(
                text = "Create a blood request",
                icon = Icons.Outlined.Add,
                onClick = onCreateRequestClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Close fulfilled requests to stop further alerts.",
                fontSize = 12.sp,
                color = NeutralMedium,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
