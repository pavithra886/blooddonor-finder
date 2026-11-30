package com.example.blooddonorfinder3.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonorfinder3.data.remote.dto.MatchedDonorDto
import com.example.blooddonorfinder3.model.Donor
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*
import com.example.blooddonorfinder3.viewmodel.AppViewModel

@Composable
fun DonorMapViewScreen(
    donor: Donor? = null,
    viewModel: AppViewModel? = null,
    onViewProfileClick: () -> Unit,
    onBackClick: () -> Unit,
    onNavigateBottom: (String) -> Unit,
    onNavigateToTimeline: () -> Unit = {}
) {
    val context = LocalContext.current
    val activeRequest by (viewModel?.activeRequest?.collectAsState() ?: remember { mutableStateOf(null) })
    val activeRequestId by (viewModel?.activeRequestId?.collectAsState() ?: remember { mutableStateOf(null) })
    val matchedDonors by (viewModel?.matchedDonors?.collectAsState() ?: remember { mutableStateOf(emptyList()) })
    val domainDonors by (viewModel?.donorsFlow?.collectAsState() ?: remember { mutableStateOf<List<Donor>>(emptyList()) })
    val activeRadiusKm by (viewModel?.activeRadiusKm?.collectAsState() ?: remember { mutableFloatStateOf(10f) })
    val searchBloodGroup by (viewModel?.searchBloodGroup?.collectAsState() ?: remember { mutableStateOf("O+") })
    val selectedDonorId by (viewModel?.selectedDonorId?.collectAsState() ?: remember { mutableStateOf(null) })
    val deviceLat by (viewModel?.deviceLat?.collectAsState() ?: remember { mutableDoubleStateOf(0.0) })
    val deviceLng by (viewModel?.deviceLng?.collectAsState() ?: remember { mutableDoubleStateOf(0.0) })
    val deviceArea by (viewModel?.deviceArea?.collectAsState() ?: remember { mutableStateOf("Locating...") })
    val locationError by (viewModel?.locationError?.collectAsState() ?: remember { mutableStateOf(null) })
    val userName by (viewModel?.userName?.collectAsState() ?: remember { mutableStateOf("Recipient") })
    val isLocationLoading by (viewModel?.isLocationLoading?.collectAsState() ?: remember { mutableStateOf(false) })

    val trackingSession by (viewModel?.trackingSession?.collectAsState() ?: remember { mutableStateOf(null) })
    val isTrackingActive by (viewModel?.isTrackingActive?.collectAsState() ?: remember { mutableStateOf(false) })

    // Fixed recipient center coordinates from blood request or genuine device GPS
    val recipientLat = if (activeRequest != null && activeRequest!!.lat != 0.0) activeRequest!!.lat else deviceLat
    val recipientLng = if (activeRequest != null && activeRequest!!.lng != 0.0) activeRequest!!.lng else deviceLng
    val recipientArea = activeRequest?.hospitalAddress?.takeIf { it.isNotBlank() }
        ?: activeRequest?.hospitalName?.takeIf { it.isNotBlank() }
        ?: deviceArea

    val effectiveReqId = activeRequestId ?: activeRequest?.id ?: "REQ_LIVE"

    LaunchedEffect(Unit) {
        viewModel?.fetchDeviceLocation(context)
    }

    LaunchedEffect(effectiveReqId, searchBloodGroup, recipientLat, recipientLng) {
        viewModel?.loadRequestMatches(effectiveReqId)
        viewModel?.checkActiveTrackingSession(effectiveReqId)
        if (viewModel != null) {
            val reqBg = activeRequest?.bloodGroup ?: searchBloodGroup
            viewModel.loadDonors(
                bloodGroup = reqBg,
                radiusKm = activeRadiusKm,
                lat = if (recipientLat != 0.0) recipientLat else null,
                lng = if (recipientLng != 0.0) recipientLng else null,
                sort = "nearest"
            )
        }
    }

    val effectiveMapDonors = remember(matchedDonors, domainDonors, recipientLat, recipientLng) {
        if (matchedDonors.isNotEmpty()) {
            matchedDonors
        } else {
            domainDonors
                .filter { it.lat != null && it.lng != null && !(it.lat == 0.0 && it.lng == 0.0) }
                .map { d ->
                    val dist = if (recipientLat != 0.0 && recipientLng != 0.0) {
                        com.example.blooddonorfinder3.location.LocationHelper.calculateHaversineKm(
                            recipientLat, recipientLng, d.lat!!, d.lng!!
                        )
                    } else {
                        d.distanceKm
                    }
                    MatchedDonorDto(
                        donorId = d.id.removePrefix("d").toIntOrNull() ?: 0,
                        fullName = d.name,
                        bloodGroup = d.bloodGroup,
                        phone = d.phone,
                        areaName = d.location,
                        lat = d.lat!!,
                        lng = d.lng!!,
                        distanceKm = dist,
                        score = d.score,
                        status = if (d.isAvailable) "AVAILABLE" else "UNAVAILABLE"
                    )
                }
                .sortedBy { it.distanceKm }
        }
    }

    var focusedDonor by remember { mutableStateOf<MatchedDonorDto?>(null) }
    var trackingFeedbackMessage by remember { mutableStateOf<String?>(null) }

    // If focusedDonor is null, pick selected or first matched donor
    val displayDonor = focusedDonor
        ?: effectiveMapDonors.find { it.donorId == selectedDonorId }
        ?: effectiveMapDonors.firstOrNull()

    // 10 km step radius increments
    val radiusOptions = listOf(10f, 20f, 30f, 40f, 50f)

    // Genuine donor count from database
    val genuineDonorCount = effectiveMapDonors.size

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
                title = "Live GPS Donor Tracking",
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Step 1: Fixed Recipient Location Center & GPS Card with Refresh Button
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF2563EB)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF2563EB)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MyLocation,
                                    contentDescription = "Fixed Center",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Fixed Center: ${userName.ifEmpty { "Recipient" }} (You)",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NeutralDark
                                    )
                                }
                                Text(
                                    text = recipientArea.ifBlank { "Current GPS Location, Chennai" },
                                    fontSize = 12.sp,
                                    color = NeutralMedium,
                                    maxLines = 1
                                )
                            }
                        }

                        // Refresh GPS button
                        IconButton(
                            onClick = {
                                viewModel?.fetchDeviceLocation(context)
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEFF6FF))
                        ) {
                            if (isLocationLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = Color(0xFF2563EB)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Refresh GPS Location",
                                    tint = Color(0xFF2563EB),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Coordinates & Verified Status Badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFF1F5F9)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = Color(0xFF475569),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "GPS: %.4f° N, %.4f° E".format(recipientLat, recipientLng),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF334155)
                                )
                            }
                        }

                        val hasValidGps = recipientLat > 0.0 && recipientLng > 0.0
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (hasValidGps) Color(0xFFECFDF5) else Color(0xFFFEF3C7)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (hasValidGps) GreenSuccess else Color(0xFFD97706))
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (hasValidGps) "Verified GPS Center" else "GPS Unavailable",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (hasValidGps) GreenSuccess else Color(0xFFD97706)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Step 2: Radius Selector in 10 km Steps (Clean, horizontally scrollable)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Search Radius (10 km steps):",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = NeutralDark
                )
                Text(
                    text = "${activeRadiusKm.toInt()} km selected",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = BloodRedPrimary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Horizontally scrollable row prevents cut-off on any screen size
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                radiusOptions.forEach { rad ->
                    val isSelected = activeRadiusKm == rad
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) BloodRedPrimary else SurfaceCard,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) BloodRedPrimary else BorderLight
                        ),
                        modifier = Modifier
                            .clickable {
                                // Updates search radius without shifting the recipient's fixed center coordinates
                                viewModel?.setTrackingRadius(rad, recipientLat, recipientLng)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = "${rad.toInt()} km",
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else NeutralDark
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Genuine Geofence Donor Count & Blood Group Requirement Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (genuineDonorCount == 0) "0 Donors in Geofence" else "$genuineDonorCount Donors in Geofence (${activeRadiusKm.toInt()} km)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (genuineDonorCount == 0) NeutralMedium else Color(0xFF166534)
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = BloodRedLight
                ) {
                    Text(
                        text = "Group: ${activeRequest?.bloodGroup ?: "B+"}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = BloodRedPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Interactive MapLibre Native Map with Carto Street & Esri Satellite Layers
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
            ) {
                MapLibreMapView(
                    modifier = Modifier.fillMaxSize(),
                    recipientLat = if (recipientLat != 0.0) recipientLat else 13.0827,
                    recipientLng = if (recipientLng != 0.0) recipientLng else 80.2707,
                    recipientName = "${userName.ifEmpty { "Recipient" }} (You)",
                    recipientAddress = recipientArea,
                    radiusKm = activeRadiusKm.toDouble(),
                    donors = effectiveMapDonors,
                    donorList = emptyList(),
                    selectedDonorId = (displayDonor?.donorId ?: selectedDonorId)?.toString(),
                    liveTrackingActive = isTrackingActive,
                    liveTrackingDonorLat = trackingSession?.donorLat,
                    liveTrackingDonorLng = trackingSession?.donorLng,
                    liveTrackingDonorName = trackingSession?.donorName ?: displayDonor?.fullName,
                    onDonorClick = { tappedDonor ->
                        focusedDonor = tappedDonor
                    }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Real Donor Details Card or Genuine 0 Donors in Geofence Empty State
            if (displayDonor != null) {
                val isSelected = displayDonor.donorId == selectedDonorId || displayDonor.status == "SELECTED"
                val isThisDonorTracking = trackingSession != null && trackingSession!!.donorId == displayDonor.donorId
                val sessionStatus = if (isThisDonorTracking) trackingSession!!.status else "IDLE"

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceCard,
                    border = androidx.compose.foundation.BorderStroke(
                        if (isThisDonorTracking && isTrackingActive) 2.dp else 1.dp,
                        if (isThisDonorTracking && isTrackingActive) GreenSuccess else BorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(if (isThisDonorTracking && isTrackingActive) GreenSuccess else BloodRedPrimary)
                                ) {
                                    Text(
                                        text = displayDonor.fullName.take(2).uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 16.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = displayDonor.fullName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = NeutralDark
                                    )
                                    Text(
                                        text = "${displayDonor.areaName} • ${com.example.blooddonorfinder3.location.LocationHelper.formatDistance(displayDonor.distanceKm)} away (straight-line)",
                                        fontSize = 12.sp,
                                        color = NeutralMedium
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BloodRedPrimary
                            ) {
                                Text(
                                    text = displayDonor.bloodGroup,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Live Tracking Status Banner
                        when (sessionStatus) {
                            "REQUESTED" -> {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFFEF3C7),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = Color(0xFFD97706)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Tracking requested: Waiting for donor's permission to share GPS...",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFF92400E)
                                        )
                                    }
                                }
                            }
                            "ACTIVE" -> {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFECFDF5),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, GreenSuccess),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(GreenSuccess)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Live GPS Tracking Active",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = GreenSuccess
                                                )
                                            }
                                            Text(
                                                text = "${"%.2f".format(trackingSession?.distanceKm ?: displayDonor.distanceKm)} km away",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = GreenSuccess
                                            )
                                        }
                                        if (trackingSession?.donorLat != null && trackingSession?.donorLng != null) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Donor GPS: %.4f, %.4f (Updating live)".format(
                                                    trackingSession!!.donorLat,
                                                    trackingSession!!.donorLng
                                                ),
                                                fontSize = 11.sp,
                                                color = NeutralMedium
                                            )
                                        }
                                    }
                                }
                            }
                            "REJECTED" -> {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFFEE2E2),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Donor declined location sharing request.",
                                        fontSize = 12.sp,
                                        color = BloodRedPrimary,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                            else -> {
                                Text(
                                    text = "Match Score: ${displayDonor.score}/100 • Available registered donor",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = GreenSuccess
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Tracking & Action Controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Dial Donor Phone
                            OutlinedButton(
                                onClick = {
                                    com.example.blooddonorfinder3.utils.DonorContactUtils.openDialer(context, displayDonor.phone)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.Call, contentDescription = "Call", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Call", fontSize = 12.sp)
                            }

                            // WhatsApp Message
                            OutlinedButton(
                                onClick = {
                                    com.example.blooddonorfinder3.utils.DonorContactUtils.openWhatsApp(context, displayDonor.phone)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("WhatsApp", fontSize = 12.sp, color = GreenSuccess, fontWeight = FontWeight.Bold)
                            }

                            // Start or Stop Tracking Button
                            if (isThisDonorTracking && (sessionStatus == "ACTIVE" || sessionStatus == "REQUESTED")) {
                                Button(
                                    onClick = {
                                        viewModel?.stopDonorTracking(
                                            sessionId = trackingSession?.sessionId,
                                            onSuccess = {
                                                trackingFeedbackMessage = "Tracking stopped."
                                            }
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1.3f)
                                ) {
                                    Icon(Icons.Outlined.Stop, contentDescription = "Stop", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Stop Tracking", fontSize = 12.sp)
                                }
                            } else {
                                Button(
                                    onClick = {
                                        viewModel?.requestDonorTracking(
                                            donorId = displayDonor.donorId,
                                            requestId = effectiveReqId,
                                            onSuccess = { s ->
                                                trackingFeedbackMessage = "Tracking request sent to ${displayDonor.fullName}"
                                            },
                                            onError = { err ->
                                                trackingFeedbackMessage = err
                                            }
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1.3f)
                                ) {
                                    Icon(Icons.Outlined.GpsFixed, contentDescription = "Track", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Track Location", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            } else {
                // Genuine Empty State when 0 donors exist
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceCard,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF1F5F9)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NearMe,
                                contentDescription = null,
                                tint = NeutralMedium,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "0 Donors in Geofence",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "No matching registered donors found within ${activeRadiusKm.toInt()} km of your location.\nTry expanding your radius to 20 km, 30 km, 40 km, or 50 km above.",
                            fontSize = 13.sp,
                            color = NeutralMedium,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
