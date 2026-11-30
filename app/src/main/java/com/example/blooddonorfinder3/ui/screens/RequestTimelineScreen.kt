package com.example.blooddonorfinder3.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.model.BloodRequest
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*
import com.example.blooddonorfinder3.viewmodel.AppViewModel

@Composable
fun RequestTimelineScreen(
    request: BloodRequest?,
    viewModel: AppViewModel? = null,
    onViewAcceptedDonorClick: () -> Unit,
    onBackClick: () -> Unit,
    onNavigateBottom: (String) -> Unit,
    onNavigateToMap: () -> Unit = {}
) {
    val context = LocalContext.current
    val activeRequest by (viewModel?.activeRequest?.collectAsState() ?: remember { mutableStateOf(request) })
    val activeRequestId by (viewModel?.activeRequestId?.collectAsState() ?: remember { mutableStateOf(null) })
    val matchedDonors by (viewModel?.matchedDonors?.collectAsState() ?: remember { mutableStateOf(emptyList()) })
    val selectedDonorId by (viewModel?.selectedDonorId?.collectAsState() ?: remember { mutableStateOf(null) })
    val activeRadiusKm by (viewModel?.activeRadiusKm?.collectAsState() ?: remember { mutableFloatStateOf(5f) })

    val effectiveReqId = activeRequestId ?: activeRequest?.id ?: "BL1042"

    LaunchedEffect(effectiveReqId) {
        viewModel?.loadRequestMatches(effectiveReqId)
    }

    val selectedDonor = matchedDonors.find { it.donorId == selectedDonorId || it.status == "SELECTED" } ?: matchedDonors.firstOrNull()

    val reqStatus = activeRequest?.status?.name ?: "PENDING"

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
                title = "Live Request Timeline",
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
                                text = "${activeRequest?.bloodGroup ?: "O+"} • ${activeRequest?.units ?: 1} units",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = when (reqStatus) {
                                "ACCEPTED" -> GreenSuccessLight
                                "FULFILLED" -> GreenSuccessLight
                                else -> OrangeWarningLight
                            }
                        ) {
                            Text(
                                text = if (selectedDonor != null && (selectedDonor.status == "SELECTED" || selectedDonor.status == "ACCEPTED")) "Donor Matched" else "Searching Donors",
                                color = if (selectedDonor != null && (selectedDonor.status == "SELECTED" || selectedDonor.status == "ACCEPTED")) GreenSuccess else OrangeWarning,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = activeRequest?.hospitalAddress ?: activeRequest?.hospitalName ?: "Recipient GPS Location",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Request #$effectiveReqId • Chennai Geofence (${activeRadiusKm.toInt()} km radius)",
                        fontSize = 13.sp,
                        color = NeutralMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Real-Time Synchronized Timeline Steps
            Text(
                text = "Tracking Stages",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark
            )
            Spacer(modifier = Modifier.height(12.dp))

            TimelineItem(
                time = "Step 1",
                title = "Emergency Request Created",
                subtitle = "${activeRequest?.bloodGroup ?: "O+"} • ${activeRequest?.units ?: 1} units requested near ${activeRequest?.hospitalAddress ?: "Current Location"}",
                isCompleted = true,
                isLast = false
            )

            TimelineItem(
                time = "Step 2",
                title = "Geofence Broadcast (${activeRadiusKm.toInt()} km)",
                subtitle = "${matchedDonors.size} eligible Chennai donors identified & notified",
                isCompleted = true,
                isLast = false
            )

            TimelineItem(
                time = "Step 3",
                title = if (selectedDonor != null) "${selectedDonor.fullName} Selected" else "Donor Selection Pending",
                subtitle = if (selectedDonor != null) "${selectedDonor.bloodGroup} • ${selectedDonor.areaName} (${"%.1f".format(selectedDonor.distanceKm)} km away)" else "Select a donor on the live map",
                isCompleted = selectedDonor != null,
                isLast = false
            )

            val transitStatus = selectedDonor?.transitStatus ?: "ACCEPTED"
            val isTravelling = transitStatus == "TRAVELLING" || transitStatus == "REACHED_HOSPITAL" || transitStatus == "SCREENING" || transitStatus == "COMPLETED"
            val hasReached = transitStatus == "REACHED_HOSPITAL" || transitStatus == "SCREENING" || transitStatus == "COMPLETED"
            val isCompleted = transitStatus == "COMPLETED" || reqStatus == "FULFILLED"

            TimelineItem(
                time = "Step 4",
                title = "Donor Transit to Recipient",
                subtitle = when {
                    hasReached -> "Donor has arrived at recipient location"
                    isTravelling -> "Donor is currently on the way via turn-by-turn navigation"
                    else -> "Donor preparing to travel to recipient location"
                },
                isCompleted = isTravelling,
                isLast = false
            )

            TimelineItem(
                time = "Step 5",
                title = "Crossmatch Screening & Donation",
                subtitle = if (isCompleted) "Donation successfully fulfilled! Thank you." else "Medical screening and whole blood extraction",
                isCompleted = isCompleted,
                isLast = true
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Selected Donor Quick Action Card
            if (selectedDonor != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceCard,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = selectedDonor.fullName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = NeutralDark
                            )
                            Text(
                                text = "Transit: ${selectedDonor.transitStatus}",
                                fontSize = 12.sp,
                                color = GreenSuccess,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(
                            onClick = {
                                val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                                    data = Uri.parse("tel:${selectedDonor.phone}")
                                }
                                context.startActivity(dialIntent)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Call,
                                contentDescription = "Call",
                                tint = BloodRedPrimary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Action Buttons
            PrimaryButton(
                text = "View on Live GPS Map",
                icon = Icons.Outlined.Map,
                onClick = onNavigateToMap
            )

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryOutlinedButton(
                text = "View Donor Details & Navigation",
                onClick = onViewAcceptedDonorClick,
                textColor = BloodRedPrimary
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
                    .background(if (isCompleted) BloodRedPrimary else SurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(46.dp)
                        .background(if (isCompleted) BloodRedPrimary else SurfaceVariant)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = time,
                fontSize = 12.sp,
                color = if (isCompleted) BloodRedPrimary else NeutralMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (isCompleted) NeutralDark else NeutralMedium
            )
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = NeutralMedium
            )
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}
