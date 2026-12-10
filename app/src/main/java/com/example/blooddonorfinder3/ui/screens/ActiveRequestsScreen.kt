package com.example.blooddonorfinder3.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
    val userRole by viewModel.userRole.collectAsState()
    val cancellingRequestId by viewModel.cancellingRequestId.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var requestToCancel by remember { mutableStateOf<BloodRequest?>(null) }
    var feedbackTarget by remember { mutableStateOf<BloodRequest?>(null) }
    var feedbackRating by remember { mutableIntStateOf(5) }
    var feedbackComment by remember { mutableStateOf("") }

    // 0: Pending, 1: Accepted, 2: Fulfilled, 3: Cancelled
    var selectedFilterIndex by rememberSaveable { mutableIntStateOf(0) }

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
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Responsive Active Requests Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Active Requests",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    onClick = onCreateRequestClick,
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFEBEE),
                    border = BorderStroke(1.dp, BloodRedPrimary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = BloodRedPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Create",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = BloodRedPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Dynamic Real Database Filter Tabs (Single row on wide screens, scrollable on compact screens)
            val cancelledCount = allRequests.count { it.status == RequestStatus.CANCELLED }
            val tabs = listOf(
                "Pending (${stats.pending})",
                "Accepted (${stats.accepted})",
                "Fulfilled (${stats.fulfilled})",
                "Cancelled ($cancelledCount)"
            )

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val useEqualRow = maxWidth >= 420.dp
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (useEqualRow) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            tabs.forEachIndexed { index, label ->
                                val isSelected = selectedFilterIndex == index
                                Surface(
                                    onClick = { selectedFilterIndex = index },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) Color.White else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) BloodRedPrimary else NeutralMedium,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            tabs.forEachIndexed { index, label ->
                                val isSelected = selectedFilterIndex == index
                                Surface(
                                    onClick = { selectedFilterIndex = index },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) Color.White else Color.Transparent,
                                    modifier = Modifier.height(42.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) BloodRedPrimary else NeutralMedium,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Responsive Database Status Summary Card
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
                ) {
                    Text(
                        text = "Pending: ${stats.pending}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(text = "|", fontSize = 12.sp, color = NeutralMedium)
                    Text(
                        text = "Accepted: ${stats.accepted}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(text = "|", fontSize = 12.sp, color = NeutralMedium)
                    Text(
                        text = "Fulfilled: ${stats.fulfilled}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark,
                        maxLines = 1,
                        softWrap = false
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
                            isDonor = userRole.equals("Donor", ignoreCase = true),
                            isCancelling = (cancellingRequestId == req.id),
                            onDetailsClick = onRequestDetailsClick,
                            onAcceptClick = {
                                viewModel.respondToRequest(req.id, "accept")
                            },
                            onCancelClick = {
                                requestToCancel = req
                            },
                            onFulfillClick = {
                                viewModel.fulfillRequest(req.id)
                            },
                            onConfirmDonationClick = {
                                viewModel.recipientConfirmDonation(req.id, "confirm")
                            },
                            onDisputeDonationClick = {
                                viewModel.recipientConfirmDonation(req.id, "dispute", "Recipient disputed completion.")
                            },
                            onGiveFeedbackClick = {
                                feedbackTarget = req
                                feedbackRating = 5
                                feedbackComment = ""
                            }
                        )
                    }
                }
            }

            if (feedbackTarget != null) {
                AlertDialog(
                    onDismissRequest = { feedbackTarget = null },
                    title = {
                        Text(
                            text = "Submit Donation Feedback",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = NeutralDark
                        )
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Rate donor ${feedbackTarget?.acceptedDonorName ?: "Donor"} for request #${feedbackTarget?.id}",
                                fontSize = 13.sp,
                                color = NeutralMedium
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                (1..5).forEach { star ->
                                    Surface(
                                        onClick = { feedbackRating = star },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (star <= feedbackRating) Color(0xFFFEF3C7) else Color(0xFFF1F5F9)
                                    ) {
                                        Text(
                                            text = "${star}★",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (star <= feedbackRating) Color(0xFFB45309) else NeutralMedium,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = feedbackComment,
                                onValueChange = { feedbackComment = it },
                                label = { Text("Comments") },
                                placeholder = { Text("Write feedback about the donation...") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val target = feedbackTarget ?: return@Button
                                val ref = target.donationCode ?: target.donationId?.toString() ?: target.id
                                viewModel.submitDonationFeedback(ref, feedbackRating, feedbackComment.trim()) {
                                    feedbackTarget = null
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary)
                        ) {
                            Text("Submit", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { feedbackTarget = null }) {
                            Text("Cancel", color = NeutralMedium)
                        }
                    }
                )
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
    isDonor: Boolean = false,
    isCancelling: Boolean = false,
    onDetailsClick: () -> Unit,
    onAcceptClick: () -> Unit = {},
    onCancelClick: () -> Unit,
    onFulfillClick: () -> Unit,
    onConfirmDonationClick: () -> Unit = {},
    onDisputeDonationClick: () -> Unit = {},
    onGiveFeedbackClick: () -> Unit = {}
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

                val statusLabel = when {
                    request.rawStatus == "DONOR_REACHED" -> "Donor Reached"
                    request.rawStatus == "AWAITING_RECIPIENT_CONFIRMATION" -> "Awaiting Recipient Confirmation"
                    request.status == RequestStatus.ACCEPTED -> "Accepted"
                    request.status == RequestStatus.FULFILLED -> "Fulfilled"
                    request.status == RequestStatus.CANCELLED -> "Cancelled"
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
                if (isDonor) {
                    Button(
                        onClick = onAcceptClick,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A), contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth().height(38.dp)
                    ) {
                        Icon(imageVector = Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Accept Request", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                } else {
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
                }
            } else if (request.rawStatus == "AWAITING_RECIPIENT_CONFIRMATION") {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDisputeDonationClick,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BloodRedPrimary),
                        border = BorderStroke(1.dp, BloodRedPrimary),
                        modifier = Modifier.weight(1f).height(38.dp)
                    ) {
                        Text("Dispute", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Button(
                        onClick = onConfirmDonationClick,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess),
                        modifier = Modifier.weight(1.4f).height(38.dp)
                    ) {
                        Text("Confirm Donation", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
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
            } else if (request.status == RequestStatus.FULFILLED) {
                Spacer(modifier = Modifier.height(8.dp))
                if (!request.hasFeedback) {
                    Button(
                        onClick = onGiveFeedbackClick,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        modifier = Modifier.fillMaxWidth().height(38.dp)
                    ) {
                        Text("Give Feedback", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                } else if (!request.feedbackSentiment.isNullOrBlank()) {
                    val sent = request.feedbackSentiment.uppercase()
                    val (bg, fg) = when (sent) {
                        "POSITIVE" -> Pair(GreenSuccessLight, GreenSuccess)
                        "NEGATIVE" -> Pair(BloodRedLight, BloodRedPrimary)
                        else -> Pair(Color(0xFFF1F5F9), NeutralMedium)
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = bg) {
                        Text(
                            text = "$sent Feedback (${request.feedbackRating ?: 0}★)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = fg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
