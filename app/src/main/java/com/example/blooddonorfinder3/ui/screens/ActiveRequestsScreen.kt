package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.model.BloodRequest
import com.example.blooddonorfinder3.model.RequestStatus
import com.example.blooddonorfinder3.model.UrgencyLevel
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*
import com.example.blooddonorfinder3.viewmodel.AppViewModel

@Composable
fun ActiveRequestsScreen(
    viewModel: AppViewModel,
    onCreateRequestClick: () -> Unit,
    onRequestDetailsClick: () -> Unit,
    onNavigateBottom: (String) -> Unit
) {
    val stats by viewModel.requestStats.collectAsState()
    val allRequests by viewModel.userRequests.collectAsState()
    val isLoading by viewModel.isUserRequestsLoading.collectAsState()

    // 0: Pending, 1: Accepted, 2: Fulfilled
    var selectedFilterIndex by remember { mutableIntStateOf(0) }

    // Always fetch latest real database statistics & requests when screen is opened
    LaunchedEffect(Unit) {
        viewModel.loadRequestStats()
        viewModel.loadUserRequests()
    }

    val filteredRequests = remember(allRequests, selectedFilterIndex) {
        when (selectedFilterIndex) {
            0 -> allRequests.filter { it.status == RequestStatus.PENDING }
            1 -> allRequests.filter { it.status == RequestStatus.ACCEPTED }
            2 -> allRequests.filter { it.status == RequestStatus.FULFILLED }
            else -> allRequests
        }
    }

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

            // Dynamic Real Database Filter Tabs
            val tabs = listOf(
                "Pending  •  ${stats.pending}",
                "Accepted  •  ${stats.accepted}",
                "Fulfilled  •  ${stats.fulfilled}"
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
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

            Spacer(modifier = Modifier.height(14.dp))

            // Clean Database Status Summary Pill
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pending: ${stats.pending}  |  Accepted: ${stats.accepted}  |  Fulfilled: ${stats.fulfilled}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Step 4: Empty State handling
            if (stats.pending == 0 && stats.accepted == 0 && stats.fulfilled == 0 && allRequests.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFF1F5F9),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.HourglassEmpty,
                                    contentDescription = null,
                                    tint = NeutralMedium,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "No donor activity yet. Request statistics will appear when registered donors start responding to your blood requests.",
                            fontSize = 13.sp,
                            color = NeutralMedium,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }
                }
            } else if (filteredRequests.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val emptyMsg = when (selectedFilterIndex) {
                            0 -> "No pending blood requests."
                            1 -> "No accepted blood requests. When a registered donor accepts your request, it will appear here."
                            else -> "No fulfilled requests yet. Completed blood donations will be archived here."
                        }

                        Text(
                            text = emptyMsg,
                            fontSize = 13.sp,
                            color = NeutralMedium,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }
                }
            } else {
                Text(
                    text = "Your requests  •  newest first",
                    fontSize = 13.sp,
                    color = NeutralMedium
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    filteredRequests.forEach { req ->
                        RequestItemCard(
                            request = req,
                            onDetailsClick = onRequestDetailsClick,
                            onCancelClick = {
                                viewModel.cancelRequest(req.id)
                            },
                            onFulfillClick = {
                                viewModel.fulfillRequest(req.id)
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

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
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun RequestItemCard(
    request: BloodRequest,
    onDetailsClick: () -> Unit,
    onCancelClick: () -> Unit,
    onFulfillClick: () -> Unit
) {
    Surface(
        onClick = onDetailsClick,
        shape = RoundedCornerShape(20.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderLight),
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
                        text = "${request.bloodGroup}  •  ${request.units} ${if (request.units > 1) "units" else "unit"}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                val statusLabel = when (request.status) {
                    RequestStatus.ACCEPTED -> "Accepted"
                    RequestStatus.FULFILLED -> "Fulfilled"
                    RequestStatus.CANCELLED -> "Cancelled"
                    else -> "Pending"
                }

                val (badgeBg, badgeTextColor) = when (request.status) {
                    RequestStatus.ACCEPTED -> Pair(GreenSuccessLight, GreenSuccess)
                    RequestStatus.FULFILLED -> Pair(Color(0xFFEFF6FF), Color(0xFF2563EB))
                    RequestStatus.CANCELLED -> Pair(Color(0xFFF1F5F9), NeutralMedium)
                    else -> Pair(BloodRedLight, BloodRedPrimary)
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = badgeBg
                ) {
                    Text(
                        text = statusLabel,
                        color = badgeTextColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = request.hospitalAddress.orEmpty().ifBlank { request.hospitalName.ifBlank { "Current Location" } },
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "For ${request.recipientName.ifBlank { "Recipient" }}  •  Request #${request.id}  •  ${request.createdAt}",
                fontSize = 13.sp,
                color = NeutralMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val urgencyText = when (request.urgency) {
                    UrgencyLevel.CRITICAL -> "Critical Emergency"
                    UrgencyLevel.ROUTINE -> "Scheduled / Routine"
                    else -> "Urgent"
                }

                Text(
                    text = "$urgencyText  •  needed by ${request.neededByTime}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (request.urgency == UrgencyLevel.ROUTINE) Color(0xFF2563EB) else BloodRedPrimary
                )

                TextButton(onClick = onDetailsClick) {
                    Text(
                        text = "Details →",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = BloodRedPrimary
                    )
                }
            }

            // Action Buttons for Real-Time Updates
            if (request.status == RequestStatus.PENDING) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onCancelClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeutralMedium),
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier.fillMaxWidth().height(38.dp)
                ) {
                    Icon(imageVector = Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cancel Request", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            } else if (request.status == RequestStatus.ACCEPTED) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onFulfillClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess),
                    modifier = Modifier.fillMaxWidth().height(38.dp)
                ) {
                    Icon(imageVector = Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Mark as Fulfilled", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
