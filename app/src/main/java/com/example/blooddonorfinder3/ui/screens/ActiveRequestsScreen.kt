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
    val cancellingRequestId by viewModel.cancellingRequestId.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var requestToCancel by remember { mutableStateOf<BloodRequest?>(null) }

    // 0: Pending, 1: Accepted, 2: Fulfilled, 3: Cancelled
    var selectedFilterIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(statusMessage) {
        if (!statusMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusMessage!!)
        }
    }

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
            3 -> allRequests.filter { it.status == RequestStatus.CANCELLED }
            else -> allRequests
        }
    }

    if (requestToCancel != null) {
        AlertDialog(
            onDismissRequest = { requestToCancel = null },
            title = { Text("Cancel Blood Request", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = { Text("Are you sure you want to cancel this blood request?") },
            confirmButton = {
                Button(
                    onClick = {
                        val target = requestToCancel
                        requestToCancel = null
                        if (target != null) {
                            viewModel.cancelRequest(target.id)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary)
                ) {
                    Text("Confirm Cancel", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { requestToCancel = null }) {
                    Text("Keep Request", color = NeutralDark)
                }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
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
            val cancelledCount = allRequests.count { it.status == RequestStatus.CANCELLED }
            val tabs = listOf(
                "Pending (${stats.pending})",
                "Accepted (${stats.accepted})",
                "Fulfilled (${stats.fulfilled})",
                "Cancelled ($cancelledCount)"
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
                            text = "No blood requests found.",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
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
                            0 -> "No blood requests found."
                            1 -> "No accepted blood requests found."
                            2 -> "No fulfilled blood requests found."
                            else -> "No cancelled blood requests found."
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
                            isCancelling = (cancellingRequestId == req.id),
                            onDetailsClick = onRequestDetailsClick,
                            onCancelClick = {
                                requestToCancel = req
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
    isCancelling: Boolean = false,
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
                    enabled = !isCancelling,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BloodRedPrimary),
                    border = BorderStroke(1.dp, if (isCancelling) BorderLight else BloodRedPrimary),
                    modifier = Modifier.fillMaxWidth().height(38.dp)
                ) {
                    if (isCancelling) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = BloodRedPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cancelling...", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    } else {
                        Icon(imageVector = Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cancel Request", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            } else if (request.status == RequestStatus.ACCEPTED) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancelClick,
                        enabled = !isCancelling,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BloodRedPrimary),
                        border = BorderStroke(1.dp, if (isCancelling) BorderLight else BloodRedPrimary),
                        modifier = Modifier.weight(1f).height(38.dp)
                    ) {
                        if (isCancelling) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = BloodRedPrimary)
                        } else {
                            Icon(imageVector = Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Cancel", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    Button(
                        onClick = onFulfillClick,
                        enabled = !isCancelling,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess),
                        modifier = Modifier.weight(1.3f).height(38.dp)
                    ) {
                        Icon(imageVector = Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Mark Fulfilled", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}
