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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.Phone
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
import com.example.blooddonorfinder3.model.Donor
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*
import com.example.blooddonorfinder3.viewmodel.AppViewModel

@Composable
fun DonorAcceptedScreen(
    donor: Donor,
    viewModel: AppViewModel? = null,
    onCallDonorClick: () -> Unit,
    onOpenTimelineClick: () -> Unit,
    onBackClick: () -> Unit,
    onNavigateBottom: (String) -> Unit
) {
    val context = LocalContext.current
    val activeRequest by (viewModel?.activeRequest?.collectAsState() ?: remember { mutableStateOf(null) })
    val activeRequestId by (viewModel?.activeRequestId?.collectAsState() ?: remember { mutableStateOf(null) })
    val matchedDonors by (viewModel?.matchedDonors?.collectAsState() ?: remember { mutableStateOf(emptyList()) })
    val selectedDonorId by (viewModel?.selectedDonorId?.collectAsState() ?: remember { mutableStateOf(null) })
    val deviceLat by (viewModel?.deviceLat?.collectAsState() ?: remember { mutableDoubleStateOf(13.0805) })
    val deviceLng by (viewModel?.deviceLng?.collectAsState() ?: remember { mutableDoubleStateOf(80.2801) })

    val effectiveReqId = activeRequestId ?: activeRequest?.id ?: "BL1042"
    val chosenDonor = matchedDonors.find { it.donorId == selectedDonorId }

    // Transit Stepper stages
    val transitStages = listOf(
        "ACCEPTED" to "Accepted",
        "PREPARING" to "Preparing",
        "TRAVELLING" to "On the Way",
        "REACHED_HOSPITAL" to "Reached Location",
        "SCREENING" to "Screening",
        "COMPLETED" to "Completed"
    )

    var currentTransitStatus by remember(chosenDonor?.transitStatus) {
        mutableStateOf(chosenDonor?.transitStatus ?: "ACCEPTED")
    }

    val currentStageIndex = transitStages.indexOfFirst { it.first == currentTransitStatus }.let { if (it == -1) 0 else it }

    val destinationName = activeRequest?.hospitalAddress ?: activeRequest?.hospitalName ?: "Recipient GPS Location"
    val req = activeRequest
    val destLat = if (req != null && req.lat > 0.0) req.lat else 13.0827
    val destLng = if (req != null && req.lng > 0.0) req.lng else 80.2707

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
                title = "Donation Destination",
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Green Confirmation Banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = GreenSuccessLight,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        tint = GreenSuccess,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "${chosenDonor?.fullName ?: donor.name} confirmed for request #$effectiveReqId. Heading to recipient location.",
                        fontSize = 13.sp,
                        color = GreenSuccess,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Donor Summary Card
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(BloodRedLight)
                            ) {
                                Text(
                                    text = (chosenDonor?.fullName ?: donor.name).take(2).uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    color = BloodRedPrimary,
                                    fontSize = 18.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = chosenDonor?.fullName ?: donor.name,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NeutralDark
                                )
                                Text(
                                    text = "${chosenDonor?.areaName ?: "Chennai"} • ${chosenDonor?.let { "%.1f".format(it.distanceKm) } ?: donor.distanceKm} km away",
                                    fontSize = 13.sp,
                                    color = NeutralMedium
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BloodRedPrimary
                        ) {
                            Text(
                                text = chosenDonor?.bloodGroup ?: donor.bloodGroup,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Turn-by-Turn Navigation & Recipient Location Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Recipient GPS Location",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = BloodRedPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = destinationName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "GPS: %.4f, %.4f".format(destLat, destLng),
                        fontSize = 13.sp,
                        color = GreenSuccess,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Turn-by-Turn Google Maps Navigation Button
                    Button(
                        onClick = {
                            val navUri = Uri.parse("google.navigation:q=$destLat,$destLng&mode=d")
                            val mapIntent = Intent(Intent.ACTION_VIEW, navUri).apply {
                                setPackage("com.google.android.apps.maps")
                            }
                            try {
                                context.startActivity(mapIntent)
                            } catch (e: Exception) {
                                // Fallback to browser Google Maps
                                val webIntent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$destLat,$destLng")
                                )
                                context.startActivity(webIntent)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Directions,
                            contentDescription = "Navigate",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Navigate to Recipient (Google Maps)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Donor Transit Stepper
            Text(
                text = "Live Transit Progress",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark
            )
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    transitStages.forEachIndexed { idx, stage ->
                        val isDone = idx <= currentStageIndex
                        val isCurrent = idx == currentStageIndex

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isCurrent -> BloodRedPrimary
                                            isDone -> GreenSuccess
                                            else -> SurfaceVariant
                                        }
                                    )
                            ) {
                                if (isDone && !isCurrent) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Text(
                                        text = "${idx + 1}",
                                        color = if (isDone) Color.White else NeutralMedium,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stage.second,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                color = if (isCurrent) BloodRedPrimary else if (isDone) NeutralDark else NeutralMedium,
                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Next Transit Stage Button
                    if (currentStageIndex < transitStages.size - 1) {
                        val nextStage = transitStages[currentStageIndex + 1]
                        OutlinedButton(
                            onClick = {
                                viewModel?.updateTransitProgress(
                                    requestId = effectiveReqId,
                                    status = nextStage.first,
                                    onSuccess = {
                                        currentTransitStatus = nextStage.first
                                    }
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Update Status to \"${nextStage.second}\"")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Call Donor Button
            PrimaryButton(
                text = "Call ${chosenDonor?.fullName?.split(" ")?.first() ?: donor.name.split(" ").first()}",
                icon = Icons.Outlined.Phone,
                onClick = {
                    val phoneNum = chosenDonor?.phone ?: donor.phone
                    val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                        data = Uri.parse("tel:$phoneNum")
                    }
                    context.startActivity(dialIntent)
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryOutlinedButton(
                text = "Open request timeline",
                onClick = onOpenTimelineClick,
                textColor = BloodRedPrimary
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
