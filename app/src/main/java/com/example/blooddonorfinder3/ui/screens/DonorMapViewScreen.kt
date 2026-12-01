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

    // Use recipient's live GPS coordinates as the search center (fallback to request coords only if GPS not yet acquired)
    val recipientLat = if (deviceLat != 0.0) deviceLat else (activeRequest?.lat ?: 0.0)
    val recipientLng = if (deviceLng != 0.0) deviceLng else (activeRequest?.lng ?: 0.0)
    val recipientArea = deviceArea.takeIf { it.isNotBlank() && it != "Locating..." }
        ?: activeRequest?.hospitalAddress?.takeIf { it.isNotBlank() }
        ?: activeRequest?.hospitalName?.takeIf { it.isNotBlank() }
        ?: "Locating..."

    val effectiveReqId = activeRequestId ?: activeRequest?.id ?: "REQ_LIVE"

    var hasLocationPermission by remember {
        mutableStateOf(
            com.example.blooddonorfinder3.location.LocationHelper.hasLocationPermission(context)
        )
    }

    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[android.Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = granted
        if (granted) {
            viewModel?.fetchDeviceLocation(context)
        }
    }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            permissionLauncher.launch(
                arrayOf(
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            viewModel?.fetchDeviceLocation(context)
        }
    }

    // Periodically refresh donor coordinates every 15s while map is visible
    LaunchedEffect(recipientLat, recipientLng, activeRadiusKm, searchBloodGroup) {
        while (true) {
            kotlinx.coroutines.delay(15_000L)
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

    // 5 km, 10 km, 20 km, 30 km, 50 km radius increments
    val radiusOptions = listOf(5f, 10f, 20f, 30f, 50f)

    // Genuine donor count from database
    val genuineDonorCount = effectiveMapDonors.size
    var showAllDonorsSheet by remember { mutableStateOf(false) }

    val matchingDomainDonor = remember(displayDonor, domainDonors) {
        displayDonor?.let { d ->
            domainDonors.find { it.id == "d${d.donorId}" || it.id == d.donorId.toString() }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(SurfaceBackground)) {
        // 1. FULL-SCREEN MAPLIBRE MAP (Esri World Imagery default)
        MapLibreMapView(
            modifier = Modifier.fillMaxSize(),
            recipientLat = recipientLat,
            recipientLng = recipientLng,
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

        // 2. TOP FLOATING OVERLAY: Title, GPS Status, Nearby Count & Radius Controls
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xEBFFFFFF),
                shadowElevation = 6.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onBackClick, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.NearMe,
                            contentDescription = "Back",
                            tint = BloodRedPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f).padding(horizontal = 6.dp)) {
                        Text(
                            text = "Emergency / Nearby Donors",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark,
                            maxLines = 1
                        )
                        val hasValidGps = recipientLat != 0.0 || recipientLng != 0.0
                        Text(
                            text = if (hasValidGps) {
                                "${recipientArea.ifBlank { "GPS Active" }} • %.4f, %.4f".format(recipientLat, recipientLng)
                            } else {
                                "Acquiring GPS location..."
                            },
                            fontSize = 11.sp,
                            color = if (hasValidGps) GreenSuccess else Color(0xFFD97706),
                            maxLines = 1
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BloodRedLight
                    ) {
                        Text(
                            text = "$genuineDonorCount nearby",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BloodRedPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                        onClick = {
                            viewModel?.fetchDeviceLocation(context)
                        },
                        modifier = Modifier
                            .size(34.dp)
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
                                contentDescription = "Refresh Donor Locations",
                                tint = Color(0xFF2563EB),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Floating Radius Selector Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                radiusOptions.forEach { rad ->
                    val isSelected = activeRadiusKm == rad
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) BloodRedPrimary else Color(0xE6FFFFFF),
                        shadowElevation = 3.dp,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) BloodRedPrimary else BorderLight
                        ),
                        modifier = Modifier.clickable {
                            viewModel?.setTrackingRadius(rad, recipientLat, recipientLng)
                        }
                    ) {
                        Text(
                            text = "${rad.toInt()} km",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else NeutralDark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // 3. COMPACT BOTTOM PANEL (Donor Info / Nearest Donor / Empty State)
        Surface(
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            color = Color(0xF7FFFFFF),
            shadowElevation = 10.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            if (displayDonor != null) {
                val isThisDonorTracking = trackingSession != null && trackingSession!!.donorId == displayDonor.donorId
                val sessionStatus = if (isThisDonorTracking) trackingSession!!.status else "IDLE"
                val ageText = matchingDomainDonor?.age?.takeIf { it > 0 }?.let { "$it yrs" } ?: "Age: Not provided"
                val lastUpdateText = matchingDomainDonor?.locationUpdatedAt?.takeIf { it.isNotBlank() } ?: "Recently synced"
                val isAvail = matchingDomainDonor?.isAvailable ?: true

                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (isThisDonorTracking && isTrackingActive) GreenSuccess else BloodRedPrimary)
                            ) {
                                Text(
                                    text = displayDonor.fullName.take(2).uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "${displayDonor.fullName} • $ageText",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = NeutralDark,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${com.example.blooddonorfinder3.location.LocationHelper.formatDistance(trackingSession?.distanceKm ?: displayDonor.distanceKm)} away • ${if (isAvail) "Available" else "Unavailable"}",
                                    fontSize = 12.sp,
                                    color = GreenSuccess,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Last GPS: $lastUpdateText",
                                    fontSize = 11.sp,
                                    color = NeutralMedium,
                                    maxLines = 1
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
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    com.example.blooddonorfinder3.utils.DonorContactUtils.openDialer(context, displayDonor.phone)
                                },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f).height(38.dp)
                            ) {
                                Icon(Icons.Outlined.Call, contentDescription = "Call", modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Call", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }

                            OutlinedButton(
                                onClick = {
                                    com.example.blooddonorfinder3.utils.DonorContactUtils.openWhatsApp(context, displayDonor.phone)
                                },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f).height(38.dp)
                            ) {
                                Text("WhatsApp", fontSize = 12.sp, color = GreenSuccess, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    matchingDomainDonor?.let { viewModel?.selectDonorForProfile(it) }
                                    onViewProfileClick()
                                },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f).height(38.dp)
                            ) {
                                Text("View Details", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }

                            Button(
                                onClick = { showAllDonorsSheet = true },
                                colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f).height(38.dp)
                            ) {
                                Text("All ($genuineDonorCount)", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                        }
                    }

                    if (isThisDonorTracking && (sessionStatus == "ACTIVE" || sessionStatus == "REQUESTED")) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (sessionStatus == "ACTIVE") "Live tracking active" else "Tracking request sent...",
                                fontSize = 11.sp,
                                color = GreenSuccess,
                                fontWeight = FontWeight.SemiBold
                            )
                            TextButton(
                                onClick = {
                                    viewModel?.stopDonorTracking(sessionId = trackingSession?.sessionId)
                                },
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("Stop Tracking", fontSize = 11.sp, color = BloodRedPrimary)
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "0 Compatible Donors in ${activeRadiusKm.toInt()} km Radius",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap a larger radius above or refresh GPS to search nearby donors.",
                        fontSize = 12.sp,
                        color = NeutralMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        if (showAllDonorsSheet) {
            AlertDialog(
                onDismissRequest = { showAllDonorsSheet = false },
                title = { Text("Nearby Compatible Donors ($genuineDonorCount)", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                text = {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        effectiveMapDonors.forEach { d ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFF8FAFC),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        focusedDonor = d
                                        showAllDonorsSheet = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${d.fullName} (${d.bloodGroup})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(
                                            text = "${com.example.blooddonorfinder3.location.LocationHelper.formatDistance(d.distanceKm)} away • ${d.areaName}",
                                            fontSize = 11.sp,
                                            color = NeutralMedium
                                        )
                                    }
                                    Text("Focus", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BloodRedPrimary)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showAllDonorsSheet = false }) {
                        Text("Close")
                    }
                }
            )
        }
    }
}
