package com.example.blooddonorfinder3.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.blooddonorfinder3.model.Donor
import com.example.blooddonorfinder3.ui.components.*
import com.example.blooddonorfinder3.ui.theme.*
import com.example.blooddonorfinder3.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyFormScreen(
    viewModel: AppViewModel,
    initialIsEmergency: Boolean = true,
    onFindCompatibleClick: () -> Unit,
    onBackClick: () -> Unit,
    onNavigateBottom: (String) -> Unit
) {
    val context = LocalContext.current
    val isLoading by viewModel.isLoading.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val userPhone by viewModel.userPhone.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    val donorsList by viewModel.donorsFlow.collectAsState()

    // Live Device GPS States
    val deviceLat by viewModel.deviceLat.collectAsState()
    val deviceLng by viewModel.deviceLng.collectAsState()
    val deviceAddress by viewModel.deviceAddress.collectAsState()
    val deviceArea by viewModel.deviceArea.collectAsState()
    val isLocationLoading by viewModel.isLocationLoading.collectAsState()

    // Location Permission Handling
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true || perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = granted
        if (granted) {
            viewModel.fetchDeviceLocation(context)
        }
    }

    // Automatically request location permission on load if not yet granted
    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            viewModel.fetchDeviceLocation(context)
        }
    }

    // 1. Request Type: Emergency vs Normal Request
    var isEmergency by rememberSaveable(initialIsEmergency) { mutableStateOf(initialIsEmergency) }

    // 2. Blood Group & Units
    var selectedGroup by remember { mutableStateOf("O+") }
    var selectedUnits by remember { mutableIntStateOf(2) }

    // 3. Search Radius: 10 KM to 50 KM in 10 KM steps
    val radiusOptions = listOf(10f, 20f, 30f, 40f, 50f)
    var selectedRadiusKm by remember { mutableFloatStateOf(10f) }

    // 4. Patient & Contact Details
    var patientName by remember { mutableStateOf("") }
    var contactPhone by remember(userPhone) { mutableStateOf(userPhone.ifBlank { "+91 90437 38837" }) }
    var neededByDate by remember { mutableStateOf("Today, ASAP") }
    var notes by remember { mutableStateOf("") }
    var customAddressNote by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var successRequestId by remember { mutableStateOf("") }

    // Focus / selected donor on map
    var focusedDonor by remember { mutableStateOf<Donor?>(null) }

    // Reload donors around current GPS whenever group, radius, or position updates
    LaunchedEffect(selectedGroup, selectedRadiusKm, deviceLat, deviceLng) {
        viewModel.loadDonors(
            bloodGroup = selectedGroup,
            radiusKm = selectedRadiusKm,
            includeCompatible = true,
            hospitalLat = if (deviceLat != 0.0) deviceLat else null,
            hospitalLng = if (deviceLng != 0.0) deviceLng else null,
            sort = "nearest"
        )
    }

    // Periodically refresh nearby donor coordinates every 20s while Emergency map is open
    LaunchedEffect(selectedGroup, selectedRadiusKm, hasLocationPermission) {
        while (true) {
            kotlinx.coroutines.delay(20_000L)
            if (hasLocationPermission) {
                viewModel.fetchDeviceLocation(context)
            } else {
                viewModel.loadDonors(
                    bloodGroup = selectedGroup,
                    radiusKm = selectedRadiusKm,
                    includeCompatible = true,
                    hospitalLat = if (deviceLat != 0.0) deviceLat else null,
                    hospitalLng = if (deviceLng != 0.0) deviceLng else null,
                    sort = "nearest"
                )
            }
        }
    }

    fun refreshLocationAndDonors() {
        viewModel.fetchDeviceLocation(context)
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {
                showSuccessDialog = false
                onFindCompatibleClick()
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = GreenSuccess,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isEmergency) "Emergency Request Broadcasted!" else "Request Submitted!",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = NeutralDark
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Request Code: #$successRequestId",
                        fontWeight = FontWeight.Bold,
                        color = BloodRedPrimary,
                        fontSize = 15.sp
                    )
                    Text(
                        text = if (isEmergency) {
                            "Compatible nearby donors within ${selectedRadiusKm.toInt()} KM of your current GPS location have been alerted in real-time."
                        } else {
                            "Your scheduled request for $selectedUnits unit(s) of $selectedGroup near your location has been registered. Matching donors can view and accept your request."
                        },
                        fontSize = 13.sp,
                        color = NeutralDark,
                        lineHeight = 18.sp
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF1F5F9),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = BloodRedPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "GPS: %.4f, %.4f (%s)".format(deviceLat, deviceLng, deviceArea.ifBlank { "Chennai" }),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = NeutralDark
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                        onFindCompatibleClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("View Matching Donors", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Scaffold(
        bottomBar = {
            AppBottomNavigationBar(
                currentRoute = "emergency_form",
                userRole = userRole,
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
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            AppScreenHeader(
                title = if (isEmergency) "Emergency Request" else "Request Blood",
                onBackClick = onBackClick
            )

            // ================= 1. Request Type Toggle =================
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = { isEmergency = true },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isEmergency) BloodRedPrimary else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Warning,
                                contentDescription = null,
                                tint = if (isEmergency) Color.White else NeutralDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Emergency Broadcast",
                                color = if (isEmergency) Color.White else NeutralDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        onClick = { isEmergency = false },
                        shape = RoundedCornerShape(10.dp),
                        color = if (!isEmergency) Color(0xFF2563EB) else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = if (!isEmergency) Color.White else NeutralDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Standard Request",
                                color = if (!isEmergency) Color.White else NeutralDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // ================= 2. Blood Group Selection =================
            Column {
                Text(
                    text = "Required Blood Group",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                val bloodGroups = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    bloodGroups.forEach { group ->
                        val isSelected = selectedGroup == group
                        Surface(
                            onClick = { selectedGroup = group },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) BloodRedPrimary else SurfaceCard,
                            border = BorderStroke(1.dp, if (isSelected) BloodRedPrimary else BorderLight),
                            modifier = Modifier.size(width = 54.dp, height = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = group,
                                    color = if (isSelected) Color.White else NeutralDark,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }
            }

            // ================= 3. Units Needed =================
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Units Needed (450ml / unit)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark
                    )
                    Text(
                        text = "$selectedUnits Unit${if (selectedUnits > 1) "s" else ""}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = BloodRedPrimary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1, 2, 3, 4, 5).forEach { u ->
                        val isSel = selectedUnits == u
                        Surface(
                            onClick = { selectedUnits = u },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSel) BloodRedPrimary else SurfaceCard,
                            border = BorderStroke(1.dp, if (isSel) BloodRedPrimary else BorderLight),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "$u Unit${if (u > 1) "s" else ""}",
                                color = if (isSel) Color.White else NeutralDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            // ================= 4. Your Current GPS Location (Step 1 & Step 2) =================
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Your Current GPS Location",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (hasLocationPermission) GreenSuccessLight else Color(0xFFFFEBEE)
                    ) {
                        Text(
                            text = if (isLocationLoading) "Locating..." else if (hasLocationPermission) "GPS Active" else "Permission Needed",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (hasLocationPermission) GreenSuccess else Color(0xFFC62828),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // GPS Location Details Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, if (hasLocationPermission) Color(0xFFBBF7D0) else BorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = BloodRedLight,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.MyLocation,
                                        contentDescription = "Current GPS",
                                        tint = BloodRedPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (deviceArea.isNotBlank()) deviceArea else "Current GPS Location",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NeutralDark
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (deviceAddress.isNotBlank()) deviceAddress else "Detecting address via Android GPS...",
                                    fontSize = 12.sp,
                                    color = NeutralMedium,
                                    lineHeight = 16.sp
                                )
                            }

                            IconButton(
                                onClick = { refreshLocationAndDonors() },
                                modifier = Modifier.size(36.dp)
                            ) {
                                if (isLocationLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = BloodRedPrimary
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Refresh GPS",
                                        tint = BloodRedPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = Color(0xFFF1F5F9))
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "GPS: %.4f, %.4f".format(deviceLat, deviceLng),
                                fontSize = 12.sp,
                                color = GreenSuccess,
                                fontWeight = FontWeight.Bold
                            )

                            if (!hasLocationPermission) {
                                TextButton(
                                    onClick = {
                                        permissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("Enable GPS", color = BloodRedPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            } else {
                                Text(
                                    text = "Live GPS Verified",
                                    fontSize = 11.sp,
                                    color = NeutralMedium
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Optional Landmark / Street Details
                OutlinedTextField(
                    value = customAddressNote,
                    onValueChange = { customAddressNote = it },
                    label = { Text("Landmark / Street (Optional)") },
                    placeholder = { Text("e.g. Near Bus Stand, Flat 2B") },
                    leadingIcon = {
                        Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = BloodRedPrimary)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // ================= 5. Horizontal Radius Selection =================
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Search Radius Around Your Location",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark
                    )
                    Text(
                        text = "${selectedRadiusKm.toInt()} KM Geofence",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = BloodRedPrimary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Slider from 10 KM to 50 KM (in 10 KM steps)
                Slider(
                    value = selectedRadiusKm,
                    onValueChange = {
                        selectedRadiusKm = it
                    },
                    valueRange = 10f..50f,
                    steps = 3,
                    colors = SliderDefaults.colors(
                        thumbColor = BloodRedPrimary,
                        activeTrackColor = BloodRedPrimary,
                        inactiveTrackColor = BloodRedLight
                    )
                )

                // Quick Radius Preset Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    radiusOptions.forEach { rad ->
                        val isSelected = selectedRadiusKm == rad
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedRadiusKm = rad
                            },
                            label = { Text("${rad.toInt()} KM", fontSize = 12.sp) },
                            leadingIcon = if (isSelected) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(12.dp)) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BloodRedPrimary,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            )
                        )
                    }
                }
            }

            // ================= 6. Location-Based Donor Map =================
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Interactive Live Map",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark,
                        modifier = Modifier.weight(1f, fill = false),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GreenSuccessLight,
                            modifier = Modifier.wrapContentWidth()
                        ) {
                            Text(
                                text = "${donorsList.size} Donors",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = GreenSuccess,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            onClick = onFindCompatibleClick,
                            shape = RoundedCornerShape(8.dp),
                            color = BloodRedPrimary
                        ) {
                            Text(
                                text = "Full Screen",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                ) {
                    MapLibreMapView(
                        modifier = Modifier.fillMaxSize(),
                        recipientLat = deviceLat,
                        recipientLng = deviceLng,
                        recipientName = "Your GPS Location",
                        recipientAddress = deviceAddress.ifBlank { deviceArea.ifBlank { "Chennai" } },
                        radiusKm = selectedRadiusKm.toDouble(),
                        donorList = donorsList,
                        selectedDonorId = focusedDonor?.id,
                        onDonorSelected = { donor ->
                            focusedDonor = donor
                        }
                    )
                }

                Text(
                    text = "Map centered at your current GPS location. ★ Green marker = nearest compatible donor. Red circle = ${selectedRadiusKm.toInt()} KM radius.",
                    fontSize = 11.sp,
                    color = NeutralMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )

                // Donor info popup when a marker is tapped on the map
                focusedDonor?.let { sel ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceCard,
                        border = BorderStroke(1.5.dp, GreenSuccess),
                        shadowElevation = 3.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${sel.name} (${sel.bloodGroup})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = NeutralDark
                                )
                                TextButton(onClick = { focusedDonor = null }, contentPadding = PaddingValues(0.dp)) {
                                    Text("Close", fontSize = 12.sp, color = NeutralMedium)
                                }
                            }
                            Text(
                                text = "Age: ${if (sel.age > 0) "${sel.age} yrs" else "Not provided"} • ${if (sel.isAvailable) "Available" else "Unavailable"}",
                                fontSize = 12.sp,
                                color = NeutralMedium
                            )
                            Text(
                                text = "Distance: ${if (sel.hasDistance) com.example.blooddonorfinder3.location.LocationHelper.formatDistance(sel.distanceKm) else "Not provided"} • Location: ${sel.location.ifBlank { "Not provided" }}",
                                fontSize = 12.sp,
                                color = NeutralMedium
                            )
                            if (!sel.locationUpdatedAt.isNullOrBlank()) {
                                Text(
                                    text = "Last location update: ${sel.locationUpdatedAt}",
                                    fontSize = 11.sp,
                                    color = NeutralMedium
                                )
                            }
                            Text(
                                text = "Phone: ${if (sel.canContact && sel.phone.isNotBlank()) sel.phone else "Not provided"}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = NeutralDark
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { com.example.blooddonorfinder3.utils.DonorContactUtils.openDialer(context, sel.phone) },
                                    colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(36.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                ) {
                                    Text("Call Donor", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Button(
                                    onClick = {
                                        val msg = "Hello ${sel.name}, urgent blood donation request for $selectedGroup near my current location. Please let me know if you can donate."
                                        com.example.blooddonorfinder3.utils.DonorContactUtils.openWhatsApp(context, sel.phone, msg)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(36.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                ) {
                                    Text("WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // ================= 7. Direct Donor Contact Cards =================
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Matching Compatible Donors",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BloodRedLight,
                        modifier = Modifier.wrapContentWidth()
                    ) {
                        Text(
                            text = "${donorsList.size} Found",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BloodRedPrimary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }

                if (isLoading || isLocationLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = BloodRedPrimary, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Finding nearest registered donors...",
                                fontSize = 12.sp,
                                color = NeutralMedium
                            )
                        }
                    }
                } else if (donorsList.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOff,
                                contentDescription = null,
                                tint = NeutralMedium,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No matching donors found near your current location.",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = NeutralDark,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Try expanding your search radius to notify registered donors further away.",
                                fontSize = 12.sp,
                                color = NeutralMedium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    val nextRad = if (selectedRadiusKm < 50f) selectedRadiusKm * 2 else 50f
                                    selectedRadiusKm = nextRad.coerceAtMost(50f)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Expand Radius (${selectedRadiusKm.toInt()} → ${(selectedRadiusKm * 2).coerceAtMost(50f).toInt()} KM)")
                            }
                        }
                    }
                } else {
                    val nearestDonorId = donorsList.filter { it.hasDistance }.minByOrNull { it.distanceKm }?.id
                        ?: donorsList.firstOrNull()?.id
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        donorsList.forEach { donor ->
                            DonorContactCard(
                                donor = donor,
                                requestedGroup = selectedGroup,
                                isNearest = (donor.id == nearestDonorId),
                                onCallClick = {
                                    com.example.blooddonorfinder3.utils.DonorContactUtils.openDialer(context, donor.phone)
                                },
                                onWhatsAppClick = {
                                    val msg = "Hello ${donor.name}, urgent blood donation request for $selectedGroup near my current location in ${deviceArea.ifBlank { "Chennai" }}. Please let me know if you can donate."
                                    com.example.blooddonorfinder3.utils.DonorContactUtils.openWhatsApp(context, donor.phone, msg)
                                },
                                onViewLocationClick = {
                                    focusedDonor = donor
                                }
                            )
                        }
                    }
                }
            }

            // ================= 8. Patient Details & Contact Details =================
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Recipient & Patient Information",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark
                )

                OutlinedTextField(
                    value = patientName,
                    onValueChange = { patientName = it },
                    label = { Text("Patient Full Name") },
                    placeholder = { Text("e.g. Ramesh Kumar") },
                    leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null, tint = BloodRedPrimary) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = contactPhone,
                    onValueChange = { contactPhone = it },
                    label = { Text("Emergency Contact Number") },
                    placeholder = { Text("+91 90437 38837") },
                    leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null, tint = BloodRedPrimary) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (!isEmergency) {
                    OutlinedTextField(
                        value = neededByDate,
                        onValueChange = { neededByDate = it },
                        label = { Text("Required Date & Time") },
                        placeholder = { Text("e.g. 24 Nov 2026, 10:00 AM") },
                        leadingIcon = { Icon(Icons.Outlined.Schedule, contentDescription = null, tint = Color(0xFF2563EB)) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Medical / Emergency Notes (Optional)") },
                    placeholder = { Text("e.g. Platelet requirement, urgent surgery") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFEBEE),
                    border = BorderStroke(1.dp, Color(0xFFFFCDD2)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage!!,
                        color = Color(0xFFC62828),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            // ================= 9. Submit Action Button =================
            Button(
                onClick = {
                    if (contactPhone.isBlank()) {
                        errorMessage = "Please enter an emergency contact phone number."
                        return@Button
                    }
                    if (deviceLat == 0.0 || deviceLng == 0.0) {
                        errorMessage = "Detecting your current GPS location. Please ensure location is enabled."
                        viewModel.fetchDeviceLocation(context)
                        return@Button
                    }
                    errorMessage = null

                    val effectiveAddress = if (customAddressNote.isNotBlank()) {
                        "$customAddressNote, ${deviceAddress.ifBlank { deviceArea }}"
                    } else {
                        deviceAddress.ifBlank { deviceArea.ifBlank { "Chennai, Tamil Nadu" } }
                    }

                    viewModel.submitRequest(
                        bloodGroup = selectedGroup,
                        units = selectedUnits,
                        hospitalName = deviceArea.ifBlank { "Current GPS Location" },
                        hospitalAddress = effectiveAddress,
                        hospitalLat = deviceLat,
                        hospitalLng = deviceLng,
                        patientName = patientName.ifBlank { "Emergency Recipient" },
                        neededBy = neededByDate,
                        isEmergency = isEmergency,
                        urgency = if (isEmergency) "URGENT" else "ROUTINE",
                        contactPhone = contactPhone,
                        radiusKm = selectedRadiusKm,
                        onSuccess = { reqId ->
                            successRequestId = reqId
                            showSuccessDialog = true
                        },
                        onError = { err ->
                            errorMessage = err
                        }
                    )
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isEmergency) BloodRedPrimary else Color(0xFF2563EB)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text(
                        text = if (isEmergency) "BROADCAST EMERGENCY BLOOD REQUEST" else "SUBMIT BLOOD REQUEST",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DonorContactCard(
    donor: Donor,
    requestedGroup: String,
    isNearest: Boolean = false,
    onCallClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onViewLocationClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderLight),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Avatar Initials
                    Surface(
                        shape = CircleShape,
                        color = BloodRedLight,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = donor.initials.ifBlank { donor.name.take(2).uppercase() },
                                fontWeight = FontWeight.Bold,
                                color = BloodRedPrimary,
                                fontSize = 16.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (donor.age > 0) "${donor.name}, ${donor.age} yrs" else "${donor.name} (Age: Not provided)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeutralDark
                            )
                            if (isNearest) {
                                Surface(shape = RoundedCornerShape(6.dp), color = GreenSuccessLight) {
                                    Text(
                                        text = "★ NEAREST",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GreenSuccess,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (donor.hasDistance) {
                                    "${com.example.blooddonorfinder3.location.LocationHelper.formatDistance(donor.distanceKm)} from your location"
                                } else {
                                    "Distance: Not provided"
                                },
                                fontSize = 12.sp,
                                color = NeutralMedium
                            )
                        }
                        Text(
                            text = if (donor.canContact && donor.phone.isNotBlank()) donor.phone else "Phone: Not provided",
                            fontSize = 12.sp,
                            color = NeutralDark,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Blood Group Badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = BloodRedPrimary,
                    modifier = Modifier.padding(start = 4.dp)
                ) {
                    Text(
                        text = donor.bloodGroup,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = GreenSuccess,
                        modifier = Modifier.size(8.dp)
                    ) {}
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (donor.isAvailable) "Available Now" else "On Call",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GreenSuccess,
                        maxLines = 1,
                        softWrap = false
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "• ${donor.location}",
                        fontSize = 12.sp,
                        color = NeutralMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }

                TextButton(
                    onClick = onViewLocationClick,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = BloodRedPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "View Map",
                        fontSize = 12.sp,
                        color = BloodRedPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons: Call and WhatsApp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Call Button
                Button(
                    onClick = onCallClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BloodRedPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = "Call",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call Donor", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                // WhatsApp Button
                Button(
                    onClick = onWhatsAppClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                ) {
                    Text("💬 WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
